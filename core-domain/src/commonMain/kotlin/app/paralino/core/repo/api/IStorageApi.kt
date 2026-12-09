package app.paralino.core.repo.api

interface IStorageApi {

    suspend fun downloadFile(bucketId: String, fileId: String): ByteArray
}
