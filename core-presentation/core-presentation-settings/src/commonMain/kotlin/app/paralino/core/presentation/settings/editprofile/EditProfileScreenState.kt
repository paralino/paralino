package app.paralino.core.presentation.settings.editprofile

import app.paralino.core.domain.image.ImageSelection
import app.paralino.core.domain.image.asSelection
import app.paralino.core.models.base.ImageModel
import app.paralino.core.models.user.UserMeData
import app.paralino.core.utils.Emojis

data class EditProfileScreenState constructor(
    val image: ImageSelection = ImageModel.emoji(Emojis.robot).asSelection(),
    val name: String = "",
    val hasNameError: Boolean = false,
    val actionLoading: Boolean? = false,
    val otherGroups: List<EditProfileOtherGroupItem> = emptyList(),
    val selectedGroupIds: Set<String> = emptySet(),
) {
    val areAllGroupsSelected: Boolean get() = otherGroups.all { it.groupId in selectedGroupIds }

    companion object {
        const val profileNameLengthLimit = 100
        fun fromUser(userData: UserMeData?): EditProfileScreenState {
            return EditProfileScreenState(
                image = (userData?.userImage ?: ImageModel.emoji(Emojis.robot)).asSelection(),
                name = userData?.userName ?: ""
            )
        }
    }
}

data class EditProfileOtherGroupItem(
    val groupId: String,
    val groupName: String,
    val memberName: String,
    val memberImage: ImageModel,
    val isSameAsDefault: Boolean,
)

sealed class EditProfileScreenEvent() {
    object ProfileUpdated : EditProfileScreenEvent()
}