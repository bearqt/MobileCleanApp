package com.example.cleanapp.di

import com.example.data.network.ApiService
import com.example.data.repository.ListRepositoryImpl
import com.example.domain.repository.ListRepository
import com.example.cleanapp.details.vm.DetailsViewModel
import com.example.cleanapp.main.vm.MainViewModel
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit

val appModule = module {
    // ViewModels
    viewModel { MainViewModel(listRepository = get()) }
    //viewModel { params ->
    //    DetailsViewModel(savedStateHandle = params.get())
    //}


    single<ApiService> {
        val contentType = "application/json".toMediaType()
        val json = Json {
            ignoreUnknownKeys = true
        }

        Retrofit.Builder()
            .baseUrl("https://api.thecatapi.com/")
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(ApiService::class.java)
    }

    // Repository
    single<ListRepository> {
        ListRepositoryImpl(apiService = get())
    }
}