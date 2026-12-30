package dev.fckplay.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.fckplay.model.RepoIndex
import dev.fckplay.network.RepoClient

/**
 * Экран каталога: список приложений из f_ckplay.json.
 * Для MVP — простой LazyColumn карточек.
 */
@Composable
fun AppCatalogScreen(
    indexUrl: String,
    downloadsDir: java.io.File,
    onAppClick: (dev.fckplay.model.AppEntry) -> Unit
) {
    var state by remember { mutableStateOf<UiState>(UiState.Loading) }

    LaunchedEffect(indexUrl) {
        val client = RepoClient()
        val result = if (indexUrl.startsWith("file://")) {
            val path = java.net.URI(indexUrl).path
            val text = java.io.File(path).readText(Charsets.UTF_8)
            try {
                val index = kotlinx.serialization.json.Json.decodeFromString<dev.fckplay.model.RepoIndex>(text)
                UiState.Success(index)
            } catch (e: Exception) {
                UiState.Error(e)
            }
        } else {
            try {
                val index = client.fetchIndex(indexUrl).getOrThrow()
                UiState.Success(index)
            } catch (e: Exception) {
                UiState.Error(e)
            }
        }
        state = result
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("F_ck Play") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1A5B94))
            )
        },
        bottomBar = {
            BottomNavigationBar(selected = "Категории", onSelect = { /* заглушка */ })
        }
    ) { paddingValues ->
        when (state) {
            UiState.Loading -> Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            is UiState.Error -> Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Text("Ошибка: ${state.throwable?.message ?: "неизвестно"}")
            }

            is UiState.Success -> {
                val index = (state as UiState.Success).index
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(index.apps.size) { i ->
                        val app = index.apps[i]
                        AppCard(app = app, onClick = { onAppClick(app) })
                    }
                }
            }
        }
    }
}

@Composable
private fun AppCard(
    app: dev.fckplay.model.AppEntry,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(64.dp).background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(app.name.take(1), style = MaterialTheme.typography.headlineSmall, color = Color.White)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(app.name, style = MaterialTheme.typography.titleMedium)
                Text(app.version, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(app.description, maxLines = 2, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF84BF3F))
            ) {
                Text("Установить")
            }
        }
    }
}

@Composable
private fun BottomNavigationBar(
    selected: String,
    onSelect: (String) -> Unit
) {
    val items = listOf("Категории", "Новое", "Избранное", "Обновления", "Настройки")
    NavigationBar(containerColor = Color.White, contentColor = Color.Gray) {
        items.forEach { label ->
            val isSelected = label == selected
            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = when (label) {
                            "Категории" -> androidx.compose.material.icons.Icons.Rounded.Category
                            "Новое" -> androidx.compose.material.icons.Icons.Rounded.NewReleases
                            "Избранное" -> androidx.compose.material.icons.Icons.Rounded.FavoriteBorder
                            "Обновления" -> androidx.compose.material.icons.Icons.Rounded.SystemUpdate
                            "Настройки" -> androidx.compose.material.icons.Icons.Rounded.Settings
                            else -> androidx.compose.material.icons.Icons.Rounded.Category
                        },
                        contentDescription = label
                    )
                },
                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                selected = isSelected,
                onClick = { onSelect(label) },
                alwaysShowLabel = true
            )
        }
    }
}

private sealed interface UiState {
    data object Loading : UiState
    data class Error(val throwable: Throwable?) : UiState
    data class Success(val index: dev.fckplay.model.RepoIndex) : UiState
}