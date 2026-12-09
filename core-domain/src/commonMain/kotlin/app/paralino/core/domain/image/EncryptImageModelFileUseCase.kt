package app.paralino.core.domain.image

import app.paralino.core.crypto.CryptoCore
import app.paralino.core.models.base.ImageFileData
import app.paralino.core.models.base.ImageModel
import app.paralino.core.models.base.ImageType
import kotlin.io.encoding.Base64

class EncryptImageModelFileUseCase(
    private val cryptoCore: CryptoCore,
    private val resolveImage: ResolveEncryptedImageFileUseCase,
) {

    suspend fun encryptIfNeededWithNewKey(
        image: ImageSelection,
        currentImage: ImageModel?,
    ): EncryptedImageModel {
        return when (image) {
            is ImageSelection.NewPhoto -> encryptWithNewKey(image.jpegBytes)
            is ImageSelection.Existing -> {
                if (image.model.getImageType() != ImageType.fileWithKey) {
                    return EncryptedImageModel(
                        imageModel = image.model,
                        imagePath = null,
                        encryptedImageData = null
                    )
                }

                val currentImagePath = currentImage?.path
                if (!currentImagePath.isNullOrBlank() && isSameImageOrUnknown(image.model, currentImage)) {
                    // keep the same image
                    EncryptedImageModel(
                        imageModel = currentImage,
                        imagePath = currentImagePath,
                        encryptedImageData = null
                    )
                } else {
                    // since every object needs its own file, copy the local one with a new key
                    val jpegBytes = resolveImage.read(image.model)
                    if (jpegBytes != null) {
                        encryptWithNewKey(jpegBytes)
                    } else {
                        EncryptedImageModel(
                            imageModel = ImageModel.placeholder(),
                            imagePath = null,
                            encryptedImageData = null
                        )
                    }
                }
            }
        }
    }

    private suspend fun isSameImageOrUnknown(a: ImageModel, b: ImageModel): Boolean {
        if (a.image == b.image) return true
        val aBytes = resolveImage.read(a) ?: return true
        val bBytes = resolveImage.read(b) ?: return true
        return aBytes.contentEquals(bBytes)
    }

    private suspend fun encryptWithNewKey(jpegBytes: ByteArray): EncryptedImageModel {
        val key = cryptoCore.getNewSymmetricKey()
        val encryptedBytes = cryptoCore.encryptBytesWithKey(data = jpegBytes, key = key)
        return EncryptedImageModel(
            imageModel = ImageModel.file(ImageFileData(v = ImageFileData.VERSION, key = key)),
            imagePath = null,
            encryptedImageData = Base64.encode(encryptedBytes)
        )
    }
}

data class EncryptedImageModel(
    val imageModel: ImageModel,
    // current image to keep it, null = no image or a new one
    val imagePath: String?,
    val encryptedImageData: String?,
)
