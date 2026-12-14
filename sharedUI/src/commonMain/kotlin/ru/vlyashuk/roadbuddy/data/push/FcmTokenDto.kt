package ru.vlyashuk.roadbuddy.data.push

import kotlinx.serialization.Serializable
import ru.vlyashuk.roadbuddy.data.remote.firestore.InstantTimestampSerializer
import kotlin.time.Instant

@Serializable
data class FcmTokenDto(
    val token: String = "",
    val platform: String = "",
    @Serializable(with = InstantTimestampSerializer::class)
    val updatedAt: Instant = kotlin.time.Clock.System.now()
)
