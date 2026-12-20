package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Base64
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max

object CoverImageUtils {
    private const val MAX_DIMENSION = 560
    private const val MAX_BASE64_LENGTH = 420_000
    private const val DATA_URL_PREFIX = "data:image/jpeg;base64,"

    suspend fun encodeUriToCompactDataUrl(context: Context, uri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { input ->
                    BitmapFactory.decodeStream(input, null, boundsOpts)
                }
                val sampleSize = computeSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, MAX_DIMENSION * 2)
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }

                val decoded = context.contentResolver.openInputStream(uri)?.use { input ->
                    BitmapFactory.decodeStream(input, null, decodeOpts)
                } ?: return@withContext Result.failure(IllegalStateException("Could not open selected image"))

                val scaled = scaleDownIfNeeded(decoded, MAX_DIMENSION)
                var quality = 66
                var encoded: String
                do {
                    val out = ByteArrayOutputStream()
                    scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                    val base64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                    encoded = "$DATA_URL_PREFIX$base64"
                    quality -= 10
                } while (encoded.length > MAX_BASE64_LENGTH && quality >= 26)

                if (scaled !== decoded) {
                    scaled.recycle()
                }
                decoded.recycle()

                if (encoded.length > MAX_BASE64_LENGTH) {
                    Result.failure(IllegalArgumentException("Image is too large — please choose a smaller photo."))
                } else {
                    Result.success(encoded)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    fun decodeDataUrl(dataUrl: String): ImageBitmap? {
        if (dataUrl.isBlank()) return null
        return try {
            val cleanBase64 = dataUrl.substringAfter("base64,", dataUrl)
            val bytes = Base64.decode(cleanBase64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    private fun computeSampleSize(width: Int, height: Int, target: Int): Int {
        var inSampleSize = 1
        if (height > target || width > target) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while ((halfHeight / inSampleSize) >= target && (halfWidth / inSampleSize) >= target) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val largest = max(bitmap.width, bitmap.height)
        if (largest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / largest.toFloat()
        val matrix = Matrix().apply { postScale(ratio, ratio) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}

@Composable
fun rememberDecodedCoverImage(dataUrl: String): ImageBitmap? {
    return remember(dataUrl) {
        CoverImageUtils.decodeDataUrl(dataUrl)
    }
}
