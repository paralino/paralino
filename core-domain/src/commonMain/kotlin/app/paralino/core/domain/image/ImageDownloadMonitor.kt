package app.paralino.core.domain.image

import app.paralino.core.db.MainDatabaseHelper
import app.paralino.core.logg
import app.paralino.core.provider.ICoroutineScopeProvider
import app.paralino.core.repo.api.IStorageApi
import app.paralino.core.utils.exceptions.NotFoundException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ImageDownloadMonitor(
    private val database: MainDatabaseHelper,
    private val storageApi: IStorageApi,
    private val files: ImageFilesDataSource,
    private val scopeProvider: ICoroutineScopeProvider,
) {

    private val _downloadedImages = MutableStateFlow<Map<String, String>>(emptyMap())

    // missing imagePath is not downloaded yet
    val downloadedImages: StateFlow<Map<String, String>> = _downloadedImages

    // maybe deleted on the server or missing
    private val notFoundPaths = MutableStateFlow<Set<String>>(emptySet())
    private val redownloadedPaths = mutableSetOf<String>()

    private val downloadMutex = Mutex()
    private val fileMutex = Mutex()
    private var workScope = newWorkScope()
    private var isStarted = false

    private fun newWorkScope() = CoroutineScope(scopeProvider.ioDispatcher + SupervisorJob())

    fun start() {
        isStarted = true
        workScope.cancel()
        workScope = newWorkScope()

        workScope.launch {
            try {
                deleteUnreferenced()
                database.observe { imagePathsDao.observeAll() }
                    .conflate()
                    .collect { imagePaths -> downloadMissing(imagePaths) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logg.tag(TAG).w("Image monitor stopped: ${e::class.simpleName}")
            }
        }
    }

    fun checkAndDownloadNow() {
        workScope.launch {
            try {
                downloadMissing(database.imagePathsDao.getAll())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logg.tag(TAG).w("Image scan failed: ${e::class.simpleName}")
            }
        }
    }

    suspend fun cancelClearAndRestart() {
        workScope.cancel()
        workScope = newWorkScope()

        fileMutex.withLock {
            try {
                files.deleteAll()
            } catch (e: Exception) {
                logg.tag(TAG).w("Unable to delete image files: ${e::class.simpleName}")
            }
            _downloadedImages.value = emptyMap()
            notFoundPaths.value = emptySet()
            redownloadedPaths.clear()
        }

        if (isStarted) {
            // start listening again fresh
            start()
        }
    }

    fun redownload(path: ImagePath) {
        workScope.launch {
            try {
                fileMutex.withLock {
                    val isAddedToRedownload = redownloadedPaths.add(path.value)
                    // this is just to retry once, if fails the second time, then consider it broken
                    if (!isAddedToRedownload) {
                        return@launch
                    }
                    files.delete(path)
                    _downloadedImages.update { it - path.value }
                }
                downloadMutex.withLock { download(path.value) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logg.tag(TAG).w("Image redownload failed: ${e::class.simpleName}")
            }
        }
    }

    private suspend fun downloadMissing(imagePaths: List<String>) {
        downloadMutex.withLock {
            imagePaths.forEach { imagePath ->
                try {
                    download(imagePath)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    logg.tag(TAG).w("Image download failed: ${e::class.simpleName}")
                }
            }
        }
    }

    private suspend fun download(imagePath: String) {
        if (imagePath in _downloadedImages.value || imagePath in notFoundPaths.value) return

        val path = ImagePath.parse(imagePath)
        if (path == null) {
            logg.tag(TAG).w("Skip invalid image path")
            return
        }

        val isStored = fileMutex.withLock { files.exists(path) }
        val bytes = if (isStored) {
            null
        } else {
            try {
                storageApi.downloadFile(bucketId = path.bucketId, fileId = path.fileId)
            } catch (e: NotFoundException) {
                notFoundPaths.update { it + imagePath }
                return
            }
        }

        fileMutex.withLock {
            currentCoroutineContext().ensureActive()
            if (bytes != null) {
                files.save(path, bytes)
            }
            _downloadedImages.update { it + (imagePath to files.filePath(path)) }
        }
    }

    private suspend fun deleteUnreferenced() {
        val referenced = database.imagePathsDao.getAll().toSet()
        fileMutex.withLock {
            files.storedImagePaths()
                .filter { it.value !in referenced }
                .forEach { path ->
                    try {
                        files.delete(path)
                    } catch (e: Exception) {
                        logg.tag(TAG).w("Unable to delete image file: ${e::class.simpleName}")
                    }
                }
        }
    }

    private companion object {
        const val TAG = "images"
    }
}
