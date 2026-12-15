package app.paralino.core.models.raw

import kotlinx.serialization.Serializable


@Serializable
data class CreateGroupPayload constructor(
    val encryptedGroupKey: String,
    val signedPublicKey: String,
    val ownerIdentityKey: String,
    val groupMemberIntegrity: String,
    val userKeyVersion: Long,
    val serverIntegrity: String,
    val encryptedUserKeys: String,
    val keyId: String,
    val memberVerification: String,
    val groupData: String,
    val memberData: String,
    val paralinoId: String?,
    // base64 of the new encrypted image, null = no image
    val groupImageData: String?,
    val memberImageData: String?,
)

@Serializable
data class UpdateGroupPayload constructor(
    val groupId: String,
    val groupData: String,
    // current imagePath to keep it, null = no image; ignored when imageData is set
    val imagePath: String?,
    val groupImageData: String?,
)

@Serializable
data class CreateGroupMemberPayload constructor(
    val groupId: String,
    val codeKeyId: String,
    val keyId: String,
    val groupOwnerIntegrity: String,
    val userKeyVersion: Long,
    val serverIntegrity: String,
    val memberVerification: String,
    val userToAddId: String,
    val groupKeys: List<GroupMemberGroupKeysData>,
    val memberSignedPublicKey: String,
    val memberIdentityKey: String,
    val memberData: String,
    val paralinoId: String?,
    val memberImageData: String?,
)

@Serializable
data class GroupMemberGroupKeysData constructor(
    val version: Long,
    val encryptedGroupKey: String,
)

@Serializable
data class DeleteGroupMemberPayload constructor(
    val groupId: String,
    val userId: String
)

@Serializable
data class BlockGroupFunctionData(
    val groupId: String,
    val groupData: String,
    val userKeyVersion: Long
)

@Serializable
data class BlockGroupMemberFunctionData(
    val groupId: String,
    val userId: String,
    val userData: String,
    val userKeyVersion: Long
)

@Serializable
data class UpdateGroupKeysPayload constructor(
    val groupId: String,
    val integrity: String,
    val userKeyVersion: Long,
    val keyVersionsToKeep: List<Long>,
    val encryptedGroupKeys: List<GroupKeysPayload>,
    val groupData: String,
    val places: List<GroupPlaceDataUpdatePayload>
)

@Serializable
data class GroupPlaceDataUpdatePayload(
    val placeId: String,
    val placeData: String
)

@Serializable
data class GroupKeysPayload(
    val userId: String,
    val encryptedGroupKey: String,
    val memberKeyVersion: Long
)

@Serializable
data class UpdateGroupMemberSenderKeysPayload(
    val groupId: String,
    val locationData: MemberLocationDataPayload,
)

@Serializable
data class UpdateOwnMemberPublicKeyPayload(
    val groupId: String,
    val integrity: String,
    val userKeyVersion: Long,
    val memberData: String,
    val paralinoId: String?,
    val signedPublicKey: String,
    val encryptedMemberPersonalKeys: String,
    val groupKeyVersion: Long,
    val memberKeyVersionsToKeep: List<Long>
)

@Serializable
data class MemberLocationDataPayload constructor(
    val locationId: String,
    val deviceId: String,
    val groupKeyVersion: Long,
    val deviceData: String,
    val locationData: String,
    val status: String,
    val locationHistory: String,
    val encryptedSenderKeys: List<GroupSenderKeyPayload>,
)

@Serializable
data class GroupSenderKeyPayload constructor(
    val userId: String,
    val memberKeyVersion: Long,
    val encryptedSenderKey: String
)

@Serializable
data class UpdateMemberFunctionPayload constructor(
    val data: List<UpdateMemberData>
)

@Serializable
data class UpdateMemberData constructor(
    val memberId: String,
    val groupKeyVersion: Long,
    val memberData: String,
    // current image to keep it, null = no image; ignored when memberImageData is set
    val imagePath: String?,
    val memberImageData: String?,
)

@Serializable
data class SetContactPayload(
    val contactUserId: String,
    val groupId: String?,
    val contactData: String,
    val userKeyVersion: Long,
    // current image to keep it, null = no image; ignored when imageData is set
    val imagePath: String?,
    val imageData: String?,
)

@Serializable
data class CreatePlacePayload(
    val groupId: String,
    val keyVersion: Long,
    val private: Boolean,
    val data: String,
    val isInPersonalSpace: Boolean,
    val eventKeys: List<String>,
    val imageData: String?,
)

@Serializable
data class UpdatePlacePayload constructor(
    val placeId: String,
    val placeData: String,
    val groupKeyVersion: Long?,
    val userKeyVersion: Long?,
    val eventKeys: List<String>?,
    // current image to keep it, null = no image; ignored when imageData is set
    val imagePath: String?,
    val imageData: String?,
)

@Serializable
data class CreatePrivacyZonePayload(
    val groupId: String,
    val userKeyVersion: Long,
    val data: String,
)

@Serializable
data class UpdatePrivacyZonePayload(
    val privacyZoneId: String,
    val zoneData: String,
    val userKeyVersion: Long? = null,
)

@Serializable
data class PlaceEventPayload constructor(
    val placeId: String,
    val locationId: String?,
    val event: String?,
    val timeDifferenceMillis: Long
)

@Serializable
data class UpdateUserKeysFunctionData constructor(
    val encryptedPublicKey: String,
    val encryptedSymmetricKey: String,
    val encryptedPrivateKey: String,
    val publicKey: String,
    val oldMasterKeys: String?,
    val loginSalt: String,
    val loginAlg: String,
    val dataAlg: String,
    val dataSalt: String?,
    val schemeVersion: String?,
    val matchingKeyVersion: Long,
    val removeOldKeys: Boolean,
)

@Serializable
data class AccountResetCryptoKeyPayload constructor(
    val encryptedSymmetricKey: String,
    val encryptedPrivateKey: String,
    val encryptedPublicKey: String,
    val publicKey: String,
    val loginSalt: String,
    val loginAlg: String,
    val dataAlg: String,
    val dataSalt: String?,
    val schemeVersion: String?,
)

@Serializable
data class LocationCreateGroupPayload constructor(
    val groupId: String,
    val deviceId: String,
    val deviceData: String?,
    val locationData: String?,
    val status: String,
    val groupKeyVersion: Long,
    val notify: Boolean,
    val realtimeUpdatesPrefs: Boolean?,
    val keys: List<GroupSenderKeyPayload>
)

@Serializable
data class LocationCreatePersonalPayload(
    val deviceId: String,
    val sessionId: String,
    val deviceData: String?,
    val deviceType: String,
    val locationData: String?,
    val status: String,
    val notify: Boolean,
    val encryptedSenderKey: String,
    val userKeyVersion: Long,
)

@Serializable
data class GroupLocationDeletePayload constructor(
    val memberId: String,
    val locationId: String,
)

@Serializable
data class PersonalLocationDeletePayload(
    val deviceId: String
)

@Serializable
data class PushProviderEndpointPayload(
    val distributor: String,
    val url: String,
    val id: String?,
    val createdAt: String?,
    val pubkey: String?,
    val auth: String?,
    val isSocketConnection: Boolean?
)

@Serializable
data class UpdateUserDeviceFunctionData constructor(
    val sessionId: String,
    val deviceId: String,
    val deviceType: String,
    val pushProvider: String,
    val pushToken: String?,
    val locationPushToken: String?,
    val pushProviderConfig: PushProviderEndpointPayload?,
    val updatePushProviderConfig: Boolean
)

@Serializable
data class PersonalCodeUpdateData(
    val keyId: String,
    val encryptedCodeUserData: String,
    val keys: List<PersonalCodePreKeyData>,
    // current image to keep it, null = no image; ignored when imageData is set
    val imagePath: String?,
    val imageData: String?,
)

@Serializable
data class PersonalCodeCreateData(
    val keyId: String,
    val encryptedCode: String,
    val encryptedCodeUserData: String,
    val userKeyVersion: Long,
    val keys: List<PersonalCodePreKeyData>,
    val imageData: String?,
)

@Serializable
data class PersonalCodePreKeyData(
    val encryptedCodeKeyData: String?,
    val encryptedUserKeys: String,
    val integrity: String,
    val userKeyVersion: Long,
    val keyId: String
)

@Serializable
data class PersonalPreKeyUpdateData(
    val personalCodeKeyId: String,
    val keys: List<PersonalCodePreKeyData>
)

@Serializable
data class PersonalCodeResponse constructor(
    val userId: String,
    val encryptedCodeUserData: String,
    val encryptedCodeKeyData: String,
    val encryptedImage: String? = null,
)

@Serializable
data class LocationRequestGroupPayload constructor(
    val groupId: String,
    val userId: String,
    val locationId: String,
)

@Serializable
data class LocationFocusGroupPayload constructor(
    val groupId: String,
    val userId: String?,
    val locationId: String?
)

@Serializable
data class LocationRequestSpacePayload constructor(
    val locationId: String,
)

@Serializable
data class LocationFocusSpacePayload constructor(
    val locationId: String?
)

@Serializable
data class LocationFocusResponse constructor(
    val wasHighPriorityRequest: Boolean = false
)

@Serializable
data class PromoCodeRedeemPayload(
    val code: String
)

@Serializable
data class GroupBatteryNotificationsUpdatePayload(
    val groupId: String,
    val memberId: String,
    val alertData: String
)

@Serializable
data class PersonalBatteryNotificationsUpdatePayload(
    val deviceId: String,
    val alertData: String
)

@Serializable
data class PlaceNotificationsUpdatePayload(
    val groupId: String,
    val placeId: String,
    val placeSettingsId: String?,
    val deviceId: String?,
    val alertData: String
)

@Serializable
data class GroupBatteryAlertPayload constructor(
    val groupId: String,
    val memberId: String,
    val locationId: String
)

@Serializable
data class PersonalBatteryAlertPayload constructor(
    val deviceId: String
)

@Serializable
data class PersonalCodeReadPayload(
    val keyId: String
)

@Serializable
data class UserEmailChangePayload(
    val email: String,
    val oldPassword: String,
    val newPassword: String
)

@Serializable
data class LocationHistoryUploadPayload(
    val deviceId: String,
    val groupHistory: List<LocationHistoryGroupPayload>,
    val personalHistory: LocationHistoryPersonalPayload?,
)

@Serializable
data class LocationHistoryPersonalPayload(
    val entries: List<LocationHistoryPayloadEntry>,
    val keys: List<LocationHistoryPersonalKeyPayload>,
    val retryEntries: List<LocationHistoryPayloadEntry>,
    val retryKeys: List<LocationHistoryPersonalKeyPayload>,
    val usedHistoryKeys: List<String>
)

@Serializable
data class LocationHistoryGroupPayload(
    val groupId: String,
    val locationId: String,
    val entries: List<LocationHistoryPayloadEntry>,
    val retryEntries: List<LocationHistoryPayloadEntry>,
    val historyKeys: List<LocationHistoryGroupKeyPayload>,
    val retryHistoryKeys: List<LocationHistoryGroupKeyPayload>,
    val usedHistoryKeys: List<String>
)

@Serializable
data class LocationHistoryPayloadEntry(
    val dateIdentifier: String,
    val pendingUploadId: String,
    val historyData: String,
    val historyKeyVersion: String
)

@Serializable
data class LocationHistoryPersonalKeyPayload constructor(
    val historyKeyVersion: String,
    val userKeyVersion: Long,
    val encryptedHistoryKey: String,
)

@Serializable
data class LocationHistoryGroupKeyPayload constructor(
    val memberId: String,
    val historyKeyVersion: String,
    val memberKeyVersion: Long,
    val encryptedHistoryKey: String,
)

@Serializable
data class HistoryUploadResponse(
    val personalHistoryResult: PersonalHistoryUploadResponse? = null,
    val groupHistoryResult: GroupHistoryUploadResponse? = null
)

@Serializable
data class PersonalHistoryUploadResponse(
    val uploadedEntries: List<String>,
    val uploadedHistoryKeys: List<String>,
    val errors: List<HistoryUploadError>
)

@Serializable
data class GroupHistoryUploadResponse(
    val uploadedEntries: List<String>,
    val uploadedHistoryKeys: List<GroupHistoryKeyUploadResult>,
    val errors: List<HistoryUploadError>
)

@Serializable
data class GroupHistoryKeyUploadResult(
    val groupId: String,
    val memberId: String,
    val historyKeyVersion: String,
)

@Serializable
data class HistoryUploadError(
    val groupId: String? = null,
    val key: String,
    val error: FunctionErrorBody? = null
)

@Serializable
data class GroupLocationHistoryReadPayload(
    val groupId: String,
    val memberUserId: String,
    val locationId: String?,
    val dateKeys: List<String>
)

@Serializable
data class PersonalLocationHistoryReadPayload(
    val locationId: String?,
    val dateKeys: List<String>
)

@Serializable
data class LocationHistoryDeleteGroupPayload(
    val groupId: String,
    val entries: List<LocationHistoryDeletePayloadEntry>,
)

@Serializable
data class LocationHistoryDeletePersonalPayload(
    val entries: List<LocationHistoryDeletePayloadEntry>,
)

@Serializable
data class LocationHistoryDeletePayloadEntry(
    val id: String,
    val dateIdentifier: String,
    val historyData: String,
    val historyKeyVersion: String
)

@Serializable
data class LocationHistoryDeletePeriodGroupPayload(
    val groupId: String,
    val startDateKey: String?,
    val endDateKey: String?,
    val locationIds: List<String>,
    val deleteForAllDevices: Boolean
)

@Serializable
data class LocationHistoryDeletePeriodPersonalPayload(
    val startDateKey: String?,
    val endDateKey: String?,
    val locationIds: List<String>,
    val deleteForAllDevices: Boolean
)

@Serializable
data class UserConfigPayload(
    val satelliteMaps: Boolean,
    val premiumMapStyles: Boolean
)

@Serializable
data class PersonalDeviceDeletePayload(
    val deviceId: String
)

@Serializable
data class PersonalDeviceKeyUpdatePayload(
    val deviceId: String,
    val userKeyVersion: Long,
    val encryptedSenderKey: String,
    val deviceData: String,
    val locationData: String,
    val status: String,
    val locationHistory: String?
)

@Serializable
data class PlaceAddressSearchPayload(
    val address: String,
    val language: String,
    val lat: Float?,
    val lng: Float?
)

@Serializable
data class PlaceAddressSearchResponse(
    val results: List<PlaceAddressSearchResult>
)

@Serializable
data class PlaceAddressSearchResult(
    val title: String,
    val address: String,
    val lat: Double,
    val lng: Double
)

@Serializable
data class LocationPatchPayload(
    val personalLocations: List<LocationPatchEntry>?,
    val groupLocations: List<GroupLocationPatchEntry>?,
    val targetBulkLocationThreshold: Int
)

@Serializable
data class LocationPatchEntry(
    val locationId: String,
    val locationData: String?,
    val status: String?,
    val locationHistory: String?,
)

@Serializable
data class GroupLocationPatchEntry(
    val locationId: String,
    val locationData: String?,
    val status: String?,
    val locationHistory: String?,
    val deviceKeyVersion: Long?,
)

@Serializable
data class LocationPatchResponse(
    val personalResult: PersonalLocationPatchResponse? = null,
    val groupResult: GroupLocationPatchResponse? = null,
    val refreshConfig: Boolean = false
)

@Serializable
data class PersonalLocationPatchResponse(
    val updatedIds: List<String>,
    val errors: List<LocationPatchError>,
)

@Serializable
data class GroupLocationPatchResponse(
    val updatedIds: List<String>,
    val errors: List<LocationPatchError>,
)

@Serializable
data class LocationPatchError(
    val locationId: String,
    val key: String,
    val fallbackToTable: Boolean,
    val error: FunctionErrorBody? = null
)

@Serializable
data class UserProfileUpdatePayload constructor(
    val userName: String,
    val userImage: String,
    val profileUserKeyVersion: Long,
    // current image to keep it, null = no image; ignored when imageData is set
    val imagePath: String?,
    val imageData: String?,
)