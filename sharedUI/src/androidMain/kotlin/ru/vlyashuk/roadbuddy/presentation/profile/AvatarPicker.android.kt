package ru.vlyashuk.roadbuddy.presentation.profile

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

private const val AVATAR_MAX_SIZE_PX = 512
private const val AVATAR_JPEG_QUALITY = 85

@Composable
actual fun rememberAvatarPicker(
    onAvatarPicked: (PickedAvatar) -> Unit
): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val avatar = withContext(Dispatchers.IO) { readAvatar(context, uri) }
            if (avatar != null) {
                onAvatarPicked(avatar)
            }
        }
    }
    return {
        launcher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }
}

private fun readAvatar(context: Context, uri: Uri): PickedAvatar? = runCatching {
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, bounds)
    }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    val options = BitmapFactory.Options().apply {
        inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight)
    }
    val bitmap = resolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, options)
    } ?: return null

    val scaled = scaleDown(bitmap)
    val output = ByteArrayOutputStream()
    scaled.compress(Bitmap.CompressFormat.JPEG, AVATAR_JPEG_QUALITY, output)
    if (scaled !== bitmap) scaled.recycle()
    bitmap.recycle()
    PickedAvatar(bytes = output.toByteArray(), contentType = "image/jpeg")
}.getOrNull()

private fun calculateInSampleSize(width: Int, height: Int): Int {
    var sampleSize = 1
    while (
        width / (sampleSize * 2) >= AVATAR_MAX_SIZE_PX ||
        height / (sampleSize * 2) >= AVATAR_MAX_SIZE_PX
    ) {
        sampleSize *= 2
    }
    return sampleSize
}

private fun scaleDown(bitmap: Bitmap): Bitmap {
    val maxSide = maxOf(bitmap.width, bitmap.height)
    if (maxSide <= AVATAR_MAX_SIZE_PX) return bitmap
    val scale = AVATAR_MAX_SIZE_PX.toFloat() / maxSide
    val width = (bitmap.width * scale).toInt().coerceAtLeast(1)
    val height = (bitmap.height * scale).toInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(bitmap, width, height, true)
}
