package app.paralino.core.repo.user

import app.paralino.core.logg
import app.paralino.core.models.base.BackendDatabaseType
import app.paralino.core.models.mappers.UserMapperCore
import app.paralino.core.models.raw.AccountResetCryptoKeyPayload
import app.paralino.core.models.raw.BlocklistRaw
import app.paralino.core.models.raw.LoginDetailsRaw
import app.paralino.core.models.raw.PromoCodeRedeemPayload
import app.paralino.core.models.raw.UserCryptoKeyRaw
import app.paralino.core.models.raw.UserEmailChangePayload
import app.paralino.core.models.raw.UserMeDataRaw
import app.paralino.core.models.raw.UserMeRaw
import app.paralino.core.models.raw.UserPlanRaw
import app.paralino.core.models.raw.UserProfileUpdatePayload
import app.paralino.core.models.user.UserMeData
import app.paralino.core.models.user.UserSession
import app.paralino.core.repo.api.IDocumentsApi
import app.paralino.core.repo.api.IFunctionsApi
import app.paralino.core.repo.api.IUserApi
import app.paralino.core.repo.api.ServerFunction
import app.paralino.core.repo.api.runAndWait
import app.paralino.core.repo.base.AppConfigRepository
import app.paralino.core.utils.exceptions.NotFoundException
import app.paralino.core.utils.extensions.blocking

class UserRemoteSource constructor(
    private val api: IUserApi,
    private val functionsApi: IFunctionsApi,
    private val docApi: IDocumentsApi,
    private val appConfig: AppConfigRepository,
    private val userMapper: UserMapperCore,
) {

    suspend fun signUp(email: String, password: String): UserMeRaw {
        return api.signUp(userName = null, email, password)
    }

    suspend fun login(email: String, password: String): UserSession {
        return api.login(email, password)
    }

    suspend fun getMe(): UserMeRaw {
        val user = api.getMe()
        val settings = try {
            docApi.getDocument(
                databaseType = BackendDatabaseType.DATA,
                collectionId = appConfig.resourceIds.collectionUserSettingsID,
                documentId = user.id
            ).let { UserMeDataRaw.parseProfile(it) }
        } catch (e: NotFoundException) {
            // not migrated yet, keep data from prefs
            return user
        }

        if (settings.userName.isNullOrBlank() || settings.userImage.isNullOrBlank() || settings.userKeyVersion == null) {
            // not migrated yet, keep data from prefs
            return user
        }

        return user.copy(data = settings)
    }

    suspend fun getCurrentSession(): UserSession {
        return api.getCurrentSession()
    }

    suspend fun renewCurrentSession(): UserSession {
        return api.renewCurrentSession()
    }

    suspend fun getAllSessions(): List<UserSession> {
        return api.getAllSessions()
    }

    suspend fun changePassword(newPassword: String, oldPassword: String?): UserMeRaw {
        return api.changePassword(newPassword, oldPassword)
    }

    suspend fun initResetPassword(email: String) {
        api.initResetPassword(email)
    }

    suspend fun resetPassword(userId: String, secret: String, password: String) {
        api.resetPassword(userId, secret, password)
    }

    suspend fun initEmailVerification() {
        api.initEmailVerification()
    }

    suspend fun confirmEmail(userId: String, secret: String) {
        api.confirmEmail(userId, secret)
    }

    suspend fun updateUserData(
        data: UserMeData,
        imagePath: String?,
        imageData: String?
    ): UserMeRaw {
        val mappedUserData = userMapper.core2Remote(data)

        if (mappedUserData.userName.isNullOrBlank() || mappedUserData.userImage.isNullOrBlank() || mappedUserData.userKeyVersion == null) {
            throw IllegalArgumentException("Missing user profile data")
        }

        val payload = UserProfileUpdatePayload(
            userName = mappedUserData.userName!!,
            userImage = mappedUserData.userImage!!,
            profileUserKeyVersion = mappedUserData.userKeyVersion!!,
            imagePath = imagePath,
            imageData = imageData
        )

        val response = functionsApi.runAndWait(
            function = ServerFunction.USER_PROFILE_UPDATE,
            data = payload
        )

        if (!response.isSuccess) {
            throw response.remoteException
        }

        return getMe()
    }

    suspend fun updateEmail(email: String, password: String): UserMeRaw {
        return api.updateEmail(email, password)
    }

    suspend fun updateEmailAndPassword(email: String, oldPassword: String, newPassword: String) {
        val response = functionsApi.runAndWait(
            function = ServerFunction.ACCOUNT_CHANGE_EMAIL,
            data = UserEmailChangePayload(
                email = email,
                oldPassword = oldPassword,
                newPassword = newPassword
            )
        )

        if (!response.isSuccess) {
            throw response.remoteException
        }
    }

    suspend fun getBlocklist(): List<BlocklistRaw> {
        return docApi.listAllDocuments(
            databaseType = BackendDatabaseType.DATA,
            collectionId = appConfig.resourceIds.collectionBlockedID
        ).map {
            BlocklistRaw.from(it)
        }
    }

    suspend fun unblock(blockId: String) {
        docApi.deleteDocument(
            databaseType = BackendDatabaseType.DATA,
            collectionId = appConfig.resourceIds.collectionBlockedID,
            documentId = blockId
        )
    }

    suspend fun getPlans(): List<UserPlanRaw> {
        return docApi.listAllDocuments(
            databaseType = BackendDatabaseType.PRODUCT,
            collectionId = appConfig.resourceIds.collectionUserPlansID
        ).map { UserPlanRaw.from(it) }
    }

    suspend fun redeemPromoCode(code: String) {
        val response = functionsApi.runAndWait(
            function = ServerFunction.BILLING_REDEEM_CODE,
            data = PromoCodeRedeemPayload(code = code)
        )

        if (!response.isSuccess) {
            throw response.remoteException
        }
    }

    suspend fun deleteAccount() {
        blocking {
            val response = functionsApi.runAndWait(
                function = ServerFunction.ACCOUNT_DELETE
            )

            if (!response.isSuccess) {
                throw response.remoteException
            }
        }
    }

    suspend fun resetAccount(keyToPersist: UserCryptoKeyRaw?) {
        blocking {

            val payload = keyToPersist?.let {
                AccountResetCryptoKeyPayload(
                    encryptedSymmetricKey = it.encryptedSymmetricKey,
                    encryptedPrivateKey = it.encryptedPrivateKey,
                    encryptedPublicKey = it.encryptedPublicKey,
                    publicKey = it.publicKey,
                    loginSalt = it.loginSalt,
                    loginAlg = it.loginAlg,
                    dataAlg = it.dataAlg,
                    dataSalt = it.dataSalt,
                    schemeVersion = it.schemeVersion
                )
            }

            val response = functionsApi.runAndWait(
                function = ServerFunction.ACCOUNT_RESET,
                data = payload
            )

            if (!response.isSuccess) {
                throw response.remoteException
            }
        }
    }

    suspend fun getLoginDetails(key: String): LoginDetailsRaw {
        val response = functionsApi.runAndWait(
            function = ServerFunction.LOGIN,
            data = key
        )

        if (!response.isSuccess) {
            throw response.remoteException
        }

        return response.response<LoginDetailsRaw>().data
    }

    suspend fun logoutSession(sessionId: String) {
        api.logoutSession(sessionId = sessionId)
    }

    suspend fun logoutCurrentSession() {
        api.logoutCurrentSession()
    }

    suspend fun logoutAllButCurrentSession(): UserSession {
        val allSessions = getAllSessions()
        if (allSessions.size <= 1) {
            logg.v("account_session", "No other sessions to revoke, renew current one")
            return renewCurrentSession()
        }

        allSessions.forEach { session ->
            if (!session.current) {
                logoutSession(sessionId = session.id)
            }
        }

        return renewCurrentSession()
    }
}