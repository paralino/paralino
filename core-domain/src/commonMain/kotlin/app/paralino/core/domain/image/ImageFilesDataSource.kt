package app.paralino.core.domain.image

class ImageFilesDataSource {

    private val root: String by lazy { imagesRootDirectory() }

    fun filePath(path: ImagePath): String {
        return "$root/${path.bucketId}/${path.fileId}"
    }

    fun exists(path: ImagePath): Boolean {
        return fileExists(filePath(path))
    }

    fun read(path: ImagePath): ByteArray {
        return readFile(filePath(path))
    }

    fun save(path: ImagePath, bytes: ByteArray) {
        writeFileAtomically(path = filePath(path), bytes = bytes)
    }

    fun delete(path: ImagePath) {
        deleteFileOrDirectory(filePath(path))
    }

    fun deleteAll() {
        deleteFileOrDirectory(root)
    }

    fun storedImagePaths(): List<ImagePath> {
        return listDirectory(root).flatMap { bucketId ->
            listDirectory("$root/$bucketId").mapNotNull { fileId -> ImagePath.parse("$bucketId/$fileId") }
        }
    }
}

data class ImagePath(val bucketId: String, val fileId: String) {

    // Server image path "<bucketId>/<fileId>"
    val value: String get() = "$bucketId/$fileId"

    companion object {
        private val idRegex = Regex("[A-Za-z0-9._-]+")

        fun parse(imagePath: String?): ImagePath? {
            val parts = imagePath?.split('/') ?: return null
            if (parts.size != 2) return null
            if (parts.any { !idRegex.matches(it) || it == "." || it == ".." }) return null
            return ImagePath(bucketId = parts[0], fileId = parts[1])
        }
    }
}


// writes to a temp file first, so a half written file is never seen as downloaded
internal expect fun writeFileAtomically(path: String, bytes: ByteArray)
internal expect fun imagesRootDirectory(): String
internal expect fun fileExists(path: String): Boolean
internal expect fun readFile(path: String): ByteArray
internal expect fun deleteFileOrDirectory(path: String)
internal expect fun listDirectory(path: String): List<String>
