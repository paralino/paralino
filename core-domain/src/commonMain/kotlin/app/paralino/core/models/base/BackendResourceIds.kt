package app.paralino.core.models.base

import app.paralino.core.models.ApiServerConfig

enum class BackendDatabaseType(val id: String) {
    DATA(id = BackendResourceIDs.databaseDataID),
    KEYS(id = BackendResourceIDs.databaseKeysID),
    PRODUCT(id = BackendResourceIDs.databaseProductID)
}

object BackendResourceIDs {

    val productionServerConfig = ApiServerConfig(
        serverUrl = "https://api.paralino.app",
        projectId = "paralino-app",
        publicServerUrl = "https://papi.paralino.app"
    )

    const val passwordResetUrl = "https://paralino.app/recover"
    const val emailConfirmationUrl = "https://paralino.app/verify"

    const val homeUrl = "https://paralino.com"
    const val downloadUrl = "https://paralino.app/download"
    const val downloadLandingPageUrl = "https://paralino.com/download"
    const val sourceCodeUrl = "https://github.com/paralino"
    const val helpSupportUrl = "https://paralino.com/help/"
    const val privacyPolicyUrl = "https://paralino.com/privacy"
    const val termsOfUseUrl = "https://paralino.com/terms"

    const val storeUrlGooglePlay = "https://play.google.com/store/apps/details?id=app.paralino.android"
    const val storeUrlFdroid = "https://f-droid.org/packages/app.paralino.android"
    const val storeUriAndroidMarketClient = "market://details?id=app.paralino.android"
    const val storeUrlDeeplinkAppleAppStore = "https://apps.apple.com/app/id6736908747"
    const val storeUrlDeeplinkAppleAppStoreReview = "https://apps.apple.com/app/id6736908747?action=write-review"
    const val subscriptionUrlGooglePlay = "https://play.google.com/store/account/subscriptions"
    const val subscriptionUrlAppleAppStore = "https://apps.apple.com/account/subscriptions"

    const val supportEmail = "contact@paralino.com"
    const val feedbackPortalHome = "https://portal.paralino.com/"
    const val feedbackPortalChangelog = "https://portal.paralino.com/changelog"

    const val glitchTipDsnAndroid = "https://41075ff9b6a14ce0b4662c5803b76dec@errr.paralino.app/2"
    const val glitchTipDsnIOS = "https://e2fd6e22b1284539a0eb0b04954333e6@errr.paralino.app/1"

    const val uniqueIdPlaceholder = "unique()"

    const val databaseKeysID = "data_keys"
    const val databaseDataID = "data_main"
    const val databaseProductID = "product"

    const val collectionGroupsID: String = "groups"
    const val collectionGroupMembersID: String = "group_members"
    const val collectionGroupSettingsID: String = "group_settings"
    const val collectionMemberLocationsID: String = "locations"
    const val collectionPersonalLocationsID = "personal_locations"
    const val collectionPersonalCodeID: String = "personal_ids"
    const val collectionLocationFocusID: String = "location_focus"
    const val collectionPlacesID: String = "places"
    const val collectionPlacesSettingsID: String = "places_settings"
    const val collectionPrivacyZonesID: String = "privacy_zones"

    const val collectionGroupKeysID: String = "group_keys"
    const val collectionGroupMembersKeysID: String = "group_member_keys"
    const val collectionGroupDeviceKeysID: String = "group_device_keys"
    const val collectionPersonalIdKeysID: String = "personal_id_keys"
    const val collectionPersonalGroupKeysID: String = "personal_group_keys"
    const val collectionUserKeysID: String = "user_keys"
    const val collectionUserDevicesID: String = "devices"
    const val collectionPushNotificationID: String = "push_notifications"
    const val collectionUserSettingsID: String = "user_settings"
    const val collectionUserPlansID: String = "plans"
    const val collectionBlockedID: String = "blocked"
    const val collectionContactsID: String = "contacts"
}