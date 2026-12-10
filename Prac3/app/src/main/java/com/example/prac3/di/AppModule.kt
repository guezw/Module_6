package com.example.prac3.di

import android.app.Application
import com.example.prac3.data.local.DataStoreManager
import com.example.prac3.data.remote.KtorApi
import com.example.prac3.data.repository.AuthRepositoryImpl
import com.example.prac3.domain.repository.AuthRepository
import com.example.prac3.domain.usecase.*
import com.example.prac3.presentation.screens.detail.UserDetailViewModel
import com.example.prac3.presentation.screens.login.LoginViewModel
import com.example.prac3.presentation.screens.users.UsersViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    single { DataStoreManager(androidContext()) }

    single { KtorApi() }

    single<AuthRepository> {
        AuthRepositoryImpl(
            api = get(),
            dataStore = get()
        )
    }

    single { LoginUseCase(get()) }
    single { GetUsersUseCase(get()) }
    single { GetUserDetailUseCase(get()) }
    single { LogoutUseCase(get()) }
    single { SaveTokenUseCase(get()) }
    single { GetTokenUseCase(get()) }

    viewModel {
        LoginViewModel(
            loginUseCase = get(),
            saveTokenUseCase = get(),
            getTokenUseCase = get()
        )
    }

    viewModel {
        UsersViewModel(
            getUsersUseCase = get(),
            getTokenUseCase = get()
        )
    }

    viewModel { (userId: Int) ->
        UserDetailViewModel(
            getUserDetailUseCase = get(),
            getTokenUseCase = get(),
            userId = userId
        )
    }
}
