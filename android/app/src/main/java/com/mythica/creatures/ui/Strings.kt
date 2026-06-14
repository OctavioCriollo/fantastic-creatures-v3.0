package com.mythica.creatures.ui

import androidx.compose.runtime.compositionLocalOf
import com.mythica.creatures.core.Language

/**
 * In-app UI strings, switched by the user's chosen [Language] (not the device locale), so content
 * and chrome always match. A CompositionLocal makes them available throughout the tree.
 */
data class Strings(
    val appName: String,
    val tagline: String,
    val onboardingSubtitle: String,
    val begin: String,
    val myCollection: String,
    val ritualTitle: String,
    val labelName: String,
    val labelBirthdate: String,
    val labelWish: String,
    val wishHint: String,
    val invoke: String,
    val invoking: String,
    val minted: String,
    val abilities: String,
    val personality: String,
    val createTale: String,
    val creatingTale: String,
    val chooseTheme: String,
    val tales: String,
    val noTales: String,
    val readMe: String,
    val stop: String,
    val page: String,
    val of: String,
    val emptyCollection: String,
    val certificate: String,
    val poweredByAi: String,
    val offlineMode: String,
)

private val es = Strings(
    appName = "Mythica",
    tagline = "Tu compañero mágico te está esperando",
    onboardingSubtitle = "Cada persona tiene una criatura escrita en su destino. Vamos a despertar la tuya.",
    begin = "Comenzar el ritual",
    myCollection = "Mi colección",
    ritualTitle = "El ritual de invocación",
    labelName = "¿Cómo te llamas?",
    labelBirthdate = "¿Cuándo naciste? (AAAA-MM-DD)",
    labelWish = "¿Cómo imaginas tu criatura?",
    wishHint = "un dragón amable con alas de cristal…",
    invoke = "Invocar mi criatura",
    invoking = "Invocando…",
    minted = "Acuñada",
    abilities = "Habilidades",
    personality = "Personalidad",
    createTale = "Crear un cuento",
    creatingTale = "Escribiendo el cuento…",
    chooseTheme = "Elige un tema",
    tales = "Cuentos",
    noTales = "Aún no hay cuentos. ¡Crea el primero!",
    readMe = "Léemelo",
    stop = "Detener",
    page = "Página",
    of = "de",
    emptyCollection = "Aún no has invocado ninguna criatura.",
    certificate = "Certificado de autenticidad",
    poweredByAi = "Historia creada con IA",
    offlineMode = "Generada sin conexión",
)

private val en = Strings(
    appName = "Mythica",
    tagline = "Your magical companion is waiting",
    onboardingSubtitle = "Everyone has a creature written in their destiny. Let's wake yours.",
    begin = "Begin the ritual",
    myCollection = "My collection",
    ritualTitle = "The invocation ritual",
    labelName = "What's your name?",
    labelBirthdate = "When were you born? (YYYY-MM-DD)",
    labelWish = "How do you imagine your creature?",
    wishHint = "a kind dragon with crystal wings…",
    invoke = "Invoke my creature",
    invoking = "Invoking…",
    minted = "Minted",
    abilities = "Abilities",
    personality = "Personality",
    createTale = "Create a tale",
    creatingTale = "Writing the tale…",
    chooseTheme = "Choose a theme",
    tales = "Tales",
    noTales = "No tales yet. Create the first one!",
    readMe = "Read to me",
    stop = "Stop",
    page = "Page",
    of = "of",
    emptyCollection = "You haven't invoked any creatures yet.",
    certificate = "Certificate of authenticity",
    poweredByAi = "Story created with AI",
    offlineMode = "Generated offline",
)

fun stringsFor(language: Language): Strings = if (language == Language.EN) en else es

val LocalStrings = compositionLocalOf { es }
val LocalLanguage = compositionLocalOf { Language.ES }
