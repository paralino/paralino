package app.paralino.android.ui.shared

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import app.paralino.android.ui.main.MainAppState
import app.paralino.core.models.base.ImageModel
import app.paralino.core.presentation.imagepicker.ImagePickerViewModel
import app.paralino.core.ui.components.DefaultToolbar
import app.paralino.core.ui.components.ToolbarButtons
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@SuppressLint("UnusedMaterialScaffoldPaddingParameter")
@Composable
fun ImagePickerScreen(
    appState: MainAppState,
    requestKey: String,
    emojis: List<String>,
    vm: ImagePickerViewModel = koinViewModel { parametersOf(requestKey) },
) {
    LaunchedEffect(Unit) {
        // after process death nobody is waiting for this result anymore
        if (!vm.hasPendingRequest) {
            appState.navController.popBackStack()
        }
    }

    val images = remember(emojis) { emojis.map { ImageModel.emoji(it) } }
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
            images = images,
            onClick = {
                vm.onImagePicked(it)
                appState.navController.popBackStack()
            }
        )
    }
}
