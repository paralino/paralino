package app.paralino.core.presentation.imagepicker

import app.paralino.core.logg
import app.paralino.core.models.base.ImageModel
import app.paralino.core.presentation.CoreViewModel
import app.paralino.core.utils.Emojis
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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
                _uiState.update { it.copy(isPhotosLoading = false) }
                val bytes = event.bytes ?: return
                // TODO process and crop the photo
                logg.d("image_picker", "Photo picked, ${bytes.size} bytes")
            }
        }
    }
}
