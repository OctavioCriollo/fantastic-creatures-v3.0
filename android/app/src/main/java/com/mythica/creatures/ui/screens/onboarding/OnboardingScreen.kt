package com.mythica.creatures.ui.screens.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mythica.creatures.core.Language
import com.mythica.creatures.ui.LocalStrings

@Composable
fun OnboardingScreen(
    currentLanguage: Language,
    onToggleLanguage: (Language) -> Unit,
    onCreate: () -> Unit,
    onCollection: () -> Unit,
) {
    val s = LocalStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = currentLanguage == Language.ES,
                onClick = { onToggleLanguage(Language.ES) },
                label = { Text("ES") },
            )
            FilterChip(
                selected = currentLanguage == Language.EN,
                onClick = { onToggleLanguage(Language.EN) },
                label = { Text("EN") },
            )
        }
        Spacer(Modifier.height(32.dp))
        Text("✨", fontSize = 64.sp)
        Spacer(Modifier.height(16.dp))
        Text(s.appName, style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(8.dp))
        Text(s.tagline, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Text(
            s.onboardingSubtitle,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
        )
        Spacer(Modifier.height(48.dp))
        Button(onClick = onCreate, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text(s.begin, style = MaterialTheme.typography.labelLarge)
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onCollection, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text(s.myCollection, style = MaterialTheme.typography.labelLarge)
        }
    }
}
