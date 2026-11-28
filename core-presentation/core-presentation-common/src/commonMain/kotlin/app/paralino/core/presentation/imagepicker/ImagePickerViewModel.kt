package app.paralino.core.presentation.imagepicker

import app.paralino.core.models.base.ImageModel
import app.paralino.core.presentation.CoreViewModel

class ImagePickerViewModel(
    private val requestKey: String,
    private val imagePickerResultsDistributor: ImagePickerResultsDistributor,
) : CoreViewModel() {

    val hasPendingRequest: Boolean get() = imagePickerResultsDistributor.hasPendingRequest(requestKey)

    fun onImagePicked(image: ImageModel) {
        imagePickerResultsDistributor.send(requestKey, image)
    }
}
