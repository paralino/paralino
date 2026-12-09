package app.paralino.core.domain.image

sealed class PickedImageResult {
    class Picked(val bytes: ByteArray) : PickedImageResult()
    data object Cancelled : PickedImageResult()
    data object TooLarge : PickedImageResult()
    data object Failed : PickedImageResult()
    data object PermissionDenied : PickedImageResult()

    companion object {
        const val IMAGE_PICKER_CACHE_DIR = "imagepicker"
        const val MAX_PICKED_IMAGE_MB = 30
        const val MAX_PICKED_IMAGE_BYTES = MAX_PICKED_IMAGE_MB * 1024 * 1024
    }
}
