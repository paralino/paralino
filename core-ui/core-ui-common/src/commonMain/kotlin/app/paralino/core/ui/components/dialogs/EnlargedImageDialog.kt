package app.paralino.core.ui.components.dialogs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.paralino.core.domain.image.ImageSelection
import app.paralino.core.models.base.ImageType
import app.paralino.core.ui.components.ImageSelectionImage

val ImageSelection.canEnlarge: Boolean
    get() = when (this) {
        is ImageSelection.NewPhoto -> true
        is ImageSelection.Existing -> model.getImageType() == ImageType.fileWithKey
    }

@Composable
fun EnlargedImageDialog(
    image: ImageSelection,
    onDismiss: () -> Unit
) {
    IosKeyboardSafeDialog {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnClickOutside = true,
                dismissOnBackPress = true
            )
        ) {
            val scale = remember { Animatable(0.8f) }
            LaunchedEffect(Unit) {
                scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioLowBouncy))
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(interactionSource = null, indication = null, onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(max = 400.dp)
                        .fillMaxWidth(0.8f)
                        .aspectRatio(1f)
                        .graphicsLayer {
                            scaleX = scale.value
                            scaleY = scale.value
                        }
                ) {
                    ImageSelectionImage(
                        image = image,
                        modifier = Modifier.fillMaxSize(),
                        clipShape = RoundedCornerShape(24.dp),
                        decodeMaxSize = 512
                    )
                }
            }
        }
    }
}
