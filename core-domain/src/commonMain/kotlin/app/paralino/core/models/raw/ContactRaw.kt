package app.paralino.core.models.raw

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ContactRaw(
    @SerialName("\$id")
    val id: String,
    val ownerUserId: String,
    val contactUserId: String,
    // equals ownerUserId when the contact applies in all groups
    val groupId: String,
    val data: String,
    val userKeyVersion: Long,
    val imagePath: String?,
) {
    companion object {
        fun from(map: Map<String, Any>): ContactRaw {
            return ContactRaw(
                id = map["\$id"] as String,
                ownerUserId = map["ownerUserId"] as String,
                contactUserId = map["contactUserId"] as String,
                groupId = map["groupId"] as String,
                data = map["resourceData"] as String,
                userKeyVersion = (map["userKeyVersion"] as Number).toLong(),
                imagePath = map["imagePath"] as? String,
            )
        }
    }
}

fun List<ContactRaw>.forMember(groupId: String, userId: String): ContactRaw? {
    // contact set for the group wins over the one set for all groups (groupId == ownerUserId)
    val userContacts = filter { it.contactUserId == userId }
    return userContacts.firstOrNull { it.groupId == groupId }
        ?: userContacts.firstOrNull { it.groupId == it.ownerUserId }
}
