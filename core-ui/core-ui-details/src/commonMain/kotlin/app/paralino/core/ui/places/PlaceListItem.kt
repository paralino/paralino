package app.paralino.core.ui.places

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ContentAlpha
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import app.paralino.core.domain.image.ImageSelection
import app.paralino.core.domain.image.asSelection
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.paralino.core.models.PlaceZoneExpirationStatus
import app.paralino.core.models.base.ImageType
import app.paralino.core.presentation.common.PlaceListItemData
import app.paralino.core.resources.CoreAppIcons
import app.paralino.core.resources.CoreAppIcons.asPainterResource
import app.paralino.core.ui.components.ImageModelImage
import app.paralino.core.ui.components.dialogs.EnlargedImageDialog
import app.paralino.core.ui.components.dialogs.canEnlarge
import app.paralino.core.ui.theme.AppColors
import app.paralino.core.utils.extensions.annotatedBoldCompose
import app.paralino.core.utils.extensions.conditional

@Composable
fun PlaceListItem(
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colors.surface,
    shadow: Dp? = null,
    state: PlaceListItemData,
    hasEndArrow: Boolean = true,
    enlargeImageOnClick: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    var enlargedImage by remember { mutableStateOf<ImageSelection?>(null) }
    enlargedImage?.let {
        EnlargedImageDialog(image = it, onDismiss = { enlargedImage = null })
    }
    val selection = state.image.asSelection()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .let {
                if (onClick != null)
                    it.clickable { onClick() }
                else it
            }
            .conditional(shadow != null) {
                dropShadow(
                    shape = RoundedCornerShape(12.dp),
                    shadow = Shadow(
                        radius = shadow ?: 0.dp,
                        color = MaterialTheme.colors.onBackground.copy(alpha = 0.2f),
                    )
                )
            }
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .padding(horizontal = 5.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ImageModelImage(
            imageModel = state.image,
            modifier = Modifier
                .size(46.dp)
                .conditional(enlargeImageOnClick && selection.canEnlarge) {
                    clickable { enlargedImage = selection }
                }
                .border(
                    width = 0.5.dp,
                    color = MaterialTheme.colors.secondary.copy(
                        alpha = when (state.image.getImageType()) {
                            ImageType.fileWithKey -> 1f
                            else -> ContentAlpha.disabled
                        }
                    ),
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(0.5.dp)
                .clip(RoundedCornerShape(8.dp))
        )

        Spacer(modifier = Modifier.size(16.dp))
        Column(
            modifier = Modifier
                .weight(1f)
        ) {
            Text(
                text = state.name,
                style = MaterialTheme.typography.h6.copy(
                    fontWeight = FontWeight.Normal,
                    textAlign = TextAlign.Start
                ),
                modifier = Modifier
            )

            when (val status = state.expirationStatus) {
                is PlaceZoneExpirationStatus.ActiveAlways -> {
                    if (status.status.isNotBlank() && status.showStatus) {
                        Text(
                            modifier = Modifier,
                            text = status.status.annotatedBoldCompose(),
                            style = MaterialTheme.typography.caption.copy(
                                textAlign = TextAlign.Start,
                                color = contentColorFor(backgroundColor).copy(alpha = 0.7f)
                            )
                        )
                    }
                }

                is PlaceZoneExpirationStatus.WithExpiration -> {
                    Text(
                        modifier = Modifier,
                        text = status.status.annotatedBoldCompose(),
                        style = MaterialTheme.typography.caption.copy(
                            textAlign = TextAlign.Start,
                            color = when (status.isExpired) {
                                true -> AppColors.redMain.copy(alpha = 0.7f)
                                false -> contentColorFor(backgroundColor).copy(alpha = ContentAlpha.disabled)
                            }
                        )
                    )
                }
            }
        }
        if (hasEndArrow) {
            Icon(
                modifier = Modifier
                    .padding(end = 8.dp)
                    .width(20.dp),
                painter = CoreAppIcons.ChevronRight.asPainterResource(),
                tint = MaterialTheme.colors.onSurface.copy(alpha = ContentAlpha.disabled),
                contentDescription = null
            )
        }
    }
}