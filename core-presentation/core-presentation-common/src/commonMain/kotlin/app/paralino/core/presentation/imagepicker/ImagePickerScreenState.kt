package app.paralino.core.presentation.imagepicker

import app.paralino.core.models.base.ImageModel

data class ImagePickerScreenState(
    val icons: List<ImageModel> = emptyList(),
    val isPhotosLoading: Boolean = false,
)

sealed class ImagePickerScreenEvent {
    data object ImagePicked : ImagePickerScreenEvent()
}

sealed class ImagePickerScreenUiEvent {
    data class OnIconClick(val image: ImageModel) : ImagePickerScreenUiEvent()
    data object OnPhotosClick : ImagePickerScreenUiEvent()
    class OnPhotoPickerResult(val bytes: ByteArray?) : ImagePickerScreenUiEvent()
}
