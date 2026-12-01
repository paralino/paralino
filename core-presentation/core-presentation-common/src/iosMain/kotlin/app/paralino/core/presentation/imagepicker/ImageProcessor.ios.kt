package app.paralino.core.presentation.imagepicker

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import app.paralino.core.logg
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.ptr
import kotlinx.cinterop.usePinned
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo
import platform.CoreFoundation.CFDataRef
import platform.CoreFoundation.CFDictionaryCreateMutable
import platform.CoreFoundation.CFDictionarySetValue
import platform.CoreFoundation.CFRelease
import platform.CoreFoundation.kCFBooleanTrue
import platform.CoreFoundation.kCFTypeDictionaryKeyCallBacks
import platform.CoreFoundation.kCFTypeDictionaryValueCallBacks
import platform.CoreGraphics.CGBitmapContextCreate
import platform.CoreGraphics.CGColorSpaceCreateDeviceRGB
import platform.CoreGraphics.CGColorSpaceRelease
import platform.CoreGraphics.CGContextDrawImage
import platform.CoreGraphics.CGContextRelease
import platform.CoreGraphics.CGImageAlphaInfo
import platform.CoreGraphics.CGImageGetHeight
import platform.CoreGraphics.CGImageRef
import platform.CoreGraphics.CGImageGetWidth
import platform.CoreGraphics.CGImageRelease
import platform.CoreGraphics.CGRectMake
import platform.Foundation.CFBridgingRetain
import platform.Foundation.NSData
import platform.Foundation.NSNumber
import platform.Foundation.dataWithBytes
import platform.ImageIO.CGImageSourceCreateThumbnailAtIndex
import platform.ImageIO.CGImageSourceCreateWithData
import platform.ImageIO.kCGImageSourceCreateThumbnailFromImageAlways
import platform.ImageIO.kCGImageSourceCreateThumbnailWithTransform
import platform.ImageIO.kCGImageSourceThumbnailMaxPixelSize
import platform.UIKit.UIImage

fun ImageProcessor.decodeUIImage(bytes: ByteArray, maxSize: Int): UIImage? = platformDecodeUIImage(bytes, maxSize)

@OptIn(ExperimentalForeignApi::class)
internal fun platformDecodeUIImage(bytes: ByteArray, maxSize: Int): UIImage? {
    val cgImage = decodeThumbnail(bytes, maxSize) ?: return null
    val image = UIImage.imageWithCGImage(cgImage)
    CGImageRelease(cgImage)
    return image
}

@OptIn(ExperimentalForeignApi::class)
internal actual fun platformDecodeImage(bytes: ByteArray, maxSize: Int): ImageBitmap? {
    val cgImage = decodeThumbnail(bytes, maxSize) ?: return null

    val width = CGImageGetWidth(cgImage).toInt()
    val height = CGImageGetHeight(cgImage).toInt()
    val pixels = ByteArray(width * height * 4)
    pixels.usePinned {
        val colorSpace = CGColorSpaceCreateDeviceRGB()
        val context = CGBitmapContextCreate(
            data = it.addressOf(0),
            width = width.convert(),
            height = height.convert(),
            bitsPerComponent = 8u,
            bytesPerRow = (width * 4).convert(),
            space = colorSpace,
            bitmapInfo = CGImageAlphaInfo.kCGImageAlphaPremultipliedLast.value
        )
        CGContextDrawImage(context, CGRectMake(0.0, 0.0, width.toDouble(), height.toDouble()), cgImage)
        CGContextRelease(context)
        CGColorSpaceRelease(colorSpace)
    }
    CGImageRelease(cgImage)

    val imageInfo = ImageInfo(width, height, ColorType.RGBA_8888, ColorAlphaType.PREMUL)
    return Image.makeRaster(imageInfo, pixels, width * 4).toComposeImageBitmap()
}

internal actual fun platformEncodeJpeg(image: ImageBitmap, quality: Int): ByteArray {
    val data = Image.makeFromBitmap(image.asSkiaBitmap()).encodeToData(EncodedImageFormat.JPEG, quality)
    return data?.bytes ?: ByteArray(0)
}

@OptIn(ExperimentalForeignApi::class)
private fun decodeThumbnail(bytes: ByteArray, maxSize: Int): CGImageRef? {
    if (bytes.isEmpty()) return null

    val data = bytes.usePinned { NSData.dataWithBytes(it.addressOf(0), bytes.size.convert()) }
    val cfData = CFBridgingRetain(data) as CFDataRef?
    val source = CGImageSourceCreateWithData(cfData, null)
    CFRelease(cfData)
    if (source == null) {
        logg.e("Failed to decode image: unsupported data")
        return null
    }

    // thumbnail api scales while decoding and applies exif orientation with the transform option
    val maxSizeNumber = CFBridgingRetain(NSNumber(int = maxSize))
    val options = CFDictionaryCreateMutable(null, 3, kCFTypeDictionaryKeyCallBacks.ptr, kCFTypeDictionaryValueCallBacks.ptr)
    CFDictionarySetValue(options, kCGImageSourceCreateThumbnailFromImageAlways, kCFBooleanTrue)
    CFDictionarySetValue(options, kCGImageSourceCreateThumbnailWithTransform, kCFBooleanTrue)
    CFDictionarySetValue(options, kCGImageSourceThumbnailMaxPixelSize, maxSizeNumber)
    val cgImage = CGImageSourceCreateThumbnailAtIndex(source, 0u, options)
    CFRelease(options)
    CFRelease(maxSizeNumber)
    CFRelease(source)
    if (cgImage == null) {
        logg.e("Failed to decode image")
    }
    return cgImage
}
