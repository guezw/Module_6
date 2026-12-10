package com.example.prac1.data.api

import com.example.prac1.data.model.PhotoDto
import retrofit2.http.GET

interface PhotoApi {
    @GET("v2/list")
    suspend fun getPhotos(): List<PhotoDto>
}
