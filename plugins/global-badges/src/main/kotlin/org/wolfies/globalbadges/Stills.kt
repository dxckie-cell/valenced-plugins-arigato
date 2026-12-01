package org.wolfies.globalbadges

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.os.Build
import de.robv.android.xposed.XposedBridge
import java.io.File
import java.net.URL
import java.nio.ByteBuffer
import java.security.MessageDigest

// Badges are drawn small, so a bigger still is only wasted memory
private const val MAX_SIZE = 64
private const val MAX_BYTES = 8 * 1024 * 1024

/** First frames of images, saved as PNGs in the app's cache so they are only made once. */
internal class Stills {
    // Android points the temp folder at the app's cache, and it needs no hidden APIs
    private val candidates = listOfNotNull(
        System.getProperty("java.io.tmpdir"),
        "/data/user/0/app.valenced/cache",
        "/data/data/app.valenced/cache",
    )

    private val dir: File? = candidates
        .map { File(it, "global-badges-stills") }
        .firstOrNull { (it.isDirectory || it.mkdirs()) && it.canWrite() }

    private fun fileFor(dir: File, url: String) =
        File(dir, MessageDigest.getInstance("SHA-1").digest(url.toByteArray()).joinToString("") { "%02x".format(it) } + ".png")

    /** `file://` URI of the still of [url] if it was made before, without downloading anything. */
    fun cached(url: String): String? {
        val file = fileFor(dir ?: return null, url)
        return if (file.length() > 0) "file://${file.path}" else null
    }

    /** `file://` URI of the still of [url], or `ERR:` and why it couldn't be made. Blocks while it downloads. */
    fun still(url: String): String {
        val dir = dir ?: return "ERR:no cache folder (tried $candidates)"
        val file = fileFor(dir, url)
        if (file.length() > 0) return "file://${file.path}"

        return try {
            val bytes = URL(url).openStream().use { it.readBytes() }
            if (bytes.size > MAX_BYTES) return "ERR:image is too big"
            val bitmap = firstFrame(bytes) ?: return "ERR:image couldn't be decoded"
            // Written beside and renamed, so a half written file is never read
            val temp = File(file.path + ".tmp")
            temp.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            if (temp.renameTo(file)) "file://${file.path}" else "ERR:couldn't save the still"
        } catch (e: Throwable) {
            XposedBridge.log("GlobalBadges: no still for $url: $e")
            "ERR:$e"
        }
    }

    private fun firstFrame(bytes: ByteArray): Bitmap? {
        if (Build.VERSION.SDK_INT >= 28) {
            return ImageDecoder.decodeBitmap(ImageDecoder.createSource(ByteBuffer.wrap(bytes))) { decoder, info, _ ->
                val scale = minOf(1f, MAX_SIZE.toFloat() / maxOf(info.size.width, info.size.height))
                decoder.setTargetSize(
                    (info.size.width * scale).toInt().coerceAtLeast(1),
                    (info.size.height * scale).toInt().coerceAtLeast(1),
                )
            }
        }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }
}
