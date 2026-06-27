package com.openclassrooms.vitesse

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

// Règle JUnit qui remplace le dispatcher Android par un dispatcher de test
// À utiliser dans tous les tests de ViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule : TestWatcher() {

    val testDispatcher = StandardTestDispatcher()

    override fun starting(description: Description) {
        // Avant chaque test : on installe le dispatcher de test
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        // Après chaque test : on remet le dispatcher original
        Dispatchers.resetMain()
    }
}