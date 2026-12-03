package app.paralino.core.ui.groups

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import app.paralino.core.models.Payload
import app.paralino.core.presentation.groups.member_profile.EditMemberProfileScreenEvent
import app.paralino.core.presentation.groups.member_profile.EditMemberProfileScreenState
import app.paralino.core.presentation.groups.member_profile.EditMemberProfileScreenUiEvent
import app.paralino.core.presentation.groups.member_profile.EditMemberProfileViewModel
import app.paralino.core.resources.moko.*
import app.paralino.core.ui.CoreUiState
import app.paralino.core.ui.components.ActionScaffold
import app.paralino.core.ui.components.AppButtonState
import app.paralino.core.ui.components.DataInfoChip
import app.paralino.core.ui.components.DefaultEmptyState
import app.paralino.core.ui.components.MessageDispatcherEffect
import app.paralino.core.ui.groups.components.InitialGroupContentCreationComponent
import dev.icerock.moko.resources.compose.stringResource
import kotlinx.coroutines.flow.collectLatest

@Composable
fun EditMemberProfileScreenCore(
    appState: CoreUiState,
    vm: EditMemberProfileViewModel,
    onPickImage: () -> Unit,
    onExit: () -> Unit
) {

    MessageDispatcherEffect(vm, appState)
    val uiState by vm.uiState.collectAsState()

    LaunchedEffect(key1 = Unit) {
        vm.events.collectLatest { event ->
            when (event) {
                EditMemberProfileScreenEvent.ProfileUpdated -> onExit()
                null -> {
                    /* do nothing */
                }
            }
        }
    }

    when (val state = uiState) {
        Payload.Loading -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
            }
        }

        is Payload.Error -> {
            DefaultEmptyState(content = stringResource(MR.strings.group_load_error))
        }

        is Payload.Success -> {
            EditMemberProfileScreen(
                state = state.data,
                onImageClick = onPickImage,
                onEvent = { vm.onEvent(it) }
            )
        }
    }
}

@Composable
private fun EditMemberProfileScreen(
    state: EditMemberProfileScreenState,
    onImageClick: () -> Unit,
    onEvent: (EditMemberProfileScreenUiEvent) -> Unit,
) {
    val focusManager = LocalFocusManager.current

    ActionScaffold(
        modifier = Modifier.fillMaxSize(),
        buttonState = AppButtonState.loadingStateWithCheck(state.actionLoading),
        buttonText = stringResource(MR.strings.button_save),
        buttonIcon = null,
        onConfirm = {
            focusManager.clearFocus()
            onEvent(EditMemberProfileScreenUiEvent.Save)
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    focusManager.clearFocus()
                }
                .padding(it)
                .padding(horizontal = 20.dp)
        ) {
            DataInfoChip(
                modifier = Modifier.padding(top = 20.dp),
                image = state.groupImage,
                text = state.groupName
            )
            InitialGroupContentCreationComponent(
                modifier = Modifier.weight(1f),
                focusManager = focusManager,
                shakeImage = false,
                isImageInlineWithName = false,
                image = state.image,
                name = state.name,
                namePlaceholder = null,
                maxTextLength = EditMemberProfileScreenState.profileNameLengthLimit,
                hint = stringResource(MR.strings.settings_profile_name_placeholder),
                hasNameError = state.hasNameError,
                suggestions = emptyList(),
                bottomContent = {},
                onImageClick = onImageClick,
                onNameChanged = { name -> onEvent(EditMemberProfileScreenUiEvent.OnNameChange(name)) },
                onSuggestionSelected = {}
            )
        }
    }
}
