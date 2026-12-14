package ru.vlyashuk.roadbuddy.presentation.profile

import androidx.compose.runtime.Composable

class PickedAvatar(
    val bytes: ByteArray,
    val contentType: String
)

@Composable
expect fun rememberAvatarPicker(
    onAvatarPicked: (PickedAvatar) -> Unit
): () -> Unit
