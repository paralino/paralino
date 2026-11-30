package app.paralino.core.ui.imagepicker

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import app.paralino.core.logg
import app.paralino.core.presentation.imagepicker.MAX_PICKED_IMAGE_BYTES
import app.paralino.core.presentation.imagepicker.PickedImageResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.InputStream

@Composable
actual fun rememberPhotoPickerLauncher(onResult: (PickedImageResult) -> Unit): () -> Unit {
    val onUri = rememberUriBytesReader(onResult)
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia(), onUri)

    return remember(launcher) {
        { launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
    }
}

@Composable
actual fun rememberFilePickerLauncher(onResult: (PickedImageResult) -> Unit): () -> Unit {
    val onUri = rememberUriBytesReader(onResult)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument(), onUri)

    return remember(launcher) {
        { launcher.launch(arrayOf("image/*")) }
    }
}

/** Null uri means the picker was dismissed */
@Composable
private fun rememberUriBytesReader(onResult: (PickedImageResult) -> Unit): (Uri?) -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentOnResult by rememberUpdatedState(onResult)

    return remember(context, scope) {
        { uri ->
            if (uri == null) {
                currentOnResult(PickedImageResult.Cancelled)
            } else {
                scope.launch {
                    val result = withContext(Dispatchers.IO) {
                        try {
                            context.contentResolver.openInputStream(uri)
                                ?.use { it.readImageBytesUntilSizeLimit() }
                                ?: PickedImageResult.Failed
                        } catch (e: Exception) {
                            logg.e("Failed to read picked image", e)
                            PickedImageResult.Failed
                        }
                    }
                    currentOnResult(result)
                }
            }
        }
    }
}

private fun InputStream.readImageBytesUntilSizeLimit(): PickedImageResult {
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(64 * 1024)
    var total = 0
    while (true) {
        val read = read(buffer)
        if (read == -1) break
        total += read
        if (total > MAX_PICKED_IMAGE_BYTES) return PickedImageResult.TooLarge
        output.write(buffer, 0, read)
    }
    return PickedImageResult.Picked(output.toByteArray())
}
