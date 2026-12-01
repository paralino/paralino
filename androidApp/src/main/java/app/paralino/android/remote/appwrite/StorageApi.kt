package app.paralino.android.remote.appwrite

import app.paralino.core.repo.api.IStorageApi

class StorageApi(
    private val remoteModule: AppWriteRemoteModule
) : IStorageApi {

    override suspend fun downloadFile(bucketId: String, fileId: String): ByteArray {
        return remoteModule.execute {
            storage.getFileDownload(bucketId = bucketId, fileId = fileId)
        }
    }
}
