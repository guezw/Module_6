package com.example.prac1

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.compose.rememberNavController
import com.example.prac1.ui.navigation.PhotoNavHost
import com.example.prac1.ui.theme.Prac1Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            Prac1Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PhotoAppContent()
                }
            }
        }
    }
}

@SuppressLint("VisibleForTests")
@Composable
fun PhotoAppContent() {
    val navController = rememberNavController()
    val app = LocalContext.current.applicationContext as? PhotoApp ?: return

    val photoListViewModel = remember {
        app.createPhotoListViewModel()
    }

    val photoDetailViewModelFactory: (String) -> ViewModel = remember {
        { photoId ->
            val savedStateHandle = SavedStateHandle(mapOf("photoId" to photoId))
            app.createPhotoDetailViewModel(savedStateHandle)
        }
    }

    PhotoNavHost(
        navController = navController,
        photoListViewModel = photoListViewModel,
        photoDetailViewModelFactory = photoDetailViewModelFactory
    )
}
