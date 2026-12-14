package ru.vlyashuk.roadbuddy.data.remote.firestore

import kotlinx.serialization.Serializable

@Serializable
data class UserProfileDto(
    val avatarBase64: String = ""
)