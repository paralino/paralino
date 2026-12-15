package app.paralino.android.ui.shared

import android.annotation.SuppressLint
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import app.paralino.android.ui.main.MainAppState
import app.paralino.core.presentation.imagepicker.ImagePickerRequest
import app.paralino.core.presentation.imagepicker.ImagePickerScreenState
import app.paralino.core.presentation.imagepicker.ImagePickerScreenUiEvent
import app.paralino.core.presentation.imagepicker.ImagePickerViewModel
import app.paralino.core.resources.moko.MR
import app.paralino.core.resources.moko.image_picker_crop_title
import app.paralino.core.ui.components.DefaultToolbar
import app.paralino.core.ui.components.ToolbarButtons
import app.paralino.core.ui.imagepicker.ImagePickerScreenCore
import dev.icerock.moko.resources.compose.stringResource
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@SuppressLint("UnusedMaterialScaffoldPaddingParameter")
@Composable
fun ImagePickerScreen(
    appState: MainAppState,
    request: ImagePickerRequest,
    vm: ImagePickerViewModel = koinViewModel { parametersOf(request) },
) {
    val uiState by vm.uiState.collectAsState(initial = ImagePickerScreenState())

    LaunchedEffect(Unit) {
        // after process death nobody is waiting for this result anymore
        if (!vm.hasPendingRequest) {
            appState.navController.popBackStack()
        }
    }

    BackHandler(enabled = uiState.isCropping) {
        vm.onEvent(ImagePickerScreenUiEvent.OnCropCancel)
    }

    Scaffold(
        modifier = Modifier.safeDrawingPadding(),
        topBar = {
            DefaultToolbar(
                title = if (uiState.isCropping) stringResource(MR.strings.image_picker_crop_title) else null,
                navigationIcon = {
                    ToolbarButtons.Back {
                        if (uiState.isCropping) {
                            vm.onEvent(ImagePickerScreenUiEvent.OnCropCancel)
                        } else {
                            appState.navController.popBackStack()
                        }
                    }
                }
            )
        }
    ) {
        ImagePickerScreenCore(
            appState = appState,
            vm = vm,
            onExit = { appState.navController.popBackStack() }
        )
    }
}
