//
//  EditMemberProfileScreen.swift
//  paralino-ios
//
//  Created by Zelimir on 03.12.26.
//

import SwiftUI
import shared

struct EditMemberProfileScreen: View {
    
    @Binding var path: [NavigationGraph]
    @StateObject var appState: ViewModelFactoryIOS<EditMemberProfileViewModel>
    
    var body: some View {
        ZStack {
            Color.themebackground.ignoresSafeArea(.all, edges: .vertical)
            ComposeRepresentable {
                ScreensIOS.shared.home.EditMemberProfileScreenVC(
                    vm: appState.vm,
                    onPickImage: {
                        path.append(.imagePicker(request: appState.vm.imagePickerRequest()))
                    },
                    onExit: { path.removeLast() }
                )
            }
            .toolbarTitleDisplayMode(.inline)
            .navigationTitle(
                appState.vm.isContact
                    ? MR.shared.strings.member_contact_edit.localizedString()
                    : MR.shared.strings.settings_account_edit_profile.localizedString()
            )
        }
    }
    
    static func createState(groupId: String, userId: String) -> ViewModelFactoryIOS<EditMemberProfileViewModel> {
        ViewModelFactoryIOS(vm: KoinIOS.ViewModels.shared.editMemberProfileVM(groupId: groupId, userId: userId))
    }
}
