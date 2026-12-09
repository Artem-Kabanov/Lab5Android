package com.example.charactercatalog.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.charactercatalog.domain.CharacterFilters

@Composable
fun FilterScreen(initial: CharacterFilters, onBack: () -> Unit, onApply: (CharacterFilters) -> Unit) {
    var name by rememberSaveable { mutableStateOf(initial.name) }
    var status by rememberSaveable { mutableStateOf(initial.status) }
    var gender by rememberSaveable { mutableStateOf(initial.gender) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onBack) { Text("Назад") }
        Text("Фильтры", style = MaterialTheme.typography.headlineLarge)
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Имя на английском (Rick, Morty)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        FilterChoice("Статус", status, listOf("" to "Все", "alive" to "Жив", "dead" to "Мёртв", "unknown" to "Неизвестно")) { status = it }
        FilterChoice("Пол", gender, listOf("" to "Все", "male" to "Мужской", "female" to "Женский", "genderless" to "Без пола", "unknown" to "Неизвестно")) { gender = it }
        OutlinedButton(onClick = { name = ""; status = ""; gender = "" }, modifier = Modifier.fillMaxWidth()) { Text("Сбросить") }
        Button(onClick = { onApply(CharacterFilters(name, status, gender)) }, modifier = Modifier.fillMaxWidth()) { Text("Готово") }
    }
}
@Composable
private fun FilterChoice(title: String, selected: String, options: List<Pair<String, String>>, onSelect: (String) -> Unit) {
    Text(title, style = MaterialTheme.typography.titleMedium)
    options.forEach { (value, label) ->
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            RadioButton(selected = selected == value, onClick = { onSelect(value) })
            TextButton(onClick = { onSelect(value) }) { Text(label) }
        }
    }
}
