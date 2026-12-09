package com.example.charactercatalog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import com.example.charactercatalog.ui.navigation.AppNavigation
import com.example.charactercatalog.ui.theme.CharacterCatalogTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        val model = androidx.lifecycle.ViewModelProvider(this, (application as CatalogApplication).container.factory)[com.example.charactercatalog.ui.viewmodel.CatalogViewModel::class.java]
        setContent { CharacterCatalogTheme { AppNavigation(model) } }
    }
}
