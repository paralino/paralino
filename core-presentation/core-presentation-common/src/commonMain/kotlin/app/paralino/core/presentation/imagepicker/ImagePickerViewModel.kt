package app.paralino.core.presentation.imagepicker

import app.paralino.core.logg
import app.paralino.core.models.base.ImageModel
import app.paralino.core.presentation.CoreViewModel
import app.paralino.core.provider.localizedString
import app.paralino.core.resources.moko.*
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
                    val result = withContext(Dispatchers.Default) { processPhoto(bytes) }
                    _uiState.update { it.copy(isPhotosLoading = false) }
                    if (result == null) {
                        messageDispatcher.showSnackbar(MR.strings.error_generic_snacbar.localizedString())
                        return@launch
                    }
                    // TODO crop step, encryption and sending the result
                    logg.d("image_picker", "Photo processed, ${bytes.size} -> ${result.size} bytes")
                }
            }
        }
    }

    private fun processPhoto(bytes: ByteArray): ByteArray? {
        return try {
            val image = ImageProcessor.decode(bytes, maxSize = 2048) ?: return null
            // TODO use the crop picked by the user in the crop step
            val cropped = ImageProcessor.crop(image = image, crop = ImageCropConfig(), outputSize = 512)
            ImageProcessor.encodeJpeg(cropped, quality = 85)
        } catch (e: Exception) {
            logg.e("Failed to process photo", e)
            null
        }
    }
}
