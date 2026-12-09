package com.example.charactercatalog.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.charactercatalog.domain.Character
import com.example.charactercatalog.ui.theme.*

@Composable
fun CharacterDetailScreen(
    character: Character,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 16.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
            }
            Text("Профиль персонажа", modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (isFavorite) "Убрать из избранного" else "В избранное",
                    tint = if (isFavorite) Color(0xFFFF899A) else Color.White
                )
            }
        }
        Box(Modifier.fillMaxWidth().padding(horizontal = 22.dp).height(244.dp)) {
            CharacterAvatar(character, Modifier.fillMaxSize(), large = true)
            Box(
                modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
                    .clip(CircleShape).background(Ink.copy(alpha = 0.92f))
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) { StatusPill(character.status) }
        }
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp).padding(top = 22.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            SectionLabel("ПЕРСОНАЖ #${character.id.toString().padStart(3, '0')}")
            Text(character.name, style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold)
            Text(character.description, style = MaterialTheme.typography.bodyLarge, color = SubtleText)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            SectionLabel("Характеристики")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                InfoTile("Вид", character.species, Modifier.weight(1f))
                InfoTile("Пол", character.gender, Modifier.weight(1f))
            }
            InfoTile("Происхождение", character.origin, Modifier.fillMaxWidth())
            InfoTile("Последнее местоположение", character.location, Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                InfoTile("Эпизодов", character.episodes.toString(), Modifier.weight(1f))
                InfoTile("Идентификатор", "#${character.id}", Modifier.weight(1f))
            }
            Text("Данные демонстрационные · без запросов к API", color = SubtleText,
                style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun InfoTile(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard)) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = SubtleText)
            Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
        }
    }
}
