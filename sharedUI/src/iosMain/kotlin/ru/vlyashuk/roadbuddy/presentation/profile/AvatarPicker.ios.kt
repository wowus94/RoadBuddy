package ru.vlyashuk.roadbuddy.presentation.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGSizeMake
import platform.Foundation.NSData
import platform.UIKit.UIApplication
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerEditedImage
import platform.UIKit.UIImagePickerControllerOriginalImage
import platform.UIKit.UIImagePickerControllerSourceType
import platform.UIKit.UIGraphicsBeginImageContextWithOptions
import platform.UIKit.UIGraphicsEndImageContext
import platform.UIKit.UIGraphicsGetImageFromCurrentImageContext
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.UIKit.UIViewController
import platform.darwin.NSObject
import platform.posix.memcpy

private const val AVATAR_MAX_SIZE_PX = 512.0
private const val AVATAR_JPEG_QUALITY = 85.0

@Composable
actual fun rememberAvatarPicker(
    onAvatarPicked: (PickedAvatar) -> Unit
): () -> Unit {
    val delegate = remember { AvatarPickerDelegate() }
    delegate.onAvatarPicked = onAvatarPicked
    return remember(delegate) {
        {
            val picker = UIImagePickerController()
            picker.sourceType =
                UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypePhotoLibrary
            picker.allowsEditing = true
            picker.delegate = delegate
            topViewController()?.presentViewController(
                viewControllerToPresent = picker,
                animated = true,
                completion = null
            )
        }
    }
}

private class AvatarPickerDelegate :
    NSObject(),
    UIImagePickerControllerDelegateProtocol,
    UINavigationControllerDelegateProtocol {

    var onAvatarPicked: (PickedAvatar) -> Unit = {}

    override fun imagePickerController(
        picker: UIImagePickerController,
        didFinishPickingMediaWithInfo: Map<Any?, *>
    ) {
        val info = didFinishPickingMediaWithInfo
        val image = (info[UIImagePickerControllerEditedImage]
            ?: info[UIImagePickerControllerOriginalImage]) as? UIImage
        picker.dismissViewControllerAnimated(true, completion = null)
        image?.toAvatar()?.let(onAvatarPicked)
    }

    override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
        picker.dismissViewControllerAnimated(true, completion = null)
    }
}

private fun topViewController(): UIViewController? {
    var controller = UIApplication.sharedApplication.keyWindow?.rootViewController
    while (controller?.presentedViewController != null) {
        controller = controller.presentedViewController
    }
    return controller
}

@OptIn(ExperimentalForeignApi::class)
private fun UIImage.toAvatar(): PickedAvatar? {
    val originalWidth = size.useContents { width }
    val originalHeight = size.useContents { height }
    if (originalWidth <= 0.0 || originalHeight <= 0.0) return null

    val scale = minOf(1.0, AVATAR_MAX_SIZE_PX / maxOf(originalWidth, originalHeight))
    val resized = if (scale < 1.0) {
        val targetWidth = originalWidth * scale
        val targetHeight = originalHeight * scale
        UIGraphicsBeginImageContextWithOptions(
            CGSizeMake(targetWidth, targetHeight),
            false,
            1.0
        )
        drawInRect(CGRectMake(0.0, 0.0, targetWidth, targetHeight))
        val result = UIGraphicsGetImageFromCurrentImageContext()
        UIGraphicsEndImageContext()
        result ?: this
    } else {
        this
    }

    val data = UIImageJPEGRepresentation(resized, AVATAR_JPEG_QUALITY) ?: return null
    return PickedAvatar(bytes = data.toByteArray(), contentType = "image/jpeg")
}

@OptIn(ExperimentalForeignApi::class)
private fun NSData.toByteArray(): ByteArray {
    val dataLength = length.toInt()
    if (dataLength <= 0) return ByteArray(0)
    return ByteArray(dataLength).apply {
        usePinned { pinned ->
            memcpy(pinned.addressOf(0), bytes, dataLength.toULong())
        }
    }
}
