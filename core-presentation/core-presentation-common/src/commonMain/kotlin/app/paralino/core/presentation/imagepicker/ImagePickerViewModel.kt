package app.paralino.core.presentation.imagepicker

import androidx.compose.ui.graphics.ImageBitmap
import app.paralino.core.domain.image.ImageSelection
import app.paralino.core.domain.image.PickedImageResult
import app.paralino.core.domain.image.asSelection
import app.paralino.core.logg
import app.paralino.core.models.base.ImageModel
import app.paralino.core.presentation.CoreViewModel
import app.paralino.core.presentation.common.AppSnackbarData
import app.paralino.core.presentation.common.SnackbarDuration
import app.paralino.core.presentation.common.onAction
import app.paralino.core.provider.localizedString
import app.paralino.core.resources.moko.MR
import app.paralino.core.resources.moko.button_open_settings
import app.paralino.core.resources.moko.error_generic_snacbar
import app.paralino.core.resources.moko.image_picker_camera_permission_denied
import app.paralino.core.resources.moko.image_picker_too_large
import app.paralino.core.utils.Emojis
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ImagePickerViewModel(
    private val request: ImagePickerRequest,
    private val imagePickerResultsDistributor: ImagePickerResultsDistributor,
) : CoreViewModel() {

    private val _uiState = MutableStateFlow(
        ImagePickerScreenState(
            icons = when (request.type) {
                ImagePickerRequestType.USER -> Emojis.userEmojis
                ImagePickerRequestType.GROUP,
                ImagePickerRequestType.PLACE,
                ImagePickerRequestType.PRIVACY_ZONE -> Emojis.groupEmojis
            }.map { ImageModel.emoji(it) },
            canPickPhoto = request.type != ImagePickerRequestType.PRIVACY_ZONE
        )
    )
    val uiState: Flow<ImagePickerScreenState> = _uiState

    private val _eventChannel = Channel<ImagePickerScreenEvent>()
    val events = _eventChannel.receiveAsFlow()

    val selectedImage: ImageModel? = request.selectedImage

    val hasPendingRequest: Boolean get() = imagePickerResultsDistributor.hasPendingRequest(request)

    fun onEvent(event: ImagePickerScreenUiEvent) {
        when (event) {
            is ImagePickerScreenUiEvent.OnIconClick -> {
                imagePickerResultsDistributor.send(request, event.image.asSelection())
                coroutineScope.launch {
                    _eventChannel.send(ImagePickerScreenEvent.ImagePicked)
                }
            }

            ImagePickerScreenUiEvent.OnPhotosClick -> {
                _uiState.update { it.copy(isPhotosLoading = true) }
            }

            ImagePickerScreenUiEvent.OnFilesClick -> {
                _uiState.update { it.copy(isFilesLoading = true) }
            }

            ImagePickerScreenUiEvent.OnCameraClick -> {
                _uiState.update { it.copy(isCameraLoading = true) }
            }

            is ImagePickerScreenUiEvent.OnPhotoPickerResult -> {
                when (val result = event.result) {
                    PickedImageResult.Cancelled -> {
                        _uiState.update { it.withPickerLoadingStopped() }
                    }

                    PickedImageResult.TooLarge -> {
                        _uiState.update { it.withPickerLoadingStopped() }
                        messageDispatcher.showSnackbar(
                            MR.strings.image_picker_too_large.localizedString(PickedImageResult.MAX_PICKED_IMAGE_MB)
                        )
                    }

                    PickedImageResult.Failed -> {
                        _uiState.update { it.withPickerLoadingStopped() }
                        messageDispatcher.showSnackbar(MR.strings.error_generic_snacbar.localizedString())
                    }

                    PickedImageResult.PermissionDenied -> {
                        _uiState.update { it.withPickerLoadingStopped() }
                        coroutineScope.launch {
                            messageDispatcher.showSnackbarForResult(
                                AppSnackbarData(
                                    text = MR.strings.image_picker_camera_permission_denied.localizedString(),
                                    actionText = MR.strings.button_open_settings.localizedString(),
                                    duration = SnackbarDuration.Long,
                                    id = "camera_permission"
                                )
                            )?.result?.onAction {
                                _eventChannel.trySend(ImagePickerScreenEvent.OpenAppSettings)
                            }
                        }
                    }

                    is PickedImageResult.Picked -> {
                        coroutineScope.launch {
                            val image = withContext(Dispatchers.Default) {
                                try {
                                    ImageProcessor.decode(result.bytes, maxSize = 2048)
                                } catch (e: Exception) {
                                    logg.e("Failed to decode photo: ${e::class.simpleName}")
                                    null
                                }
                            }
                            _uiState.update { it.withPickerLoadingStopped().copy(cropImage = image) }
                            if (image == null) {
                                messageDispatcher.showSnackbar(MR.strings.error_generic_snacbar.localizedString())
                            }
                        }
                    }
                }
            }

            is ImagePickerScreenUiEvent.OnCropConfirm -> {
                val state = _uiState.value
                val image = state.cropImage ?: return
                if (state.isCropLoading) return

                _uiState.update { it.copy(isCropLoading = true) }
                coroutineScope.launch {
                    val photo = withContext(Dispatchers.Default) { cropPhoto(image, event.config) }
                    _uiState.update { it.copy(isCropLoading = false) }
                    if (photo == null) {
                        messageDispatcher.showSnackbar(MR.strings.error_generic_snacbar.localizedString())
                        return@launch
                    }
                    imagePickerResultsDistributor.send(request, photo)
                    _eventChannel.send(ImagePickerScreenEvent.ImagePicked)
                }
            }

            ImagePickerScreenUiEvent.OnCropCancel -> {
                if (_uiState.value.isCropLoading) return
                _uiState.update { it.copy(cropImage = null) }
            }
        }
    }

    private fun ImagePickerScreenState.withPickerLoadingStopped() = copy(
        isPhotosLoading = false,
        isFilesLoading = false,
        isCameraLoading = false
    )

    private fun cropPhoto(image: ImageBitmap, config: ImageCropConfig): ImageSelection.NewPhoto? {
        return try {
            val cropped = ImageProcessor.crop(image = image, crop = config, outputSize = 512)
            ImageSelection.NewPhoto(jpegBytes = ImageProcessor.encodeJpeg(cropped, quality = 85))
        } catch (e: Exception) {
            logg.e("Failed to crop photo: ${e::class.simpleName}")
            null
        }
    }
}
