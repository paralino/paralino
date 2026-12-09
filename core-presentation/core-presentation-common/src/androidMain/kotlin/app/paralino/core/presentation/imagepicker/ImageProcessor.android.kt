package app.paralino.core.presentation.imagepicker

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import app.paralino.core.logg
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import kotlin.math.max
import kotlin.math.roundToInt

internal actual fun platformDecodeImage(bytes: ByteArray, maxSize: Int): ImageBitmap? {
    return try {
        // ImageDecoder applies exif orientation and scales while decoding
        val source = ImageDecoder.createSource(ByteBuffer.wrap(bytes))
        ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            // hardware bitmaps can't be drawn into a software canvas
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val width = info.size.width
            val height = info.size.height
            val scale = maxSize.toFloat() / max(width, height)
            if (scale < 1f) {
                decoder.setTargetSize(
                    (width * scale).roundToInt().coerceAtLeast(1),
                    (height * scale).roundToInt().coerceAtLeast(1)
                )
            }
        }.asImageBitmap()
    } catch (e: Exception) {
        logg.e("Failed to decode image: ${e::class.simpleName}")
        null
    }
}

internal actual fun platformEncodeJpeg(image: ImageBitmap, quality: Int): ByteArray {
    val stream = ByteArrayOutputStream()
    image.asAndroidBitmap().compress(Bitmap.CompressFormat.JPEG, quality, stream)
    return stream.toByteArray()
}
