package app.paralino.core.ui.onboarding.account

import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.paralino.core.models.base.ImageModel
import app.paralino.core.models.base.asGroupOrSpaceId
import app.paralino.core.presentation.map.MapMarkerStyle
import app.paralino.core.presentation.map.MapPinData
import app.paralino.core.presentation.map.MapPinType
import app.paralino.core.resources.CoreAppIcons
import app.paralino.core.resources.CoreAppIcons.asPainterResource
import app.paralino.core.resources.moko.MR
import app.paralino.core.resources.moko.onboarding_step_profileImagesIntro_encryption_info
import app.paralino.core.ui.components.ImageModelImage
import app.paralino.core.ui.components.MapMarkerContent
import app.paralino.core.ui.components.NoticeInfoChip
import app.paralino.core.utils.Emojis
import dev.icerock.moko.resources.compose.stringResource
import org.jetbrains.compose.resources.DrawableResource

@Composable
fun AccountOnboardingProfileImages(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(bottom = 20.dp, top = 12.dp)
            .dropShadow(
                shape = RoundedCornerShape(20.dp),
                shadow = Shadow(
                    radius = 12.dp,
                    color = MaterialTheme.colors.onBackground.copy(alpha = 0.2f),
                )
            )
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colors.background)
            .padding(6.dp)
            .clip(RoundedCornerShape(14.dp))
    ) {
        Image(
            painter = if (isSystemInDarkTheme()) {
                CoreAppIcons.MapMockupDark.asPainterResource()
            } else {
                CoreAppIcons.MapMockupLight.asPainterResource()
            },
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )

        BoxWithConstraints(modifier = Modifier.matchParentSize()) {
            FlippingPin(
                modifier = Modifier.pinOffset(x = maxWidth * 0.25f, y = maxHeight * 0.35f),
                emoji = Emojis.cat,
                photo = CoreAppIcons.DemoImageCat,
                delayMillis = 0
            )
            FlippingPin(
                modifier = Modifier.pinOffset(x = maxWidth * 0.55f, y = maxHeight * 0.6f),
                emoji = Emojis.robot,
                photo = CoreAppIcons.DemoImagePerson,
                delayMillis = 700
            )
            FlippingPin(
                modifier = Modifier.pinOffset(x = maxWidth * 0.78f, y = maxHeight * 0.3f),
                emoji = Emojis.cow,
                photo = CoreAppIcons.DemoImageCow,
                delayMillis = 1400
            )
        }

        NoticeInfoChip(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .wrapContentHeight(unbounded = true)
                .padding(6.dp),
            backgroundColor = MaterialTheme.colors.surface,
            text = stringResource(MR.strings.onboarding_step_profileImagesIntro_encryption_info)
        )
    }
}

private val pinSize = 80.dp

// x, y is the tip of the pin
private fun Modifier.pinOffset(x: Dp, y: Dp) = offset(x = x - pinSize / 2, y = y - pinSize)

@Composable
private fun FlippingPin(
    modifier: Modifier = Modifier,
    emoji: String,
    photo: DrawableResource,
    delayMillis: Int
) {
    val photoAlpha by rememberInfiniteTransition(label = "pinFlip").animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 4000
                0f at 1500
                1f at 1900
                1f at 3600
            },
            initialStartOffset = StartOffset(delayMillis)
        ),
        label = "pinFlipAlpha"
    )

    val state = remember(emoji) {
        MapPinData(
            groupOrSpaceId = "".asGroupOrSpaceId(),
            markerId = emoji,
            pinType = MapPinType.MEMBER,
            markerStyle = MapMarkerStyle.PIN,
            focused = false,
            active = true,
            obsolete = false,
            hidden = false,
            title = "",
            image = ImageModel.emoji(emoji),
            lat = 0.0,
            lng = 0.0,
            accuracy = 10f,
            isApproximate = false,
            shouldShowApproximateCircle = false
        )
    }

    MapMarkerContent(
        modifier = modifier,
        state = state,
        imageContent = {
            Box(modifier = Modifier.fillMaxSize()) {
                ImageModelImage(
                    modifier = Modifier.fillMaxSize(),
                    imageModel = ImageModel.emoji(emoji),
                    clipShape = CircleShape,
                    useBackgroundForEmoji = false
                )
                Image(
                    painter = photo.asPainterResource(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = photoAlpha }
                        .clip(CircleShape)
                )
            }
        }
    )
}
