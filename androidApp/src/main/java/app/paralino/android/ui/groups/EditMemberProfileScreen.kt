package app.paralino.android.ui.groups

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.paralino.android.ui.main.MainAppState
import app.paralino.android.ui.navigation.AppScreen
import app.paralino.core.presentation.groups.member_profile.EditMemberProfileViewModel
import app.paralino.core.resources.moko.*
import app.paralino.core.ui.components.DefaultToolbar
import app.paralino.core.ui.components.ToolbarButtons
import app.paralino.core.ui.groups.EditMemberProfileScreenCore
import dev.icerock.moko.resources.compose.stringResource
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@SuppressLint("UnusedMaterialScaffoldPaddingParameter")
@Composable
fun EditMemberProfileScreen(
    appState: MainAppState,
    groupId: String,
    userId: String,
    vm: EditMemberProfileViewModel = koinViewModel { parametersOf(groupId, userId) },
) {
    Scaffold(
        modifier = Modifier.safeDrawingPadding(),
        topBar = {
            DefaultToolbar(
                title = stringResource(
                    resource = if (vm.isContact) MR.strings.member_contact_edit else MR.strings.settings_account_edit_profile
                ),
                navigationIcon = { ToolbarButtons.Back { appState.navController.popBackStack() } }
            )
        }
    ) {
        EditMemberProfileScreenCore(
            appState = appState,
            vm = vm,
            onPickImage = { appState.navController.navigate(AppScreen.Common.ImagePicker(vm.imagePickerRequest())) },
            onExit = { appState.navController.popBackStack() }
        )
    }
}
