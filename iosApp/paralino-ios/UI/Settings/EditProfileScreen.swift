//
//  EditProfileScreen.swift
//  paralino-ios
//
//  Created by Zelimir on 23.06.23.
//

import SwiftUI
import shared

struct EditProfileScreen: View {
    
    @StateObject var appState = ViewModelFactoryIOS(vm: KoinIOS.ViewModels.shared.editProfileVM)
    @Binding var path: [NavigationGraph]
    
    var body: some View {
        ZStack {
            Color.themebackground.ignoresSafeArea(.all, edges: .vertical)
            ComposeRepresentable {
                ScreensIOS.shared.settings.EditProfileScreenVC(
                    vm: appState.vm,
                    onPickImage: {
                        path.append(.imagePicker(request: appState.vm.imagePickerRequest()))
                    },
                    onOpenGroupProfile: { groupId in
                        path.append(.home(.editMemberProfile(groupId: groupId, userId: appState.vm.currentUserId)))
                    },
                    onExit: { path.removeLast() }
                )
            }
            .toolbarTitleDisplayMode(.inline)
            .navigationTitle(MR.shared.strings.settings_account_edit_profile.localizedString())
        }
    }
}

struct EditProfileScreen_Previews: PreviewProvider {
    @State static var path: [NavigationGraph] = [.settings(.editProfile)]
    static var previews: some View {
        EditProfileScreen(path: $path)
    }
}
