package app.paralino.core.ui.settings.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import app.paralino.core.models.base.ImageType
import app.paralino.core.presentation.settings.editprofile.EditProfileOtherGroupItem
import app.paralino.core.presentation.settings.editprofile.EditProfileScreenEvent
import app.paralino.core.presentation.settings.editprofile.EditProfileScreenState
import app.paralino.core.presentation.settings.editprofile.EditProfileViewModel
import app.paralino.core.resources.CoreAppIcons
import app.paralino.core.resources.CoreAppIcons.asPainterResource
import app.paralino.core.resources.moko.MR
import app.paralino.core.resources.moko.button_save
import app.paralino.core.resources.moko.settings_profile_name_placeholder
import app.paralino.core.resources.moko.settings_profile_other_groups
import app.paralino.core.resources.moko.settings_profile_other_groups_info
import app.paralino.core.ui.CoreUiState
import app.paralino.core.ui.components.ActionScaffold
import app.paralino.core.ui.components.AppButtonState
import app.paralino.core.ui.components.CheckButtonIcon
import app.paralino.core.ui.components.ImageModelImage
import app.paralino.core.ui.components.MessageDispatcherEffect
import app.paralino.core.ui.components.SettingsSectionHeader
import app.paralino.core.ui.groups.components.InitialGroupContentCreationComponent
import dev.icerock.moko.resources.compose.stringResource
import kotlinx.coroutines.flow.collectLatest

@Composable
fun EditProfileScreen(
    appState: CoreUiState,
    vm: EditProfileViewModel,
    onPickImage: () -> Unit,
    onOpenGroupProfile: (groupId: String) -> Unit,
    onExit: () -> Unit
) {

    MessageDispatcherEffect(vm, appState)
    val uiState by vm.uiState.collectAsState(initial = EditProfileScreenState())

    LaunchedEffect(key1 = Unit) {
        vm.events.collectLatest { event ->
            when (event) {
                EditProfileScreenEvent.ProfileUpdated -> {
                    onExit()
                }

                null -> {
                    /* do nothing */
                }
            }
        }
    }

    EditProfileScreen(
        state = uiState,
        canShakeImage = false,
        showOtherGroups = true,
        onImageClick = {
            onPickImage()
        },
        onNameChange = { vm.onNameChange(it) },
        onOtherGroupClick = { onOpenGroupProfile(it.groupId) },
        onGroupToggle = { vm.onGroupToggle(it.groupId) },
        onAllGroupsToggle = { vm.onAllGroupsToggle() },
        onConfirm = { vm.proceed() }
    )
}

@Composable
fun EditProfileScreen(
    state: EditProfileScreenState,
    canShakeImage: Boolean,
    showOtherGroups: Boolean,
    onImageClick: () -> Unit,
    onNameChange: (String) -> Unit,
    onOtherGroupClick: (EditProfileOtherGroupItem) -> Unit,
    onGroupToggle: (EditProfileOtherGroupItem) -> Unit,
    onAllGroupsToggle: () -> Unit,
    onConfirm: () -> Unit,
) {
    val focusManager = LocalFocusManager.current

    ActionScaffold(
        modifier = Modifier.fillMaxSize(),
        buttonState = AppButtonState.loadingStateWithCheck(state.actionLoading),
        buttonText = stringResource(MR.strings.button_save),
        buttonIcon = null,
        onConfirm = {
            focusManager.clearFocus()
            onConfirm()
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    focusManager.clearFocus()
                }
                .padding(horizontal = 20.dp)
        ) {
            InitialGroupContentCreationComponent(
                modifier = Modifier.fillMaxSize().padding(it),
                focusManager = focusManager,
                shakeImage = canShakeImage,
                isImageInlineWithName = false,
                image = state.image,
                name = state.name,
                namePlaceholder = null,
                maxTextLength = EditProfileScreenState.profileNameLengthLimit,
                hint = stringResource(MR.strings.settings_profile_name_placeholder),
                hasNameError = state.hasNameError,
                suggestions = emptyList(),
                bottomContent = {
                    AnimatedVisibility(
                        visible = showOtherGroups && state.otherGroups.isNotEmpty(),
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        OtherGroupsSection(
                            state = state,
                            onClick = onOtherGroupClick,
                            onToggle = onGroupToggle,
                            onAllGroupsToggle = onAllGroupsToggle
                        )
                    }
                },
                onImageClick = onImageClick,
                onNameChanged = onNameChange,
                onSuggestionSelected = {}
            )
        }
    }
}

@Composable
private fun OtherGroupsSection(
    state: EditProfileScreenState,
    onClick: (EditProfileOtherGroupItem) -> Unit,
    onToggle: (EditProfileOtherGroupItem) -> Unit,
    onAllGroupsToggle: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp)
    ) {
        SettingsSectionHeader(
            name = stringResource(MR.strings.settings_profile_other_groups),
            end = {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onAllGroupsToggle)
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    CheckButtonIcon(isChecked = state.areAllGroupsSelected)
                }
            }
        )
        Text(
            modifier = Modifier.padding(bottom = 12.dp),
            text = stringResource(MR.strings.settings_profile_other_groups_info),
            style = MaterialTheme.typography.caption,
            color = MaterialTheme.colors.onBackground.copy(alpha = ContentAlpha.medium)
        )
        state.otherGroups.forEachIndexed { index, item ->
            if (index > 0) {
                Spacer(modifier = Modifier.size(8.dp))
            }
            OtherGroupRow(
                item = item,
                isSelected = item.groupId in state.selectedGroupIds,
                onClick = { onClick(item) },
                onToggle = { onToggle(item) }
            )
        }
    }
}

@Composable
private fun OtherGroupRow(
    item: EditProfileOtherGroupItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    onToggle: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colors.surface),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onClick)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ImageModelImage(
                imageModel = item.memberImage,
                modifier = Modifier
                    .size(46.dp)
                    .border(
                        width = 0.5.dp,
                        color = MaterialTheme.colors.secondary.copy(
                            alpha = if (item.memberImage.getImageType() == ImageType.fileWithKey) 1f else ContentAlpha.disabled
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(0.5.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.memberName,
                    style = MaterialTheme.typography.h6.copy(fontWeight = FontWeight.Normal),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.groupName,
                    style = MaterialTheme.typography.caption,
                    color = MaterialTheme.colors.onSurface.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                modifier = Modifier
                    .padding(end = 8.dp)
                    .width(20.dp),
                painter = CoreAppIcons.ChevronRight.asPainterResource(),
                tint = MaterialTheme.colors.onSurface.copy(alpha = ContentAlpha.disabled),
                contentDescription = null
            )
        }
        Box(
            modifier = Modifier
                .padding(vertical = 14.dp)
                .fillMaxHeight()
                .width(1.dp)
                .background(MaterialTheme.colors.onSurface.copy(alpha = 0.2f))
        )
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .clickable(onClick = onToggle)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            CheckButtonIcon(
                isChecked = isSelected
            )
        }
    }
}
