package app.paralino.core.ui.imagepicker

import androidx.compose.runtime.Composable

@Composable
expect fun rememberPhotoPickerLauncher(onResult: (ByteArray?) -> Unit): () -> Unit
