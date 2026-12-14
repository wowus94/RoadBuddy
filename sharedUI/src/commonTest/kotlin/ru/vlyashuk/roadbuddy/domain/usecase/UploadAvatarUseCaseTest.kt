package ru.vlyashuk.roadbuddy.domain.usecase

import kotlinx.coroutines.test.runTest
import ru.vlyashuk.roadbuddy.domain.error.AppError
import ru.vlyashuk.roadbuddy.domain.error.AppResult
import ru.vlyashuk.roadbuddy.domain.usecase.auth.MAX_AVATAR_SIZE_BYTES
import ru.vlyashuk.roadbuddy.domain.usecase.auth.UploadAvatarUseCase
import ru.vlyashuk.roadbuddy.fakes.FakeAuthRepository
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertIs

class UploadAvatarUseCaseTest {

    @Test
    fun invoke_validImage_delegatesToRepository() = runTest {
        val repository = FakeAuthRepository()
        val useCase = UploadAvatarUseCase(repository)
        val bytes = byteArrayOf(1, 2, 3)

        val result = useCase(bytes, "image/jpeg")

        assertIs<AppResult.Success<Unit>>(result)
        assertEquals(Unit, result.value)
        assertEquals(1, repository.uploadAvatarCallCount)
        assertContentEquals(bytes, repository.uploadedBytes)
        assertEquals("image/jpeg", repository.uploadedContentType)
    }

    @Test
    fun invoke_maxAllowedImage_delegatesToRepository() = runTest {
        val repository = FakeAuthRepository()
        val useCase = UploadAvatarUseCase(repository)
        val bytes = ByteArray(MAX_AVATAR_SIZE_BYTES)

        val result = useCase(bytes, "image/jpeg")

        assertIs<AppResult.Success<Unit>>(result)
        assertEquals(1, repository.uploadAvatarCallCount)
        assertContentEquals(bytes, repository.uploadedBytes)
    }

    @Test
    fun invoke_emptyImage_returnsValidation() = runTest {
        val repository = FakeAuthRepository()
        val useCase = UploadAvatarUseCase(repository)

        val result = useCase(ByteArray(0), "image/jpeg")

        assertIs<AppResult.Failure>(result)
        assertEquals(AppError.Validation, result.error)
        assertEquals(0, repository.uploadAvatarCallCount)
    }

    @Test
    fun invoke_imageTooLarge_returnsValidation() = runTest {
        val repository = FakeAuthRepository()
        val useCase = UploadAvatarUseCase(repository)
        val tooLarge = ByteArray(MAX_AVATAR_SIZE_BYTES + 1)

        val result = useCase(tooLarge, "image/jpeg")

        assertIs<AppResult.Failure>(result)
        assertEquals(AppError.Validation, result.error)
        assertEquals(0, repository.uploadAvatarCallCount)
    }

    @Test
    fun invoke_nonImageContentType_returnsValidation() = runTest {
        val repository = FakeAuthRepository()
        val useCase = UploadAvatarUseCase(repository)

        val result = useCase(byteArrayOf(1, 2, 3), "application/pdf")

        assertIs<AppResult.Failure>(result)
        assertEquals(AppError.Validation, result.error)
        assertEquals(0, repository.uploadAvatarCallCount)
    }

    @Test
    fun invoke_repositoryFailure_propagatesFailure() = runTest {
        val repository = FakeAuthRepository().apply {
            uploadAvatarResult = AppResult.Failure(AppError.Network)
        }
        val useCase = UploadAvatarUseCase(repository)

        val result = useCase(byteArrayOf(1, 2, 3), "image/png")

        assertIs<AppResult.Failure>(result)
        assertEquals(AppError.Network, result.error)
        assertEquals(1, repository.uploadAvatarCallCount)
    }
}
