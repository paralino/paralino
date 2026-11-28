//
//  ProfileSetupScreen.swift
//  paralino-ios
//
//  Created by Zelimir on 14.06.23.
//

import SwiftUI
import shared

struct ProfileSetupScreen: View {

    @StateObject var appState = ViewModelFactoryIOS(vm: KoinIOS.ViewModels.shared.editProfileVM)
    @State var path: [NavigationGraph] = []

    var body: some View {
        NavigationStack(path: $path) {
            ZStack {
                Color.themebackground.ignoresSafeArea(.all, edges: .vertical)
                ComposeRepresentable {
                    ScreensIOS.shared.login.CompleteProfileVC(
                        vm: appState.vm
                    ) {
                        path.append(.imagePicker(request: appState.vm.imagePickerRequest()))
                    }
                }
                .toolbarTitleDisplayMode(.inline)
            }
            .navigationDestination(for: NavigationGraph.self) { route in
                if case let .imagePicker(request) = route {
                    ImagePickerScreen(path: $path, appState: ImagePickerScreen.createState(request: request))
                }
            }
        }
    }
}

struct ProfileSetupScreen_Previews: PreviewProvider {
    static var previews: some View {
        ProfileSetupScreen()
    }
}
