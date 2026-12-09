package app.paralino.core.models.raw

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PersonalCodeRaw constructor(
    @SerialName("\$id")
    val id: String,
    val keyId: String,
    val ownerUserId: String,
    val encryptedCode: String,
    val encryptedCodeUserData: String?,
    val userKeyVersion: Long?,
    val imagePath: String? = null,
) {
    companion object {
        fun from(map: Map<String, Any>): PersonalCodeRaw {
            return PersonalCodeRaw(
                id = map["\$id"] as String,
                keyId = map["keyId"] as String,
                ownerUserId = map["ownerUserId"] as String,
                encryptedCode = map["encryptedCode"] as String,
                encryptedCodeUserData = map["encryptedCodeUserData"] as? String?,
                userKeyVersion = (map["userKeyVersion"] as? Number?)?.toLong(),
                imagePath = map["imagePath"] as? String,
            )
        }
    }
}
