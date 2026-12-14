package ru.vlyashuk.roadbuddy.fakes

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import ru.vlyashuk.roadbuddy.domain.error.AppResult
import ru.vlyashuk.roadbuddy.domain.model.AuthUser
import ru.vlyashuk.roadbuddy.domain.repository.AuthRepository

class FakeAuthRepository : AuthRepository {

    private val userFlow = MutableStateFlow<AuthUser?>(null)
    override val currentUser: Flow<AuthUser?> = userFlow

    var signInResult: Result<AuthUser> =
        Result.success(AuthUser(uid = "uid", email = "test@mail.com"))
    var signUpResult: Result<AuthUser> =
        Result.success(AuthUser(uid = "uid", email = "test@mail.com"))
    var resetPasswordResult: Result<Unit> = Result.success(Unit)
    var uploadAvatarResult: AppResult<Unit> = AppResult.Success(Unit)

    var uploadedBytes: ByteArray? = null
        private set
    var uploadedContentType: String? = null
        private set
    var uploadAvatarCallCount = 0
        private set

    override suspend fun signIn(email: String, password: String): Result<AuthUser> =
        signInResult.also { result ->
            result.getOrNull()?.let { userFlow.value = it }
        }

    override suspend fun signUp(email: String, password: String): Result<AuthUser> =
        signUpResult.also { result ->
            result.getOrNull()?.let { userFlow.value = it }
        }

    override suspend fun signOut() {
        userFlow.value = null
    }

    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> =
        resetPasswordResult

    override suspend fun uploadAvatar(
        imageBytes: ByteArray,
        contentType: String
    ): AppResult<Unit> {
        uploadAvatarCallCount++
        uploadedBytes = imageBytes
        uploadedContentType = contentType
        return uploadAvatarResult
    }
}
