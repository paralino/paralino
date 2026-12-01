package app.paralino.core.models.raw

import app.paralino.core.models.user.UserMe.Companion.guestUserEmail
import app.paralino.core.utils.extensions.isoWithOffsetToInstant
import kotlin.time.Instant
import kotlinx.serialization.Serializable

@Serializable
data class UserMeRaw constructor(
    val id: String = "",

    val email: String = "",
    val registration: String = "",
    val emailVerification: Boolean = false,
    val passwordUpdate: String? = null,
    val data: UserMeDataRaw? = null,
) {
    val isGuestUser: Boolean get() = email.endsWith(guestUserEmail)
    val passwordUpdateTime: Instant? get() {
        return passwordUpdate?.isoWithOffsetToInstant()
    }
}

@Serializable
data class UserMeDataRaw constructor(
    var userImage: String?,
    var userName: String?,
    var userKeyVersion: Long?,
    // only the user_settings row has an image id, account prefs don't
    var imagePath: String?,
) {
    companion object {
        fun parseProfile(prefs: Map<String, Any>): UserMeDataRaw {
            return UserMeDataRaw(
                userImage = prefs["userImage"] as? String,
                userName = prefs["userName"] as? String,
                userKeyVersion = (prefs["profileUserKeyVersion"] as? Number?)?.toLong(),
                imagePath = prefs["imagePath"] as? String,
            )
        }

        fun parsePrefs(prefs: Map<String, Any>): UserMeDataRaw {
            return UserMeDataRaw(
                userImage = prefs["userImage"] as? String,
                userName = prefs["userName"] as? String,
                userKeyVersion = (prefs["userKeyVersion"] as? Number?)?.toLong(),
                imagePath = null
            )
        }
    }
}
