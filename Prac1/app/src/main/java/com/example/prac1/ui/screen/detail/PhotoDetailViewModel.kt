package com.example.prac1.ui.screen.detail

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.webkit.MimeTypeMap
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prac1.domain.model.Photo
import com.example.prac1.domain.repository.PhotoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class PhotoDetailState(
    val isLoading: Boolean = true,
    val photo: Photo? = null,
    val error: String? = null
)

class PhotoDetailViewModel(
    private val repository: PhotoRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val photoId: String = checkNotNull(savedStateHandle["photoId"])
    private var currentPhoto: Photo? = null

    private val _state = MutableStateFlow(PhotoDetailState())
    val state: StateFlow<PhotoDetailState> = _state.asStateFlow()

    init {
        loadPhoto()
    }

    private fun loadPhoto() {
        viewModelScope.launch {
            _state.value = PhotoDetailState(isLoading = true)

            repository.getPhotos()
                .onSuccess { photos ->
                    val photo = photos.find { it.id == photoId }
                    if (photo != null) {
                        currentPhoto = photo
                        _state.value = PhotoDetailState(
                            isLoading = false,
                            photo = photo
                        )
                    } else {
                        _state.value = PhotoDetailState(
                            isLoading = false,
                            error = "Photo not found"
                        )
                    }
                }
                .onFailure { e ->
                    _state.value = PhotoDetailState(
                        isLoading = false,
                        error = e.message ?: "Unknown error"
                    )
                }
        }
    }

    fun createDownloadIntent(onIntentReady: (Intent) -> Unit) {
        val photo = currentPhoto ?: return

        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/jpeg"
                putExtra(Intent.EXTRA_TITLE, "photo_${photo.id}.jpg")
            }
        onIntentReady(intent)
    }

    fun savePhotoToDownloads(context: Context, uri: Uri, onResult: (Boolean) -> Unit) {
        val photo = currentPhoto ?: run {
            onResult(false)
            return
        }

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val url = java.net.URL(photo.downloadUrl)
                    url.openStream().use { input ->
                        context.contentResolver.openOutputStream(uri)?.use { output ->
                            input.copyTo(output)
                        } ?: throw Exception("Failed to open output stream")
                    }
                }
                onResult(true)
            } catch (e: Exception) {
                e.printStackTrace()
                onResult(false)
            }
        }
    }
}
