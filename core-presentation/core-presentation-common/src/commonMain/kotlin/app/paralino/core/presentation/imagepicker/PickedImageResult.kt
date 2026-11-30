package app.paralino.core.presentation.imagepicker

const val MAX_PICKED_IMAGE_MB = 30
const val MAX_PICKED_IMAGE_BYTES = MAX_PICKED_IMAGE_MB * 1024 * 1024

sealed class PickedImageResult {
    class Picked(val bytes: ByteArray) : PickedImageResult()
    data object Cancelled : PickedImageResult()
    data object TooLarge : PickedImageResult()
    data object Failed : PickedImageResult()
    data object PermissionDenied : PickedImageResult()
}
