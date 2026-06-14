package com.mythica.creatures.ui.screens.collection

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mythica.creatures.domain.model.Creature
import com.mythica.creatures.ui.LocalLanguage
import com.mythica.creatures.ui.LocalStrings
import com.mythica.creatures.ui.components.CreaturePortrait
import com.mythica.creatures.ui.components.RarityBadge
import com.mythica.creatures.ui.theme.color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionScreen(
    onOpen: (Long) -> Unit,
    onCreate: () -> Unit,
    onBack: () -> Unit,
    viewModel: CollectionViewModel = hiltViewModel(),
) {
    val s = LocalStrings.current
    val lang = LocalLanguage.current
    val creatures by viewModel.creatures.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(s.myCollection) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreate) {
                Icon(Icons.Default.Add, contentDescription = null)
            }
        },
    ) { padding ->
        if (creatures.isEmpty()) {
            Box(Modifier.padding(padding).fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Text(s.emptyCollection, textAlign = TextAlign.Center, style = MaterialTheme.typography.titleLarge)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(creatures, key = { it.id }) { creature ->
                    CreatureCard(creature, lang) { onOpen(creature.id) }
                }
            }
        }
    }
}

@Composable
private fun CreatureCard(creature: Creature, lang: com.mythica.creatures.core.Language, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CreaturePortrait(
                genome = creature.genome,
                imageUrl = creature.imageUrl,
                modifier = Modifier.fillMaxWidth().aspectRatio(1f),
            )
            Text(creature.name, style = MaterialTheme.typography.titleLarge, maxLines = 1)
            RarityBadge(creature.genome.rarity.label(lang), creature.genome.rarity.color())
        }
    }
}
