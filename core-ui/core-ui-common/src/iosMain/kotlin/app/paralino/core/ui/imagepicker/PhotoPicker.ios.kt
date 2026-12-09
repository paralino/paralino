package app.paralino.core.ui.imagepicker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.uikit.LocalUIViewController
import app.paralino.core.logg
import app.paralino.core.domain.image.PickedImageResult
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.AVFoundation.AVAuthorizationStatusAuthorized
import platform.AVFoundation.AVAuthorizationStatusNotDetermined
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.authorizationStatusForMediaType
import platform.AVFoundation.requestAccessForMediaType
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileSize
import platform.Foundation.NSNumber
import platform.Foundation.NSURL
import platform.Foundation.dataWithContentsOfURL
import platform.PhotosUI.PHPickerConfiguration
import platform.PhotosUI.PHPickerFilter
import platform.PhotosUI.PHPickerResult
import platform.PhotosUI.PHPickerViewController
import platform.PhotosUI.PHPickerViewControllerDelegateProtocol
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerOriginalImage
import platform.UIKit.UIImagePickerControllerSourceType
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.UniformTypeIdentifiers.UTTypeImage
import platform.darwin.DISPATCH_QUEUE_PRIORITY_DEFAULT
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_global_queue
import platform.darwin.dispatch_get_main_queue
import platform.posix.memcpy

@Composable
actual fun rememberPhotoPickerLauncher(onResult: (PickedImageResult) -> Unit): () -> Unit {
    val viewController = LocalUIViewController.current
    val currentOnResult by rememberUpdatedState(onResult)
    // the picker only holds a weak reference to its delegate
    val delegate = remember { PhotoPickerDelegate { currentOnResult(it) } }

    return remember(viewController, delegate) {
        {
            val configuration = PHPickerConfiguration().apply {
                filter = PHPickerFilter.imagesFilter
                selectionLimit = 1
            }
            val picker = PHPickerViewController(configuration = configuration)
            picker.delegate = delegate
            viewController.presentViewController(picker, animated = true, completion = null)
        }
    }
}

@Composable
actual fun rememberFilePickerLauncher(onResult: (PickedImageResult) -> Unit): () -> Unit {
    val viewController = LocalUIViewController.current
    val currentOnResult by rememberUpdatedState(onResult)
    // the picker only holds a weak reference to its delegate
    val delegate = remember { FilePickerDelegate { currentOnResult(it) } }

    return remember(viewController, delegate) {
        {
            // asCopy gives a local copy, so no security scoped access is needed
            val picker = UIDocumentPickerViewController(
                forOpeningContentTypes = listOf(UTTypeImage),
                asCopy = true
            )
            picker.allowsMultipleSelection = false
            picker.delegate = delegate
            viewController.presentViewController(picker, animated = true, completion = null)
        }
    }
}

@Composable
actual fun rememberCameraLauncher(onResult: (PickedImageResult) -> Unit): (() -> Unit)? {
    val viewController = LocalUIViewController.current
    val currentOnResult by rememberUpdatedState(onResult)
    // the picker only holds a weak reference to its delegate
    val delegate = remember { CameraDelegate { currentOnResult(it) } }
    val hasCamera = remember {
        UIImagePickerController.isSourceTypeAvailable(UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera)
    }

    val launch = remember(viewController, delegate) {
        {
            val openCamera = {
                val picker = UIImagePickerController()
                picker.sourceType =
                    UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera
                picker.delegate = delegate
                viewController.presentViewController(picker, animated = true, completion = null)
            }
            when (AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)) {
                AVAuthorizationStatusAuthorized -> openCamera()
                AVAuthorizationStatusNotDetermined -> {
                    AVCaptureDevice.requestAccessForMediaType(AVMediaTypeVideo) { granted ->
                        dispatch_async(dispatch_get_main_queue()) {
                            if (granted) openCamera() else currentOnResult(PickedImageResult.PermissionDenied)
                        }
                    }
                }
                // denied or restricted
                else -> currentOnResult(PickedImageResult.PermissionDenied)
            }
        }
    }
    return if (hasCamera) launch else null
}

@Composable
actual fun rememberOpenAppSettings(): () -> Unit {
    return remember {
        {
            val url = NSURL.URLWithString(UIApplicationOpenSettingsURLString)
            if (url != null) {
                UIApplication.sharedApplication.openURL(
                    url,
                    options = emptyMap<Any?, Any>(),
                    completionHandler = null
                )
            }
        }
    }
}

private class CameraDelegate(
    private val onResult: (PickedImageResult) -> Unit
) : NSObject(), UIImagePickerControllerDelegateProtocol, UINavigationControllerDelegateProtocol {

    override fun imagePickerController(
        picker: UIImagePickerController,
        didFinishPickingMediaWithInfo: Map<Any?, *>
    ) {
        picker.dismissViewControllerAnimated(true, completion = null)
        val image = didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage
        if (image == null) {
            logg.e("Camera returned no image")
            onResult(PickedImageResult.Failed)
            return
        }
        // camera gives an image as UIImage, not a file
        dispatch_async(dispatch_get_global_queue(DISPATCH_QUEUE_PRIORITY_DEFAULT.toLong(), 0u)) {
            val data = UIImageJPEGRepresentation(image, 0.9)
            val result = when {
                data == null -> PickedImageResult.Failed
                data.length.toLong() > PickedImageResult.MAX_PICKED_IMAGE_BYTES -> PickedImageResult.TooLarge
                else -> PickedImageResult.Picked(data.toByteArray())
            }
            dispatch_async(dispatch_get_main_queue()) { onResult(result) }
        }
    }

    override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
        picker.dismissViewControllerAnimated(true, completion = null)
        onResult(PickedImageResult.Cancelled)
    }
}

private class FilePickerDelegate(
    private val onResult: (PickedImageResult) -> Unit
) : NSObject(), UIDocumentPickerDelegateProtocol {

    @OptIn(ExperimentalForeignApi::class)
    override fun documentPicker(
        controller: UIDocumentPickerViewController,
        didPickDocumentsAtURLs: List<*>
    ) {
        val url = didPickDocumentsAtURLs.firstOrNull() as? NSURL
        val result = readImageFile(url)
        // asCopy put a copy in the app's temp folder, which is ours to delete
        if (url != null) {
            NSFileManager.defaultManager.removeItemAtURL(url, error = null)
        }
        onResult(result)
    }

    override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) {
        onResult(PickedImageResult.Cancelled)
    }
}

private class PhotoPickerDelegate(
    private val onResult: (PickedImageResult) -> Unit
) : NSObject(), PHPickerViewControllerDelegateProtocol {

    override fun picker(picker: PHPickerViewController, didFinishPicking: List<*>) {
        picker.dismissViewControllerAnimated(true, completion = null)
        val pickerResult = didFinishPicking.firstOrNull() as? PHPickerResult
        if (pickerResult == null) {
            onResult(PickedImageResult.Cancelled)
            return
        }
        // file representation gives a temp file, so size can be checked before loading it into memory.
        // The file is deleted once this callback returns, so it has to be read here.
        pickerResult.itemProvider.loadFileRepresentationForTypeIdentifier("public.image") { url, error ->
            if (url == null) {
                logg.e("Failed to load picked photo: ${error?.domain} ${error?.code}")
            }
            val result = readImageFile(url)
            dispatch_async(dispatch_get_main_queue()) { onResult(result) }
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun readImageFile(url: NSURL?): PickedImageResult {
    val path = url?.path ?: return PickedImageResult.Failed
    val size = (NSFileManager.defaultManager.attributesOfItemAtPath(path, null)
        ?.get(NSFileSize) as? NSNumber)
        ?.longLongValue
    if (size != null && size > PickedImageResult.MAX_PICKED_IMAGE_BYTES) return PickedImageResult.TooLarge

    val data = NSData.dataWithContentsOfURL(url)
    if (data == null) {
        logg.e("Failed to read picked image file")
        return PickedImageResult.Failed
    }
    if (data.length.toLong() > PickedImageResult.MAX_PICKED_IMAGE_BYTES) return PickedImageResult.TooLarge
    return PickedImageResult.Picked(data.toByteArray())
}

@OptIn(ExperimentalForeignApi::class)
private fun NSData.toByteArray(): ByteArray {
    val bytes = ByteArray(length.toInt())
    if (bytes.isNotEmpty()) {
        bytes.usePinned { memcpy(it.addressOf(0), this.bytes, length) }
    }
    return bytes
}
