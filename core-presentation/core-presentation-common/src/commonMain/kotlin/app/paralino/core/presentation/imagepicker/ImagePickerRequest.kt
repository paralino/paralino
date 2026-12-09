package app.paralino.core.presentation.imagepicker

import app.paralino.core.models.base.ImageModel
import kotlinx.serialization.Serializable

enum class ImagePickerRequestType {
    USER, GROUP, PLACE, PRIVACY_ZONE
}

@Serializable
data class ImagePickerRequest(
    val requestKey: String,
    val type: ImagePickerRequestType,
    val resourceId: String?,
    val selectedImage: ImageModel?,
)
