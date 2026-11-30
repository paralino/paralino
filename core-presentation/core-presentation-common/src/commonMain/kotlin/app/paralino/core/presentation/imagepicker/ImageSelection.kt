package app.paralino.core.presentation.imagepicker

import androidx.compose.ui.graphics.ImageBitmap
import app.paralino.core.models.base.ImageModel

sealed class ImageSelection {
    data class Existing(val model: ImageModel) : ImageSelection()
    class NewPhoto(val jpegBytes: ByteArray, val bitmap: ImageBitmap) : ImageSelection()

    val existingModel: ImageModel? get() = (this as? Existing)?.model

    // TODO encrypt and upload new photos on save, until then they are saved as [fallback]
    fun modelForSaving(fallback: ImageModel): ImageModel {
        return when (this) {
            is Existing -> model
            is NewPhoto -> fallback
        }
    }
}

fun ImageModel.asSelection(): ImageSelection = ImageSelection.Existing(this)
