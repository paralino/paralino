package app.paralino.core.presentation.groups.member_profile

import app.paralino.core.domain.image.ImageSelection
import app.paralino.core.models.base.ImageModel

data class EditMemberProfileScreenState(
    val groupName: String,
    val groupImage: ImageModel,
    val image: ImageSelection,
    val name: String,
    val isContact: Boolean = false,
    val original: EditMemberProfileOriginal? = null,
    val hasNameError: Boolean = false,
    val actionLoading: Boolean? = false,
    val resetLoading: Boolean = false,
) {
    companion object {
        const val profileNameLengthLimit = 100
    }
}

data class EditMemberProfileOriginal(
    val name: String,
    val image: ImageModel,
)

sealed interface EditMemberProfileScreenEvent {
    data object ProfileUpdated : EditMemberProfileScreenEvent
}

sealed interface EditMemberProfileScreenUiEvent {
    data object Save : EditMemberProfileScreenUiEvent
    data object ResetContact : EditMemberProfileScreenUiEvent
    data class OnNameChange(val name: String) : EditMemberProfileScreenUiEvent
}
