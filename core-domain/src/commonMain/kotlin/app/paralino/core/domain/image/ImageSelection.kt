package app.paralino.core.domain.image

import app.paralino.core.models.base.ImageModel

sealed class ImageSelection {
    data class Existing(val model: ImageModel) : ImageSelection()
    class NewPhoto(val jpegBytes: ByteArray) : ImageSelection()

    val existingModel: ImageModel? get() = (this as? Existing)?.model
}

fun ImageModel.asSelection(): ImageSelection = ImageSelection.Existing(this)
