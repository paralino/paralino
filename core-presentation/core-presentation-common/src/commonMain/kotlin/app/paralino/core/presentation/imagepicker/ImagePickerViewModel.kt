package app.paralino.core.presentation.imagepicker

import app.paralino.core.models.base.ImageModel
import app.paralino.core.presentation.CoreViewModel
import app.paralino.core.utils.Emojis

class ImagePickerViewModel(
    private val request: ImagePickerRequest,
    private val imagePickerResultsDistributor: ImagePickerResultsDistributor,
) : CoreViewModel() {

    val images: List<ImageModel> = when (request.type) {
        ImagePickerRequestType.USER -> Emojis.userEmojis
        ImagePickerRequestType.GROUP,
        ImagePickerRequestType.PLACE,
        ImagePickerRequestType.PRIVACY_ZONE -> Emojis.groupEmojis
    }.map { ImageModel.emoji(it) }

    val selectedImage: ImageModel? = request.selectedImage

    val hasPendingRequest: Boolean get() = imagePickerResultsDistributor.hasPendingRequest(request)

    fun onImagePicked(image: ImageModel) {
        imagePickerResultsDistributor.send(request, image)
    }
}
