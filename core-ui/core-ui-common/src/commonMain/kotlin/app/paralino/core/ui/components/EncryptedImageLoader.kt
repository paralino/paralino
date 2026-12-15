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
    private data class CacheKey(val path: String, val maxSize: Int)

    private val cache = LinkedHashMap<CacheKey, ImageBitmap>()

    init {
        scopeProvider.defaultScope.launch(Dispatchers.Main) {
            monitor.downloadedImages.collect { downloaded ->
                cache.keys.removeAll { it.path !in downloaded.keys }
            }
        }
    }

    fun cached(image: ImageModel, maxSize: Int): ImageBitmap? {
        val key = CacheKey(image.path ?: return null, maxSize)
        val bitmap = cache.remove(key) ?: return null
        cache[key] = bitmap
        return bitmap
    }

    fun observe(image: ImageModel, maxSize: Int): Flow<ImageBitmap?> {
        val key = CacheKey(image.path ?: return flowOf(null), maxSize)
        return resolveImage.observe(image).map { bytes ->
            if (bytes == null) {
                cache.remove(key)
                null
            } else {
                cached(image, maxSize) ?: decode(bytes, maxSize)?.also { put(key, it) }
            }
        }
    }

    private suspend fun decode(bytes: ByteArray, maxSize: Int): ImageBitmap? {
        return withContext(Dispatchers.Default) {
            try {
                ImageProcessor.decode(bytes, maxSize = maxSize)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
        }
    }

    private fun put(key: CacheKey, bitmap: ImageBitmap) {
        cache[key] = bitmap
        while (cache.size > 50) {
            cache.remove(cache.keys.first())
        }
    }
}

@Composable
fun rememberEncryptedImage(image: ImageModel, maxSize: Int = 256): ImageBitmap? {
    val loader = LocalEncryptedImageLoader.current ?: return null
    // show the default-size bitmap, if cached, while the requested size decodes
    val state = remember(loader, image, maxSize) {
        mutableStateOf(loader.cached(image, maxSize) ?: loader.cached(image, 256))
    }
    LaunchedEffect(loader, image, maxSize) {
        loader.observe(image, maxSize).collect { state.value = it }
    }
    return state.value
}
