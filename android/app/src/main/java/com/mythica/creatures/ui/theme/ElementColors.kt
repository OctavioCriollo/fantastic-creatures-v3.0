package com.mythica.creatures.ui.theme

import androidx.compose.ui.graphics.Color
import com.mythica.creatures.domain.model.Element
import com.mythica.creatures.domain.model.Rarity

/** Each element drives a distinct palette used by sigil art, chips and badges. */
fun Element.colors(): Pair<Color, Color> = when (this) {
    Element.FIRE -> Color(0xFFFF7A45) to Color(0xFFFFC15E)
    Element.WATER -> Color(0xFF3FA7FF) to Color(0xFF7DE2D1)
    Element.EARTH -> Color(0xFF6FBF73) to Color(0xFFC9E29B)
    Element.AIR -> Color(0xFF9DB4FF) to Color(0xFFE7ECFF)
    Element.AETHER -> Color(0xFFB388FF) to Color(0xFFFFD86B)
}

fun Rarity.color(): Color = when (this) {
    Rarity.COMMON -> Color(0xFF9E9E9E)
    Rarity.UNCOMMON -> Color(0xFF66BB6A)
    Rarity.RARE -> Color(0xFF42A5F5)
    Rarity.EPIC -> Color(0xFFAB47BC)
    Rarity.LEGENDARY -> Color(0xFFFFA726)
    Rarity.MYTHIC -> Color(0xFFFF5252)
}
