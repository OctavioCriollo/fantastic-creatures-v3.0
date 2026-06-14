package com.mythica.creatures.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mythica.creatures.domain.model.Genome
import com.mythica.creatures.ui.theme.colors
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * A unique, deterministic "sigil portrait" generated purely from the genome seed. Used whenever a
 * real AI image is unavailable, so every creature always has a distinct visual identity — for free,
 * offline, instantly. Same genome → same sigil, reinforcing the destiny theme.
 */
@Composable
fun SigilArt(genome: Genome, modifier: Modifier = Modifier) {
    val (c1, c2) = genome.element.colors()
    Box(modifier = modifier.clip(RoundedCornerShape(24.dp)), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(brush = Brush.verticalGradient(listOf(c1.copy(alpha = 0.35f), c2.copy(alpha = 0.15f))))
            val rng = Random(genome.seed)
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = min(size.width, size.height) / 2.4f
            val petals = 5 + genome.lifeNumber
            val rings = 2 + genome.powerTier
            for (ring in 1..rings) {
                val r = radius * ring / rings
                val phase = rng.nextFloat() * 6.283f
                for (i in 0 until petals) {
                    val a = phase + i * (6.283f / petals)
                    val p = Offset(center.x + r * cos(a), center.y + r * sin(a))
                    val dotR = (radius / 10f) * (1f - ring.toFloat() / (rings + 1))
                    drawCircle(
                        color = lerp(c1, c2, ring.toFloat() / rings).copy(alpha = 0.85f),
                        radius = dotR.coerceAtLeast(3f),
                        center = p,
                    )
                }
            }
            drawCircle(color = c2.copy(alpha = 0.9f), radius = radius / 6f, center = center)
        }
        Text(text = genome.element.emoji, fontSize = 40.sp)
    }
}

private fun lerp(a: Color, b: Color, t: Float): Color = Color(
    red = a.red + (b.red - a.red) * t,
    green = a.green + (b.green - a.green) * t,
    blue = a.blue + (b.blue - a.blue) * t,
    alpha = 1f,
)
