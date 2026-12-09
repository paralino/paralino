package app.paralino.core.domain.image

import app.paralino.core.logg

class ImageCleanupUseCase {
    fun cleanup() {
        try {
            deleteImagePickerTempFiles()
        } catch (e: Exception) {
            logg.e("Failed to clean up image picker files: ${e::class.simpleName}")
        }
    }
}

internal expect fun deleteImagePickerTempFiles()
