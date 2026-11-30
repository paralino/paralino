package app.paralino.core.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import app.paralino.core.resources.icons.Res
import app.paralino.core.resources.icons.ic_person
import app.paralino.core.resources.mokoPainterResource
import app.paralino.core.utils.Emojis

@Composable
fun ImageSelectionImage(
    image: ImageSelection,
    modifier: Modifier = Modifier,
    clipShape: Shape = RoundedCornerShape(16.dp),
    useBackgroundForEmoji: Boolean = true,
    colorFilter: ColorFilter? = null
) {
    when (image) {
        is ImageSelection.Existing -> ImageModelImage(
            imageModel = image.model,
            modifier = modifier,
            clipShape = clipShape,
            useBackgroundForEmoji = useBackgroundForEmoji,
            colorFilter = colorFilter
        )

        is ImageSelection.NewPhoto -> {
            val bitmap = remember(image) { ImageProcessor.decode(image.jpegBytes, maxSize = 512) }
            if (bitmap != null) {
                Image(
                    modifier = Modifier
                        .border(
                            width = 4.dp,
                            color = MaterialTheme.colors.surface,
                            shape = clipShape
                        )
                        .padding(1.dp)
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
                    modifier = modifier,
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
    colorFilter: ColorFilter? = null
) {
    when (imageModel.getImageType()) {
        ImageType.emoji -> {
            val emoji = imageModel.getImageValue()!!
            BoxWithConstraints(
                modifier = Modifier
                    .clip(clipShape)
                    .run {
                        if (useBackgroundForEmoji)
                            this.background(MaterialTheme.colors.surface)
                        else this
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
        // TODO show downloaded file images, until then they show the placeholder
        ImageType.placeholder, ImageType.fileWithKey -> {
            BoxWithConstraints(
                modifier = Modifier
                    .clip(clipShape)
                    .background(MaterialTheme.colors.surface)
                    .run {
                        if (useBackgroundForEmoji)
                            this.background(MaterialTheme.colors.surface)
                        else this
                    }.then(modifier),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    modifier = Modifier.padding(min(minHeight, minWidth).times(0.15f)),
                    painter = org.jetbrains.compose.resources.painterResource(resource = Res.drawable.ic_person),
                    contentDescription = null,
                    colorFilter = colorFilter
                )
            }
        }
        null -> {
            Box(modifier = modifier)
        }
    }
}
