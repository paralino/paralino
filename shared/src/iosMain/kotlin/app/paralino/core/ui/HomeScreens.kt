package app.paralino.core.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.uikit.OnFocusBehavior
import androidx.compose.ui.viewinterop.UIKitInteropInteractionMode
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitViewController
import androidx.compose.ui.window.ComposeUIViewController
import app.paralino.core.models.base.GroupOrSpaceId
import app.paralino.core.presentation.billing.BillingScreenSourceType
import app.paralino.core.presentation.common.BottomSheetPickerType
import app.paralino.core.presentation.common.PlaceListItemData
import app.paralino.core.presentation.groups.add_member.MemberInviteViewModel
import app.paralino.core.presentation.groups.detail.GroupDetailViewModel
import app.paralino.core.presentation.groups.detail.GroupSpaceFocusedFeatureChildItem
import app.paralino.core.presentation.groups.edit.CreateGroupViewModel
import app.paralino.core.presentation.groups.settings.BatteryNotificationsViewModel
import app.paralino.core.presentation.groups.member_profile.EditMemberProfileViewModel
import app.paralino.core.presentation.groups.settings.GroupSettingsViewModel
import app.paralino.core.presentation.history.LocationHistoryDeleteViewModel
import app.paralino.core.presentation.imagepicker.ImagePickerViewModel
import app.paralino.core.presentation.onboarding.AccountOnboardingViewModel
import app.paralino.core.presentation.onboarding.GroupJoinWelcomeViewModel
import app.paralino.core.presentation.personal_space.PersonalSpaceViewModel
import app.paralino.core.presentation.personal_space.settings.PersonalSpaceSettingsViewModel
import app.paralino.core.presentation.places.create.CreatePlaceViewModel
import app.paralino.core.presentation.places.detail.PlaceDetailScreenState
import app.paralino.core.presentation.places.detail.PlaceDetailViewModel
import app.paralino.core.presentation.places.list.PlacesListScreenState
import app.paralino.core.presentation.places.list.PlacesViewModel
import app.paralino.core.presentation.privacyzones.create.CreatePrivacyZoneViewModel
import app.paralino.core.presentation.privacyzones.detail.PrivacyZoneDetailScreenState
import app.paralino.core.presentation.privacyzones.detail.PrivacyZoneDetailViewModel
import app.paralino.core.presentation.privacyzones.list.PrivacyZonesListScreenState
import app.paralino.core.presentation.privacyzones.list.PrivacyZonesViewModel
import app.paralino.core.presentation.settings.billing.PlanInfoViewModel
import app.paralino.core.presentation.share.SharingStartViewModel
import app.paralino.core.ui.groups.BatteryNotificationsScreenCore
import app.paralino.core.ui.groups.GroupCreateScreenCore
import app.paralino.core.ui.groups.EditMemberProfileScreenCore
import app.paralino.core.ui.groups.GroupDetailScreenCore
import app.paralino.core.ui.groups.GroupSettingsScreenCore
import app.paralino.core.ui.history.LocationHistoryDeleteScreenCore
import app.paralino.core.ui.imagepicker.ImagePickerScreenCore
import app.paralino.core.ui.invite.MemberInviteScreenCore
import app.paralino.core.ui.onboarding.FreePlanInfoScreenCore
import app.paralino.core.ui.onboarding.GroupJoinWelcomeScreenCore
import app.paralino.core.ui.onboarding.account.AccountOnboardingScreenCore
import app.paralino.core.ui.personal_space.PersonalSpaceScreenCore
import app.paralino.core.ui.personal_space.PersonalSpaceSettingsScreenCore
import app.paralino.core.ui.places.CreatePlaceScreenCore
import app.paralino.core.ui.places.PlaceAlertsSettingsScreenCore
import app.paralino.core.ui.places.PlaceDetailScreenCore
import app.paralino.core.ui.places.PlacesScreenCore
import app.paralino.core.ui.privacyzones.CreatePrivacyZoneScreenCore
import app.paralino.core.ui.privacyzones.PrivacyZoneDetailScreenCore
import app.paralino.core.ui.privacyzones.PrivacyZonesScreenCore
import app.paralino.core.ui.share.SharingStartScreenCore
import kotlinx.cinterop.ExperimentalForeignApi
import platform.UIKit.UIViewController

object HomeScreens {
    fun AccountOnboardingScreenVC(
        vm: AccountOnboardingViewModel,
        paddingValues: AppleScreenPaddingValues,
        onCreateGroup: () -> Unit,
        openPersonalCodes: () -> Unit,
        openPaywall: (BillingScreenSourceType) -> Unit,
        onSharePersonalCode: (String) -> Unit,
        openSharingScreen: (GroupOrSpaceId) -> Unit,
        askNotificationPermission: () -> Unit,
        openGroupJoinWelcome: (String) -> Unit,
        openEditProfile: () -> Unit,
    ) = ComposeUIViewController {
        RootScreenIOS {
            AccountOnboardingScreenCore(
                modifier = Modifier.padding(paddingValues.toComposePaddingValues()),
                appState = it,
                vm = vm,
                onCreateGroup = onCreateGroup,
                openPersonalCodes = openPersonalCodes,
                openPaywall = openPaywall,
                onSharePersonalCode = onSharePersonalCode,
                openSharingScreen = openSharingScreen,
                askNotificationPermission = askNotificationPermission,
                openGroupJoinWelcome = openGroupJoinWelcome,
                openEditProfile = openEditProfile,
            )
        }
    }

    fun GroupCreateScreenVC(
        vm: CreateGroupViewModel,
        onPickImage: () -> Unit,
        groupUpdated: (String) -> Unit
    ) = ComposeUIViewController(
        configure = {
            onFocusBehavior = OnFocusBehavior.DoNothing
        }
    ) {
        RootScreenIOS {
            GroupCreateScreenCore(
                appState = it,
                vm = vm,
                groupUpdated = groupUpdated,
                onPickImage = onPickImage,
            )
        }
    }

    fun ImagePickerScreenVC(
        vm: ImagePickerViewModel,
        paddingValues: AppleScreenPaddingValues,
        onExit: () -> Unit,
    ) = ComposeUIViewController {
        RootScreenIOS {
            ImagePickerScreenCore(
                appState = it,
                vm = vm,
                contentPadding = paddingValues.toComposePaddingValues(),
                onExit = onExit
            )
        }
    }

    fun GroupDetailScreenVC(
        vm: GroupDetailViewModel,
        groupId: String?,
        paddingValues: AppleScreenPaddingValues,
        openMemberAdd: () -> Unit,
        openMap: () -> Unit,
        openPlaces: () -> Unit,
        openPlace: (GroupSpaceFocusedFeatureChildItem) -> Unit,
        openPrivacyZones: () -> Unit,
        openPrivacyZone: (GroupSpaceFocusedFeatureChildItem) -> Unit,
        openGroupSettings: () -> Unit,
        openMemberRawData: (String) -> Unit,
        openEditMemberProfile: (userId: String) -> Unit,
        openSharing: () -> Unit,
        openPaywall: () -> Unit,
        onNavigateBack: () -> Unit,
        askNotificationPermission: () -> Unit,
        askLocationService: () -> Unit,
        askLocationPermission: () -> Unit,
        askBackgroundLocationPermission: () -> Unit,
    ) = ComposeUIViewController {
        RootScreenIOS {
            GroupDetailScreenCore(
                appState = it,
                vm = vm,
                groupId = groupId,
                contentPadding = paddingValues.toComposePaddingValues(),
                openMemberAdd = openMemberAdd,
                openMap = openMap,
                openPlaces = openPlaces,
                openPlace = openPlace,
                openPrivacyZones = openPrivacyZones,
                openPrivacyZone = openPrivacyZone,
                openGroupSettings = openGroupSettings,
                openMemberRawData = openMemberRawData,
                openEditMemberProfile = openEditMemberProfile,
                openSharing = openSharing,
                openPaywall = openPaywall,
                onNavigateBack = onNavigateBack,
                askNotificationPermission = askNotificationPermission,
                askLocationService = askLocationService,
                askLocationPermission = askLocationPermission,
                askBackgroundLocationPermission = askBackgroundLocationPermission
            )
        }
    }

    fun EditMemberProfileScreenVC(
        vm: EditMemberProfileViewModel,
        onPickImage: () -> Unit,
        onExit: () -> Unit
    ) = ComposeUIViewController(
        configure = {
            onFocusBehavior = OnFocusBehavior.DoNothing
        }
    ) {
        RootScreenIOS {
            EditMemberProfileScreenCore(
                appState = it,
                vm = vm,
                onPickImage = onPickImage,
                onExit = onExit,
            )
        }
    }

    fun GroupSettingsScreenVC(
        vm: GroupSettingsViewModel,
        openEditGroup: () -> Unit,
        onGroupDeleted: () -> Unit,
        openRawDataScreen: () -> Unit,
        openBatteryNotificationsSettings: () -> Unit,
        openLocationHistorySettings: () -> Unit,
    ) = ComposeUIViewController {
        RootScreenIOS {
            GroupSettingsScreenCore(
                appState = it,
                vm = vm,
                openEditGroup = openEditGroup,
                onGroupDeleted = onGroupDeleted,
                openRawDataScreen = openRawDataScreen,
                openBatteryNotificationsSettings = openBatteryNotificationsSettings,
                openLocationHistorySettings = openLocationHistorySettings
            )
        }
    }

    fun BatteryNotificationsSettingsScreenVC(
        vm: BatteryNotificationsViewModel,
        paddingValues: AppleScreenPaddingValues,
        openPaywall: () -> Unit,
    ) = ComposeUIViewController {
        RootScreenIOS {
            BatteryNotificationsScreenCore(
                appState = it,
                vm = vm,
                contentPadding = paddingValues.toComposePaddingValues(),
                openPaywall = openPaywall
            )
        }
    }

    fun MemberInviteScreenVC(
        vm: MemberInviteViewModel,
        isOnboarding: Boolean,
        onPickGroup: (BottomSheetPickerType.GroupPickerBottomSheet) -> Unit,
        openPaywall: (BillingScreenSourceType) -> Unit,
        onMemberAdded: () -> Unit,
        onSkipOnboarding: () -> Unit
    ) = ComposeUIViewController(
        configure = {
            onFocusBehavior = OnFocusBehavior.DoNothing
        }
    ) {
        RootScreenIOS {
            MemberInviteScreenCore(
                appState = it,
                vm = vm,
                isOnboarding = isOnboarding,
                contentPadding = PaddingValues(),
                onPickGroup = onPickGroup,
                openPaywall = openPaywall,
                onMemberAdded = onMemberAdded,
                onSkipOnboarding = onSkipOnboarding
            )
        }
    }

    fun PersonalSpaceScreenVC(
        vm: PersonalSpaceViewModel,
        paddingValues: AppleScreenPaddingValues,
        openSettings: () -> Unit,
        openTimeline: () -> Unit,
        openMap: () -> Unit,
        openPlaces: () -> Unit,
        openPlace: (GroupSpaceFocusedFeatureChildItem) -> Unit,
        openSharing: () -> Unit,
        openPaywall: () -> Unit,
        askNotificationPermission: () -> Unit,
        askLocationService: () -> Unit,
        askLocationPermission: () -> Unit,
        askBackgroundLocationPermission: () -> Unit,
    ) = ComposeUIViewController {
        RootScreenIOS {
            PersonalSpaceScreenCore(
                appState = it,
                vm = vm,
                contentPadding = paddingValues.toComposePaddingValues(),
                openSettings = openSettings,
                openTimeline = openTimeline,
                openMap = openMap,
                openPlaces = openPlaces,
                openPlace = openPlace,
                openSharing = openSharing,
                openPaywall = openPaywall,
                askNotificationPermission = askNotificationPermission,
                askLocationService = askLocationService,
                askLocationPermission = askLocationPermission,
                askBackgroundLocationPermission = askBackgroundLocationPermission
            )
        }
    }

    fun PersonalSpaceSettingsScreenVC(
        vm: PersonalSpaceSettingsViewModel,
        openRawDataScreen: () -> Unit,
        openBatteryNotificationsSettings: () -> Unit,
        openLocationHistorySettings: () -> Unit,
        openMap: () -> Unit,
    ) = ComposeUIViewController {
        RootScreenIOS {
            PersonalSpaceSettingsScreenCore(
                appState = it,
                vm = vm,
                openRawDataScreen = openRawDataScreen,
                openBatteryNotificationsSettings = openBatteryNotificationsSettings,
                openLocationHistorySettings = openLocationHistorySettings,
                openMap = openMap
            )
        }
    }

    fun StartSharingScreenVC(
        vm: SharingStartViewModel,
        onPickGroup: (BottomSheetPickerType.GroupPickerBottomSheet) -> Unit,
        onSharingStarted: () -> Unit,
        onSkipOnboarding: () -> Unit,
        openSubscriptions: () -> Unit,
        askNotificationPermission: () -> Unit,
        askLocationService: () -> Unit,
        askLocationPermission: () -> Unit,
        askBackgroundLocationPermission: () -> Unit,
        askBackgroundAccessPermission: () -> Unit,
    ) = ComposeUIViewController(
        configure = {
            onFocusBehavior = OnFocusBehavior.DoNothing
        }
    ) {
        RootScreenIOS {
            SharingStartScreenCore(
                appState = it,
                vm = vm,
                onPickGroup = onPickGroup,
                onSharingStarted = onSharingStarted,
                onSkipOnboarding = onSkipOnboarding,
                openSubscriptions = openSubscriptions,
                askNotificationPermission = askNotificationPermission,
                askLocationService = askLocationService,
                askLocationPermission = askLocationPermission,
                askBackgroundLocationPermission = askBackgroundLocationPermission,
                askBackgroundAccessPermission = askBackgroundAccessPermission,
                askPushNotificationService = {},
            )
        }
    }

    @OptIn(ExperimentalForeignApi::class, ExperimentalComposeUiApi::class)
    fun PlacesScreenVC(
        vm: PlacesViewModel,
        paddingValues: AppleScreenPaddingValues,
        addNewPlace: () -> Unit,
        openPaywall: () -> Unit,
        onSkipOnboarding: () -> Unit,
        openPlaceDetailScreen: (place: PlaceListItemData) -> Unit,
        askNotificationPermission: () -> Unit,
        mapUIView: (PlacesListScreenState) -> UIViewController,
    ) = ComposeUIViewController {
        RootScreenIOS {

            var userScroll by remember {
                mutableStateOf(true)
            }

            PlacesScreenCore(
                appState = it,
                vm = vm,
                userScrollEnabled = userScroll,
                contentPadding = paddingValues.toComposePaddingValues(),
                askNotificationPermission = askNotificationPermission,
                addNewPlace = addNewPlace,
                openPaywall = openPaywall,
                onSkipOnboarding = onSkipOnboarding,
                openPlaceDetails = openPlaceDetailScreen,
                mapContent = { state ->
                    Box(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        UIKitViewController(
                            modifier = Modifier.fillMaxSize(),
                            factory = { mapUIView(state) },
                            properties = UIKitInteropProperties(
                                interactionMode = UIKitInteropInteractionMode.NonCooperative,
                                isNativeAccessibilityEnabled = true
                            )
                        )
                    }
                }
            )
        }
    }

    @OptIn(ExperimentalForeignApi::class, ExperimentalComposeUiApi::class)
    fun PrivacyZonesScreenVC(
        vm: PrivacyZonesViewModel,
        paddingValues: AppleScreenPaddingValues,
        addNewPrivacyZone: () -> Unit,
        openPaywall: () -> Unit,
        onSkipOnboarding: () -> Unit,
        openPrivacyZoneDetailScreen: (zone: PlaceListItemData) -> Unit,
        mapUIView: (PrivacyZonesListScreenState) -> UIViewController,
    ) = ComposeUIViewController {
        RootScreenIOS {
            var userScroll by remember {
                mutableStateOf(true)
            }

            PrivacyZonesScreenCore(
                appState = it,
                vm = vm,
                userScrollEnabled = userScroll,
                contentPadding = paddingValues.toComposePaddingValues(),
                addNewPrivacyZone = addNewPrivacyZone,
                openPaywall = openPaywall,
                onSkipOnboarding = onSkipOnboarding,
                openPrivacyZoneDetails = openPrivacyZoneDetailScreen,
                mapContent = { state ->
                    Box(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        UIKitViewController(
                            modifier = Modifier.fillMaxSize(),
                            factory = { mapUIView(state) },
                            properties = UIKitInteropProperties(
                                interactionMode = UIKitInteropInteractionMode.NonCooperative,
                                isNativeAccessibilityEnabled = true
                            )
                        )
                    }
                }
            )
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    fun PlaceDetailScreenVC(
        vm: PlaceDetailViewModel,
        paddingValues: AppleScreenPaddingValues,
        openPlaceRawDataScreen: () -> Unit,
        openPlaceAlertsScreen: () -> Unit,
        openPlaceImprovementsScreen: () -> Unit,
        openPlaceNameEditScreen: () -> Unit,
        openPlacePositionEditScreen: () -> Unit,
        onNavigateBack: () -> Unit,
        mapUIView: (PlaceDetailScreenState) -> UIViewController,
    ) = ComposeUIViewController {
        RootScreenIOS {

            var userScroll by remember {
                mutableStateOf(true)
            }

            PlaceDetailScreenCore(
                appState = it,
                vm = vm,
                userScrollEnabled = userScroll,
                contentPadding = paddingValues.toComposePaddingValues(),
                onNavigateBack = onNavigateBack,
                openPlaceRawDataScreen = openPlaceRawDataScreen,
                openPlaceAlertsScreen = openPlaceAlertsScreen,
                openPlaceImprovementsScreen = openPlaceImprovementsScreen,
                openPlaceNameEditScreen = openPlaceNameEditScreen,
                openPlacePositionEditScreen = openPlacePositionEditScreen,
                mapContent = { state ->
                    Box(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        UIKitViewController(
                            modifier = Modifier.fillMaxSize(),
                            factory = { mapUIView(state) },
                            properties = UIKitInteropProperties(
                                interactionMode = UIKitInteropInteractionMode.NonCooperative,
                                isNativeAccessibilityEnabled = true
                            )
                        )
                    }
                }
            )
        }
    }

    fun PlaceAlertsSettingsScreenVC(
        vm: PlaceDetailViewModel,
        paddingValues: AppleScreenPaddingValues,
    ) = ComposeUIViewController {
        RootScreenIOS {
            PlaceAlertsSettingsScreenCore(
                appState = it,
                vm = vm,
                contentPadding = paddingValues.toComposePaddingValues()
            )
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    fun PlaceCreateScreenVC(
        vm: CreatePlaceViewModel,
        onNavigateBack: () -> Unit,
        onPickImage: () -> Unit,
        mapUIView: () -> UIViewController,
    ) = ComposeUIViewController(
        configure = {
            onFocusBehavior = OnFocusBehavior.DoNothing
        }
    ) {
        RootScreenIOS {
            CreatePlaceScreenCore(
                appState = it,
                vm = vm,
                onNavigateBack = onNavigateBack,
                onPickImage = onPickImage,
                mapContent = {
                    Box(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        UIKitViewController(
                            modifier = Modifier.fillMaxSize(),
                            factory = mapUIView,
                            properties = UIKitInteropProperties(
                                interactionMode = UIKitInteropInteractionMode.NonCooperative,
                                isNativeAccessibilityEnabled = true
                            )
                        )
                    }
                }
            )
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    fun PrivacyZoneDetailScreenVC(
        vm: PrivacyZoneDetailViewModel,
        paddingValues: AppleScreenPaddingValues,
        openPrivacyZoneRawDataScreen: () -> Unit,
        openPrivacyZoneNameEditScreen: () -> Unit,
        openPrivacyZonePositionEditScreen: () -> Unit,
        openPrivacyZoneSettingsEditScreen: () -> Unit,
        onNavigateBack: () -> Unit,
        mapUIView: (PrivacyZoneDetailScreenState) -> UIViewController,
    ) = ComposeUIViewController {
        RootScreenIOS {
            var userScroll by remember {
                mutableStateOf(true)
            }

            PrivacyZoneDetailScreenCore(
                appState = it,
                vm = vm,
                userScrollEnabled = userScroll,
                contentPadding = paddingValues.toComposePaddingValues(),
                onNavigateBack = onNavigateBack,
                openPrivacyZoneRawDataScreen = openPrivacyZoneRawDataScreen,
                openPrivacyZoneNameEditScreen = openPrivacyZoneNameEditScreen,
                openPrivacyZonePositionEditScreen = openPrivacyZonePositionEditScreen,
                openPrivacyZoneSettingsEditScreen = openPrivacyZoneSettingsEditScreen,
                mapContent = { state ->
                    Box(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        UIKitViewController(
                            modifier = Modifier.fillMaxSize(),
                            factory = { mapUIView(state) },
                            properties = UIKitInteropProperties(
                                interactionMode = UIKitInteropInteractionMode.NonCooperative,
                                isNativeAccessibilityEnabled = true
                            )
                        )
                    }
                }
            )
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    fun PrivacyZoneCreateScreenVC(
        vm: CreatePrivacyZoneViewModel,
        onNavigateBack: () -> Unit,
        onPickImage: () -> Unit,
        mapUIView: () -> UIViewController,
    ) = ComposeUIViewController(
        configure = {
            onFocusBehavior = OnFocusBehavior.DoNothing
        }
    ) {
        RootScreenIOS {
            CreatePrivacyZoneScreenCore(
                appState = it,
                vm = vm,
                onNavigateBack = onNavigateBack,
                onPickImage = onPickImage,
                mapContent = {
                    Box(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        UIKitViewController(
                            modifier = Modifier.fillMaxSize(),
                            factory = mapUIView,
                            properties = UIKitInteropProperties(
                                interactionMode = UIKitInteropInteractionMode.NonCooperative,
                                isNativeAccessibilityEnabled = true
                            )
                        )
                    }
                }
            )
        }
    }

    fun LocationHistoryDeleteScreenVC(
        vm: LocationHistoryDeleteViewModel,
        paddingValues: AppleScreenPaddingValues,
        onNavigateBack: () -> Unit,
    ) = ComposeUIViewController {
        RootScreenIOS {
            LocationHistoryDeleteScreenCore(
                appState = it,
                vm = vm,
                onNavigateBack = onNavigateBack,
            )
        }
    }

    fun FreePlanInfoScreenVC(
        vm: PlanInfoViewModel,
        paddingValues: AppleScreenPaddingValues,
        onContinue: () -> Unit,
    ) = ComposeUIViewController {
        RootScreenIOS {
            FreePlanInfoScreenCore(
                coreUiState = it,
                vm = vm,
                paddingValues = paddingValues.toComposePaddingValues(),
                onContinue = onContinue,
            )
        }
    }

    fun GroupJoinWelcomeScreenVC(
        vm: GroupJoinWelcomeViewModel,
        paddingValues: AppleScreenPaddingValues,
        openSharing: () -> Unit,
        openMap: () -> Unit,
    ) = ComposeUIViewController {
        RootScreenIOS {
            GroupJoinWelcomeScreenCore(
                coreUiState = it,
                vm = vm,
                paddingValues = paddingValues.toComposePaddingValues(),
                openSharing = openSharing,
                openMap = openMap,
            )
        }
    }
}
