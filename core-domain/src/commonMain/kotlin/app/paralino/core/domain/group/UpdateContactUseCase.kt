package app.paralino.core.domain.group

import app.paralino.core.crypto.CryptoCore
import app.paralino.core.db.MainDatabaseHelper
import app.paralino.core.domain.LimitedExecutionRepository
import app.paralino.core.domain.crypto.user.CryptoUserKeysLocalSource
import app.paralino.core.domain.image.EncryptImageModelFileUseCase
import app.paralino.core.domain.image.ImageSelection
import app.paralino.core.models.base.ImageType
import app.paralino.core.models.data
import app.paralino.core.models.location.MemberContactData
import app.paralino.core.models.location.MemberModel
import app.paralino.core.models.mappers.MemberWithLocationsMapperLocal
import app.paralino.core.models.raw.ContactRaw
import app.paralino.core.models.raw.SetContactPayload
import app.paralino.core.repo.api.IFunctionsApi
import app.paralino.core.repo.api.ServerFunction
import app.paralino.core.repo.api.runAndWait
import app.paralino.core.utils.BaseRemoteModule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UpdateContactUseCase(
    private val database: MainDatabaseHelper,
    private val memberMapper: MemberWithLocationsMapperLocal,
    private val functionsApi: IFunctionsApi,
    private val cryptoCore: CryptoCore,
    private val userKeyRepo: CryptoUserKeysLocalSource,
    private val encryptImage: EncryptImageModelFileUseCase,
) : LimitedExecutionRepository() {

    fun setContact(
        member: MemberModel,
        name: String,
        image: ImageSelection
    ): Flow<Unit> {
        return getDataOnce(
            remote = {
                // the member's own photo is not copied, the contact keeps following it
                val isMemberPhoto = image.existingModel
                    ?.takeIf { it.getImageType() == ImageType.fileWithKey }
                    ?.let { it == member.imageOrNull } == true

                val contactImage = if (isMemberPhoto) {
                    null
                } else {
                    encryptImage.encryptIfNeededWithNewKey(
                        image = image,
                        currentImage = member.contact?.data?.data?.image
                    )
                }

                val userKey = userKeyRepo.personalKey()
                val payload = SetContactPayload(
                    contactUserId = member.userId,
                    groupId = member.groupId,
                    contactData = cryptoCore.encryptDataWithKey(
                        data = BaseRemoteModule.formatter.encodeToString(
                            MemberContactData(name = name, image = contactImage?.imageModel)
                        ),
                        key = userKey.key
                    ),
                    userKeyVersion = userKey.version,
                    imagePath = contactImage?.imagePath,
                    imageData = contactImage?.encryptedImageData,
                )

                val response = functionsApi.runAndWait(
                    function = ServerFunction.CONTACT_SET,
                    data = payload
                )

                if (!response.isSuccess) {
                    throw response.remoteException
                }

                ContactRaw.from(response.responseDataMap!!)
            },
            localUpdate = {
                database.contactDao.insertContacts(listOf(memberMapper.remote2Local(it)))
            }
        )
            .startProcessing(member.userId)
            .map { Unit }
    }

    fun deleteContact(contactUserId: String, contactId: String): Flow<Unit> {
        return getDataOnce(
            remote = {
                val response = functionsApi.runAndWait(
                    function = ServerFunction.CONTACT_DELETE,
                    data = contactId
                )

                if (!response.isSuccess) {
                    throw response.remoteException
                }
            },
            localUpdate = {
                database.contactDao.remove(contactId)
            }
        )
            .startProcessing(contactUserId)
    }
}
