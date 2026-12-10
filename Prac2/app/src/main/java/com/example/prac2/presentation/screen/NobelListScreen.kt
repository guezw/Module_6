package com.example.prac2.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prac2.presentation.viewmodel.FavoriteEvent
import com.example.prac2.presentation.viewmodel.NobelListState
import com.example.prac2.presentation.viewmodel.NobelListViewModel
import com.example.prac2.presentation.viewmodel.NobelListViewModelFactory
import com.example.prac2.presentation.viewmodel.NobelPrizeUiModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NobelListScreen(
    onLaureateClick: (String) -> Unit,
    viewModel: NobelListViewModel
) {
    val state by viewModel.state.collectAsState()
    val favoriteEvent by viewModel.favoriteEvent.collectAsState(initial = null)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(favoriteEvent) {
        favoriteEvent?.let { event ->
            val message = when (event) {
                is FavoriteEvent.Success -> event.message
                is FavoriteEvent.Error -> event.message
            }
            val result = snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Нобелевские премии") }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (state) {
                is NobelListState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                is NobelListState.Success -> {
                    val prizes = (state as NobelListState.Success).prizes
                    NobelPrizesList(
                        prizes = prizes,
                        onLaureateClick = onLaureateClick,
                        onToggleFavorite = { prizeId, isFavorite ->
                            viewModel.toggleFavorite(prizeId, isFavorite)
                        }
                    )
                }
                is NobelListState.Error -> {
                    ErrorContent(
                        message = (state as NobelListState.Error).message,
                        onRetry = { viewModel.loadNobelPrizes() }
                    )
                }
            }
        }
    }
}

@Composable
fun NobelPrizesList(
    prizes: List<NobelPrizeUiModel>,
    onLaureateClick: (String) -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(prizes) { prize ->
            PrizeCard(
                prize = prize,
                onLaureateClick = onLaureateClick,
                onToggleFavorite = onToggleFavorite
            )
        }
    }
}

@Composable
fun PrizeCard(
    prize: NobelPrizeUiModel,
    onLaureateClick: (String) -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${prize.year} • ${prize.categoryDisplayName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(
                    onClick = { onToggleFavorite(prize.id, prize.isFavorite) }
                ) {
                    Icon(
                        imageVector = if (prize.isFavorite) {
                            Icons.Default.Favorite
                        } else {
                            Icons.Default.FavoriteBorder
                        },
                        contentDescription = if (prize.isFavorite) "Убрать из избранного" else "Добавить в избранное",
                        tint = if (prize.isFavorite) {
                            Color.Red
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            prize.laureates.forEach { laureate ->
                LaureateItem(
                    laureate = laureate,
                    onClick = { onLaureateClick(laureate.id) }
                )
                if (laureate != prize.laureates.last()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun LaureateItem(
    laureate: com.example.prac2.presentation.viewmodel.LaureateUiModel,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = laureate.fullName.first().toString(),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = laureate.fullName,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            if (!laureate.motivation.isNullOrBlank()) {
                Text(
                    text = laureate.motivation.take(100).let {
                        if (laureate.motivation.length > 100) "$it..." else it
                    },
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun ErrorContent(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Ошибка: $message",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text("Повторить")
        }
    }
}
