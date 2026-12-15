@file:OptIn(ExperimentalForeignApi::class)

package app.paralino.core.domain.image

import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.readBytes
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.usePinned
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask
import platform.Foundation.dataWithBytes
import platform.Foundation.dataWithContentsOfFile
import platform.Foundation.writeToFile

internal actual fun imagesRootDirectory(): String {
    val urls = NSFileManager.defaultManager.URLsForDirectory(NSApplicationSupportDirectory, NSUserDomainMask)
    val base = (urls.firstOrNull() as? NSURL)?.path ?: error("Missing application support directory")
    return "$base/images"
}

internal actual fun fileExists(path: String): Boolean = NSFileManager.defaultManager.fileExistsAtPath(path)

internal actual fun readFile(path: String): ByteArray {
    val data = NSData.dataWithContentsOfFile(path) ?: error("Unable to read image file")
    val size = data.length.toInt()
    if (size == 0) return ByteArray(0)
    return data.bytes!!.reinterpret<ByteVar>().readBytes(size)
}

internal actual fun writeFileAtomically(path: String, bytes: ByteArray) {
    val directory = path.substringBeforeLast('/')
    NSFileManager.defaultManager.createDirectoryAtPath(directory, withIntermediateDirectories = true, attributes = null, error = null)

    val data = if (bytes.isEmpty()) NSData() else bytes.usePinned { NSData.dataWithBytes(it.addressOf(0), bytes.size.convert()) }
    // atomically writes to a temp file and moves it into place
    if (!data.writeToFile(path, atomically = true)) {
        error("Unable while writing image file")
    }
}

internal actual fun deleteFileOrDirectory(path: String) {
    NSFileManager.defaultManager.removeItemAtPath(path, error = null)
}

internal actual fun listDirectory(path: String): List<String> {
    return NSFileManager.defaultManager.contentsOfDirectoryAtPath(path, error = null)?.filterIsInstance<String>().orEmpty()
}
