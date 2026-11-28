package app.paralino.core.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.paralino.core.models.base.ImageModel

@Composable
fun ImagePickerScreen(
    modifier: Modifier = Modifier,
    images: List<ImageModel>,
    onClick: (ImageModel) -> Unit
) {
    LazyVerticalGrid(
        modifier = modifier,
        columns = GridCells.Fixed(6),
        contentPadding = PaddingValues(20.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        items(images.size) {
            val image = images[it]
            Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f).padding(2.dp)) {
                ImageModelImage(
                    imageModel = image,
                    useBackgroundForEmoji = false,
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { onClick(image) }
                )
            }
        }
    }
}
