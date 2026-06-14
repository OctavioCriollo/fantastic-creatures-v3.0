package com.mythica.creatures.data.generation

import com.mythica.creatures.core.Language
import com.mythica.creatures.domain.generation.CreatureNarrator
import com.mythica.creatures.domain.generation.Narration
import com.mythica.creatures.domain.model.Archetype
import com.mythica.creatures.domain.model.Element
import com.mythica.creatures.domain.model.Genome
import com.mythica.creatures.domain.model.InvocationRequest
import kotlin.random.Random
import javax.inject.Inject

/**
 * Deterministic, offline, free creature generator. Given the same genome it always produces the
 * same creature — reinforcing the "destiny" theme. This is what lets Mythica work with no API key
 * and no network, fixing the original's flaw of spending money on every generation before payment.
 */
class ProceduralNarrator @Inject constructor() : CreatureNarrator {

    override val enriches = false

    override suspend fun narrate(
        request: InvocationRequest,
        genome: Genome,
        language: Language,
    ): Narration {
        val rng = Random(genome.seed)
        val es = language == Language.ES

        val prefixes = mapOf(
            Element.FIRE to listOf("Ember", "Pyra", "Sol", "Brasa", "Ígnar"),
            Element.WATER to listOf("Nerei", "Marea", "Ondina", "Glaucio", "Coral"),
            Element.EARTH to listOf("Terro", "Musgo", "Geo", "Roca", "Bríon"),
            Element.AIR to listOf("Zéfiro", "Nimbo", "Aura", "Vento", "Cirro"),
            Element.AETHER to listOf("Astra", "Lumen", "Velo", "Nyx", "Éter"),
        )
        val suffixes = listOf("lion", "nara", "vel", "thys", "mir", "queta", "dora", "fin", "luz")
        val name = prefixes.getValue(genome.element).random(rng) + suffixes.random(rng)
        val species = "${genome.archetype.label(language)} · ${genome.element.label(language)}"

        val appearanceEs = mapOf(
            Element.FIRE to "escamas que brillan como ascuas y una crin de chispas suaves",
            Element.WATER to "una piel nacarada que cambia de color como las olas al atardecer",
            Element.EARTH to "un pelaje de musgo tibio y pequeñas flores que crecen en su lomo",
            Element.AIR to "plumas livianas como nubes y ojos del color del cielo claro",
            Element.AETHER to "un cuerpo translúcido salpicado de estrellitas que titilan",
        )
        val appearanceEn = mapOf(
            Element.FIRE to "scales that glow like embers and a mane of gentle sparks",
            Element.WATER to "pearly skin that shifts color like waves at sunset",
            Element.EARTH to "warm mossy fur with tiny flowers growing along its back",
            Element.AIR to "feathers as light as clouds and eyes the color of clear sky",
            Element.AETHER to "a translucent body sprinkled with twinkling little stars",
        )
        val abilitiesEs = mapOf(
            Element.FIRE to listOf("Encender faroles con un soplo", "Mantener calientes las noches frías", "Dibujar formas con chispas"),
            Element.WATER to listOf("Calmar tormentas con una canción", "Hablar con los peces", "Hacer llover flores"),
            Element.EARTH to listOf("Hacer crecer un jardín en un instante", "Encontrar tesoros bajo tierra", "Dormir montañas inquietas"),
            Element.AIR to listOf("Volar llevándote de la mano", "Susurrar secretos del viento", "Cambiar el rumbo de las cometas"),
            Element.AETHER to listOf("Pintar sueños mientras duermes", "Guardar recuerdos en estrellas", "Abrir puertas a lugares imposibles"),
        )
        val abilitiesEn = mapOf(
            Element.FIRE to listOf("Light lanterns with a single breath", "Keep cold nights warm", "Draw shapes out of sparks"),
            Element.WATER to listOf("Calm storms with a song", "Talk to the fish", "Make it rain flowers"),
            Element.EARTH to listOf("Grow a garden in an instant", "Find treasures underground", "Lull restless mountains to sleep"),
            Element.AIR to listOf("Fly while holding your hand", "Whisper secrets of the wind", "Steer the path of kites"),
            Element.AETHER to listOf("Paint dreams while you sleep", "Keep memories inside stars", "Open doors to impossible places"),
        )
        val temperamentEs = mapOf(
            Archetype.GUARDIAN to "protectora y serena, siempre vigilando que estés a salvo",
            Archetype.TRICKSTER to "juguetona y traviesa, le encanta esconder tus juguetes para reír contigo",
            Archetype.SAGE to "curiosa y sabia, conoce historias de cuando el mundo era joven",
            Archetype.WANDERER to "aventurera e inquieta, sueña con mostrarte tierras lejanas",
            Archetype.DREAMER to "soñadora y tierna, le gusta mirar las nubes a tu lado",
            Archetype.WARRIOR to "valiente y leal, jamás te dejaría enfrentar un miedo a solas",
            Archetype.HEALER to "amable y cálida, sabe curar tristezas con un abrazo",
            Archetype.SHAPESHIFTER to "misteriosa y cambiante, nunca se ve igual dos días seguidos",
            Archetype.SOVEREIGN to "noble y orgullosa, te trata como a la realeza que eres para ella",
        )
        val temperamentEn = mapOf(
            Archetype.GUARDIAN to "protective and calm, always watching over you",
            Archetype.TRICKSTER to "playful and mischievous, loves hiding your toys to giggle with you",
            Archetype.SAGE to "curious and wise, knows tales from when the world was young",
            Archetype.WANDERER to "adventurous and restless, dreams of showing you faraway lands",
            Archetype.DREAMER to "dreamy and tender, loves watching clouds by your side",
            Archetype.WARRIOR to "brave and loyal, would never let you face a fear alone",
            Archetype.HEALER to "kind and warm, can heal sadness with a single hug",
            Archetype.SHAPESHIFTER to "mysterious and changing, never looks the same two days running",
            Archetype.SOVEREIGN to "noble and proud, treats you like the royalty you are to it",
        )

        val appearance = (if (es) appearanceEs else appearanceEn).getValue(genome.element)
        val abilities = (if (es) abilitiesEs else abilitiesEn).getValue(genome.element)
            .shuffled(rng).take(2 + genome.powerTier / 3)
        val personality = (if (es) temperamentEs else temperamentEn).getValue(genome.archetype)
            .replaceFirstChar { it.uppercase() }

        val owner = request.ownerName.trim()
        val wish = request.wish.trim()
        val story = if (es) {
            buildString {
                append("Hace muchísimo tiempo, antes de que existieran los relojes, nació $name, con $appearance. ")
                append("Es ${genome.rarity.label(language).lowercase()} entre todas las criaturas, y muy pocas personas llegan a conocer una así. ")
                append("Tu número de vida es ${genome.lifeNumber} y el de tu nombre es ${genome.nameNumber}: esa combinación despertó a $name de su largo sueño. ")
                if (wish.isNotEmpty()) append("Cuando te escuchó desear \"$wish\", supo que te había estado esperando. ")
                append("Dicen que las criaturas de ${genome.element.label(language).lowercase()} eligen a una sola persona en toda su vida… y te eligió a ti, $owner.")
            }
        } else {
            buildString {
                append("Long, long ago, before clocks existed, $name was born, with $appearance. ")
                append("It is ${genome.rarity.label(language).lowercase()} among all creatures, and very few people ever meet one. ")
                append("Your life number is ${genome.lifeNumber} and your name number is ${genome.nameNumber}: that very pairing woke $name from its long sleep. ")
                if (wish.isNotEmpty()) append("When it heard you wish for \"$wish\", it knew it had been waiting for you. ")
                append("They say ${genome.element.label(language).lowercase()} creatures choose only one person in their whole life… and it chose you, $owner.")
            }
        }

        return Narration(
            name = name,
            species = species,
            story = story,
            abilities = abilities,
            personality = personality,
            appearance = appearance,
            imagePrompt = buildImagePrompt(name, appearance, genome),
            aiEnriched = false,
        )
    }

    companion object {
        /** Physical-appearance-only prompt (no text, full body) — provider agnostic. */
        fun buildImagePrompt(name: String, appearance: String, genome: Genome): String =
            "A highly detailed, full-body illustration of a friendly mythical creature named $name, " +
                "with $appearance, embodying the ${genome.element.labelEn} element and a " +
                "${genome.archetype.labelEn} nature. Set in a fitting natural habitat with a softly " +
                "blurred background. Whimsical, enchanting, suitable for children. " +
                "NO TEXT, no symbols, no letters anywhere in the image."
    }
}
