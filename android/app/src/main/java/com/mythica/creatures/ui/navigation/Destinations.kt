package com.mythica.creatures.ui.navigation

object Routes {
    const val ONBOARDING = "onboarding"
    const val CREATE = "create"
    const val COLLECTION = "collection"
    const val CREATURE = "creature/{creatureId}"
    const val READER = "reader/{taleId}"

    fun creature(id: Long) = "creature/$id"
    fun reader(taleId: Long) = "reader/$taleId"

    const val ARG_CREATURE_ID = "creatureId"
    const val ARG_TALE_ID = "taleId"
}
