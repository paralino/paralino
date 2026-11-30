package app.paralino.core.domain.image

internal actual fun deleteImagePickerTempFiles() {
    // iOS picker copies are deleted right after reading and the camera photo never touches disk
}
