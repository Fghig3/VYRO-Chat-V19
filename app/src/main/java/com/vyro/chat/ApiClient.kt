
package com.vyro.chat

import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object ApiClient {

    private const val BASE_URL =
        "https://5.144.133.108/vyro-api/"

    private val mainHandler = Handler(Looper.getMainLooper())

    data class LoginResult(
        val token: String,
        val userId: Int,
        val username: String,
        val displayName: String
    )

    data class ChatInfo(
        val id: Int,
        val type: String,
        val title: String,
        val otherUserId: Int?,
        val otherUsername: String?,
        val lastMessage: String?,
        val lastMessageType: String?,
        val lastSenderId: Int?,
        val lastMessageAt: String?,
        val lastMessageDeleted: Boolean,
        val lastSenderName: String?,
        val memberCount: Int,
        val avatarUrl: String? = null,
        val otherUserAvatarUrl: String? = null,
        val unreadCount: Int = 0,
        val otherUserIsOnline: Boolean? = null,
        val otherUserLastSeen: String? = null,
        val otherUserLastSeenBucket: String? = null,
        val isMuted: Boolean = false,
        val mutedUntil: String? = null,
        val isSaved: Boolean = false
    )

    data class ChatMessage(
        val id: Int,
        val chatId: Int,
        val senderId: Int,
        val senderName: String,
        val messageType: String,
        val content: String,
        val fileUrl: String?,
        val replyTo: Int?,
        val isEdited: Boolean,
        val isDeleted: Boolean,
        val createdAt: String,
        val receiptStatus: String = "none",
        val replySenderId: Int? = null,
        val replySenderName: String? = null,
        val replyType: String? = null,
        val replyContent: String? = null,
        val replyDeleted: Boolean = false,
        val forwardedFromName: String? = null
    )

    data class UserProfile(
        val username: String,
        val displayName: String,
        val phone: String?,
        val avatarUrl: String?,
        val bio: String?,
        val publicUsername: String? = null
    )

    data class PublicUserProfile(
        val id: Int,
        val username: String,
        val displayName: String,
        val phone: String?,
        val avatarUrl: String?,
        val bio: String?,
        val isOnline: Boolean? = null,
        val lastSeen: String? = null,
        val isBlockedByMe: Boolean = false,
        val publicUsername: String? = null
    )

    data class InviteLink(
        val url: String,
        val appLink: String,
        val expiresAt: String
    )

    data class InvitePreview(
        val chatId: Int,
        val title: String,
        val avatarUrl: String?,
        val memberCount: Int,
        val expiresAt: String?,
        val alreadyMember: Boolean
    )

    data class SearchUser(
        val id: Int,
        val username: String,
        val displayName: String,
        val avatarUrl: String?,
        val bio: String?,
        val matchedPhone: String? = null
    )

    data class GroupMember(
        val id: Int,
        val displayName: String,
        val avatarUrl: String?,
        val role: String,
        val isOnline: Boolean? = null,
        val lastSeen: String? = null
    )

    data class GroupInfo(
        val id: Int,
        val title: String,
        val description: String?,
        val avatarUrl: String?,
        val myRole: String,
        val members: List<GroupMember>
    )

    data class UserSettings(
        val onlineVisible: Boolean = true,
        val lastSeenVisible: Boolean = true,
        val avatarVisible: Boolean = true,
        val phoneVisible: Boolean = false,
        val onlineVisibility: String = "everyone",
        val lastSeenVisibility: String = "everyone",
        val avatarVisibility: String = "everyone",
        val phoneVisibility: String = "nobody",
        val bioVisibility: String = "everyone",
        val autoDownloadMedia: Boolean = true,
        val saveReceivedMedia: Boolean = false,
        val confirmDeleteChat: Boolean = true
    )

    private fun nullableInt(
        json: JSONObject,
        key: String
    ): Int? {
        val value = json.opt(key)

        return if (
            value == null ||
            value == JSONObject.NULL
        ) {
            null
        } else {
            value.toString().toIntOrNull()
        }
    }

    private fun nullableString(
        json: JSONObject,
        key: String
    ): String? {
        val value = json.opt(key)

        return if (
            value == null ||
            value == JSONObject.NULL ||
            value.toString().isBlank() ||
            value.toString() == "null"
        ) {
            null
        } else {
            value.toString()
        }
    }

    private fun request(
        url: String,
        method: String,
        token: String? = null,
        body: JSONObject? = null
    ): JSONObject {

        val connection =
            URL(url).openConnection() as HttpURLConnection

        try {
            connection.requestMethod = method
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            connection.setRequestProperty(
                "Accept",
                "application/json"
            )

            if (token != null) {
                connection.setRequestProperty(
                    "Authorization",
                    "Bearer $token"
                )
            }

            if (body != null) {
                connection.doOutput = true

                connection.setRequestProperty(
                    "Content-Type",
                    "application/json; charset=UTF-8"
                )

                connection.outputStream.use {
                    it.write(
                        body.toString().toByteArray(Charsets.UTF_8)
                    )
                }
            }

            val responseCode = connection.responseCode

            val stream =
                if (responseCode in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

            val responseText = stream
                ?.bufferedReader()
                ?.use { it.readText() } ?: ""

            val json = JSONObject(responseText)

            if (responseCode !in 200..299) {
                throw Exception(
                    json.optString(
                        "message",
                        "خطا در ارتباط با سرور"
                    )
                )
            }

            if (!json.optBoolean("success", true)) {
                throw Exception(
                    json.optString(
                        "message",
                        "درخواست ناموفق بود"
                    )
                )
            }

            return json

        } finally {
            connection.disconnect()
        }
    }

    // ثبت نام کاربر جدید
    fun register(
        phone: String,
        displayName: String,
        password: String,
        publicUsername: String = "",
        callback: (Result<Boolean>) -> Unit
    ) {
        Thread {
            try {
                val body = JSONObject().apply {
                    put("phone", phone.trim())
                    put("display_name", displayName.trim())
                    put("password", password)
                    if (publicUsername.isNotBlank()) {
                        put("username", publicUsername.trim().removePrefix("@"))
                    }
                }

                request(
                    BASE_URL + "register.php",
                    "POST",
                    body = body
                )

                mainHandler.post {
                    callback(Result.success(true))
                }

            } catch (e: Exception) {
                mainHandler.post {
                    callback(Result.failure(e))
                }
            }
        }.start()
    }

    // ورود به حساب کاربری
    fun login(
        phone: String,
        password: String,
        callback: (Result<LoginResult>) -> Unit
    ) {
        Thread {
            try {
                val body = JSONObject().apply {
                    put("phone", phone.trim())
                    put("password", password)
                }

                val json = request(
                    BASE_URL + "login.php",
                    "POST",
                    body = body
                )

                val data = json.optJSONObject("data")
                    ?: throw Exception(
                        "اطلاعات ورود از سرور دریافت نشد"
                    )

                val user = data.optJSONObject("user")
                    ?: throw Exception(
                        "اطلاعات کاربر موجود نیست"
                    )

                val result = LoginResult(
                    token = data.getString("token"),
                    userId = user.getInt("id"),
                    username = "",
                    displayName = user.getString("display_name")
                )

                mainHandler.post {
                    callback(Result.success(result))
                }

            } catch (e: Exception) {
                mainHandler.post {
                    callback(Result.failure(e))
                }
            }
        }.start()
    }

    // دریافت گفتگوها
    fun getChats(
        token: String,
        callback: (Result<List<ChatInfo>>) -> Unit
    ) {
        Thread {
            try {
                val json = request(
                    BASE_URL + "get_chats.php",
                    "GET",
                    token
                )

                val data =
                    json.optJSONArray("chats") ?: JSONArray()

                val chats = mutableListOf<ChatInfo>()

                for (i in 0 until data.length()) {
                    val item = data.getJSONObject(i)

                    val chat = ChatInfo(
                        id = item.optInt("id"),
                        type = item.optString("type"),
                        title = item.optString("title"),

                        otherUserId = nullableInt(
                            item,
                            "other_user_id"
                        ),

                        otherUsername = null,

                        lastMessage = nullableString(
                            item,
                            "last_message"
                        ),

                        lastMessageType = nullableString(
                            item,
                            "last_message_type"
                        ),

                        lastSenderId = nullableInt(
                            item,
                            "last_sender_id"
                        ),

                        lastMessageAt = nullableString(
                            item,
                            "last_message_at"
                        ),

                        lastMessageDeleted =
                            item.optInt("last_message_deleted") == 1,

                        lastSenderName = nullableString(
                            item,
                            "last_sender_name"
                        ),

                        memberCount = item.optInt("member_count"),

                        avatarUrl = nullableString(
                            item,
                            "avatar_url"
                        ),

                        otherUserAvatarUrl = nullableString(
                            item,
                            "other_user_avatar_url"
                        ),
                        unreadCount = item.optInt("unread_count", 0).coerceAtLeast(0),
                        otherUserIsOnline = if (item.has("other_user_is_online") && !item.isNull("other_user_is_online")) item.optBoolean("other_user_is_online") else null,
                        otherUserLastSeen = nullableString(item, "other_user_last_seen"),
                        otherUserLastSeenBucket = nullableString(item, "other_user_last_seen_bucket"),
                        isMuted = item.optInt("is_muted", 0) == 1,
                        mutedUntil = nullableString(item, "muted_until"),
                        isSaved = item.optInt("is_saved", 0) == 1
                    )

                    if (
                        chat.type != "private" ||
                        chat.memberCount >= 2 ||
                        chat.isSaved
                    ) {
                        chats.add(chat)
                    }
                }

                // «پیام‌های ذخیره‌شده» همیشه اول فهرست (ترتیب بقیه حفظ می‌شود)
                val ordered = chats.sortedByDescending { it.isSaved }

                mainHandler.post {
                    callback(Result.success(ordered))
                }

            } catch (e: Exception) {
                mainHandler.post {
                    callback(Result.failure(e))
                }
            }
        }.start()
    }

    fun markRead(
        token: String,
        chatId: Int,
        callback: (Result<Unit>) -> Unit = {}
    ) {
        Thread {
            try {
                val body = JSONObject().put("chat_id", chatId)
                request(BASE_URL + "mark_read.php", "POST", token, body)
                mainHandler.post { callback(Result.success(Unit)) }
            } catch (e: Exception) {
                mainHandler.post { callback(Result.failure(e)) }
            }
        }.start()
    }

    // نتیجه‌ی همگام‌سازی پیام‌ها: پیام‌های دریافتی + (در حالت افزایشی) فهرست پیام‌های فعلی
    data class MessageSync(
        val messages: List<ChatMessage>,
        val incremental: Boolean,
        val visibleReceipts: Map<Int, String>?
    )

    private fun parseMessage(item: JSONObject): ChatMessage = ChatMessage(
        id = item.optInt("id"),
        chatId = item.optInt("chat_id"),
        senderId = item.optInt("sender_id"),
        senderName = item.optString("sender_name"),
        messageType = item.optString("message_type"),
        content = item.optString("content"),
        fileUrl = nullableString(item, "file_url"),
        replyTo = nullableInt(item, "reply_to"),
        isEdited = item.optInt("is_edited") == 1,
        isDeleted = item.optInt("is_deleted") == 1,
        createdAt = item.optString("created_at"),
        receiptStatus = item.optString("receipt_status", "none"),
        replySenderId = nullableInt(item, "reply_sender_id"),
        replySenderName = nullableString(item, "reply_sender_name"),
        replyType = nullableString(item, "reply_type"),
        replyContent = nullableString(item, "reply_content"),
        replyDeleted = item.optInt("reply_deleted", 0) == 1,
        forwardedFromName = nullableString(item, "forwarded_from_name")
    )

    fun messageToJson(m: ChatMessage): JSONObject = JSONObject()
        .put("id", m.id)
        .put("chat_id", m.chatId)
        .put("sender_id", m.senderId)
        .put("sender_name", m.senderName)
        .put("message_type", m.messageType)
        .put("content", m.content)
        .put("file_url", m.fileUrl ?: JSONObject.NULL)
        .put("reply_to", m.replyTo ?: JSONObject.NULL)
        .put("is_edited", if (m.isEdited) 1 else 0)
        .put("is_deleted", if (m.isDeleted) 1 else 0)
        .put("created_at", m.createdAt)
        .put("receipt_status", m.receiptStatus)
        .put("reply_sender_id", m.replySenderId ?: JSONObject.NULL)
        .put("reply_sender_name", m.replySenderName ?: JSONObject.NULL)
        .put("reply_type", m.replyType ?: JSONObject.NULL)
        .put("reply_content", m.replyContent ?: JSONObject.NULL)
        .put("reply_deleted", if (m.replyDeleted) 1 else 0)
        .put("forwarded_from_name", m.forwardedFromName ?: JSONObject.NULL)

    fun messageFromJson(item: JSONObject): ChatMessage = parseMessage(item)

    // دریافت پیام‌های گفتگو؛ با afterId فقط پیام‌های جدید/ویرایش‌شده می‌آیند
    fun syncMessages(
        token: String,
        chatId: Int,
        afterId: Int,
        callback: (Result<MessageSync>) -> Unit
    ) {
        Thread {
            try {
                val json = request(
                    BASE_URL + "get_messages.php?chat_id=$chatId" +
                        (if (afterId > 0) "&after_id=$afterId" else ""),
                    "GET",
                    token
                )

                val data = json.optJSONArray("data") ?: JSONArray()
                val messages = mutableListOf<ChatMessage>()
                for (i in 0 until data.length()) {
                    messages.add(parseMessage(data.getJSONObject(i)))
                }

                val visibleArray = json.optJSONArray("visible")
                val receipts: Map<Int, String>? = if (visibleArray != null) {
                    val map = LinkedHashMap<Int, String>()
                    for (i in 0 until visibleArray.length()) {
                        val row = visibleArray.getJSONObject(i)
                        map[row.optInt("id")] = row.optString("receipt_status", "none")
                    }
                    map
                } else null

                val result = MessageSync(
                    messages = messages,
                    incremental = json.optBoolean("incremental", false) && receipts != null,
                    visibleReceipts = receipts
                )

                mainHandler.post { callback(Result.success(result)) }

            } catch (e: Exception) {
                mainHandler.post { callback(Result.failure(e)) }
            }
        }.start()
    }

    // دریافت کامل پیام‌های گفتگو (سازگار با کد قدیمی)
    fun getMessages(
        token: String,
        chatId: Int,
        callback: (Result<List<ChatMessage>>) -> Unit
    ) {
        syncMessages(token, chatId, 0) { result ->
            callback(result.map { it.messages })
        }
    }

    // ارسال پیام متنی
    fun sendMessage(
        token: String,
        chatId: Int,
        content: String,
        replyTo: Int? = null,
        callback: (Result<Boolean>) -> Unit
    ) {
        Thread {
            try {
                if (content.isBlank()) {
                    throw Exception(
                        "متن پیام نمی‌تواند خالی باشد"
                    )
                }

                val body = JSONObject().apply {
                    put("chat_id", chatId)
                    put("content", content)
                    if (replyTo != null && replyTo > 0) put("reply_to", replyTo)
                }

                request(
                    BASE_URL + "send_message.php",
                    "POST",
                    token,
                    body
                )

                mainHandler.post {
                    callback(Result.success(true))
                }

            } catch (e: Exception) {
                mainHandler.post {
                    callback(Result.failure(e))
                }
            }
        }.start()
    }

    // ارسال عکس یا فایل (multipart) به send_attachment.php
    fun sendAttachment(
        token: String,
        chatId: Int,
        fileName: String,
        mimeType: String,
        fileBytes: ByteArray,
        caption: String,
        replyTo: Int? = null,
        kind: String = "",
        thumb: ByteArray? = null,
        width: Int = 0,
        height: Int = 0,
        durationMs: Long = 0L,
        onProgress: ((Float) -> Unit)? = null,
        callback: (Result<Boolean>) -> Unit
    ) {
        Thread {
            try {
                if (chatId <= 0) {
                    throw Exception("شناسه گفتگو معتبر نیست")
                }

                if (fileBytes.isEmpty()) {
                    throw Exception("فایل خالی است")
                }

                if (fileBytes.size > MAX_ATTACHMENT_BYTES) {
                    throw Exception("حجم فایل نباید بیشتر از ۲۵ مگابایت باشد")
                }

                val messageType =
                    if (mimeType.startsWith("image/")) "image" else "file"

                val progressCallback = onProgress
                val forwarder: ((Float) -> Unit)? = if (progressCallback == null) {
                    null
                } else {
                    fun(p: Float) {
                        mainHandler.post { progressCallback(p) }
                    }
                }

                val mediaFields = HashMap<String, String>()
                if (width > 0 && height > 0) {
                    mediaFields["width"] = width.toString()
                    mediaFields["height"] = height.toString()
                }
                if (durationMs > 0L) mediaFields["duration_ms"] = durationMs.toString()

                postMultipart(
                    endpoint = "send_attachment.php",
                    token = token,
                    fileField = "file",
                    fileName = fileName,
                    mimeType = mimeType,
                    fileBytes = fileBytes,
                    fields = mapOf(
                        "chat_id" to chatId.toString(),
                        "message_type" to messageType,
                        "content" to caption,
                        "file_name" to fileName
                    ) + (if (kind.isNotBlank()) mapOf("kind" to kind) else emptyMap()) + (if (replyTo != null && replyTo > 0) mapOf("reply_to" to replyTo.toString()) else emptyMap()) + mediaFields,
                    extraFileField = if (thumb != null) "thumb" else null,
                    extraFileName = "thumb.jpg",
                    extraMime = "image/jpeg",
                    extraBytes = thumb,
                    onProgress = forwarder
                )

                mainHandler.post {
                    callback(Result.success(true))
                }

            } catch (e: Exception) {
                mainHandler.post {
                    callback(Result.failure(e))
                }
            }
        }.start()
    }

    // ارسال پیام به یک یا چند گفتگوی دیگر (با/بدون نام فرستنده اصلی)
    fun forwardMessage(
        token: String,
        messageId: Int,
        chatIds: List<Int>,
        showSender: Boolean,
        callback: (Result<Int>) -> Unit
    ) {
        Thread {
            try {
                val ids = JSONArray()
                chatIds.distinct().forEach { ids.put(it) }

                val body = JSONObject()
                    .put("message_id", messageId)
                    .put("chat_ids", ids)
                    .put("show_sender", showSender)

                val json = request(BASE_URL + "forward_message.php", "POST", token, body)
                val sent = json.optInt("sent", 0)

                mainHandler.post { callback(Result.success(sent)) }
            } catch (e: Exception) {
                mainHandler.post { callback(Result.failure(e)) }
            }
        }.start()
    }

    // پیام سیستمی گروه (مثل تلگرام): added | removed | left | joined | cancel_left
    // خطا در این درخواست نباید عملیات اصلی را خراب کند، پس callback اختیاری است.
    fun postGroupEvent(
        token: String,
        chatId: Int,
        event: String,
        userIds: List<Int> = emptyList(),
        callback: (Result<Boolean>) -> Unit = {}
    ) {
        Thread {
            try {
                val body = JSONObject()
                    .put("chat_id", chatId)
                    .put("event", event)

                if (userIds.isNotEmpty()) {
                    val ids = JSONArray()
                    userIds.distinct().forEach { ids.put(it) }
                    body.put("user_ids", ids)
                }

                request(BASE_URL + "group_event.php", "POST", token, body)

                mainHandler.post { callback(Result.success(true)) }
            } catch (e: Exception) {
                mainHandler.post { callback(Result.failure(e)) }
            }
        }.start()
    }

    // ویرایش پیام
    fun editMessage(
        token: String,
        messageId: Int,
        content: String,
        callback: (Result<Boolean>) -> Unit
    ) {
        Thread {
            try {
                if (content.isBlank()) {
                    throw Exception(
                        "متن پیام نمی‌تواند خالی باشد"
                    )
                }

                val body = JSONObject().apply {
                    put("message_id", messageId)
                    put("content", content)
                }

                request(
                    BASE_URL + "edit_message.php",
                    "POST",
                    token,
                    body
                )

                mainHandler.post {
                    callback(Result.success(true))
                }

            } catch (e: Exception) {
                mainHandler.post {
                    callback(Result.failure(e))
                }
            }
        }.start()
    }

    // حذف پیام
    fun deleteMessage(
        token: String,
        messageId: Int,
        deleteForEveryone: Boolean,
        callback: (Result<Boolean>) -> Unit
    ) {
        Thread {
            try {
                val body = JSONObject().apply {
                    put("message_id", messageId)
                    put("delete_for_everyone", deleteForEveryone)
                }

                request(
                    BASE_URL + "delete_message.php",
                    "POST",
                    token,
                    body
                )

                mainHandler.post {
                    callback(Result.success(true))
                }

            } catch (e: Exception) {
                mainHandler.post {
                    callback(Result.failure(e))
                }
            }
        }.start()
    }

    // پاک‌کردن تاریخچه فقط برای حساب فعلی
    fun clearChatHistory(
        token: String,
        chatId: Int,
        callback: (Result<Boolean>) -> Unit
    ) {
        Thread {
            try {
                val body = JSONObject().put("chat_id", chatId)
                request(BASE_URL + "clear_chat_history.php", "POST", token, body)
                mainHandler.post { callback(Result.success(true)) }
            } catch (e: Exception) {
                mainHandler.post { callback(Result.failure(e)) }
            }
        }.start()
    }

    // مسدودکردن کاربر
    fun blockUser(
        token: String,
        userId: Int,
        callback: (Result<Boolean>) -> Unit
    ) {
        Thread {
            try {
                if (userId <= 0) throw Exception("شناسه کاربر معتبر نیست")
                val body = JSONObject()
                    .put("user_id", userId)
                    .put("action", "block")
                request(BASE_URL + "blocked_users.php", "POST", token, body)
                mainHandler.post { callback(Result.success(true)) }
            } catch (e: Exception) {
                mainHandler.post { callback(Result.failure(e)) }
            }
        }.start()
    }

    // اعلام حضور کاربر (ضربان هر چند ثانیه) و خروج
    data class PushRegistration(
        val url: String,
        val clientToken: String,
        val enabled: Boolean
    )

    // ثبت‌نام اعلان: سرور حساب Gotify کاربر را می‌سازد و آدرس + توکن اتصال را برمی‌گرداند
    fun registerPush(
        token: String,
        reset: Boolean,
        callback: (Result<PushRegistration>) -> Unit
    ) {
        Thread {
            try {
                val body = JSONObject()
                    .put("action", "register")
                    .put("reset", reset)

                val json = request(BASE_URL + "push_register.php", "POST", token, body)
                val push = json.getJSONObject("push")

                val result = PushRegistration(
                    url = push.getString("url"),
                    clientToken = push.getString("client_token"),
                    enabled = push.optBoolean("enabled", true)
                )

                mainHandler.post { callback(Result.success(result)) }
            } catch (e: Exception) {
                mainHandler.post { callback(Result.failure(e)) }
            }
        }.start()
    }

    // روشن/خاموش‌کردن کامل اعلان برای این حساب (سرور دیگر پیامی به Gotify نمی‌فرستد)
    fun setPushEnabled(
        token: String,
        enabled: Boolean,
        callback: (Result<Boolean>) -> Unit = {}
    ) {
        Thread {
            try {
                val body = JSONObject()
                    .put("action", "set_enabled")
                    .put("enabled", enabled)

                request(BASE_URL + "push_register.php", "POST", token, body)
                mainHandler.post { callback(Result.success(true)) }
            } catch (e: Exception) {
                mainHandler.post { callback(Result.failure(e)) }
            }
        }.start()
    }

    // بی‌صدا کردن اعلان یک گفتگو: seconds = 0 فعال، -1 همیشه، عدد مثبت = مدت (ثانیه)
    fun muteChat(
        token: String,
        chatId: Int,
        seconds: Int,
        callback: (Result<Boolean>) -> Unit
    ) {
        Thread {
            try {
                val body = JSONObject()
                    .put("chat_id", chatId)
                    .put("seconds", seconds)

                request(BASE_URL + "mute_chat.php", "POST", token, body)
                mainHandler.post { callback(Result.success(true)) }
            } catch (e: Exception) {
                mainHandler.post { callback(Result.failure(e)) }
            }
        }.start()
    }

    fun setPresence(
        token: String,
        isOnline: Boolean,
        callback: (Result<Boolean>) -> Unit = {}
    ) {
        Thread {
            try {
                val body = JSONObject().put("is_online", isOnline)
                request(BASE_URL + "presence.php", "POST", token, body)
                mainHandler.post { callback(Result.success(true)) }
            } catch (e: Exception) {
                mainHandler.post { callback(Result.failure(e)) }
            }
        }.start()
    }

    // رفع مسدودی کاربر
    fun unblockUser(
        token: String,
        userId: Int,
        callback: (Result<Boolean>) -> Unit
    ) {
        Thread {
            try {
                if (userId <= 0) throw Exception("شناسه کاربر معتبر نیست")
                val body = JSONObject()
                    .put("user_id", userId)
                    .put("action", "unblock")
                request(BASE_URL + "blocked_users.php", "POST", token, body)
                mainHandler.post { callback(Result.success(true)) }
            } catch (e: Exception) {
                mainHandler.post { callback(Result.failure(e)) }
            }
        }.start()
    }

    // ساخت گفتگوی خصوصی با شناسه کاربر
    fun createPrivateChatById(
        token: String,
        targetUserId: Int,
        callback: (Result<Int>) -> Unit
    ) {
        Thread {
            try {
                if (targetUserId <= 0) {
                    throw Exception("شناسه مخاطب معتبر نیست")
                }

                val body = JSONObject().apply {
                    put("type", "private")
                    put("target_user_id", targetUserId)
                }

                val json = request(
                    BASE_URL + "create_chat.php",
                    "POST",
                    token,
                    body
                )

                val chatId = json.optInt("chat_id")
                if (chatId <= 0) {
                    throw Exception("شناسه گفتگو از سرور دریافت نشد")
                }

                mainHandler.post {
                    callback(Result.success(chatId))
                }
            } catch (e: Exception) {
                mainHandler.post {
                    callback(Result.failure(e))
                }
            }
        }.start()
    }

    // سازگاری موقت با صفحه‌های قدیمی؛ مقدار ورودی باید شناسه عددی باشد.
    fun createPrivateChat(
        token: String,
        targetUsername: String,
        callback: (Result<Int>) -> Unit
    ) {
        val targetUserId = targetUsername.trim().toIntOrNull()
        if (targetUserId == null) {
            mainHandler.post {
                callback(Result.failure(Exception("برای ساخت گفتگو باید شناسه عددی مخاطب ارسال شود")))
            }
            return
        }
        createPrivateChatById(token, targetUserId, callback)
    }

    // ساخت گروه با شناسه عددی اعضا
    fun createGroupByIds(
        token: String,
        title: String,
        memberIds: List<Int>,
        callback: (Result<Int>) -> Unit
    ) {
        Thread {
            try {
                val cleanMemberIds = memberIds
                    .filter { it > 0 }
                    .distinct()

                if (title.isBlank() || cleanMemberIds.isEmpty()) {
                    throw Exception("نام گروه و حداقل یک عضو معتبر لازم است")
                }

                val memberArray = JSONArray()
                cleanMemberIds.forEach { memberArray.put(it) }

                val body = JSONObject().apply {
                    put("type", "group")
                    put("title", title.trim())
                    put("member_ids", memberArray)
                }

                val json = request(
                    BASE_URL + "create_chat.php",
                    "POST",
                    token,
                    body
                )

                val chatId = json.optInt("chat_id")
                if (chatId <= 0) {
                    throw Exception("شناسه گروه از سرور دریافت نشد")
                }

                mainHandler.post {
                    callback(Result.success(chatId))
                }
            } catch (e: Exception) {
                mainHandler.post {
                    callback(Result.failure(e))
                }
            }
        }.start()
    }

    // سازگاری موقت با صفحه‌های قدیمی؛ اعضا باید به‌صورت شناسه عددی باشند.
    fun createGroup(
        token: String,
        title: String,
        members: List<String>,
        callback: (Result<Int>) -> Unit
    ) {
        val memberIds = members.mapNotNull { it.trim().toIntOrNull() }
        if (memberIds.size != members.size) {
            mainHandler.post {
                callback(Result.failure(Exception("اعضای گروه باید با شناسه عددی ارسال شوند")))
            }
            return
        }
        createGroupByIds(token, title, memberIds, callback)
    }

    // دریافت پروفایل کاربر خودمان
    fun getUserSettings(
        token: String,
        callback: (Result<UserSettings>) -> Unit
    ) {
        Thread {
            try {
                val json = request(BASE_URL + "user_settings.php", "GET", token)
                val data = json.optJSONObject("settings") ?: JSONObject()
                val onlineVisibility = data.optString("online_visibility").takeIf { it in setOf("nobody", "contacts", "everyone") }
                    ?: if (data.optBoolean("online_visible", true)) "everyone" else "nobody"
                val lastSeenVisibility = data.optString("last_seen_visibility").takeIf { it in setOf("nobody", "contacts", "everyone") }
                    ?: if (data.optBoolean("last_seen_visible", true)) "everyone" else "nobody"
                val avatarVisibility = data.optString("avatar_visibility").takeIf { it in setOf("nobody", "contacts", "everyone") }
                    ?: if (data.optBoolean("avatar_visible", true)) "everyone" else "nobody"
                val phoneVisibility = data.optString("phone_visibility").takeIf { it in setOf("nobody", "contacts", "everyone") }
                    ?: if (data.optBoolean("phone_visible", false)) "everyone" else "nobody"
                val bioVisibility = data.optString("bio_visibility").takeIf { it in setOf("nobody", "contacts", "everyone") } ?: "everyone"
                val settings = UserSettings(
                    onlineVisible = onlineVisibility != "nobody",
                    lastSeenVisible = lastSeenVisibility != "nobody",
                    avatarVisible = avatarVisibility != "nobody",
                    phoneVisible = phoneVisibility != "nobody",
                    onlineVisibility = onlineVisibility,
                    lastSeenVisibility = lastSeenVisibility,
                    avatarVisibility = avatarVisibility,
                    phoneVisibility = phoneVisibility,
                    bioVisibility = bioVisibility,
                    autoDownloadMedia = data.optBoolean("auto_download_media", true),
                    saveReceivedMedia = data.optBoolean("save_received_media", false),
                    confirmDeleteChat = data.optBoolean("confirm_delete_chat", true)
                )
                mainHandler.post { callback(Result.success(settings)) }
            } catch (e: Exception) {
                mainHandler.post { callback(Result.failure(e)) }
            }
        }.start()
    }

    fun updateUserSettings(
        token: String,
        settings: UserSettings,
        callback: (Result<Unit>) -> Unit
    ) {
        Thread {
            try {
                val body = JSONObject()
                    .put("online_visibility", if (settings.onlineVisible && settings.onlineVisibility == "nobody") "everyone" else if (settings.onlineVisible) settings.onlineVisibility else "nobody")
                    .put("last_seen_visibility", if (settings.lastSeenVisible && settings.lastSeenVisibility == "nobody") "everyone" else if (settings.lastSeenVisible) settings.lastSeenVisibility else "nobody")
                    .put("avatar_visibility", if (settings.avatarVisible && settings.avatarVisibility == "nobody") "everyone" else if (settings.avatarVisible) settings.avatarVisibility else "nobody")
                    .put("phone_visibility", if (settings.phoneVisible && settings.phoneVisibility == "nobody") "everyone" else if (settings.phoneVisible) settings.phoneVisibility else "nobody")
                    .put("bio_visibility", settings.bioVisibility)
                    // فیلدهای قدیمی برای سازگاری با نسخه‌های قبلی اپ
                    .put("online_visible", settings.onlineVisibility != "nobody")
                    .put("last_seen_visible", settings.lastSeenVisibility != "nobody")
                    .put("avatar_visible", settings.avatarVisibility != "nobody")
                    .put("phone_visible", settings.phoneVisibility != "nobody")
                    .put("auto_download_media", settings.autoDownloadMedia)
                    .put("save_received_media", settings.saveReceivedMedia)
                    .put("confirm_delete_chat", settings.confirmDeleteChat)
                request(BASE_URL + "user_settings.php", "POST", token, body)
                mainHandler.post { callback(Result.success(Unit)) }
            } catch (e: Exception) {
                mainHandler.post { callback(Result.failure(e)) }
            }
        }.start()
    }

    fun getProfile(
        token: String,
        callback: (Result<UserProfile>) -> Unit
    ) {
        Thread {
            try {
                val json = request(
                    BASE_URL + "get_profile.php",
                    "GET",
                    token
                )

                val profile = json
                    .getJSONObject("data")
                    .getJSONObject("profile")

                val result = UserProfile(
                    username = "",
                    displayName = profile.optString("display_name"),
                    phone = nullableString(profile, "phone"),
                    avatarUrl = nullableString(profile, "avatar_url"),
                    bio = nullableString(profile, "bio"),
                    publicUsername = nullableString(profile, "public_username")
                )

                mainHandler.post {
                    callback(Result.success(result))
                }

            } catch (e: Exception) {
                mainHandler.post {
                    callback(Result.failure(e))
                }
            }
        }.start()
    }

    private fun parsePublicProfile(profile: JSONObject): PublicUserProfile {
        return PublicUserProfile(
            id = profile.optInt("id"),
            username = "",
            displayName = profile.optString("display_name"),
            phone = nullableString(profile, "phone"),
            avatarUrl = nullableString(profile, "avatar_url"),
            bio = nullableString(profile, "bio"),
            isOnline = if (profile.has("is_online") && !profile.isNull("is_online")) profile.optBoolean("is_online") else null,
            lastSeen = nullableString(profile, "last_seen"),
            isBlockedByMe = profile.optBoolean("is_blocked_by_me", false),
            publicUsername = nullableString(profile, "public_username")
        )
    }

    // دریافت پروفایل عمومی با شناسه کاربر
    fun getPublicProfile(
        token: String,
        userId: Int,
        callback: (Result<PublicUserProfile>) -> Unit
    ) {
        Thread {
            try {
                if (userId <= 0) {
                    throw Exception("شناسه کاربر معتبر نیست")
                }

                val json = request(
                    BASE_URL + "get_public_profile.php?user_id=$userId",
                    "GET",
                    token
                )

                val result = parsePublicProfile(
                    json.getJSONObject("data").getJSONObject("profile")
                )

                mainHandler.post {
                    callback(Result.success(result))
                }
            } catch (e: Exception) {
                mainHandler.post {
                    callback(Result.failure(e))
                }
            }
        }.start()
    }

    // دریافت پروفایل عمومی با نام کاربری (@id)
    fun getPublicProfileByUsername(
        token: String,
        publicUsername: String,
        callback: (Result<PublicUserProfile>) -> Unit
    ) {
        Thread {
            try {
                val clean = publicUsername.trim().removePrefix("@")
                if (clean.isBlank()) {
                    throw Exception("نام کاربری را وارد کن")
                }

                val json = request(
                    BASE_URL + "get_public_profile.php?username=" +
                        URLEncoder.encode(clean, "UTF-8"),
                    "GET",
                    token
                )

                val result = parsePublicProfile(
                    json.getJSONObject("data").getJSONObject("profile")
                )

                mainHandler.post {
                    callback(Result.success(result))
                }
            } catch (e: Exception) {
                mainHandler.post {
                    callback(Result.failure(Exception(
                        if (e.message?.contains("not found", ignoreCase = true) == true)
                            "کاربری با این نام کاربری پیدا نشد"
                        else e.message ?: "جست‌وجوی کاربر ناموفق بود"
                    )))
                }
            }
        }.start()
    }

    // سازگاری موقت با فراخوانی‌های قدیمی؛ رشته ورودی باید شناسه عددی باشد.
    fun getPublicProfile(
        token: String,
        username: String,
        callback: (Result<PublicUserProfile>) -> Unit
    ) {
        val userId = username.trim().toIntOrNull()
        if (userId == null) {
            mainHandler.post {
                callback(Result.failure(Exception("پروفایل باید با شناسه عددی کاربر دریافت شود")))
            }
            return
        }
        getPublicProfile(token, userId, callback)
    }

    // تطبیق شماره‌های دفترچه تلفن با کاربران VYRO
    fun matchContacts(
        token: String,
        phones: List<String>,
        callback: (Result<List<SearchUser>>) -> Unit
    ) {
        Thread {
            try {
                val phoneArray = JSONArray()
                phones.map { it.trim() }
                    .filter { it.isNotBlank() }
                    .distinct()
                    .take(500)
                    .forEach { phoneArray.put(it) }

                val body = JSONObject().apply {
                    put("phones", phoneArray)
                }

                val json = request(
                    BASE_URL + "search_users.php",
                    "POST",
                    token,
                    body
                )

                val data = json
                    .optJSONObject("data")
                    ?.optJSONArray("users") ?: JSONArray()

                val users = mutableListOf<SearchUser>()

                for (i in 0 until data.length()) {
                    val item = data.getJSONObject(i)
                    users.add(
                        SearchUser(
                            id = item.optInt("id"),
                            username = "",
                            displayName = item.optString("display_name"),
                            avatarUrl = nullableString(item, "avatar_url"),
                            bio = nullableString(item, "bio"),
                            matchedPhone = nullableString(item, "matched_phone")
                        )
                    )
                }

                mainHandler.post {
                    callback(Result.success(users))
                }
            } catch (e: Exception) {
                mainHandler.post {
                    callback(Result.failure(e))
                }
            }
        }.start()
    }

    // سازگاری موقت با صفحه جست‌وجوی قدیمی؛ ورودی باید یک شماره تلفن باشد.
    fun searchUsers(
        token: String,
        query: String,
        callback: (Result<List<SearchUser>>) -> Unit
    ) {
        if (query.isBlank()) {
            mainHandler.post {
                callback(Result.success(emptyList()))
            }
            return
        }
        matchContacts(token, listOf(query), callback)
    }

    // ویرایش نام نمایشی و بیو؛ شماره تلفن از این مسیر تغییر نمی‌کند.
    fun updateProfile(
        token: String,
        displayName: String,
        bio: String,
        callback: (Result<Boolean>) -> Unit
    ) {
        Thread {
            try {
                val body = JSONObject().apply {
                    put("display_name", displayName.trim())
                    put("bio", bio.trim())
                }

                request(
                    BASE_URL + "update_profile.php",
                    "POST",
                    token,
                    body
                )

                mainHandler.post {
                    callback(Result.success(true))
                }
            } catch (e: Exception) {
                mainHandler.post {
                    callback(Result.failure(e))
                }
            }
        }.start()
    }

    // ویرایش نام نمایشی، بیو و نام کاربری عمومی (خالی = حذف نام کاربری)
    fun updateProfileWithUsername(
        token: String,
        displayName: String,
        bio: String,
        publicUsername: String,
        callback: (Result<Boolean>) -> Unit
    ) {
        Thread {
            try {
                val body = JSONObject().apply {
                    put("display_name", displayName.trim())
                    put("bio", bio.trim())
                    put("username", publicUsername.trim().removePrefix("@"))
                }

                request(
                    BASE_URL + "update_profile.php",
                    "POST",
                    token,
                    body
                )

                mainHandler.post {
                    callback(Result.success(true))
                }
            } catch (e: Exception) {
                mainHandler.post {
                    callback(Result.failure(e))
                }
            }
        }.start()
    }

    // سازگاری موقت با فرم قدیمی؛ username و phone دیگر به سرور ارسال نمی‌شوند.
    fun updateProfile(
        token: String,
        username: String,
        displayName: String,
        phone: String,
        bio: String,
        callback: (Result<Boolean>) -> Unit
    ) {
        updateProfile(token, displayName, bio, callback)
    }

    // آپلود عکس پروفایل شخصی
    fun uploadAvatar(
        token: String,
        fileName: String,
        mimeType: String,
        imageBytes: ByteArray,
        callback: (Result<String>) -> Unit
    ) {
        Thread {
            try {
                val avatarUrl = uploadImage(
                    endpoint = "upload_avatar.php",
                    token = token,
                    fileName = fileName,
                    mimeType = mimeType,
                    imageBytes = imageBytes,
                    additionalFields = emptyMap()
                )

                mainHandler.post {
                    callback(Result.success(avatarUrl))
                }

            } catch (e: Exception) {
                mainHandler.post {
                    callback(Result.failure(e))
                }
            }
        }.start()
    }

    // آپلود عکس گروه
    fun uploadGroupAvatar(
        token: String,
        chatId: Int,
        fileName: String,
        mimeType: String,
        imageBytes: ByteArray,
        callback: (Result<String>) -> Unit
    ) {
        Thread {
            try {
                if (chatId <= 0) {
                    throw Exception("شناسه گروه معتبر نیست")
                }

                val avatarUrl = uploadImage(
                    endpoint = "upload_group_avatar.php",
                    token = token,
                    fileName = fileName,
                    mimeType = mimeType,
                    imageBytes = imageBytes,
                    additionalFields = mapOf(
                        "chat_id" to chatId.toString()
                    )
                )

                mainHandler.post {
                    callback(Result.success(avatarUrl))
                }

            } catch (e: Exception) {
                mainHandler.post {
                    callback(Result.failure(e))
                }
            }
        }.start()
    }

    // اطلاعات و اعضای گروه
    fun getGroup(
        token: String,
        chatId: Int,
        callback: (Result<GroupInfo>) -> Unit
    ) {
        Thread {
            try {
                if (chatId <= 0) {
                    throw Exception("شناسه گروه معتبر نیست")
                }

                val json = request(
                    BASE_URL + "get_group.php?chat_id=$chatId",
                    "GET",
                    token
                )

                val group = json.getJSONObject("group")
                val array = json.getJSONArray("members")
                val members = mutableListOf<GroupMember>()

                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    members.add(
                        GroupMember(
                            id = item.optInt("id"),
                            displayName = item.optString("display_name"),
                            avatarUrl = nullableString(item, "avatar_url"),
                            role = item.optString("role", "member"),
                            isOnline = if (item.has("is_online") && !item.isNull("is_online")) item.optBoolean("is_online") else null,
                            lastSeen = nullableString(item, "last_seen")
                        )
                    )
                }

                val info = GroupInfo(
                    id = group.optInt("id"),
                    title = group.optString("title"),
                    description = nullableString(group, "description"),
                    avatarUrl = nullableString(group, "avatar_url"),
                    myRole = group.optString("my_role", "member"),
                    members = members
                )

                mainHandler.post {
                    callback(Result.success(info))
                }
            } catch (e: Exception) {
                mainHandler.post {
                    callback(Result.failure(e))
                }
            }
        }.start()
    }

    // مدیریت گروه: update_info, add_members, remove_member,
    // set_admin, remove_admin, leave, delete
    fun manageGroup(
        token: String,
        chatId: Int,
        action: String,
        fields: Map<String, Any> = emptyMap(),
        callback: (Result<Boolean>) -> Unit
    ) {
        Thread {
            try {
                if (chatId <= 0) {
                    throw Exception("شناسه گروه معتبر نیست")
                }

                val body = JSONObject()
                body.put("chat_id", chatId)
                body.put("action", action)

                fields.forEach { (key, value) ->
                    if (value is List<*>) {
                        body.put(key, org.json.JSONArray(value))
                    } else {
                        body.put(key, value)
                    }
                }

                request(
                    BASE_URL + "group_manage.php",
                    "POST",
                    token,
                    body
                )

                mainHandler.post {
                    callback(Result.success(true))
                }
            } catch (e: Exception) {
                mainHandler.post {
                    callback(Result.failure(e))
                }
            }
        }.start()
    }

    // لینک دعوت گروه (۱۰ روز اعتبار). reset=true لینک قبلی را باطل و لینک تازه می‌سازد.
    fun getGroupInvite(
        token: String,
        chatId: Int,
        reset: Boolean = false,
        callback: (Result<InviteLink>) -> Unit
    ) {
        Thread {
            try {
                val body = JSONObject()
                    .put("chat_id", chatId)
                    .put("action", if (reset) "reset_invite" else "create_invite")

                val json = request(BASE_URL + "group_manage.php", "POST", token, body)
                val invite = json.getJSONObject("invite")

                val result = InviteLink(
                    url = invite.getString("url"),
                    appLink = invite.optString("app_link"),
                    expiresAt = invite.optString("expires_at")
                )

                mainHandler.post { callback(Result.success(result)) }
            } catch (e: Exception) {
                mainHandler.post { callback(Result.failure(e)) }
            }
        }.start()
    }

    // پیش‌نمایش یا پیوستن به گروه با توکن لینک دعوت
    fun joinGroupByInvite(
        token: String,
        inviteToken: String,
        join: Boolean,
        callback: (Result<InvitePreview>) -> Unit
    ) {
        Thread {
            try {
                val body = JSONObject()
                    .put("token", inviteToken)
                    .put("action", if (join) "join" else "preview")

                val json = request(BASE_URL + "join_group.php", "POST", token, body)
                val group = json.getJSONObject("group")

                val result = InvitePreview(
                    chatId = group.optInt("chat_id"),
                    title = group.optString("title"),
                    avatarUrl = nullableString(group, "avatar_url"),
                    memberCount = group.optInt("member_count"),
                    expiresAt = nullableString(group, "expires_at"),
                    alreadyMember = json.optBoolean("already_member", false)
                )

                mainHandler.post { callback(Result.success(result)) }
            } catch (e: Exception) {
                mainHandler.post { callback(Result.failure(e)) }
            }
        }.start()
    }

    // حذف گفتگوی خصوصی از فهرست گفتگوهای حساب فعلی
    fun deleteChat(
        token: String,
        chatId: Int,
        callback: (Result<Boolean>) -> Unit
    ) {
        Thread {
            try {
                val body = JSONObject().put("chat_id", chatId)
                request(BASE_URL + "delete_chat.php", "POST", token, body)
                mainHandler.post { callback(Result.success(true)) }
            } catch (e: Exception) {
                mainHandler.post { callback(Result.failure(e)) }
            }
        }.start()
    }

    // ارسال فایل تصویری به صورت multipart
    private fun uploadImage(
        endpoint: String,
        token: String,
        fileName: String,
        mimeType: String,
        imageBytes: ByteArray,
        additionalFields: Map<String, String>
    ): String {

        if (imageBytes.isEmpty()) {
            throw Exception("فایل تصویر خالی است")
        }

        val boundary =
            "VyroBoundary${System.currentTimeMillis()}"

        val connection =
            URL(BASE_URL + endpoint)
                .openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 20000
            connection.readTimeout = 20000
            connection.doOutput = true

            connection.setRequestProperty(
                "Authorization",
                "Bearer $token"
            )

            connection.setRequestProperty(
                "Accept",
                "application/json"
            )

            connection.setRequestProperty(
                "Content-Type",
                "multipart/form-data; boundary=$boundary"
            )

            connection.outputStream.use { output ->

                additionalFields.forEach { (name, value) ->
                    val field = (
                        "--$boundary\r\n" +
                        "Content-Disposition: form-data; name=\"$name\"\r\n\r\n" +
                        "$value\r\n"
                    ).toByteArray(Charsets.UTF_8)

                    output.write(field)
                }

                val header = (
                    "--$boundary\r\n" +
                    "Content-Disposition: form-data; name=\"avatar\"; filename=\"$fileName\"\r\n" +
                    "Content-Type: $mimeType\r\n\r\n"
                ).toByteArray(Charsets.UTF_8)

                output.write(header)
                output.write(imageBytes)
                output.write("\r\n".toByteArray(Charsets.UTF_8))

                output.write(
                    "--$boundary--\r\n".toByteArray(Charsets.UTF_8)
                )
            }

            val responseCode = connection.responseCode

            val stream =
                if (responseCode in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

            val responseText = stream
                ?.bufferedReader()
                ?.use { it.readText() } ?: ""

            val json = JSONObject(responseText)

            if (
                responseCode !in 200..299 ||
                !json.optBoolean("success", false)
            ) {
                throw Exception(
                    json.optString(
                        "message",
                        "خطا در آپلود عکس"
                    )
                )
            }

            return json
                .getJSONObject("data")
                .getString("avatar_url")

        } finally {
            connection.disconnect()
        }
    }

    const val MAX_ATTACHMENT_BYTES = 25 * 1024 * 1024

    // آپلود multipart عمومی (عکس و فایل دلخواه)
    private fun postMultipart(
        endpoint: String,
        token: String,
        fileField: String,
        fileName: String,
        mimeType: String,
        fileBytes: ByteArray,
        fields: Map<String, String>,
        extraFileField: String? = null,
        extraFileName: String = "",
        extraMime: String = "",
        extraBytes: ByteArray? = null,
        onProgress: ((Float) -> Unit)? = null
    ): JSONObject {

        val boundary = "VyroBoundary${System.currentTimeMillis()}"
        val safeName = fileName
            .replace("\"", "_")
            .replace("\r", "")
            .replace("\n", "")

        val connection =
            URL(BASE_URL + endpoint).openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 20000
            connection.readTimeout = 60000
            connection.doOutput = true

            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty(
                "Content-Type",
                "multipart/form-data; boundary=$boundary"
            )

            val fieldParts = fields.map { (name, value) ->
                (
                    "--$boundary\r\n" +
                    "Content-Disposition: form-data; name=\"$name\"\r\n\r\n" +
                    "$value\r\n"
                ).toByteArray(Charsets.UTF_8)
            }

            val fileHeader = (
                "--$boundary\r\n" +
                "Content-Disposition: form-data; name=\"$fileField\"; filename=\"$safeName\"\r\n" +
                "Content-Type: $mimeType\r\n\r\n"
            ).toByteArray(Charsets.UTF_8)

            val lineEnd = "\r\n".toByteArray(Charsets.UTF_8)
            val closing = "--$boundary--\r\n".toByteArray(Charsets.UTF_8)

            // بخش اختیاری دوم (تامبنیل)
            val extraHeader: ByteArray? =
                if (extraFileField != null && extraBytes != null) {
                    (
                        "--$boundary\r\n" +
                        "Content-Disposition: form-data; name=\"$extraFileField\"; filename=\"$extraFileName\"\r\n" +
                        "Content-Type: $extraMime\r\n\r\n"
                    ).toByteArray(Charsets.UTF_8)
                } else {
                    null
                }

            val extraTotal: Long =
                if (extraHeader != null && extraBytes != null) {
                    (extraHeader.size + extraBytes.size + lineEnd.size).toLong()
                } else {
                    0L
                }

            val total = fieldParts.sumOf { it.size.toLong() } +
                extraTotal +
                fileHeader.size + fileBytes.size + lineEnd.size + closing.size

            // بدون بافر کردن کل بدنه در حافظه
            connection.setFixedLengthStreamingMode(total)

            connection.outputStream.use { output ->
                fieldParts.forEach { output.write(it) }

                if (extraHeader != null && extraBytes != null) {
                    output.write(extraHeader)
                    output.write(extraBytes)
                    output.write(lineEnd)
                }

                output.write(fileHeader)

                // ارسال تکه‌تکه تا درصد پیشرفت گزارش شود
                var written = 0
                var lastPercent = -1
                val chunk = 32 * 1024

                while (written < fileBytes.size) {
                    val count = minOf(chunk, fileBytes.size - written)
                    output.write(fileBytes, written, count)
                    written += count

                    val percent = (written * 100L / fileBytes.size).toInt()
                    if (onProgress != null && percent != lastPercent) {
                        lastPercent = percent
                        onProgress(written.toFloat() / fileBytes.size)
                    }
                }

                output.write(lineEnd)
                output.write(closing)
            }

            val responseCode = connection.responseCode

            val stream =
                if (responseCode in 200..299) connection.inputStream
                else connection.errorStream

            val responseText =
                stream?.bufferedReader()?.use { it.readText() } ?: ""

            val json = try {
                JSONObject(responseText)
            } catch (_: Exception) {
                throw Exception("پاسخ نامعتبر از سرور ($responseCode)")
            }

            if (
                responseCode !in 200..299 ||
                !json.optBoolean("success", false)
            ) {
                throw Exception(
                    json.optString("message", "ارسال فایل ناموفق بود")
                )
            }

            return json

        } finally {
            connection.disconnect()
        }
    }
}
