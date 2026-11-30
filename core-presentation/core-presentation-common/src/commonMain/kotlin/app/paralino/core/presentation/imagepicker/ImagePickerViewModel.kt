package app.paralino.core.presentation.imagepicker

import androidx.compose.ui.graphics.ImageBitmap
import app.paralino.core.logg
import app.paralino.core.models.base.ImageModel
import app.paralino.core.presentation.CoreViewModel
import app.paralino.core.provider.localizedString
import app.paralino.core.resources.moko.MR
import app.paralino.core.resources.moko.error_generic_snacbar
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
            }.map { ImageModel.emoji(it) }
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
                imagePickerResultsDistributor.send(request, event.image)
                coroutineScope.launch {
                    _eventChannel.send(ImagePickerScreenEvent.ImagePicked)
                }
            }

            ImagePickerScreenUiEvent.OnPhotosClick -> {
                _uiState.update { it.copy(isPhotosLoading = true) }
            }

            is ImagePickerScreenUiEvent.OnPhotoPickerResult -> {
                val bytes = event.bytes
                if (bytes == null) {
                    _uiState.update { it.copy(isPhotosLoading = false) }
                    return
                }
                coroutineScope.launch {
                    val image = withContext(Dispatchers.Default) {
                        try {
                            ImageProcessor.decode(bytes, maxSize = 2048)
                        } catch (e: Exception) {
                            logg.e("Failed to decode photo", e)
                            null
                        }
                    }
                    _uiState.update { it.copy(isPhotosLoading = false, cropImage = image) }
                    if (image == null) {
                        messageDispatcher.showSnackbar(MR.strings.error_generic_snacbar.localizedString())
                    }
                }
            }

            is ImagePickerScreenUiEvent.OnCropConfirm -> {
                val state = _uiState.value
                val image = state.cropImage ?: return
                if (state.isCropLoading) return

                _uiState.update { it.copy(isCropLoading = true) }
                coroutineScope.launch {
                    val result = withContext(Dispatchers.Default) { cropPhoto(image, event.config) }
                    _uiState.update { it.copy(isCropLoading = false) }
                    if (result == null) {
                        messageDispatcher.showSnackbar(MR.strings.error_generic_snacbar.localizedString())
                        return@launch
                    }
                    logg.d("image_picker", "Photo cropped, ${result.size} bytes")
                    // TODO encrypt the photo and send it back
                    imagePickerResultsDistributor.send(request, state.icons.random())
                    _eventChannel.send(ImagePickerScreenEvent.ImagePicked)
                }
            }

            ImagePickerScreenUiEvent.OnCropCancel -> {
                if (_uiState.value.isCropLoading) return
                _uiState.update { it.copy(cropImage = null) }
            }
        }
    }

    private fun cropPhoto(image: ImageBitmap, config: ImageCropConfig): ByteArray? {
        return try {
            val cropped = ImageProcessor.crop(image = image, crop = config, outputSize = 512)
            ImageProcessor.encodeJpeg(cropped, quality = 85)
        } catch (e: Exception) {
            logg.e("Failed to crop photo", e)
            null
        }
    }
}
