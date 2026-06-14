package com.mythica.creatures.data.repository

import com.mythica.creatures.core.Language
import com.mythica.creatures.data.local.TaleEntity
import com.mythica.creatures.data.local.TalePageEntity
import com.mythica.creatures.data.local.TaleWithPages
import com.mythica.creatures.domain.model.Tale
import com.mythica.creatures.domain.model.TalePage
import com.mythica.creatures.domain.model.TaleTheme
import java.time.Instant

fun TaleWithPages.toDomain(): Tale = Tale(
    id = tale.id,
    creatureId = tale.creatureId,
    title = tale.title,
    theme = TaleTheme.valueOf(tale.theme),
    language = Language.fromCode(tale.language),
    pages = pages.sortedBy { it.idx }.map { TalePage(it.idx, it.text, it.illustrationPrompt, it.illustrationUrl) },
    aiEnriched = tale.aiEnriched,
    createdAt = Instant.parse(tale.createdAt),
)

fun Tale.toEntity(): TaleEntity = TaleEntity(
    id = id,
    creatureId = creatureId,
    title = title,
    theme = theme.name,
    language = language.code,
    aiEnriched = aiEnriched,
    createdAt = createdAt.toString(),
)

fun Tale.pageEntities(taleId: Long): List<TalePageEntity> = pages.map {
    TalePageEntity(
        taleId = taleId,
        idx = it.index,
        text = it.text,
        illustrationPrompt = it.illustrationPrompt,
        illustrationUrl = it.illustrationUrl,
    )
}
