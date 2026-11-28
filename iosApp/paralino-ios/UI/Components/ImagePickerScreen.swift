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

    @Environment(\.safeAreaInsets) private var safeAreaInsets

    var body: some View {
        ZStack {
            Color.themebackground.ignoresSafeArea(.all, edges: .vertical)
            ComposeRepresentable {
                ScreensIOS.shared.home.ImagePickerScreenVC(
                    vm: appState.vm,
                    paddingValues: AppleScreenPaddingValues(
                        start: safeAreaInsets.start,
                        top: 0,
                        end: safeAreaInsets.end,
                        bottom: safeAreaInsets.bottom
                    ),
                    onImagePicked: {
                        path.removeLast()
                    }
                )
            }
        }
        .navigationBarTitleDisplayMode(.inline)
        .ignoresSafeArea(.all, edges: .bottom)
    }

    static func createState(request: ImagePickerRequest) -> ViewModelFactoryIOS<ImagePickerViewModel> {
        ViewModelFactoryIOS(vm: KoinIOS.ViewModels.shared.imagePickerVM(request: request))
    }
}
