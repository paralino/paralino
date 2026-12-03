package app.paralino.core.domain.group

import app.paralino.core.crypto.CryptoCore
import app.paralino.core.crypto.GroupMasterKey
import app.paralino.core.db.AppPrefs
import app.paralino.core.domain.LimitedExecutionRepository
import app.paralino.core.domain.crypto.group.CryptoKEKLocalRepository
import app.paralino.core.domain.image.EncryptImageModelFileUseCase
import app.paralino.core.domain.image.ImageSelection
import app.paralino.core.models.data
import app.paralino.core.models.location.MemberModel
import app.paralino.core.models.location.MemberModelData
import app.paralino.core.models.raw.UpdateMemberData
import app.paralino.core.models.raw.UpdateMemberFunctionPayload
import app.paralino.core.repo.api.IFunctionsApi
import app.paralino.core.repo.api.ServerFunction
import app.paralino.core.repo.api.runAndWait
import app.paralino.core.repo.group.UserGroupLocalDataSource
import app.paralino.core.repo.location.LocationRemoteSource
import app.paralino.core.utils.BaseRemoteModule
import app.paralino.core.utils.exceptions.MissingGroupKeyException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UpdateMemberProfileUseCase(
    private val groupLocal: UserGroupLocalDataSource,
    private val memberRemote: LocationRemoteSource,
    private val functionsApi: IFunctionsApi,
    private val cryptoCore: CryptoCore,
    private val cryptoKEKRepo: CryptoKEKLocalRepository,
    private val appPrefs: AppPrefs,
    private val encryptImage: EncryptImageModelFileUseCase,
) : LimitedExecutionRepository() {

    fun updateOwnProfileInGroup(groupId: String, userName: String, image: ImageSelection): Flow<Unit> {
        return getDataOnce(
            remote = {
                val member = groupLocal.getMemberOnce(groupId = groupId, userId = appPrefs.userId)!!
                updateMembers(listOf(member), userName, image)
                memberRemote.getMember(member.id)
            },
            localUpdate = {
                groupLocal.updateOrCreateMember(it)
            }
        )
            .startProcessing(groupId)
            .map { Unit }
    }

    suspend fun updateMembers(members: List<MemberModel>, userName: String, image: ImageSelection) {
        val nodes = members.map { member ->

            val groupKey = cryptoKEKRepo.getGroupKey(
                groupId = member.groupId,
                keyVersion = member.groupKeyVersion
            )

            if (groupKey !is GroupMasterKey.Valid)
                throw MissingGroupKeyException(member.groupId, member.groupKeyVersion)

            // every member row has its own image file
            val memberImage = encryptImage.encryptIfNeededWithNewKey(
                image = image,
                currentImage = member.memberData.data?.image
            )

            val memberData = cryptoCore.encryptDataWithKey(
                data = BaseRemoteModule.formatter.encodeToString(
                    MemberModelData(userName, memberImage.imageModel)
                ),
                key = groupKey.key
            )

            UpdateMemberData(
                memberId = member.id,
                groupKeyVersion = member.groupKeyVersion,
                memberData = memberData,
                imagePath = memberImage.imagePath,
                memberImageData = memberImage.encryptedImageData,
            )
        }

        if (nodes.isEmpty())
            return

        val payload = UpdateMemberFunctionPayload(
            data = nodes
        )

        val response = functionsApi.runAndWait(
            function = ServerFunction.MEMBER_UPDATE,
            data = payload
        )

        if (!response.isSuccess) {
            throw response.remoteException
        }
    }
}
