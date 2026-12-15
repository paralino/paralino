package app.paralino.core.ui.imagepicker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import app.paralino.core.models.base.ImageModel
import app.paralino.core.models.base.ImageType
import app.paralino.core.presentation.imagepicker.ImagePickerScreenEvent
import app.paralino.core.presentation.imagepicker.ImagePickerScreenState
import app.paralino.core.presentation.imagepicker.ImagePickerScreenUiEvent
import app.paralino.core.presentation.imagepicker.ImagePickerViewModel
import app.paralino.core.resources.CoreAppIcons
import app.paralino.core.resources.CoreAppIcons.asPainterResource
import app.paralino.core.resources.moko.MR
import app.paralino.core.resources.moko.image_picker_camera_button
import app.paralino.core.resources.moko.image_picker_files_button
import app.paralino.core.resources.moko.image_picker_icons_header
import app.paralino.core.resources.moko.image_picker_own_photo_header
import app.paralino.core.resources.moko.image_picker_photos_button
import app.paralino.core.ui.CoreUiState
import app.paralino.core.ui.components.ImageModelImage
import app.paralino.core.ui.components.MessageDispatcherEffect
import app.paralino.core.ui.components.SettingsSectionHeader
import app.paralino.core.utils.Emojis
import dev.icerock.moko.resources.compose.stringResource
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.DrawableResource

@Composable
fun ImagePickerScreenCore(
    appState: CoreUiState,
    vm: ImagePickerViewModel,
    contentPadding: PaddingValues = PaddingValues(),
    onExit: () -> Unit,
) {
    MessageDispatcherEffect(vm, appState)
    val uiState by vm.uiState.collectAsState(initial = ImagePickerScreenState())
    val launchPhotoPicker = rememberPhotoPickerLauncher { result ->
        vm.onEvent(ImagePickerScreenUiEvent.OnPhotoPickerResult(result))
    }
    val launchFilePicker = rememberFilePickerLauncher { result ->
        vm.onEvent(ImagePickerScreenUiEvent.OnPhotoPickerResult(result))
    }
    val launchCamera = rememberCameraLauncher { result ->
        vm.onEvent(ImagePickerScreenUiEvent.OnPhotoPickerResult(result))
    }
    val openAppSettings = rememberOpenAppSettings()

    LaunchedEffect(key1 = Unit) {
        vm.events.collectLatest { event ->
            when (event) {
                ImagePickerScreenEvent.ImagePicked -> onExit()
                ImagePickerScreenEvent.OpenAppSettings -> openAppSettings()
            }
        }
    }

    val cropImage = uiState.cropImage
    if (cropImage != null) {
        ImagePickerCropStep(
            image = cropImage,
            isLoading = uiState.isCropLoading,
            contentPadding = contentPadding,
            onConfirm = { vm.onEvent(ImagePickerScreenUiEvent.OnCropConfirm(it)) }
        )
    } else {
        ImagePickerScreen(
            state = uiState,
            contentPadding = contentPadding,
            onIconClick = { vm.onEvent(ImagePickerScreenUiEvent.OnIconClick(it)) },
            onPhotosClick = {
                vm.onEvent(ImagePickerScreenUiEvent.OnPhotosClick)
                launchPhotoPicker()
            },
            onFilesClick = {
                vm.onEvent(ImagePickerScreenUiEvent.OnFilesClick)
                launchFilePicker()
            },
            onCameraClick = launchCamera?.let {
                {
                    vm.onEvent(ImagePickerScreenUiEvent.OnCameraClick)
                    it()
                }
            }
        )
    }
}

@Composable
private fun ImagePickerScreen(
    state: ImagePickerScreenState,
    contentPadding: PaddingValues,
    onIconClick: (ImageModel) -> Unit,
    onPhotosClick: () -> Unit,
    onFilesClick: () -> Unit,
    onCameraClick: (() -> Unit)?,
) {
    val layoutDirection = LocalLayoutDirection.current
    LazyVerticalGrid(
        columns = GridCells.Fixed(6),
        contentPadding = PaddingValues(
            start = 20.dp + contentPadding.calculateStartPadding(layoutDirection),
            top = contentPadding.calculateTopPadding(),
            end = 20.dp + contentPadding.calculateEndPadding(layoutDirection),
            bottom = 20.dp + contentPadding.calculateBottomPadding(),
        ),
        horizontalArrangement = Arrangement.Center
    ) {
        if (state.canPickPhoto) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                OwnPhotoSection(
                    state = state,
                    onPhotosClick = onPhotosClick,
                    onFilesClick = onFilesClick,
                    onCameraClick = onCameraClick
                )
            }
        } else {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Spacer(modifier = Modifier.size(20.dp))
            }
        }

        items(state.icons.size) {
            IconItem(image = state.icons[it], onIconClick = onIconClick)
        }
    }
}

@Composable
private fun IconItem(
    image: ImageModel,
    onIconClick: (ImageModel) -> Unit,
) {
    val variants = remember(image) {
        image.getImageValue(ImageType.emoji)?.let { Emojis.variantsOf(it) }.orEmpty()
    }
    var showVariants by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f).padding(2.dp)) {
        ImageModelImage(
            imageModel = image,
            useBackgroundForEmoji = false,
            modifier = Modifier
                .fillMaxSize()
                .clickable {
                    if (variants.isEmpty()) {
                        onIconClick(image)
                    } else {
                        showVariants = true
                    }
                }
        )
        if (variants.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(3.dp)
                    .size(7.dp)
                    .background(
                        color = MaterialTheme.colors.onBackground.copy(alpha = 0.4f),
                        shape = CornerTriangleShape
                    )
            )
        }
        if (showVariants) {
            Popup(
                popupPositionProvider = AboveAnchorPositionProvider,
                onDismissRequest = { showVariants = false },
                properties = PopupProperties(focusable = true)
            ) {
                Row(
                    modifier = Modifier
                        .shadow(8.dp, RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colors.surface, RoundedCornerShape(16.dp))
                        .padding(4.dp)
                ) {
                    (listOf(image) + variants.map { ImageModel.emoji(it) }).forEach { variant ->
                        ImageModelImage(
                            imageModel = variant,
                            useBackgroundForEmoji = false,
                            modifier = Modifier
                                .size(48.dp)
                                .clickable {
                                    showVariants = false
                                    onIconClick(variant)
                                }
                        )
                    }
                }
            }
        }
    }
}

private val CornerTriangleShape = GenericShape { size, _ ->
    moveTo(size.width, 0f)
    lineTo(size.width, size.height)
    lineTo(0f, size.height)
    close()
}

// Centered above the anchor, or below if there is no room above
private object AboveAnchorPositionProvider : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val x = (anchorBounds.center.x - popupContentSize.width / 2)
            .coerceIn(0, maxOf(0, windowSize.width - popupContentSize.width))
        val above = anchorBounds.top - popupContentSize.height
        val y = if (above >= 0) above else anchorBounds.bottom
        return IntOffset(x, y)
    }
}

@Composable
private fun OwnPhotoSection(
    state: ImagePickerScreenState,
    onPhotosClick: () -> Unit,
    onFilesClick: () -> Unit,
    onCameraClick: (() -> Unit)?,
) {
    Column {
        SettingsSectionHeader(name = stringResource(MR.strings.image_picker_own_photo_header))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (onCameraClick != null) {
                SourceTile(
                    modifier = Modifier.weight(1f),
                    icon = CoreAppIcons.Camera,
                    text = stringResource(MR.strings.image_picker_camera_button),
                    isLoading = state.isCameraLoading,
                    enabled = !state.isPickerLoading,
                    onClick = onCameraClick
                )
            }
            SourceTile(
                modifier = Modifier.weight(1f),
                icon = CoreAppIcons.Photo,
                text = stringResource(MR.strings.image_picker_photos_button),
                isLoading = state.isPhotosLoading,
                enabled = !state.isPickerLoading,
                onClick = onPhotosClick
            )
            SourceTile(
                modifier = Modifier.weight(1f),
                icon = CoreAppIcons.FolderOpen,
                text = stringResource(MR.strings.image_picker_files_button),
                isLoading = state.isFilesLoading,
                enabled = !state.isPickerLoading,
                onClick = onFilesClick
            )
        }

        Divider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .padding(top = 20.dp),
            color = Color.Gray.copy(alpha = 0.15f),
            thickness = 0.5.dp
        )
        SettingsSectionHeader(name = stringResource(MR.strings.image_picker_icons_header))
    }
}

@Composable
private fun SourceTile(
    modifier: Modifier,
    icon: DrawableResource,
    text: String,
    isLoading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colors.surface)
            .clickable(enabled = enabled, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(26.dp),
                strokeWidth = 2.dp
            )
        } else {
            Icon(
                modifier = Modifier.size(26.dp),
                painter = icon.asPainterResource(),
                tint = MaterialTheme.colors.onSurface,
                contentDescription = null
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.body2.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colors.onSurface
        )
    }
}
