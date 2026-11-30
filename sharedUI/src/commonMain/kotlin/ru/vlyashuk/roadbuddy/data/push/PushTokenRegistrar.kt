package ru.vlyashuk.roadbuddy.data.push

import kotlinx.coroutines.flow.first
import ru.vlyashuk.roadbuddy.domain.usecase.auth.GetCurrentUserUseCase

class PushTokenRegistrar(
    private val remote: PushTokenRemoteDataSource,
    private val getCurrentUserUseCase: GetCurrentUserUseCase
) {
    suspend fun registerCurrentDevice() {
        runCatching {
            val uid = getCurrentUserUseCase().first()?.uid ?: return
            val token = fetchPlatformPushToken() ?: return
            remote.saveToken(uid, pushPlatformName(), token)
        }
    }
}
