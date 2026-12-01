package app.paralino.core.repo.api

import app.paralino.core.models.Payload
import app.paralino.core.models.getOrThrow
import app.paralino.core.provider.toByteArray
import platform.Foundation.NSData

class StorageApiWrapper(
    private val api: IStorageApiIOS
) : IStorageApi {

    override suspend fun downloadFile(bucketId: String, fileId: String): ByteArray {
        return api.downloadFile(bucketId, fileId).getOrThrow().toByteArray()
    }
}

interface IStorageApiIOS {
    suspend fun downloadFile(bucketId: String, fileId: String): Payload<NSData>
}
