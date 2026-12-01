package app.paralino.core.domain.image

import app.paralino.core.crypto.CryptoCore
import app.paralino.core.logg
import app.paralino.core.models.base.ImageFileData
import app.paralino.core.models.base.ImageModel
import app.paralino.core.provider.ICoroutineScopeProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

class ResolveEncryptedImageFileUseCase(
    private val monitor: ImageDownloadMonitor,
    private val files: ImageFilesDataSource,
    private val cryptoCore: CryptoCore,
    private val scopeProvider: ICoroutineScopeProvider,
) {
    fun observe(image: ImageModel): Flow<ByteArray?> {
        val path = ImagePath.parse(image.path) ?: return flowOf(null)
        val fileData = image.getFileData() ?: return flowOf(null)

        return monitor.downloadedImages
            .map { path.value in it }
            .distinctUntilChanged()
            .map { isDownloaded -> if (isDownloaded) decrypt(path, fileData) else null }
            .flowOn(scopeProvider.ioDispatcher)
    }

    private suspend fun decrypt(path: ImagePath, fileData: ImageFileData): ByteArray? {
        when (fileData.v) {
            1 -> {
                return try {
                    cryptoCore.decryptBytesWithKey(data = files.read(path), key = fileData.key)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    logg.tag("images").w("Image decryption failed: ${e::class.simpleName}")
                    null
                }
            }

            else -> {
                logg.tag("images").w("Unsupported image version ${fileData.v}")
                return null
            }
        }
    }
}
