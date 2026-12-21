package app.paralino.android.di

import app.paralino.android.AppClass
import app.paralino.android.BuildConfig
import app.paralino.android.app_rating.AppRatingPresenter
import app.paralino.android.app_update.AppUpdateManager
import app.paralino.android.crpyto.CryptoFrameworkLibsodium
import app.paralino.android.data.PreCheckControl
import app.paralino.android.domain.ExportPersonalLocationHistoryUseCase
import app.paralino.android.domain.ImportPersonalLocationHistoryUseCase
import app.paralino.android.notification.GroupActivityNotificationPresenter
import app.paralino.android.notification.InfoMessagesNotificationPresenter
import app.paralino.android.notification.LocationNotificationHandler
import app.paralino.android.notification.NotificationSocketServiceLauncher
import app.paralino.android.notification.PlaceNotificationPresenter
import app.paralino.android.notification.PushServiceNotificationHandler
import app.paralino.android.presentation.settings.generic.NotificationSocketSettingsViewModel
import app.paralino.android.provider.BillingProviderAndroid
import app.paralino.android.provider.ConnectionStatusProvider
import app.paralino.android.provider.CrashReportingLogr
import app.paralino.android.provider.DeviceApiProvider
import app.paralino.android.provider.IUnifiedPushManager
import app.paralino.android.provider.LocationStatusProvider
import app.paralino.android.provider.NotificationStatusProvider
import app.paralino.android.provider.OneTimeLocationProvider
import app.paralino.android.provider.PushProviderManager
import app.paralino.android.provider.UnifiedPushManager
import app.paralino.android.provider.ValueFormatter
import app.paralino.android.remote.appwrite.AppWriteRemoteModule
import app.paralino.android.remote.appwrite.DocumentsApi
import app.paralino.android.remote.appwrite.FunctionsApi
import app.paralino.android.remote.appwrite.RealtimeApi
import app.paralino.android.remote.appwrite.StorageApi
import app.paralino.android.remote.appwrite.UserApi
import app.paralino.android.tracking.LocationInitHandler
import app.paralino.android.tracking.LocationServiceLauncher
import app.paralino.android.tracking.geofence.GeofenceManager
import app.paralino.core.app_rating.IAppRatingPresenter
import app.paralino.core.app_update.IAppUpdateManager
import app.paralino.core.crypto.ICryptoServiceProvider
import app.paralino.core.db.AppPrefsProvider
import app.paralino.core.db.LogsDatabaseHelper
import app.paralino.core.db.MainDatabaseHelper
import app.paralino.core.db.SqlDriverFactory
import app.paralino.core.db.logs.AppLogsDatabase
import app.paralino.core.db.main.AppMainDatabase
import app.paralino.core.domain.crypto.group.IMemberCryptoKeyRotation
import app.paralino.core.domain.crypto.group.IMemberDeviceKeyRotation
import app.paralino.core.domain.crypto.group.MemberCryptoKeyRotation
import app.paralino.core.domain.crypto.group.MemberDeviceKeyRotation
import app.paralino.core.domain.crypto.user.IPersonalDeviceCryptoKeyRotation
import app.paralino.core.domain.crypto.user.PersonalDeviceCryptoKeyRotation
import app.paralino.core.domain.location.BatteryAlertUploadEngine
import app.paralino.core.domain.location.IBatteryAlertUploadEngine
import app.paralino.core.domain.location.ILocationRequestAutoUpgradeUseCase
import app.paralino.core.domain.location.IReRegisterDeviceUseCase
import app.paralino.core.domain.location.LocationRequestAutoUpgradeUseCase
import app.paralino.core.domain.location.ReRegisterDeviceUseCase
import app.paralino.core.domain.location.history.ILocationHistoryUploadEngine
import app.paralino.core.domain.location.history.LocationHistoryUploadEngine
import app.paralino.core.domain.notifications.IGroupActivityNotificationPresenter
import app.paralino.core.domain.notifications.IInfoMessagesNotificationPresenter
import app.paralino.core.domain.notifications.IPlaceActivityNotificationPresenter
import app.paralino.core.models.ApiServerConfig
import app.paralino.core.models.AppBuildConfig
import app.paralino.core.models.AppFlavor
import app.paralino.core.models.AppHost
import app.paralino.core.models.base.BackendResourceIDs
import app.paralino.core.models.base.asGroupOrSpaceId
import app.paralino.core.models.settings.RawPresentationDataType
import app.paralino.core.presentation.billing.BillingScreenSourceType
import app.paralino.core.presentation.groups.add_member.MemberInviteViewModel
import app.paralino.core.presentation.groups.detail.GroupDetailViewModel
import app.paralino.core.presentation.groups.edit.CreateGroupViewModel
import app.paralino.core.presentation.imagepicker.ImagePickerRequest
import app.paralino.core.presentation.imagepicker.ImagePickerViewModel
import app.paralino.core.presentation.groups.settings.BatteryNotificationsViewModel
import app.paralino.core.presentation.groups.member_profile.EditMemberProfileViewModel
import app.paralino.core.presentation.groups.settings.GroupSettingsViewModel
import app.paralino.core.presentation.history.LocationHistoryDeleteViewModel
import app.paralino.core.presentation.login.LoggedOutViewModel
import app.paralino.core.presentation.login.LoginScreenUiType
import app.paralino.core.presentation.login.LoginViewModel
import app.paralino.core.presentation.login.emailverify.VerifyEmailViewModel
import app.paralino.core.presentation.login.password_confirmation.PasswordConfirmationViewModel
import app.paralino.core.presentation.login.passwordreset.ResetPasswordViewModel
import app.paralino.core.presentation.login.recover.RecoverKeysViewModel
import app.paralino.core.presentation.main.MainViewModel
import app.paralino.core.presentation.map.MapHomeViewModel
import app.paralino.core.presentation.onboarding.AccountOnboardingViewModel
import app.paralino.core.presentation.onboarding.GroupJoinWelcomeViewModel
import app.paralino.core.presentation.onboarding.WelcomeOnboardingViewModel
import app.paralino.core.presentation.paralinoid.PersonalCodeViewModel
import app.paralino.core.presentation.personal_space.PersonalSpaceViewModel
import app.paralino.core.presentation.personal_space.settings.PersonalSpaceSettingsViewModel
import app.paralino.core.presentation.places.create.CreatePlaceScreenStep
import app.paralino.core.presentation.places.create.CreatePlaceViewModel
import app.paralino.core.presentation.places.detail.PlaceDetailViewModel
import app.paralino.core.presentation.places.detail.FalseLocationsViewModel
import app.paralino.core.presentation.places.detail.PlaceImprovementsViewModel
import app.paralino.core.presentation.places.detail.WifiNetworksViewModel
import app.paralino.core.presentation.places.detail.PlaceSensitivityViewModel
import app.paralino.core.presentation.places.list.PlacesViewModel
import app.paralino.core.presentation.privacyzones.create.CreatePrivacyZoneScreenStep
import app.paralino.core.presentation.privacyzones.create.CreatePrivacyZoneViewModel
import app.paralino.core.presentation.privacyzones.detail.PrivacyZoneDetailViewModel
import app.paralino.core.presentation.privacyzones.list.PrivacyZonesViewModel
import app.paralino.core.presentation.rawdata.RawDataPresentationViewModel
import app.paralino.core.presentation.settings.SettingsViewModel
import app.paralino.core.presentation.settings.appstatus.AppStatusDebugViewModel
import app.paralino.core.presentation.settings.status.AppStatusViewModel
import app.paralino.core.presentation.settings.billing.PaywallViewModel
import app.paralino.core.presentation.settings.billing.PlanInfoViewModel
import app.paralino.core.presentation.settings.billing.SubscriptionViewModel
import app.paralino.core.presentation.settings.billing.licence.LicenceCodeViewModel
import app.paralino.core.presentation.settings.blocklist.BlocklistViewModel
import app.paralino.core.presentation.settings.userdevices.UserDevicesViewModel
import app.paralino.core.presentation.settings.convertaccount.ConvertAccountViewModel
import app.paralino.core.presentation.settings.editprofile.EditProfileViewModel
import app.paralino.core.presentation.settings.emailchange.ChangeEmailViewModel
import app.paralino.core.presentation.settings.general.GeneralInfoViewModel
import app.paralino.core.presentation.settings.generic.AppSettingsViewModel
import app.paralino.core.presentation.settings.generic.AppThemeViewModel
import app.paralino.core.presentation.settings.generic.MeasurementSystemViewModel
import app.paralino.core.presentation.settings.generic.NotificationsGroupingViewModel
import app.paralino.core.presentation.settings.generic.PersonalSpaceFeatureSettingsViewModel
import app.paralino.core.presentation.settings.generic.PlaceSearchSettingsViewModel
import app.paralino.core.presentation.settings.generic.maps.MapInteractionsViewModel
import app.paralino.core.presentation.settings.generic.maps.MapsProviderViewModel
import app.paralino.core.presentation.settings.location.LocationSettingsViewModel
import app.paralino.core.presentation.settings.passwordchange.ChangePasswordViewModel
import app.paralino.core.presentation.share.SharingStartPresentationType
import app.paralino.core.presentation.share.SharingStartViewModel
import app.paralino.core.provider.IBillingProvider
import app.paralino.core.provider.IConnectionStatusProvider
import app.paralino.core.provider.ICoroutineScopeProvider
import app.paralino.core.provider.ICrashReportingLogr
import app.paralino.core.provider.IDeviceApiProvider
import app.paralino.core.provider.ILocationStatusProvider
import app.paralino.core.provider.INotificationStatusProvider
import app.paralino.core.provider.IOneTimeLocationProvider
import app.paralino.core.provider.IPlatformUrlHandler
import app.paralino.core.provider.IValueFormatter
import app.paralino.core.provider.PlatformUrlHandler
import app.paralino.core.repo.api.IDocumentsApi
import app.paralino.core.repo.api.IFunctionsApi
import app.paralino.core.repo.api.IRealtimeApi
import app.paralino.core.repo.api.IStorageApi
import app.paralino.core.repo.api.IUserApi
import app.paralino.core.repo.location.IGeofenceManager
import app.paralino.core.repo.places.IPlacesActivityProcessor
import app.paralino.core.repo.places.PlacesActivityProcessor
import app.paralino.core.repo.user.IExportPersonalLocationHistoryUseCase
import app.paralino.core.repo.user.IImportPersonalLocationHistoryUseCase
import app.paralino.core.repo.user.IPushProviderManager
import org.koin.android.ext.koin.androidApplication
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.bind
import org.koin.dsl.module

object KoinSetup {

    val modules get() = listOf(coreDependencyModule, appSpecificModule)

    private val coreDependencyModule = module {
        single {
            val driverFactory = SqlDriverFactory(androidContext())
            MainDatabaseHelper { AppMainDatabase.create(driverFactory) }
        }
        single { LogsDatabaseHelper(AppLogsDatabase.create(SqlDriverFactory(androidContext()))) }

        single { CryptoFrameworkLibsodium() } bind ICryptoServiceProvider::class

        single<ICoroutineScopeProvider> { androidApplication() as AppClass }

        single<AppPrefsProvider>(createdAtStart = true) { AppPrefsProvider(androidContext()) }
        single<IConnectionStatusProvider>(createdAtStart = true) { ConnectionStatusProvider(androidContext(), get()) }
        single<ILocationStatusProvider>(createdAtStart = true) { LocationStatusProvider(androidContext()) }
        single<INotificationStatusProvider>(createdAtStart = true) { NotificationStatusProvider(androidContext()) }
        single(createdAtStart = true) { DeviceApiProvider(androidApplication() as AppClass, get(), get(), get(), get()) } bind IDeviceApiProvider::class

        single<ICrashReportingLogr> { CrashReportingLogr(androidContext(), get(), get()) }
        single<IPushProviderManager> { PushProviderManager(androidApplication() as AppClass, get(), get()) }
        single<IUnifiedPushManager> { UnifiedPushManager(androidApplication() as AppClass, get()) }
        single<IValueFormatter> { ValueFormatter(get()) }
        single { OneTimeLocationProvider(get(), get(), get()) } bind IOneTimeLocationProvider::class
        single { PlatformUrlHandler(androidContext()) } bind IPlatformUrlHandler::class

        single { GeofenceManager(androidApplication()) } bind IGeofenceManager::class
        factory { PlaceNotificationPresenter(androidContext(), get()) } bind IPlaceActivityNotificationPresenter::class
        factory { GroupActivityNotificationPresenter(androidContext(), get()) } bind IGroupActivityNotificationPresenter::class
        factory { InfoMessagesNotificationPresenter(androidContext(), get()) } bind IInfoMessagesNotificationPresenter::class

        single<IUserApi> { UserApi(get()) }
        single<IDocumentsApi> { DocumentsApi(get()) }
        single<IFunctionsApi> { FunctionsApi(get(), get()) }
        single<IStorageApi> { StorageApi(get()) }
        single<IRealtimeApi> { RealtimeApi(get()) }

        single<IBillingProvider> { BillingProviderAndroid(androidApplication() as AppClass, get(), get(), get()) }

        single { AppUpdateManager(androidApplication(), get()) } bind IAppUpdateManager::class
        single { AppRatingPresenter(androidApplication(), get()) } bind IAppRatingPresenter::class

        single { ExportPersonalLocationHistoryUseCase(androidApplication() as AppClass, get(), get(), get()) } bind IExportPersonalLocationHistoryUseCase::class
        single { ImportPersonalLocationHistoryUseCase(androidApplication() as AppClass, get(), get(), get(), get()) } bind IImportPersonalLocationHistoryUseCase::class
    }

    private val appSpecificModule = module {
        single { PreCheckControl() }
        single { LocationServiceLauncher(androidApplication(), get(), get(), get(), get()) }
        single { NotificationSocketServiceLauncher(androidApplication(), get(), get(), get(), get(), get()) }
        single { LocationInitHandler(androidContext(), get(), get(), get()) }
        factory { LocationNotificationHandler(androidContext()) }
        factory { PushServiceNotificationHandler(androidContext()) }

        single { MemberCryptoKeyRotation(get(), get(), get(), get(), get(), get(), get()) } bind IMemberCryptoKeyRotation::class
        single { MemberDeviceKeyRotation(get(), get(), get(), get(), get(), get(), get(), get()) } bind IMemberDeviceKeyRotation::class
        single { PersonalDeviceCryptoKeyRotation(get(), get(), get(), get(), get(), get(), get(), get()) } bind IPersonalDeviceCryptoKeyRotation::class
        single { ReRegisterDeviceUseCase(get(), get()) } bind IReRegisterDeviceUseCase::class
        single { LocationRequestAutoUpgradeUseCase(get(), get(), get(), get(), get()) } bind ILocationRequestAutoUpgradeUseCase::class
        single { PlacesActivityProcessor(get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) } bind IPlacesActivityProcessor::class
        single { LocationHistoryUploadEngine(get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) } bind ILocationHistoryUploadEngine::class
        single { BatteryAlertUploadEngine(get(), get(), get(), get(), get()) } bind IBatteryAlertUploadEngine::class

        single {
            val appFlavor = when (BuildConfig.FLAVOR) {
                "direct" -> AppFlavor.ANDROID_DIRECT
                "playStore" -> AppFlavor.ANDROID_GOOGLE
                else -> throw IllegalArgumentException("Wrong app flavor")
            }
            AppBuildConfig(
                prodServerConfig = BackendResourceIDs.productionServerConfig,
                devServerConfig = ApiServerConfig(
                    serverUrl = BuildConfig.devServerUrl,
                    projectId = BuildConfig.devServerKey,
                    publicServerUrl = BuildConfig.devPublicServerUrl,
                ),
                billingRCApiKey = BuildConfig.revenueCatApiKey,
                iOSTeamId = "",
                iOSAppGroup = "",
                appPackageName = BuildConfig.APPLICATION_ID,
                appHost = AppHost.MAIN_APP,
                isDevMode = BuildConfig.internalTesting,
                hasPreviewFeatures = BuildConfig.internalTesting,
                logToConsole = BuildConfig.forceLogToSystem,
                logErrorsToRemote = true,
                hasGoogleMaps = appFlavor == AppFlavor.ANDROID_GOOGLE,
                hasNotificationSocketService = appFlavor == AppFlavor.ANDROID_DIRECT,
                appFlavor = appFlavor
            )
        }
        single {
            AppWriteRemoteModule(
                app = androidApplication(),
                appConfig = get(),
                sessionMonitor = get(),
                networkQualityMonitor = get()
            )
        }

        viewModel { AccountOnboardingViewModel(get(), get(), get(), get(), get(), get(), get(), get()) }
        viewModel { MapHomeViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }
        viewModel { SettingsViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }
        viewModel { (startScreenType: LoginScreenUiType) -> LoginViewModel(get(), get(), get(), get(), startScreenType, get(), get()) }
        viewModel { (groupID: String?) -> CreateGroupViewModel(groupID, get(), get(), get(), get(), get(), get()) }
        viewModel { (groupId: String?, presentationType: SharingStartPresentationType) ->
            SharingStartViewModel(initialGroupId = groupId?.asGroupOrSpaceId(), presentationType, get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get())
        }
        viewModel { LoggedOutViewModel(get(), get()) }
        viewModel { PersonalCodeViewModel(get(), get(), get(), get()) }
        viewModel { (groupId: String?, code: String?, isOnboarding: Boolean) ->
            MemberInviteViewModel(
                groupId = groupId,
                code = code,
                isOnboarding = isOnboarding,
                codeRepo = get(),
                groupRepo = get(),
                groupMemberAdd = get(),
                userRepo = get(),
                premiumStatusManager = get()
            )
        }
        viewModel { (groupID: String, focusedMemberId: String?) -> GroupDetailViewModel(groupID, focusedMemberId, get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }
        viewModel { (groupID: String) -> GroupSettingsViewModel(groupID, get(), get(), get(), get(), get(), get(), get(), get()) }
        viewModel { (groupID: String, userId: String) -> EditMemberProfileViewModel(groupId = groupID, memberUserId = userId, get(), get(), get(), get(), get()) }
        viewModel { MainViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }
        viewModel { VerifyEmailViewModel(get(), get(), get(), get(), get()) }
        viewModel { ChangeEmailViewModel(get(), get(), get()) }
        viewModel { ChangePasswordViewModel(get(), get(), get(), get()) }
        viewModel { ConvertAccountViewModel(get(), get(), get()) }
        viewModel { EditProfileViewModel(get(), get(), get(), get(), get(), get()) }
        viewModel { (request: ImagePickerRequest) -> ImagePickerViewModel(request, get()) }
        viewModel { RecoverKeysViewModel(get(), get(), get(), get()) }
        viewModel { PasswordConfirmationViewModel(get(), get(), get()) }
        viewModel { (userId: String, secret: String) -> ResetPasswordViewModel(userId = userId, secret = secret, get()) }
        viewModel { (groupID: String, isOnboarding: Boolean) -> PlacesViewModel(groupID, isOnboarding, get(), get(), get(), get(), get(), get(), get(), get()) }
        viewModel { (groupID: String, placeId: String) -> PlaceDetailViewModel(groupID, placeId, get(), get(), get(), get(), get(), get(), get()) }
        viewModel { (groupID: String, isOnboarding: Boolean) -> PrivacyZonesViewModel(groupID, isOnboarding, get(), get(), get(), get(), get()) }
        viewModel { (groupID: String, zoneId: String) -> PrivacyZoneDetailViewModel(groupID, zoneId, get(), get(), get(), get(), get(), get()) }
        viewModel { (groupID: String, placeId: String?, editStep: CreatePlaceScreenStep?, lat: Double?, lng: Double?) -> CreatePlaceViewModel(groupId = groupID, placeId = placeId, editStep = editStep, lat = lat, lng = lng, get(), get(), get(), get(), get(), get(), get(), get()) }
        viewModel { (groupID: String, zoneId: String?, editStep: CreatePrivacyZoneScreenStep?, lat: Double?, lng: Double?) -> CreatePrivacyZoneViewModel(groupId = groupID, zoneId = zoneId, editStep = editStep, lat = lat, lng = lng, get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }
        viewModel { (rawDataType: RawPresentationDataType) -> RawDataPresentationViewModel(rawDataType, get(), get()) }
        viewModel { BlocklistViewModel(get()) }
        viewModel { UserDevicesViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get(), get(),) }
        viewModel { AppStatusDebugViewModel(get(), get()) }
        viewModel { AppStatusViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }
        viewModel { SubscriptionViewModel(get(), get(), get(), get(), get(), get()) }
        viewModel { (type: BillingScreenSourceType) -> PaywallViewModel(type, get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }
        viewModel { LicenceCodeViewModel(get(), get()) }
        viewModel { PlanInfoViewModel(get(), get()) }
        viewModel { GeneralInfoViewModel(get(), get(), get()) }
        viewModel { LocationSettingsViewModel(get(), get(), get(), get(), get(), get(), get()) }
        viewModel { WelcomeOnboardingViewModel(get(), get()) }
        viewModel { (groupID: String) -> GroupJoinWelcomeViewModel(groupID, get(), get(), get(), get(), get(), get()) }
        viewModel { (groupID: String) -> BatteryNotificationsViewModel(groupID, get(), get(), get(), get(), get()) }
        viewModel { AppThemeViewModel(get()) }
        viewModel { MeasurementSystemViewModel(get(), get()) }
        viewModel { NotificationsGroupingViewModel(get()) }
        viewModel { MapInteractionsViewModel(get()) }
        viewModel { PlaceSearchSettingsViewModel(get(), get()) }
        viewModel { PersonalSpaceFeatureSettingsViewModel(get()) }
        viewModel { NotificationSocketSettingsViewModel(get(), get(), get(), get(), get(), get(), get()) }
        viewModel { MapsProviderViewModel(get(), get(), get(), get(), get(), get()) }
        viewModel { (groupId: String) -> LocationHistoryDeleteViewModel(groupId = groupId.asGroupOrSpaceId(), get(), get(), get(), get(), get(), get()) }
        viewModel { PersonalSpaceViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }
        viewModel { PersonalSpaceSettingsViewModel(get(), get()) }
        viewModel { (groupId: String, placeId: String) -> PlaceSensitivityViewModel(groupId = groupId, placeId = placeId, get(), get(), get(), get()) }
        viewModel { (groupId: String, placeId: String) -> PlaceImprovementsViewModel(groupId = groupId, placeId = placeId, get(), get(), get()) }
        viewModel { (groupId: String, placeId: String) -> FalseLocationsViewModel(groupId = groupId, placeId = placeId, get(), get(), get(), get(), get()) }
        viewModel { (placeId: String?) -> WifiNetworksViewModel(placeId = placeId, get(), get(), get(), get()) }
        viewModel { AppSettingsViewModel(get(), get()) }
    }
}