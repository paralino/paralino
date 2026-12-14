package app.paralino.core.ui.groups.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.paralino.core.models.base.ImageModel
import app.paralino.core.models.location.MemberDeviceOnlineStatusType
import app.paralino.core.models.location.MemberDeviceStatusType
import app.paralino.core.presentation.common.GroupMemberItemEvent
import app.paralino.core.presentation.common.GroupMemberItemLocationState
import app.paralino.core.presentation.common.GroupMemberItemState
import app.paralino.core.presentation.common.GroupMemberRole
import app.paralino.core.presentation.common.GroupMemberState
import app.paralino.core.presentation.common.MemberLocationVisibilityType
import app.paralino.core.provider.NetworkSignalStrength
import app.paralino.core.provider.NetworkType
import app.paralino.core.utils.Emojis
import app.paralino.core.utils.extensions.conditional

@Composable
fun GroupMember(
    state: GroupMemberItemState,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colors.surface,
    shape: CornerBasedShape = RoundedCornerShape(12.dp),
    shadow: Dp? = null,
    forceFullExpandAction: Boolean = false,
    forceDevicesExpandAction: Boolean = false,
    collapseOnActionClick: Boolean = true,
    canShowOldLocation: Boolean = false,
    enlargeImageOnClick: Boolean = false,
    onEvent: (GroupMemberItemEvent) -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onEvent(GroupMemberItemEvent.onItemClick(state)) }
            .conditional(shadow != null) {
                dropShadow(
                    shape = shape,
                    shadow = Shadow(
                        radius = shadow ?: 0.dp,
                        color = MaterialTheme.colors.onBackground.copy(alpha = 0.2f),
                    )
                )
            }
            .clip(shape)
            .background(backgroundColor)
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
    ) {
        GroupMemberWithLocations(
            state = state,
            forceFullExpandAction = forceFullExpandAction,
            forceDevicesExpandAction = forceDevicesExpandAction,
            collapseOnActionClick = collapseOnActionClick,
            canShowOldLocation = canShowOldLocation,
            enlargeImageOnClick = enlargeImageOnClick,
            onEvent = onEvent
        )
//        when (state) {
//            is GroupMemberItemStateWithOneLocation -> {
//                GroupMemberWithLocations(
//                    state = GroupMemberItemStateWithLocations(
//                        memberState = state.memberState,
//                        locations = listOfNotNull(state.location),
//                        actions = state.actions,
//                        allowShowingDevices = false,
//                        lastLocationPing = state.lastLocationPing,
//                        lastStatusPing = state.lastStatusPing
//                    ),
//                    canShowOldLocation = canShowOldLocation,
//                    forceExpandAction = forceExpandAction,
//                    collapseOnActionClick = collapseOnActionClick,
//                    onEvent = onEvent
//                )
//            }
//
//            is GroupMemberItemStateWithLocations -> {
//                GroupMemberWithLocations(
//                    state = state,
//                    forceExpandAction = forceExpandAction,
//                    collapseOnActionClick = collapseOnActionClick,
//                    canShowOldLocation = canShowOldLocation,
//                    onEvent = onEvent
//                )
//            }
//        }
    }
}

val dummyMemberState = GroupMemberState(
    groupId = "",
    memberId = "",
    userId = "",
    name = "Peter",
    image = ImageModel.emoji(Emojis.robot),
    paralinoId = null,
    isCurrentUser = true,
    isVerified = true,
    canHaveExpandButton = false,
    role = GroupMemberRole.MEMBER,
    original = null
)

val dummyLocations = listOf(
    GroupMemberItemLocationState(
        locationId = "",
        deviceId = "",
        name = "Device 1",
        image = ImageModel.emoji(Emojis.lock),
        lat = null,
        lng = null,
        actualBatteryLevel = 20,
        adjustedBatteryLevel = 20,
        isBatteryCharging = false,
        speed = "35 km/h",
        elevation = "250m",
        lastLocationPing = "16:30",
        lastStatusPing = "16:30",
        accuracyMeters = 400f,
        deviceStatus = MemberDeviceStatusType.ACTIVE,
        canEdit = true,
        currentDevice = true,
        isApproximate = false,
        isInPrivacyZone = false,
        privacyZoneMessage = null,
        onlineStatus = MemberDeviceOnlineStatusType.ONLINE,
        networkType = NetworkType.G2,
        signalStrength = NetworkSignalStrength.GOOD,
        visibility = MemberLocationVisibilityType.VISIBLE_ALWAYS,
        distanceFromMeText = null,
        atPlace = "Home",
        isLikelyInaccurate = false
    ),
    GroupMemberItemLocationState(
        locationId = "",
        deviceId = "",
        name = "Primary",
        image = ImageModel.emoji(Emojis.lock),
        lat = null,
        lng = null,
        actualBatteryLevel = 34,
        adjustedBatteryLevel = 30,
        isBatteryCharging = false,
        speed = "35 km/h",
        elevation = "250m",
        lastLocationPing = null,
        lastStatusPing = "16:30",
        accuracyMeters = 20f,
        deviceStatus = MemberDeviceStatusType.ACTIVE,
        canEdit = true,
        currentDevice = true,
        isApproximate = false,
        isInPrivacyZone = false,
        privacyZoneMessage = null,
        onlineStatus = MemberDeviceOnlineStatusType.ONLINE,
        networkType = NetworkType.G3,
        signalStrength = NetworkSignalStrength.GOOD,
        visibility = MemberLocationVisibilityType.VISIBLE_ONCE,
        distanceFromMeText = "230m away",
        atPlace = "Home",
        isLikelyInaccurate = false
    ),
    GroupMemberItemLocationState(
        locationId = "",
        deviceId = "",
        name = "Device 3",
        image = ImageModel.emoji(Emojis.lock),
        lat = null,
        lng = null,
        actualBatteryLevel = 62,
        adjustedBatteryLevel = 62,
        isBatteryCharging = true,
        speed = "35 km/h",
        elevation = "250m",
        lastLocationPing = "16:30",
        lastStatusPing = "16:30",
        accuracyMeters = null,
        deviceStatus = MemberDeviceStatusType.NOT_SHARING,
        canEdit = false,
        currentDevice = false,
        isApproximate = false,
        isInPrivacyZone = false,
        privacyZoneMessage = null,
        onlineStatus = MemberDeviceOnlineStatusType.BUSY,
        networkType = NetworkType.WIFI,
        signalStrength = NetworkSignalStrength.GOOD,
        visibility = MemberLocationVisibilityType.HIDDEN,
        distanceFromMeText = null,
        atPlace = null,
        isLikelyInaccurate = false
    )
)