package app.paralino.core.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.ImageBitmap
import app.paralino.core.domain.image.ImageDownloadMonitor
import app.paralino.core.domain.image.ResolveEncryptedImageFileUseCase
import app.paralino.core.models.base.ImageModel
import app.paralino.core.presentation.imagepicker.ImageProcessor
import app.paralino.core.provider.ICoroutineScopeProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

val LocalEncryptedImageLoader = staticCompositionLocalOf<EncryptedImageLoader?> { null }

class EncryptedImageLoader(
    private val resolveImage: ResolveEncryptedImageFileUseCase,
    monitor: ImageDownloadMonitor,
    scopeProvider: ICoroutineScopeProvider,
) {
    private val cache = LinkedHashMap<String, ImageBitmap>()

    init {
        scopeProvider.defaultScope.launch(Dispatchers.Main) {
            monitor.downloadedImages.collect { downloaded -> cache.keys.retainAll(downloaded.keys) }
        }
    }

    fun cached(image: ImageModel): ImageBitmap? {
        val path = image.path ?: return null
        val bitmap = cache.remove(path) ?: return null
        cache[path] = bitmap
        return bitmap
    }

    fun observe(image: ImageModel): Flow<ImageBitmap?> {
        val path = image.path ?: return flowOf(null)
        return resolveImage.observe(image).map { bytes ->
            if (bytes == null) {
                cache.remove(path)
                null
            } else {
                cached(image) ?: decode(bytes)?.also { put(path, it) }
            }
        }
    }

    private suspend fun decode(bytes: ByteArray): ImageBitmap? {
        return withContext(Dispatchers.Default) {
            try {
                ImageProcessor.decode(bytes, maxSize = 256)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
        }
    }

    private fun put(path: String, bitmap: ImageBitmap) {
        cache[path] = bitmap
        while (cache.size > 50) {
            cache.remove(cache.keys.first())
        }
    }
}

@Composable
fun rememberEncryptedImage(image: ImageModel): ImageBitmap? {
    val loader = LocalEncryptedImageLoader.current ?: return null
    val state = remember(loader, image) { mutableStateOf(loader.cached(image)) }
    LaunchedEffect(loader, image) {
        loader.observe(image).collect { state.value = it }
    }
    return state.value
}
