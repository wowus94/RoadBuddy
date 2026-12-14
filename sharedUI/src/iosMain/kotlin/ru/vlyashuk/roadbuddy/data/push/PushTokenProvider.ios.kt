package ru.vlyashuk.roadbuddy.data.push

private var iosFcmToken: String? = null

/**
 * Called from the iOS (Swift) side once Firebase Messaging returns the FCM token.
 * Swift: `Messaging.messaging().token { token, _ in token?.let { IosPushTokenBridgeKt.setIosPushToken(token: $0) } }`
 */
fun setIosPushToken(token: String?) {
    iosFcmToken = token
}

internal actual suspend fun fetchPlatformPushToken(): String? = iosFcmToken

internal actual fun pushPlatformName(): String = "ios"
