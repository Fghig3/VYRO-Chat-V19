
package com.vyro.chat

import android.Manifest
import android.content.Context
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.ContactsContract
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
import android.widget.Toast
import org.json.JSONObject
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL
import java.io.File
import com.yalantis.ucrop.UCrop
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

private val Background = Color(0xFF070A08)
private val SurfaceDark = Color(0xFF111914)
private val SurfaceLight = Color(0xFF19231D)
private val Muted = Color(0xFFA6B0A9)
private val Accent = Color(0xFF477B63)
private val AccentDeep = Color(0xFF244B3B)
private val Hairline = Color.White.copy(alpha = 0.075f)

private val YekanFontFamily = FontFamily(
    Font(R.font.yekan_newface_light, FontWeight.Normal),
    Font(R.font.yekan_newface_bold, FontWeight.Bold)
)


// کارت یکپارچه‌ی VYRO: گوشه‌ی گرد، پر، و حاشیه‌ی نازک
private fun Modifier.vCard(radius: androidx.compose.ui.unit.Dp = 20.dp, fill: Color = SurfaceDark): Modifier {
    val shape = RoundedCornerShape(radius)
    return this
        .clip(shape)
        .background(fill, shape)
        .border(1.dp, Hairline, shape)
}
private val OwnMessageColor = Color(0xFF244B3B)
private val OtherMessageColor = Color(0xFF17211B)
private val ErrorColor = Color(0xFFFF7777)
private val OnlineGreen = Color(0xFF3DDC84)
private val GroupTint = Color(0xFF142019)
private val GroupAccent = Color(0xFF527A64)

private fun createSquareCropIntent(context: Context, source: Uri): Intent {
    val destination = Uri.fromFile(
        File(context.cacheDir, "vyro_crop_${System.currentTimeMillis()}.jpg")
    )
    val options = UCrop.Options().apply {
        setToolbarTitle(localizedText("تنظیم عکس پروفایل"))
        setToolbarColor(android.graphics.Color.rgb(8, 10, 9))
        setStatusBarColor(android.graphics.Color.rgb(8, 10, 9))
        setToolbarWidgetColor(android.graphics.Color.WHITE)
        setActiveControlsWidgetColor(android.graphics.Color.rgb(54, 116, 92))
        setDimmedLayerColor(android.graphics.Color.BLACK)
        setCircleDimmedLayer(true)
        setShowCropFrame(true)
        setShowCropGrid(true)
        setHideBottomControls(false)
        setFreeStyleCropEnabled(false)
        setCompressionQuality(92)
        setCompressionFormat(Bitmap.CompressFormat.JPEG)
    }
    return UCrop.of(source, destination)
        .withAspectRatio(1f, 1f)
        .withMaxResultSize(1200, 1200)
        .withOptions(options)
        .getIntent(context)
}

/**
 * تنظیمات گفتگو؛ روی خود دستگاه ذخیره می‌شوند و مستقیم روی رفتار برنامه اثر دارند.
 */
private object ChatPrefs {
    private const val NAME = "vyro_chat_prefs"

    var textScale by mutableStateOf(1f)
    var enterToSend by mutableStateOf(false)
    var autoDownloadImages by mutableStateOf(true)
    var saveImagesToGallery by mutableStateOf(false)
    var autoScroll by mutableStateOf(true)
    var confirmDestructive by mutableStateOf(true)

    fun load(context: Context) {
        val p = context.getSharedPreferences(NAME, Context.MODE_PRIVATE)
        textScale = p.getFloat("text_scale", 1f)
        enterToSend = p.getBoolean("enter_to_send", false)
        autoDownloadImages = p.getBoolean("auto_download_images", true)
        saveImagesToGallery = p.getBoolean("save_images_to_gallery", false)
        autoScroll = p.getBoolean("auto_scroll", true)
        confirmDestructive = p.getBoolean("confirm_destructive", true)
    }

    fun save(context: Context) {
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE).edit()
            .putFloat("text_scale", textScale)
            .putBoolean("enter_to_send", enterToSend)
            .putBoolean("auto_download_images", autoDownloadImages)
            .putBoolean("save_images_to_gallery", saveImagesToGallery)
            .putBoolean("auto_scroll", autoScroll)
            .putBoolean("confirm_destructive", confirmDestructive)
            .apply()
    }
}

private fun chatTextSize(base: Int): Int =
    (base * ChatPrefs.textScale + 0.5f).toInt()

// ذخیره عکس‌های دریافتی در گالری (اندروید ۱۰ به بالا، بدون نیاز به مجوز)
private fun saveImageToGallery(context: Context, url: String, bytes: ByteArray) {
    if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q) return

    try {
        val prefs = context.getSharedPreferences("vyro_chat_prefs", Context.MODE_PRIVATE)
        val saved = prefs.getStringSet("saved_gallery", emptySet()) ?: emptySet()
        val key = url.substringBefore('?')

        if (key in saved) return

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)

        val mime = bounds.outMimeType ?: "image/jpeg"
        val ext = when (mime) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            "image/gif" -> "gif"
            else -> "jpg"
        }

        val values = android.content.ContentValues().apply {
            put(
                android.provider.MediaStore.Images.Media.DISPLAY_NAME,
                "VYRO_" + System.currentTimeMillis() + "." + ext
            )
            put(android.provider.MediaStore.Images.Media.MIME_TYPE, mime)
            put(
                android.provider.MediaStore.Images.Media.RELATIVE_PATH,
                android.os.Environment.DIRECTORY_PICTURES + "/VYRO"
            )
        }

        val uri = context.contentResolver.insert(
            android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values
        ) ?: return

        context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }

        prefs.edit()
            .putStringSet("saved_gallery", HashSet(saved).apply { add(key) })
            .apply()
    } catch (_: Exception) {
    }
}

// ---------- ذخیره در پوشه Downloads ----------

private fun safeDownloadName(name: String, fallback: String): String {
    val cleaned = name
        .replace(Regex("[\\\\/:*?\"<>|\\u0000-\\u001F]"), "_")
        .trim()
        .trim('.')
    return cleaned.ifBlank { fallback }.take(120)
}

private fun mimeFromName(name: String, default: String = "application/octet-stream"): String {
    val ext = name.substringAfterLast('.', "").lowercase()
    if (ext.isBlank()) return default
    return android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: default
}

// نام اصلی فایل از پارامتر name داخل file_url؛ در غیر این صورت آخرین بخش مسیر
private fun attachmentNameFromUrl(url: String, fallback: String): String {
    val fromQuery = try {
        Uri.parse(url).getQueryParameter("name")
    } catch (_: Exception) {
        null
    }

    if (!fromQuery.isNullOrBlank()) return fromQuery

    val last = url.substringBefore('?').substringAfterLast('/')
    return last.ifBlank { fallback }
}

private fun downloadUrlBytes(url: String): ByteArray? {
    return try {
        val connection = URL(url).openConnection()
        connection.connectTimeout = 15000
        connection.readTimeout = 60000
        connection.getInputStream().use { it.readBytes() }
    } catch (_: Exception) {
        null
    }
}

// ذخیره‌ی بایت‌ها در Downloads (اندروید ۱۰+ بدون مجوز، اندروید ۸ و ۹ با مجوز حافظه)
private fun saveBytesToDownloads(
    context: Context,
    rawName: String,
    mime: String,
    bytes: ByteArray
): Boolean {
    val name = safeDownloadName(rawName, "VYRO_" + System.currentTimeMillis())

    return try {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values = android.content.ContentValues().apply {
                put(android.provider.MediaStore.Downloads.DISPLAY_NAME, name)
                put(android.provider.MediaStore.Downloads.MIME_TYPE, mime)
                put(
                    android.provider.MediaStore.Downloads.RELATIVE_PATH,
                    android.os.Environment.DIRECTORY_DOWNLOADS
                )
                put(android.provider.MediaStore.Downloads.IS_PENDING, 1)
            }

            val uri = resolver.insert(
                android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                values
            ) ?: return false

            try {
                val out = resolver.openOutputStream(uri)
                    ?: throw java.io.IOException("no output stream")
                out.use { it.write(bytes) }

                values.clear()
                values.put(android.provider.MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                true
            } catch (_: Exception) {
                resolver.delete(uri, null, null)
                false
            }
        } else {
            val dir = android.os.Environment
                .getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS)
            dir.mkdirs()

            val base = name.substringBeforeLast('.', name)
            val ext = name.substringAfterLast('.', "")
            var target = File(dir, name)
            var index = 1

            while (target.exists()) {
                target = File(dir, if (ext.isEmpty()) "$base ($index)" else "$base ($index).$ext")
                index++
            }

            target.writeBytes(bytes)
            android.media.MediaScannerConnection.scanFile(
                context,
                arrayOf(target.absolutePath),
                arrayOf(mime),
                null
            )
            true
        }
    } catch (_: Exception) {
        false
    }
}

/**
 * تابعی برمی‌گرداند که (نام، نوع، منبع بایت‌ها) را در Downloads ذخیره می‌کند.
 * در اندروید ۸ و ۹ اگر مجوز حافظه نباشد، اول مجوز را می‌پرسد.
 */
@Composable
private fun rememberDownloadSaver(): (String, String, suspend () -> ByteArray?) -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pending by remember { mutableStateOf<(() -> Unit)?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val action = pending
        pending = null

        if (granted) {
            action?.invoke()
        } else {
            Toast.makeText(
                context,
                localizedText("برای ذخیره در دانلودها اجازه‌ی دسترسی به حافظه لازم است"),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    return remember(context, scope, permissionLauncher) {
        val saver: (String, String, suspend () -> ByteArray?) -> Unit =
            { name, mime, source ->
                val run: () -> Unit = {
                    scope.launch {
                        val ok = withContext(Dispatchers.IO) {
                            val bytes = try {
                                source()
                            } catch (_: Exception) {
                                null
                            }
                            bytes != null && bytes.isNotEmpty() &&
                                saveBytesToDownloads(context, name, mime, bytes)
                        }

                        Toast.makeText(
                            context,
                            localizedText(
                                if (ok) "در دانلودها ذخیره شد" else "ذخیره‌سازی ناموفق بود"
                            ),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    Unit
                }

                if (
                    android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q &&
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    pending = run
                    permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                } else {
                    run()
                }
            }
        saver
    }
}

// خروج از گروه با پیام سیستمی «… گروه را ترک کرد»
// پیام قبل از خروج ثبت می‌شود (بعد از خروج دیگر عضو نیست)؛ اگر خروج شکست بخورد، پیام لغو می‌شود.
private fun leaveGroupWithNotice(
    token: String,
    chatId: Int,
    callback: (Result<Boolean>) -> Unit
) {
    // پیام سیستمی را خود سرور (group_manage.php) ثبت می‌کند
    ApiClient.manageGroup(token, chatId, "leave") { result ->
        callback(result)
    }
}

// ======================= آیکون‌های برنامه (برداری، یکدست) =======================

private enum class VI {
    Send, Mic, Clip, Photo, Video, File, Play, Pause, Close, Download,
    Stop, Trash, Check, DoubleCheck, Back, Chats, Contacts, Store, Settings, Bookmark, More,
    Bell, BellOff
}

// mode: 0 = فقط خط، 1 = توپر، 2 = پرشدگی ملایم + خط
private class IconSpec(val d: String, val mode: Int = 0)

private val iconSpecs: Map<VI, List<IconSpec>> = mapOf(
    // هواپیمای کاغذی صاف: نوک دقیقاً روبه‌روی راست (در فارسی آینه می‌شود و روبه چپ است)
    VI.Send to listOf(
        IconSpec("M22 12L3 4l3.5 8L3 20z", 2),
        IconSpec("M22 12H6.5")
    ),
    VI.Mic to listOf(
        IconSpec("M12 1a3 3 0 0 0-3 3v8a3 3 0 0 0 6 0V4a3 3 0 0 0-3-3z", 2),
        IconSpec("M19 10v2a7 7 0 0 1-14 0v-2"),
        IconSpec("M12 19v4"),
        IconSpec("M8 23h8")
    ),
    VI.Clip to listOf(
        IconSpec("M21.44 11.05l-9.19 9.19a6 6 0 0 1-8.49-8.49l9.19-9.19a4 4 0 0 1 5.66 5.66l-9.2 9.19a2 2 0 0 1-2.83-2.83l8.49-8.48")
    ),
    VI.Photo to listOf(
        IconSpec("M5 3h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2z", 2),
        IconSpec("M10 8.5a1.5 1.5 0 1 1-3 0 1.5 1.5 0 0 1 3 0z"),
        IconSpec("M21 15l-5-5L5 21")
    ),
    VI.Video to listOf(
        IconSpec("M1 7a2 2 0 0 1 2-2h11a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H3a2 2 0 0 1-2-2z", 2),
        IconSpec("M23 7l-7 5 7 5V7z", 2)
    ),
    VI.File to listOf(
        IconSpec("M13 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V9z", 2),
        IconSpec("M13 2v7h7")
    ),
    VI.Play to listOf(IconSpec("M7 4.5l13 7.5-13 7.5z", 1)),
    VI.Pause to listOf(IconSpec("M6.5 4h3.5v16H6.5z M14 4h3.5v16H14z", 1)),
    VI.Close to listOf(IconSpec("M18 6L6 18 M6 6l12 12")),
    VI.Download to listOf(
        IconSpec("M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"),
        IconSpec("M7 10l5 5 5-5"),
        IconSpec("M12 15V3")
    ),
    VI.Stop to listOf(IconSpec("M6 6h12v12H6z", 1)),
    VI.Trash to listOf(
        IconSpec("M3 6h18"),
        IconSpec("M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6"),
        IconSpec("M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2")
    ),
    VI.Check to listOf(IconSpec("M20 6L9 17l-5-5")),
    VI.DoubleCheck to listOf(
        IconSpec("M2 13l4 4L15 7"),
        IconSpec("M11 16l1.5 1.5L22 7")
    ),
    VI.Back to listOf(IconSpec("M15 18l-6-6 6-6")),
    VI.Bookmark to listOf(IconSpec("M9 3h6a4 4 0 0 1 4 4v14l-7-5-7 5V7a4 4 0 0 1 4-4z")),
    VI.Bell to listOf(
        IconSpec("M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"),
        IconSpec("M13.73 21a2 2 0 0 1-3.46 0")
    ),
    VI.BellOff to listOf(
        IconSpec("M13.73 21a2 2 0 0 1-3.46 0"),
        IconSpec("M18.63 13A17.89 17.89 0 0 1 18 8"),
        IconSpec("M6.26 6.26A5.86 5.86 0 0 0 6 8c0 7-3 9-3 9h14"),
        IconSpec("M18 8a6 6 0 0 0-9.33-5"),
        IconSpec("M1 1l22 22")
    ),
    VI.More to listOf(
        IconSpec("M11 5a1 1 0 1 0 2 0a1 1 0 1 0-2 0z", 1),
        IconSpec("M11 12a1 1 0 1 0 2 0a1 1 0 1 0-2 0z", 1),
        IconSpec("M11 19a1 1 0 1 0 2 0a1 1 0 1 0-2 0z", 1)
    ),
    VI.Chats to listOf(
        IconSpec("M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z", 2)
    ),
    VI.Contacts to listOf(
        IconSpec("M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"),
        IconSpec("M13 7a4 4 0 1 1-8 0 4 4 0 0 1 8 0z", 2),
        IconSpec("M23 21v-2a4 4 0 0 0-3-3.87"),
        IconSpec("M16 3.13a4 4 0 0 1 0 7.75")
    ),
    VI.Store to listOf(
        IconSpec("M6 2L3 6v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6l-3-4z", 2),
        IconSpec("M3 6h18"),
        IconSpec("M16 10a4 4 0 0 1-8 0")
    ),
    VI.Settings to listOf(
        IconSpec("M4 21v-7"), IconSpec("M4 10V3"),
        IconSpec("M12 21v-9"), IconSpec("M12 8V3"),
        IconSpec("M20 21v-5"), IconSpec("M20 12V3"),
        IconSpec("M1 14h6"), IconSpec("M9 8h6"), IconSpec("M17 16h6")
    )
)

@Composable
private fun VIcon(
    kind: VI,
    size: Dp = 22.dp,
    tint: Color = Color.White,
    strokeWidth: Float = 2f,
    mirror: Boolean = false
) {
    val paths = remember(kind) {
        (iconSpecs[kind] ?: emptyList()).map { spec ->
            spec to androidx.compose.ui.graphics.vector.PathParser()
                .parsePathString(spec.d)
                .toPath()
        }
    }

    // مسیر آیکون از قبل به اندازه‌ی پیکسل واقعی بزرگ می‌شود و بدون هیچ تبدیل (scale) روی Canvas
    // کشیده می‌شود. روی اندروید ۸ و قدیمی‌تر، کشیدن مسیر با scale باعث تاری می‌شد
    // (مسیر با اندازه‌ی کوچک رسم و بعد بزرگ می‌شد).
    Spacer(
        Modifier
            .size(size)
            .drawWithCache {
                val px = this.size.minDimension
                val unit = px / 24f
                val strokePx = kotlin.math.round(strokeWidth * unit).coerceAtLeast(2f)

                val sx = if (mirror) -unit else unit
                val tx = if (mirror) px else 0f

                // ماتریس ستون‌به‌ستون: مقیاس (و در صورت آینه‌ای‌بودن، جابه‌جایی)
                val matrix = androidx.compose.ui.graphics.Matrix(
                    floatArrayOf(
                        sx, 0f, 0f, 0f,
                        0f, unit, 0f, 0f,
                        0f, 0f, 1f, 0f,
                        tx, 0f, 0f, 1f
                    )
                )

                val scaled = paths.map { (spec, path) ->
                    spec to androidx.compose.ui.graphics.Path().apply {
                        addPath(path)
                        transform(matrix)
                    }
                }

                val stroke = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = strokePx,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                    join = androidx.compose.ui.graphics.StrokeJoin.Round
                )

                onDrawBehind {
                    scaled.forEach { (spec, path) ->
                        if (spec.mode == 1) drawPath(path, tint)
                        if (spec.mode == 2) drawPath(path, tint.copy(alpha = 0.22f))
                        drawPath(path, tint, style = stroke)
                    }
                }
            }
    )
}

// ======================= ویس (ضبط و پخش) =======================

private fun formatVoiceTime(ms: Long): String {
    val total = (ms / 1000).coerceAtLeast(0)
    return (total / 60).toString() + ":" + (total % 60).toString().padStart(2, '0')
}

private fun parseVoiceDuration(name: String): Long {
    val match = Regex("voice_(\\d+)").find(name) ?: return 0L
    return match.groupValues[1].toLongOrNull() ?: 0L
}

private fun downloadToFile(url: String, dest: File): Boolean {
    val part = File(dest.parentFile, dest.name + ".part")

    return try {
        val connection = URL(url).openConnection()
        connection.connectTimeout = 15000
        connection.readTimeout = 60000

        connection.getInputStream().use { input ->
            part.outputStream().use { output -> input.copyTo(output) }
        }

        if (dest.exists()) dest.delete()
        part.renameTo(dest)
    } catch (_: Exception) {
        part.delete()
        false
    }
}

private class VoiceRecorder(private val context: Context) {
    private var recorder: android.media.MediaRecorder? = null
    private var file: File? = null
    private var startedAt = 0L

    fun start(): Boolean {
        stop()

        return try {
            val out = File(context.cacheDir, "vyro_voice_" + System.currentTimeMillis() + ".m4a")

            val r = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                android.media.MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                android.media.MediaRecorder()
            }

            r.setAudioSource(android.media.MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(android.media.MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(android.media.MediaRecorder.AudioEncoder.AAC)
            r.setAudioEncodingBitRate(48000)
            r.setAudioSamplingRate(32000)
            r.setAudioChannels(1)
            r.setOutputFile(out.absolutePath)
            r.prepare()
            r.start()

            recorder = r
            file = out
            startedAt = System.currentTimeMillis()
            true
        } catch (_: Exception) {
            try { recorder?.release() } catch (_: Exception) {}
            recorder = null
            file?.delete()
            file = null
            false
        }
    }

    fun elapsedMs(): Long =
        if (recorder == null) 0L else System.currentTimeMillis() - startedAt

    fun amplitude(): Int = try {
        recorder?.maxAmplitude ?: 0
    } catch (_: Exception) {
        0
    }

    // پایان ضبط؛ فایل و مدت (میلی‌ثانیه) را برمی‌گرداند یا null
    fun stop(): Pair<File, Long>? {
        val r = recorder ?: return null
        val out = file
        val duration = System.currentTimeMillis() - startedAt

        recorder = null
        file = null

        return try {
            r.stop()
            r.release()
            if (out != null && out.exists() && out.length() > 0) Pair(out, duration) else null
        } catch (_: Exception) {
            try { r.release() } catch (_: Exception) {}
            out?.delete()
            null
        }
    }

    fun cancel() {
        stop()?.first?.delete()
    }
}

private object VoicePlayer {
    var activeId by mutableStateOf(-1)
    var isPlaying by mutableStateOf(false)
    var positionMs by mutableStateOf(0)
    var durationMs by mutableStateOf(0)

    private var player: android.media.MediaPlayer? = null
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())

    private val ticker = object : Runnable {
        override fun run() {
            val p = player
            if (p != null && isPlaying) {
                try {
                    positionMs = p.currentPosition
                } catch (_: Exception) {
                }
                handler.postDelayed(this, 80)
            }
        }
    }

    fun toggle(context: Context, id: Int, file: File) {
        val current = player

        if (current != null && activeId == id) {
            try {
                if (current.isPlaying) {
                    current.pause()
                    isPlaying = false
                } else {
                    current.start()
                    isPlaying = true
                    handler.post(ticker)
                }
            } catch (_: Exception) {
                stop()
            }
            return
        }

        stop()

        try {
            val p = android.media.MediaPlayer()
            p.setAudioAttributes(
                android.media.AudioAttributes.Builder()
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            p.setDataSource(file.absolutePath)
            p.prepare()
            p.setOnCompletionListener { stop() }
            p.start()

            player = p
            activeId = id
            durationMs = p.duration
            positionMs = 0
            isPlaying = true
            handler.post(ticker)
        } catch (_: Exception) {
            stop()
            Toast.makeText(context, localizedText("پخش ناموفق بود"), Toast.LENGTH_SHORT).show()
        }
    }

    fun seekFraction(fraction: Float) {
        val p = player ?: return
        try {
            p.seekTo((durationMs * fraction.coerceIn(0f, 1f)).toInt())
            positionMs = p.currentPosition
        } catch (_: Exception) {
        }
    }

    fun stop() {
        handler.removeCallbacks(ticker)
        try { player?.release() } catch (_: Exception) {}
        player = null
        activeId = -1
        isPlaying = false
        positionMs = 0
        durationMs = 0
    }
}

// حباب پیام صوتی: دکمه پخش/توقف، موج صدا (قابل لمس برای جلو/عقب)، زمان
@Composable
private fun VoiceBubble(messageId: Int, name: String, url: String, mine: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val localFile = remember(messageId, name) { attachmentLocalFile(context, messageId, name) }
    var downloading by remember { mutableStateOf(false) }

    val active = VoicePlayer.activeId == messageId
    val playing = active && VoicePlayer.isPlaying
    val declaredMs = remember(name) { parseVoiceDuration(name) }
    val totalMs = if (active && VoicePlayer.durationMs > 0) VoicePlayer.durationMs.toLong() else declaredMs
    val progress = if (active && VoicePlayer.durationMs > 0) {
        VoicePlayer.positionMs.toFloat() / VoicePlayer.durationMs
    } else 0f

    val bars = remember(messageId) {
        val random = java.util.Random(messageId * 7919L + 13L)
        List(30) { 0.22f + random.nextFloat() * 0.78f }
    }

    fun toggle() {
        if (downloading) return

        if (localFile.exists() && localFile.length() > 0) {
            VoicePlayer.toggle(context, messageId, localFile)
            return
        }

        downloading = true
        scope.launch {
            val ok = withContext(Dispatchers.IO) { downloadToFile(url, localFile) }
            downloading = false

            if (ok) {
                VoicePlayer.toggle(context, messageId, localFile)
            } else {
                Toast.makeText(context, localizedText("پخش ناموفق بود"), Toast.LENGTH_SHORT).show()
            }
        }
    }

    Row(
        Modifier.width(232.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(
                    if (mine) {
                        androidx.compose.ui.graphics.SolidColor(Color.White.copy(alpha = 0.22f))
                    } else {
                        androidx.compose.ui.graphics.Brush.linearGradient(listOf(Accent, AccentDeep))
                    },
                    CircleShape
                )
                .clickable { toggle() },
            contentAlignment = Alignment.Center
        ) {
            if (downloading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                VIcon(if (playing) VI.Pause else VI.Play, 22.dp, Color.White)
            }
        }

        Spacer(Modifier.width(10.dp))

        Column(Modifier.weight(1f)) {
            androidx.compose.foundation.Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .pointerInput(active) {
                        detectTapGestures { offset ->
                            if (active && size.width > 0) {
                                VoicePlayer.seekFraction(offset.x / size.width)
                            }
                        }
                    }
            ) {
                val n = bars.size
                val slot = this.size.width / n
                val barWidth = slot * 0.56f

                bars.forEachIndexed { i, level ->
                    val h = (level * this.size.height).coerceAtLeast(4.dp.toPx())
                    val played = (i + 0.5f) / n <= progress

                    drawRoundRect(
                        color = if (played) Color.White else Color.White.copy(alpha = 0.38f),
                        topLeft = Offset(i * slot + (slot - barWidth) / 2f, (this.size.height - h) / 2f),
                        size = androidx.compose.ui.geometry.Size(barWidth, h),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth / 2f)
                    )
                }
            }

            Spacer(Modifier.height(2.dp))

            VText(
                formatVoiceTime(if (active) VoicePlayer.positionMs.toLong() else totalMs),
                11,
                color = Color.White.copy(alpha = 0.78f),
                translate = false
            )
        }
    }
}

// ======================= ویدیو =======================

private val videoThumbCache = android.util.LruCache<String, Bitmap>(16)
private val videoDurationCache = HashMap<String, Long>()

private fun loadVideoMeta(url: String): Pair<Bitmap?, Long> {
    val retriever = android.media.MediaMetadataRetriever()

    return try {
        retriever.setDataSource(url, HashMap<String, String>())

        val duration = retriever
            .extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION)
            ?.toLongOrNull() ?: 0L

        val frame = retriever.getFrameAtTime(
            0,
            android.media.MediaMetadataRetriever.OPTION_CLOSEST_SYNC
        )

        val scaled = if (frame != null && frame.width > 640) {
            Bitmap.createScaledBitmap(
                frame,
                640,
                (frame.height * 640f / frame.width).toInt().coerceAtLeast(1),
                true
            )
        } else frame

        Pair(scaled, duration)
    } catch (_: Exception) {
        Pair(null, 0L)
    } finally {
        try { retriever.release() } catch (_: Exception) {}
    }
}

@Composable
private fun VideoBubble(name: String, url: String) {
    val srcW = remember(url) { attachmentQueryInt(url, "w") }
    val srcH = remember(url) { attachmentQueryInt(url, "h") }
    val queryDuration = remember(url) { attachmentQuery(url, "d")?.toLongOrNull() ?: 0L }
    val thumbUrl = remember(url) { attachmentThumbUrl(url) }

    var thumb by remember(url) { mutableStateOf<Bitmap?>(videoThumbCache.get(url)) }
    var duration by remember(url) {
        mutableStateOf(if (queryDuration > 0L) queryDuration else (videoDurationCache[url] ?: 0L))
    }
    var showPlayer by remember { mutableStateOf(false) }

    LaunchedEffect(url) {
        if (thumb == null) {
            // اول تامبنیل کوچک سرور (سریع)؛ اگر نبود از خود ویدیو فریم می‌گیریم
            val fromServer = if (thumbUrl != null) {
                withContext(Dispatchers.IO) {
                    downloadUrlBytes(thumbUrl)?.let {
                        BitmapFactory.decodeByteArray(it, 0, it.size)
                    }
                }
            } else {
                null
            }

            if (fromServer != null) {
                videoThumbCache.put(url, fromServer)
                thumb = fromServer
            } else {
                val meta = withContext(Dispatchers.IO) { loadVideoMeta(url) }

                meta.first?.let {
                    videoThumbCache.put(url, it)
                    thumb = it
                }

                if (meta.second > 0L && duration == 0L) {
                    videoDurationCache[url] = meta.second
                    duration = meta.second
                }
            }
        }
    }

    val ratio = when {
        srcW > 0 && srcH > 0 -> srcW.toFloat() / srcH.toFloat()
        thumb != null -> thumb!!.width.toFloat() / thumb!!.height.toFloat()
        else -> 16f / 9f
    }.coerceIn(0.62f, 1.7f)

    Box(
        Modifier
            .width(240.dp)
            .aspectRatio(ratio)
            .clip(RoundedCornerShape(16.dp))
            .background(
                androidx.compose.ui.graphics.Brush.linearGradient(
                    listOf(Color(0xFF16261F), Color(0xFF0B1511))
                )
            )
            .clickable { showPlayer = true },
        contentAlignment = Alignment.Center
    ) {
        val bmp = thumb

        if (bmp != null) {
            val imageBitmap = remember(bmp) { bmp.asImageBitmap() }

            Image(
                bitmap = imageBitmap,
                contentDescription = "ویدیو",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                filterQuality = androidx.compose.ui.graphics.FilterQuality.Medium
            )
        } else {
            VIcon(VI.Video, 44.dp, Color.White.copy(alpha = 0.18f), 1.6f)
        }

        // سایه‌ی ملایم پایین برای خوانایی مدت ویدیو
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(56.dp)
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))
                    )
                )
        )

        Box(
            Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.48f))
                .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            VIcon(VI.Play, 26.dp, Color.White)
        }

        if (duration > 0L) {
            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                VText(formatVoiceTime(duration), 10, translate = false)
            }
        }
    }

    if (showPlayer) {
        VideoViewerHost(url = url, name = name, onClose = { showPlayer = false })
    }
}

// پخش‌کننده‌ی تمام‌صفحه با کنترل‌های اختصاصی: پخش/توقف، نوار زمان، مدت و ذخیره
@Composable
private fun VideoViewerHost(
    url: String,
    name: String,
    onClose: () -> Unit,
    allowSave: Boolean = true
) {
    val saveToDownloads = rememberDownloadSaver()
    val holder = remember { arrayOfNulls<android.widget.VideoView>(1) }

    var prepared by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var playing by remember { mutableStateOf(false) }
    var positionMs by remember { mutableStateOf(0) }
    var durationMs by remember { mutableStateOf(0) }
    var showControls by remember { mutableStateOf(true) }
    var seeking by remember { mutableStateOf(false) }
    var seekValue by remember { mutableStateOf(0f) }

    // وضعیت پخش هر ۲۰۰ میلی‌ثانیه از VideoView خوانده می‌شود
    LaunchedEffect(Unit) {
        while (true) {
            val v = holder[0]

            if (v != null && prepared) {
                playing = v.isPlaying
                if (!seeking) positionMs = v.currentPosition
            }

            delay(200)
        }
    }

    // هنگام پخش، کنترل‌ها بعد از چند ثانیه محو می‌شوند
    LaunchedEffect(showControls, playing) {
        if (showControls && playing) {
            delay(2800)
            showControls = false
        }
    }

    DisposableEffect(Unit) {
        onDispose { holder[0]?.stopPlayback() }
    }

    val controlsAlpha by animateFloatAsState(
        targetValue = if (showControls || !playing) 1f else 0f,
        animationSpec = tween(200),
        label = "videoControls"
    )

    fun togglePlay() {
        val v = holder[0] ?: return

        if (v.isPlaying) {
            v.pause()
            playing = false
        } else {
            if (durationMs > 0 && positionMs >= durationMs - 300) v.seekTo(0)
            v.start()
            playing = true
        }
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                AndroidView(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding(),
                    factory = { ctx ->
                        android.widget.VideoView(ctx).apply {
                            holder[0] = this
                            setVideoURI(Uri.parse(url))

                            setOnPreparedListener { mp ->
                                durationMs = mp.duration
                                prepared = true
                                start()
                                playing = true
                            }

                            setOnCompletionListener {
                                playing = false
                                showControls = true
                            }

                            setOnErrorListener { _, _, _ ->
                                failed = true
                                true
                            }
                        }
                    }
                )

                // لایه‌ی لمس: نمایش/پنهان‌کردن کنترل‌ها
                Box(
                    Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember {
                                androidx.compose.foundation.interaction.MutableInteractionSource()
                            },
                            indication = null
                        ) { showControls = !showControls }
                )

                if (failed) {
                    VText(
                        "ویدیو قابل پخش نیست",
                        14,
                        modifier = Modifier.align(Alignment.Center),
                        color = Color.White
                    )
                } else if (!prepared) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(32.dp),
                        color = Color.White,
                        strokeWidth = 2.5.dp
                    )
                }

                if (controlsAlpha > 0.01f) {
                    // نوار بالا: بستن و ذخیره
                    Row(
                        Modifier
                            .align(Alignment.TopStart)
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .graphicsLayer(alpha = controlsAlpha),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = .45f))
                                .clickable { onClose() },
                            contentAlignment = Alignment.Center
                        ) {
                            VIcon(VI.Close, 20.dp, Color.White, 2.4f)
                        }

                        if (allowSave) {
                            Box(
                                Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = .45f))
                                    .clickable {
                                        var fileName = name.ifBlank { "VYRO_video" }
                                        if (!fileName.contains('.')) fileName += ".mp4"

                                        saveToDownloads(fileName, mimeFromName(fileName, "video/mp4")) {
                                            downloadUrlBytes(url)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                VIcon(VI.Download, 22.dp, Color.White, 2.2f)
                            }
                        } else {
                            Spacer(Modifier.size(44.dp))
                        }
                    }

                    // دکمه‌ی بزرگ وسط
                    if (prepared && !failed) {
                        Box(
                            Modifier
                                .align(Alignment.Center)
                                .size(72.dp)
                                .graphicsLayer(alpha = controlsAlpha)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = .5f))
                                .border(1.dp, Color.White.copy(alpha = .25f), CircleShape)
                                .clickable { togglePlay() },
                            contentAlignment = Alignment.Center
                        ) {
                            VIcon(if (playing) VI.Pause else VI.Play, 32.dp, Color.White)
                        }
                    }

                    // نوار پایین: نوار زمان و مدت
                    if (prepared && !failed) {
                        val maxValue = durationMs.coerceAtLeast(1).toFloat()

                        Column(
                            Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .graphicsLayer(alpha = controlsAlpha)
                                .background(
                                    androidx.compose.ui.graphics.Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))
                                    )
                                )
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Slider(
                                value = (if (seeking) seekValue else positionMs.toFloat())
                                    .coerceIn(0f, maxValue),
                                onValueChange = {
                                    seeking = true
                                    seekValue = it
                                },
                                onValueChangeFinished = {
                                    holder[0]?.seekTo(seekValue.toInt())
                                    positionMs = seekValue.toInt()
                                    seeking = false
                                },
                                valueRange = 0f..maxValue,
                                colors = SliderDefaults.colors(
                                    thumbColor = Color.White,
                                    activeTrackColor = Accent,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                                )
                            )

                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                VText(
                                    formatVoiceTime((if (seeking) seekValue.toInt() else positionMs).toLong()),
                                    11,
                                    color = Color.White.copy(alpha = 0.85f),
                                    translate = false
                                )
                                VText(
                                    formatVoiceTime(durationMs.toLong()),
                                    11,
                                    color = Color.White.copy(alpha = 0.85f),
                                    translate = false
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// دکمه‌ی میکروفون: نگه‌دار = ضبط، رها کن = ارسال، بکش به سمت متن = لغو
@Composable
private fun VoiceMicButton(
    rtl: Boolean,
    recording: Boolean,
    hasPermission: () -> Boolean,
    onNeedPermission: () -> Unit,
    onStart: () -> Unit,
    onArm: (Boolean) -> Unit,
    onEnd: (Boolean) -> Unit
) {
    val permissionState = rememberUpdatedState(hasPermission)
    val needState = rememberUpdatedState(onNeedPermission)
    val startState = rememberUpdatedState(onStart)
    val armState = rememberUpdatedState(onArm)
    val endState = rememberUpdatedState(onEnd)

    val scale by animateFloatAsState(if (recording) 1.28f else 1f, label = "micScale")

    Box(
        Modifier
            .size(46.dp)
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .background(
                if (recording) {
                    androidx.compose.ui.graphics.Brush.linearGradient(
                        listOf(Color(0xFFEF5B5B), Color(0xFFC93A3A))
                    )
                } else {
                    androidx.compose.ui.graphics.Brush.linearGradient(listOf(Accent, AccentDeep))
                },
                CircleShape
            )
            .pointerInput(rtl) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)

                    if (!permissionState.value()) {
                        needState.value()
                        waitForUpOrCancellation()
                        return@awaitEachGesture
                    }

                    startState.value()

                    val limit = 90.dp.toPx()
                    var armed = false

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break

                        val dx = change.position.x - down.position.x
                        val toward = if (rtl) -dx else dx
                        val nowArmed = toward > limit

                        if (nowArmed != armed) {
                            armed = nowArmed
                            armState.value(nowArmed)
                        }

                        change.consume()
                    }

                    endState.value(armed)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        VIcon(VI.Mic, 24.dp, Color.White, 2f)
    }
}

private fun attachmentsDirSize(context: Context): Long {
    val base = context.getExternalFilesDir(null) ?: context.filesDir
    val dir = File(base, "attachments")
    return dir.listFiles()?.sumOf { it.length() } ?: 0L
}

private fun clearAttachmentsCache(context: Context) {
    val base = context.getExternalFilesDir(null) ?: context.filesDir
    File(base, "attachments").listFiles()?.forEach { it.delete() }
    context.cacheDir.listFiles()
        ?.filter { it.name.startsWith("vyro_") }
        ?.forEach { it.delete() }
    chatImageCache.evictAll()
}

private fun createFreeCropIntent(context: Context, source: Uri): Intent {
    val destination = Uri.fromFile(
        File(context.cacheDir, "vyro_attach_crop_${System.currentTimeMillis()}.jpg")
    )
    val options = UCrop.Options().apply {
        setToolbarTitle(localizedText("برش عکس"))
        setToolbarColor(android.graphics.Color.rgb(8, 10, 9))
        setStatusBarColor(android.graphics.Color.rgb(8, 10, 9))
        setToolbarWidgetColor(android.graphics.Color.WHITE)
        setActiveControlsWidgetColor(android.graphics.Color.rgb(54, 116, 92))
        setDimmedLayerColor(android.graphics.Color.BLACK)
        setShowCropFrame(true)
        setShowCropGrid(true)
        setHideBottomControls(false)
        setFreeStyleCropEnabled(true)
        setCompressionQuality(92)
        setCompressionFormat(Bitmap.CompressFormat.JPEG)
    }
    return UCrop.of(source, destination)
        .withMaxResultSize(2400, 2400)
        .withOptions(options)
        .getIntent(context)
}

private const val SESSION_PREFS = "vyro_session"
private const val API_BASE_URL = "https://5.144.133.108/vyro-api/"


/**
 * نگاشت نام مخاطبین محلی به شناسه کاربران VYRO.
 * پس از همگام‌سازی دفترچه تلفن ذخیره می‌شود تا در همه صفحات قابل استفاده باشد.
 */
private object LocalContactNames {
    private const val PREFS_NAME = "vyro_local_contacts"
    private const val KEY_NAMES = "user_names"

    val names = mutableStateMapOf<Int, String>()

    fun load(context: Context) {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_NAMES, null) ?: return
        try {
            val json = JSONObject(raw)
            val restored = mutableMapOf<Int, String>()
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val id = key.toIntOrNull() ?: continue
                val name = json.optString(key).trim()
                if (id > 0 && name.isNotBlank()) restored[id] = name
            }
            names.clear()
            names.putAll(restored)
        } catch (_: Exception) {
            // در صورت خراب بودن کش، نام نمایشی سرور استفاده می‌شود.
        }
    }

    fun update(context: Context, values: Map<Int, String>) {
        names.clear()
        names.putAll(values.filterValues { it.isNotBlank() })
        val json = JSONObject()
        names.forEach { (id, name) -> json.put(id.toString(), name) }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_NAMES, json.toString())
            .apply()
    }

    fun resolve(userId: Int?, fallback: String): String {
        val localName = userId?.let { names[it] }?.trim()
        return localName?.takeIf { it.isNotBlank() } ?: fallback
    }
}

// ======================= تاریخ و زمان (شمسی / میلادی) =======================

private val FA_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

private fun localizeDigits(text: String): String =
    if (activeLanguage == "en") text
    else buildString(text.length) {
        for (ch in text) append(if (ch in '0'..'9') FA_DIGITS[ch - '0'] else ch)
    }

private val JALALI_MONTHS = arrayOf(
    "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
    "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
)

/** تبدیل تاریخ میلادی به شمسی؛ خروجی: سال، ماه (۱..۱۲)، روز */
private fun gregorianToJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
    val gDays = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
    val gy2 = if (gm > 2) gy + 1 else gy
    var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) +
        ((gy2 + 399) / 400) + gd + gDays[gm - 1]
    var jy = -1595 + (33 * (days / 12053))
    days %= 12053
    jy += 4 * (days / 1461)
    days %= 1461
    if (days > 365) {
        jy += (days - 1) / 365
        days = (days - 1) % 365
    }
    val jm: Int
    val jd: Int
    if (days < 186) {
        jm = 1 + days / 31
        jd = 1 + days % 31
    } else {
        jm = 7 + (days - 186) / 30
        jd = 1 + (days - 186) % 30
    }
    return Triple(jy, jm, jd)
}

private fun parseServerTime(value: String?): java.util.Date? {
    if (value.isNullOrBlank() || value == "null") return null
    val formats = listOf("yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd'T'HH:mm:ss")
    return formats.firstNotNullOfOrNull { pattern ->
        runCatching {
            SimpleDateFormat(pattern, Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }.parse(value)
        }.getOrNull()
    }
}

private fun clockText(date: java.util.Date): String =
    localizeDigits(SimpleDateFormat("HH:mm", Locale.US).format(date))

/** تاریخ کامل: فارسی = شمسی، انگلیسی = میلادی. سال جاری بدون سال نمایش داده می‌شود. */
private fun dateText(date: java.util.Date): String {
    val cal = java.util.Calendar.getInstance().apply { time = date }
    val nowCal = java.util.Calendar.getInstance()
    val sameYear = cal.get(java.util.Calendar.YEAR) == nowCal.get(java.util.Calendar.YEAR)

    return if (activeLanguage == "en") {
        SimpleDateFormat(if (sameYear) "MMMM d" else "MMMM d, yyyy", Locale.ENGLISH).format(date)
    } else {
        val (jy, jm, jd) = gregorianToJalali(
            cal.get(java.util.Calendar.YEAR),
            cal.get(java.util.Calendar.MONTH) + 1,
            cal.get(java.util.Calendar.DAY_OF_MONTH)
        )
        val (nowJy, _, _) = gregorianToJalali(
            nowCal.get(java.util.Calendar.YEAR),
            nowCal.get(java.util.Calendar.MONTH) + 1,
            nowCal.get(java.util.Calendar.DAY_OF_MONTH)
        )
        val base = "$jd ${JALALI_MONTHS[jm - 1]}"
        localizeDigits(if (jy == nowJy) base else "$base $jy")
    }
}

/** تعداد روزهای تقویمی بین امروز و تاریخ داده‌شده (۰ = امروز، ۱ = دیروز) */
private fun daysAgo(date: java.util.Date): Int {
    fun startOfDay(d: java.util.Date): Long = java.util.Calendar.getInstance().apply {
        time = d
        set(java.util.Calendar.HOUR_OF_DAY, 12)
        set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0)
        set(java.util.Calendar.MILLISECOND, 0)
    }.timeInMillis
    val diff = startOfDay(java.util.Date()) - startOfDay(date)
    return Math.round(diff / 86_400_000.0).toInt()
}

/** سرخط جداکننده‌ی روزها در گفتگو: امروز / دیروز / تاریخ */
private fun dayHeaderText(date: java.util.Date): String =
    when (daysAgo(date)) {
        0 -> if (activeLanguage == "en") "Today" else "امروز"
        1 -> if (activeLanguage == "en") "Yesterday" else "دیروز"
        else -> dateText(date)
    }

/** کلید روز (برای گروه‌بندی پیام‌ها) بر اساس ساعت محلی دستگاه */
private fun dayKey(date: java.util.Date): Int {
    val cal = java.util.Calendar.getInstance().apply { time = date }
    return cal.get(java.util.Calendar.YEAR) * 1000 + cal.get(java.util.Calendar.DAY_OF_YEAR)
}

/** امروز: فقط ساعت | دیروز: «دیروز + ساعت» | قبل‌تر: تاریخ */
private fun formatPresenceLastSeen(value: String?): String? {
    val date = parseServerTime(value) ?: return null
    return when (daysAgo(date)) {
        0 -> clockText(date)
        1 -> if (activeLanguage == "en") "yesterday at ${clockText(date)}" else "دیروز ${clockText(date)}"
        else -> dateText(date)
    }
}

private fun presenceLabel(lastSeen: String?, bucket: String? = null): String {
    val en = activeLanguage == "en"
    val formatted = formatPresenceLastSeen(lastSeen)

    if (formatted != null) {
        val isClockOnly = parseServerTime(lastSeen)?.let { daysAgo(it) == 0 } == true
        return if (en) {
            if (isClockOnly) "last seen at $formatted" else "last seen $formatted"
        } else {
            "آخرین بازدید $formatted"
        }
    }

    // زمان دقیق مخفی است: بازه‌ی تقریبی بر اساس آخرین بازدید واقعی (از سرور)
    return when (bucket) {
        "week" -> if (en) "last seen within a week" else "آخرین بازدید ظرف یک هفته اخیر"
        "month" -> if (en) "last seen within a month" else "آخرین بازدید ظرف یک ماه اخیر"
        "long_ago" -> if (en) "last seen a long time ago" else "آخرین بازدید خیلی وقت پیش"
        else -> if (en) "last seen recently" else "آخرین بازدید به تازگی"
    }
}


private data class DeviceContact(
    val name: String,
    val phone: String,
    val normalizedPhone: String?
)

/** کش مشترک مخاطبین: نتیجه‌ی خواندن دفترچه تلفن و تطبیق با VYRO تا ۱۰ دقیقه معتبر است. */
private object ContactsCache {
    private const val TTL_MS = 10 * 60 * 1000L

    @Volatile var token: String = ""
    @Volatile var contacts: List<DeviceContact> = emptyList()
    @Volatile var matched: Map<String, ApiClient.SearchUser> = emptyMap()
    @Volatile var syncedAt: Long = 0L

    fun has(forToken: String): Boolean =
        token == forToken && syncedAt > 0L

    fun isFresh(forToken: String): Boolean =
        has(forToken) && android.os.SystemClock.elapsedRealtime() - syncedAt < TTL_MS

    fun store(forToken: String, list: List<DeviceContact>, users: Map<String, ApiClient.SearchUser>) {
        token = forToken
        contacts = list
        matched = users
        syncedAt = android.os.SystemClock.elapsedRealtime()
    }

    fun clear() {
        token = ""
        contacts = emptyList()
        matched = emptyMap()
        syncedAt = 0L
    }
}

/** اولین حرف قوی متن لاتین است؟ (برای چپ‌چین کردن پیام‌های انگلیسی) */
private fun isLtrText(text: String): Boolean {
    for (ch in text) {
        when (Character.getDirectionality(ch)) {
            Character.DIRECTIONALITY_LEFT_TO_RIGHT -> return true
            Character.DIRECTIONALITY_RIGHT_TO_LEFT,
            Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC -> return false
            else -> {}
        }
    }
    return false
}

private fun normalizePhoneForMatching(raw: String): String? {
    val converted = buildString {
        raw.forEach { char ->
            when (char) {
                in '۰'..'۹' -> append(char.code - '۰'.code)
                in '٠'..'٩' -> append(char.code - '٠'.code)
                else -> if (char.isDigit()) append(char)
            }
        }
    }

    var digits = converted
    if (digits.startsWith("0098")) digits = digits.removePrefix("0098")
    else if (digits.startsWith("98")) digits = digits.removePrefix("98")
    else if (digits.startsWith("0")) digits = digits.removePrefix("0")

    if (digits.length == 10 && digits.startsWith("9")) {
        return "+98$digits"
    }

    return null
}

/**
 * نام‌های ذخیره‌شده در دفترچه تلفن را بدون نیاز به باز کردن تب مخاطبین
 * با کاربران VYRO تطبیق می‌دهد تا در لیست گفتگوها و چت‌ها نمایش داده شوند.
 */
private fun refreshLocalContactNames(context: Context, token: String) {
    if (token.isBlank()) return
    val granted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.READ_CONTACTS
    ) == PackageManager.PERMISSION_GRANTED
    if (!granted) return

    Thread {
        val localContacts = readDeviceContacts(context)
        val phones = localContacts.mapNotNull { it.normalizedPhone }.distinct()
        if (phones.isEmpty()) return@Thread

        ApiClient.matchContacts(token, phones) { result ->
            result.onSuccess { users ->
                val localNamesByPhone = localContacts.mapNotNull { contact ->
                    contact.normalizedPhone?.let { it to contact.name }
                }.toMap()

                val namesByUserId = users.mapNotNull { user ->
                    val normalized = user.matchedPhone
                        ?.let { normalizePhoneForMatching(it) }
                    val localName = normalized?.let { localNamesByPhone[it] }
                    if (localName.isNullOrBlank()) null else user.id to localName
                }.toMap()

                LocalContactNames.update(context, namesByUserId)

                ContactsCache.store(
                    token,
                    localContacts,
                    users.mapNotNull { user ->
                        user.matchedPhone
                            ?.let { normalizePhoneForMatching(it) }
                            ?.let { normalized -> normalized to user }
                    }.toMap()
                )
            }
        }
    }.start()
}

private fun readDeviceContacts(context: Context): List<DeviceContact> {
    val contactsByPhone = linkedMapOf<String, DeviceContact>()
    val projection = arrayOf(
        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
        ContactsContract.CommonDataKinds.Phone.NUMBER
    )

    try {
        context.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            projection,
            null,
            null,
            "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} COLLATE LOCALIZED ASC"
        )?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME
            )
            val phoneIndex = cursor.getColumnIndex(
                ContactsContract.CommonDataKinds.Phone.NUMBER
            )

            if (nameIndex >= 0 && phoneIndex >= 0) {
                while (cursor.moveToNext()) {
                    val name = cursor.getString(nameIndex)?.trim().orEmpty()
                    val phone = cursor.getString(phoneIndex)?.trim().orEmpty()
                    if (phone.isBlank()) continue
                    val normalized = normalizePhoneForMatching(phone)
                    val key = normalized ?: phone.filter { it.isDigit() }

                    if (key.isNotBlank() && !contactsByPhone.containsKey(key)) {
                        contactsByPhone[key] = DeviceContact(
                            name = name.ifBlank { phone },
                            phone = phone,
                            normalizedPhone = normalized
                        )
                    }
                }
            }
        }
    } catch (_: SecurityException) {
        return emptyList()
    } catch (_: Exception) {
        return emptyList()
    }

    return contactsByPhone.values.toList()
}


private var activeLanguage by mutableStateOf("fa")

private val baseTranslations: Map<String, String> = mapOf(
        "گفتگوها" to "Chats", "مخاطبین" to "Contacts", "تنظیمات" to "Settings",
        "حساب کاربری" to "Account", "پروفایل" to "Profile", "پروفایل من" to "My profile",
        "حریم خصوصی و امنیت" to "Privacy & Security", "اعلان‌ها" to "Notifications",
        "زبان" to "Language", "درباره وایرو" to "About VYRO", "اصلی" to "Main",
        "خصوصی" to "Private", "گروه" to "Group", "گفتگوی جدید" to "New chat",
        "گفتگوی خصوصی" to "Private chat", "نام کاربری مخاطب" to "Contact username",
        "نام گروه" to "Group name", "نام کاربری اعضا" to "Members' usernames",
        "ساخت گروه" to "Create group", "شروع گفتگو" to "Start chat",
        "گفتگوی جدید" to "New chat", "شروع گفتگوی جدید" to "Start a new chat",
        "هنوز گفتگویی نداری" to "No chats yet",
        "برای شروع، یک گفتگوی جدید بساز." to "Create a new chat to get started.",
        "ارتباط ساده، سریع و امن" to "Simple, fast and secure communication",
        "تلاش دوباره" to "Try again", "مخاطبی نمایش داده نمی‌شود" to "No contacts to display",
        "افرادی که می‌توانی با آن‌ها گفتگو کنی" to "People you can chat with",
        "برای شروع گفتگو، نام کاربری فرد را وارد کن." to "Search by username to start a chat.",
        "پروفایل عمومی" to "Public profile", "شروع گفتگو با این کاربر" to "Start chat",
        "نام نمایشی" to "Display name", "نام کاربری" to "Username",
        "شماره تلفن (اختیاری)" to "Phone number (optional)", "شماره تلفن" to "Phone number",
        "درباره من" to "About me", "ذخیره تغییرات" to "Save changes",
        "در حال ذخیره..." to "Saving...", "در حال آپلود تصویر..." to "Uploading image...",
        "برای تغییر عکس پروفایل لمس کن" to "Tap to change profile photo",
        "عکس پروفایل با موفقیت تغییر کرد." to "Profile photo updated successfully.",
        "اطلاعات پروفایل با موفقیت ذخیره شد." to "Profile saved successfully.",
        "حذف برای من" to "Delete for me", "حذف برای همه" to "Delete for everyone",
        "ویرایش پیام" to "Edit message", "عملیات پیام" to "Message actions",
        "بستن" to "Close", "انصراف" to "Cancel", "ذخیره" to "Save",
        "حذف" to "Delete", "پیامت رو بنویس..." to "Write a message...",
        "این پیام برای همه‌ی اعضای گفتگو حذف می‌شود." to "This message will be deleted for everyone in the chat.",
        "این پیام فقط از گفتگوی تو حذف می‌شود." to "This message will be deleted only from your chat.",
        "هنوز پیامی در این گفتگو نیست" to "No messages in this chat yet",
        "این پیام حذف شده است" to "This message was deleted",
        "این پیام از گفتگوی تمام اعضا حذف می‌شود." to "This message will be deleted for everyone.",
        "این پیام فقط از گفتگوی شما حذف می‌شود." to "This message will be deleted only for you.",
        "ویرایش‌شده · " to "Edited · ", "اعضای گروه" to "Group members",
        "مالک" to "Owner", "مدیریت" to "Admin",
        "مدیریت حساب و تنظیمات برنامه" to "Manage your account and app settings",
        "خروج از حساب کاربری" to "Log out", "پروفایل من" to "My profile",
        "زبان برنامه" to "App language", "فارسی" to "Persian", "انگلیسی" to "English",
        "فارسی — زبان فعلی" to "Persian — current language",
        "پشتیبانی از زبان‌های دیگر در نسخه‌های آینده" to "More languages may be added later",
        "VYRO Chat" to "VYRO Chat", "محصولی از مجموعه VYRO" to "A product by VYRO",
        "ارتباط حساب با سرور" to "Account-server connection",
        "مدیریت نشست ورود" to "Manage login session",
        "خروج از حساب در بخش حساب کاربری" to "Log out from the Account section",
        "اعلان پیام‌های جدید" to "New message notifications",
        "صدای اعلان" to "Notification sound", "لرزش" to "Vibration",
        "نمایش پیش‌نمایش پیام" to "Show message preview",
        "اسکرول خودکار پیام‌ها" to "Auto-scroll messages",
        "امنیت حساب و حریم خصوصی در VYRO" to "VYRO account security and privacy",
        "ارتباط ساده، سریع و امن" to "Simple, fast and secure communication",
        "برای خروج، دوباره دکمه برگشت را بزنید" to "Press back again to exit",
        "دریافت گفتگوها ناموفق بود" to "Could not load chats",
        "دریافت پیام‌ها ناموفق بود" to "Could not load messages",
        "ارسال پیام ناموفق بود" to "Could not send message",
        "دریافت پروفایل ناموفق بود" to "Could not load profile",
        "ذخیره اطلاعات ناموفق بود" to "Could not save profile",
        "آپلود عکس ناموفق بود" to "Could not upload photo",
        "عکس پروفایل" to "Profile photo",
        "جست‌وجوی نام یا نام کاربری..." to "Search name or username...",
        "تمام مخاطبین گوشی و اعضای VYRO" to "All phone contacts and VYRO members",
        "جست‌وجوی نام یا شماره..." to "Search name or phone...",
        "همگام‌سازی" to "Sync",
        "عضو VYRO" to "VYRO member",
        "گفتگو" to "Chat",
        "دعوت" to "Invite",
        "ساخت گروه" to "Create group",
        "ساخت گروه ناموفق بود" to "Could not create group",
        "مخاطبی با شماره موبایل معتبر پیدا نشد." to "No contacts with valid mobile numbers were found.",
        "برای نمایش دفترچه تلفن، دسترسی مخاطبین لازم است." to "Contacts permission is required to show your phonebook.",
        "دادن دسترسی" to "Grant permission",
        "مخاطبی در دفترچه تلفن پیدا نشد." to "No contacts found in your phonebook.",
        "نتیجه‌ای پیدا نشد" to "No results found",
        "لینک دانلود رسمی VYRO Chat: (به‌زودی)" to "Official VYRO Chat download link: (coming soon)",
        "نتیجه‌ای پیدا نشد" to "No results found",
        "در حال جست‌وجو..." to "Searching...",
        "هنوز پیامی ارسال نشده" to "No messages sent yet",
        "نام گروه را وارد کن" to "Enter a group name",
        "مثلاً: user1, user2" to "Example: user1, user2",
        "نام‌های کاربری را با کاما جدا کن." to "Separate usernames with commas.",
        "مثلاً: vyro_user" to "Example: vyro_user",
        "در حال ساخت..." to "Creating...",
        "نام گروه را وارد کن." to "Enter a group name.",
        "نام کاربری حداقل یک عضو را وارد کن." to "Enter at least one member username.",
        "ساخت گروه ناموفق بود" to "Could not create group",
        "نام کاربری را وارد کن." to "Enter a username.",
        "ساخت گفتگو ناموفق بود" to "Could not create chat",
        "متن جدید پیام..." to "New message text...",
        "ویرایش پیام ناموفق بود" to "Could not edit message",
        "حذف پیام ناموفق بود" to "Could not delete message",
        "در حال حذف..." to "Deleting...",
        "دریافت گفتگو ناموفق بود" to "Could not load chat",
        "شروع گفتگو ناموفق بود" to "Could not start chat",
        "درباره VYRO" to "About VYRO",
        "زبان موردنظر را انتخاب کن" to "Choose your preferred language",
        "کاربر VYRO" to "VYRO user",
        "خواندن تصویر ناموفق بود" to "Could not read image",
        "حجم تصویر نباید بیشتر از ۵ مگابایت باشد." to "Image must be 5 MB or smaller.",
        "فرمت تصویر باید JPG، PNG یا WebP باشد." to "Image must be JPG, PNG, or WebP.",
        "چند کلمه درباره خودت..." to "A few words about you...",
        "نام نمایشی نمی‌تواند خالی باشد." to "Display name cannot be empty.",
        "نام نمایشی نباید بیشتر از ۱۰۰ کاراکتر باشد." to "Display name cannot exceed 100 characters.",
        "نام کاربری باید ۳ تا ۵۰ کاراکتر و فقط شامل حروف انگلیسی، عدد یا _ باشد." to "Username must be 3–50 characters and contain only English letters, numbers, or underscores.",
        "شماره تلفن نباید بیشتر از ۲۰ کاراکتر باشد." to "Phone number cannot exceed 20 characters.",
        "بیو نباید بیشتر از ۵۰۰ کاراکتر باشد." to "Bio cannot exceed 500 characters.",
        "جست‌وجوی مخاطبین ناموفق بود" to "Could not search contacts",
        "برای پیدا کردن افراد، نام یا نام کاربری را جست‌وجو کن." to "Search by name or username to find people.",
        "آپلود عکس گروه ناموفق بود" to "Could not upload group photo",
        "این پیام حذف شده است" to "This message was deleted",
        "📷 تصویر" to "📷 Photo",
        "📎 فایل" to "📎 File",
        "گفتگوی خصوصی" to "Private chat",
        "این پیام حذف شده است" to "This message was deleted"
    
)

private val extraTranslations: Map<String, String> = mapOf(
    "تنظیم عکس پروفایل" to "Adjust profile photo",
    "برش عکس" to "Crop photo",
    "آخرین بازدید به تازگی" to "Last seen recently",
    "تصویر" to "Image",
    "📷 تصویر قابل نمایش نیست" to "📷 Image can’t be displayed",
    "دانلود عکس" to "Download photo",
    "برنامه\u200cای برای باز کردن این فایل پیدا نشد" to "No app found to open this file",
    "دانلود فایل ناموفق بود" to "File download failed",
    "فایل" to "File",
    "ارسال عکس" to "Send photo",
    "ارسال فایل" to "Send file",
    "برش" to "Crop",
    "پیش\u200cنمایش" to "Preview",
    "افزودن کپشن..." to "Add a caption...",
    "ارسال" to "Send",
    "خواندن فایل ناموفق بود یا حجم آن بیشتر از ۲۵ مگابایت است" to "Could not read the file, or it is larger than 25 MB",
    "ارسال فایل ناموفق بود" to "Could not send file",
    "پاک\u200cکردن تاریخچه ناموفق بود" to "Could not clear history",
    "خروج از گروه ناموفق بود" to "Could not leave group",
    "پاک\u200cکردن تاریخچه" to "Clear history",
    "تاریخچه این گفتگو فقط از حساب تو پاک می\u200cشود." to "This chat history will be cleared from your account only.",
    "در حال انجام..." to "Working...",
    "پاک\u200cکردن" to "Clear",
    "مسدودکردن کاربر" to "Block user",
    "با مسدودکردن این کاربر، گفتگو را ترک می\u200cکنی و دیگر نمی\u200cتوانی از این مسیر با او ارتباط بگیری." to "If you block this user, you will leave this chat and won’t be able to contact them this way.",
    "مسدودکردن کاربر ناموفق بود" to "Could not block user",
    "مسدودکردن" to "Block",
    "ترک گروه" to "Leave group",
    "مطمئنی می\u200cخواهی از این گروه خارج شوی؟" to "Are you sure you want to leave this group?",
    "در حال خروج..." to "Leaving...",
    "آنلاین" to "Online",
    "جست\u200cوجو در گفتگو" to "Search in chat",
    "پاک\u200cکردن تاریخچه برای من" to "Clear history for me",
    "جست\u200cوجوی متن پیام..." to "Search message text...",
    "عکس" to "Photo",
    "همگام\u200cسازی مخاطبین ناموفق بود" to "Could not sync contacts",
    "پاک\u200cکردن انتخاب" to "Clear selection",
    "اعضای VYRO" to "VYRO members",
    "دعوت به VYRO" to "Invite to VYRO",
    "برنامه پیامک در دسترس نیست." to "No SMS app is available.",
    "این کاربر را مسدود کرده\u200cای" to "You have blocked this user",
    "رفع مسدودی ناموفق بود" to "Could not unblock user",
    "رفع مسدودی" to "Unblock",
    "مسدود کردن کاربر" to "Block user",
    "این کاربر دیگه نمی\u200cتونه به تو پیام بده و تو هم نمی\u200cتونی به اون پیام بدی. هر وقت خواستی از همین صفحه رفع مسدودی می\u200cکنی." to "This user won’t be able to message you and you won’t be able to message them. You can unblock them from this page at any time.",
    "مسدود کردن کاربر ناموفق بود" to "Could not block user",
    "مسدود کن" to "Block",
    "دریافت اطلاعات گروه ناموفق بود" to "Could not load group info",
    "عملیات ناموفق بود" to "Action failed",
    "اطلاعات گروه" to "Group info",
    "اطلاعات گروه در دسترس نیست" to "Group info is not available",
    "توضیحات" to "Description",
    "ویرایش اطلاعات" to "Edit info",
    "افزودن عضو" to "Add member",
    "اعضا" to "Members",
    " (شما)" to " (You)",
    "مدیر" to "Admin",
    "خروج از گروه" to "Leave group",
    "حذف گروه" to "Delete group",
    "ویرایش اطلاعات گروه" to "Edit group info",
    "توضیحات (اختیاری)" to "Description (optional)",
    "شماره موبایل کاربر" to "User’s mobile number",
    "کاربری با این شماره پیدا نشد" to "No user found with this number",
    "جستجوی کاربر ناموفق بود" to "User search failed",
    "افزودن" to "Add",
    "ارتقا به مدیر" to "Promote to admin",
    "عزل از مدیری" to "Remove as admin",
    "حذف از گروه" to "Remove from group",
    "مطمئنی می\u200cخوای از این گروه خارج بشی؟" to "Are you sure you want to leave this group?",
    "خروج" to "Leave",
    "گروه برای همه\u200cی اعضا حذف می\u200cشه و برنمی\u200cگرده. مطمئنی؟" to "The group will be deleted for all members and can’t be restored. Are you sure?",
    "نمایش" to "Display",
    "اندازه متن پیام\u200cها" to "Message text size",
    "کوچک" to "Small",
    "متوسط" to "Medium",
    "بزرگ" to "Large",
    "خیلی بزرگ" to "Extra large",
    "این یک پیام نمونه است." to "This is a sample message.",
    "ارسال پیام" to "Sending",
    "ارسال با دکمه Enter" to "Send with Enter key",
    "دکمه Enter کیبورد پیام را می\u200cفرستد." to "The keyboard’s Enter key sends the message.",
    "اسکرول خودکار به آخرین پیام" to "Auto-scroll to latest message",
    "با رسیدن پیام جدید، گفتگو به پایین می\u200cرود." to "The chat scrolls down when a new message arrives.",
    "رسانه" to "Media",
    "دانلود خودکار عکس\u200cها" to "Auto-download photos",
    "اگر خاموش باشد، عکس\u200cهای دریافتی با لمس دانلود می\u200cشوند." to "When off, received photos are downloaded when you tap them.",
    "ذخیره عکس\u200cهای دریافتی در گالری" to "Save received photos to gallery",
    "عکس\u200cها در پوشه VYRO ذخیره می\u200cشوند (اندروید ۱۰ به بالا)." to "Photos are saved to the VYRO folder (Android 10 and above).",
    "امنیت" to "Security",
    "تأیید پیش از حذف" to "Confirm before deleting",
    "قبل از حذف پیام، پاک\u200cکردن تاریخچه و ترک گروه تأیید گرفته می\u200cشود." to "Ask for confirmation before deleting a message, clearing history or leaving a group.",
    "حافظه" to "Storage",
    "فایل\u200cهای دانلودشده" to "Downloaded files",
    "پاک\u200cسازی" to "Clean up",
    "هیچ\u200cکس" to "Nobody",
    "همه" to "Everyone",
    "ذخیره آنلاین انجام نشد؛ تغییرات روی این دستگاه باقی ماند." to "Could not save online; changes were kept on this device.",
    "دریافت تنظیمات از سرور ناموفق بود." to "Could not load settings from the server.",
    "در حال دریافت تنظیمات..." to "Loading settings...",
    "مشخص کن چه کسانی به اطلاعات پروفایلت دسترسی داشته باشند." to "Choose who can see your profile information.",
    "نمایش آنلاین بودن" to "Show online status",
    "نمایش آخرین بازدید" to "Show last seen",
    "نمایش تصویر پروفایل" to "Show profile photo",
    "نمایش شماره موبایل" to "Show mobile number",
    "نمایش درباره من" to "Show about me",
    "دانلود خودکار رسانه\u200cها" to "Auto-download media",
    "ذخیره رسانه\u200cهای دریافتی" to "Save received media",
    "تأیید پیش از حذف گفتگو" to "Confirm before deleting chats",
    "شماره تلفن حساب" to "Account phone number",
    "شماره ثبت\u200cشده حساب" to "Registered account number",
    "شماره تلفن و رمز عبور را وارد کن" to "Enter your phone number and password",
    "ورود ناموفق بود" to "Login failed",
    "تمام فیلدها را تکمیل کن" to "Fill in all fields",
    "رمز عبور باید حداقل ۸ کاراکتر باشد" to "Password must be at least 8 characters",
    "حساب ساخته شد؛ لطفاً دوباره وارد شو" to "Account created; please log in again",
    "ثبت\u200cنام ناموفق بود" to "Sign-up failed",
    "ساخت حساب کاربری" to "Create account",
    "ورود به حساب کاربری" to "Log in to your account",
    "به دنیای VYRO خوش اومدی" to "Welcome to VYRO",
    "برای ادامه وارد حساب خودت شو" to "Log in to continue",
    "شماره تلفن همراه" to "Mobile number",
    "رمز عبور" to "Password",
    "ساخت حساب و ورود" to "Create account & log in",
    "ورود" to "Log in",
    "قبلاً حساب ساختی؟ " to "Already have an account? ",
    "حساب کاربری نداری؟ " to "Don’t have an account? ",
    "وارد شو" to "Log in",
    "ثبت\u200cنام کن" to "Sign up",
    "خطا در ارتباط با سرور" to "Server connection error",
    "درخواست ناموفق بود" to "Request failed",
    "اطلاعات ورود از سرور دریافت نشد" to "Login data was not received from the server",
    "اطلاعات کاربر موجود نیست" to "User data is not available",
    "متن پیام نمی\u200cتواند خالی باشد" to "Message text can’t be empty",
    "شناسه گفتگو معتبر نیست" to "Invalid chat ID",
    "فایل خالی است" to "The file is empty",
    "حجم فایل نباید بیشتر از ۲۵ مگابایت باشد" to "File size must not exceed 25 MB",
    "شناسه کاربر معتبر نیست" to "Invalid user ID",
    "شناسه مخاطب معتبر نیست" to "Invalid contact ID",
    "شناسه گفتگو از سرور دریافت نشد" to "Chat ID was not received from the server",
    "برای ساخت گفتگو باید شناسه عددی مخاطب ارسال شود" to "A numeric contact ID is required to create a chat",
    "نام گروه و حداقل یک عضو معتبر لازم است" to "A group name and at least one valid member are required",
    "شناسه گروه از سرور دریافت نشد" to "Group ID was not received from the server",
    "اعضای گروه باید با شناسه عددی ارسال شوند" to "Group members must be sent as numeric IDs",
    "پروفایل باید با شناسه عددی کاربر دریافت شود" to "A profile must be requested by numeric user ID",
    "شناسه گروه معتبر نیست" to "Invalid group ID",
    "فایل تصویر خالی است" to "The image file is empty",
    "خطا در آپلود عکس" to "Photo upload error",
    "روش درخواست پشتیبانی نمی\u200cشود." to "Request method is not supported.",
    "اطلاعات ارسالی معتبر نیست." to "The submitted data is not valid.",
    "تمام فیلدها را تکمیل کنید." to "Please fill in all fields.",
    "شماره موبایل نامعتبر است." to "Invalid mobile number.",
    "نام نمایشی باید بین ۲ تا ۱۰۰ نویسه باشد." to "Display name must be 2 to 100 characters.",
    "رمز عبور باید حداقل ۸ کاراکتر باشد." to "Password must be at least 8 characters.",
    "این شماره قبلاً ثبت\u200cنام کرده است." to "This number is already registered.",
    "حساب کاربری با موفقیت ساخته شد." to "Account created successfully.",
    "خطا در ارتباط با پایگاه داده." to "Database connection error.",
    "خطای غیرمنتظره\u200cای رخ داد؛ دوباره تلاش کنید." to "An unexpected error occurred; please try again.",
    "به\u200cروزرسانی وضعیت کاربر ناموفق بود." to "Could not update user status.",
    "درخواست نامعتبر است." to "Invalid request.",
    "کاربر انتخاب\u200cشده معتبر نیست." to "The selected user is not valid.",
    "کاربر پیدا نشد." to "User not found.",
    "عملیات معتبر نیست." to "Invalid action.",
    "تنظیمات مسدودسازی ذخیره شد." to "Block settings saved.",
    "امکان ایجاد گفتگو با این کاربر وجود ندارد." to "It is not possible to start a chat with this user.",
    "شناسه گفتگو معتبر نیست." to "Invalid chat ID.",
    "شما عضو این گفتگو نیستید." to "You are not a member of this chat.",
    "گفتگو خوانده شد." to "Chat marked as read.",
    "ثبت وضعیت خواندن ناموفق بود." to "Could not mark as read.",
    "روش درخواست نامعتبر است." to "Invalid request method.",
    "شناسه گروه معتبر نیست." to "Invalid group ID.",
    "گروه پیدا نشد." to "Group not found.",
    "دریافت اطلاعات گروه ناموفق بود." to "Could not load group info.",
    "گروه پیدا نشد یا عضو آن نیستید." to "Group not found, or you are not a member.",
    "اجازه تغییر اطلاعات گروه را ندارید." to "You don’t have permission to change group info.",
    "نام یا توضیحات گروه معتبر نیست." to "The group name or description is not valid.",
    "اجازه افزودن عضو ندارید." to "You don’t have permission to add members.",
    "فهرست اعضا معتبر نیست." to "The member list is not valid.",
    "عضو معتبری انتخاب نشده است." to "No valid member was selected.",
    "یکی از کاربران پیدا نشد." to "One of the users was not found.",
    "اجازه حذف عضو ندارید." to "You don’t have permission to remove members.",
    "عضو پیدا نشد." to "Member not found.",
    "مالک گروه قابل حذف نیست." to "The group owner can’t be removed.",
    "فقط مالک می\u200cتواند مدیر را حذف کند." to "Only the owner can remove an admin.",
    "برای خروج از گروه از گزینه خروج استفاده کنید." to "Use the leave option to leave the group.",
    "فقط مالک گروه می\u200cتواند مدیر تعیین کند." to "Only the group owner can appoint admins.",
    "عضو عادی موردنظر پیدا نشد." to "The regular member was not found.",
    "فقط مالک گروه می\u200cتواند مدیر را عزل کند." to "Only the group owner can remove admins.",
    "مدیر موردنظر پیدا نشد." to "The admin was not found.",
    "فقط مالک می\u200cتواند گروه را حذف کند." to "Only the owner can delete the group.",
    "عملیات گروه معتبر نیست." to "Invalid group action.",
    "عملیات گروه با موفقیت انجام شد." to "Group action completed successfully.",
    "شماره موبایل و رمز عبور را وارد کنید." to "Enter your mobile number and password.",
    "شماره موبایل یا رمز عبور اشتباه است." to "Incorrect mobile number or password.",
    "ورود با موفقیت انجام شد." to "Logged in successfully.",
    "امکان ارسال پیام در این گفتگو وجود ندارد." to "You can’t send messages in this chat.",
    "سابقه گفتگو فقط برای حساب شما پاک شد." to "Chat history was cleared for your account only.",
    "پاک\u200cسازی سابقه گفتگو ناموفق بود." to "Could not clear chat history.",
    "حساب کاربری پیدا نشد." to "Account not found.",
    "مقدار یکی از تنظیمات حریم خصوصی معتبر نیست." to "One of the privacy settings has an invalid value.",
    "تنظیمات ذخیره شد." to "Settings saved.",
    "خطای سرور هنگام ذخیره تنظیمات." to "Server error while saving settings.",
    "حجم فایل باید کمتر از ۲۵ مگابایت باشد." to "File size must be under 25 MB.",
    "حجم فایل بیشتر از حد مجاز است." to "The file is larger than the allowed limit.",
    "گفتگو" to "Chat",
    "گروه جدید" to "New group",
    "از این گروه خارج می‌شی و دیگه پیام‌های جدیدش رو نمی‌بینی." to "You will leave this group and stop seeing its new messages.",
    "این گفتگو فقط از فهرست و حساب تو حذف می‌شه. طرف مقابل چیزی متوجه نمی‌شه." to "This chat will only be removed from your list. The other person won't be notified.",
    "حذف گفتگو" to "Delete chat",
    "کاربری پیدا نشد" to "User not found",
    "کاربری با این نام کاربری پیدا نشد" to "No user found with this username",
    "نام کاربری را وارد کن" to "Enter a username",
    "جست‌وجوی نام، شماره یا @نام‌کاربری" to "Search name, number or @username",
    "نام کاربری را کامل بنویس و روی «پیدا کردن» بزن" to "Type the full username and tap “Find”",
    "مخاطب VYROای پیدا نشد" to "No VYRO contacts found",
    "برای انتخاب از مخاطبین، دسترسی مخاطبین لازم است." to "Contacts access is required to pick from your contacts.",
    "این کاربر از قبل عضو گروه است" to "This user is already in the group",
    "اعضای گروه را از مخاطبین انتخاب کن" to "Choose group members from your contacts",
    "حداقل یک عضو انتخاب کن." to "Select at least one member.",
    "لینک دعوت معتبر نیست" to "The invite link is not valid",
    "باز کردن گروه" to "Open group",
    "پیوستن به گروه" to "Join group",
    "لینک دعوت گروه" to "Group invite link",
    "لینک در دسترس نیست" to "Link unavailable",
    "ساخت لینک دعوت ناموفق بود" to "Could not create the invite link",
    "ارسال لینک" to "Share link",
    "لینک کپی شد" to "Link copied",
    "کپی لینک" to "Copy link",
    "ساخت لینک جدید" to "New link",
    "حداقل یک نفر را انتخاب کن." to "Select at least one person.",
    "نام کاربری (اختیاری)" to "Username (optional)",
    "مثلاً: ali_vyro" to "e.g. ali_vyro",
    "حروف انگلیسی، عدد و _ (حداقل ۵ نویسه). دیگران با این نام می‌توانند تو را پیدا کنند." to "English letters, numbers and _ (at least 5 characters). Others can find you with this name.",
    "نام کاربری باید ۵ تا ۳۲ نویسه، انگلیسی و بدون فاصله باشد و با حرف شروع شود." to "Username must be 5–32 characters, English letters/numbers/_ with no spaces, and start with a letter.",
    "مطمئنی می‌خوای از حساب خارج بشی؟" to "Are you sure you want to log out?",
    "پیوستن به گروه ناموفق بود" to "Could not join the group",
    "نام کاربری باید ۵ تا ۳۲ نویسه و شامل حروف انگلیسی، عدد و _ باشد و با حرف شروع شود." to "Username must be 5–32 characters of English letters, numbers or _ and start with a letter.",
    "این نام کاربری قبلاً گرفته شده است." to "This username is already taken.",
    "اجازه ساخت لینک دعوت را ندارید." to "You don't have permission to create an invite link.",
    "گفتگو از فهرست شما حذف شد." to "Chat removed from your list.",
    "برای گروه از گزینه ترک گروه استفاده کن." to "Use “Leave group” for groups.",
    "حذف گفتگو ناموفق بود." to "Could not delete the chat.",
    "این لینک دعوت معتبر نیست یا منقضی شده است." to "This invite link is invalid or has expired.",
    "ظرفیت این گروه تکمیل شده است." to "This group is full.",
    "پیوستن به گروه ناموفق بود." to "Could not join the group.",
    "لینک دعوت معتبر نیست." to "The invite link is not valid.",
    "پیام‌های ذخیره‌شده" to "Saved Messages",
    "فقط برای تو" to "Only visible to you",
    "فروشگاه" to "Store",
    "به‌زودی" to "Coming soon",
    "فروشگاه VYRO به‌زودی راه‌اندازی می‌شود." to "The VYRO store is launching soon.",
    "پیام‌های ذخیره‌شده قابل حذف نیست." to "Saved Messages can’t be deleted.",
    "پاسخ" to "Reply",
    "ارسال به گفتگوی دیگر" to "Forward",
    "کپی متن" to "Copy text",
    "متن کپی شد" to "Text copied",
    "ارسال به..." to "Forward to...",
    "ارسال با نام فرستنده" to "Forward with sender name",
    "ارسال بدون نام فرستنده" to "Forward without sender name",
    "با نام فرستنده، بالای پیام «ارسال‌شده از …» نمایش داده می‌شود." to "With sender name, “Forwarded from …” is shown above the message.",
    "جست‌وجوی گفتگو..." to "Search chats...",
    "پیام ارسال شد" to "Message sent",
    "پیام اصلی در دسترس نیست" to "Original message unavailable",
    "امکان ارسال پیام به این گفتگو وجود ندارد." to "You can’t send messages to this chat.",
    "پیام پیدا نشد." to "Message not found.",
    "اطلاعات ارسال معتبر نیست." to "Invalid forward request.",
    "این پیام قابل ارسال نیست." to "This message can’t be forwarded.",
    "ذخیره در دانلودها" to "Save to Downloads",
    "در دانلودها ذخیره شد" to "Saved to Downloads",
    "ذخیره‌سازی ناموفق بود" to "Could not save the file",
    "برای ذخیره در دانلودها اجازه‌ی دسترسی به حافظه لازم است" to "Storage permission is needed to save to Downloads",
    "ارسال به پیام‌های ذخیره‌شده" to "Send to Saved Messages",
    "در پیام‌های ذخیره‌شده ذخیره شد" to "Saved to Saved Messages",
    "پیام‌های ذخیره‌شده پیدا نشد" to "Saved Messages not found",
    "اطلاعات رویداد معتبر نیست." to "Invalid event data.",
    "🎤 پیام صوتی" to "🎤 Voice message",
    "🎬 ویدیو" to "🎬 Video",
    "ارسال ویدیو" to "Send video",
    "ویدیو" to "Video",
    "برای لغو بکش" to "Slide to cancel",
    "رها کن تا لغو شود" to "Release to cancel",
    "برای ضبط ویس، دکمه‌ی میکروفون را نگه دارید" to "Hold the microphone button to record",
    "برای ضبط ویس اجازه‌ی میکروفون لازم است" to "Microphone permission is needed to record",
    "اجازه داده شد؛ دکمه‌ی میکروفون را نگه دارید" to "Allowed — now hold the microphone button",
    "شروع ضبط ممکن نشد" to "Could not start recording",
    "پخش ناموفق بود" to "Playback failed",
    "ویدیو قابل پخش نیست" to "This video can’t be played",
    "بی‌صدا کردن اعلان" to "Mute notifications",
    "فعال‌کردن اعلان گفتگو" to "Unmute notifications",
    "بی‌صدا کردن اعلان این گفتگو" to "Mute this chat",
    "۱ ساعت" to "1 hour",
    "۸ ساعت" to "8 hours",
    "۲ روز" to "2 days",
    "۱ هفته" to "1 week",
    "همیشه" to "Forever",
    "اعلان این گفتگو بی‌صدا شد" to "Chat muted",
    "اعلان این گفتگو فعال شد" to "Chat unmuted",
    "اعلان پیام‌ها" to "Message notifications",
    "اعلان پیام‌های تازه‌ی گفتگوهای شخصی و گروه‌ها. با خاموش‌کردن، هیچ اعلانی نمایش داده نمی‌شود." to "Notifications for new messages in private chats and groups. When off, no notification is shown.",
    "اعلان در سیستم بسته است" to "Notifications are blocked in system settings",
    "برای دیدن اعلان‌ها، اجازه‌ی اعلان را در تنظیمات گوشی روشن کن." to "Turn on the notification permission in your phone settings to see notifications.",
    "بدون محدودیت باتری" to "No battery restrictions",
    "برای رسیدن مطمئن اعلان‌ها وقتی برنامه بسته است، محدودیت باتری را برای VYRO بردار." to "Remove the battery restriction for VYRO so notifications arrive reliably when the app is closed.",
    "اعلان ثابت اتصال" to "Connection notification",
    "برای دریافت پیام‌ها یک اعلان ثابت و کم‌اهمیت نمایش داده می‌شود؛ از اینجا می‌توانی آن را پنهان کنی." to "A persistent low-priority notification is shown to receive messages; you can hide it from here.",
    "وقتی برنامه بسته است، پیام‌های جدید حدوداً هر ۱۵ دقیقه یک‌بار (یا دیرتر، بسته به محدودیت باتری گوشی) بررسی می‌شوند." to "When the app is closed, new messages are checked about every 15 minutes (or later, depending on your phone’s battery limits)."
)

// متن‌هایی که عدد داخلشان است (مثلاً تعداد اعضا)
private fun localizeDynamic(value: String): String {
    Regex("^(\\d+) عضو$").matchEntire(value)?.let {
        val n = it.groupValues[1]
        return if (n == "1") "1 member" else "$n members"
    }

    Regex("^(\\d+) عضو انتخاب\u200cشده$").matchEntire(value)?.let {
        return it.groupValues[1] + " selected"
    }

    Regex("^پاسخ نامعتبر از سرور \\((\\d+)\\)$").matchEntire(value)?.let {
        return "Invalid server response (" + it.groupValues[1] + ")"
    }

    return value
}

internal fun localizedText(value: String): String {
    if (activeLanguage != "en") return value

    extraTranslations[value]?.let { return it }
    baseTranslations[value]?.let { return it }

    return localizeDynamic(value)
}

// همه Text(...) های این فایل از این تابع رد می‌شوند تا متن‌ها به زبان انتخابی نمایش داده شوند
@Composable
private fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: androidx.compose.ui.unit.TextUnit = androidx.compose.ui.unit.TextUnit.Unspecified,
    fontStyle: androidx.compose.ui.text.font.FontStyle? = null,
    fontWeight: androidx.compose.ui.text.font.FontWeight? = null,
    fontFamily: androidx.compose.ui.text.font.FontFamily? = null,
    letterSpacing: androidx.compose.ui.unit.TextUnit = androidx.compose.ui.unit.TextUnit.Unspecified,
    textDecoration: androidx.compose.ui.text.style.TextDecoration? = null,
    textAlign: androidx.compose.ui.text.style.TextAlign? = null,
    lineHeight: androidx.compose.ui.unit.TextUnit = androidx.compose.ui.unit.TextUnit.Unspecified,
    overflow: androidx.compose.ui.text.style.TextOverflow = androidx.compose.ui.text.style.TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    style: androidx.compose.ui.text.TextStyle = androidx.compose.material3.LocalTextStyle.current
) {
    androidx.compose.material3.Text(
        text = localizedText(text),
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        textDecoration = textDecoration,
        textAlign = textAlign,
        lineHeight = lineHeight,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        style = style.copy(fontFamily = style.fontFamily.takeUnless { it == androidx.compose.ui.text.font.FontFamily.Default } ?: YekanFontFamily)
    )
}

/**
 * هر ۲۵ ثانیه، وقتی اپ باز است، حضور کاربر را به سرور اعلام می‌کند
 * تا «آنلاین» و «آخرین بازدید» درست کار کنند.
 */
private object PresenceTracker {
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    @Volatile var token: String = ""
    @Volatile var visible: Boolean = true
    private var running = false

    private val tick = object : Runnable {
        override fun run() {
            if (!running) return
            beat()
            handler.postDelayed(this, 25_000L)
        }
    }

    fun beat() {
        if (token.isNotBlank()) ApiClient.setPresence(token, true)
    }

    fun start() {
        visible = true
        if (running) return
        running = true
        handler.post(tick)
    }

    fun stop() {
        visible = false
        if (!running) return
        running = false
        handler.removeCallbacks(tick)
        if (token.isNotBlank()) ApiClient.setPresence(token, false)
    }
}

class MainActivity : ComponentActivity() {
    override fun onStart() {
        super.onStart()
        AppState.appVisible = true
        PushConnection.start(applicationContext)
        PresenceTracker.start()
    }

    override fun onStop() {
        AppState.appVisible = false
        PushConnection.stop()
        PresenceTracker.stop()
        super.onStop()
    }

    // لمس اعلان: گفتگوی مربوط به آن باز می‌شود
    private fun readOpenChat(intent: Intent?) {
        val id = intent?.getIntExtra("open_chat_id", 0) ?: 0
        if (id > 0) {
            OpenChatRequest.pending = id
            intent?.removeExtra("open_chat_id")
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractInviteToken(intent.data)?.let { InviteLinks.pending = it }
        readOpenChat(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        extractInviteToken(intent?.data)?.let { InviteLinks.pending = it }
        readOpenChat(intent)


        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Background,
                    surface = SurfaceDark,
                    primary = Accent,
                    onPrimary = Color.White,
                    onBackground = Color.White,
                    onSurface = Color.White
                ),
                typography = androidx.compose.material3.Typography().let { t ->
                    t.copy(
                        displayLarge = t.displayLarge.copy(fontFamily = YekanFontFamily),
                        displayMedium = t.displayMedium.copy(fontFamily = YekanFontFamily),
                        displaySmall = t.displaySmall.copy(fontFamily = YekanFontFamily),
                        headlineLarge = t.headlineLarge.copy(fontFamily = YekanFontFamily),
                        headlineMedium = t.headlineMedium.copy(fontFamily = YekanFontFamily),
                        headlineSmall = t.headlineSmall.copy(fontFamily = YekanFontFamily),
                        titleLarge = t.titleLarge.copy(fontFamily = YekanFontFamily),
                        titleMedium = t.titleMedium.copy(fontFamily = YekanFontFamily),
                        titleSmall = t.titleSmall.copy(fontFamily = YekanFontFamily),
                        bodyLarge = t.bodyLarge.copy(fontFamily = YekanFontFamily),
                        bodyMedium = t.bodyMedium.copy(fontFamily = YekanFontFamily),
                        bodySmall = t.bodySmall.copy(fontFamily = YekanFontFamily),
                        labelLarge = t.labelLarge.copy(fontFamily = YekanFontFamily),
                        labelMedium = t.labelMedium.copy(fontFamily = YekanFontFamily),
                        labelSmall = t.labelSmall.copy(fontFamily = YekanFontFamily)
                    )
                }
            ) {
                VYROApp()
            }
        }
    }
}

@Composable
fun VYROApp() {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        LocalContactNames.load(context)
    }

    val prefs = remember {
        context.getSharedPreferences(
            SESSION_PREFS,
            Context.MODE_PRIVATE
        )
    }

    remember { ChatPrefs.load(context) }

    var language by remember {
        mutableStateOf(prefs.getString("language", "fa") ?: "fa")
    }

    SideEffect {
        activeLanguage = language
    }

    var token by remember {
        mutableStateOf(prefs.getString("token", null) ?: "")
    }

    LaunchedEffect(token) {
        refreshLocalContactNames(context, token)
    }

    LaunchedEffect(token) {
        PresenceTracker.token = token
        PresenceTracker.beat()
    }

    // اعلان پیام‌ها: مجوز اعلان (اندروید ۱۳+) و ثبت‌نام در سرویس اعلان
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        PushManager.applyState(context)
    }

    LaunchedEffect(token) {
        if (token.isNotBlank()) {
            if (
                android.os.Build.VERSION.SDK_INT >= 33 &&
                !PushPrefs.permissionAsked(context) &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                PushPrefs.setPermissionAsked(context)
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }

            PushManager.sync(context, token)
        }
    }

    var userId by remember {
        mutableIntStateOf(prefs.getInt("user_id", 0))
    }

    var displayName by remember {
        mutableStateOf(
            prefs.getString("display_name", "") ?: ""
        )
    }

    var username by remember {
        mutableStateOf(
            prefs.getString("username", "") ?: ""
        )
    }

    // گفتگوهایی که همین الان حذف شده‌اند؛ تا ۲۰ ثانیه پاسخ‌های قدیمی سرور نادیده گرفته می‌شوند
    val recentlyRemovedChats = remember { HashMap<Int, Long>() }

    val chats = remember {
        mutableStateListOf<ApiClient.ChatInfo>()
    }

    var selectedChat by remember {
        mutableStateOf<ApiClient.ChatInfo?>(null)
    }

    var publicProfileUsername by remember {
        mutableStateOf<String?>(null)
    }

    var showGroupProfile by remember {
        mutableStateOf(false)
    }

    var currentPage by remember {
        mutableStateOf("گفتگوها")
    }

    var settingsPage by remember {
        mutableStateOf("اصلی")
    }

    var showNewChat by remember {
        mutableStateOf(false)
    }

    var showCreateGroup by remember {
        mutableStateOf(false)
    }

    var loadingChats by remember {
        mutableStateOf(false)
    }

    var chatError by remember {
        mutableStateOf("")
    }

    var lastBackPress by remember {
        mutableLongStateOf(0L)
    }

    fun saveSession(result: ApiClient.LoginResult) {
        token = result.token
        userId = result.userId
        username = result.username
        displayName = result.displayName

        prefs.edit()
            .putString("token", result.token)
            .putInt("user_id", result.userId)
            .putString("username", result.username)
            .putString("display_name", result.displayName)
            .apply()
    }

    fun logout() {
        prefs.edit().clear().putString("language", language).apply()

        // نام مخاطبین ذخیره‌شده‌ی این حساب نباید برای حساب بعدی نمایش داده شود
        LocalContactNames.update(context, emptyMap())
        ContactsCache.clear()
        PushManager.stopAndClear(context)

        token = ""
        userId = 0
        username = ""
        displayName = ""

        chats.clear()
        selectedChat = null
        publicProfileUsername = null
        showNewChat = false
        showCreateGroup = false
        currentPage = "گفتگوها"
        settingsPage = "اصلی"
    }

    fun refreshChats() {
        if (token.isBlank() || loadingChats) return

        loadingChats = true
        chatError = ""

        ApiClient.getChats(token) { result ->
            loadingChats = false

            result.onSuccess { serverChatsRaw ->
                val nowMs = android.os.SystemClock.elapsedRealtime()
                recentlyRemovedChats.entries.removeAll { nowMs - it.value > 20_000L }
                val serverChats = serverChatsRaw.filter { !recentlyRemovedChats.containsKey(it.id) }

                // فقط وقتی چیزی تغییر کرده لیست عوض می‌شود (جلوگیری از لگ و چشمک)
                if (serverChats != chats.toList()) {
                    chats.clear()
                    chats.addAll(serverChats)
                }
            }

            result.onFailure {
                chatError =
                    it.message ?: "دریافت گفتگوها ناموفق بود"
            }
        }
    }

    fun openChatById(chatId: Int) {
        ApiClient.getChats(token) { result ->
            result.onSuccess { serverChats ->
                chats.clear()
                chats.addAll(serverChats)
                selectedChat = serverChats.firstOrNull { it.id == chatId }
            }

            result.onFailure {
                chatError = it.message ?: "دریافت گفتگو ناموفق بود"
            }
        }
    }

    fun openProfileByUsername(name: String) {
        ApiClient.getPublicProfileByUsername(token, name) { result ->
            result.onSuccess { profile ->
                publicProfileUsername = profile.id.toString()
            }

            result.onFailure {
                Toast.makeText(
                    context,
                    localizedText(it.message ?: "کاربری پیدا نشد"),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // گفتگوی خصوصی: حذف از فهرست — گروه: ترک گروه
    fun removeChatFromList(chat: ApiClient.ChatInfo) {
        val done: (Result<Boolean>) -> Unit = { result ->
            result.onSuccess {
                recentlyRemovedChats[chat.id] = android.os.SystemClock.elapsedRealtime()
                chats.removeAll { item -> item.id == chat.id }
                refreshChats()
            }

            result.onFailure {
                Toast.makeText(
                    context,
                    localizedText(it.message ?: "عملیات ناموفق بود"),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        if (chat.type == "group") {
            leaveGroupWithNotice(token, chat.id, done)
        } else {
            ApiClient.deleteChat(token, chat.id, done)
        }
    }

    BackHandler(enabled = token.isNotBlank()) {
        when {
            publicProfileUsername != null -> {
                publicProfileUsername = null
            }

            showGroupProfile && selectedChat != null -> {
                showGroupProfile = false
            }

            selectedChat != null -> {
                selectedChat = null
                refreshChats()
            }

            showCreateGroup -> {
                showCreateGroup = false
            }

            showNewChat -> {
                showNewChat = false
            }

            currentPage == "تنظیمات" &&
                settingsPage != "اصلی" -> {

                settingsPage = when (settingsPage) {
                    "پروفایل" -> "حساب کاربری"
                    else -> "اصلی"
                }
            }

            currentPage != "گفتگوها" -> {
                currentPage = "گفتگوها"
                settingsPage = "اصلی"
            }

            else -> {
                val now = SystemClock.elapsedRealtime()

                if (now - lastBackPress < 2000L) {
                    (context as? ComponentActivity)?.finish()
                } else {
                    lastBackPress = now

                    Toast.makeText(
                        context,
                        localizedText("برای خروج، دوباره دکمه برگشت را بزنید"),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    LaunchedEffect(token) {
        if (token.isNotBlank()) {
            refreshChats()
            while (true) {
                delay(5000)
                if (PresenceTracker.visible) refreshChats()
            }
        }
    }

    // لمس اعلان → باز شدن همان گفتگو
    val pendingOpenChat = OpenChatRequest.pending
    LaunchedEffect(pendingOpenChat, token) {
        if (pendingOpenChat != null && token.isNotBlank()) {
            OpenChatRequest.pending = null
            showGroupProfile = false
            publicProfileUsername = null
            currentPage = "گفتگوها"
            openChatById(pendingOpenChat)
        }
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides if (language == "fa") LayoutDirection.Rtl else LayoutDirection.Ltr
    ) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    listOf(Color(0xFF101A13), Background)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        color = Color.Transparent
    ) {
        when {
            token.isBlank() -> {
                LoginScreen(
                    onLoginSuccess = { saveSession(it) }
                )
            }

            publicProfileUsername != null -> {
                PublicUserProfileScreen(
                    token = token,
                    userId = publicProfileUsername!!,
                    onBack = { publicProfileUsername = null },
                    onStartChat = { targetUserId ->
                        ApiClient.createPrivateChatById(token, targetUserId.toIntOrNull() ?: 0) { result ->
                            result.onSuccess { chatId ->
                                publicProfileUsername = null
                                ApiClient.getChats(token) { chatsResult ->
                                    chatsResult.onSuccess { serverChats ->
                                        chats.clear()
                                        chats.addAll(serverChats)
                                        selectedChat = serverChats.firstOrNull { it.id == chatId }
                                    }
                                    chatsResult.onFailure {
                                        chatError = it.message ?: "دریافت گفتگو ناموفق بود"
                                    }
                                }
                            }
                            result.onFailure {
                                chatError = it.message ?: "شروع گفتگو ناموفق بود"
                            }
                        }
                    }
                )
            }

            selectedChat != null && showGroupProfile -> {
                GroupInfoScreen(
                    token = token,
                    chat = selectedChat!!,
                    myUserId = userId,
                    onBack = {
                        val currentId = selectedChat!!.id
                        showGroupProfile = false
                        ApiClient.getChats(token) { result ->
                            result.onSuccess { serverChats ->
                                chats.clear()
                                chats.addAll(serverChats)
                                selectedChat = serverChats.firstOrNull { it.id == currentId }
                                    ?: selectedChat
                            }
                        }
                    },
                    onLeft = {
                        showGroupProfile = false
                        selectedChat = null
                        refreshChats()
                    }
                )
            }

            selectedChat != null -> {
                ChatScreen(
                    chat = chats.firstOrNull { it.id == selectedChat!!.id } ?: selectedChat!!,
                    token = token,
                    userId = userId,
                    onBack = {
                        selectedChat = null
                        refreshChats()
                    },
                    onRefreshChats = {
                        refreshChats()
                    },
                    onOpenProfile = { target ->
                        if (!target.isNullOrBlank()) publicProfileUsername = target
                    },
                    onOpenGroup = {
                        showGroupProfile = true
                    },
                    onMention = { name ->
                        openProfileByUsername(name)
                    },
                    onInvite = { inviteToken ->
                        InviteLinks.pending = inviteToken
                    },
                    allChats = chats.toList()
                )
            }

            showCreateGroup -> {
                CreateGroupScreen(
                    token = token,
                    onBack = {
                        showCreateGroup = false
                    },
                    onCreated = { chatId ->
                        showCreateGroup = false
                        openChatById(chatId)
                    }
                )
            }

            showNewChat -> {
                NewChatScreen(
                    token = token,
                    onBack = {
                        showNewChat = false
                    },
                    onCreated = { chatId ->
                        showNewChat = false

                        ApiClient.getChats(token) { result ->
                            result.onSuccess { serverChats ->
                                chats.clear()
                                chats.addAll(serverChats)

                                selectedChat =
                                    serverChats.firstOrNull {
                                        it.id == chatId
                                    }
                            }

                            result.onFailure {
                                chatError =
                                    it.message ?: "دریافت گفتگو ناموفق بود"
                            }
                        }
                    }
                )
            }

            else -> {
                Column(
                    Modifier.fillMaxSize()
                ) {
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        AnimatedContent(
                            targetState = currentPage,
                            transitionSpec = {
                                (fadeIn(tween(190)) + slideInHorizontally(tween(190)) { it / 18 }) togetherWith
                                    (fadeOut(tween(130)) + slideOutHorizontally(tween(130)) { -it / 24 })
                            },
                            label = "vyro-main-page-transition"
                        ) { page ->
                        when (page) {
                            "مخاطبین" -> {
                                ContactsScreen(
                                    token = token,
                                    onNewChat = { currentPage = "مخاطبین" },
                                    onOpenProfile = { publicProfileUsername = it },
                                    onOpenUsername = { name ->
                                        openProfileByUsername(name)
                                    },
                                    onStartChat = { targetUserId ->
                                        ApiClient.createPrivateChatById(token, targetUserId) { result ->
                                            result.onSuccess { chatId ->
                                                ApiClient.getChats(token) { chatsResult ->
                                                    chatsResult.onSuccess { serverChats ->
                                                        chats.clear()
                                                        chats.addAll(serverChats)
                                                        selectedChat = serverChats.firstOrNull { it.id == chatId }
                                                    }
                                                    chatsResult.onFailure {
                                                        chatError = it.message ?: "دریافت گفتگوها ناموفق بود"
                                                    }
                                                }
                                            }
                                            result.onFailure {
                                                chatError = it.message ?: "شروع گفتگو ناموفق بود"
                                            }
                                        }
                                    },
                                    onGroupCreated = { chatId ->
                                        ApiClient.getChats(token) { result ->
                                            result.onSuccess { serverChats ->
                                                chats.clear()
                                                chats.addAll(serverChats)
                                                selectedChat = serverChats.firstOrNull { it.id == chatId }
                                            }
                                            result.onFailure {
                                                chatError = it.message ?: "دریافت گفتگوها ناموفق بود"
                                            }
                                        }
                                    }
                                )
                            }

                            "فروشگاه" -> {
                                StoreScreen()
                            }

                            "تنظیمات" -> {
                                SettingsNavigation(
                                    settingsPage = settingsPage,
                                    onOpen = {
                                        settingsPage = it
                                    },
                                    onBack = {
                                        settingsPage = "اصلی"
                                    },
                                    displayName = displayName,
                                    username = username,
                                    userId = userId,
                                    token = token,
                                    language = language,
                                    onLanguageChange = { selected ->
                                        language = selected
                                        prefs.edit().putString("language", selected).apply()
                                    },
                                    onProfileUpdated = { profile ->
                                        displayName = profile.displayName
                                        username = profile.username

                                        prefs.edit()
                                            .putString(
                                                "display_name",
                                                profile.displayName
                                            )
                                            .putString(
                                                "username",
                                                profile.username
                                            )
                                            .apply()
                                    },
                                    onLogout = {
                                        logout()
                                    }
                                )
                            }

                            else -> {
                                HomeScreen(
                                    chats = chats,
                                    loading = loadingChats,
                                    error = chatError,
                                    onRefresh = {
                                        refreshChats()
                                    },
                                    onNew = {
                                        currentPage = "مخاطبین"
                                    },
                                    onChat = {
                                        selectedChat = it
                                    },
                                    onNewGroup = {
                                        showCreateGroup = true
                                    },
                                    onDeleteChat = { removeChatFromList(it) },
                                    onLeaveGroup = { removeChatFromList(it) },
                                    displayName = displayName,
                                    myUserId = userId
                                )
                            }
                        }
                        }
                    }

                    BottomNavigation(
                        currentPage = currentPage,
                        onPage = {
                            currentPage = it

                            if (it != "تنظیمات") {
                                settingsPage = "اصلی"
                            }
                        }
                    )
                }
            }
        }
    }

    val pendingInvite = InviteLinks.pending
    if (token.isNotBlank() && pendingInvite != null) {
        JoinGroupDialog(
            token = token,
            inviteToken = pendingInvite,
            onDismiss = { InviteLinks.pending = null },
            onJoined = { chatId ->
                InviteLinks.pending = null
                showGroupProfile = false
                publicProfileUsername = null
                currentPage = "گفتگوها"
                openChatById(chatId)
            }
        )
    }
    }
}

@Composable
private fun HomeScreen(
    chats: List<ApiClient.ChatInfo>,
    loading: Boolean,
    error: String,
    onRefresh: () -> Unit,
    onNew: () -> Unit,
    onChat: (ApiClient.ChatInfo) -> Unit,
    onNewGroup: () -> Unit,
    onDeleteChat: (ApiClient.ChatInfo) -> Unit,
    onLeaveGroup: (ApiClient.ChatInfo) -> Unit,
    displayName: String,
    myUserId: Int = 0
) {
    var plusMenuOpen by remember { mutableStateOf(false) }
    var actionChat by remember { mutableStateOf<ApiClient.ChatInfo?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
            .padding(top = 14.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                VText(
                    "＋",
                    29,
                    Modifier.clickable {
                        plusMenuOpen = true
                    },
                    color = Accent
                )

                DropdownMenu(
                    expanded = plusMenuOpen,
                    onDismissRequest = { plusMenuOpen = false },
                    modifier = Modifier.vCard(16.dp)
                ) {
                    DropdownMenuItem(
                        text = { Text("گروه جدید", color = Color.White) },
                        onClick = {
                            plusMenuOpen = false
                            onNewGroup()
                        }
                    )

                    DropdownMenuItem(
                        text = { Text("گفتگوی جدید", color = Color.White) },
                        onClick = {
                            plusMenuOpen = false
                            onNew()
                        }
                    )
                }
            }

            val pendingAction = actionChat
            if (pendingAction != null) {
                val isGroupChat = pendingAction.type == "group"
                val actionTitle = if (isGroupChat) {
                    pendingAction.title
                } else {
                    LocalContactNames.resolve(pendingAction.otherUserId, pendingAction.title)
                }

                AlertDialog(
                    onDismissRequest = { actionChat = null },
                    containerColor = SurfaceDark,
            shape = RoundedCornerShape(24.dp),
                    title = { Text(actionTitle, color = Color.White) },
                    text = {
                        Text(
                            if (isGroupChat) {
                                "از این گروه خارج می‌شی و دیگه پیام‌های جدیدش رو نمی‌بینی."
                            } else {
                                "این گفتگو فقط از فهرست و حساب تو حذف می‌شه. طرف مقابل چیزی متوجه نمی‌شه."
                            },
                            color = Muted
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                actionChat = null
                                if (isGroupChat) onLeaveGroup(pendingAction)
                                else onDeleteChat(pendingAction)
                            }
                        ) {
                            Text(
                                if (isGroupChat) "ترک گروه" else "حذف گفتگو",
                                color = ErrorColor
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { actionChat = null }) {
                            Text("انصراف", color = Muted)
                        }
                    }
                )
            }

            Spacer(Modifier.weight(1f))

            Image(
                painter = painterResource(
                    id = R.drawable.vyro_logo
                ),
                contentDescription = "VYRO Chat",
                modifier = Modifier
                    .width(125.dp)
                    .height(48.dp),
                contentScale = ContentScale.Fit,
                
            )

            Spacer(Modifier.weight(1f))

            Spacer(Modifier.width(29.dp))
        }

        Spacer(Modifier.height(23.dp))

        VText(
            "گفتگوها",
            28,
            bold = true
        )

        Spacer(Modifier.height(5.dp))

        VText(
            if (displayName.isNotBlank()) {
                if (activeLanguage == "en") "Hello $displayName" else "سلام $displayName"
            } else {
                "ارتباط ساده، سریع و امن"
            },
            12,
            color = Muted
        )

        Spacer(Modifier.height(18.dp))

        when {
            loading && chats.isEmpty() -> {
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Accent)
                }
            }

            error.isNotBlank() && chats.isEmpty() -> {
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        VText(error, 13, color = Muted)

                        Spacer(Modifier.height(12.dp))

                        VButton(
                            "تلاش دوباره",
                            Modifier.fillMaxWidth()
                        ) {
                            onRefresh()
                        }
                    }
                }
            }

            chats.isEmpty() -> {
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        VText(
                            "هنوز گفتگویی نداری",
                            17,
                            bold = true
                        )

                        Spacer(Modifier.height(8.dp))

                        VText(
                            "برای شروع، یک گفتگوی جدید بساز.",
                            12,
                            color = Muted
                        )

                        Spacer(Modifier.height(18.dp))

                        VButton(
                            "شروع گفتگوی جدید",
                            Modifier.fillMaxWidth()
                        ) {
                            onNew()
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 14.dp)
                ) {
                    items(
                        chats,
                        key = { it.id }
                    ) { chat ->
                        ChatListItem(
                            chat = chat,
                            myUserId = myUserId,
                            onClick = { onChat(chat) },
                            onLongClick = { if (!chat.isSaved) actionChat = chat }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun ChatListItem(
    chat: ApiClient.ChatInfo,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    myUserId: Int = 0
) {
    val isSystemLast = chat.lastMessageType == "system"

    val lastIsAttachment =
        chat.lastMessageType == "image" || chat.lastMessageType == "file" ||
            chat.lastMessageType == "voice" || chat.lastMessageType == "video"

    val lastMessage = when {
        chat.lastMessageDeleted ->
            localizedText("این پیام حذف شده است")

        isSystemLast && systemMessageText(
            chat.lastMessage.orEmpty(),
            chat.lastSenderId ?: 0,
            chat.lastSenderName.orEmpty(),
            myUserId
        ).isNotBlank() ->
            systemMessageText(
                chat.lastMessage.orEmpty(),
                chat.lastSenderId ?: 0,
                chat.lastSenderName.orEmpty(),
                myUserId
            )

        chat.lastMessageType == "image" ->
            localizedText("📷 تصویر")

        chat.lastMessageType == "file" ->
            localizedText("📎 فایل")

        chat.lastMessageType == "voice" ->
            localizedText("🎤 پیام صوتی")

        chat.lastMessageType == "video" ->
            localizedText("🎬 ویدیو")

        chat.lastMessage.isNullOrBlank() ->
            localizedText("هنوز پیامی ارسال نشده")

        else ->
            chat.lastMessage!!
    }

    val chatDisplayName = if (chat.isSaved) {
        localizedText("پیام‌های ذخیره‌شده")
    } else if (chat.type == "private") {
        LocalContactNames.resolve(chat.otherUserId, chat.title)
    } else {
        chat.title
    }

    val preview = if (
        chat.type == "group" &&
        !isSystemLast &&
        !chat.lastSenderName.isNullOrBlank() &&
        (!chat.lastMessage.isNullOrBlank() || lastIsAttachment) &&
        !chat.lastMessageDeleted
    ) {
        "${LocalContactNames.resolve(chat.lastSenderId, chat.lastSenderName)}: $lastMessage"
    } else {
        lastMessage
    }

    Row(
        Modifier
            .fillMaxWidth()
            .then(
                if (chat.type == "group") {
                    Modifier
                        .background(
                            GroupTint,
                            RoundedCornerShape(22.dp)
                        )
                        .border(
                            1.dp,
                            GroupAccent.copy(alpha = 0.45f),
                            RoundedCornerShape(22.dp)
                        )
                } else {
                    Modifier
                        .background(
                            SurfaceDark,
                            RoundedCornerShape(22.dp)
                        )
                        .border(1.dp, Hairline, RoundedCornerShape(22.dp))
                }
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            if (chat.isSaved) {
                SavedMessagesAvatar(52)
            } else {
                ProfileAvatar(
                    avatarUrl = chat.avatarUrl ?: chat.otherUserAvatarUrl,
                    fallback = chatDisplayName.take(1),
                    size = 52
                )
            }

            if (chat.type == "private" && chat.otherUserIsOnline == true) {
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .width(14.dp)
                        .height(14.dp)
                        .background(OnlineGreen, CircleShape)
                        .border(2.dp, SurfaceDark, CircleShape)
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(
            Modifier.weight(1f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                VText(
                    chatDisplayName.ifBlank {
                        localizedText("گفتگوی خصوصی")
                    },
                    14,
                    modifier = Modifier.weight(1f, fill = false),
                    bold = true,
                    maxLines = 1, translate = false
)

                if (chat.type == "group") {
                    Box(
                        modifier = Modifier
                            .background(
                                GroupAccent.copy(alpha = 0.28f),
                                RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        VText(
                            "گروه",
                            9,
                            color = Color(0xFF9FD3DE),
                            bold = true,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(Modifier.height(5.dp))

            VText(
                preview,
                12,
                color = if (chat.unreadCount > 0) Color.White.copy(alpha = 0.85f) else Muted,
                maxLines = 1, translate = false
)
        }

        Spacer(Modifier.width(8.dp))

        Column(
            horizontalAlignment = Alignment.End
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (chat.isMuted) {
                    VIcon(VI.BellOff, 12.dp, Muted, 2f)
                    Spacer(Modifier.width(4.dp))
                }

                VText(
                    formatTime(chat.lastMessageAt),
                    10,
                    color = if (chat.unreadCount > 0) Color(0xFF8BC7A8) else Muted,
                    bold = chat.unreadCount > 0
                )
            }

            Spacer(Modifier.height(5.dp))

            if (chat.unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 22.dp, minHeight = 22.dp)
                        .background(if (chat.isMuted) Color(0xFF3A4540) else Accent, CircleShape)
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    VText(
                        if (chat.unreadCount > 99) "99+" else chat.unreadCount.toString(),
                        10,
                        color = Color.White,
                        bold = true
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomNavigation(
    currentPage: String,
    onPage: (String) -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 9.dp)
            .vCard(30.dp, Color(0xFF101712))
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf("گفتگوها", "مخاطبین", "فروشگاه", "تنظیمات").forEach { page ->
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(40.dp))
                    .background(
                        if (currentPage == page) {
                            androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Accent, AccentDeep))
                        } else {
                            androidx.compose.ui.graphics.SolidColor(Color.Transparent)
                        },
                        RoundedCornerShape(40.dp)
                    )
                    .clickable { onPage(page) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    VIcon(
                        when (page) {
                            "گفتگوها" -> VI.Chats
                            "مخاطبین" -> VI.Contacts
                            "فروشگاه" -> VI.Store
                            else -> VI.Settings
                        },
                        21.dp,
                        if (currentPage == page) Color.White else Muted,
                        2f
                    )
                    Spacer(Modifier.height(3.dp))
                    VText(
                        page,
                        11,
                        bold = currentPage == page,
                        color = if (currentPage == page) Color.White else Muted
                    )
                }
            }
        }
    }
}

@Composable
private fun NewChatScreen(
    token: String,
    onBack: () -> Unit,
    onCreated: (Int) -> Unit
) {
    var group by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var membersText by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        Header("گفتگوی جدید", onBack)

        Spacer(Modifier.height(20.dp))

        Row(
            Modifier
                .fillMaxWidth()
                .vCard(18.dp)
                .padding(5.dp)
        ) {
            listOf(false, true).forEach { isGroup ->

                Box(
                    Modifier
                        .weight(1f)
                        .background(
                            if (group == isGroup) Accent else Color.Transparent,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            group = isGroup
                            error = ""
                        }
                        .padding(13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    VText(
                        if (isGroup) "گروه" else "خصوصی",
                        13,
                        bold = group == isGroup
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        if (group) {
            VText("نام گروه", 13, color = Muted)

            Spacer(Modifier.height(7.dp))

            VInput(title, { title = it }, "نام گروه را وارد کن")

            Spacer(Modifier.height(15.dp))

            VText("نام کاربری اعضا", 13, color = Muted)

            Spacer(Modifier.height(7.dp))

            VInput(
                membersText,
                { membersText = it },
                "مثلاً: user1, user2"
            )

            Spacer(Modifier.height(7.dp))

            VText(
                "نام‌های کاربری را با کاما جدا کن.",
                10,
                color = Muted
            )
        } else {
            VText("نام کاربری مخاطب", 13, color = Muted)

            Spacer(Modifier.height(7.dp))

            VInput(
                username,
                { username = it },
                "مثلاً: vyro_user"
            )
        }

        if (error.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            VText(error, 12, color = ErrorColor)
        }

        Spacer(Modifier.weight(1f))

        VButton(
            if (loading) {
                "در حال ساخت..."
            } else if (group) {
                "ساخت گروه"
            } else {
                "شروع گفتگو"
            },
            Modifier.fillMaxWidth()
        ) {
            if (loading) return@VButton

            error = ""

            if (group) {
                val members = membersText
                    .split(",")
                    .map { it.trim().removePrefix("@") }
                    .filter { it.isNotBlank() }
                    .distinct()

                if (title.isBlank()) {
                    error = "نام گروه را وارد کن."
                } else if (members.isEmpty()) {
                    error = "نام کاربری حداقل یک عضو را وارد کن."
                } else {
                    loading = true

                    ApiClient.createGroup(
                        token,
                        title,
                        members
                    ) { result ->
                        loading = false

                        result.onSuccess {
                            onCreated(it)
                        }

                        result.onFailure {
                            error = it.message ?: "ساخت گروه ناموفق بود"
                        }
                    }
                }
            } else {
                val target = username.trim().removePrefix("@")

                if (target.isBlank()) {
                    error = "نام کاربری را وارد کن."
                } else {
                    loading = true

                    ApiClient.createPrivateChat(
                        token,
                        target
                    ) { result ->
                        loading = false

                        result.onSuccess {
                            onCreated(it)
                        }

                        result.onFailure {
                            error = it.message ?: "ساخت گفتگو ناموفق بود"
                        }
                    }
                }
            }
        }
    }
}

// ======================= ابزارهای رسانه (متادیتا، تامبنیل، چرخش EXIF) =======================

private class MediaMeta(
    val width: Int,
    val height: Int,
    val durationMs: Long,
    val thumb: ByteArray?
)

private fun exifRotationDegrees(bytes: ByteArray): Int {
    return try {
        val exif = android.media.ExifInterface(java.io.ByteArrayInputStream(bytes))
        when (
            exif.getAttributeInt(
                android.media.ExifInterface.TAG_ORIENTATION,
                android.media.ExifInterface.ORIENTATION_NORMAL
            )
        ) {
            android.media.ExifInterface.ORIENTATION_ROTATE_90 -> 90
            android.media.ExifInterface.ORIENTATION_ROTATE_180 -> 180
            android.media.ExifInterface.ORIENTATION_ROTATE_270 -> 270
            else -> 0
        }
    } catch (_: Exception) {
        0
    }
}

// دیکد عکس با درنظرگرفتن چرخش EXIF (عکس‌های دوربین دیگر کج نمایش داده نمی‌شوند)
private fun decodeOriented(bytes: ByteArray, maxSide: Int): Bitmap? {
    val bitmap = decodeSampledBitmap(bytes, maxSide) ?: return null
    val degrees = exifRotationDegrees(bytes)
    if (degrees == 0) return bitmap

    return try {
        val matrix = android.graphics.Matrix()
        matrix.postRotate(degrees.toFloat())
        Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    } catch (_: Exception) {
        bitmap
    }
}

private fun jpegBytes(bitmap: Bitmap, quality: Int): ByteArray {
    val out = java.io.ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
    return out.toByteArray()
}

private fun scaleToMaxSide(bitmap: Bitmap, maxSide: Int): Bitmap {
    val longest = maxOf(bitmap.width, bitmap.height)
    if (longest <= maxSide) return bitmap

    val ratio = maxSide.toFloat() / longest
    return Bitmap.createScaledBitmap(
        bitmap,
        (bitmap.width * ratio).toInt().coerceAtLeast(1),
        (bitmap.height * ratio).toInt().coerceAtLeast(1),
        true
    )
}

// ابعاد (با چرخش EXIF) و تامبنیل ۷۲۰ پیکسلی عکس؛ برای GIF تامبنیل ساخته نمی‌شود
private fun imageMeta(bytes: ByteArray, mime: String): MediaMeta {
    return try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)

        var w = bounds.outWidth
        var h = bounds.outHeight
        if (w <= 0 || h <= 0) return MediaMeta(0, 0, 0L, null)

        val degrees = exifRotationDegrees(bytes)
        if (degrees == 90 || degrees == 270) {
            val t = w
            w = h
            h = t
        }

        val thumb = if (mime == "image/gif" || maxOf(w, h) <= 720) {
            null
        } else {
            decodeOriented(bytes, 720)?.let { jpegBytes(scaleToMaxSide(it, 720), 80) }
        }

        MediaMeta(w, h, 0L, thumb)
    } catch (_: Exception) {
        MediaMeta(0, 0, 0L, null)
    }
}

// مدت، ابعاد و یک فریم ویدیو (به‌صورت تامبنیل) از فایل انتخاب‌شده
private fun videoMeta(context: Context, uri: Uri): MediaMeta {
    val retriever = android.media.MediaMetadataRetriever()

    return try {
        retriever.setDataSource(context, uri)

        val duration = retriever
            .extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION)
            ?.toLongOrNull() ?: 0L

        var w = retriever
            .extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
            ?.toIntOrNull() ?: 0
        var h = retriever
            .extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
            ?.toIntOrNull() ?: 0
        val rotation = retriever
            .extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)
            ?.toIntOrNull() ?: 0

        if (rotation == 90 || rotation == 270) {
            val t = w
            w = h
            h = t
        }

        val frame = retriever.getFrameAtTime(
            if (duration > 2500L) 1_000_000L else 0L,
            android.media.MediaMetadataRetriever.OPTION_CLOSEST_SYNC
        )

        val thumb = frame?.let { jpegBytes(scaleToMaxSide(it, 720), 80) }

        MediaMeta(w, h, duration, thumb)
    } catch (_: Exception) {
        MediaMeta(0, 0, 0L, null)
    } finally {
        try { retriever.release() } catch (_: Exception) {}
    }
}

// پارامترهای اضافه‌ی file_url: w و h (ابعاد)، d (مدت ویدیو به میلی‌ثانیه)، t=1 (تامبنیل روی سرور هست)
private fun attachmentQuery(url: String, key: String): String? {
    return try {
        Uri.parse(url).getQueryParameter(key)
    } catch (_: Exception) {
        null
    }
}

private fun attachmentQueryInt(url: String, key: String): Int {
    return attachmentQuery(url, key)?.toIntOrNull() ?: 0
}

private fun attachmentThumbUrl(url: String): String? {
    if (attachmentQuery(url, "t") != "1") return null

    val path = url.substringBefore('?')
    val slash = path.lastIndexOf('/')
    val dot = path.lastIndexOf('.')
    val base = if (dot > slash) path.substring(0, dot) else path

    return base + "_thumb.jpg"
}

private class PickedFile(
    val name: String,
    val mime: String,
    val bytes: ByteArray,
    val kind: String = "",
    val uri: Uri? = null,
    val width: Int = 0,
    val height: Int = 0,
    val durationMs: Long = 0L,
    val thumb: ByteArray? = null
) {
    fun copyWith(name: String = this.name, kind: String = this.kind) =
        PickedFile(name, mime, bytes, kind, uri, width, height, durationMs, thumb)
}

// خواندن فایل انتخاب‌شده از سیستم (حداکثر ۲۵ مگابایت)
private fun readPickedFile(context: Context, uri: Uri): PickedFile? {
    return try {
        val resolver = context.contentResolver
        var name = "file"

        resolver.query(
            uri,
            arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(
                    android.provider.OpenableColumns.DISPLAY_NAME
                )
                if (index >= 0) {
                    cursor.getString(index)?.let { name = it }
                }
            }
        }

        val mime = resolver.getType(uri) ?: "application/octet-stream"
        val limit = ApiClient.MAX_ATTACHMENT_BYTES
        val output = java.io.ByteArrayOutputStream()

        val stream = resolver.openInputStream(uri) ?: return null

        stream.use { input ->
            val buffer = ByteArray(16 * 1024)
            var total = 0

            while (true) {
                val count = input.read(buffer)
                if (count < 0) break

                total += count
                if (total > limit) return null

                output.write(buffer, 0, count)
            }
        }

        PickedFile(name, mime, output.toByteArray())
    } catch (_: Exception) {
        null
    }
}

// نام اصلی فایل از پارامتر name داخل file_url خوانده می‌شود (پیام‌های جدید)
// پیام‌های قدیمی‌تر نام فایل را داخل content ذخیره کرده بودند
private fun attachmentDisplayName(message: ApiClient.ChatMessage): String {
    val fromUrl = try {
        Uri.parse(message.fileUrl ?: "").getQueryParameter("name")
    } catch (_: Exception) {
        null
    }

    return if (!fromUrl.isNullOrBlank()) fromUrl else message.content
}

// کپشن فقط برای پیام‌های جدید (که name در file_url دارند) نمایش داده می‌شود
private fun attachmentCaption(message: ApiClient.ChatMessage): String {
    val hasName = try {
        !Uri.parse(message.fileUrl ?: "").getQueryParameter("name").isNullOrBlank()
    } catch (_: Exception) {
        false
    }

    return if (hasName) message.content.trim() else ""
}

// کش حافظه‌ای کوچک تا با اسکرول، عکس‌ها دوباره دانلود نشوند
private val chatImageCache = android.util.LruCache<String, Bitmap>(24)

private fun resolveAttachmentUrl(fileUrl: String?): String? {
    if (fileUrl.isNullOrBlank()) return null

    return if (
        fileUrl.startsWith("http://") ||
        fileUrl.startsWith("https://")
    ) {
        fileUrl
    } else {
        API_BASE_URL + fileUrl.trimStart('/')
    }
}

// میزبان نمایشگر عکس: اول تصویر کوچک نشان داده می‌شود و نسخه‌ی با کیفیت کامل در پس‌زمینه بارگذاری می‌شود
@Composable
private fun ImageViewerHost(url: String, bitmap: Bitmap, onClose: () -> Unit) {
    val saveToDownloads = rememberDownloadSaver()
    var full by remember(url) { mutableStateOf<Bitmap?>(null) }
    var loadingFull by remember(url) { mutableStateOf(true) }

    LaunchedEffect(url) {
        val loaded = withContext(Dispatchers.IO) {
            downloadUrlBytes(url)?.let { decodeOriented(it, 3072) }
        }

        full = loaded
        loadingFull = false
    }

    ImageViewerDialog(
        bitmap = full ?: bitmap,
        loading = loadingFull,
        onClose = onClose,
        onDownload = {
            var name = attachmentNameFromUrl(
                url,
                "VYRO_" + System.currentTimeMillis() + ".jpg"
            )
            if (!name.contains('.')) name += ".jpg"

            saveToDownloads(name, mimeFromName(name, "image/jpeg")) {
                downloadUrlBytes(url)
            }
        }
    )
}

// نمایش تمام‌صفحه‌ی عکس: زوم با دو انگشت و دوبار لمس، کشیدن به بالا/پایین برای بستن
@Composable
private fun ImageViewerDialog(
    bitmap: Bitmap,
    loading: Boolean,
    onClose: () -> Unit,
    onDownload: () -> Unit
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        // جهت چیدمان در این صفحه ثابت است تا دانلود همیشه بالا سمت راست باشد
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            val scope = rememberCoroutineScope()
            var scale by remember { mutableStateOf(1f) }
            var offset by remember { mutableStateOf(Offset.Zero) }
            var dragY by remember { mutableStateOf(0f) }
            var boxSize by remember { mutableStateOf(IntSize.Zero) }
            val imageBitmap = remember(bitmap) { bitmap.asImageBitmap() }

            fun clampOffset(value: Offset, currentScale: Float): Offset {
                val maxX = boxSize.width * (currentScale - 1f) / 2f
                val maxY = boxSize.height * (currentScale - 1f) / 2f
                return Offset(
                    value.x.coerceIn(-maxX, maxX),
                    value.y.coerceIn(-maxY, maxY)
                )
            }

            val bgAlpha = (
                1f - kotlin.math.abs(dragY) / (boxSize.height.coerceAtLeast(1) * 0.5f)
            ).coerceIn(0.2f, 1f)

            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = bgAlpha))
                    .onSizeChanged { boxSize = it }
            ) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = "تصویر",
                    contentScale = ContentScale.Fit,
                    filterQuality = androidx.compose.ui.graphics.FilterQuality.High,
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onDoubleTap = {
                                    scope.launch {
                                        val from = scale
                                        val to = if (from > 1.05f) 1f else 2.5f

                                        androidx.compose.animation.core.animate(
                                            initialValue = from,
                                            targetValue = to,
                                            animationSpec = tween(220)
                                        ) { value, _ ->
                                            scale = value
                                            offset = if (value <= 1f) {
                                                Offset.Zero
                                            } else {
                                                clampOffset(offset, value)
                                            }
                                        }

                                        if (to == 1f) offset = Offset.Zero
                                    }
                                },
                                onTap = { if (scale <= 1f) onClose() }
                            )
                        }
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false)

                                var totalY = 0f
                                var dismissing = false

                                do {
                                    val event = awaitPointerEvent()
                                    val zoom = event.calculateZoom()
                                    val pan = event.calculatePan()

                                    if (scale > 1f || zoom != 1f || event.changes.size > 1) {
                                        // زوم و جابه‌جایی
                                        val newScale = (scale * zoom).coerceIn(1f, 6f)
                                        scale = newScale
                                        offset = if (newScale <= 1f) {
                                            Offset.Zero
                                        } else {
                                            clampOffset(offset + pan, newScale)
                                        }
                                        dragY = 0f

                                        event.changes.forEach {
                                            if (it.positionChanged()) it.consume()
                                        }
                                    } else {
                                        // یک انگشت بدون زوم: کشیدن عمودی برای بستن
                                        totalY += pan.y

                                        if (!dismissing &&
                                            kotlin.math.abs(totalY) > viewConfiguration.touchSlop * 2f
                                        ) {
                                            dismissing = true
                                        }

                                        if (dismissing) {
                                            dragY += pan.y

                                            event.changes.forEach {
                                                if (it.positionChanged()) it.consume()
                                            }
                                        }
                                    }
                                } while (event.changes.any { it.pressed })

                                if (dismissing) {
                                    if (kotlin.math.abs(dragY) > boxSize.height * 0.16f) {
                                        onClose()
                                    } else {
                                        scope.launch {
                                            androidx.compose.animation.core.animate(
                                                initialValue = dragY,
                                                targetValue = 0f,
                                                animationSpec = tween(160)
                                            ) { value, _ -> dragY = value }
                                        }
                                    }
                                }
                            }
                        }
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offset.x,
                            translationY = offset.y + dragY
                        )
                )

                if (loading) {
                    Row(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 24.dp)
                            .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        VText("در حال بارگذاری کیفیت کامل", 11, color = Color.White.copy(alpha = 0.85f))
                    }
                }

                Row(
                    Modifier
                        .align(Alignment.TopStart)
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = .45f))
                            .clickable { onClose() },
                        contentAlignment = Alignment.Center
                    ) {
                        VIcon(VI.Close, 20.dp, Color.White, 2.4f)
                    }

                    Box(
                        Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = .45f))
                            .clickable { onDownload() },
                        contentAlignment = Alignment.Center
                    ) {
                        VIcon(VI.Download, 22.dp, Color.White, 2.2f)
                    }
                }
            }
        }
    }
}

// نمایش تصویر داخل پیام؛ با لمس، تمام‌صفحه باز می‌شود
@Composable
private fun ChatImage(url: String, fromMe: Boolean) {
    val thumbUrl = remember(url) { attachmentThumbUrl(url) }
    val shownUrl = thumbUrl ?: url
    val srcW = remember(url) { attachmentQueryInt(url, "w") }
    val srcH = remember(url) { attachmentQueryInt(url, "h") }
    val knownRatio: Float? = if (srcW > 0 && srcH > 0) {
        (srcW.toFloat() / srcH.toFloat()).coerceIn(0.6f, 1.8f)
    } else {
        null
    }

    var bitmap by remember(shownUrl) { mutableStateOf<Bitmap?>(null) }
    var failed by remember(shownUrl) { mutableStateOf(false) }
    var showFull by remember { mutableStateOf(false) }
    var manualLoad by remember(url) { mutableStateOf(false) }
    var retry by remember(shownUrl) { mutableStateOf(0) }
    val context = LocalContext.current

    val allowLoad = fromMe ||
        ChatPrefs.autoDownloadImages ||
        manualLoad ||
        chatImageCache.get(shownUrl) != null

    LaunchedEffect(shownUrl, allowLoad, retry) {
        if (!allowLoad) return@LaunchedEffect

        bitmap = null
        failed = false

        val cached = chatImageCache.get(shownUrl)
        if (cached != null) {
            bitmap = cached
            return@LaunchedEffect
        }

        val loaded = withContext(Dispatchers.IO) {
            val bytes = downloadUrlBytes(shownUrl)

            if (bytes == null) {
                null
            } else {
                if (!fromMe && ChatPrefs.saveImagesToGallery) {
                    // در گالری نسخه‌ی اصلی ذخیره می‌شود، نه تامبنیل
                    val original = if (thumbUrl != null) downloadUrlBytes(url) else bytes
                    if (original != null) saveImageToGallery(context, url, original)
                }

                decodeOriented(bytes, 1000)
            }
        }

        if (loaded != null) chatImageCache.put(shownUrl, loaded)
        bitmap = loaded
        failed = loaded == null
    }

    val current = bitmap
    val shape = RoundedCornerShape(14.dp)

    if (current != null) {
        val imageBitmap = remember(current) { current.asImageBitmap() }

        Image(
            bitmap = imageBitmap,
            contentDescription = "تصویر",
            modifier = (
                if (knownRatio != null) {
                    Modifier
                        .width(240.dp)
                        .aspectRatio(knownRatio)
                } else {
                    Modifier
                        .widthIn(max = 240.dp)
                        .heightIn(max = 320.dp)
                }
            )
                .clip(shape)
                .clickable { showFull = true },
            contentScale = if (knownRatio != null) ContentScale.Crop else ContentScale.Fit,
            filterQuality = androidx.compose.ui.graphics.FilterQuality.Medium
        )
    } else {
        Box(
            (
                if (knownRatio != null) {
                    Modifier
                        .width(240.dp)
                        .aspectRatio(knownRatio)
                } else {
                    Modifier.size(width = 200.dp, height = 140.dp)
                }
            )
                .clip(shape)
                .background(Color.Black.copy(alpha = 0.22f))
                .then(
                    when {
                        failed -> Modifier.clickable { retry += 1 }
                        !allowLoad -> Modifier.clickable { manualLoad = true }
                        else -> Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            when {
                failed -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    VIcon(VI.Photo, 28.dp, Muted, 1.8f)
                    Spacer(Modifier.height(6.dp))
                    VText("تصویر قابل نمایش نیست", 11, color = Muted)
                    VText("برای تلاش دوباره لمس کنید", 10, color = Muted.copy(alpha = 0.7f))
                }

                !allowLoad -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    FileCircleIcon(state = 0, progress = 0f, size = 44.dp)
                    Spacer(Modifier.height(8.dp))
                    VText("دانلود عکس", 11, color = Muted)
                }

                else -> CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Accent,
                    strokeWidth = 2.dp
                )
            }
        }
    }

    if (showFull && current != null) {
        ImageViewerHost(
            url = url,
            bitmap = current,
            onClose = { showFull = false }
        )
    }
}

private val fileSizeCache = mutableMapOf<String, Long>()

private fun formatFileSize(bytes: Long): String {
    if (bytes < 0) return ""

    val kb = bytes / 1024.0

    return when {
        bytes < 1024 -> "$bytes B"
        kb < 1024 -> String.format(java.util.Locale.US, "%.1f KB", kb)
        else -> String.format(java.util.Locale.US, "%.1f MB", kb / 1024.0)
    }
}

private fun attachmentLocalFile(
    context: Context,
    messageId: Int,
    name: String
): File {
    val base = context.getExternalFilesDir(null) ?: context.filesDir
    val dir = File(base, "attachments")
    dir.mkdirs()

    val safe = name
        .replace(Regex("[\\\\/:*?\"<>|]"), "_")
        .ifBlank { "file" }

    return File(dir, "${messageId}_$safe")
}

private fun openLocalFile(context: Context, file: File) {
    try {
        val uri = androidx.core.content.FileProvider.getUriForFile(
            context,
            context.packageName + ".fileprovider",
            file
        )

        val ext = file.extension.lowercase()
        val mime = android.webkit.MimeTypeMap.getSingleton()
            .getMimeTypeFromExtension(ext) ?: "*/*"

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(
            context,
            localizedText("برنامه‌ای برای باز کردن این فایل پیدا نشد"),
            Toast.LENGTH_SHORT
        ).show()
    }
}

private fun decodeSampledBitmap(bytes: ByteArray, maxSide: Int): Bitmap? {
    return try {
        val bounds = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)

        var sample = 1
        while (
            bounds.outWidth / sample > maxSide ||
            bounds.outHeight / sample > maxSide
        ) {
            sample *= 2
        }

        val options = BitmapFactory.Options().apply {
            inSampleSize = sample
        }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
    } catch (_: Exception) {
        null
    }
}

// آیکن دایره‌ای فایل: 0 = دانلود نشده، 1 = در حال دانلود، 2 = دانلود شده
@Composable
private fun FileCircleIcon(
    state: Int,
    progress: Float,
    size: Dp = 46.dp,
    glyph: VI? = null
) {
    // آیکون دقیقاً وسط دایره است؛ دایره هم وسطِ ردیف قرار می‌گیرد
    Box(
        Modifier
            .size(size)
            .background(
                androidx.compose.ui.graphics.Brush.linearGradient(
                    listOf(Color(0xFF4FBF93), Color(0xFF2F8E6C))
                ),
                CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (state == 1) {
            androidx.compose.foundation.Canvas(
                Modifier
                    .fillMaxSize()
                    .padding(size * 0.07f)
            ) {
                val ring = this.size.width * 0.075f

                drawCircle(
                    Color.White.copy(alpha = 0.25f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = ring)
                )

                drawArc(
                    color = Color.White,
                    startAngle = -90f,
                    sweepAngle = 360f * progress.coerceIn(0.04f, 1f),
                    useCenter = false,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = ring,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                )
            }

            VIcon(VI.Close, size * 0.34f, Color.White, 2.6f)
        } else {
            VIcon(
                if (state == 0) VI.Download else (glyph ?: VI.File),
                size * 0.46f,
                Color.White,
                2f
            )
        }
    }
}

// ردیف فایل داخل پیام (مثل تلگرام): دانلود، درصد پیشرفت، باز کردن
@Composable
private fun ChatFileRow(messageId: Int, name: String, url: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val localFile = remember(messageId, name) {
        attachmentLocalFile(context, messageId, name)
    }

    var downloaded by remember(localFile) {
        mutableStateOf(localFile.exists())
    }
    var downloading by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0f) }
    var doneBytes by remember { mutableStateOf(0L) }
    var totalBytes by remember(url) { mutableStateOf(-1L) }
    var job by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }

    LaunchedEffect(url, downloaded) {
        if (downloaded) {
            totalBytes = localFile.length()
            return@LaunchedEffect
        }

        val cached = fileSizeCache[url]
        if (cached != null) {
            totalBytes = cached
            return@LaunchedEffect
        }

        val size = withContext(Dispatchers.IO) {
            try {
                val c = URL(url).openConnection() as java.net.HttpURLConnection
                c.requestMethod = "HEAD"
                c.connectTimeout = 10000
                c.readTimeout = 10000
                val length = c.contentLengthLong
                c.disconnect()
                length
            } catch (_: Exception) {
                -1L
            }
        }

        if (size >= 0) fileSizeCache[url] = size
        totalBytes = size
    }

    fun startDownload() {
        downloading = true
        progress = 0f
        doneBytes = 0L

        job = scope.launch {
            val part = File(localFile.parentFile, localFile.name + ".part")

            try {
                withContext(Dispatchers.IO) {
                    val c = URL(url).openConnection() as java.net.HttpURLConnection
                    c.connectTimeout = 15000
                    c.readTimeout = 30000

                    val total = if (c.contentLengthLong > 0) {
                        c.contentLengthLong
                    } else {
                        totalBytes
                    }

                    c.inputStream.use { input ->
                        part.outputStream().use { output ->
                            val buffer = ByteArray(32 * 1024)
                            var read = 0L
                            var lastUpdate = 0L

                            while (true) {
                                ensureActive()

                                val count = input.read(buffer)
                                if (count < 0) break

                                output.write(buffer, 0, count)
                                read += count

                                val now = System.currentTimeMillis()
                                if (now - lastUpdate > 100) {
                                    lastUpdate = now
                                    doneBytes = read
                                    if (total > 0) {
                                        progress = read.toFloat() / total
                                    }
                                }
                            }
                        }
                    }

                    c.disconnect()

                    if (localFile.exists()) localFile.delete()
                    if (!part.renameTo(localFile)) {
                        throw Exception("rename failed")
                    }
                }

                downloaded = true
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Exception) {
                Toast.makeText(
                    context,
                    localizedText("دانلود فایل ناموفق بود"),
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                downloading = false
                if (!downloaded) part.delete()
            }
        }
    }

    val extension = name.substringAfterLast('.', "").uppercase()

    val subtitle = when {
        downloading && totalBytes > 0 ->
            formatFileSize(doneBytes) + " / " + formatFileSize(totalBytes)

        downloading -> formatFileSize(doneBytes)

        else -> listOf(formatFileSize(totalBytes), extension)
            .filter { it.isNotBlank() }
            .joinToString(" ")
    }

    Row(
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable {
                when {
                    downloading -> job?.cancel()
                    downloaded && localFile.exists() ->
                        openLocalFile(context, localFile)

                    else -> {
                        downloaded = false
                        startDownload()
                    }
                }
            }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FileCircleIcon(
            state = when {
                downloading -> 1
                downloaded -> 2
                else -> 0
            },
            progress = progress
        )

        Spacer(Modifier.width(10.dp))

        Column(Modifier.widthIn(max = 190.dp)) {
            VText(
                name.ifBlank { localizedText("فایل") },
                14,
                bold = true,
                maxLines = 2, translate = false
)

            if (subtitle.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                VText(subtitle, 11, color = Muted)
            }
        }
    }
}

// صفحه تأیید قبل از ارسال عکس یا فایل
@Composable
private fun AttachmentPreviewDialog(
    file: PickedFile,
    caption: String,
    onCaptionChange: (String) -> Unit,
    sending: Boolean,
    progress: Float = 0f,
    errorText: String,
    onCrop: (() -> Unit)?,
    onCancel: () -> Unit,
    onSend: () -> Unit
) {
    val isImage = file.mime.startsWith("image/")
    val isVideo = file.kind == "video"

    val bitmap = remember(file) {
        if (isImage) decodeOriented(file.bytes, 1600) else null
    }
    val videoThumb = remember(file) {
        file.thumb?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }
    }
    var showPlayer by remember { mutableStateOf(false) }

    val infoText = listOf(
        if (file.width > 0 && file.height > 0) "${file.width}×${file.height}" else "",
        if (file.durationMs > 0L) formatVoiceTime(file.durationMs) else "",
        formatFileSize(file.bytes.size.toLong())
    ).filter { it.isNotBlank() }.joinToString("  ·  ")

    Dialog(
        onDismissRequest = { if (!sending) onCancel() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = !sending,
            dismissOnClickOutside = false
        )
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .background(Color(0xFF0B1511))
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(16.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(40.dp)
                        .vCard(20.dp)
                        .clickable(enabled = !sending) { onCancel() },
                    contentAlignment = Alignment.Center
                ) {
                    VIcon(VI.Close, 18.dp, Color.White, 2.4f)
                }

                Spacer(Modifier.width(12.dp))

                VText(
                    if (isImage) "ارسال عکس" else if (isVideo) "ارسال ویدیو" else "ارسال فایل",
                    17,
                    Modifier.weight(1f),
                    bold = true
                )

                if (onCrop != null && !sending) {
                    TextButton(onClick = onCrop) {
                        Text(
                            localizedText("برش"),
                            color = Accent,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(SurfaceDark),
                contentAlignment = Alignment.Center
            ) {
                if (bitmap != null) {
                    val imageBitmap = remember(bitmap) { bitmap.asImageBitmap() }

                    Image(
                        bitmap = imageBitmap,
                        contentDescription = "پیش‌نمایش",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp),
                        contentScale = ContentScale.Fit,
                        filterQuality = androidx.compose.ui.graphics.FilterQuality.High
                    )
                } else if (isVideo) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .clickable(enabled = !sending && file.uri != null) { showPlayer = true },
                        contentAlignment = Alignment.Center
                    ) {
                        if (videoThumb != null) {
                            val thumbBitmap = remember(videoThumb) { videoThumb.asImageBitmap() }

                            Image(
                                bitmap = thumbBitmap,
                                contentDescription = "پیش‌نمایش ویدیو",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit,
                                filterQuality = androidx.compose.ui.graphics.FilterQuality.Medium
                            )
                        } else {
                            VIcon(VI.Video, 64.dp, Color.White.copy(alpha = 0.2f), 1.5f)
                        }

                        Box(
                            Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.5f))
                                .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            VIcon(VI.Play, 30.dp, Color.White)
                        }
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(20.dp)
                    ) {
                        FileCircleIcon(
                            state = 2,
                            progress = 0f,
                            size = 96.dp
                        )

                        Spacer(Modifier.height(16.dp))

                        VText(
                            file.name,
                            15,
                            bold = true,
                            maxLines = 3,
                            translate = false
                        )

                        Spacer(Modifier.height(4.dp))

                        VText(
                            listOf(
                                formatFileSize(file.bytes.size.toLong()),
                                file.name.substringAfterLast('.', "").uppercase()
                            ).filter { it.isNotBlank() }.joinToString(" "),
                            12,
                            color = Muted
                        )
                    }
                }

                if ((bitmap != null || isVideo) && infoText.isNotBlank()) {
                    Box(
                        Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                            .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        VText(infoText, 10, color = Color.White.copy(alpha = 0.9f), translate = false)
                    }
                }
            }

            BasicTextField(
                value = caption,
                onValueChange = onCaptionChange,
                enabled = !sending,
                maxLines = 4,
                cursorBrush = SolidColor(Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceLight, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                textStyle = TextStyle(
                    textDirection = androidx.compose.ui.text.style.TextDirection.ContentOrRtl,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Start,
                    color = Color.White,
                    fontSize = 14.sp
                ),
                decorationBox = { inner ->
                    Box(Modifier.fillMaxWidth(), contentAlignment = fieldAlign(caption)) {
                        if (caption.isEmpty()) {
                            Text(
                                localizedText("افزودن کپشن..."),
                                color = Muted,
                                fontSize = 14.sp
                            )
                        }
                        inner()
                    }
                }
            )

            Spacer(Modifier.height(12.dp))

            if (sending) {
                val percent = (progress.coerceIn(0f, 1f) * 100).toInt()

                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = Accent,
                    trackColor = Color.White.copy(alpha = 0.12f)
                )

                Spacer(Modifier.height(6.dp))

                VText(
                    if (percent >= 99) {
                        "در حال پردازش…"
                    } else {
                        localizedText("در حال ارسال") + "  " + percent + "%"
                    },
                    11,
                    color = Muted,
                    translate = false
                )

                Spacer(Modifier.height(10.dp))
            }

            if (errorText.isNotBlank()) {
                VText(errorText, 12, color = Color(0xFFFF8A80))
                Spacer(Modifier.height(8.dp))
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    enabled = !sending,
                    modifier = Modifier.weight(1f)
                ) {
                    VText("انصراف", 14)
                }

                Button(
                    onClick = onSend,
                    enabled = !sending,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Accent,
                        disabledContainerColor = Accent.copy(alpha = .5f)
                    )
                ) {
                    if (sending) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        VIcon(VI.Send, 18.dp, Color.White, 2.2f, mirror = activeLanguage != "fa")
                        Spacer(Modifier.width(8.dp))
                        VText("ارسال", 14)
                    }
                }
            }
        }
    }

    if (showPlayer && file.uri != null) {
        VideoViewerHost(
            url = file.uri.toString(),
            name = file.name,
            onClose = { showPlayer = false },
            allowSave = false
        )
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun ChatScreen(
    chat: ApiClient.ChatInfo,
    token: String,
    userId: Int,
    onBack: () -> Unit,
    onRefreshChats: () -> Unit,
    onOpenProfile: (String?) -> Unit,
    onOpenGroup: () -> Unit = {},
    onMention: (String) -> Unit = {},
    onInvite: (String) -> Unit = {},
    allChats: List<ApiClient.ChatInfo> = emptyList()
) {
    val messages = remember(chat.id) {
        mutableStateListOf<ApiClient.ChatMessage>()
    }

    val listState = rememberLazyListState()

    var input by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    var sending by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var requestRunning by remember { mutableStateOf(false) }

    var selectedMessage by remember {
        mutableStateOf<ApiClient.ChatMessage?>(null)
    }

    var showActions by remember { mutableStateOf(false) }
    var replyingTo by remember(chat.id) { mutableStateOf<ApiClient.ChatMessage?>(null) }
    var forwardingMessage by remember(chat.id) { mutableStateOf<ApiClient.ChatMessage?>(null) }
    var forwardBusy by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    var editText by remember { mutableStateOf("") }
    var actionLoading by remember { mutableStateOf(false) }
    var deleteForEveryone by remember { mutableStateOf(false) }
    var showChatMenu by remember { mutableStateOf(false) }
    var searchMode by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var showMuteDialog by remember { mutableStateOf(false) }
    var showBlockDialog by remember { mutableStateOf(false) }
    var showLeaveGroupDialog by remember { mutableStateOf(false) }
    var menuBusy by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val saveToDownloads = rememberDownloadSaver()

    // گفتگوی باز: اعلان‌های همین گفتگو نمایش داده نمی‌شوند و اعلان قبلی پاک می‌شود
    DisposableEffect(chat.id) {
        AppState.openChatId = chat.id
        Notifier.clear(context, chat.id)
        onDispose {
            if (AppState.openChatId == chat.id) AppState.openChatId = 0
        }
    }

    var groupAvatarUrl by remember(chat.id) {
        mutableStateOf(chat.avatarUrl)
    }
    var uploadingGroupAvatar by remember { mutableStateOf(false) }

    val groupCropLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { cropResult ->
        val uri = if (cropResult.resultCode == Activity.RESULT_OK) {
            cropResult.data?.let(UCrop::getOutput)
        } else null
        if (uri != null && chat.type == "group" && !uploadingGroupAvatar) {
            scope.launch {
                try {
                    val imageData = withContext(Dispatchers.IO) {
                        val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
                        val bytes = context.contentResolver.openInputStream(uri)
                            ?.use { it.readBytes() }
                            ?: throw Exception("خواندن تصویر ناموفق بود")
                        mime to bytes
                    }

                    if (imageData.second.size > 5 * 1024 * 1024) {
                        error = "حجم تصویر نباید بیشتر از ۵ مگابایت باشد."
                        return@launch
                    }

                    val mimeType = imageData.first.lowercase()
                    val extension = when (mimeType) {
                        "image/png" -> "png"
                        "image/webp" -> "webp"
                        "image/jpeg", "image/jpg" -> "jpg"
                        else -> {
                            error = "فرمت تصویر باید JPG، PNG یا WebP باشد."
                            return@launch
                        }
                    }

                    uploadingGroupAvatar = true
                    ApiClient.uploadGroupAvatar(
                        token,
                        chat.id,
                        "group_avatar.$extension",
                        mimeType,
                        imageData.second
                    ) { result ->
                        uploadingGroupAvatar = false
                        result.onSuccess {
                            groupAvatarUrl = it
                            onRefreshChats()
                        }
                        result.onFailure {
                            error = it.message ?: "آپلود عکس گروه ناموفق بود"
                        }
                    }
                } catch (e: Exception) {
                    error = e.message ?: "خواندن تصویر ناموفق بود"
                }
            }
        }
    }

    val groupAvatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { sourceUri: Uri? ->
        if (sourceUri != null && !uploadingGroupAvatar) {
            groupCropLauncher.launch(createSquareCropIntent(context, sourceUri))
        }
    }

    var loadFailed by remember(chat.id) { mutableStateOf(false) }
    var reloadQueued by remember(chat.id) { mutableStateOf(false) }
    var lastMarkedIncoming by remember(chat.id) { mutableStateOf(0) }

    // پیام‌هایی که همین الان حذف شده‌اند؛ تا ۲۰ ثانیه پاسخ‌های قدیمی سرور آن‌ها را برنمی‌گرداند
    val recentlyDeleted = remember(chat.id) { HashMap<Int, Long>() }

    // ذخیره‌ی محلی پیام‌ها: گفتگو بلافاصله از حافظه باز می‌شود و سرور فقط پیام‌های جدید می‌فرستد
    val cacheContext = LocalContext.current.applicationContext

    LaunchedEffect(chat.id) {
        val cached = withContext(Dispatchers.IO) {
            MessageDiskCache.load(cacheContext, userId, chat.id)
        }
        if (cached.isNotEmpty() && messages.isEmpty()) {
            messages.addAll(cached.filter { !recentlyDeleted.containsKey(it.id) })
            loading = false
        }
    }

    fun loadMessages() {
        if (requestRunning) {
            // یک درخواست در حال اجراست؛ بلافاصله بعد از پایانش دوباره بارگذاری می‌شود
            reloadQueued = true
            return
        }

        requestRunning = true

        val afterId = messages.maxOfOrNull { it.id } ?: 0

        ApiClient.syncMessages(token, chat.id, afterId) { result ->
            requestRunning = false
            loading = false

            result.onSuccess { sync ->
                val nowMs = android.os.SystemClock.elapsedRealtime()
                recentlyDeleted.entries.removeAll { nowMs - it.value > 20_000L }

                val receipts = sync.visibleReceipts
                val merged: List<ApiClient.ChatMessage> = if (sync.incremental && receipts != null) {
                    val byId = LinkedHashMap<Int, ApiClient.ChatMessage>()
                    messages.toList().forEach { old ->
                        val status = receipts[old.id]
                        if (status != null) byId[old.id] = old.copy(receiptStatus = status)
                    }
                    sync.messages.forEach { byId[it.id] = it }
                    byId.values.sortedBy { it.id }
                } else {
                    sync.messages
                }

                val serverMessages = merged.filter { !recentlyDeleted.containsKey(it.id) }

                if (loadFailed) {
                    loadFailed = false
                    error = ""
                }

                // فقط وقتی چیزی تغییر کرده لیست را عوض می‌کنیم (جلوگیری از پرش و چشمک‌زدن)
                if (serverMessages != messages.toList()) {
                    messages.clear()
                    messages.addAll(serverMessages)
                    MessageDiskCache.save(cacheContext, userId, chat.id, serverMessages)
                }

                // «خوانده‌شد» فقط وقتی پیام تازه‌ای از طرف مقابل رسیده ارسال می‌شود
                val lastIncoming =
                    serverMessages.lastOrNull { it.senderId != userId }?.id ?: 0

                if (lastIncoming != lastMarkedIncoming) {
                    lastMarkedIncoming = lastIncoming
                    ApiClient.markRead(token, chat.id) {
                        onRefreshChats()
                    }
                }
            }

            result.onFailure {
                loadFailed = true
                error = it.message ?: "دریافت پیام‌ها ناموفق بود"
            }

            if (reloadQueued) {
                reloadQueued = false
                loadMessages()
            }
        }
    }

    // ---------- ضبط ویس (مثل تلگرام) ----------
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val rtlLayout = LocalLayoutDirection.current == LayoutDirection.Rtl
    val voiceRecorder = remember { VoiceRecorder(context) }
    var recording by remember { mutableStateOf(false) }
    var recordMs by remember { mutableStateOf(0L) }
    var recordArmed by remember { mutableStateOf(false) }
    val recordLevels = remember { mutableStateListOf<Float>() }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        Toast.makeText(
            context,
            localizedText(
                if (granted) "اجازه داده شد؛ دکمه‌ی میکروفون را نگه دارید"
                else "برای ضبط ویس اجازه‌ی میکروفون لازم است"
            ),
            Toast.LENGTH_SHORT
        ).show()
    }

    fun hasMicPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED

    fun sendVoice(file: File, durationMs: Long) {
        sending = true
        error = ""

        scope.launch {
            val bytes = withContext(Dispatchers.IO) {
                try { file.readBytes() } catch (_: Exception) { null }
            }
            file.delete()

            if (bytes == null || bytes.isEmpty()) {
                sending = false
                error = "ارسال فایل ناموفق بود"
                return@launch
            }

            ApiClient.sendAttachment(
                token,
                chat.id,
                "voice_" + durationMs + ".m4a",
                "audio/mp4",
                bytes,
                "",
                replyingTo?.id,
                "voice"
            ) { result ->
                sending = false

                result.onSuccess {
                    replyingTo = null
                    loadMessages()
                    onRefreshChats()
                }

                result.onFailure {
                    error = it.message ?: "ارسال فایل ناموفق بود"
                }
            }
        }
    }

    fun startRecording() {
        if (sending || recording) return

        VoicePlayer.stop()

        if (voiceRecorder.start()) {
            recordLevels.clear()
            recordMs = 0L
            recordArmed = false
            recording = true
            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
        } else {
            Toast.makeText(context, localizedText("شروع ضبط ممکن نشد"), Toast.LENGTH_SHORT).show()
        }
    }

    fun finishRecording(cancel: Boolean) {
        if (!recording) return

        recording = false
        recordArmed = false

        val result = voiceRecorder.stop()

        if (cancel) {
            result?.first?.delete()
            return
        }

        if (result == null || result.second < 800) {
            result?.first?.delete()
            Toast.makeText(
                context,
                localizedText("برای ضبط ویس، دکمه‌ی میکروفون را نگه دارید"),
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        sendVoice(result.first, result.second)
    }

    DisposableEffect(Unit) {
        onDispose {
            voiceRecorder.cancel()
            VoicePlayer.stop()
        }
    }

    LaunchedEffect(recording) {
        while (recording) {
            recordMs = voiceRecorder.elapsedMs()

            recordLevels.add((voiceRecorder.amplitude() / 11000f).coerceIn(0.08f, 1f))
            while (recordLevels.size > 24) recordLevels.removeAt(0)

            if (recordMs >= 10 * 60 * 1000L) {
                finishRecording(false)
                break
            }

            delay(80)
        }
    }

    var showAttachMenu by remember { mutableStateOf(false) }

    var pendingFile by remember { mutableStateOf<PickedFile?>(null) }
    var pendingCaption by remember { mutableStateOf("") }
    var uploadProgress by remember { mutableStateOf(0f) }

    fun preparePickedFile(uri: Uri, kind: String = "") {
        error = ""

        scope.launch {
            val picked = withContext<PickedFile?>(Dispatchers.IO) {
                val raw = readPickedFile(context, uri)

                if (raw == null) {
                    null
                } else {
                    val isVideo = kind == "video" || raw.mime.startsWith("video/")

                    val meta = when {
                        raw.mime.startsWith("image/") -> imageMeta(raw.bytes, raw.mime)
                        isVideo -> videoMeta(context, uri)
                        else -> null
                    }

                    PickedFile(
                        raw.name,
                        raw.mime,
                        raw.bytes,
                        if (isVideo) "video" else kind,
                        uri,
                        meta?.width ?: 0,
                        meta?.height ?: 0,
                        meta?.durationMs ?: 0L,
                        meta?.thumb
                    )
                }
            }

            if (picked == null) {
                error = "خواندن فایل ناموفق بود یا حجم آن بیشتر از ۲۵ مگابایت است"
            } else {
                var fixedName = picked.name
                if (picked.kind == "video" && !fixedName.contains('.')) fixedName += ".mp4"
                pendingFile = picked.copyWith(name = fixedName)
            }
        }
    }

    fun sendPendingFile() {
        val picked = pendingFile ?: return
        if (sending) return

        sending = true
        uploadProgress = 0f
        error = ""

        ApiClient.sendAttachment(
            token,
            chat.id,
            picked.name,
            picked.mime,
            picked.bytes,
            pendingCaption.trim(),
            replyingTo?.id,
            picked.kind,
            thumb = picked.thumb,
            width = picked.width,
            height = picked.height,
            durationMs = picked.durationMs,
            onProgress = { uploadProgress = it }
        ) { result ->
            sending = false
            uploadProgress = 0f

            result.onSuccess {
                replyingTo = null
                pendingFile = null
                pendingCaption = ""
                loadMessages()
                onRefreshChats()
            }

            result.onFailure {
                error = it.message ?: "ارسال فایل ناموفق بود"
            }
        }
    }

    val chatImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) preparePickedFile(uri)
    }

    val chatFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) preparePickedFile(uri)
    }

    val chatVideoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) preparePickedFile(uri, "video")
    }

    val chatCropLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { cropResult ->
        val out = if (cropResult.resultCode == Activity.RESULT_OK) {
            cropResult.data?.let(UCrop::getOutput)
        } else null

        val current = pendingFile

        if (out != null && current != null) {
            scope.launch {
                val cropped = withContext(Dispatchers.IO) {
                    readPickedFile(context, out)
                }

                if (cropped != null) {
                    val base = current.name.substringBeforeLast('.', current.name)
                    val meta = withContext(Dispatchers.IO) {
                        imageMeta(cropped.bytes, "image/jpeg")
                    }
                    pendingFile = PickedFile(
                        "$base.jpg",
                        "image/jpeg",
                        cropped.bytes,
                        "",
                        null,
                        meta.width,
                        meta.height,
                        0L,
                        meta.thumb
                    )
                }
            }
        }
    }

    fun startCrop() {
        val current = pendingFile ?: return

        scope.launch {
            val source = withContext(Dispatchers.IO) {
                try {
                    val temp = File(
                        context.cacheDir,
                        "vyro_attach_src_${System.currentTimeMillis()}.img"
                    )
                    temp.writeBytes(current.bytes)
                    Uri.fromFile(temp)
                } catch (_: Exception) {
                    null
                }
            }

            if (source != null) {
                chatCropLauncher.launch(createFreeCropIntent(context, source))
            }
        }
    }

    pendingFile?.let { picked ->
        AttachmentPreviewDialog(
            file = picked,
            caption = pendingCaption,
            onCaptionChange = { pendingCaption = it.take(1000) },
            sending = sending,
            progress = uploadProgress,
            errorText = error,
            onCrop = if (picked.mime.startsWith("image/")) {
                { startCrop() }
            } else null,
            onCancel = {
                pendingFile = null
                pendingCaption = ""
                error = ""
            },
            onSend = { sendPendingFile() }
        )
    }

    LaunchedEffect(chat.id) {
        loadMessages()
    }

    LaunchedEffect(chat.id) {
        while (true) {
            delay(4000)
            if (PresenceTracker.visible) loadMessages()
        }
    }

    var lastScrolledCount by remember(chat.id) { mutableStateOf(0) }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            if (ChatPrefs.autoScroll || lastScrolledCount == 0) {
                val dayCount = messages
                    .mapNotNull { parseServerTime(it.createdAt)?.let { d -> dayKey(d) } }
                    .distinct().size
                val lastRow = (messages.size + dayCount - 1).coerceAtLeast(0)
                if (lastScrolledCount == 0) listState.scrollToItem(lastRow)
                else listState.animateScrollToItem(lastRow)
            }
        }
        lastScrolledCount = messages.size
    }

    fun doDeleteSelected() {
        val message = selectedMessage ?: return

        actionLoading = true

        ApiClient.deleteMessage(
            token,
            message.id,
            deleteForEveryone
        ) { result ->
            actionLoading = false

            result.onSuccess {
                recentlyDeleted[message.id] = android.os.SystemClock.elapsedRealtime()
                messages.removeAll { it.id == message.id }
                showDeleteDialog = false
                selectedMessage = null
                loadMessages()
                onRefreshChats()
            }

            result.onFailure {
                error = it.message
                    ?: "حذف پیام ناموفق بود"
            }
        }
    }

    fun requestDelete() {
        if (ChatPrefs.confirmDestructive) {
            showDeleteDialog = true
        } else {
            doDeleteSelected()
        }
    }

    fun doClearHistory() {
        menuBusy = true

        ApiClient.clearChatHistory(token, chat.id) { result ->
            menuBusy = false

            result.onSuccess {
                val clearedAt = android.os.SystemClock.elapsedRealtime()
                messages.forEach { recentlyDeleted[it.id] = clearedAt }
                showClearHistoryDialog = false
                messages.clear()
                searchQuery = ""
                searchMode = false
                onRefreshChats()
            }

            result.onFailure {
                error = it.message ?: "پاک‌کردن تاریخچه ناموفق بود"
            }
        }
    }

    fun doLeaveGroup() {
        menuBusy = true

        leaveGroupWithNotice(token, chat.id) { result ->
            menuBusy = false

            result.onSuccess {
                showLeaveGroupDialog = false
                onRefreshChats()
                onBack()
            }

            result.onFailure {
                error = it.message ?: "خروج از گروه ناموفق بود"
            }
        }
    }

    fun sendTextMessage() {
        val content = input.trim()

        if (content.isBlank() || sending) return

        sending = true
        error = ""

        ApiClient.sendMessage(token, chat.id, content, replyingTo?.id) { result ->
            sending = false

            result.onSuccess {
                input = ""
                replyingTo = null
                loadMessages()
                onRefreshChats()
            }

            result.onFailure {
                error = it.message ?: "ارسال پیام ناموفق بود"
            }
        }
    }

    if (showActions && selectedMessage != null) {
        val message = selectedMessage!!
        val mine = message.senderId == userId

        Dialog(
            onDismissRequest = {
                showActions = false
            }
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 270.dp),
                shape = RoundedCornerShape(22.dp),
                color = SurfaceDark
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    VText(
                        "عملیات پیام",
                        16,
                        bold = true
                    )

                    Spacer(Modifier.height(5.dp))

                    TextButton(
                        onClick = {
                            replyingTo = message
                            showActions = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(localizedText("پاسخ"), color = Color.White)
                    }

                    TextButton(
                        onClick = {
                            forwardingMessage = message
                            showActions = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(localizedText("ارسال به گفتگوی دیگر"), color = Color.White)
                    }

                    // ارسال به «پیام‌های ذخیره‌شده» برای همه‌ی انواع پیام (متن، عکس، فایل)
                    if (!chat.isSaved && !message.isDeleted && message.messageType != "system") {
                        TextButton(
                            onClick = {
                                showActions = false

                                val savedChat = allChats.firstOrNull { it.isSaved }

                                if (savedChat == null) {
                                    Toast.makeText(
                                        context,
                                        localizedText("پیام‌های ذخیره‌شده پیدا نشد"),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    // پیام خودم بدون «ارسال‌شده از»؛ پیام دیگران با نام فرستنده
                                    val keepSender =
                                        message.senderId != userId ||
                                            !message.forwardedFromName.isNullOrBlank()

                                    ApiClient.forwardMessage(
                                        token,
                                        message.id,
                                        listOf(savedChat.id),
                                        keepSender
                                    ) { result ->
                                        result.onSuccess {
                                            Toast.makeText(
                                                context,
                                                localizedText("در پیام‌های ذخیره‌شده ذخیره شد"),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            onRefreshChats()
                                        }

                                        result.onFailure {
                                            Toast.makeText(
                                                context,
                                                localizedText(it.message ?: "ارسال پیام ناموفق بود"),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(localizedText("ارسال به پیام‌های ذخیره‌شده"), color = Color.White)
                        }
                    }

                    // ذخیره‌ی عکس یا فایل در پوشه Downloads گوشی
                    val saveUrl = resolveAttachmentUrl(message.fileUrl)

                    if (
                        !message.isDeleted &&
                        saveUrl != null &&
                        (message.messageType == "image" || message.messageType == "file" ||
                            message.messageType == "voice" || message.messageType == "video")
                    ) {
                        TextButton(
                            onClick = {
                                showActions = false

                                val isImage = message.messageType == "image"
                                var saveName = attachmentNameFromUrl(
                                    saveUrl,
                                    "VYRO_" + message.id
                                )

                                // پیام‌های قدیمی نام فایل را داخل content داشتند
                                if (!isImage && !saveName.contains('.') && message.content.isNotBlank()) {
                                    saveName = message.content.trim()
                                }

                                if (isImage && !saveName.contains('.')) saveName += ".jpg"

                                val finalName = saveName
                                val localCopy = attachmentLocalFile(context, message.id, finalName)

                                saveToDownloads(
                                    finalName,
                                    mimeFromName(
                                        finalName,
                                        if (isImage) "image/jpeg" else "application/octet-stream"
                                    )
                                ) {
                                    if (localCopy.exists() && localCopy.length() > 0) {
                                        localCopy.readBytes()
                                    } else {
                                        downloadUrlBytes(saveUrl)
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(localizedText("ذخیره در دانلودها"), color = Color.White)
                        }
                    }

                    if (message.content.isNotBlank() && message.messageType != "deleted") {
                        TextButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE)
                                    as android.content.ClipboardManager
                                clipboard.setPrimaryClip(
                                    android.content.ClipData.newPlainText("VYRO message", message.content)
                                )
                                Toast.makeText(
                                    context,
                                    localizedText("متن کپی شد"),
                                    Toast.LENGTH_SHORT
                                ).show()
                                showActions = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(localizedText("کپی متن"), color = Color.White)
                        }
                    }

                    if (
                        mine &&
                        message.messageType == "text" &&
                        !message.isDeleted
                    ) {
                        TextButton(
                            onClick = {
                                editText = message.content
                                showActions = false
                                showEditDialog = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                localizedText("ویرایش پیام"),
                                color = Color.White
                            )
                        }
                    }

                    TextButton(
                        onClick = {
                            deleteForEveryone = false
                            showActions = false
                            requestDelete()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            localizedText("حذف برای من"),
                            color = Color.White
                        )
                    }

                    if (mine && !message.isDeleted) {
                        TextButton(
                            onClick = {
                                deleteForEveryone = true
                                showActions = false
                                requestDelete()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                localizedText("حذف برای همه"),
                                color = ErrorColor
                            )
                        }
                    }

                    TextButton(
                        onClick = {
                            showActions = false
                        },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(localizedText("بستن"), color = Muted)
                    }
                }
            }
        }
    }

    val forwardTarget = forwardingMessage
    if (forwardTarget != null) {
        ForwardPickerDialog(
            chats = allChats,
            busy = forwardBusy,
            onDismiss = { if (!forwardBusy) forwardingMessage = null },
            onSend = { chatIds, showSender ->
                forwardBusy = true
                ApiClient.forwardMessage(token, forwardTarget.id, chatIds, showSender) { result ->
                    forwardBusy = false

                    result.onSuccess {
                        forwardingMessage = null
                        Toast.makeText(
                            context,
                            localizedText("پیام ارسال شد"),
                            Toast.LENGTH_SHORT
                        ).show()
                        loadMessages()
                        onRefreshChats()
                    }

                    result.onFailure {
                        Toast.makeText(
                            context,
                            localizedText(it.message ?: "ارسال پیام ناموفق بود"),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        )
    }

    if (showDeleteDialog && selectedMessage != null) {
        AlertDialog(
            onDismissRequest = { if (!actionLoading) showDeleteDialog = false },
            containerColor = SurfaceDark,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    localizedText(if (deleteForEveryone) "حذف برای همه" else "حذف برای من"),
                    color = Color.White
                )
            },
            text = {
                Text(
                    localizedText(
                        if (deleteForEveryone) "این پیام برای همه‌ی اعضای گفتگو حذف می‌شود."
                        else "این پیام فقط از گفتگوی تو حذف می‌شود."
                    ),
                    color = Muted
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !actionLoading,
                    onClick = { doDeleteSelected() }
                ) {
                    Text(localizedText("حذف"), color = ErrorColor)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !actionLoading,
                    onClick = { showDeleteDialog = false }
                ) {
                    Text(localizedText("انصراف"), color = Muted)
                }
            }
        )
    }

    if (showEditDialog && selectedMessage != null) {
        Dialog(
            onDismissRequest = {
                if (!actionLoading) {
                    showEditDialog = false
                }
            }
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 290.dp),
                shape = RoundedCornerShape(22.dp),
                color = SurfaceDark
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    VText(
                        "ویرایش پیام",
                        16,
                        bold = true
                    )

                    Spacer(Modifier.height(15.dp))

                    BasicTextField(
        cursorBrush = SolidColor(Color.White),
                        value = editText,
                        onValueChange = {
                            editText = it
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                SurfaceLight,
                                RoundedCornerShape(12.dp)
                            )
                            .padding(13.dp),
                        textStyle = TextStyle(
                            textDirection = androidx.compose.ui.text.style.TextDirection.ContentOrRtl,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Start,
                            color = Color.White,
                            fontSize = 14.sp
                        ),
                        decorationBox = { inner ->
                            Box {
                                if (editText.isEmpty()) {
                                    Text(
                                        localizedText("متن جدید پیام..."),
                                        color = Muted,
                                        fontSize = 13.sp
                                    )
                                }

                                inner()
                            }
                        }
                    )

                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            enabled = !actionLoading,
                            onClick = {
                                showEditDialog = false
                            }
                        ) {
                            Text(localizedText("انصراف"), color = Muted)
                        }

                        TextButton(
                            enabled = !actionLoading &&
                                editText.trim().isNotEmpty(),
                            onClick = { doDeleteSelected() }
                        ) {
                            Text(
                                localizedText(
                                    if (actionLoading) "در حال حذف..." else "حذف"
                                ),
                                color = ErrorColor
                            )
                        }
                    }
                }
            }
        }
    }

    if (showMuteDialog) {
        AlertDialog(
            onDismissRequest = { showMuteDialog = false },
            containerColor = SurfaceDark,
            shape = RoundedCornerShape(24.dp),
            title = { Text("بی‌صدا کردن اعلان این گفتگو", color = Color.White) },
            text = {
                Column {
                    listOf(
                        "۱ ساعت" to 3600,
                        "۸ ساعت" to 8 * 3600,
                        "۲ روز" to 2 * 86400,
                        "۱ هفته" to 7 * 86400,
                        "همیشه" to -1
                    ).forEach { (label, seconds) ->
                        TextButton(
                            onClick = {
                                showMuteDialog = false

                                ApiClient.muteChat(token, chat.id, seconds) { result ->
                                    result.onSuccess {
                                        Toast.makeText(
                                            context,
                                            localizedText("اعلان این گفتگو بی‌صدا شد"),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        onRefreshChats()
                                    }
                                    result.onFailure {
                                        Toast.makeText(
                                            context,
                                            localizedText(it.message ?: "عملیات ناموفق بود"),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(label, color = Color.White)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showMuteDialog = false }) {
                    Text("انصراف", color = Muted)
                }
            }
        )
    }

    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { if (!menuBusy) showClearHistoryDialog = false },
            containerColor = SurfaceDark,
            shape = RoundedCornerShape(24.dp),
            title = { Text("پاک‌کردن تاریخچه", color = Color.White) },
            text = { Text("تاریخچه این گفتگو فقط از حساب تو پاک می‌شود.", color = Muted) },
            confirmButton = {
                TextButton(enabled = !menuBusy, onClick = { doClearHistory() }) { Text(if (menuBusy) "در حال انجام..." else "پاک‌کردن", color = ErrorColor) }
            },
            dismissButton = { TextButton(enabled = !menuBusy, onClick = { showClearHistoryDialog = false }) { Text("انصراف", color = Muted) } }
        )
    }

    if (showBlockDialog) {
        AlertDialog(
            onDismissRequest = { if (!menuBusy) showBlockDialog = false },
            containerColor = SurfaceDark,
            shape = RoundedCornerShape(24.dp),
            title = { Text("مسدودکردن کاربر", color = Color.White) },
            text = { Text("با مسدودکردن این کاربر، گفتگو را ترک می‌کنی و دیگر نمی‌توانی از این مسیر با او ارتباط بگیری.", color = Muted) },
            confirmButton = {
                TextButton(enabled = !menuBusy, onClick = {
                    val targetId = chat.otherUserId ?: 0
                    menuBusy = true
                    ApiClient.blockUser(token, targetId) { result ->
                        menuBusy = false
                        result.onSuccess {
                            showBlockDialog = false
                            onRefreshChats()
                            onBack()
                        }
                        result.onFailure { error = it.message ?: "مسدودکردن کاربر ناموفق بود" }
                    }
                }) { Text(if (menuBusy) "در حال انجام..." else "مسدودکردن", color = ErrorColor) }
            },
            dismissButton = { TextButton(enabled = !menuBusy, onClick = { showBlockDialog = false }) { Text("انصراف", color = Muted) } }
        )
    }

    if (showLeaveGroupDialog) {
        AlertDialog(
            onDismissRequest = { if (!menuBusy) showLeaveGroupDialog = false },
            containerColor = SurfaceDark,
            shape = RoundedCornerShape(24.dp),
            title = { Text("ترک گروه", color = Color.White) },
            text = { Text("مطمئنی می‌خواهی از این گروه خارج شوی؟", color = Muted) },
            confirmButton = {
                TextButton(enabled = !menuBusy, onClick = { doLeaveGroup() }) { Text(if (menuBusy) "در حال خروج..." else "ترک گروه", color = ErrorColor) }
            },
            dismissButton = { TextButton(enabled = !menuBusy, onClick = { showLeaveGroupDialog = false }) { Text("انصراف", color = Muted) } }
        )
    }

    Column(
        Modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = 12.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 9.dp)
                .vCard(20.dp)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.06f))
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                VIcon(VI.Back, 22.dp, Color.White, 2.4f, mirror = activeLanguage == "fa")
            }

            Spacer(Modifier.width(10.dp))

            Box(
                Modifier.clickable {
                    if (chat.type == "group") {
                        onOpenGroup()
                    } else {
                        onOpenProfile(chat.otherUserId?.toString())
                    }
                }
            ) {
                if (chat.isSaved) {
                    SavedMessagesAvatar(40)
                } else {
                    ProfileAvatar(
                        avatarUrl = groupAvatarUrl ?: chat.otherUserAvatarUrl,
                        fallback = (if (chat.type == "private") LocalContactNames.resolve(chat.otherUserId, chat.title) else chat.title).take(1),
                        size = 40
                    )
                }
            }

            Spacer(Modifier.width(10.dp))

            Column(
                Modifier
                    .weight(1f)
                    .clickable {
                        if (chat.type == "private") onOpenProfile(chat.otherUserId?.toString())
                        else onOpenGroup()
                    }
            ) {
                VText(
                    if (chat.isSaved) localizedText("پیام‌های ذخیره‌شده")
                    else if (chat.type == "private") LocalContactNames.resolve(chat.otherUserId, chat.title) else chat.title,
                    14,
                    bold = true,
                    maxLines = 1, translate = false
)

                if (uploadingGroupAvatar) {
                    VText("در حال آپلود تصویر...", 10, color = Muted)
                } else if (chat.isSaved) {
                    VText("فقط برای تو", 10, color = Muted)
                } else if (chat.type == "group") {
                    VText(
                        if (activeLanguage == "en") "${chat.memberCount} members" else "${chat.memberCount} عضو",
                        10,
                        color = Muted
                    )
                } else {
                    if (chat.otherUserIsOnline == true) {
                        VText(
                            if (activeLanguage == "en") "Online" else "آنلاین",
                            10,
                            color = OnlineGreen,
                            maxLines = 1
                        )
                    } else {
                        VText(
                            presenceLabel(chat.otherUserLastSeen, chat.otherUserLastSeenBucket),
                            10,
                            color = Muted,
                            maxLines = 1
                        )
                    }
                }
            }

            Box {
                TextButton(onClick = { showChatMenu = true }) {
                    VIcon(VI.More, 22.dp, Color.White)
                }
                DropdownMenu(
                    expanded = showChatMenu,
                    onDismissRequest = { showChatMenu = false },
                    modifier = Modifier.vCard(16.dp)
                ) {
                    DropdownMenuItem(
                        text = { Text("جست‌وجو در گفتگو", color = Color.White) },
                        onClick = { showChatMenu = false; searchMode = true }
                    )
                    DropdownMenuItem(
                        text = { Text("پاک‌کردن تاریخچه برای من", color = Color.White) },
                        onClick = {
                            showChatMenu = false
                            if (ChatPrefs.confirmDestructive) showClearHistoryDialog = true else doClearHistory()
                        }
                    )
                    if (!chat.isSaved) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    if (chat.isMuted) "فعال‌کردن اعلان گفتگو" else "بی‌صدا کردن اعلان",
                                    color = Color.White
                                )
                            },
                            onClick = {
                                showChatMenu = false

                                if (chat.isMuted) {
                                    ApiClient.muteChat(token, chat.id, 0) { result ->
                                        result.onSuccess {
                                            Toast.makeText(
                                                context,
                                                localizedText("اعلان این گفتگو فعال شد"),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            onRefreshChats()
                                        }
                                        result.onFailure {
                                            Toast.makeText(
                                                context,
                                                localizedText(it.message ?: "عملیات ناموفق بود"),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                } else {
                                    showMuteDialog = true
                                }
                            }
                        )
                    }
                    if (chat.type != "private") {
                        DropdownMenuItem(
                            text = { Text("ترک گروه", color = ErrorColor) },
                            onClick = {
                                showChatMenu = false
                                if (ChatPrefs.confirmDestructive) showLeaveGroupDialog = true else doLeaveGroup()
                            }
                        )
                    }
                }
            }
        }

        if (searchMode) {
            Row(
                Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    .vCard(17.dp).padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
        cursorBrush = SolidColor(Color.White),
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    textStyle = TextStyle(
                            textDirection = androidx.compose.ui.text.style.TextDirection.ContentOrRtl,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Start,color = Color.White, fontSize = 13.sp),
                    decorationBox = { inner ->
                        Box(Modifier.fillMaxWidth(), contentAlignment = fieldAlign(searchQuery)) {
                            if (searchQuery.isEmpty()) Text("جست‌وجوی متن پیام...", color = Muted, fontSize = 12.sp)
                            inner()
                        }
                    }
                )
                TextButton(onClick = { searchQuery = ""; searchMode = false }) {
                    Text("بستن", color = Muted)
                }
            }
        }

        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when {
                loading && messages.isEmpty() -> {
                    Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Accent)
                    }
                }

                error.isNotBlank() && messages.isEmpty() -> {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(15.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        VText(error, 12, color = Muted)

                        Spacer(Modifier.height(12.dp))

                        VButton(
                            "تلاش دوباره",
                            Modifier.fillMaxWidth()
                        ) {
                            loadMessages()
                        }
                    }
                }

                messages.isEmpty() -> {
                    Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        VText(
                            "هنوز پیامی در این گفتگو نیست",
                            13,
                            color = Muted
                        )
                    }
                }

                else -> {
                    val visibleMessages = if (searchQuery.isBlank()) messages.toList() else
                        messages.filter { it.messageType != "system" && it.content.contains(searchQuery, ignoreCase = true) }
                    // پیام‌ها بر اساس روز ارسال دسته‌بندی می‌شوند (امروز / دیروز / تاریخ)
                    val chatRows: List<Any> = remember(visibleMessages, activeLanguage) {
                        val rows = ArrayList<Any>(visibleMessages.size + 8)
                        var lastKey = Int.MIN_VALUE
                        for (m in visibleMessages) {
                            val date = parseServerTime(m.createdAt)
                            if (date != null) {
                                val key = dayKey(date)
                                if (key != lastKey) {
                                    lastKey = key
                                    rows.add(DayHeader(key, dayHeaderText(date)))
                                }
                            }
                            rows.add(m)
                        }
                        rows
                    }

                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        items(
                            chatRows,
                            key = { row ->
                                if (row is DayHeader) "day_${row.key}" else (row as ApiClient.ChatMessage).id
                            }
                        ) { row ->
                            if (row is DayHeader) {
                                Box(
                                    Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        Modifier
                                            .background(Color.White.copy(alpha = 0.10f), RoundedCornerShape(14.dp))
                                            .padding(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        VText(row.label, 11, color = Color.White.copy(alpha = 0.85f), bold = true, translate = false)
                                    }
                                }
                            } else {
                                val message = row as ApiClient.ChatMessage
                                MessageBubble(
                                    message = message,
                                    mine = message.senderId == userId,
                                    myUserId = userId,
                                    isGroup = chat.type == "group",
                                    onLongPress = {
                                        if (!message.isDeleted && message.messageType != "system") {
                                            selectedMessage = message
                                            showActions = true
                                        }
                                    },
                                    onMention = onMention,
                                    onInvite = onInvite,
                                    onSenderClick = { senderId ->
                                        onOpenProfile(senderId.toString())
                                    },
                                    onReplyClick = { targetId ->
                                        val index = chatRows.indexOfFirst {
                                            it is ApiClient.ChatMessage && it.id == targetId
                                        }
                                        if (index >= 0) {
                                            scope.launch { listState.animateScrollToItem(index) }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (error.isNotBlank() && messages.isNotEmpty()) {
            VText(error, 10, color = ErrorColor)
        }

        val replyTarget = replyingTo
        if (replyTarget != null) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .vCard(18.dp)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .width(3.dp)
                        .height(32.dp)
                        .background(Color(0xFF8BC7A8), RoundedCornerShape(2.dp))
                )

                Spacer(Modifier.width(10.dp))

                Column(Modifier.weight(1f)) {
                    VText(
                        (if (activeLanguage == "en") "Reply to " else "پاسخ به ") +
                            LocalContactNames.resolve(replyTarget.senderId, replyTarget.senderName),
                        11,
                        color = Color(0xFF8BC7A8),
                        bold = true,
                        maxLines = 1,
                        translate = false
                    )
                    VText(
                        messageSnippet(replyTarget.messageType, replyTarget.content, replyTarget.isDeleted),
                        11,
                        color = Muted,
                        maxLines = 1,
                        translate = false
                    )
                }

                Box(
                    Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .clickable { replyingTo = null },
                    contentAlignment = Alignment.Center
                ) {
                    VIcon(VI.Close, 16.dp, Muted, 2.4f)
                }
            }
        }

        val hasText = input.isNotBlank()

        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 9.dp)
                .heightIn(min = 58.dp)
                .vCard(30.dp)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // دکمه‌ی اصلی: همیشه میکروفون (ویس)؛ وقتی متنی نوشتی، ارسال می‌شود
            Box(Modifier.size(46.dp), contentAlignment = Alignment.Center) {
                androidx.compose.animation.Crossfade(
                    targetState = hasText,
                    label = "sendOrMic"
                ) { showSend ->
                    if (showSend) {
                        Box(
                            Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(
                                    androidx.compose.ui.graphics.Brush.linearGradient(
                                        listOf(Accent, AccentDeep)
                                    ),
                                    CircleShape
                                )
                                .clickable(enabled = !sending) { sendTextMessage() },
                            contentAlignment = Alignment.Center
                        ) {
                            VIcon(VI.Send, 24.dp, Color.White, 2f, mirror = activeLanguage != "fa")
                        }
                    } else {
                        VoiceMicButton(
                            rtl = rtlLayout,
                            recording = recording,
                            hasPermission = { hasMicPermission() },
                            onNeedPermission = {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            },
                            onStart = { startRecording() },
                            onArm = { recordArmed = it },
                            onEnd = { finishRecording(it) }
                        )
                    }
                }
            }

            Spacer(Modifier.width(10.dp))

            if (recording) {
                val pulse by rememberInfiniteTransition(label = "rec").animateFloat(
                    initialValue = 0.3f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        androidx.compose.animation.core.tween(650),
                        RepeatMode.Reverse
                    ),
                    label = "recDot"
                )

                Row(
                    Modifier
                        .weight(1f)
                        .heightIn(min = 38.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(10.dp)
                            .graphicsLayer(alpha = pulse)
                            .background(Color(0xFFEF5B5B), CircleShape)
                    )

                    Spacer(Modifier.width(8.dp))

                    VText(formatVoiceTime(recordMs), 15, bold = true, translate = false)

                    Spacer(Modifier.width(12.dp))

                    androidx.compose.foundation.Canvas(
                        Modifier
                            .width(84.dp)
                            .height(24.dp)
                    ) {
                        val n = 24
                        val slot = this.size.width / n
                        val barWidth = slot * 0.6f
                        val items = recordLevels.toList()
                        val first = n - items.size

                        items.forEachIndexed { i, level ->
                            val h = (level * this.size.height).coerceAtLeast(3.dp.toPx())

                            drawRoundRect(
                                color = Accent,
                                topLeft = Offset(
                                    (first + i) * slot + (slot - barWidth) / 2f,
                                    (this.size.height - h) / 2f
                                ),
                                size = androidx.compose.ui.geometry.Size(barWidth, h),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth / 2f)
                            )
                        }
                    }

                    Spacer(Modifier.weight(1f))

                    VText(
                        (if (!recordArmed && rtlLayout) "← " else "") +
                            localizedText(if (recordArmed) "رها کن تا لغو شود" else "برای لغو بکش") +
                            (if (!recordArmed && !rtlLayout) " →" else ""),
                        11,
                        color = if (recordArmed) ErrorColor else Muted,
                        translate = false
                    )
                }
            } else {
                BasicTextField(
                    cursorBrush = SolidColor(Color.White),
                    value = input,
                    onValueChange = { input = it },
                    keyboardOptions = if (ChatPrefs.enterToSend) {
                        androidx.compose.foundation.text.KeyboardOptions(
                            imeAction = androidx.compose.ui.text.input.ImeAction.Send
                        )
                    } else {
                        androidx.compose.foundation.text.KeyboardOptions.Default
                    },
                    keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                        onSend = { sendTextMessage() }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 35.dp),
                    textStyle = TextStyle(
                        textDirection = androidx.compose.ui.text.style.TextDirection.ContentOrRtl,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Start,
                        color = Color.White,
                        fontSize = chatTextSize(14).sp
                    ),
                    decorationBox = { inner ->
                        Box(Modifier.fillMaxWidth(), contentAlignment = fieldAlign(input)) {
                            if (input.isEmpty()) {
                                VText(
                                    "پیامت رو بنویس...",
                                    12,
                                    color = Muted
                                )
                            }

                            inner()
                        }
                    }
                )

                Spacer(Modifier.width(4.dp))

                Box {
                    Box(
                        Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .clickable(enabled = !sending) {
                                showAttachMenu = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        VIcon(VI.Clip, 24.dp, Color.White.copy(alpha = 0.85f), 2f)
                    }

                    DropdownMenu(
                        expanded = showAttachMenu,
                        onDismissRequest = { showAttachMenu = false },
                        modifier = Modifier.vCard(16.dp)
                    ) {
                        DropdownMenuItem(
                            text = { VText("عکس", 14) },
                            leadingIcon = { VIcon(VI.Photo, 22.dp, Accent, 2f) },
                            onClick = {
                                showAttachMenu = false
                                chatImagePicker.launch("image/*")
                            }
                        )

                        DropdownMenuItem(
                            text = { VText("ویدیو", 14) },
                            leadingIcon = { VIcon(VI.Video, 22.dp, Accent, 2f) },
                            onClick = {
                                showAttachMenu = false
                                chatVideoPicker.launch("video/*")
                            }
                        )

                        DropdownMenuItem(
                            text = { VText("فایل", 14) },
                            leadingIcon = { VIcon(VI.File, 22.dp, Accent, 2f) },
                            onClick = {
                                showAttachMenu = false
                                chatFilePicker.launch("*/*")
                            }
                        )
                    }
                }
            }

            if (sending) {
                Spacer(Modifier.width(8.dp))

                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = Accent,
                    strokeWidth = 2.dp
                )
            }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun MessageBubble(
    message: ApiClient.ChatMessage,
    mine: Boolean,
    isGroup: Boolean,
    myUserId: Int = 0,
    onLongPress: () -> Unit,
    onMention: (String) -> Unit = {},
    onInvite: (String) -> Unit = {},
    onSenderClick: (Int) -> Unit = {},
    onReplyClick: (Int) -> Unit = {}
) {
    // پیام سیستمی گروه (مثل تلگرام): وسط صفحه، بدون حباب و بدون منو
    if (message.messageType == "system") {
        val text = systemMessageText(
            message.content,
            message.senderId,
            message.senderName,
            myUserId
        )

        if (text.isNotBlank()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    Modifier
                        .widthIn(max = 290.dp)
                        .background(Color.White.copy(alpha = 0.07f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    androidx.compose.material3.Text(
                        text = text,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        return
    }

    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (mine) {
            Arrangement.Start
        } else {
            Arrangement.End
        }
    ) {
      Column(horizontalAlignment = if (mine) Alignment.Start else Alignment.End) {
        // نام فرستنده در گروه‌ها: جدا از حباب، بالای آن و چسبیده به لبه‌ی صفحه
        if (isGroup && !mine) {
            VText(
                LocalContactNames.resolve(message.senderId, message.senderName),
                12,
                modifier = Modifier
                    .padding(start = 4.dp, end = 4.dp, bottom = 3.dp)
                    .clickable { onSenderClick(message.senderId) },
                color = senderColor(message.senderId),
                bold = true,
                maxLines = 1,
                translate = false
            )
        }

        Column(
            Modifier
                .widthIn(max = 290.dp)
                .wrapContentWidth()
                .background(
                    if (mine) {
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            listOf(OwnMessageColor, AccentDeep)
                        )
                    } else {
                        androidx.compose.ui.graphics.SolidColor(OtherMessageColor)
                    },
                    // گوشه‌ی تیز رو به لبه‌ی صفحه است (پیام من: سمت Start، پیام طرف مقابل: سمت End)
                    if (mine) {
                        RoundedCornerShape(topStart = 19.dp, topEnd = 19.dp, bottomStart = 5.dp, bottomEnd = 19.dp)
                    } else {
                        RoundedCornerShape(topStart = 19.dp, topEnd = 19.dp, bottomStart = 19.dp, bottomEnd = 5.dp)
                    }
                )
                .combinedClickable(
                    onClick = {},
                    onLongClick = onLongPress
                )
                .padding(
                    horizontal = 13.dp,
                    vertical = 10.dp
                )
        ) {
            // پیام بازنشرشده: «ارسال‌شده از …»
            if (!message.forwardedFromName.isNullOrBlank() && !message.isDeleted) {
                VText(
                    (if (activeLanguage == "en") "Forwarded from " else "ارسال‌شده از ") +
                        message.forwardedFromName,
                    10,
                    color = Color(0xFF9BC7AC),
                    bold = true,
                    maxLines = 1,
                    translate = false
                )

                Spacer(Modifier.height(4.dp))
            }

            // پاسخ به یک پیام: نقل‌قول
            if (message.replyTo != null && !message.isDeleted) {
                val quoteTarget = message.replyTo
                Row(
                    Modifier
                        .padding(bottom = 6.dp)
                        .background(Color.Black.copy(alpha = 0.18f), RoundedCornerShape(8.dp))
                        .combinedClickable(
                            onClick = { onReplyClick(quoteTarget) },
                            onLongClick = onLongPress
                        )
                        .height(IntrinsicSize.Min)
                ) {
                    Box(
                        Modifier
                            .width(3.dp)
                            .fillMaxHeight()
                            .background(Color(0xFF8BC7A8), RoundedCornerShape(2.dp))
                    )

                    Column(Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                        if (message.replySenderName != null) {
                            VText(
                                LocalContactNames.resolve(message.replySenderId, message.replySenderName),
                                10,
                                color = Color(0xFF8BC7A8),
                                bold = true,
                                maxLines = 1,
                                translate = false
                            )
                            VText(
                                messageSnippet(
                                    message.replyType ?: "text",
                                    message.replyContent ?: "",
                                    message.replyDeleted
                                ),
                                11,
                                color = Color.White.copy(alpha = 0.8f),
                                maxLines = 2,
                                translate = false
                            )
                        } else {
                            VText(
                                "پیام اصلی در دسترس نیست",
                                11,
                                color = Muted,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            val attachmentUrl = resolveAttachmentUrl(message.fileUrl)
            val attachmentCaption = attachmentCaption(message)

            when {
                !message.isDeleted &&
                    message.messageType == "image" &&
                    attachmentUrl != null -> {
                    ChatImage(attachmentUrl, mine)

                    if (attachmentCaption.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        VText(
                            attachmentCaption,
                            chatTextSize(14),
                            modifier = Modifier.widthIn(max = 240.dp),
                            color = Color.White, translate = false
)
                    }
                }

                !message.isDeleted &&
                    message.messageType == "file" &&
                    attachmentUrl != null -> {
                    ChatFileRow(
                        message.id,
                        attachmentDisplayName(message),
                        attachmentUrl
                    )

                    if (attachmentCaption.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        VText(
                            attachmentCaption,
                            chatTextSize(14),
                            modifier = Modifier.widthIn(max = 240.dp),
                            color = Color.White, translate = false
)
                    }
                }

                !message.isDeleted &&
                    message.messageType == "voice" &&
                    attachmentUrl != null -> {
                    VoiceBubble(
                        message.id,
                        attachmentDisplayName(message),
                        attachmentUrl,
                        mine
                    )
                }

                !message.isDeleted &&
                    message.messageType == "video" &&
                    attachmentUrl != null -> {
                    VideoBubble(attachmentDisplayName(message), attachmentUrl)

                    if (attachmentCaption.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        VText(
                            attachmentCaption,
                            chatTextSize(14),
                            modifier = Modifier.widthIn(max = 240.dp),
                            color = Color.White,
                            translate = false
                        )
                    }
                }

                else -> {
                    val shownText = when {
                        message.isDeleted ->
                            localizedText("این پیام حذف شده است")

                        message.messageType == "voice" ->
                            localizedText("🎤 پیام صوتی")

                        message.messageType == "video" ->
                            localizedText("🎬 ویدیو")

                        message.messageType == "image" ->
                            localizedText("📷 تصویر")

                        message.messageType == "file" ->
                            localizedText("📎 فایل")

                        else ->
                            message.content
                    }

                    val hasLinks = !message.isDeleted &&
                        message.messageType != "image" &&
                        message.messageType != "file" &&
                        message.messageType != "voice" &&
                        message.messageType != "video" &&
                        hasMessageLinks(shownText)

                    // پیام انگلیسی: متن و بلوک متن به لبه‌ی چپ می‌چسبد (در چیدمان فارسی)
                    val ltrText = !message.isDeleted && isLtrText(shownText)
                    val rtlUi = LocalLayoutDirection.current == LayoutDirection.Rtl
                    val bodyModifier = if (ltrText && rtlUi) Modifier.align(Alignment.End) else Modifier

                    if (hasLinks) {
                        androidx.compose.material3.Text(
                            text = buildLinkedMessage(shownText, onMention, onInvite),
                            modifier = bodyModifier,
                            color = Color.White,
                            fontSize = chatTextSize(14).sp,
                            textAlign = if (ltrText) androidx.compose.ui.text.style.TextAlign.Left else androidx.compose.ui.text.style.TextAlign.Unspecified,
                            style = if (ltrText) {
                                androidx.compose.material3.LocalTextStyle.current.copy(
                                    textDirection = androidx.compose.ui.text.style.TextDirection.Ltr
                                )
                            } else {
                                androidx.compose.material3.LocalTextStyle.current
                            }
                        )
                    } else {
                        VText(
                            shownText,
                            chatTextSize(14),
                            modifier = bodyModifier,
                            color = Color.White,
                            translate = false,
                            forceLtr = ltrText
                        )
                    }
                }
            }

            Spacer(Modifier.height(5.dp))

            Row(
                modifier = Modifier.align(Alignment.End),
                horizontalArrangement = Arrangement.End
            ) {
                if (message.isEdited && !message.isDeleted) {
                    VText(
                        "ویرایش‌شده · ",
                        9,
                        color = Color.White.copy(alpha = .7f)
                    )
                }

                VText(
                    formatTime(message.createdAt),
                    9,
                    color = Color.White.copy(alpha = .7f)
                )

                if (mine && message.receiptStatus != "none") {
                    Spacer(Modifier.width(4.dp))
                    VIcon(
                        if (message.receiptStatus == "read") VI.DoubleCheck else VI.Check,
                        14.dp,
                        if (message.receiptStatus == "read") Color(0xFF8FE3B8) else Color.White.copy(alpha = .75f),
                        2.4f
                    )
                }
            }
        }
      }
    }
}

@Composable
private fun ContactsScreen(
    token: String,
    onNewChat: () -> Unit,
    onOpenProfile: (String) -> Unit,
    onStartChat: (Int) -> Unit,
    onGroupCreated: (Int) -> Unit,
    onOpenUsername: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cacheReady = ContactsCache.has(token)
    var contacts by remember(token) {
        mutableStateOf(if (cacheReady) ContactsCache.contacts else emptyList<DeviceContact>())
    }
    var matchedUsers by remember(token) {
        mutableStateOf<Map<String, ApiClient.SearchUser>>(if (cacheReady) ContactsCache.matched else emptyMap())
    }
    var query by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var syncing by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var permissionDenied by remember { mutableStateOf(false) }
    val selectedUserIds = remember { mutableStateListOf<Int>() }
    var showGroupDialog by remember { mutableStateOf(false) }
    var groupTitle by remember { mutableStateOf("") }
    var creatingGroup by remember { mutableStateOf(false) }
    val contactsListState = rememberLazyListState()

    fun syncContacts(force: Boolean = true) {
        if (syncing || token.isBlank()) return
        if (!force && ContactsCache.isFresh(token)) return
        syncing = true
        // اگر لیست آماده است فقط در پس‌زمینه به‌روز می‌شود (بدون چرخنده و بدون پرش)
        loading = contacts.isEmpty()
        error = ""

        scope.launch {
            val localContacts = withContext(Dispatchers.IO) {
                readDeviceContacts(context)
            }

            if (localContacts != contacts) contacts = localContacts

            val matchablePhones = localContacts.mapNotNull { it.normalizedPhone }.distinct()

            if (matchablePhones.isEmpty()) {
                matchedUsers = emptyMap()
                ContactsCache.store(token, localContacts, emptyMap())
                LocalContactNames.update(context, emptyMap())
                syncing = false
                loading = false
                error = ""
                return@launch
            }

            ApiClient.matchContacts(
                token,
                matchablePhones
            ) { result ->
                syncing = false
                loading = false

                result.onSuccess { users ->
                    val localNamesByPhone = localContacts.mapNotNull { contact ->
                        contact.normalizedPhone?.let { it to contact.name }
                    }.toMap()

                    val namesByUserId = users.mapNotNull { user ->
                        val normalized = user.matchedPhone
                            ?.let { normalizePhoneForMatching(it) }
                        val localName = normalized?.let { localNamesByPhone[it] }
                        if (localName.isNullOrBlank()) null else user.id to localName
                    }.toMap()

                    LocalContactNames.update(context, namesByUserId)

                    val newMatched = users.mapNotNull { user ->
                        user.matchedPhone
                            ?.let { normalizePhoneForMatching(it) }
                            ?.let { normalized -> normalized to user }
                    }.toMap()

                    if (newMatched != matchedUsers) matchedUsers = newMatched
                    ContactsCache.store(token, localContacts, newMatched)
                }

                result.onFailure {
                    error = it.message ?: "همگام‌سازی مخاطبین ناموفق بود"
                }
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionDenied = !granted
        if (granted) syncContacts()
    }

    LaunchedEffect(token) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            syncContacts(force = false)
        } else {
            permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
        }
    }

    // فقط وقتی جست‌وجو عوض می‌شود لیست از بالا شروع شود (نه با هر به‌روزرسانی پس‌زمینه)
    LaunchedEffect(query) {
        contactsListState.scrollToItem(0)
    }

    // فیلتر و مرتب‌سازی فقط وقتی ورودی‌ها عوض شوند محاسبه می‌شود
    val filteredContacts = remember(contacts, query) {
        contacts.filter { contact ->
            query.isBlank() ||
                contact.name.contains(query, ignoreCase = true) ||
                contact.phone.contains(query, ignoreCase = true) ||
                (contact.normalizedPhone?.contains(query, ignoreCase = true) == true)
        }
    }

    val orderedContacts = remember(filteredContacts, matchedUsers) {
        filteredContacts.sortedBy { contact ->
            if (contact.normalizedPhone?.let { matchedUsers.containsKey(it) } == true) 0 else 1
        }
    }

    if (showGroupDialog) {
        Dialog(
            onDismissRequest = {
                if (!creatingGroup) showGroupDialog = false
            }
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = SurfaceDark
            ) {
                Column(Modifier.padding(18.dp)) {
                    VText("نام گروه", 17, bold = true)
                    Spacer(Modifier.height(13.dp))
                    VInput(
                        groupTitle,
                        { groupTitle = it },
                        "نام گروه را وارد کن"
                    )
                    Spacer(Modifier.height(15.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            enabled = !creatingGroup,
                            onClick = { showGroupDialog = false }
                        ) {
                            Text("انصراف", color = Muted)
                        }
                        TextButton(
                            enabled = !creatingGroup && groupTitle.isNotBlank(),
                            onClick = {
                                if (creatingGroup || groupTitle.isBlank()) return@TextButton
                                creatingGroup = true
                                error = ""
                                ApiClient.createGroupByIds(
                                    token,
                                    groupTitle.trim(),
                                    selectedUserIds.distinct()
                                ) { result ->
                                    creatingGroup = false
                                    result.onSuccess { chatId ->
                                        showGroupDialog = false
                                        groupTitle = ""
                                        selectedUserIds.clear()
                                        onGroupCreated(chatId)
                                    }
                                    result.onFailure {
                                        error = it.message ?: "ساخت گروه ناموفق بود"
                                    }
                                }
                            }
                        ) {
                            Text(
                                if (creatingGroup) "در حال ساخت..." else "ساخت گروه",
                                color = Accent
                            )
                        }
                    }
                }
            }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
            .padding(top = 18.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                VText("مخاطبین", 25, bold = true)
                Spacer(Modifier.height(5.dp))
                VText("تمام مخاطبین گوشی و اعضای VYRO", 12, color = Muted)
            }
            TextButton(
                enabled = !syncing,
                onClick = {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.READ_CONTACTS
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) syncContacts()
                    else permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                }
            ) {
                Text("همگام‌سازی", color = Accent)
            }
        }

        Spacer(Modifier.height(14.dp))
        VInput(query, { query = it }, "جست‌وجوی نام، شماره یا @نام‌کاربری")

        val usernameQuery = query.trim()
        if (usernameQuery.startsWith("@") && usernameQuery.length > 1) {
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .vCard(17.dp)
                    .clickable { onOpenUsername(usernameQuery) }
                    .padding(13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                VText(
                    if (activeLanguage == "en") "Find $usernameQuery"
                    else "پیدا کردن $usernameQuery",
                    13,
                    color = Accent,
                    bold = true,
                    translate = false
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        if (selectedUserIds.isNotEmpty()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .vCard(17.dp)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                VText("${selectedUserIds.size} عضو انتخاب‌شده", 12, color = Muted)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { selectedUserIds.clear() }) {
                    Text("پاک‌کردن انتخاب", color = Muted)
                }
                TextButton(onClick = { showGroupDialog = true }) {
                    Text("ساخت گروه", color = Accent)
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        if (permissionDenied) {
            Box(
                Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    VText("برای نمایش دفترچه تلفن، دسترسی مخاطبین لازم است.", 13, color = Muted)
                    Spacer(Modifier.height(12.dp))
                    VButton("دادن دسترسی", Modifier.fillMaxWidth()) {
                        permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                    }
                }
            }
        } else if (loading && contacts.isEmpty()) {
            Box(
                Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Accent)
            }
        } else if (contacts.isEmpty()) {
            Box(
                Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                VText(error.ifBlank { "مخاطبی در دفترچه تلفن پیدا نشد." }, 12, color = Muted)
            }
        } else if (filteredContacts.isEmpty()) {
            Box(
                Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                VText("نتیجه‌ای پیدا نشد", 13, color = Muted)
            }
        } else {
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth(),
                state = contactsListState,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                itemsIndexed(
                    orderedContacts,
                    key = { _, contact -> contact.normalizedPhone ?: contact.phone }
                ) { index, contact ->
                    val user = contact.normalizedPhone?.let { matchedUsers[it] }
                    val isSelected = user != null && selectedUserIds.contains(user.id)
                    val isMember = user != null
                    val previousIsMember = if (index > 0) {
                        orderedContacts[index - 1].normalizedPhone?.let { matchedUsers.containsKey(it) } == true
                    } else null
                    Column {
                        if (index == 0 || previousIsMember != isMember) {
                            VText(
                                if (isMember) "اعضای VYRO" else "دعوت به VYRO",
                                13,
                                color = if (isMember) Color(0xFF8BC7A8) else Muted,
                                bold = true
                            )
                            Spacer(Modifier.height(3.dp))
                        }
                        Row(
                        Modifier
                            .fillMaxWidth()
                            .vCard(18.dp)
                            .then(
                                if (user != null) {
                                    Modifier.clickable { onOpenProfile(user.id.toString()) }
                                } else {
                                    Modifier
                                }
                            )
                            .padding(horizontal = 11.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (user != null) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = { checked ->
                                    if (checked && !selectedUserIds.contains(user.id)) {
                                        selectedUserIds.add(user.id)
                                    } else if (!checked) {
                                        selectedUserIds.remove(user.id)
                                    }
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = Accent,
                                    uncheckedColor = Muted
                                )
                            )
                        } else {
                            Spacer(Modifier.width(8.dp))
                        }

                        ProfileAvatar(
                            avatarUrl = user?.avatarUrl,
                            fallback = contact.name.take(1),
                            size = 44
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            VText(contact.name, 13, bold = true, maxLines = 1, translate = false
)
                            Spacer(Modifier.height(3.dp))
                            VText(
                                if (user != null) {
                                    user.matchedPhone?.takeIf { it.isNotBlank() } ?: "عضو VYRO"
                                } else {
                                    contact.phone
                                },
                                10,
                                color = if (user != null) Color(0xFF8BC7A8) else Muted,
                                maxLines = 1
                            )
                        }

                        if (user != null) {
                            TextButton(
                                onClick = { onStartChat(user.id) }
                            ) {
                                Text("گفتگو", color = Accent)
                            }
                        } else {
                            TextButton(
                                onClick = {
                                    val body = if (activeLanguage == "en") {
                                        "Hi! I'm using VYRO Chat. Join me for easier communication.\nOfficial VYRO Chat download link: (coming soon)"
                                    } else {
                                        "سلام! من از VYRO Chat استفاده می‌کنم. برای ارتباط راحت‌تر می‌تونی به ما بپیوندی.\nلینک دانلود رسمی VYRO Chat: (به‌زودی)"
                                    }
                                    val smsIntent = Intent(Intent.ACTION_SENDTO).apply {
                                        data = Uri.parse("smsto:${contact.phone}")
                                        putExtra("sms_body", body)
                                    }
                                    try {
                                        context.startActivity(smsIntent)
                                    } catch (_: Exception) {
                                        Toast.makeText(
                                            context,
                                            localizedText("برنامه پیامک در دسترس نیست."),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            ) {
                                Text("دعوت", color = Accent)
                            }
                        }
                    }
                    }
                }
            }
        }

        if (error.isNotBlank() && contacts.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            VText(error, 10, color = ErrorColor)
        }
    }
}

@Composable
private fun PublicUserProfileScreen(
    token: String,
    userId: String,
    onBack: () -> Unit,
    onStartChat: (String) -> Unit
) {
    var profile by remember(userId) { mutableStateOf<ApiClient.PublicUserProfile?>(null) }
    var blocked by remember(userId) { mutableStateOf(false) }
    var blockBusy by remember(userId) { mutableStateOf(false) }
    var blockError by remember(userId) { mutableStateOf("") }
    var showBlockConfirm by remember(userId) { mutableStateOf(false) }
    var loading by remember(userId) { mutableStateOf(true) }
    var error by remember(userId) { mutableStateOf("") }

    LaunchedEffect(userId, token) {
        loading = true
        error = ""
        ApiClient.getPublicProfile(token, userId.toIntOrNull() ?: 0) { result ->
            loading = false
            result.onSuccess {
                profile = it
                blocked = it.isBlockedByMe
            }
            result.onFailure { error = it.message ?: "دریافت پروفایل ناموفق بود" }
        }
    }

    Column(
        Modifier.fillMaxSize().padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Header("پروفایل عمومی", onBack)
        Spacer(Modifier.height(28.dp))
        when {
            loading -> CircularProgressIndicator(color = Accent)
            error.isNotBlank() -> VText(error, 12, color = ErrorColor)
            profile != null -> {
                val item = profile!!
                val profileDisplayName = LocalContactNames.resolve(item.id, item.displayName)
                ProfileAvatar(item.avatarUrl, profileDisplayName.take(1), 112)
                Spacer(Modifier.height(15.dp))
                VText(profileDisplayName, 21, bold = true, translate = false
)
                Spacer(Modifier.height(24.dp))
                if (!item.publicUsername.isNullOrBlank()) {
                    ProfileInfoRow("نام کاربری", "@${item.publicUsername}")
                    Spacer(Modifier.height(10.dp))
                }
                if (!item.phone.isNullOrBlank()) {
                    ProfileInfoRow("شماره تلفن", item.phone!!)
                    Spacer(Modifier.height(10.dp))
                }
                if (!item.bio.isNullOrBlank()) {
                    ProfileInfoRow("درباره من", item.bio!!)
                }
                Spacer(Modifier.weight(1f))
                if (blocked) {
                    VText("این کاربر را مسدود کرده‌ای", 12, color = Muted)
                    Spacer(Modifier.height(8.dp))
                }
                VButton("شروع گفتگو با این کاربر", Modifier.fillMaxWidth()) {
                    onStartChat(userId)
                }
                if (blockError.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    VText(blockError, 11, color = ErrorColor)
                }
                TextButton(
                    enabled = !blockBusy,
                    onClick = {
                        blockError = ""
                        if (blocked) {
                            blockBusy = true
                            ApiClient.unblockUser(token, item.id) { r ->
                                blockBusy = false
                                r.onSuccess { blocked = false }
                                r.onFailure {
                                    blockError = it.message ?: "رفع مسدودی ناموفق بود"
                                }
                            }
                        } else {
                            showBlockConfirm = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (blocked) "رفع مسدودی" else "مسدود کردن کاربر",
                        color = if (blocked) Accent else ErrorColor
                    )
                }

                if (showBlockConfirm) {
                    AlertDialog(
                        onDismissRequest = { if (!blockBusy) showBlockConfirm = false },
                        containerColor = SurfaceDark,
            shape = RoundedCornerShape(24.dp),
                        title = { Text("مسدود کردن کاربر", color = Color.White) },
                        text = {
                            Text(
                                "این کاربر دیگه نمی‌تونه به تو پیام بده و تو هم نمی‌تونی به اون پیام بدی. هر وقت خواستی از همین صفحه رفع مسدودی می‌کنی.",
                                color = Muted
                            )
                        },
                        confirmButton = {
                            TextButton(
                                enabled = !blockBusy,
                                onClick = {
                                    blockBusy = true
                                    ApiClient.blockUser(token, item.id) { r ->
                                        blockBusy = false
                                        showBlockConfirm = false
                                        r.onSuccess { blocked = true }
                                        r.onFailure {
                                            blockError = it.message ?: "مسدود کردن کاربر ناموفق بود"
                                        }
                                    }
                                }
                            ) {
                                Text(
                                    if (blockBusy) "در حال انجام..." else "مسدود کن",
                                    color = ErrorColor
                                )
                            }
                        },
                        dismissButton = {
                            TextButton(
                                enabled = !blockBusy,
                                onClick = { showBlockConfirm = false }
                            ) {
                                Text("انصراف", color = Muted)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun GroupInputField(
    value: String,
    onChange: (String) -> Unit,
    hint: String,
    singleLine: Boolean = true
) {
    BasicTextField(
        cursorBrush = SolidColor(Color.White),
        value = value,
        onValueChange = onChange,
        singleLine = singleLine,
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceLight, RoundedCornerShape(12.dp))
            .padding(13.dp),
        textStyle = TextStyle(
                            textDirection = androidx.compose.ui.text.style.TextDirection.ContentOrRtl,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Start,
            color = Color.White,
            fontSize = 14.sp,
            lineHeight = 22.sp,
            fontFamily = YekanFontFamily
        ),
        decorationBox = { inner ->
            Box(Modifier.fillMaxWidth(), contentAlignment = fieldAlign(value)) {
                if (value.isEmpty()) {
                    Text(
                        localizedText(hint),
                        color = Muted,
                        fontSize = 13.sp
                    )
                }
                inner()
            }
        }
    )
}

@Composable
private fun GroupInfoScreen(
    token: String,
    chat: ApiClient.ChatInfo,
    myUserId: Int,
    onBack: () -> Unit,
    onLeft: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var group by remember(chat.id) { mutableStateOf<ApiClient.GroupInfo?>(null) }
    var loading by remember(chat.id) { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    var showEdit by remember { mutableStateOf(false) }
    var editTitle by remember { mutableStateOf("") }
    var editDescription by remember { mutableStateOf("") }
    var showAdd by remember { mutableStateOf(false) }
    var showInvite by remember { mutableStateOf(false) }
    var selectedMember by remember { mutableStateOf<ApiClient.GroupMember?>(null) }
    var showLeave by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }

    fun load() {
        ApiClient.getGroup(token, chat.id) { result ->
            loading = false
            result.onSuccess {
                group = it
                error = ""
            }
            result.onFailure {
                error = it.message ?: "دریافت اطلاعات گروه ناموفق بود"
            }
        }
    }

    fun manage(
        action: String,
        fields: Map<String, Any> = emptyMap(),
        onDone: () -> Unit = {}
    ) {
        if (busy) return
        busy = true
        error = ""
        ApiClient.manageGroup(token, chat.id, action, fields) { result ->
            busy = false
            result.onSuccess { onDone() }
            result.onFailure {
                error = it.message ?: "عملیات ناموفق بود"
            }
        }
    }

    LaunchedEffect(chat.id) { load() }

    val groupInfoCropLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { cropResult ->
        val uri = if (cropResult.resultCode == Activity.RESULT_OK) {
            cropResult.data?.let(UCrop::getOutput)
        } else null
        if (uri != null && !busy) {
            scope.launch {
                try {
                    val imageData = withContext(Dispatchers.IO) {
                        val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
                        val bytes = context.contentResolver.openInputStream(uri)
                            ?.use { it.readBytes() }
                            ?: throw Exception("خواندن تصویر ناموفق بود")
                        mime to bytes
                    }

                    if (imageData.second.size > 5 * 1024 * 1024) {
                        error = "حجم تصویر نباید بیشتر از ۵ مگابایت باشد."
                        return@launch
                    }

                    val mimeType = imageData.first.lowercase()
                    val extension = when (mimeType) {
                        "image/png" -> "png"
                        "image/webp" -> "webp"
                        "image/jpeg", "image/jpg" -> "jpg"
                        else -> {
                            error = "فرمت تصویر باید JPG، PNG یا WebP باشد."
                            return@launch
                        }
                    }

                    busy = true
                    error = ""
                    ApiClient.uploadGroupAvatar(
                        token,
                        chat.id,
                        "group_avatar.$extension",
                        mimeType,
                        imageData.second
                    ) { result ->
                        busy = false
                        result.onSuccess { load() }
                        result.onFailure {
                            error = it.message ?: "آپلود عکس گروه ناموفق بود"
                        }
                    }
                } catch (e: Exception) {
                    error = e.message ?: "خواندن تصویر ناموفق بود"
                }
            }
        }
    }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { sourceUri: Uri? ->
        if (sourceUri != null && !busy) {
            groupInfoCropLauncher.launch(createSquareCropIntent(context, sourceUri))
        }
    }

    val info = group
    val isOwner = info?.myRole == "owner"
    val canManage = isOwner || info?.myRole == "admin"

    Column(
        Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        Header("اطلاعات گروه", onBack)
        Spacer(Modifier.height(12.dp))

        when {
            loading -> {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Accent)
                }
            }

            info == null -> {
                VText(error.ifBlank { "اطلاعات گروه در دسترس نیست" }, 12, color = ErrorColor)
                Spacer(Modifier.height(14.dp))
                VButton("تلاش دوباره", Modifier.fillMaxWidth()) {
                    loading = true
                    load()
                }
            }

            else -> {
                LazyColumn(Modifier.fillMaxSize()) {
                    item {
                        Column(
                            Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                ProfileAvatar(
                                    avatarUrl = info.avatarUrl,
                                    fallback = info.title.take(1),
                                    size = 104
                                )

                                if (canManage) {
                                    Box(
                                        Modifier
                                            .size(34.dp)
                                            .background(Accent, CircleShape)
                                            .clickable { if (!busy) avatarPicker.launch("image/*") },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        VText(if (busy) "..." else "＋", 21, bold = true)
                                    }
                                }
                            }

                            if (canManage) {
                                Spacer(Modifier.height(9.dp))
                                VText(
                                    if (busy) "در حال آپلود تصویر..." else "برای تغییر عکس پروفایل لمس کن",
                                    11,
                                    color = Muted
                                )
                            }

                            Spacer(Modifier.height(12.dp))
                            VText(info.title, 21, bold = true, translate = false
)
                            Spacer(Modifier.height(4.dp))
                            VText(
                                if (activeLanguage == "en") "${info.members.size} members"
                                else "${info.members.size} عضو",
                                11,
                                color = Muted
                            )
                            Spacer(Modifier.height(18.dp))
                        }

                        if (!info.description.isNullOrBlank()) {
                            ProfileInfoRow("توضیحات", info.description)
                        }

                        if (error.isNotBlank()) {
                            VText(error, 11, color = ErrorColor)
                            Spacer(Modifier.height(8.dp))
                        }

                        if (canManage) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                VButton("ویرایش اطلاعات", Modifier.weight(1f)) {
                                    editTitle = info.title
                                    editDescription = info.description ?: ""
                                    showEdit = true
                                }
                                VButton("افزودن عضو", Modifier.weight(1f)) {
                                    error = ""
                                    showAdd = true
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            VButton("لینک دعوت گروه", Modifier.fillMaxWidth()) {
                                showInvite = true
                            }
                            Spacer(Modifier.height(16.dp))
                        }

                        VText("اعضا", 14, bold = true)
                        Spacer(Modifier.height(8.dp))
                    }

                    items(info.members) { member ->
                        val tappable = canManage &&
                            member.id != myUserId &&
                            member.role != "owner" &&
                            (isOwner || member.role == "member")

                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .vCard(18.dp)
                                .clickable(enabled = tappable) {
                                    error = ""
                                    selectedMember = member
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProfileAvatar(
                                avatarUrl = member.avatarUrl,
                                fallback = member.displayName.take(1),
                                size = 40
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                VText(
                                    LocalContactNames.resolve(member.id, member.displayName) + if (member.id == myUserId) localizedText(" (شما)") else "",
                                    14,
                                    bold = true,
                                    maxLines = 1, translate = false
)
                            }
                            when (member.role) {
                                "owner" -> VText("مالک", 11, color = Accent)
                                "admin" -> VText("مدیر", 11, color = Accent)
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(14.dp))
                        TextButton(
                            onClick = { showLeave = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(localizedText("خروج از گروه"), color = ErrorColor)
                        }
                        if (isOwner) {
                            TextButton(
                                onClick = { showDelete = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(localizedText("حذف گروه"), color = ErrorColor)
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                    }
                }
            }
        }
    }

    // ---------- ویرایش نام و توضیحات ----------
    if (showEdit) {
        Dialog(onDismissRequest = { if (!busy) showEdit = false }) {
            Surface(
                modifier = Modifier.fillMaxWidth().widthIn(max = 290.dp),
                shape = RoundedCornerShape(22.dp),
                color = SurfaceDark
            ) {
                Column(Modifier.padding(18.dp)) {
                    VText("ویرایش اطلاعات گروه", 16, bold = true)
                    Spacer(Modifier.height(15.dp))
                    GroupInputField(editTitle, { editTitle = it }, "نام گروه")
                    Spacer(Modifier.height(10.dp))
                    GroupInputField(editDescription, { editDescription = it }, "توضیحات (اختیاری)", false)
                    Spacer(Modifier.height(16.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(enabled = !busy, onClick = { showEdit = false }) {
                            Text(localizedText("انصراف"), color = Muted)
                        }
                        TextButton(
                            enabled = !busy && editTitle.trim().isNotEmpty(),
                            onClick = {
                                manage(
                                    "update_info",
                                    mapOf(
                                        "title" to editTitle.trim(),
                                        "description" to editDescription.trim()
                                    )
                                ) {
                                    showEdit = false
                                    load()
                                }
                            }
                        ) {
                            Text(localizedText("ذخیره"), color = Accent)
                        }
                    }
                }
            }
        }
    }

    // ---------- افزودن عضو از مخاطبین (یا با @نام‌کاربری) ----------
    if (showAdd) {
        val picked = remember { mutableStateListOf<Int>() }

        Dialog(
            onDismissRequest = { if (!busy) showAdd = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Background
            ) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(18.dp)
                ) {
                    Header("افزودن عضو", onBack = { if (!busy) showAdd = false })
                    Spacer(Modifier.height(14.dp))

                    ContactPickerList(
                        token = token,
                        excludeUserIds = info?.members?.map { it.id }?.toSet() ?: emptySet(),
                        selectedIds = picked,
                        modifier = Modifier.weight(1f)
                    )

                    if (error.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        VText(error, 12, color = ErrorColor)
                    }

                    Spacer(Modifier.height(10.dp))

                    VButton(
                        if (busy) {
                            "در حال انجام..."
                        } else if (picked.isEmpty()) {
                            "افزودن"
                        } else if (activeLanguage == "en") {
                            "Add (${picked.size})"
                        } else {
                            "افزودن (${picked.size})"
                        },
                        Modifier.fillMaxWidth()
                    ) {
                        if (busy) return@VButton
                        if (picked.isEmpty()) {
                            error = "حداقل یک نفر را انتخاب کن."
                        } else {
                            val addedIds = picked.toList()

                            manage(
                                "add_members",
                                mapOf("member_ids" to addedIds)
                            ) {
                                // پیام سیستمی: «… را به گروه اضافه کرد»
                                showAdd = false
                                load()
                            }
                        }
                    }
                }
            }
        }
    }

    // ---------- لینک دعوت گروه ----------
    if (showInvite) {
        InviteLinkDialog(
            token = token,
            chatId = chat.id,
            groupTitle = info?.title ?: chat.title,
            onDismiss = { showInvite = false }
        )
    }

    // ---------- عملیات روی یک عضو ----------
    val member = selectedMember
    if (member != null) {
        Dialog(onDismissRequest = { if (!busy) selectedMember = null }) {
            Surface(
                modifier = Modifier.fillMaxWidth().widthIn(max = 290.dp),
                shape = RoundedCornerShape(22.dp),
                color = SurfaceDark
            ) {
                Column(Modifier.padding(18.dp)) {
                    VText(LocalContactNames.resolve(member.id, member.displayName), 16, bold = true, maxLines = 1, translate = false
)
                    Spacer(Modifier.height(8.dp))

                    if (isOwner && member.role == "member") {
                        TextButton(
                            enabled = !busy,
                            onClick = {
                                manage("set_admin", mapOf("user_id" to member.id)) {
                                    selectedMember = null
                                    load()
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(localizedText("ارتقا به مدیر"), color = Color.White)
                        }
                    }

                    if (isOwner && member.role == "admin") {
                        TextButton(
                            enabled = !busy,
                            onClick = {
                                manage("remove_admin", mapOf("user_id" to member.id)) {
                                    selectedMember = null
                                    load()
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(localizedText("عزل از مدیری"), color = Color.White)
                        }
                    }

                    TextButton(
                        enabled = !busy,
                        onClick = {
                            manage("remove_member", mapOf("user_id" to member.id)) {
                                selectedMember = null
                                load()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(localizedText("حذف از گروه"), color = ErrorColor)
                    }

                    if (error.isNotBlank()) {
                        VText(error, 11, color = ErrorColor)
                    }

                    TextButton(
                        onClick = { selectedMember = null },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(localizedText("بستن"), color = Muted)
                    }
                }
            }
        }
    }

    // ---------- خروج از گروه ----------
    if (showLeave) {
        Dialog(onDismissRequest = { if (!busy) showLeave = false }) {
            Surface(
                modifier = Modifier.fillMaxWidth().widthIn(max = 290.dp),
                shape = RoundedCornerShape(22.dp),
                color = SurfaceDark
            ) {
                Column(Modifier.padding(18.dp)) {
                    VText("خروج از گروه", 16, bold = true)
                    Spacer(Modifier.height(10.dp))
                    VText("مطمئنی می‌خوای از این گروه خارج بشی؟", 13, color = Muted)
                    Spacer(Modifier.height(16.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(enabled = !busy, onClick = { showLeave = false }) {
                            Text(localizedText("انصراف"), color = Muted)
                        }
                        TextButton(
                            enabled = !busy,
                            onClick = {
                                if (!busy) {
                                    busy = true
                                    error = ""

                                    leaveGroupWithNotice(token, chat.id) { result ->
                                        busy = false
                                        result.onSuccess { onLeft() }
                                        result.onFailure {
                                            error = it.message ?: "عملیات ناموفق بود"
                                        }
                                    }
                                }
                            }
                        ) {
                            Text(localizedText("خروج"), color = ErrorColor)
                        }
                    }
                }
            }
        }
    }

    // ---------- حذف گروه (فقط مالک) ----------
    if (showDelete) {
        Dialog(onDismissRequest = { if (!busy) showDelete = false }) {
            Surface(
                modifier = Modifier.fillMaxWidth().widthIn(max = 290.dp),
                shape = RoundedCornerShape(22.dp),
                color = SurfaceDark
            ) {
                Column(Modifier.padding(18.dp)) {
                    VText("حذف گروه", 16, bold = true)
                    Spacer(Modifier.height(10.dp))
                    VText("گروه برای همه‌ی اعضا حذف می‌شه و برنمی‌گرده. مطمئنی؟", 13, color = Muted)
                    Spacer(Modifier.height(16.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(enabled = !busy, onClick = { showDelete = false }) {
                            Text(localizedText("انصراف"), color = Muted)
                        }
                        TextButton(
                            enabled = !busy,
                            onClick = { manage("delete") { onLeft() } }
                        ) {
                            Text(localizedText("حذف"), color = ErrorColor)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsNavigation(
    settingsPage: String,
    onOpen: (String) -> Unit,
    onBack: () -> Unit,
    displayName: String,
    username: String,
    userId: Int,
    token: String,
    language: String,
    onLanguageChange: (String) -> Unit,
    onProfileUpdated: (ApiClient.UserProfile) -> Unit,
    onLogout: () -> Unit
) {
    when (settingsPage) {
        "اصلی" -> SettingsScreen(
            onOpen = onOpen
        )

        "حساب کاربری" -> AccountScreen(
            token = token,
            displayName = displayName,
            username = username,
            onProfileUpdated = onProfileUpdated,
            onBack = onBack,
            onLogout = onLogout
        )

        "حریم خصوصی و امنیت" -> SyncedSettingsScreen(
            token = token,
            title = "حریم خصوصی و امنیت",
            onBack = onBack,
            privacyMode = true
        )

        "گفتگوها" -> ChatSettingsScreen(onBack = onBack, token = token)

        "زبان" -> LanguageSettingsScreen(
            language = language,
            onLanguageChange = onLanguageChange,
            onBack = onBack
        )

        "درباره وایرو" -> InformationSettingsScreen(
            title = "درباره VYRO",
            description = "VYRO Chat",
            details = listOf(
                "ارتباط ساده، سریع و امن",
                "محصولی از مجموعه VYRO"
            ),
            onBack = onBack
        )

        else -> SettingsScreen(
            onOpen = onOpen
        )
    }
}

// ---------- تنظیمات گفتگو ----------

@Composable
private fun SettingsSectionTitle(title: String) {
    Spacer(Modifier.height(20.dp))
    VText(title, 12, color = Color(0xFF8BC7A8), bold = true, modifier = Modifier.padding(horizontal = 6.dp))
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun ChatSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .vCard(18.dp)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            VText(title, 13, bold = true)

            if (description.isNotBlank()) {
                Spacer(Modifier.height(3.dp))
                VText(description, 11, color = Muted)
            }
        }

        Spacer(Modifier.width(10.dp))

        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = Accent,
                checkedThumbColor = Color.White,
                checkedBorderColor = Accent,
                uncheckedTrackColor = Color(0xFF1B2B23),
                uncheckedThumbColor = Muted,
                uncheckedBorderColor = Hairline
            )
        )
    }
}

@Composable
private fun SettingsActionRow(
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .vCard(18.dp)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 11.dp)
    ) {
        VText(title, 13, bold = true)
        Spacer(Modifier.height(3.dp))
        VText(description, 11, color = Muted)
    }
}

@Composable
private fun ChatSettingsScreen(onBack: () -> Unit, token: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var notificationsOn by remember { mutableStateOf(PushPrefs.notificationsEnabled(context)) }
    var statusTick by remember { mutableStateOf(0) }

    // وقتی از تنظیمات سیستم برمی‌گردی، وضعیت‌ها تازه می‌شوند
    LaunchedEffect(Unit) {
        while (true) {
            delay(1500)
            statusTick++
        }
    }

    val systemAllowed = remember(statusTick) {
        androidx.core.app.NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    val batteryUnrestricted = remember(statusTick) {
        try {
            (context.getSystemService(Context.POWER_SERVICE) as android.os.PowerManager)
                .isIgnoringBatteryOptimizations(context.packageName)
        } catch (_: Exception) {
            true
        }
    }

    var storageBytes by remember { mutableStateOf(-1L) }
    var clearing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        storageBytes = withContext(Dispatchers.IO) {
            attachmentsDirSize(context)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Header("گفتگوها", onBack)

        SettingsSectionTitle("اعلان‌ها")

        ChatSwitchRow(
            title = "اعلان پیام‌ها",
            description = "اعلان پیام‌های تازه‌ی گفتگوهای شخصی و گروه‌ها. با خاموش‌کردن، هیچ اعلانی نمایش داده نمی‌شود.",
            checked = notificationsOn,
            onChange = {
                notificationsOn = it
                PushManager.setEnabled(context, token, it)
            }
        )

        if (notificationsOn && !systemAllowed) {
            SettingsActionRow(
                title = "اعلان در سیستم بسته است",
                description = "برای دیدن اعلان‌ها، اجازه‌ی اعلان را در تنظیمات گوشی روشن کن."
            ) {
                try {
                    context.startActivity(
                        Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
                    )
                } catch (_: Exception) {
                }
            }
        }

        if (notificationsOn && !batteryUnrestricted) {
            SettingsActionRow(
                title = "بدون محدودیت باتری",
                description = "برای رسیدن مطمئن اعلان‌ها وقتی برنامه بسته است، محدودیت باتری را برای VYRO بردار."
            ) {
                try {
                    context.startActivity(
                        Intent(android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                            .setData(Uri.parse("package:" + context.packageName))
                    )
                } catch (_: Exception) {
                    try {
                        context.startActivity(
                            Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                        )
                    } catch (_: Exception) {
                    }
                }
            }
        }

        if (notificationsOn) {
            VText(
                "وقتی برنامه بسته است، پیام‌های جدید حدوداً هر ۱۵ دقیقه یک‌بار (یا دیرتر، بسته به محدودیت باتری گوشی) بررسی می‌شوند.",
                11,
                color = Muted,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
            )
        }

        SettingsSectionTitle("نمایش")

        Column(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 5.dp)
                .vCard(18.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            VText("اندازه متن پیام‌ها", 13, bold = true)
            Spacer(Modifier.height(10.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                listOf(
                    0.88f to "کوچک",
                    1f to "متوسط",
                    1.15f to "بزرگ",
                    1.3f to "خیلی بزرگ"
                ).forEach { (scale, title) ->
                    val selected = ChatPrefs.textScale == scale

                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) Accent else SurfaceLight)
                            .clickable {
                                ChatPrefs.textScale = scale
                                ChatPrefs.save(context)
                            }
                            .padding(vertical = 10.dp, horizontal = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        VText(title, 11, bold = selected)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Box(
                Modifier
                    .background(Accent.copy(alpha = .35f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp)
            ) {
                VText("این یک پیام نمونه است.", chatTextSize(14))
            }
        }

        SettingsSectionTitle("ارسال پیام")

        ChatSwitchRow(
            title = "ارسال با دکمه Enter",
            description = "دکمه Enter کیبورد پیام را می‌فرستد.",
            checked = ChatPrefs.enterToSend,
            onChange = {
                ChatPrefs.enterToSend = it
                ChatPrefs.save(context)
            }
        )

        ChatSwitchRow(
            title = "اسکرول خودکار به آخرین پیام",
            description = "با رسیدن پیام جدید، گفتگو به پایین می‌رود.",
            checked = ChatPrefs.autoScroll,
            onChange = {
                ChatPrefs.autoScroll = it
                ChatPrefs.save(context)
            }
        )

        SettingsSectionTitle("رسانه")

        ChatSwitchRow(
            title = "دانلود خودکار عکس‌ها",
            description = "اگر خاموش باشد، عکس‌های دریافتی با لمس دانلود می‌شوند.",
            checked = ChatPrefs.autoDownloadImages,
            onChange = {
                ChatPrefs.autoDownloadImages = it
                ChatPrefs.save(context)
            }
        )

        ChatSwitchRow(
            title = "ذخیره عکس‌های دریافتی در گالری",
            description = "عکس‌ها در پوشه VYRO ذخیره می‌شوند (اندروید ۱۰ به بالا).",
            checked = ChatPrefs.saveImagesToGallery,
            onChange = {
                ChatPrefs.saveImagesToGallery = it
                ChatPrefs.save(context)
            }
        )

        SettingsSectionTitle("امنیت")

        ChatSwitchRow(
            title = "تأیید پیش از حذف",
            description = "قبل از حذف پیام، پاک‌کردن تاریخچه و ترک گروه تأیید گرفته می‌شود.",
            checked = ChatPrefs.confirmDestructive,
            onChange = {
                ChatPrefs.confirmDestructive = it
                ChatPrefs.save(context)
            }
        )

        SettingsSectionTitle("حافظه")

        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 5.dp)
                .vCard(18.dp)
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                VText("فایل‌های دانلودشده", 13, bold = true)
                Spacer(Modifier.height(3.dp))
                VText(
                    if (storageBytes < 0) "..." else formatFileSize(storageBytes),
                    11,
                    color = Muted
                )
            }

            TextButton(
                enabled = !clearing && storageBytes != 0L,
                onClick = {
                    clearing = true

                    scope.launch {
                        withContext(Dispatchers.IO) {
                            clearAttachmentsCache(context)
                        }

                        storageBytes = withContext(Dispatchers.IO) {
                            attachmentsDirSize(context)
                        }

                        clearing = false
                    }
                }
            ) {
                Text(localizedText("پاک‌سازی"), color = ErrorColor)
            }
        }
    }
}

@Composable
private fun PrivacyVisibilityRow(
    label: String,
    selected: String,
    onSelect: (String) -> Unit
) {
    val options = listOf(
        "nobody" to "هیچ‌کس",
        "contacts" to "مخاطبین",
        "everyone" to "همه"
    )
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .vCard(18.dp)
            .padding(horizontal = 12.dp, vertical = 11.dp)
    ) {
        VText(label, 13, bold = true)
        Spacer(Modifier.height(9.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            options.forEach { (value, title) ->
                Box(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected == value) Accent else SurfaceLight)
                        .clickable { if (selected != value) onSelect(value) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    VText(
                        title,
                        11,
                        color = Color.White,
                        bold = selected == value
                    )
                }
            }
        }
    }
}

@Composable
private fun SyncedSettingsScreen(
    token: String,
    title: String,
    onBack: () -> Unit,
    privacyMode: Boolean
) {
    val context = LocalContext.current
    var settings by remember { mutableStateOf(ApiClient.UserSettings()) }
    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    fun persist(next: ApiClient.UserSettings) {
        settings = next
        saving = true
        ApiClient.updateUserSettings(token, next) { result ->
            saving = false
            result.onFailure {
                error = "ذخیره آنلاین انجام نشد؛ تغییرات روی این دستگاه باقی ماند."
                context.getSharedPreferences("vyro_settings", Context.MODE_PRIVATE)
                    .edit().putString("pending_settings", JSONObject()
                        .put("online_visibility", next.onlineVisibility)
                        .put("last_seen_visibility", next.lastSeenVisibility)
                        .put("avatar_visibility", next.avatarVisibility)
                        .put("phone_visibility", next.phoneVisibility)
                        .put("bio_visibility", next.bioVisibility)
                        .put("online_visible", next.onlineVisible)
                        .put("last_seen_visible", next.lastSeenVisible)
                        .put("avatar_visible", next.avatarVisible)
                        .put("phone_visible", next.phoneVisible)
                        .put("auto_download_media", next.autoDownloadMedia)
                        .put("save_received_media", next.saveReceivedMedia)
                        .put("confirm_delete_chat", next.confirmDeleteChat)
                        .toString()).apply()
            }
            result.onSuccess {
                error = ""
                context.getSharedPreferences("vyro_settings", Context.MODE_PRIVATE)
                    .edit().remove("pending_settings").apply()
            }
        }
    }

    LaunchedEffect(token) {
        val prefs = context.getSharedPreferences("vyro_settings", Context.MODE_PRIVATE)
        val pending = prefs.getString("pending_settings", null)
        if (!pending.isNullOrBlank()) {
            try {
                val json = JSONObject(pending)
                val queued = ApiClient.UserSettings(
                    onlineVisible = json.optString("online_visibility", if (json.optBoolean("online_visible", true)) "everyone" else "nobody") != "nobody",
                    lastSeenVisible = json.optString("last_seen_visibility", if (json.optBoolean("last_seen_visible", true)) "everyone" else "nobody") != "nobody",
                    avatarVisible = json.optString("avatar_visibility", if (json.optBoolean("avatar_visible", true)) "everyone" else "nobody") != "nobody",
                    phoneVisible = json.optString("phone_visibility", if (json.optBoolean("phone_visible", false)) "everyone" else "nobody") != "nobody",
                    onlineVisibility = json.optString("online_visibility", if (json.optBoolean("online_visible", true)) "everyone" else "nobody"),
                    lastSeenVisibility = json.optString("last_seen_visibility", if (json.optBoolean("last_seen_visible", true)) "everyone" else "nobody"),
                    avatarVisibility = json.optString("avatar_visibility", if (json.optBoolean("avatar_visible", true)) "everyone" else "nobody"),
                    phoneVisibility = json.optString("phone_visibility", if (json.optBoolean("phone_visible", false)) "everyone" else "nobody"),
                    bioVisibility = json.optString("bio_visibility", "everyone"),
                    autoDownloadMedia = json.optBoolean("auto_download_media", true),
                    saveReceivedMedia = json.optBoolean("save_received_media", false),
                    confirmDeleteChat = json.optBoolean("confirm_delete_chat", true)
                )
                ApiClient.updateUserSettings(token, queued) { result ->
                    if (result.isSuccess) prefs.edit().remove("pending_settings").apply()
                }
            } catch (_: Exception) { }
        }
        ApiClient.getUserSettings(token) { result ->
            loading = false
            result.onSuccess { settings = it }
            result.onFailure { error = "دریافت تنظیمات از سرور ناموفق بود." }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Header(title, onBack)
        Spacer(Modifier.height(18.dp))
        if (loading) {
            VText("در حال دریافت تنظیمات...", 13, color = Muted)
        } else {
            if (privacyMode) {
                VText("مشخص کن چه کسانی به اطلاعات پروفایلت دسترسی داشته باشند.", 12, color = Muted)
                Spacer(Modifier.height(8.dp))
                val privacyRows = listOf(
                    Triple("نمایش آنلاین بودن", settings.onlineVisibility, { v: String -> settings.copy(onlineVisibility = v, onlineVisible = v != "nobody") }),
                    Triple("نمایش آخرین بازدید", settings.lastSeenVisibility, { v: String -> settings.copy(lastSeenVisibility = v, lastSeenVisible = v != "nobody") }),
                    Triple("نمایش تصویر پروفایل", settings.avatarVisibility, { v: String -> settings.copy(avatarVisibility = v, avatarVisible = v != "nobody") }),
                    Triple("نمایش شماره موبایل", settings.phoneVisibility, { v: String -> settings.copy(phoneVisibility = v, phoneVisible = v != "nobody") }),
                    Triple("نمایش درباره من", settings.bioVisibility, { v: String -> settings.copy(bioVisibility = v) })
                )
                privacyRows.forEach { (label, selected, makeNext) ->
                    PrivacyVisibilityRow(
                        label = label,
                        selected = selected,
                        onSelect = { persist(makeNext(it)) }
                    )
                }
            } else {
                val rows = listOf(
                    Triple("دانلود خودکار رسانه‌ها", settings.autoDownloadMedia, { v: Boolean -> settings.copy(autoDownloadMedia = v) }),
                    Triple("ذخیره رسانه‌های دریافتی", settings.saveReceivedMedia, { v: Boolean -> settings.copy(saveReceivedMedia = v) }),
                    Triple("تأیید پیش از حذف گفتگو", settings.confirmDeleteChat, { v: Boolean -> settings.copy(confirmDeleteChat = v) })
                )
            rows.forEach { (label, checked, makeNext) ->
                Row(
                    Modifier.fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .vCard(18.dp)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VText(label, 13, Modifier.weight(1f))
                    Switch(
                        checked = checked,
                        onCheckedChange = { persist(makeNext(it)) }
                    )
                }
            }
            }
        }
        if (saving) VText("در حال ذخیره...", 11, color = Muted)
        if (error.isNotBlank()) VText(error, 11, color = ErrorColor)
    }
}

@Composable
private fun LanguageSettingsScreen(
    language: String,
    onLanguageChange: (String) -> Unit,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Header("زبان برنامه", onBack)
        Spacer(Modifier.height(22.dp))
        VText("زبان موردنظر را انتخاب کن", 14, color = Muted)
        Spacer(Modifier.height(15.dp))
        listOf("fa" to "فارسی", "en" to "English").forEach { (code, title) ->
            Row(
                Modifier.fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .vCard(18.dp)
                    .clickable { onLanguageChange(code) }
                    .padding(17.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                VText(title, 14, Modifier.weight(1f), bold = language == code)
                if (language == code) VIcon(VI.Check, 20.dp, Accent, 2.6f)
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    onOpen: (String) -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        VText(
            "تنظیمات",
            25,
            bold = true
        )

        Spacer(Modifier.height(7.dp))

        VText(
            "مدیریت حساب و تنظیمات برنامه",
            12,
            color = Muted
        )

        Spacer(Modifier.height(22.dp))

        listOf(
            "حساب کاربری",
            "حریم خصوصی و امنیت",
            "گفتگوها",
            "زبان",
            "درباره وایرو"
        ).forEach { title ->
            SettingsRow(title) {
                onOpen(title)
            }

            Spacer(Modifier.height(9.dp))
        }
    }
}

@Composable
private fun AccountScreen(
    token: String,
    displayName: String,
    username: String,
    onProfileUpdated: (ApiClient.UserProfile) -> Unit,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var nameInput by remember { mutableStateOf(displayName) }
    var phoneInput by remember { mutableStateOf("") }
    var bioInput by remember { mutableStateOf("") }
    var usernameInput by remember { mutableStateOf("") }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var avatarUrl by remember { mutableStateOf<String?>(null) }

    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var uploading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var successMessage by remember { mutableStateOf("") }

    fun applyProfile(profile: ApiClient.UserProfile) {
        nameInput = profile.displayName
        phoneInput = profile.phone ?: ""
        bioInput = profile.bio ?: ""
        usernameInput = profile.publicUsername ?: ""
        avatarUrl = profile.avatarUrl
    }

    LaunchedEffect(token) {
        loading = true
        error = ""

        ApiClient.getProfile(token) { result ->
            loading = false

            result.onSuccess { profile ->
                applyProfile(profile)
            }

            result.onFailure {
                error = it.message ?: "دریافت پروفایل ناموفق بود"
            }
        }
    }

    val profileCropLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { cropResult ->
        val uri = if (cropResult.resultCode == Activity.RESULT_OK) {
            cropResult.data?.let(UCrop::getOutput)
        } else null

        if (uri != null && !uploading) {
            scope.launch {
                error = ""
                successMessage = ""

                val imageData = withContext(Dispatchers.IO) {
                    try {
                        val mime = context.contentResolver
                            .getType(uri)
                            ?: "image/jpeg"

                        val bytes = context.contentResolver
                            .openInputStream(uri)
                            ?.use { it.readBytes() }
                            ?: throw Exception("خواندن تصویر ناموفق بود")

                        Pair(mime, bytes)
                    } catch (e: Exception) {
                        throw e
                    }
                }

                if (imageData.second.size > 5 * 1024 * 1024) {
                    error = "حجم تصویر نباید بیشتر از ۵ مگابایت باشد."
                    return@launch
                }

                val mimeType = imageData.first.lowercase()

                val extension = when (mimeType) {
                    "image/png" -> "png"
                    "image/webp" -> "webp"
                    "image/jpeg", "image/jpg" -> "jpg"
                    else -> {
                        error = "فرمت تصویر باید JPG، PNG یا WebP باشد."
                        return@launch
                    }
                }

                uploading = true

                ApiClient.uploadAvatar(
                    token,
                    "avatar.$extension",
                    mimeType,
                    imageData.second
                ) { result ->
                    uploading = false

                    result.onSuccess { uploadedUrl ->
                        avatarUrl = uploadedUrl
                        successMessage = "عکس پروفایل با موفقیت تغییر کرد."
                    }

                    result.onFailure {
                        error = it.message ?: "آپلود عکس ناموفق بود"
                    }
                }
            }
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { sourceUri: Uri? ->
        if (sourceUri != null && !uploading) {
            profileCropLauncher.launch(createSquareCropIntent(context, sourceUri))
        }
    }

    val scrollState = rememberScrollState()

    Column(
        Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        Header("حساب کاربری", onBack)

        Spacer(Modifier.height(18.dp))

        if (loading) {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Accent)
            }
        } else {
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(8.dp))

                Box(
                    contentAlignment = Alignment.BottomEnd
                ) {
                    ProfileAvatar(
                        avatarUrl = avatarUrl,
                        fallback = nameInput.take(1).ifBlank { "V" },
                        size = 104
                    )

                    Box(
                        Modifier
                            .size(34.dp)
                            .background(Accent, CircleShape)
                            .clickable {
                                if (!uploading) {
                                    imagePicker.launch("image/*")
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        VText(
                            if (uploading) "..." else "＋",
                            21,
                            bold = true
                        )
                    }
                }

                Spacer(Modifier.height(9.dp))

                VText(
                    if (uploading) {
                        "در حال آپلود تصویر..."
                    } else {
                        "برای تغییر عکس پروفایل لمس کن"
                    },
                    11,
                    color = Muted
                )

                Spacer(Modifier.height(25.dp))

                Column(
                    Modifier.fillMaxWidth()
                ) {
                    VText("نام نمایشی", 12, color = Muted)

                    Spacer(Modifier.height(7.dp))

                    VInput(
                        nameInput,
                        { nameInput = it },
                        "نام نمایشی"
                    )

                    Spacer(Modifier.height(16.dp))

                    VText("نام کاربری (اختیاری)", 12, color = Muted)

                    Spacer(Modifier.height(7.dp))

                    VInput(
                        usernameInput,
                        { usernameInput = it.replace(" ", "") },
                        "مثلاً: ali_vyro"
                    )

                    Spacer(Modifier.height(5.dp))

                    VText(
                        "حروف انگلیسی، عدد و _ (حداقل ۵ نویسه). دیگران با این نام می‌توانند تو را پیدا کنند.",
                        10,
                        color = Muted
                    )

                    Spacer(Modifier.height(16.dp))

                    VText("شماره تلفن حساب", 12, color = Muted)

                    Spacer(Modifier.height(7.dp))

                    Box(
                        Modifier
                            .fillMaxWidth()
                            .vCard(18.dp)
                            .padding(15.dp)
                    ) {
                        VText(
                            phoneInput.ifBlank { "شماره ثبت‌شده حساب" },
                            14,
                            color = if (phoneInput.isBlank()) Muted else Color.White
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    VText("درباره من", 12, color = Muted)

                    Spacer(Modifier.height(7.dp))

                    VInput(
                        bioInput,
                        { bioInput = it },
                        "چند کلمه درباره خودت..."
                    )
                }

                if (error.isNotBlank()) {
                    Spacer(Modifier.height(14.dp))

                    VText(
                        error,
                        11,
                        color = ErrorColor
                    )
                }

                if (successMessage.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))

                    VText(
                        successMessage,
                        11,
                        color = Color(0xFF8BC7A8)
                    )
                }

                Spacer(Modifier.height(20.dp))

                VButton(
                    if (saving) {
                        "در حال ذخیره..."
                    } else {
                        "ذخیره تغییرات"
                    },
                    Modifier.fillMaxWidth()
                ) {
                    if (saving) return@VButton

                    error = ""
                    successMessage = ""

                    val cleanName = nameInput.trim()
                    val cleanPhone = phoneInput.trim()
                    val cleanBio = bioInput.trim()
                    val cleanUsername = usernameInput.trim().removePrefix("@")

                    when {
                        cleanName.isBlank() -> {
                            error = "نام نمایشی نمی‌تواند خالی باشد."
                        }

                        cleanName.length > 100 -> {
                            error = "نام نمایشی نباید بیشتر از ۱۰۰ کاراکتر باشد."
                        }

                        cleanBio.length > 500 -> {
                            error = "بیو نباید بیشتر از ۵۰۰ کاراکتر باشد."
                        }

                        cleanUsername.isNotEmpty() &&
                            !PUBLIC_USERNAME_REGEX.matches(cleanUsername) -> {
                            error = "نام کاربری باید ۵ تا ۳۲ نویسه، انگلیسی و بدون فاصله باشد و با حرف شروع شود."
                        }

                        else -> {
                            saving = true

                            ApiClient.updateProfileWithUsername(
                                token,
                                cleanName,
                                cleanBio,
                                cleanUsername
                            ) { result ->
                                saving = false

                                result.onSuccess {
                                    val updatedProfile =
                                        ApiClient.UserProfile(
                                            username = "",
                                            displayName = cleanName,
                                            phone = cleanPhone
                                                .takeIf { it.isNotBlank() },
                                            avatarUrl = avatarUrl,
                                            bio = cleanBio
                                                .takeIf { it.isNotBlank() },
                                            publicUsername = cleanUsername
                                                .takeIf { it.isNotBlank() }
                                        )

                                    applyProfile(updatedProfile)
                                    onProfileUpdated(updatedProfile)

                                    successMessage =
                                        "اطلاعات پروفایل با موفقیت ذخیره شد."
                                }

                                result.onFailure {
                                    error = it.message
                                        ?: "ذخیره اطلاعات ناموفق بود"
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // خروج از حساب: انتهای صفحه، قرمز (مثل «مسدود کردن»)
                TextButton(
                    onClick = { showLogoutConfirm = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("خروج از حساب کاربری", color = ErrorColor)
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            containerColor = SurfaceDark,
            shape = RoundedCornerShape(24.dp),
            title = { Text("خروج از حساب کاربری", color = Color.White) },
            text = { Text("مطمئنی می‌خوای از حساب خارج بشی؟", color = Muted) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutConfirm = false
                        onLogout()
                    }
                ) {
                    Text("خروج", color = ErrorColor)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) {
                    Text("انصراف", color = Muted)
                }
            }
        )
    }
}

@Composable
private fun ProfileAvatar(
    avatarUrl: String?,
    fallback: String,
    size: Int = 100
) {
    val imageAddress = remember(avatarUrl) {
        when {
            avatarUrl.isNullOrBlank() -> null

            avatarUrl.startsWith("http://") ||
                avatarUrl.startsWith("https://") -> avatarUrl

            else -> API_BASE_URL + avatarUrl.trimStart('/')
        }
    }

    val context = LocalContext.current

    // اگر عکس قبلاً دانلود شده باشد، بدون چشمک و بلافاصله از حافظه نمایش داده می‌شود
    var bitmap by remember(imageAddress) {
        mutableStateOf<Bitmap?>(imageAddress?.let { AvatarCache.peek(it) })
    }

    LaunchedEffect(imageAddress) {
        if (imageAddress == null) {
            bitmap = null
            return@LaunchedEffect
        }

        if (bitmap != null) return@LaunchedEffect

        bitmap = withContext(Dispatchers.IO) {
            AvatarCache.load(context, imageAddress)
        }
    }

    Box(
        Modifier
            .size(size.dp)
            .background(
                androidx.compose.ui.graphics.Brush.linearGradient(
                    listOf(Color(0xFF2F6050), Color(0xFF182B24))
                ),
                CircleShape
            )
            .border(1.dp, Color.White.copy(alpha = 0.10f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            val imageBitmap = remember(bitmap) { bitmap!!.asImageBitmap() }
            Image(
                bitmap = imageBitmap,
                contentDescription = "عکس پروفایل",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(OtherMessageColor, CircleShape),
                contentScale = ContentScale.Crop,
                filterQuality = androidx.compose.ui.graphics.FilterQuality.High
            )
        } else {
            VText(
                fallback.ifBlank { "V" }.take(1),
                (size / 2.4f).toInt(),
                bold = true,
                color = Color.White
            )
        }
    }
}

@Composable
private fun ProfileInfoRow(
    title: String,
    value: String
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .vCard(18.dp)
            .padding(15.dp)
    ) {
        VText(title, 11, color = Muted)

        Spacer(Modifier.height(6.dp))

        VText(value, 14, bold = true)
    }
}

@Composable
private fun InformationSettingsScreen(
    title: String,
    description: String,
    details: List<String>,
    onBack: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        Header(title, onBack)

        Spacer(Modifier.height(24.dp))

        VText(description, 16, bold = true)

        Spacer(Modifier.height(18.dp))

        details.forEach { detail ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 9.dp)
                    .vCard(18.dp)
                    .padding(15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                VText("•", 17, color = Accent)

                Spacer(Modifier.width(10.dp))

                VText(detail, 12, color = Muted)
            }
        }
    }
}

@Composable
private fun ToggleSettingsScreen(
    title: String,
    options: List<String>,
    context: Context,
    onBack: () -> Unit
) {
    val prefs = remember(title) {
        context.getSharedPreferences(
            "vyro_preferences",
            Context.MODE_PRIVATE
        )
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        Header(title, onBack)

        Spacer(Modifier.height(22.dp))

        options.forEachIndexed { index, option ->
            val key = "${title}_$index"

            var enabled by remember(key) {
                mutableStateOf(
                    prefs.getBoolean(key, true)
                )
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 9.dp)
                    .vCard(18.dp)
                    .clickable {
                        enabled = !enabled

                        prefs.edit()
                            .putBoolean(key, enabled)
                            .apply()
                    }
                    .padding(15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                VText(
                    option,
                    13,
                    modifier = Modifier.weight(1f)
                )

                Switch(
                    checked = enabled,
                    onCheckedChange = {
                        enabled = it

                        prefs.edit()
                            .putBoolean(key, it)
                            .apply()
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Accent,
                        checkedBorderColor = Accent,
                        uncheckedTrackColor = Color(0xFF1B2B23),
                        uncheckedThumbColor = Muted,
                        uncheckedBorderColor = Hairline
                    )
                )
            }
        }
    }
}

@Composable
private fun SettingsRow(
    title: String,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(SurfaceDark)
            .border(1.dp, Hairline, RoundedCornerShape(18.dp))
            .clickable {
                onClick()
            }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        VText(
            title,
            13,
            modifier = Modifier.weight(1f)
        )

        VIcon(VI.Back, 18.dp, Muted, 2.4f, mirror = activeLanguage != "fa")
    }
}

@Composable
private fun Header(
    title: String,
    onBack: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(42.dp)
                .vCard(20.dp)
                .clickable { onBack() },
            contentAlignment = Alignment.Center
        ) {
            VIcon(VI.Back, 22.dp, Color.White, 2.4f, mirror = activeLanguage == "fa")
        }

        Spacer(Modifier.width(12.dp))

        VText(
            title,
            22,
            bold = true
        )
    }
}

@Composable
private fun Avatar(
    text: String,
    size: Int = 46
) {
    Box(
        Modifier
            .size(size.dp)
            .background(
                androidx.compose.ui.graphics.Brush.linearGradient(
                    listOf(Color(0xFF2F6050), Color(0xFF182B24))
                ),
                CircleShape
            )
            .border(1.dp, Color.White.copy(alpha = 0.10f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        VText(
            text.ifBlank { "?" }.take(1),
            (size / 2.4f).toInt(),
            bold = true,
            color = Color.White
        )
    }
}

@Composable
private fun VText(
    text: String,
    size: Int = 14,
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    bold: Boolean = false,
    maxLines: Int = Int.MAX_VALUE,
    translate: Boolean = true,
    forceLtr: Boolean = false
) {
    androidx.compose.material3.Text(
        text = if (translate) localizedText(text) else text,
        modifier = modifier,
        color = color,
        fontSize = size.sp,
        textAlign = if (forceLtr) androidx.compose.ui.text.style.TextAlign.Left else androidx.compose.ui.text.style.TextAlign.Unspecified,
        style = if (forceLtr) {
            androidx.compose.material3.LocalTextStyle.current.copy(
                textDirection = androidx.compose.ui.text.style.TextDirection.Ltr
            )
        } else {
            androidx.compose.material3.LocalTextStyle.current
        },
        fontWeight = if (bold) {
            FontWeight.Bold
        } else {
            FontWeight.Normal
        },
        fontFamily = YekanFontFamily,
        lineHeight = (size * 1.48f).sp,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun VInput(
    value: String,
    onChange: (String) -> Unit,
    hint: String
) {
    BasicTextField(
        cursorBrush = SolidColor(Color.White),
        value = value,
        onValueChange = onChange,
        modifier = Modifier
            .fillMaxWidth()
            .vCard(18.dp)
            .padding(16.dp),
        textStyle = TextStyle(
                            textDirection = androidx.compose.ui.text.style.TextDirection.ContentOrRtl,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Start,
            color = Color.White,
            fontSize = 14.sp,
            lineHeight = 22.sp,
            fontFamily = YekanFontFamily
        ),
        decorationBox = { inner ->
            Box(Modifier.fillMaxWidth(), contentAlignment = fieldAlign(value)) {
                if (value.isEmpty()) {
                    VText(localizedText(hint), 13, color = Muted)
                }

                inner()
            }
        }
    )
}

@Composable
private fun VButton(
    title: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Accent, AccentDeep)))
            .clickable {
                onClick()
            }
            .padding(15.dp),
        contentAlignment = Alignment.Center
    ) {
        VText(localizedText(title), 14, bold = true)
    }
}

private fun formatTime(value: String?): String {
    val date = parseServerTime(value) ?: return if (value.isNullOrBlank() || value == "null") "" else value
    return clockText(date)
}

// ======================================================================
//  نسخه ۹: انتخاب اعضا از مخاطبین، ساخت گروه، لینک دعوت، نام کاربری
// ======================================================================

/** لینک‌های دعوتی که از بیرون برنامه (یا از داخل پیام) باز می‌شوند. */
private object InviteLinks {
    var pending by mutableStateOf<String?>(null)
}

private val INVITE_TOKEN_ONLY = Regex("^[a-f0-9]{32}$")

/** از vyro://join/TOKEN یا https://.../join.php?t=TOKEN توکن دعوت را بیرون می‌کشد. */
private fun extractInviteToken(uri: Uri?): String? {
    if (uri == null) return null
    val candidate = when {
        uri.scheme == "vyro" && uri.host == "join" -> uri.pathSegments.firstOrNull()
        uri.path?.endsWith("join.php") == true -> uri.getQueryParameter("t")
        else -> null
    }
    return candidate?.takeIf { INVITE_TOKEN_ONLY.matches(it) }
}

private val MENTION_REGEX = Regex("(?<![A-Za-z0-9_])@([A-Za-z][A-Za-z0-9_]{4,31})")
private val INVITE_LINK_REGEX =
    Regex("(?:https?://[^\\s]*?/join\\.php\\?t=|vyro://join/)([a-f0-9]{32})")
private val LinkColor = Color(0xFF9BC7AC)
private val PUBLIC_USERNAME_REGEX = Regex("^[A-Za-z][A-Za-z0-9_]{4,31}\$")

private fun hasMessageLinks(text: String): Boolean =
    MENTION_REGEX.containsMatchIn(text) || INVITE_LINK_REGEX.containsMatchIn(text)

/** @نام‌کاربری و لینک دعوت گروه را داخل متن پیام قابل لمس می‌کند. */
private fun buildLinkedMessage(
    text: String,
    onMention: (String) -> Unit,
    onInvite: (String) -> Unit
): AnnotatedString {
    class Hit(val range: IntRange, val kind: Int, val value: String)

    val hits = mutableListOf<Hit>()
    INVITE_LINK_REGEX.findAll(text).forEach {
        hits.add(Hit(it.range, 1, it.groupValues[1]))
    }
    MENTION_REGEX.findAll(text).forEach {
        hits.add(Hit(it.range, 0, it.groupValues[1]))
    }
    hits.sortBy { it.range.first }

    val linkStyle = TextLinkStyles(
        style = SpanStyle(color = LinkColor, textDecoration = TextDecoration.Underline)
    )

    return buildAnnotatedString {
        var cursor = 0
        for (hit in hits) {
            if (hit.range.first < cursor) continue // هم‌پوشانی
            append(text.substring(cursor, hit.range.first))
            val shown = text.substring(hit.range.first, hit.range.last + 1)
            if (hit.kind == 0) {
                withLink(
                    LinkAnnotation.Clickable(tag = "mention", styles = linkStyle) {
                        onMention(hit.value)
                    }
                ) { append(shown) }
            } else {
                withLink(
                    LinkAnnotation.Clickable(tag = "invite", styles = linkStyle) {
                        onInvite(hit.value)
                    }
                ) { append(shown) }
            }
            cursor = hit.range.last + 1
        }
        if (cursor < text.length) append(text.substring(cursor))
    }
}

private data class PickerEntry(
    val id: Int,
    val name: String,
    val subtitle: String,
    val avatarUrl: String?
)

/**
 * فهرست مخاطبینِ عضو VYRO برای انتخاب چندنفره (مثل تلگرام).
 * با نوشتن @نام‌کاربری هم می‌شود کاربر را پیدا و اضافه کرد.
 * شناسه‌های انتخاب‌شده در selectedIds ذخیره می‌شوند.
 */
@Composable
private fun ContactPickerList(
    token: String,
    excludeUserIds: Set<Int>,
    selectedIds: androidx.compose.runtime.snapshots.SnapshotStateList<Int>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var members by remember { mutableStateOf<List<PickerEntry>>(emptyList()) }
    val extra = remember { mutableStateListOf<PickerEntry>() }
    var query by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var lookupBusy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var permissionDenied by remember { mutableStateOf(false) }

    fun load() {
        if (token.isBlank()) return
        loading = true
        error = ""

        scope.launch {
            val localContacts = withContext(Dispatchers.IO) {
                readDeviceContacts(context)
            }
            val phones = localContacts.mapNotNull { it.normalizedPhone }.distinct()

            if (phones.isEmpty()) {
                members = emptyList()
                loading = false
                return@launch
            }

            ApiClient.matchContacts(token, phones) { result ->
                loading = false

                result.onSuccess { users ->
                    val namesByPhone = localContacts.mapNotNull { contact ->
                        contact.normalizedPhone?.let { it to contact.name }
                    }.toMap()

                    members = users.map { user ->
                        val normalized = user.matchedPhone
                            ?.let { normalizePhoneForMatching(it) }
                        PickerEntry(
                            id = user.id,
                            name = normalized?.let { namesByPhone[it] }
                                ?: user.displayName,
                            subtitle = user.matchedPhone ?: "",
                            avatarUrl = user.avatarUrl
                        )
                    }.sortedBy { it.name.lowercase() }
                }

                result.onFailure {
                    error = it.message ?: "همگام‌سازی مخاطبین ناموفق بود"
                }
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionDenied = !granted
        if (granted) load()
    }

    LaunchedEffect(token) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED

        if (granted) load() else permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
    }

    val trimmedQuery = query.trim()
    val usernameMode = trimmedQuery.startsWith("@")

    val visible = (extra + members)
        .distinctBy { it.id }
        .filter { it.id !in excludeUserIds }
        .filter {
            usernameMode || trimmedQuery.isBlank() ||
                it.name.contains(trimmedQuery, ignoreCase = true) ||
                it.subtitle.contains(trimmedQuery, ignoreCase = true)
        }

    Column(modifier) {
        VInput(query, { query = it }, "جست‌وجوی نام، شماره یا @نام‌کاربری")
        Spacer(Modifier.height(10.dp))

        if (usernameMode && trimmedQuery.length > 1) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .vCard(17.dp)
                    .clickable(enabled = !lookupBusy) {
                        lookupBusy = true
                        error = ""
                        ApiClient.getPublicProfileByUsername(token, trimmedQuery) { result ->
                            lookupBusy = false
                            result.onSuccess { profile ->
                                if (profile.id in excludeUserIds) {
                                    error = "این کاربر از قبل عضو گروه است"
                                } else {
                                    if (extra.none { it.id == profile.id }) {
                                        extra.add(
                                            PickerEntry(
                                                id = profile.id,
                                                name = profile.displayName,
                                                subtitle = profile.publicUsername
                                                    ?.let { "@$it" } ?: "",
                                                avatarUrl = profile.avatarUrl
                                            )
                                        )
                                    }
                                    if (!selectedIds.contains(profile.id)) {
                                        selectedIds.add(profile.id)
                                    }
                                    query = ""
                                }
                            }
                            result.onFailure {
                                error = it.message ?: "کاربری پیدا نشد"
                            }
                        }
                    }
                    .padding(13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                VText(
                    if (lookupBusy) {
                        if (activeLanguage == "en") "Searching…" else "در حال جست‌وجو…"
                    } else if (activeLanguage == "en") {
                        "Find and add $trimmedQuery"
                    } else {
                        "پیدا کردن و افزودن $trimmedQuery"
                    },
                    13,
                    color = Accent,
                    bold = true,
                    translate = false
                )
            }
            Spacer(Modifier.height(8.dp))
        }

        if (error.isNotBlank()) {
            VText(error, 11, color = ErrorColor)
            Spacer(Modifier.height(6.dp))
        }

        when {
            permissionDenied -> {
                Column(
                    Modifier.fillMaxWidth().weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    VText("برای انتخاب از مخاطبین، دسترسی مخاطبین لازم است.", 13, color = Muted)
                    Spacer(Modifier.height(12.dp))
                    VButton("دادن دسترسی", Modifier.fillMaxWidth()) {
                        permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                    }
                }
            }

            loading && visible.isEmpty() -> {
                Box(
                    Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator(color = Accent) }
            }

            visible.isEmpty() -> {
                Box(
                    Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    VText(
                        if (usernameMode) "نام کاربری را کامل بنویس و روی «پیدا کردن» بزن"
                        else "مخاطب VYROای پیدا نشد",
                        12,
                        color = Muted
                    )
                }
            }

            else -> {
                LazyColumn(
                    Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(visible, key = { it.id }) { entry ->
                        val checked = selectedIds.contains(entry.id)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .vCard(18.dp)
                                .clickable {
                                    if (checked) selectedIds.remove(entry.id)
                                    else selectedIds.add(entry.id)
                                }
                                .padding(horizontal = 11.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { value ->
                                    if (value && !selectedIds.contains(entry.id)) selectedIds.add(entry.id)
                                    else if (!value) selectedIds.remove(entry.id)
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = Accent,
                                    uncheckedColor = Muted
                                )
                            )
                            ProfileAvatar(entry.avatarUrl, entry.name.take(1), 42)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                VText(entry.name, 13, bold = true, maxLines = 1, translate = false)
                                if (entry.subtitle.isNotBlank()) {
                                    Spacer(Modifier.height(3.dp))
                                    VText(entry.subtitle, 10, color = Muted, maxLines = 1, translate = false)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** صفحه‌ی ساخت گروه: نام گروه + انتخاب اعضا از مخاطبین. */
@Composable
private fun CreateGroupScreen(
    token: String,
    onBack: () -> Unit,
    onCreated: (Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    val selected = remember { mutableStateListOf<Int>() }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        Header("گروه جدید", onBack)
        Spacer(Modifier.height(16.dp))

        VInput(title, { title = it; error = "" }, "نام گروه")
        Spacer(Modifier.height(12.dp))

        VText(
            if (selected.isEmpty()) "اعضای گروه را از مخاطبین انتخاب کن"
            else "${selected.size} عضو انتخاب\u200cشده",
            12,
            color = Muted
        )
        Spacer(Modifier.height(8.dp))

        ContactPickerList(
            token = token,
            excludeUserIds = emptySet(),
            selectedIds = selected,
            modifier = Modifier.weight(1f)
        )

        if (error.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            VText(error, 12, color = ErrorColor)
        }

        Spacer(Modifier.height(10.dp))

        VButton(
            if (busy) "در حال ساخت..." else "ساخت گروه",
            Modifier.fillMaxWidth()
        ) {
            if (busy) return@VButton
            if (title.isBlank()) {
                error = "نام گروه را وارد کن."
            } else if (selected.isEmpty()) {
                error = "حداقل یک عضو انتخاب کن."
            } else {
                busy = true
                error = ""
                ApiClient.createGroupByIds(token, title.trim(), selected.toList()) { result ->
                    busy = false
                    result.onSuccess { onCreated(it) }
                    result.onFailure { error = it.message ?: "ساخت گروه ناموفق بود" }
                }
            }
        }
    }
}

/** پیش‌نمایش گروه و پیوستن با لینک دعوت. */
@Composable
private fun JoinGroupDialog(
    token: String,
    inviteToken: String,
    onDismiss: () -> Unit,
    onJoined: (Int) -> Unit
) {
    var preview by remember(inviteToken) { mutableStateOf<ApiClient.InvitePreview?>(null) }
    var loading by remember(inviteToken) { mutableStateOf(true) }
    var joining by remember(inviteToken) { mutableStateOf(false) }
    var error by remember(inviteToken) { mutableStateOf("") }

    LaunchedEffect(inviteToken, token) {
        loading = true
        error = ""
        ApiClient.joinGroupByInvite(token, inviteToken, false) { result ->
            loading = false
            result.onSuccess { preview = it }
            result.onFailure { error = it.message ?: "لینک دعوت معتبر نیست" }
        }
    }

    Dialog(onDismissRequest = { if (!joining) onDismiss() }) {
        Surface(
            modifier = Modifier.fillMaxWidth().widthIn(max = 300.dp),
            shape = RoundedCornerShape(22.dp),
            color = SurfaceDark
        ) {
            Column(
                Modifier.padding(20.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val info = preview

                when {
                    loading -> {
                        Spacer(Modifier.height(10.dp))
                        CircularProgressIndicator(color = Accent)
                        Spacer(Modifier.height(10.dp))
                    }

                    info == null -> {
                        VText(error.ifBlank { "لینک دعوت معتبر نیست" }, 13, color = ErrorColor)
                        Spacer(Modifier.height(12.dp))
                        TextButton(onClick = onDismiss) { Text("بستن", color = Muted) }
                    }

                    else -> {
                        ProfileAvatar(info.avatarUrl, info.title.take(1), 84)
                        Spacer(Modifier.height(12.dp))
                        VText(info.title, 18, bold = true, translate = false)
                        Spacer(Modifier.height(4.dp))
                        VText(
                            if (activeLanguage == "en") "${info.memberCount} members"
                            else "${info.memberCount} عضو",
                            11,
                            color = Muted
                        )

                        if (error.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            VText(error, 11, color = ErrorColor)
                        }

                        Spacer(Modifier.height(16.dp))

                        VButton(
                            when {
                                joining -> "در حال انجام..."
                                info.alreadyMember -> "باز کردن گروه"
                                else -> "پیوستن به گروه"
                            },
                            Modifier.fillMaxWidth()
                        ) {
                            if (joining) return@VButton
                            if (info.alreadyMember) {
                                onJoined(info.chatId)
                            } else {
                                joining = true
                                error = ""
                                ApiClient.joinGroupByInvite(token, inviteToken, true) { result ->
                                    joining = false
                                    result.onSuccess {
                                        onJoined(it.chatId)
                                    }
                                    result.onFailure { error = it.message ?: "پیوستن به گروه ناموفق بود" }
                                }
                            }
                        }

                        TextButton(
                            enabled = !joining,
                            onClick = onDismiss,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("انصراف", color = Muted) }
                    }
                }
            }
        }
    }
}

/** نمایش، کپی و ارسال لینک دعوت گروه (۱۰ روز اعتبار). */
@Composable
private fun InviteLinkDialog(
    token: String,
    chatId: Int,
    groupTitle: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var invite by remember(chatId) { mutableStateOf<ApiClient.InviteLink?>(null) }
    var loading by remember(chatId) { mutableStateOf(true) }
    var error by remember(chatId) { mutableStateOf("") }

    fun fetch(reset: Boolean) {
        loading = true
        error = ""
        ApiClient.getGroupInvite(token, chatId, reset) { result ->
            loading = false
            result.onSuccess { invite = it }
            result.onFailure { error = it.message ?: "ساخت لینک دعوت ناموفق بود" }
        }
    }

    LaunchedEffect(chatId) { fetch(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth().widthIn(max = 320.dp),
            shape = RoundedCornerShape(22.dp),
            color = SurfaceDark
        ) {
            Column(Modifier.padding(18.dp)) {
                VText("لینک دعوت گروه", 16, bold = true)
                Spacer(Modifier.height(12.dp))

                val link = invite
                when {
                    loading -> {
                        Box(
                            Modifier.fillMaxWidth().padding(vertical = 18.dp),
                            contentAlignment = Alignment.Center
                        ) { CircularProgressIndicator(color = Accent) }
                    }

                    link == null -> {
                        VText(error.ifBlank { "لینک در دسترس نیست" }, 12, color = ErrorColor)
                        Spacer(Modifier.height(10.dp))
                        VButton("تلاش دوباره", Modifier.fillMaxWidth()) { fetch(false) }
                    }

                    else -> {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .background(SurfaceLight, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            VText(link.url, 12, color = LinkColor, translate = false)
                        }

                        Spacer(Modifier.height(8.dp))

                        val until = formatPresenceLastSeen(link.expiresAt) ?: link.expiresAt
                        VText(
                            if (activeLanguage == "en") "Valid until $until (10 days)"
                            else "معتبر تا $until (۱۰ روز)",
                            11,
                            color = Muted,
                            translate = false
                        )

                        if (error.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            VText(error, 11, color = ErrorColor)
                        }

                        Spacer(Modifier.height(14.dp))

                        VButton("ارسال لینک", Modifier.fillMaxWidth()) {
                            val text = if (activeLanguage == "en") {
                                "Join the group \"$groupTitle\" on VYRO Chat:\n${link.url}\n(Valid for 10 days)"
                            } else {
                                "برای پیوستن به گروه «$groupTitle» در VYRO Chat این لینک را باز کن:\n${link.url}\n(۱۰ روز اعتبار دارد)"
                            }
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, text)
                            }
                            context.startActivity(Intent.createChooser(send, null))
                        }

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TextButton(onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE)
                                    as android.content.ClipboardManager
                                clipboard.setPrimaryClip(
                                    android.content.ClipData.newPlainText("VYRO invite", link.url)
                                )
                                Toast.makeText(
                                    context,
                                    localizedText("لینک کپی شد"),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }) { Text("کپی لینک", color = Accent) }

                            TextButton(onClick = { fetch(true) }) {
                                Text("ساخت لینک جدید", color = ErrorColor)
                            }
                        }
                    }
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End)
                ) { Text("بستن", color = Muted) }
            }
        }
    }
}

// ======================================================================
//  نسخه ۱۰: پیام‌های ذخیره‌شده، فروشگاه، کش عکس پروفایل
// ======================================================================

@Composable
private fun SavedMessagesAvatar(size: Int) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(
                androidx.compose.ui.graphics.Brush.linearGradient(
                    listOf(Color(0xFF315B49), Color(0xFF101A15))
                )
            )
            .border(1.dp, Color(0xFF6D9A82).copy(alpha = 0.42f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        VIcon(
            VI.Bookmark,
            (size * 0.52f).dp,
            Color.White,
            1.9f
        )
    }
}

@Composable
private fun StoreScreen() {
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
            .padding(top = 18.dp)
    ) {
        VText("فروشگاه", 28, bold = true)

        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier
                        .size(96.dp)
                        .background(
                            androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(0xFF2F6E5A), Color(0xFF14251E))),
                            CircleShape
                        )
                        .border(1.dp, Hairline, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    VIcon(VI.Store, 40.dp, Color.White, 1.8f)
                }
                Spacer(Modifier.height(18.dp))
                VText("به‌زودی", 18, bold = true)
                Spacer(Modifier.height(6.dp))
                VText("فروشگاه VYRO به‌زودی راه‌اندازی می‌شود.", 12, color = Muted)
            }
        }
    }
}

/**
 * کش عکس پروفایل: حافظه (سریع) + حافظه‌ی دائمی در cacheDir.
 * آدرس عکس با هر تغییر پروفایل عوض می‌شود، پس کلید کش همان آدرس است
 * و فقط وقتی عکس عوض شود دوباره دانلود می‌شود.
 */
/** کش دیسکی پیام‌ها (آخرین ۱۰۰ پیام هر گفتگو برای هر حساب) */
private data class DayHeader(val key: Int, val label: String)

private object MessageDiskCache {
    private fun fileFor(context: Context, userId: Int, chatId: Int): File {
        val dir = File(context.filesDir, "msg_cache").apply { mkdirs() }
        return File(dir, "u${userId}_c${chatId}.json")
    }

    fun load(context: Context, userId: Int, chatId: Int): List<ApiClient.ChatMessage> {
        return try {
            val file = fileFor(context, userId, chatId)
            if (!file.exists()) return emptyList()
            val array = org.json.JSONArray(file.readText())
            (0 until array.length()).map { ApiClient.messageFromJson(array.getJSONObject(it)) }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun save(context: Context, userId: Int, chatId: Int, list: List<ApiClient.ChatMessage>) {
        val snapshot = list.takeLast(100)
        Thread {
            try {
                val array = org.json.JSONArray()
                snapshot.forEach { array.put(ApiClient.messageToJson(it)) }
                val file = fileFor(context, userId, chatId)
                val temp = File(file.parentFile, file.name + ".tmp")
                temp.writeText(array.toString())
                if (!temp.renameTo(file)) temp.delete()
            } catch (_: Exception) {
            }
        }.start()
    }
}

private object AvatarCache {
    private const val MAX_SIDE = 768
    private const val MAX_DISK_BYTES = 40L * 1024 * 1024

    private val memory = object : android.util.LruCache<String, Bitmap>(24 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    private val locks = java.util.concurrent.ConcurrentHashMap<String, Any>()

    fun peek(url: String): Bitmap? = memory.get(url)

    private fun fileFor(context: Context, url: String): File {
        val dir = File(context.cacheDir, "avatars").apply { mkdirs() }
        val name = java.security.MessageDigest.getInstance("SHA-1")
            .digest(url.toByteArray())
            .joinToString("") { "%02x".format(it) }
        return File(dir, "$name.img")
    }

    // باید روی ترد پس‌زمینه صدا زده شود
    fun load(context: Context, url: String): Bitmap? {
        memory.get(url)?.let { return it }

        val lock = locks.getOrPut(url) { Any() }
        synchronized(lock) {
            memory.get(url)?.let { return it }

            val file = fileFor(context, url)

            try {
                if (file.exists() && file.length() > 0) {
                    val cached = decodeSampledBitmap(file.readBytes(), MAX_SIDE)
                    if (cached != null) {
                        file.setLastModified(System.currentTimeMillis())
                        memory.put(url, cached)
                        return cached
                    }
                    file.delete()
                }

                val connection = URL(url).openConnection()
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                val bytes = connection.getInputStream().use { it.readBytes() }
                val bitmap = decodeSampledBitmap(bytes, MAX_SIDE) ?: return null

                val temp = File(file.parentFile, file.name + ".tmp")
                temp.writeBytes(bytes)
                if (!temp.renameTo(file)) temp.delete()

                memory.put(url, bitmap)
                trimDisk(file.parentFile)
                return bitmap
            } catch (_: Exception) {
                return null
            } finally {
                locks.remove(url)
            }
        }
    }

    private fun trimDisk(dir: File?) {
        val files = dir?.listFiles()?.filter { it.isFile } ?: return
        var total = files.sumOf { it.length() }
        if (total <= MAX_DISK_BYTES) return

        for (old in files.sortedBy { it.lastModified() }) {
            if (total <= MAX_DISK_BYTES) break
            total -= old.length()
            old.delete()
        }
    }
}

// ======================================================================
//  نسخه ۱۱: پاسخ، ارسال (بازنشر) و رنگ نام فرستنده در گروه
// ======================================================================

private val SenderColors = listOf(
    Color(0xFFE57373), Color(0xFFFFB74D), Color(0xFFFFD54F), Color(0xFF81C784),
    Color(0xFF4DD0E1), Color(0xFF64B5F6), Color(0xFFBA68C8), Color(0xFFF06292)
)

private fun senderColor(senderId: Int): Color =
    SenderColors[Math.floorMod(senderId, SenderColors.size)]

/** متن پیام سیستمی گروه (افزودن عضو، ترک گروه، ...) به زبان فعلی و با نام ذخیره‌شده‌ی مخاطب. */
private fun systemMessageText(
    content: String,
    senderId: Int,
    senderName: String,
    myUserId: Int
): String {
    val json = try {
        JSONObject(content)
    } catch (_: Exception) {
        return ""
    }

    val en = activeLanguage == "en"
    val actorIsMe = myUserId > 0 && senderId == myUserId
    val actor = if (actorIsMe) {
        if (en) "You" else "تو"
    } else {
        LocalContactNames.resolve(senderId, senderName)
    }

    val targets = mutableListOf<String>()
    var targetIsMe = false
    val users = json.optJSONArray("u")

    if (users != null) {
        for (i in 0 until users.length()) {
            val user = users.optJSONObject(i) ?: continue
            val id = user.optInt("id")

            if (myUserId > 0 && id == myUserId) {
                targetIsMe = true
                targets.add(if (en) "you" else "تو")
            } else {
                targets.add(LocalContactNames.resolve(id, user.optString("n")))
            }
        }
    }

    val joined = when {
        targets.size <= 1 -> targets.firstOrNull().orEmpty()
        en -> targets.dropLast(1).joinToString(", ") + " and " + targets.last()
        else -> targets.dropLast(1).joinToString("، ") + " و " + targets.last()
    }

    return when (json.optString("e")) {
        "added" -> when {
            joined.isBlank() -> ""
            en -> "$actor added $joined to the group"
            actorIsMe -> "$actor $joined را به گروه اضافه کردی"
            else -> "$actor $joined را به گروه اضافه کرد"
        }

        "removed" -> when {
            joined.isBlank() -> ""
            en -> "$actor removed $joined from the group"
            actorIsMe -> "$actor $joined را از گروه حذف کردی"
            else -> "$actor $joined را از گروه حذف کرد"
        }

        "left" -> when {
            en -> "$actor left the group"
            actorIsMe -> "$actor گروه را ترک کردی"
            else -> "$actor گروه را ترک کرد"
        }

        "joined" -> when {
            en -> "$actor joined the group via invite link"
            actorIsMe -> "$actor با لینک دعوت به گروه پیوستی"
            else -> "$actor با لینک دعوت به گروه پیوست"
        }

        else -> ""
    }
}

/** خلاصه‌ی یک پیام برای نقل‌قول و نوار پاسخ. */
private fun messageSnippet(type: String, content: String, deleted: Boolean): String =
    when {
        deleted -> localizedText("این پیام حذف شده است")
        type == "image" -> localizedText("📷 تصویر") +
            (if (content.isNotBlank()) " " + content else "")
        type == "file" -> localizedText("📎 فایل") +
            (if (content.isNotBlank()) " " + content else "")
        type == "voice" -> localizedText("🎤 پیام صوتی")
        type == "video" -> localizedText("🎬 ویدیو") +
            (if (content.isNotBlank()) " " + content else "")
        else -> content
    }

/** انتخاب مقصد(ها) برای ارسال پیام؛ با یا بدون نام فرستنده اصلی. */
@Composable
private fun ForwardPickerDialog(
    chats: List<ApiClient.ChatInfo>,
    busy: Boolean,
    onDismiss: () -> Unit,
    onSend: (List<Int>, Boolean) -> Unit
) {
    val selected = remember { mutableStateListOf<Int>() }
    var query by remember { mutableStateOf("") }

    fun nameOf(chat: ApiClient.ChatInfo): String = when {
        chat.isSaved -> localizedText("پیام‌های ذخیره‌شده")
        chat.type == "private" -> LocalContactNames.resolve(chat.otherUserId, chat.title)
        else -> chat.title
    }

    val visible = chats.filter {
        query.isBlank() || nameOf(it).contains(query.trim(), ignoreCase = true)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Background) {
            Column(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(18.dp)
            ) {
                Header("ارسال به...", onBack = onDismiss)
                Spacer(Modifier.height(12.dp))

                VInput(query, { query = it }, "جست‌وجوی گفتگو...")
                Spacer(Modifier.height(10.dp))

                LazyColumn(
                    Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 10.dp)
                ) {
                    items(visible, key = { it.id }) { chat ->
                        val checked = selected.contains(chat.id)
                        val title = nameOf(chat)

                        Row(
                            Modifier
                                .fillMaxWidth()
                                .vCard(18.dp)
                                .clickable {
                                    if (checked) selected.remove(chat.id)
                                    else if (selected.size < 10) selected.add(chat.id)
                                }
                                .padding(horizontal = 11.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { value ->
                                    if (value && selected.size < 10 && !selected.contains(chat.id)) selected.add(chat.id)
                                    else if (!value) selected.remove(chat.id)
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = Accent,
                                    uncheckedColor = Muted
                                )
                            )

                            if (chat.isSaved) {
                                SavedMessagesAvatar(42)
                            } else {
                                ProfileAvatar(
                                    chat.avatarUrl ?: chat.otherUserAvatarUrl,
                                    title.take(1),
                                    42
                                )
                            }

                            Spacer(Modifier.width(10.dp))

                            Column(Modifier.weight(1f)) {
                                VText(title, 13, bold = true, maxLines = 1, translate = false)
                                if (chat.type == "group") {
                                    Spacer(Modifier.height(3.dp))
                                    VText("گروه", 10, color = Muted)
                                }
                            }
                        }
                    }
                }

                VText(
                    "با نام فرستنده، بالای پیام «ارسال‌شده از …» نمایش داده می‌شود.",
                    10,
                    color = Muted
                )
                Spacer(Modifier.height(8.dp))

                VButton(
                    if (busy) "در حال انجام..." else "ارسال با نام فرستنده",
                    Modifier.fillMaxWidth()
                ) {
                    if (!busy && selected.isNotEmpty()) onSend(selected.toList(), true)
                }

                Spacer(Modifier.height(8.dp))

                Box(
                    Modifier
                        .fillMaxWidth()
                        .border(1.dp, Accent, RoundedCornerShape(15.dp))
                        .clickable {
                            if (!busy && selected.isNotEmpty()) onSend(selected.toList(), false)
                        }
                        .padding(15.dp),
                    contentAlignment = Alignment.Center
                ) {
                    VText("ارسال بدون نام فرستنده", 14, bold = true, color = Accent)
                }
            }
        }
    }
}
