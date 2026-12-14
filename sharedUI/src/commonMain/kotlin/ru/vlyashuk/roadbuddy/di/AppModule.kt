package ru.vlyashuk.roadbuddy.di

import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import ru.vlyashuk.roadbuddy.data.connectivity.ConnectivityObserver
import ru.vlyashuk.roadbuddy.data.connectivity.createConnectivityObserver
import ru.vlyashuk.roadbuddy.data.local.database.AppDatabase
import ru.vlyashuk.roadbuddy.data.push.PushTokenRegistrar
import ru.vlyashuk.roadbuddy.data.push.PushTokenRemoteDataSource
import ru.vlyashuk.roadbuddy.data.local.database.getDatabaseBuilder
import ru.vlyashuk.roadbuddy.data.local.database.getRoomDatabase
import ru.vlyashuk.roadbuddy.data.sync.RequestsSyncer
import ru.vlyashuk.roadbuddy.data.remote.auth.RemoteAuthDataSource
import ru.vlyashuk.roadbuddy.data.remote.firestore.FirestoreRequestRemoteDataSource
import ru.vlyashuk.roadbuddy.data.remote.firestore.RoadRequestRemoteDataSource
import ru.vlyashuk.roadbuddy.data.repository.AuthRepositoryImpl
import ru.vlyashuk.roadbuddy.data.repository.RoadRequestRepositoryImpl
import ru.vlyashuk.roadbuddy.domain.repository.AuthRepository
import ru.vlyashuk.roadbuddy.domain.repository.RoadRequestRepository
import ru.vlyashuk.roadbuddy.domain.usecase.CreateRequestUseCase
import ru.vlyashuk.roadbuddy.domain.usecase.DeleteRequestUseCase
import ru.vlyashuk.roadbuddy.domain.usecase.DeleteResponseUseCase
import ru.vlyashuk.roadbuddy.domain.usecase.GetMyRequestsUseCase
import ru.vlyashuk.roadbuddy.domain.usecase.GetRequestByIdUseCase
import ru.vlyashuk.roadbuddy.domain.usecase.GetRequestsPageUseCase
import ru.vlyashuk.roadbuddy.domain.usecase.GetRequestsUseCase
import ru.vlyashuk.roadbuddy.domain.usecase.GetResponsesUseCase
import ru.vlyashuk.roadbuddy.domain.usecase.ObserveRequestsPageUseCase
import ru.vlyashuk.roadbuddy.domain.usecase.RefreshRequestUseCase
import ru.vlyashuk.roadbuddy.domain.usecase.RefreshRequestsUseCase
import ru.vlyashuk.roadbuddy.domain.usecase.RespondToRequestUseCase
import ru.vlyashuk.roadbuddy.domain.usecase.SelectHelperUseCase
import ru.vlyashuk.roadbuddy.domain.usecase.UpdateRequestStatusUseCase
import ru.vlyashuk.roadbuddy.domain.usecase.UpdateRequestUseCase
import ru.vlyashuk.roadbuddy.domain.usecase.auth.GetCurrentUserUseCase
import ru.vlyashuk.roadbuddy.domain.usecase.auth.ResetPasswordUseCase
import ru.vlyashuk.roadbuddy.domain.usecase.auth.SignInUseCase
import ru.vlyashuk.roadbuddy.domain.usecase.auth.SignOutUseCase
import ru.vlyashuk.roadbuddy.domain.usecase.auth.SignUpUseCase
import ru.vlyashuk.roadbuddy.domain.usecase.auth.UploadAvatarUseCase
import ru.vlyashuk.roadbuddy.presentation.activehelp.ActiveHelpViewModel
import ru.vlyashuk.roadbuddy.presentation.create.CreateViewModel
import ru.vlyashuk.roadbuddy.presentation.details.DetailsViewModel
import ru.vlyashuk.roadbuddy.presentation.edit.EditViewModel
import ru.vlyashuk.roadbuddy.presentation.history.HistoryViewModel
import ru.vlyashuk.roadbuddy.presentation.home.HomeViewModel
import ru.vlyashuk.roadbuddy.presentation.login.LoginViewModel
import ru.vlyashuk.roadbuddy.presentation.map.RequestsMapViewModel
import ru.vlyashuk.roadbuddy.presentation.myrequests.MyRequestsViewModel
import ru.vlyashuk.roadbuddy.presentation.profile.ProfileViewModel
import ru.vlyashuk.roadbuddy.presentation.register.RegisterViewModel
import ru.vlyashuk.roadbuddy.presentation.session.SessionViewModel

val appModule = module {

    // Firestore
    single<RoadRequestRemoteDataSource> { FirestoreRequestRemoteDataSource() }
    // Room
    single<AppDatabase> { getRoomDatabase(getDatabaseBuilder()) }
    single { get<AppDatabase>().roadRequestDao() }
    single<ConnectivityObserver> { createConnectivityObserver() }
    single { RequestsSyncer(get(), get(), get()) }
    single { PushTokenRemoteDataSource() }
    single { PushTokenRegistrar(get(), get()) }

    // Repository
    single<RoadRequestRepository> {
        RoadRequestRepositoryImpl(get(), get(), get())
    }
    single { RemoteAuthDataSource() }
    single<AuthRepository> { AuthRepositoryImpl(get()) }

    // UseCase
    factoryOf(::GetRequestsUseCase)
    factoryOf(::GetRequestsPageUseCase)
    factoryOf(::ObserveRequestsPageUseCase)
    factoryOf(::GetMyRequestsUseCase)
    factoryOf(::CreateRequestUseCase)
    factoryOf(::GetRequestByIdUseCase)
    factoryOf(::UpdateRequestUseCase)
    factoryOf(::UpdateRequestStatusUseCase)
    factoryOf(::DeleteRequestUseCase)
    factoryOf(::RefreshRequestsUseCase)
    factoryOf(::RefreshRequestUseCase)
    factoryOf(::GetResponsesUseCase)
    factoryOf(::RespondToRequestUseCase)
    factoryOf(::SelectHelperUseCase)
    factoryOf(::DeleteResponseUseCase)
    factoryOf(::SignInUseCase)
    factoryOf(::SignUpUseCase)
    factoryOf(::SignOutUseCase)
    factoryOf(::GetCurrentUserUseCase)
    factoryOf(::ResetPasswordUseCase)
    factoryOf(::UploadAvatarUseCase)

    // ViewModel
    viewModelOf(::SessionViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::RegisterViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::MyRequestsViewModel)
    viewModelOf(::ActiveHelpViewModel)
    viewModelOf(::HistoryViewModel)
    viewModelOf(::ProfileViewModel)
    viewModelOf(::CreateViewModel)
    viewModel { (requestId: String) ->
        DetailsViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get(), requestId)
    }
    viewModel { (requestId: String) ->
        EditViewModel(get(), get(), get(), requestId)
    }
    viewModel { (centerLat: Double, centerLon: Double, radiusKm: Double) ->
        RequestsMapViewModel(get(), get(), centerLat, centerLon, radiusKm)
    }
}