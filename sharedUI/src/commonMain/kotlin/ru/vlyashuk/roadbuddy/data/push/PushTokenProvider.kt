package ru.vlyashuk.roadbuddy.data.push

expect suspend fun fetchPlatformPushToken(): String?

expect fun pushPlatformName(): String
