package app.paralino.core.ui.imagepicker

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import app.paralino.core.logg
import app.paralino.core.domain.image.PickedImageResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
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

@Composable
actual fun rememberCameraLauncher(onResult: (PickedImageResult) -> Unit): (() -> Unit)? {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentOnResult by rememberUpdatedState(onResult)
    val hasCamera = remember(context) {
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
    }

    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            val file = cameraPhotoFile(context)
            if (!success) {
                file.delete()
                currentOnResult(PickedImageResult.Cancelled)
                return@rememberLauncherForActivityResult
            }
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    try {
                        file.inputStream().use { it.readImageBytesUntilSizeLimit() }
                    } catch (e: Exception) {
                        logg.e("Failed to read camera photo: ${e::class.simpleName}")
                        PickedImageResult.Failed
                    } finally {
                        file.delete()
                    }
                }
                currentOnResult(result)
            }
        }

    val launch = remember(launcher, context) {
        {
            try {
                val file = cameraPhotoFile(context)
                file.parentFile?.mkdirs()
                val uri =
                    FileProvider.getUriForFile(context, "${context.packageName}.imagepicker", file)
                launcher.launch(uri)
            } catch (e: Exception) {
                // no camera app or file provider issue
                logg.e("Failed to open camera: ${e::class.simpleName}")
                currentOnResult(PickedImageResult.Failed)
            }
        }
    }
    return if (hasCamera) launch else null
}

// cleaned up on app start by ImageCleanupUseCase if it's left behind
private fun cameraPhotoFile(context: Context): File =
    File(context.cacheDir, "${PickedImageResult.IMAGE_PICKER_CACHE_DIR}/camera_photo.jpg")

@Composable
actual fun rememberOpenAppSettings(): () -> Unit {
    val context = LocalContext.current
    return remember(context) {
        {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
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
                            logg.e("Failed to read picked image: ${e::class.simpleName}")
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
        if (total > PickedImageResult.MAX_PICKED_IMAGE_BYTES) return PickedImageResult.TooLarge
        output.write(buffer, 0, read)
    }
    return PickedImageResult.Picked(output.toByteArray())
}
