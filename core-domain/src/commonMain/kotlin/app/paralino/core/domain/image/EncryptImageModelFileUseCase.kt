package app.paralino.core.domain.image

import app.paralino.core.crypto.CryptoCore
import app.paralino.core.models.base.ImageFileData
import app.paralino.core.models.base.ImageModel
import app.paralino.core.models.base.ImageType
import kotlin.io.encoding.Base64

class EncryptImageModelFileUseCase(
    private val cryptoCore: CryptoCore,
) {

    suspend fun encryptIfNeededWithNewKey(
        image: ImageSelection,
        currentImage: ImageModel?,
        currentImagePath: String?,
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

                if (currentImage?.getImageType() == ImageType.fileWithKey && !currentImagePath.isNullOrBlank()) {
                    // keep the same image
                    EncryptedImageModel(
                        imageModel = currentImage,
                        imagePath = currentImagePath,
                        encryptedImageData = null
                    )
                } else {
                    // TODO download and decrypt the image, then encrypt it with a new key
                    EncryptedImageModel(
                        imageModel = ImageModel.placeholder(),
                        imagePath = null,
                        encryptedImageData = null
                    )
                }
            }
        }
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
