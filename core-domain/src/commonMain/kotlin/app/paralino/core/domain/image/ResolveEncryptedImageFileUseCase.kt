package app.paralino.core.domain.image

import app.paralino.core.crypto.CryptoCore
import app.paralino.core.logg
import app.paralino.core.models.base.ImageModel
import app.paralino.core.provider.ICoroutineScopeProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class ResolveEncryptedImageFileUseCase(
    private val monitor: ImageDownloadMonitor,
    private val files: ImageFilesDataSource,
    private val cryptoCore: CryptoCore,
    private val scopeProvider: ICoroutineScopeProvider,
) {
    fun observe(image: ImageModel): Flow<ByteArray?> {
        val path = ImagePath.parse(image.path) ?: return flowOf(null)
        if (image.getFileData() == null) return flowOf(null)

        return monitor.downloadedImages
            .map { path.value in it }
            .distinctUntilChanged()
            .map { isDownloaded -> if (isDownloaded) readAndDecrypt(path, image) else null }
            .flowOn(scopeProvider.ioDispatcher)
    }

    suspend fun read(image: ImageModel): ByteArray? {
        val path = ImagePath.parse(image.path) ?: return null
        return withContext(scopeProvider.ioDispatcher) { readAndDecrypt(path, image) }
    }

    private suspend fun readAndDecrypt(path: ImagePath, image: ImageModel): ByteArray? {
        val data = try {
            files.read(path)
        } catch (e: Exception) {
            logg.tag("images").w("Image read failed: ${e::class.simpleName}")
            return null
        }
        return decrypt(data, image)
    }

    suspend fun decrypt(data: ByteArray, image: ImageModel): ByteArray? {
        val fileData = image.getFileData() ?: return null
        when (fileData.v) {
            1 -> {
                return try {
                    cryptoCore.decryptBytesWithKey(data = data, key = fileData.key)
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
