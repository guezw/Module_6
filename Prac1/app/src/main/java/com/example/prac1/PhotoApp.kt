package com.example.prac1

import android.app.Application
import com.example.prac1.data.api.PhotoApi
import com.example.prac1.data.repository.PhotoRepositoryImpl
import com.example.prac1.domain.repository.PhotoRepository
import com.example.prac1.ui.screen.detail.PhotoDetailViewModel
import com.example.prac1.ui.screen.list.PhotoListViewModel
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import androidx.lifecycle.SavedStateHandle
import java.util.concurrent.TimeUnit

class PhotoApp : Application() {

    private val retrofit by lazy {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl("https://picsum.photos/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private val photoApi: PhotoApi by lazy {
        retrofit.create(PhotoApi::class.java)
    }

    private val photoRepository: PhotoRepository by lazy {
        PhotoRepositoryImpl(photoApi)
    }

    fun createPhotoListViewModel(): PhotoListViewModel {
        return PhotoListViewModel(photoRepository)
    }

    fun createPhotoDetailViewModel(savedStateHandle: SavedStateHandle): PhotoDetailViewModel {
        return PhotoDetailViewModel(photoRepository, savedStateHandle)
    }

    companion object {
        lateinit var instance: PhotoApp
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }
}
