package app.paralino.core.ui.imagepicker

import androidx.compose.runtime.Composable
import app.paralino.core.presentation.imagepicker.PickedImageResult

@Composable
expect fun rememberPhotoPickerLauncher(onResult: (PickedImageResult) -> Unit): () -> Unit

@Composable
expect fun rememberFilePickerLauncher(onResult: (PickedImageResult) -> Unit): () -> Unit

/** Null if the device has no camera */
@Composable
expect fun rememberCameraLauncher(onResult: (PickedImageResult) -> Unit): (() -> Unit)?

@Composable
expect fun rememberOpenAppSettings(): () -> Unit
