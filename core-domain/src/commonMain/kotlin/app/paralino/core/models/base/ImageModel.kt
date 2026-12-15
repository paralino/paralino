package app.paralino.core.models.base

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.Json

@Serializable(with = ImageModelStringSerializer::class)
data class ImageModel(val image: String = "", val path: String? = null) {

    fun withPath(path: String?): ImageModel {
        return if (getImageType() == ImageType.fileWithKey) copy(path = path) else this
    }

    fun getImageType(): ImageType? {
        return ImageType.values().firstOrNull { image.startsWith("${it.name}:") }
    }

    fun getImageValue(): String? {
        return getImageType()?.let { image.replaceFirst("${it.name}:", "") }
    }

    fun getImageValue(type: ImageType): String? {
        return getImageType()?.takeIf { it == type }?.let { image.replaceFirst("${it.name}:", "") }
    }

    fun takeIfValid(): ImageModel? {
        return this.takeIf { it.getImageType() != null }
    }

    fun getFileData(): ImageFileData? {
        val value = getImageValue(ImageType.fileWithKey) ?: return null
        return try {
            imageFileFormatter.decodeFromString<ImageFileData>(value)
        } catch (e: Exception) {
            null
        }
    }

    override fun toString(): String {
        val image = when (val type = getImageType()) {
            ImageType.fileWithKey -> "${type.name}:***"
            else -> image
        }
        return "ImageModel(image=$image, path=$path)"
    }

    companion object {
        fun emoji(emoji: String): ImageModel {
            return ImageModel(ImageType.emoji.createModel(emoji))
        }

        fun placeholder(): ImageModel {
            return ImageModel(ImageType.placeholder.createModel("value"))
        }

        fun file(data: ImageFileData): ImageModel {
            return ImageModel(ImageType.fileWithKey.createModel(imageFileFormatter.encodeToString(data)))
        }
    }
}

fun String.asImageModel(): ImageModel? {
    return ImageModel(this).takeIfValid()
}

@Serializable
data class ImageFileData(
    val v: Int,
    val key: String,
) {
    override fun toString(): String = "ImageFileData(v=$v, key=***)"

    companion object {
        const val VERSION = 1
    }
}

private val imageFileFormatter = Json {
    ignoreUnknownKeys = true
}

enum class ImageType {
    emoji, placeholder, fileWithKey;

    fun createModel(value: String): String {
        return "$name:$value"
    }
}

object ImageModelStringSerializer : KSerializer<ImageModel> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("ImageModel", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: ImageModel) {
        encoder.encodeString(value.image)
    }

    override fun deserialize(decoder: Decoder): ImageModel {
        val string = decoder.decodeString()
        return ImageModel(string)
    }
}