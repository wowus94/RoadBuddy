package ru.vlyashuk.roadbuddy.data.remote.auth

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.FirebaseUser
import dev.gitlive.firebase.auth.auth
import dev.gitlive.firebase.firestore.firestore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import ru.vlyashuk.roadbuddy.data.error.UnauthorizedException
import ru.vlyashuk.roadbuddy.data.error.safeCall
import ru.vlyashuk.roadbuddy.data.remote.firestore.UserProfileDto
import ru.vlyashuk.roadbuddy.domain.error.AppResult
import ru.vlyashuk.roadbuddy.domain.model.AuthUser

class RemoteAuthDataSource {

    private val auth = Firebase.auth
    private val usersCollection = Firebase.firestore.collection("users")
    private val uploadedAvatars = MutableStateFlow<Map<String, String>>(emptyMap())

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeCurrentUser(): Flow<AuthUser?> = auth.authStateChanged
        .flatMapLatest { user ->
            if (user == null) {
                flowOf(null)
            } else {
                combine(
                    observeAvatarBase64(user.uid),
                    uploadedAvatars
                ) { storedAvatar, uploaded ->
                    user.toDomain(avatarBase64 = uploaded[user.uid] ?: storedAvatar)
                }
            }
        }
        .distinctUntilChanged()

    private fun observeAvatarBase64(uid: String): Flow<String?> =
        usersCollection.document(uid).snapshots
            .map { snapshot ->
                if (!snapshot.exists) return@map null
                runCatching {
                    snapshot.data(UserProfileDto.serializer())
                        .avatarBase64
                        .takeIf { it.isNotBlank() }
                }.getOrNull()
            }
            .catch { emit(null) }

    suspend fun signIn(email: String, password: String): Result<AuthUser> = runCatching {
        val result = auth.signInWithEmailAndPassword(email, password)
        result.user?.toDomain() ?: error("No user returned")
    }

    suspend fun signUp(email: String, password: String): Result<AuthUser> = runCatching {
        val result = auth.createUserWithEmailAndPassword(email, password)
        result.user?.toDomain() ?: error("No user returned")
    }

    suspend fun signOut() {
        auth.signOut()
        uploadedAvatars.value = emptyMap()
    }

    suspend fun sendPasswordResetEmail(email: String): Result<Unit> = runCatching {
        auth.sendPasswordResetEmail(email)
    }

    @OptIn(ExperimentalEncodingApi::class)
    suspend fun uploadAvatar(imageBytes: ByteArray, contentType: String): AppResult<Unit> = safeCall {
        val user = auth.currentUser ?: throw UnauthorizedException()
        val encoded = Base64.Default.encode(imageBytes)
        usersCollection.document(user.uid).set(
            UserProfileDto.serializer(),
            UserProfileDto(avatarBase64 = encoded)
        )
        uploadedAvatars.update { it + (user.uid to encoded) }
    }
}

private fun FirebaseUser.toDomain(avatarBase64: String? = null) =
    AuthUser(uid = uid, email = email, avatarBase64 = avatarBase64)
