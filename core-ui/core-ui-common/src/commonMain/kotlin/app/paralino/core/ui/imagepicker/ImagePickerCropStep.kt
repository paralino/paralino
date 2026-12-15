package app.paralino.core.ui.imagepicker

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import app.paralino.core.presentation.imagepicker.ImageCropConfig
import app.paralino.core.resources.CoreAppIcons
import app.paralino.core.resources.CoreAppIcons.asPainterResource
import app.paralino.core.resources.moko.MR
import app.paralino.core.resources.moko.button_confirm
import app.paralino.core.resources.moko.image_picker_crop_hint
import app.paralino.core.ui.components.ActionScaffold
import app.paralino.core.ui.components.AppButtonState
import app.paralino.core.ui.components.NoticeInfoChip
import dev.icerock.moko.resources.compose.stringResource
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun ImagePickerCropStep(
    image: ImageBitmap,
    isLoading: Boolean,
    contentPadding: PaddingValues,
    onConfirm: (ImageCropConfig) -> Unit,
) {
    var config by remember(image) { mutableStateOf(ImageCropConfig()) }
    val layoutDirection = LocalLayoutDirection.current
    val shape = RoundedCornerShape(20.dp)

    ActionScaffold(
        additionalButtonBottomPadding = contentPadding.calculateBottomPadding(),
        buttonState = AppButtonState.loadingStateWithCheck(isLoading),
        buttonIcon = null,
        buttonText = stringResource(MR.strings.button_confirm),
        onConfirm = { onConfirm(config) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(
                    start = 20.dp + contentPadding.calculateStartPadding(layoutDirection),
                    end = 20.dp + contentPadding.calculateEndPadding(layoutDirection),
                    top = 20.dp + contentPadding.calculateTopPadding()
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(color = MaterialTheme.colors.background, shape = shape)
                    .border(
                        border = BorderStroke(6.dp, MaterialTheme.colors.background),
                        shape = shape
                    )
                    .dropShadow(
                        shape = shape,
                        shadow = Shadow(
                            radius = 12.dp,
                            color = MaterialTheme.colors.onBackground.copy(alpha = 0.2f),
                        )
                    )
                    .clip(shape)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(5.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colors.surface,
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(image) {
                                detectTransformGestures { centroid, pan, zoom, rotation ->
                                    config = config.transformed(
                                        image = image,
                                        viewportSize = size.width.toFloat(),
                                        centroid = centroid,
                                        pan = pan,
                                        zoom = zoom,
                                        rotationChange = rotation
                                    )
                                }
                            }
                            .pointerInput(image) {
                                detectTapGestures(
                                    onDoubleTap = { position ->
                                        val isZoomedOrRotated = abs(config.scale - 1f) > 0.01f ||
                                                abs(config.rotation % 360f) > 0.5f
                                        config = if (isZoomedOrRotated) {
                                            ImageCropConfig()
                                        } else {
                                            config.transformed(
                                                image = image,
                                                viewportSize = size.width.toFloat(),
                                                centroid = position,
                                                pan = Offset.Zero,
                                                zoom = 2f,
                                                rotationChange = 0f
                                            )
                                        }
                                    }
                                )
                            }
                    ) {
                        drawCropImage(image, config)
                        drawGrid()
                    }
                }
            }

            NoticeInfoChip(
                modifier = Modifier
                    .wrapContentHeight(unbounded = true)
                    .fillMaxWidth()
                    .padding(top = 20.dp),
                text = stringResource(MR.strings.image_picker_crop_hint),
                icon = CoreAppIcons.HandSwipeTouch.asPainterResource()
            )
        }
    }
}

/** Same transform as ImageProcessor crop, so preview matches the result */
private fun DrawScope.drawCropImage(image: ImageBitmap, config: ImageCropConfig) {
    val viewport = size.width
    val scale = viewport / min(image.width, image.height) * config.scale
    withTransform({
        translate(
            left = viewport / 2f + config.offset.x * viewport,
            top = viewport / 2f + config.offset.y * viewport
        )
        rotate(degrees = config.rotation, pivot = Offset.Zero)
        scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
    }) {
        drawImage(
            image = image,
            dstOffset = IntOffset(-image.width / 2, -image.height / 2),
            dstSize = IntSize(image.width, image.height),
            filterQuality = FilterQuality.Medium
        )
    }
}

private fun DrawScope.drawGrid() {
    val color = Color.White.copy(alpha = 0.7f)
    val strokeWidth = 1.dp.toPx()
    for (i in 1..2) {
        val x = size.width * i / 3f
        val y = size.height * i / 3f
        drawLine(
            color = color,
            start = Offset(x, 0f),
            end = Offset(x, size.height),
            strokeWidth = strokeWidth
        )
        drawLine(
            color = color,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = strokeWidth
        )
    }
}

private fun ImageCropConfig.transformed(
    image: ImageBitmap,
    viewportSize: Float,
    centroid: Offset,
    pan: Offset,
    zoom: Float,
    rotationChange: Float,
): ImageCropConfig {
    val newRotation = rotation + rotationChange
    val newRotationRadians = newRotation * PI.toFloat() / 180f
    // scale for a rotated image to still cover the square box viewport
    val minCoverScale = abs(cos(newRotationRadians)) + abs(sin(newRotationRadians))

    // max crop zoom is 6
    val newScale = (scale * zoom).coerceIn(minimumValue = minCoverScale, maximumValue = 6f)
    val anchor = (centroid - Offset(viewportSize / 2f, viewportSize / 2f)) / viewportSize
    val newOffset =
        (offset - anchor).rotateBy(rotationChange) * (newScale / scale) + anchor + pan / viewportSize

    return ImageCropConfig(
        scale = newScale,
        rotation = newRotation,
        offset = newOffset
    ).clampOffset(image)
}

private fun ImageCropConfig.clampOffset(image: ImageBitmap): ImageCropConfig {
    val radians = rotation * PI.toFloat() / 180f
    // half size of the viewport square measured along the image axes
    val viewportExtent = 0.5f * (abs(cos(radians)) + abs(sin(radians)))
    val imageScale = scale / min(image.width, image.height)
    val maxX = (image.width * imageScale / 2f - viewportExtent).coerceAtLeast(0f)
    val maxY = (image.height * imageScale / 2f - viewportExtent).coerceAtLeast(0f)

    val local = offset.rotateBy(-rotation)
    val clamped = Offset(local.x.coerceIn(-maxX, maxX), local.y.coerceIn(-maxY, maxY))
    return copy(offset = clamped.rotateBy(rotation))
}

private fun Offset.rotateBy(degrees: Float): Offset {
    val radians = degrees * PI.toFloat() / 180f
    val cos = cos(radians)
    val sin = sin(radians)
    return Offset(x * cos - y * sin, x * sin + y * cos)
}
