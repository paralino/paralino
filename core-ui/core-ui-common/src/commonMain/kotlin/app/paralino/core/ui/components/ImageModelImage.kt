package app.paralino.core.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import app.paralino.core.domain.image.ImageSelection
import app.paralino.core.models.base.ImageModel
import app.paralino.core.models.base.ImageType
import app.paralino.core.presentation.imagepicker.ImageProcessor
import app.paralino.core.resources.CoreAppIcons
import app.paralino.core.resources.CoreAppIcons.asPainterResource
import app.paralino.core.resources.icons.Res
import app.paralino.core.resources.icons.ic_person
import app.paralino.core.resources.mokoPainterResource
import app.paralino.core.utils.Emojis
import app.paralino.core.utils.extensions.conditional
import org.jetbrains.compose.resources.DrawableResource

@Composable
fun ImageSelectionImage(
    image: ImageSelection,
    modifier: Modifier = Modifier,
    clipShape: Shape = RoundedCornerShape(16.dp),
    useBackgroundForEmoji: Boolean = true,
    colorFilter: ColorFilter? = null,
    photoBorder: Boolean = false,
    decodeMaxSize: Int = 256,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null
) {
    val clickModifier = if (onLongClick != null) {
        Modifier.combinedClickable(onClick = onClick ?: {}, onLongClick = onLongClick)
    } else if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    val borderModifier = if (photoBorder) {
        clickModifier
            .border(
                width = 4.dp,
                color = MaterialTheme.colors.surface,
                shape = clipShape
            )
            .padding(2.dp)
            .clip(clipShape)
    } else {
        clickModifier
    }

    when (image) {
        is ImageSelection.Existing -> ImageModelImage(
            imageModel = image.model,
            modifier = if (image.model.getImageType() == ImageType.fileWithKey) {
                borderModifier.then(modifier)
            } else {
                clickModifier.then(modifier)
            },
            clipShape = clipShape,
            useBackgroundForEmoji = useBackgroundForEmoji,
            colorFilter = colorFilter,
            decodeMaxSize = decodeMaxSize
        )

        is ImageSelection.NewPhoto -> {
            val bitmap = remember(image, decodeMaxSize) { ImageProcessor.decode(image.jpegBytes, maxSize = decodeMaxSize) }
            if (bitmap != null) {
                Image(
                    modifier = borderModifier
                        .clip(clipShape)
                        .then(modifier),
                    bitmap = bitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    colorFilter = colorFilter
                )
            } else {
                ImageModelImage(
                    imageModel = ImageModel.placeholder(),
                    modifier = clickModifier.then(modifier),
                    clipShape = clipShape,
                    colorFilter = colorFilter
                )
            }
        }
    }
}

@Composable
fun ImageModelImage(
    imageModel: ImageModel,
    modifier: Modifier = Modifier,
    clipShape: Shape = RoundedCornerShape(8.dp),
    useBackgroundForEmoji: Boolean = true,
    colorFilter: ColorFilter? = null,
    decodeMaxSize: Int = 256
) {
    when (imageModel.getImageType()) {
        ImageType.emoji -> {
            val emoji = imageModel.getImageValue()!!
            BoxWithConstraints(
                modifier = Modifier
                    .clip(clipShape)
                    .run {
                        if (useBackgroundForEmoji) {
                            this.background(MaterialTheme.colors.surface)
                        } else {
                            this
                        }
                    }.then(modifier),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    modifier = Modifier.padding(min(minHeight, minWidth).times(0.15f)),
                    painter = mokoPainterResource(Emojis.getResourceFromIcon(emoji)),
                    contentDescription = null,
                    colorFilter = colorFilter
                )
            }
        }

        ImageType.fileWithKey -> {
            val bitmap = rememberEncryptedImage(imageModel, decodeMaxSize)
            if (bitmap != null) {
                Image(
                    modifier = Modifier
                        .clip(clipShape)
                        .then(modifier),
                    bitmap = bitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    colorFilter = colorFilter
                )
            } else {
                PersonPlaceholderImage(
                    modifier = modifier,
                    clipShape = clipShape,
                    useBackgroundForEmoji = useBackgroundForEmoji,
                    icon = CoreAppIcons.Warning
                )
            }
        }

        ImageType.placeholder -> {
            PersonPlaceholderImage(
                modifier = modifier,
                clipShape = clipShape,
                useBackgroundForEmoji = useBackgroundForEmoji,
                icon = CoreAppIcons.LauncherLogo
            )
        }

        null -> {
            PersonPlaceholderImage(
                modifier = modifier,
                clipShape = clipShape,
                useBackgroundForEmoji = useBackgroundForEmoji,
                icon = CoreAppIcons.LauncherLogo
            )
        }
    }
}

@Composable
private fun PersonPlaceholderImage(
    modifier: Modifier,
    clipShape: Shape,
    useBackgroundForEmoji: Boolean,
    icon: DrawableResource
) {
    BoxWithConstraints(
        modifier = Modifier
            .clip(clipShape)
            .background(MaterialTheme.colors.surface)
            .run {
                if (useBackgroundForEmoji) {
                    this.background(MaterialTheme.colors.surface)
                } else {
                    this
                }
            }.then(modifier),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            modifier = Modifier.padding(min(minHeight, minWidth).times(0.15f)),
            painter = icon.asPainterResource(),
            contentDescription = null,
            tint = MaterialTheme.colors.onSurface.copy(alpha = 0.5f)
        )
    }
}
