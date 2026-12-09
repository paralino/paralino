package app.paralino.android.ui.groups

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import app.paralino.android.notification.rememberNotificationsPermissionHandler
import app.paralino.android.tracking.rememberLocationPermissionHandler
import app.paralino.android.ui.main.MainAppState
import app.paralino.android.ui.navigation.AppScreen
import app.paralino.core.resources.moko.*
import app.paralino.core.presentation.groups.detail.GroupDetailViewModel
import app.paralino.core.models.settings.RawPresentationDataType
import app.paralino.core.ui.components.DefaultEmptyState
import app.paralino.core.ui.components.DefaultToolbar
import app.paralino.core.ui.components.ToolbarButtons
import app.paralino.core.ui.groups.GroupDetailScreenCore
import dev.icerock.moko.resources.compose.stringResource
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun GroupDetailScreen(
    appState: MainAppState,
    groupId: String?,
    focusedMemberId: String? = null,
) {
    if (groupId.isNullOrBlank()) {
        DefaultEmptyState(content = stringResource(MR.strings.group_load_error))
    } else {
        GroupDetailScreen(appState = appState, groupId = groupId, focusedMemberId = focusedMemberId)
    }
}

@SuppressLint("UnusedMaterialScaffoldPaddingParameter")
@Composable
private fun GroupDetailScreen(
    appState: MainAppState,
    groupId: String,
    focusedMemberId: String?,
    vm: GroupDetailViewModel = koinViewModel { parametersOf(groupId, focusedMemberId) },
) {

    val locationPermissionHandler = rememberLocationPermissionHandler(
        appState = appState,
        messageDispatcher = vm.messageDispatcher,
        locationStatusProvider = vm.deviceApiProvider.locationStatusProvider
    )

    val notificationPermissionHandler = rememberNotificationsPermissionHandler(
        appState = appState,
        messageDispatcher = vm.messageDispatcher,
        notificationStatusProvider = vm.deviceApiProvider.notificationStatusProvider
    )

    Scaffold(
        modifier = Modifier.background(MaterialTheme.colors.background).safeDrawingPadding(),
        topBar = {
            DefaultToolbar(
                title = null,
                navigationIcon = { ToolbarButtons.Close { appState.navController.popBackStack() } }
            )
        }
    ) {
        GroupDetailScreenCore(
            appState = appState,
            vm = vm,
            groupId = groupId,
            contentPadding = remember { PaddingValues() },
            openMemberAdd = {
                appState.navController.navigate(
                    AppScreen.MainHome.GroupMemberAdd(groupId = groupId)
                )
            },
            openMap = {
                appState.navController.navigate(AppScreen.MainHome.MainMap(groupId), popUpTo = AppScreen.MainHome.MainMap::class, inclusive = true)
            },
            openPlaces = {
                appState.navController.navigate(
                    AppScreen.MainHome.PlacesList(groupId)
                )
            },
            openPlace = {
                appState.navController.navigate(
                    AppScreen.MainHome.PlaceDetail(groupId = it.groupOrSpaceId.id, placeId = it.itemId)
                )
            },
            openPrivacyZones = {
                appState.navController.navigate(
                    AppScreen.MainHome.PrivacyZonesList(groupId = groupId)
                )
            },
            openPrivacyZone = {
                appState.navController.navigate(
                    AppScreen.MainHome.PrivacyZoneDetail(groupId = it.groupOrSpaceId.id, zoneId = it.itemId)
                )
            },
            openGroupSettings = {
                appState.navController.navigate(
                    AppScreen.MainHome.GroupSettings(groupId)
                )
            },
            openMemberRawData = {
                appState.navController.navigate(
                    AppScreen.Common.RawDataScreen(
                        RawPresentationDataType.GroupMemberPresentation(it)
                    )
                )
            },
            openEditMemberProfile = { userId ->
                appState.navController.navigate(
                    AppScreen.MainHome.EditMemberProfile(groupId = groupId, userId = userId)
                )
            },
            openSharing = {
                appState.navController.navigate(
                    AppScreen.MainHome.SharingStart(groupId)
                )
            },
            openPaywall = {
                appState.navController.navigate(AppScreen.Common.BillingPaywall())
            },
            onNavigateBack = { appState.navController.popBackStack() },
            askNotificationPermission = { notificationPermissionHandler.askNotificationPermission() },
            askLocationService = { locationPermissionHandler.askLocationService() },
            askLocationPermission = { locationPermissionHandler.askLocationPermission() },
            askBackgroundLocationPermission = { locationPermissionHandler.askBackgroundLocationPermission() }
        )
    }
}