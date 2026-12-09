package com.example.charactercatalog.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.charactercatalog.ui.theme.SubtleText

@Composable
fun SettingsScreen() {
    Column(Modifier.fillMaxSize().padding(22.dp)) {
        SectionLabel("Информация о проекте")
        Spacer(Modifier.height(8.dp))
        Text("О приложении", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(8.dp))
        Text("Практика «Локальное хранение данных»", color = SubtleText)
        Spacer(Modifier.height(28.dp))
        Card(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("✦  CHARACTER ATLAS", color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text("Каталог героев мультивселенной", style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold)
                Text("Учебное Android-приложение на Kotlin и Jetpack Compose. " +
                    "Данные загружаются из Rick and Morty API через Retrofit.", color = SubtleText)
                HorizontalDivider()
                Text("Архитектура: MVVM, Clean Architecture")
                Text("Навигация: Navigation Compose")
                Text("Списки: LazyColumn")
                Text("Экраны: каталог, детали, избранное, о приложении")
            }
        }
    }
}
