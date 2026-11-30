package ru.vlyashuk.roadbuddy.data.push

import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

actual suspend fun fetchPlatformPushToken(): String? =
    suspendCancellableCoroutine { cont ->
        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->
                cont.resume(if (task.isSuccessful) task.result else null)
            }
    }

actual fun pushPlatformName(): String = "android"
