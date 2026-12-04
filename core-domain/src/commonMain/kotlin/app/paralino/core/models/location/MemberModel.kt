package app.paralino.core.models.location

import app.paralino.core.appPrefs
import app.paralino.core.domain.crypto.group.VerificationResult
import app.paralino.core.models.CryptoResource
import app.paralino.core.models.base.ImageModel
import app.paralino.core.models.data
import app.paralino.core.models.group.GroupSettings
import app.paralino.core.models.group.UserGroup
import app.paralino.core.models.user.UserPersonalCode
import app.paralino.core.utils.Emojis
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
data class MemberModel constructor(
    val id: String,
    val groupId: String,
    val userId: String,
    val groupKeyVersion: Long,
    val verification: String,
    @Contextual
    val memberData: CryptoResource<MemberModelData>,
    @Contextual
    val paralinoId: CryptoResource<MemberModelParalinoIdData>,
    val settings: GroupSettings?,
    val verificationResult: VerificationResult,
    val enforceMemberAuthentication: Boolean,
    val createdAt: Instant?,
    val imagePath: String?,
) {

    val nameOrNull: String? get() = memberData.data?.name
    val imageOrNull: ImageModel? get() = memberData.data?.image
    val name: String get() = nameOrNull ?: "---"
    val image: ImageModel get() = imageOrNull ?: ImageModel.emoji(Emojis.lock)
    val isVerified: Boolean get() = verificationResult.isVerified(includeMemberVerification = enforceMemberAuthentication)

}

@Serializable
data class MemberModelWithLocations(
    val member: MemberModel,
    val locations: List<MemberLocation>
) {
    val hasLocation: Boolean get() = locations.firstNotNullOfOrNull { it.locationData.data } != null
    val isActive: Boolean get() = locations.firstOrNull { it.locationAwareStatusType == MemberDeviceStatusType.ACTIVE } != null
    val currentDeviceLocation: MemberLocation? get() {
        return locations.firstOrNull { it.deviceId == appPrefs.deviceId && it.userId == appPrefs.userId }
    }
}

@Serializable
data class MemberModelWithLocationsAndGroup(
    val group: UserGroup,
    val member: MemberModelWithLocations
)

@Serializable
data class MemberModelData constructor(
    val name: String,
    val image: ImageModel? = null
)

@Serializable
data class MemberModelParalinoIdData constructor(
    val paralinoId: String?,
) {
    val formattedCode: String? get() = paralinoId?.let { UserPersonalCode.formattedCode(it) }
}