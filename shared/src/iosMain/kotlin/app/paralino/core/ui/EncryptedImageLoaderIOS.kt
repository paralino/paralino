package app.paralino.core.ui

import app.paralino.core.domain.image.ImageDownloadMonitor
import app.paralino.core.domain.image.ResolveEncryptedImageFileUseCase
import app.paralino.core.models.base.ImageModel
import app.paralino.core.presentation.imagepicker.ImageProcessor
import app.paralino.core.presentation.imagepicker.decodeUIImage
import app.paralino.core.provider.ICoroutineScopeProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import platform.UIKit.UIImage

/**
 * like [app.paralino.core.ui.components.EncryptedImageLoader] but for UIImage
 */
class EncryptedImageLoaderIOS(
    private val resolveImage: ResolveEncryptedImageFileUseCase,
    monitor: ImageDownloadMonitor,
    scopeProvider: ICoroutineScopeProvider,
) {
    private val scope: CoroutineScope = scopeProvider.defaultScope
    private val cache = LinkedHashMap<String, UIImage>()

    init {
        scope.launch(Dispatchers.Main) {
            monitor.downloadedImages.collect { downloaded -> cache.keys.retainAll(downloaded.keys) }
        }
    }

    fun cached(image: ImageModel): UIImage? {
        val path = image.path ?: return null
        val uiImage = cache.remove(path) ?: return null
        cache[path] = uiImage
        return uiImage
    }

    fun observe(image: ImageModel, onChange: (UIImage?) -> Unit): () -> Unit {
        val path = image.path ?: return {}
        val job = scope.launch(Dispatchers.Main) {
            resolveImage.observe(image).collect { bytes ->
                if (bytes == null) {
                    cache.remove(path)
                    onChange(null)
                } else {
                    onChange(cached(image) ?: decode(bytes)?.also { put(path, it) })
                }
            }
        }
        return { job.cancel() }
    }

    private suspend fun decode(bytes: ByteArray): UIImage? {
        return withContext(Dispatchers.Default) {
            try {
                ImageProcessor.decodeUIImage(bytes, maxSize = 256)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
        }
    }

    private fun put(path: String, uiImage: UIImage) {
        cache[path] = uiImage
        while (cache.size > 50) {
            cache.remove(cache.keys.first())
        }
    }
}
