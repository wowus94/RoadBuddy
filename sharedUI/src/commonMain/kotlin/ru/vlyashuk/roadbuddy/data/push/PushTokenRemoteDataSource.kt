package ru.vlyashuk.roadbuddy.data.push

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.firestore
import kotlin.time.Clock

class PushTokenRemoteDataSource {

    private val collection = Firebase.firestore.collection("fcmTokens")

    suspend fun saveToken(uid: String, platform: String, token: String) {
        collection.document(uid).set(
            FcmTokenDto.serializer(),
            FcmTokenDto(token = token, platform = platform, updatedAt = Clock.System.now())
        )
    }

    suspend fun deleteToken(uid: String) {
        collection.document(uid).delete()
    }
}
