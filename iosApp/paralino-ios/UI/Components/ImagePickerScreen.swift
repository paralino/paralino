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
    @StateObject var appState: ImagePickerState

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
                    onExit: {
                        path.removeLast()
                    }
                )
            }
        }
        .navigationTitle(appState.isCropping ? MR.shared.strings.image_picker_crop_title.localizedString() : "")
        .navigationBarTitleDisplayMode(.inline)
        .navigationBarBackButtonHidden(appState.isCropping)
        .toolbar {
            if appState.isCropping {
                ToolbarItem(placement: .topBarLeading) {
                    Button(MR.shared.strings.button_cancel.localizedString()) {
                        appState.vm.onEvent(event: ImagePickerScreenUiEvent.OnCropCancel())
                    }
                }
            }
        }
        .ignoresSafeArea(.all, edges: .bottom)
    }

    static func createState(request: ImagePickerRequest) -> ImagePickerState {
        ImagePickerState(vm: KoinIOS.ViewModels.shared.imagePickerVM(request: request))
    }
}

@MainActor
class ImagePickerState: ObservableObject {

    nonisolated(unsafe) let vm: ImagePickerViewModel
    @Published var isCropping: Bool = false

    init(vm: ImagePickerViewModel) {
        self.vm = vm

        vm.observe(flow: vm.uiState) { [weak self] state in
            if let uiState = PayloadSwift<ImagePickerScreenState>(data: state).dataOrNil {
                self?.isCropping = uiState.isCropping
            }
        }
    }

    deinit {
        vm.cleanup()
    }
}
