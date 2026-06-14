package com.mythica.creatures

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mythica.creatures.ui.AppViewModel
import com.mythica.creatures.ui.LocalLanguage
import com.mythica.creatures.ui.LocalStrings
import com.mythica.creatures.ui.navigation.MythicaNavGraph
import com.mythica.creatures.ui.stringsFor
import com.mythica.creatures.ui.theme.MythicaTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val appViewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val language by appViewModel.language.collectAsStateWithLifecycle()
            MythicaTheme {
                CompositionLocalProvider(
                    LocalLanguage provides language,
                    LocalStrings provides stringsFor(language),
                ) {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        MythicaNavGraph(
                            currentLanguage = language,
                            onToggleLanguage = appViewModel::setLanguage,
                        )
                    }
                }
            }
        }
    }
}
