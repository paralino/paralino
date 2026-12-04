package app.paralino.core.ui.groups

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.ContentAlpha
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.paralino.core.models.Payload
import app.paralino.core.models.base.ImageType
import app.paralino.core.presentation.groups.member_profile.EditMemberProfileScreenEvent
import app.paralino.core.presentation.groups.member_profile.EditMemberProfileScreenState
import app.paralino.core.presentation.groups.member_profile.EditMemberProfileScreenUiEvent
import app.paralino.core.presentation.groups.member_profile.EditMemberProfileViewModel
import app.paralino.core.resources.CoreAppIcons
import app.paralino.core.resources.CoreAppIcons.asPainterResource
import app.paralino.core.resources.moko.MR
import app.paralino.core.resources.moko.button_save
import app.paralino.core.resources.moko.group_load_error
import app.paralino.core.resources.moko.member_contact_info
import app.paralino.core.resources.moko.member_contact_original
import app.paralino.core.resources.moko.member_contact_reset
import app.paralino.core.resources.moko.settings_profile_name_placeholder
import app.paralino.core.ui.CoreUiState
import app.paralino.core.ui.components.ActionScaffold
import app.paralino.core.ui.components.AppButtonState
import app.paralino.core.ui.components.DataInfoChip
import app.paralino.core.ui.components.DefaultEmptyState
import app.paralino.core.ui.components.ImageModelImage
import app.paralino.core.ui.components.MessageDispatcherEffect
import app.paralino.core.ui.components.NoticeInfoChip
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
            if (state.isContact) {
                NoticeInfoChip(
                    modifier = Modifier
                        .padding(top = 20.dp)
                        .fillMaxWidth()
                        .wrapContentHeight(unbounded = true),
                    icon = CoreAppIcons.VisibilityOff.asPainterResource(),
                    text = stringResource(MR.strings.member_contact_info)
                )
            } else {
                DataInfoChip(
                    modifier = Modifier.padding(top = 20.dp),
                    image = state.groupImage,
                    text = state.groupName
                )
            }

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
                bottomContent = {
                    if (state.isContact) {
                        ContactSection(
                            state = state,
                            onReset = { onEvent(EditMemberProfileScreenUiEvent.ResetContact) }
                        )
                    }
                },
                onImageClick = onImageClick,
                onNameChanged = { name -> onEvent(EditMemberProfileScreenUiEvent.OnNameChange(name)) },
                onSuggestionSelected = {}
            )
        }
    }
}

@Composable
private fun ContactSection(
    state: EditMemberProfileScreenState,
    onReset: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp)
    ) {
        val original = state.original
        if (original != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colors.surface)
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ImageModelImage(
                    imageModel = original.image,
                    modifier = Modifier
                        .size(46.dp)
                        .border(
                            width = 0.5.dp,
                            color = MaterialTheme.colors.secondary.copy(
                                alpha = if (original.image.getImageType() == ImageType.fileWithKey) 1f else ContentAlpha.disabled
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(0.5.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Spacer(modifier = Modifier.size(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = original.name,
                        style = MaterialTheme.typography.h6.copy(fontWeight = FontWeight.Normal),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(MR.strings.member_contact_original),
                        style = MaterialTheme.typography.caption,
                        color = MaterialTheme.colors.onSurface.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clickable(enabled = !state.resetLoading, onClick = onReset)
                        .clip(CircleShape)
                        .background(MaterialTheme.colors.onSurface.copy(alpha = 0.06f)),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = state.resetLoading,
                        enter = fadeIn() + scaleIn(),
                        exit = fadeOut() + scaleOut()
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colors.onSurface
                        )
                    }

                    androidx.compose.animation.AnimatedVisibility(
                        visible = !state.resetLoading,
                        enter = fadeIn() + scaleIn(),
                        exit = fadeOut() + scaleOut()
                    ) {
                        Icon(
                            modifier = Modifier.size(20.dp),
                            painter = CoreAppIcons.Replay.asPainterResource(),
                            contentDescription = stringResource(MR.strings.member_contact_reset),
                            tint = MaterialTheme.colors.onSurface
                        )
                    }
                }
            }
        }
    }
}
