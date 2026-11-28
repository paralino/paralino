package app.paralino.android.ui.shared

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import app.paralino.android.ui.main.MainAppState
import app.paralino.core.presentation.imagepicker.ImagePickerRequest
import app.paralino.core.presentation.imagepicker.ImagePickerViewModel
import app.paralino.core.ui.components.DefaultToolbar
import app.paralino.core.ui.components.ToolbarButtons
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@SuppressLint("UnusedMaterialScaffoldPaddingParameter")
@Composable
fun ImagePickerScreen(
    appState: MainAppState,
    request: ImagePickerRequest,
    vm: ImagePickerViewModel = koinViewModel { parametersOf(request) },
) {
    LaunchedEffect(Unit) {
        // after process death nobody is waiting for this result anymore
        if (!vm.hasPendingRequest) {
            appState.navController.popBackStack()
        }
    }

    Scaffold(
        modifier = Modifier.safeDrawingPadding(),
        topBar = {
            DefaultToolbar(
                title = null,
                navigationIcon = { ToolbarButtons.Back { appState.navController.popBackStack() } }
            )
        }
    ) {
        app.paralino.core.ui.components.ImagePickerScreen(
            images = vm.images,
            onClick = {
                vm.onImagePicked(it)
                appState.navController.popBackStack()
            }
        )
    }
}
