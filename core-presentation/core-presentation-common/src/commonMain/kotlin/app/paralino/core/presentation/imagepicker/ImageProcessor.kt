package app.paralino.core.presentation.imagepicker

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import kotlin.math.min

/**
 * This is how the image sits in a square crop viewport. Scale 1 = the image just covers the viewport (shorter side fits),
 * centered. [offset] is in fractions of the viewport size, applied after [scale] and [rotation] (degrees).
 */
data class ImageCropConfig(
    val scale: Float = 1f,
    val rotation: Float = 0f,
    val offset: Offset = Offset.Zero,
)

object ImageProcessor {

    fun decode(bytes: ByteArray, maxSize: Int): ImageBitmap? = platformDecodeImage(bytes, maxSize)

    fun crop(image: ImageBitmap, crop: ImageCropConfig, outputSize: Int): ImageBitmap {
        val output = ImageBitmap(outputSize, outputSize)
        val canvas = Canvas(output)
        val size = outputSize.toFloat()

        // to handle transparent images that turn black as jpeg
        canvas.drawRect(0f, 0f, size, size, Paint().apply { color = Color.White })

        val scale = size / min(image.width, image.height) * crop.scale
        canvas.translate(size / 2f + crop.offset.x * size, size / 2f + crop.offset.y * size)
        canvas.rotate(crop.rotation)
        canvas.scale(scale, scale)
        canvas.drawImage(
            image = image,
            topLeftOffset = Offset(-image.width / 2f, -image.height / 2f),
            paint = Paint().apply { filterQuality = FilterQuality.High }
        )
        return output
    }

    fun encodeJpeg(image: ImageBitmap, quality: Int): ByteArray = platformEncodeJpeg(image, quality)
}

internal expect fun platformDecodeImage(bytes: ByteArray, maxSize: Int): ImageBitmap?

internal expect fun platformEncodeJpeg(image: ImageBitmap, quality: Int): ByteArray
