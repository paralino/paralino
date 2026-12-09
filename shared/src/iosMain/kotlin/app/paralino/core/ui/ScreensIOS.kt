package app.paralino.core.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.paralino.core.provider.KoinIOS
import app.paralino.core.ui.components.AppSnackbar
import app.paralino.core.ui.components.LocalEncryptedImageLoader
import app.paralino.core.ui.theme.AppTheme

object ScreensIOS {
    val login = LoginScreens
    val home = HomeScreens
    val map = MainMapScreen
    val settings = SettingsScreens
}

@Composable
fun RootScreenIOS(content: @Composable (CoreUiState) -> Unit) {
    val coreUiState = rememberCoreUiState()
    CompositionLocalProvider(LocalEncryptedImageLoader provides KoinIOS.Instances.encryptedImageLoader) {
        AppTheme {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                scaffoldState = coreUiState.scaffoldState,
                snackbarHost = {
                    AppSnackbar(
                        drawingPaddingValues = remember { PaddingValues() },
                        snackbarHostState = it
                    )
                }
            ) { innerPadding ->
                content(coreUiState)
            }
        }
    }
}

data class AppleScreenPaddingValues(
    val start: Float,
    val top: Float,
    val end: Float,
    val bottom: Float
)

@Composable
fun AppleScreenPaddingValues.toComposePaddingValues() = remember (this) {
    PaddingValues(
        start = start.dp,
        top = top.dp,
        end = end.dp,
        bottom = bottom.dp
    )
}