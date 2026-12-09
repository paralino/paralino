package app.paralino.core.domain.image

import app.paralino.core.provider.CoreAppClass
import java.io.File
import java.io.IOException

internal actual fun imagesRootDirectory(): String {
    return File(CoreAppClass.instance.filesDir, "images").path
}

internal actual fun fileExists(path: String): Boolean = File(path).isFile

internal actual fun readFile(path: String): ByteArray = File(path).readBytes()

internal actual fun writeFileAtomically(path: String, bytes: ByteArray) {
    val file = File(path)
    file.parentFile?.mkdirs()
    val temp = File(file.parentFile, "${file.name}.tmp")
    temp.writeBytes(bytes)
    if (!temp.renameTo(file)) {
        temp.delete()
        throw IOException("Unable to move image file into place")
    }
}

internal actual fun deleteFileOrDirectory(path: String) {
    File(path).deleteRecursively()
}

internal actual fun listDirectory(path: String): List<String> {
    return File(path).list()?.toList().orEmpty()
}
