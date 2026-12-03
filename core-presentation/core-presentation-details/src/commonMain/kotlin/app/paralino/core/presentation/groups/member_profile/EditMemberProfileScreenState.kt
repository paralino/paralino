package app.paralino.core.presentation.groups.member_profile

import app.paralino.core.domain.image.ImageSelection
import app.paralino.core.models.base.ImageModel

data class EditMemberProfileScreenState(
    val groupName: String,
    val groupImage: ImageModel,
    val image: ImageSelection,
    val name: String,
    val hasNameError: Boolean = false,
    val actionLoading: Boolean? = false,
) {
    companion object {
        const val profileNameLengthLimit = 100
    }
}

sealed interface EditMemberProfileScreenEvent {
    data object ProfileUpdated : EditMemberProfileScreenEvent
}

sealed interface EditMemberProfileScreenUiEvent {
    data object Save : EditMemberProfileScreenUiEvent
    data class OnNameChange(val name: String) : EditMemberProfileScreenUiEvent
}
