//
//  ImagePickerScreen.swift
//  paralino-ios
//
//  Created by Zelimir on 28.11.26.
//

import Foundation
import SwiftUI
import shared

struct ImagePickerScreen: View {

    @Binding var path: [NavigationGraph]
    @StateObject var appState: ViewModelFactoryIOS<ImagePickerViewModel>

    var body: some View {
        ZStack {
            Color.themebackground.ignoresSafeArea(.all, edges: .vertical)
            ScrollView {
                LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 8, alignment: .center), count: 6), spacing: 8) {
                    ForEach(Array(appState.vm.images.enumerated()), id: \.offset) { _, image in
                        Button(
                            action: {
                                appState.vm.onImagePicked(image: image)
                                path.removeLast()
                            }
                        ) {
                            Image(uiImage: Emojis.shared.getResourceFromIcon(icon: image.getImageValue() ?? "").toUIImage()!)
                                .resizable()
                                .imageScale(.medium)
                                .padding(8)
                        }
                        .aspectRatio(1.0, contentMode: .fill)
                        .frame(maxWidth: .infinity, maxHeight: .infinity)
                        .background(Color.themeSurface)
                        .cornerRadius(10)
                        .clipped()
                    }
                }
                .padding()
            }
        }
        .navigationBarTitleDisplayMode(.inline)
    }

    static func createState(request: ImagePickerRequest) -> ViewModelFactoryIOS<ImagePickerViewModel> {
        ViewModelFactoryIOS(vm: KoinIOS.ViewModels.shared.imagePickerVM(request: request))
    }
}
