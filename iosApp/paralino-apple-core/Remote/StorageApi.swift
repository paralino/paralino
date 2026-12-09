//
//  StorageApi.swift
//  paralino-ios
//
//  Created by Zelimir on 30.11.26.
//

import Foundation
import Appwrite
import shared

class StorageApi: IStorageApiIOS {

    let remoteModule: AppwriteRemoteModule

    init(remoteModule: AppwriteRemoteModule) {
        self.remoteModule = remoteModule
    }

    func downloadFile(bucketId: String, fileId: String) async throws -> Payload<NSData> {
        return await remoteModule.execute { module in
            let buffer = try await module.storage.getFileDownload(bucketId: bucketId, fileId: fileId)
            let bytes = buffer.getBytes(at: buffer.readerIndex, length: buffer.readableBytes) ?? []
            return NSData(data: Data(bytes))
        }
    }
}
