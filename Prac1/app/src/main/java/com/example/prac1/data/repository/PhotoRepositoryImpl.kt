package com.example.prac1.data.repository

import com.example.prac1.data.api.PhotoApi
import com.example.prac1.data.model.PhotoDto
import com.example.prac1.domain.model.Photo
import com.example.prac1.domain.repository.PhotoRepository

class PhotoRepositoryImpl(
    private val api: PhotoApi
) : PhotoRepository {

    override suspend fun getPhotos(): Result<List<Photo>> {
        return try {
            val response = api.getPhotos()
            Result.success(response.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun PhotoDto.toDomain() = Photo(
        id = id,
        author = author,
        width = width,
        height = height,
        url = url,
        downloadUrl = downloadUrl,
        thumbnailUrl = thumbnailUrl ?: "${url}?w=200"
    )
}
