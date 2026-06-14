package com.mythica.creatures.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mythica.creatures.core.Language
import com.mythica.creatures.ui.screens.collection.CollectionScreen
import com.mythica.creatures.ui.screens.create.CreateScreen
import com.mythica.creatures.ui.screens.creature.CreatureScreen
import com.mythica.creatures.ui.screens.onboarding.OnboardingScreen
import com.mythica.creatures.ui.screens.reader.ReaderScreen

@Composable
fun MythicaNavGraph(
    currentLanguage: Language,
    onToggleLanguage: (Language) -> Unit,
) {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = Routes.ONBOARDING) {

        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                currentLanguage = currentLanguage,
                onToggleLanguage = onToggleLanguage,
                onCreate = { nav.navigate(Routes.CREATE) },
                onCollection = { nav.navigate(Routes.COLLECTION) },
            )
        }

        composable(Routes.CREATE) {
            CreateScreen(
                onCreated = { id ->
                    nav.navigate(Routes.creature(id)) {
                        popUpTo(Routes.ONBOARDING)
                    }
                },
                onBack = { nav.popBackStack() },
            )
        }

        composable(Routes.COLLECTION) {
            CollectionScreen(
                onOpen = { id -> nav.navigate(Routes.creature(id)) },
                onCreate = { nav.navigate(Routes.CREATE) },
                onBack = { nav.popBackStack() },
            )
        }

        composable(
            route = Routes.CREATURE,
            arguments = listOf(navArgument(Routes.ARG_CREATURE_ID) { type = NavType.LongType }),
        ) {
            CreatureScreen(
                onReadTale = { taleId -> nav.navigate(Routes.reader(taleId)) },
                onBack = { nav.popBackStack() },
            )
        }

        composable(
            route = Routes.READER,
            arguments = listOf(navArgument(Routes.ARG_TALE_ID) { type = NavType.LongType }),
        ) {
            ReaderScreen(onBack = { nav.popBackStack() })
        }
    }
}
