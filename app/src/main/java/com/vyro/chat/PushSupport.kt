package com.vyro.chat

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Network
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.Person
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject
import java.util.concurrent.TimeUnit

// ======================================================================
//  اعلان پیام‌ها از طریق Gotify (بدون اعلان دائمی)
//  • برنامه باز است: اتصال لحظه‌ای (WebSocket) به Gotify → اعلان فوری
//  • برنامه به پس‌زمینه رفت: اتصال قطع می‌شود
//  • برنامه بسته است: WorkManager هر ۱۵ دقیقه (یا دیرتر، بسته به محدودیت باتری) سرور را بررسی می‌کند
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
                val remaining = system.activeNotifications.count { it.id >= CHAT_ID_BASE }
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

/**
 * دریافت و نمایش پیام‌های Gotify؛ هم برای اتصال لحظه‌ای و هم برای بررسی دوره‌ای (WorkManager).
 */
internal object PushProcessor {
    private val lock = Any()

    val rest: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    /** یک پیام Gotify را (فقط یک‌بار) اعلان می‌کند و بعد از Gotify پاک می‌کند. */
    fun handle(context: Context, json: JSONObject, blockingDelete: Boolean = false) {
        synchronized(lock) {
            val id = json.optLong("id")
            val last = PushPrefs.lastMessageId(context)

            if (id in 1..last) {
                deleteRemote(context, id, blockingDelete)
                return
            }

            val vyro = json.optJSONObject("extras")?.optJSONObject("vyro")

            if (vyro != null) {
                Notifier.show(
                    context,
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
                PushPrefs.setLastMessageId(context, id)
                deleteRemote(context, id, blockingDelete)
            }
        }
    }

    private fun authorized(context: Context, path: String): Request.Builder? {
        val url = PushPrefs.url(context).trimEnd('/')
        val token = PushPrefs.clientToken(context)
        if (url.isBlank() || token.isBlank()) return null

        return Request.Builder().url(url + path).header("X-Gotify-Key", token)
    }

    /** پیام بعد از نمایش از Gotify پاک می‌شود تا دیتابیس آن بزرگ نشود. */
    fun deleteRemote(context: Context, id: Long, blocking: Boolean = false) {
        val request = authorized(context, "/message/$id")?.delete()?.build() ?: return

        if (blocking) {
            try {
                rest.newCall(request).execute().close()
            } catch (_: Exception) {
            }
        } else {
            rest.newCall(request).enqueue(object : okhttp3.Callback {
                override fun onFailure(call: okhttp3.Call, e: java.io.IOException) {}
                override fun onResponse(call: okhttp3.Call, response: Response) {
                    response.close()
                }
            })
        }
    }

    private fun handleBody(context: Context, body: String, blocking: Boolean) {
        val array = JSONObject(body).optJSONArray("messages") ?: return
        val items = mutableListOf<JSONObject>()

        for (i in 0 until array.length()) {
            array.optJSONObject(i)?.let { items.add(it) }
        }

        items.sortedBy { it.optLong("id") }.forEach { handle(context, it, blocking) }
    }

    /** پیام‌های جامانده را می‌گیرد (برای WorkManager؛ باید روی ترد پس‌زمینه صدا زده شود). */
    fun fetchPendingBlocking(context: Context) {
        val request = authorized(context, "/message?limit=50")?.build() ?: return

        rest.newCall(request).execute().use { response ->
            if (response.isSuccessful) {
                handleBody(context, response.body?.string() ?: return, true)
            }
        }
    }

    /** پیام‌های جامانده را می‌گیرد (بعد از برقراری اتصال لحظه‌ای). */
    fun fetchPendingAsync(context: Context) {
        val request = authorized(context, "/message?limit=50")?.build() ?: return

        rest.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: java.io.IOException) {}

            override fun onResponse(call: okhttp3.Call, response: Response) {
                response.use {
                    try {
                        if (it.isSuccessful) handleBody(context, it.body?.string() ?: return, false)
                    } catch (_: Exception) {
                    }
                }
            }
        })
    }
}

/**
 * اتصال لحظه‌ای به Gotify؛ فقط وقتی برنامه روی صفحه است برقرار می‌ماند
 * (بدون سرویس و بدون اعلان دائمی).
 */
internal object PushConnection {
    private val main = Handler(Looper.getMainLooper())
    private var appContext: Context? = null
    private var socket: WebSocket? = null
    private var active = false
    private var connecting = false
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

    /** روی ترد اصلی صدا زده شود (onStart). */
    fun start(context: Context) {
        val app = context.applicationContext
        if (active || !PushPrefs.shouldRun(app)) return

        appContext = app
        active = true
        backoffMs = 2_000L
        registerNetworkCallback(app)
        connect()
    }

    /** روی ترد اصلی صدا زده شود (onStop). */
    fun stop() {
        active = false
        connecting = false
        main.removeCallbacksAndMessages(null)
        socket?.cancel()
        socket = null

        val app = appContext
        networkCallback?.let {
            try {
                (app?.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager)
                    ?.unregisterNetworkCallback(it)
            } catch (_: Exception) {
            }
        }
        networkCallback = null
    }

    private fun registerNetworkCallback(context: Context) {
        if (networkCallback != null) return

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                // اینترنت برگشت: بدون انتظار دوباره وصل می‌شویم
                main.post {
                    if (active && socket == null && !connecting) {
                        backoffMs = 2_000L
                        connect()
                    }
                }
            }
        }

        try {
            (context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager)
                .registerDefaultNetworkCallback(callback)
            networkCallback = callback
        } catch (_: Exception) {
        }
    }

    private fun connect() {
        val app = appContext ?: return
        if (!active || socket != null || connecting) return

        val url = PushPrefs.url(app).trimEnd('/')
        val token = PushPrefs.clientToken(app)
        if (url.isBlank() || token.isBlank()) return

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
        if (!active) return
        main.postDelayed({ connect() }, backoffMs)
        backoffMs = Math.min(backoffMs * 2, 60_000L)
    }

    private val listener = object : WebSocketListener() {
        override fun onOpen(webSocket: WebSocket, response: Response) {
            main.post {
                connecting = false
                backoffMs = 2_000L
            }
            appContext?.let { PushProcessor.fetchPendingAsync(it) }
        }

        override fun onMessage(webSocket: WebSocket, text: String) {
            val app = appContext ?: return
            try {
                PushProcessor.handle(app, JSONObject(text))
            } catch (_: Exception) {
            }
        }

        override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
            webSocket.close(1000, null)
        }

        override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
            main.post {
                if (socket === webSocket) socket = null
                connecting = false
                scheduleReconnect()
            }
        }

        override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
            val code = response?.code ?: 0

            main.post {
                if (socket === webSocket) socket = null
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
        val app = appContext ?: return
        val session = PushPrefs.sessionToken(app)
        if (session.isBlank()) return

        ApiClient.registerPush(session, true) { result ->
            result.onSuccess { reg ->
                PushPrefs.saveRegistration(app, reg.url, reg.clientToken)
                backoffMs = 2_000L
                connect()
            }

            result.onFailure {
                scheduleReconnect()
            }
        }
    }
}

/** وقتی برنامه بسته است، هر ۱۵ دقیقه (حداقل بازه‌ی اندروید) پیام‌های جدید را می‌گیرد. */
class PushWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val app = applicationContext

        if (!PushPrefs.shouldRun(app)) return Result.success()

        // برنامه روی صفحه است و اتصال لحظه‌ای کار را انجام می‌دهد
        if (AppState.appVisible) return Result.success()

        return try {
            PushProcessor.fetchPendingBlocking(app)
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}

/** مدیریت ثبت‌نام اعلان و روشن/خاموش‌کردن اتصال و بررسی دوره‌ای. */
internal object PushManager {
    private const val WORK_NAME = "vyro_push_poll"

    /** بعد از ورود به حساب: حساب اعلان را از سرور می‌گیرد و اعلان‌ها را فعال می‌کند. */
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

    /** بر اساس تنظیمات: بررسی دوره‌ای را برنامه‌ریزی/لغو می‌کند و اتصال لحظه‌ای را وصل/قطع می‌کند. */
    fun applyState(context: Context) {
        val app = context.applicationContext
        val main = Handler(Looper.getMainLooper())

        if (PushPrefs.shouldRun(app)) {
            val request = PeriodicWorkRequest.Builder(PushWorker::class.java, 15, TimeUnit.MINUTES)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .build()

            WorkManager.getInstance(app).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )

            if (AppState.appVisible) main.post { PushConnection.start(app) }
        } else {
            WorkManager.getInstance(app).cancelUniqueWork(WORK_NAME)
            main.post { PushConnection.stop() }
        }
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
        WorkManager.getInstance(app).cancelUniqueWork(WORK_NAME)
        Handler(Looper.getMainLooper()).post { PushConnection.stop() }
        PushPrefs.clearRegistration(app)
        Notifier.clearAll(app)
    }
}
