package ru.vlyashuk.roadbuddy.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.vlyashuk.roadbuddy.domain.error.AppResult
import ru.vlyashuk.roadbuddy.domain.model.AuthUser
import ru.vlyashuk.roadbuddy.domain.model.RequestStatus
import ru.vlyashuk.roadbuddy.domain.model.RoadRequest
import ru.vlyashuk.roadbuddy.domain.usecase.GetRequestsUseCase
import ru.vlyashuk.roadbuddy.domain.usecase.RefreshRequestsUseCase
import ru.vlyashuk.roadbuddy.domain.usecase.auth.GetCurrentUserUseCase
import ru.vlyashuk.roadbuddy.domain.usecase.auth.SignOutUseCase
import ru.vlyashuk.roadbuddy.domain.usecase.auth.UploadAvatarUseCase
import ru.vlyashuk.roadbuddy.presentation.error.toMessage

data class ProfileUiState(
    val user: AuthUser? = null,
    val createdRequests: Int = 0,
    val activeHelp: Int = 0,
    val completedRequests: Int = 0,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isSigningOut: Boolean = false,
    val isUploadingAvatar: Boolean = false,
    val error: String? = null
)

class ProfileViewModel(
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val getRequestsUseCase: GetRequestsUseCase,
    private val refreshRequestsUseCase: RefreshRequestsUseCase,
    private val signOutUseCase: SignOutUseCase,
    private val uploadAvatarUseCase: UploadAvatarUseCase
) : ViewModel() {

    private val _user = MutableStateFlow<AuthUser?>(null)
    private val _requests = MutableStateFlow<List<RoadRequest>>(emptyList())
    private val _isLoading = MutableStateFlow(false)
    private val _isRefreshing = MutableStateFlow(false)
    private val _isSigningOut = MutableStateFlow(false)
    private val _isUploadingAvatar = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)

    @Suppress("UNCHECKED_CAST")
    val uiState: StateFlow<ProfileUiState> = combine(
        _user,
        _requests,
        _isLoading,
        _isRefreshing,
        _isSigningOut,
        _isUploadingAvatar,
        _error
    ) { array ->
        val user = array[0] as AuthUser?
        val requests = array[1] as List<RoadRequest>
        val loading = array[2] as Boolean
        val refreshing = array[3] as Boolean
        val signingOut = array[4] as Boolean
        val uploadingAvatar = array[5] as Boolean
        val err = array[6] as String?

        val uid = user?.uid?.takeIf { it.isNotBlank() }
        ProfileUiState(
            user = user,
            createdRequests = if (uid == null) 0 else requests.count { it.authorId == uid },
            activeHelp = if (uid == null) {
                0
            } else {
                requests.count { it.helperId == uid && it.status == RequestStatus.IN_PROGRESS }
            },
            completedRequests = if (uid == null) {
                0
            } else {
                requests.count { request ->
                    request.status == RequestStatus.COMPLETED &&
                        (request.authorId == uid || request.helperId == uid)
                }
            },
            isLoading = loading,
            isRefreshing = refreshing,
            isSigningOut = signingOut,
            isUploadingAvatar = uploadingAvatar,
            error = err
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        ProfileUiState()
    )

    init {
        viewModelScope.launch { refreshRequestsUseCase() }
        viewModelScope.launch {
            getCurrentUserUseCase().collect { user ->
                _user.value = user
            }
        }
        viewModelScope.launch {
            getRequestsUseCase()
                .onStart {
                    _isLoading.value = true
                    _error.value = null
                }
                .collect { result ->
                    _isLoading.value = false
                    when (result) {
                        is AppResult.Success -> {
                            _requests.value = result.value
                            _error.value = null
                        }

                        is AppResult.Failure -> {
                            _error.value = result.error.toMessage()
                        }
                    }
                }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            _error.value = null
            when (val result = refreshRequestsUseCase()) {
                is AppResult.Success -> Unit
                is AppResult.Failure -> _error.value = result.error.toMessage()
            }
            _isRefreshing.value = false
        }
    }

    fun signOut() {
        if (_isSigningOut.value) return
        viewModelScope.launch {
            _isSigningOut.value = true
            try {
                signOutUseCase()
            } finally {
                _isSigningOut.value = false
            }
        }
    }

    fun onAvatarPicked(avatar: PickedAvatar) {
        if (_isUploadingAvatar.value) return
        viewModelScope.launch {
            _isUploadingAvatar.value = true
            _error.value = null
            try {
                when (val result = uploadAvatarUseCase(avatar.bytes, avatar.contentType)) {
                    is AppResult.Success -> Unit
                    is AppResult.Failure -> _error.value = result.error.toMessage()
                }
            } finally {
                _isUploadingAvatar.value = false
            }
        }
    }
}
