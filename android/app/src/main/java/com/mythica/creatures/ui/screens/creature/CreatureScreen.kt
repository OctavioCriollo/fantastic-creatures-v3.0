package com.mythica.creatures.ui.screens.creature

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.item
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mythica.creatures.domain.model.Creature
import com.mythica.creatures.domain.model.Tale
import com.mythica.creatures.domain.model.TaleTheme
import com.mythica.creatures.ui.LocalLanguage
import com.mythica.creatures.ui.LocalStrings
import com.mythica.creatures.ui.components.Chip
import com.mythica.creatures.ui.components.CreaturePortrait
import com.mythica.creatures.ui.components.RarityBadge
import com.mythica.creatures.ui.theme.color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatureScreen(
    onReadTale: (Long) -> Unit,
    onBack: () -> Unit,
    viewModel: CreatureViewModel = hiltViewModel(),
) {
    val s = LocalStrings.current
    val lang = LocalLanguage.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val creature = state.creature

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(creature?.name ?: s.appName) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
            )
        },
    ) { padding ->
        if (creature == null) {
            Column(Modifier.padding(padding).fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxWidth(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                CreaturePortrait(
                    genome = creature.genome,
                    imageUrl = creature.imageUrl,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                )
            }
            item { CreatureHeader(creature, lang) }
            item {
                Text(creature.story, style = MaterialTheme.typography.bodyLarge)
            }
            item { AbilitiesSection(creature, s.abilities) }
            item {
                Section(s.personality) { Text(creature.personality, style = MaterialTheme.typography.bodyMedium) }
            }
            item { Certificate(creature, s.certificate) }

            // Tales
            item {
                Text(s.tales, style = MaterialTheme.typography.headlineMedium)
            }
            item { ThemePicker(creating = state.creatingTale, label = if (state.creatingTale) s.creatingTale else s.chooseTheme, lang = lang, onPick = viewModel::createTale) }
            if (state.tales.isEmpty() && !state.creatingTale) {
                item { Text(s.noTales, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)) }
            }
            items(state.tales, key = { it.id }) { tale ->
                TaleRow(tale, lang) { onReadTale(tale.id) }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun CreatureHeader(creature: Creature, lang: com.mythica.creatures.core.Language) {
    val s = LocalStrings.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(creature.species, style = MaterialTheme.typography.titleLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RarityBadge(creature.genome.rarity.label(lang), creature.genome.rarity.color())
            Chip("${creature.genome.element.emoji} ${creature.genome.element.label(lang)}")
            Chip("⚡ ${creature.genome.powerTier}/5")
            Chip("${s.minted} #${creature.mintNumber}")
        }
    }
}

@Composable
private fun AbilitiesSection(creature: Creature, title: String) {
    Section(title) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            creature.abilities.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        content()
    }
}

@Composable
private fun Certificate(creature: Creature, title: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            Text("Sigil: ${creature.genome.sigil}", fontWeight = FontWeight.Bold)
            Text("Life ${creature.genome.lifeNumber} · Name ${creature.genome.nameNumber}")
            Text(if (creature.aiEnriched) "✦ AI" else "✧ Offline", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun ThemePicker(
    creating: Boolean,
    label: String,
    lang: com.mythica.creatures.core.Language,
    onPick: (TaleTheme) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (creating) CircularProgressIndicator(modifier = Modifier.height(20.dp))
            Text(label, style = MaterialTheme.typography.titleLarge)
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TaleTheme.entries.forEach { theme ->
                Card(modifier = Modifier.clickable(enabled = !creating) { onPick(theme) }) {
                    Text(
                        "${theme.emoji} ${theme.label(lang)}",
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun TaleRow(tale: Tale, lang: com.mythica.creatures.core.Language, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(tale.theme.emoji, style = MaterialTheme.typography.headlineMedium)
            Column {
                Text(tale.title, style = MaterialTheme.typography.titleLarge)
                Text("${tale.theme.label(lang)} · ${tale.pages.size} pp.", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
