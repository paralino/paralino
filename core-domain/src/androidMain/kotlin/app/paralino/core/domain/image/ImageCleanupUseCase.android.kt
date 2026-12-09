package app.paralino.core.domain.image

import app.paralino.core.provider.CoreAppClass
import java.io.File

internal actual fun deleteImagePickerTempFiles() {
    File(CoreAppClass.instance.cacheDir, PickedImageResult.IMAGE_PICKER_CACHE_DIR).deleteRecursively()
}
