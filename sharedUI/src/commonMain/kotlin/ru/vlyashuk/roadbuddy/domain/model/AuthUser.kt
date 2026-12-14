package ru.vlyashuk.roadbuddy.domain.model

data class AuthUser(
    val uid: String,
    val email: String?,
    val avatarBase64: String? = null
)