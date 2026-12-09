package app.paralino.android.ui.login

import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.paralino.android.ui.main.MainAppState
import app.paralino.android.ui.navigation.AppScreen
import app.paralino.core.presentation.settings.editprofile.EditProfileViewModel
import app.paralino.core.ui.login.ProfileSetupScreenCore
import org.koin.androidx.compose.koinViewModel

@Composable
fun ProfileSetupScreen(
    appState: MainAppState,
    vm: EditProfileViewModel = koinViewModel(),
) {
    ProfileSetupScreenCore(
        modifier = Modifier.safeDrawingPadding(),
        appState = appState,
        vm = vm,
        onPickImage = { appState.navController.navigate(AppScreen.Common.ImagePicker(vm.imagePickerRequest())) }
    )
}