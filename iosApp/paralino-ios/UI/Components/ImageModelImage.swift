//
//  ImageModelImage.swift
//  paralino-ios
//
//  Created by Zelimir on 09.07.23.
//

import SwiftUI
import shared

struct ImageModelImage: View {
    let imageModel: ImageModel
    var useBackgroundForEmoji: Bool = true
    var imageScale: CGFloat = 0.8
    
    var body: some View {
        if let imageType = imageModel.getImageType() {
            switch imageType {
            case .emoji:
                if let emoji = imageModel.getImageValue() {
                    GeometryReader { geometry in
                        let imageSize = min(geometry.size.height, geometry.size.width) * imageScale
                        ZStack(alignment: .center) {
                            Image(uiImage: Emojis.shared.getResourceFromIcon(icon: emoji).toUIImage()!)
                                .resizable()
                                .aspectRatio(contentMode: .fit)
                                .frame(width: imageSize, height: imageSize, alignment: .center)
                        }
                        .aspectRatio(1.0, contentMode: .fill)
                        .frame(maxWidth: .infinity, maxHeight: .infinity)
                    }
                    .aspectRatio(1.0, contentMode: .fill)
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                    .background(useBackgroundForEmoji ? Color.themeSurface : Color.clear)
                }
            case .filewithkey:
                EncryptedImage(imageModel: imageModel)
            case .placeholder:
                symbolImage("lock.trianglebadge.exclamationmark.fill")
            default:
                symbolImage("info.circle")
            }
        } else {
            symbolImage("info.circle")
        }
    }
    
    private func symbolImage(_ systemName: String) -> some View {
        GeometryReader { geometry in
            let imageSize = min(geometry.size.height, geometry.size.width) * imageScale
            ZStack(alignment: .center) {
                Image(systemName: systemName)
                    .resizable()
                    .aspectRatio(contentMode: .fit)
                    .frame(width: imageSize, height: imageSize, alignment: .center)
                    .padding(8)
            }
            .aspectRatio(1.0, contentMode: .fill)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
        }
        .aspectRatio(1.0, contentMode: .fill)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(useBackgroundForEmoji ? Color.themeSurface : Color.clear)
    }
}

private struct EncryptedImage: View {
    let imageModel: ImageModel
    @State private var image: UIImage?
    @State private var stop: (() -> Void)?

    var body: some View {
        ZStack {
            if let image {
                Image(uiImage: image)
                    .resizable()
                    .scaledToFill()
            } else {
                Color.themeSurface
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .clipped()
        .onAppear { start() }
        .onDisappear { cancel() }
        .onChange(of: imageModel.path) {
            cancel()
            start()
        }
    }

    private func start() {
        let loader = KoinIOS.Instances.shared.encryptedImageLoaderIOS
        image = loader.cached(image: imageModel)
        stop = loader.observe(image: imageModel) { image = $0 }
    }

    private func cancel() {
        stop?()
        stop = nil
    }
}

struct ImageModelImage_Previews: PreviewProvider {
    static var previews: some View {
        ImageModelImage(
            imageModel: ImageModel.companion.placeholder(),
            useBackgroundForEmoji: true
        )
    }
}
