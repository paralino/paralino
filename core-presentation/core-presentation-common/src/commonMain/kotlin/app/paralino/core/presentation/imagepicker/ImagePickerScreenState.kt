package app.paralino.core.presentation.imagepicker

import androidx.compose.ui.graphics.ImageBitmap
import app.paralino.core.models.base.ImageModel

data class ImagePickerScreenState(
    val icons: List<ImageModel> = emptyList(),
    val isPhotosLoading: Boolean = false,
    val isFilesLoading: Boolean = false,
    val cropImage: ImageBitmap? = null,
    val isCropLoading: Boolean = false,
) {
    val isCropping: Boolean get() = cropImage != null
    val isPickerLoading: Boolean get() = isPhotosLoading || isFilesLoading
}

sealed class ImagePickerScreenEvent {
    data object ImagePicked : ImagePickerScreenEvent()
}

sealed class ImagePickerScreenUiEvent {
    data class OnIconClick(val image: ImageModel) : ImagePickerScreenUiEvent()
    data object OnPhotosClick : ImagePickerScreenUiEvent()
    data object OnFilesClick : ImagePickerScreenUiEvent()
    data class OnPhotoPickerResult(val result: PickedImageResult) : ImagePickerScreenUiEvent()
    data class OnCropConfirm(val config: ImageCropConfig) : ImagePickerScreenUiEvent()
    data object OnCropCancel : ImagePickerScreenUiEvent()
}
