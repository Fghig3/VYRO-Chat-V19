package com.vyro.chat

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.net.ConnectivityManager
import android.net.Network
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.Person
import androidx.core.content.ContextCompat
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject
import java.util.concurrent.TimeUnit

// ======================================================================
//  اعلان پیام‌ها از طریق Gotify
//  سرور VYRO برای هر پیام جدید به Gotify پیام می‌فرستد؛ این سرویس با یک
//  WebSocket به Gotify وصل می‌ماند و اعلان را نمایش می‌دهد.
// ======================================================================

/** وضعیت برنامه برای تصمیم‌گیری درباره‌ی نمایش اعلان. */
internal object AppState {
    @Volatile var appVisible: Boolean = false
    @Volatile var openChatId: Int = 0
}

/** درخواست باز کردن یک گفتگو (با لمس اعلان). */
internal object OpenChatRequest {
    var pending by mutableStateOf<Int?>(null)
}

internal object PushPrefs {
    private const val NAME = "vyro_push"
    private const val SESSION = "vyro_session"

    private fun prefs(context: Context) =
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    fun url(context: Context): String = prefs(context).getString("url", "") ?: ""
    fun clientToken(context: Context): String = prefs(context).getString("client_token", "") ?: ""
    fun hasRegistration(context: Context): Boolean =
        url(context).isNotBlank() && clientToken(context).isNotBlank()

    /** کلید اصلی «اعلان پیام‌ها» در تنظیمات گفتگو (روی همین دستگاه). */
    fun notificationsEnabled(context: Context): Boolean =
        prefs(context).getBoolean("enabled", true)

    fun setNotificationsEnabled(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean("enabled", value).apply()
    }

    fun saveRegistration(context: Context, url: String, clientToken: String) {
        prefs(context).edit()
            .putString("url", url)
            .putString("client_token", clientToken)
            .apply()
    }

    /** مجوز اعلان (اندروید ۱۳+) فقط یک بار خودکار پرسیده می‌شود. */
    fun permissionAsked(context: Context): Boolean = prefs(context).getBoolean("asked", false)
    fun setPermissionAsked(context: Context) {
        prefs(context).edit().putBoolean("asked", true).apply()
    }

    fun lastMessageId(context: Context): Long = prefs(context).getLong("last_id", 0L)
    fun setLastMessageId(context: Context, id: Long) {
        prefs(context).edit().putLong("last_id", id).apply()
    }

    fun sessionToken(context: Context): String =
        context.getSharedPreferences(SESSION, Context.MODE_PRIVATE).getString("token", "") ?: ""

    fun language(context: Context): String =
        context.getSharedPreferences(SESSION, Context.MODE_PRIVATE).getString("language", "fa") ?: "fa"

    fun shouldRun(context: Context): Boolean =
        sessionToken(context).isNotBlank() &&
            hasRegistration(context) &&
            notificationsEnabled(context)

    /** هنگام خروج از حساب: ثبت‌نام اعلان پاک می‌شود (کلید اصلی دستگاه می‌ماند). */
    fun clearRegistration(context: Context) {
        prefs(context).edit()
            .remove("url")
            .remove("client_token")
            .remove("last_id")
            .apply()
    }
}

internal class PushMessage(
    val chatId: Int,
    val chatType: String,
    val chatTitle: String,
    val senderName: String,
    val msgType: String,
    val text: String
)

internal object Notifier {
    const val CHANNEL_MESSAGES = "vyro_messages"
    const val CHANNEL_SERVICE = "vyro_service"
    const val SERVICE_NOTIFICATION_ID = 2
    private const val SUMMARY_ID = 1
    private const val CHAT_ID_BASE = 1000
    private const val GROUP_KEY = "vyro_chats"

    private class Line(val sender: String, val text: String, val time: Long)

    private val history = HashMap<Int, ArrayDeque<Line>>()

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val en = PushPrefs.language(context) == "en"

        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_MESSAGES,
                if (en) "Messages" else "پیام‌ها",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = if (en) "New message notifications" else "اعلان پیام‌های جدید"
                enableVibration(true)
            }
        )

        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_SERVICE,
                if (en) "Connection" else "اتصال اعلان‌ها",
                NotificationManager.IMPORTANCE_MIN
            ).apply {
                description = if (en) {
                    "Keeps VYRO connected to receive messages. You can hide this from system settings."
                } else {
                    "VYRO برای دریافت پیام‌ها متصل می‌ماند. می‌توانید این اعلان را از تنظیمات سیستم پنهان کنید."
                }
                setShowBadge(false)
            }
        )
    }

    fun serviceNotification(context: Context): Notification {
        createChannels(context)
        val en = PushPrefs.language(context) == "en"

        val open = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(context, CHANNEL_SERVICE)
            .setSmallIcon(R.drawable.ic_stat_vyro)
            .setContentTitle("VYRO Chat")
            .setContentText(if (en) "Connected to receive messages" else "برای دریافت پیام‌ها متصل است")
            .setContentIntent(open)
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }

    private fun bodyFor(context: Context, m: PushMessage): String {
        val en = PushPrefs.language(context) == "en"
        return when (m.msgType) {
            "text" -> m.text
            "image" -> if (en) "📷 Photo" else "📷 تصویر"
            "video" -> if (en) "🎬 Video" else "🎬 ویدیو"
            "voice" -> if (en) "🎤 Voice message" else "🎤 پیام صوتی"
            else -> if (en) "📎 File" else "📎 فایل"
        }
    }

    @Synchronized
    fun show(context: Context, m: PushMessage) {
        if (!PushPrefs.notificationsEnabled(context)) return
        if (m.chatId <= 0) return

        // کاربر همین الان همین گفتگو را باز دارد
        if (AppState.appVisible && AppState.openChatId == m.chatId) return

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return

        createChannels(context)

        val en = PushPrefs.language(context) == "en"
        val now = System.currentTimeMillis()
        val body = bodyFor(context, m)

        val lines = history.getOrPut(m.chatId) { ArrayDeque() }
        lines.addLast(Line(m.senderName, body, now))
        while (lines.size > 8) lines.removeFirst()

        val me = Person.Builder().setName(if (en) "You" else "تو").build()
        val style = NotificationCompat.MessagingStyle(me)

        if (m.chatType == "group") {
            style.setConversationTitle(m.chatTitle)
            style.setGroupConversation(true)
        }

        lines.forEach {
            style.addMessage(it.text, it.time, Person.Builder().setName(it.sender).build())
        }

        val intent = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            .putExtra("open_chat_id", m.chatId)

        val pending = PendingIntent.getActivity(
            context,
            m.chatId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_MESSAGES)
            .setSmallIcon(R.drawable.ic_stat_vyro)
            .setColor(0xFF36745C.toInt())
            .setContentTitle(m.chatTitle)
            .setContentText(if (m.chatType == "group") m.senderName + ": " + body else body)
            .setStyle(style)
            .setContentIntent(pending)
            .setAutoCancel(true)
            .setWhen(now)
            .setShowWhen(true)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setGroup(GROUP_KEY)
            .build()

        val summary = NotificationCompat.Builder(context, CHANNEL_MESSAGES)
            .setSmallIcon(R.drawable.ic_stat_vyro)
            .setColor(0xFF36745C.toInt())
            .setContentTitle("VYRO Chat")
            .setContentText(if (en) "New messages" else "پیام‌های جدید")
            .setGroup(GROUP_KEY)
            .setGroupSummary(true)
            .setAutoCancel(true)
            .setSilent(true)
            .build()

        try {
            val manager = NotificationManagerCompat.from(context)
            manager.notify(CHAT_ID_BASE + m.chatId, notification)
            manager.notify(SUMMARY_ID, summary)
        } catch (_: SecurityException) {
        }
    }

    /** وقتی گفتگو باز می‌شود، اعلان همان گفتگو پاک می‌شود. */
    @Synchronized
    fun clear(context: Context, chatId: Int) {
        history.remove(chatId)

        try {
            val manager = NotificationManagerCompat.from(context)
            manager.cancel(CHAT_ID_BASE + chatId)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val system = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val remaining = system.activeNotifications.count {
                    it.id >= CHAT_ID_BASE && it.id != SERVICE_NOTIFICATION_ID
                }
                if (remaining == 0) manager.cancel(SUMMARY_ID)
            }
        } catch (_: Exception) {
        }
    }

    @Synchronized
    fun clearAll(context: Context) {
        history.clear()
        try {
            NotificationManagerCompat.from(context).cancelAll()
        } catch (_: Exception) {
        }
    }
}

/** مدیریت ثبت‌نام اعلان و روشن/خاموش‌کردن سرویس. */
internal object PushManager {

    /** بعد از ورود به حساب: حساب اعلان را از سرور می‌گیرد و سرویس را اجرا می‌کند. */
    fun sync(context: Context, sessionToken: String) {
        val app = context.applicationContext

        ApiClient.registerPush(sessionToken, false) { result ->
            result.onSuccess { reg ->
                PushPrefs.saveRegistration(app, reg.url, reg.clientToken)

                // اگر وضعیت سرور با کلید دستگاه فرق دارد، سرور هماهنگ می‌شود
                val local = PushPrefs.notificationsEnabled(app)
                if (local != reg.enabled) {
                    ApiClient.setPushEnabled(sessionToken, local)
                }
            }

            applyState(app)
        }
    }

    fun applyState(context: Context) {
        if (PushPrefs.shouldRun(context)) PushService.start(context) else PushService.stop(context)
    }

    fun setEnabled(context: Context, sessionToken: String, enabled: Boolean) {
        val app = context.applicationContext
        PushPrefs.setNotificationsEnabled(app, enabled)

        if (!enabled) Notifier.clearAll(app)

        ApiClient.setPushEnabled(sessionToken, enabled) { result ->
            // اگر ثبت‌نام اولیه هنوز انجام نشده بود، با روشن‌شدن انجام می‌شود
            if (enabled && result.isSuccess && !PushPrefs.hasRegistration(app)) {
                sync(app, sessionToken)
            }
        }

        applyState(app)
    }

    fun stopAndClear(context: Context) {
        val app = context.applicationContext
        PushService.stop(app)
        PushPrefs.clearRegistration(app)
        Notifier.clearAll(app)
    }
}

class PushService : Service() {

    companion object {
        fun start(context: Context) {
            try {
                ContextCompat.startForegroundService(
                    context,
                    Intent(context, PushService::class.java)
                )
            } catch (_: Exception) {
                // مثلاً محدودیت شروع سرویس در پس‌زمینه؛ دفعه‌ی بعد که برنامه باز شود دوباره تلاش می‌شود
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, PushService::class.java))
        }
    }

    private val main = Handler(Looper.getMainLooper())
    private var socket: WebSocket? = null
    private var connecting = false
    private var stopped = false
    private var backoffMs = 2_000L
    private var reRegistered = false
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    private val wsClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .pingInterval(30, TimeUnit.SECONDS)
            .readTimeout(0, TimeUnit.MILLISECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    private val restClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        Notifier.createChannels(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = Notifier.serviceNotification(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                Notifier.SERVICE_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(Notifier.SERVICE_NOTIFICATION_ID, notification)
        }

        if (!PushPrefs.shouldRun(this)) {
            stopSelf()
            return START_NOT_STICKY
        }

        stopped = false
        registerNetworkCallback()
        connect()

        return START_STICKY
    }

    override fun onDestroy() {
        stopped = true
        main.removeCallbacksAndMessages(null)
        socket?.cancel()
        socket = null

        networkCallback?.let {
            try {
                (getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager)
                    .unregisterNetworkCallback(it)
            } catch (_: Exception) {
            }
        }
        networkCallback = null

        super.onDestroy()
    }

    private fun registerNetworkCallback() {
        if (networkCallback != null) return

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                // اینترنت برگشت: بلافاصله و بدون انتظار دوباره وصل می‌شویم
                main.post {
                    if (!stopped && socket == null && !connecting) {
                        backoffMs = 2_000L
                        connect()
                    }
                }
            }
        }

        try {
            (getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager)
                .registerDefaultNetworkCallback(callback)
            networkCallback = callback
        } catch (_: Exception) {
        }
    }

    private fun connect() {
        if (stopped || socket != null || connecting) return

        val url = PushPrefs.url(this).trimEnd('/')
        val token = PushPrefs.clientToken(this)

        if (url.isBlank() || token.isBlank()) {
            stopSelf()
            return
        }

        connecting = true

        try {
            val request = Request.Builder()
                .url(url.replaceFirst("http", "ws") + "/stream")
                .header("X-Gotify-Key", token)
                .build()

            socket = wsClient.newWebSocket(request, listener)
        } catch (_: Exception) {
            connecting = false
            scheduleReconnect()
        }
    }

    private fun scheduleReconnect() {
        if (stopped) return
        main.postDelayed({ connect() }, backoffMs)
        backoffMs = Math.min(backoffMs * 2, 60_000L)
    }

    private val listener = object : WebSocketListener() {
        override fun onOpen(webSocket: WebSocket, response: Response) {
            connecting = false
            backoffMs = 2_000L
            fetchMissed()
        }

        override fun onMessage(webSocket: WebSocket, text: String) {
            try {
                handle(JSONObject(text))
            } catch (_: Exception) {
            }
        }

        override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
            webSocket.close(1000, null)
        }

        override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
            main.post {
                socket = null
                connecting = false
                scheduleReconnect()
            }
        }

        override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
            val code = response?.code ?: 0

            main.post {
                socket = null
                connecting = false

                if ((code == 401 || code == 403) && !reRegistered) {
                    // توکن Gotify باطل شده (مثلاً دیتابیس Gotify پاک شده): حساب اعلان از نو ساخته می‌شود
                    reRegistered = true
                    reRegister()
                } else {
                    scheduleReconnect()
                }
            }
        }
    }

    private fun reRegister() {
        val session = PushPrefs.sessionToken(this)

        if (session.isBlank()) {
            stopSelf()
            return
        }

        ApiClient.registerPush(session, true) { result ->
            result.onSuccess { reg ->
                PushPrefs.saveRegistration(this, reg.url, reg.clientToken)
                backoffMs = 2_000L
                connect()
            }

            result.onFailure {
                scheduleReconnect()
            }
        }
    }

    /** پیام‌هایی که وقتی گوشی آفلاین بود رسیده‌اند. */
    private fun fetchMissed() {
        val url = PushPrefs.url(this).trimEnd('/')
        val token = PushPrefs.clientToken(this)
        if (url.isBlank() || token.isBlank()) return

        val request = Request.Builder()
            .url("$url/message?limit=50")
            .header("X-Gotify-Key", token)
            .build()

        restClient.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: java.io.IOException) {}

            override fun onResponse(call: okhttp3.Call, response: Response) {
                response.use {
                    try {
                        val body = it.body?.string() ?: return
                        val array = JSONObject(body).optJSONArray("messages") ?: return
                        val items = mutableListOf<JSONObject>()
                        for (i in 0 until array.length()) {
                            array.optJSONObject(i)?.let { item -> items.add(item) }
                        }
                        items.sortedBy { item -> item.optLong("id") }.forEach { item -> handle(item) }
                    } catch (_: Exception) {
                    }
                }
            }
        })
    }

    private fun handle(json: JSONObject) {
        val id = json.optLong("id")
        val last = PushPrefs.lastMessageId(this)

        if (id in 1..last) {
            deleteRemote(id)
            return
        }

        val vyro = json.optJSONObject("extras")?.optJSONObject("vyro")

        if (vyro != null) {
            Notifier.show(
                this,
                PushMessage(
                    chatId = vyro.optInt("chat_id"),
                    chatType = vyro.optString("chat_type", "private"),
                    chatTitle = vyro.optString("chat_title", json.optString("title")),
                    senderName = vyro.optString("sender_name", json.optString("title")),
                    msgType = vyro.optString("msg_type", "text"),
                    text = vyro.optString("text", json.optString("message"))
                )
            )
        }

        if (id > 0) {
            PushPrefs.setLastMessageId(this, id)
            deleteRemote(id)
        }
    }

    /** پیام بعد از نمایش از Gotify پاک می‌شود تا دیتابیس آن بزرگ نشود. */
    private fun deleteRemote(id: Long) {
        val url = PushPrefs.url(this).trimEnd('/')
        val token = PushPrefs.clientToken(this)
        if (url.isBlank() || token.isBlank()) return

        val request = Request.Builder()
            .url("$url/message/$id")
            .header("X-Gotify-Key", token)
            .delete()
            .build()

        restClient.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: java.io.IOException) {}
            override fun onResponse(call: okhttp3.Call, response: Response) {
                response.close()
            }
        })
    }
}

/** بعد از روشن‌شدن گوشی یا به‌روزرسانی برنامه، اتصال اعلان را دوباره برقرار می‌کند. */
class PushBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            if (PushPrefs.shouldRun(context)) PushService.start(context)
        }
    }
}
