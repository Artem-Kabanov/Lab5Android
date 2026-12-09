package com.example.charactercatalog.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.charactercatalog.ui.theme.SubtleText
import com.example.charactercatalog.ui.viewmodel.CatalogViewModel

@Composable
fun EmptyState(title: String, subtitle: String) {
    Box(Modifier.fillMaxSize().padding(28.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("✦", style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(subtitle, color = SubtleText)
        }
    }
}

@Composable
fun FavoritesScreen(viewModel: CatalogViewModel, onCharacterClick: (Int) -> Unit) {
    val favorites by viewModel.favorites.collectAsStateWithLifecycle(initialValue = emptyList())
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = 22.dp, vertical = 24.dp)) {
            SectionLabel("Твоя коллекция")
            Spacer(Modifier.height(8.dp))
            Text("Избранное", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(6.dp))
            Text("Сохраняй любимых персонажей", color = SubtleText)
        }
        if (favorites.isEmpty()) {
            EmptyState("Пока здесь пусто", "Нажми на сердечко у героя в каталоге")
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(favorites, key = { it.id }) { character ->
                    CharacterCard(character, true, { onCharacterClick(character.id) }) {
                        viewModel.toggleFavorite(character.id)
                    }
                }
            }
        }
    }
}
