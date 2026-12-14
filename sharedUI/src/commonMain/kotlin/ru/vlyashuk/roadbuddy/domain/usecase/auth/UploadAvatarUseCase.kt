package ru.vlyashuk.roadbuddy.domain.usecase.auth

import ru.vlyashuk.roadbuddy.domain.error.AppError
import ru.vlyashuk.roadbuddy.domain.error.AppResult
import ru.vlyashuk.roadbuddy.domain.repository.AuthRepository

// Firestore documents are limited to 1 MiB; base64 expands raw bytes by ~4/3,
// so keep the raw image under ~700 KB to leave room for document overhead.
internal const val MAX_AVATAR_SIZE_BYTES = 700 * 1024

class UploadAvatarUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(imageBytes: ByteArray, contentType: String): AppResult<Unit> {
        if (imageBytes.isEmpty() || imageBytes.size > MAX_AVATAR_SIZE_BYTES) {
            return AppResult.Failure(AppError.Validation)
        }
        if (!contentType.startsWith("image/")) {
            return AppResult.Failure(AppError.Validation)
        }
        return authRepository.uploadAvatar(imageBytes, contentType)
    }
}
