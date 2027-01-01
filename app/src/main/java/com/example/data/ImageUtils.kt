package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

object ImageUtils {
    private const val DATA_URL_PREFIX = "data:image/jpeg;base64,"
    private const val MAX_DIMENSION = 256
    private const val MAX_BASE64_LENGTH = 160_000

    suspend fun compressUriToDataUrl(context: Context, uri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                    ?: return@withContext Result.failure(IllegalArgumentException("ছবি পড়া যায়নি"))
                val original = inputStream.use { BitmapFactory.decodeStream(it) }
                    ?: return@withContext Result.failure(IllegalArgumentException("সঠিক ছবি নির্বাচন করুন"))

                val scale = max(original.width, original.height).toFloat() / MAX_DIMENSION.toFloat()
                val scaled = if (scale > 1f) {
                    Bitmap.createScaledBitmap(
                        original,
                        (original.width / scale).roundToInt().coerceAtLeast(1),
                        (original.height / scale).roundToInt().coerceAtLeast(1),
                        true,
                    )
                } else {
                    original
                }

                var quality = 78
                var encoded = ""
                val out = ByteArrayOutputStream()
                while (quality >= 30) {
                    out.reset()
                    scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                    encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                    if (DATA_URL_PREFIX.length + encoded.length <= MAX_BASE64_LENGTH) {
                        break
                    }
                    quality -= 12
                }
                if (scaled !== original) {
                    scaled.recycle()
                }
                original.recycle()

                val result = DATA_URL_PREFIX + encoded
                if (result.length > MAX_BASE64_LENGTH) {
                    Result.failure(IllegalStateException("ছবিটি খুব বড়, ছোট ছবি নির্বাচন করুন"))
                } else {
                    Result.success(result)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    fun isDataUrl(value: String): Boolean = value.startsWith("data:image/")

    fun decodeDataUrl(dataUrl: String): Bitmap? {
        return try {
            val commaIndex = dataUrl.indexOf(',')
            if (commaIndex == -1) return null
            val base64 = dataUrl.substring(commaIndex + 1)
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }
}
