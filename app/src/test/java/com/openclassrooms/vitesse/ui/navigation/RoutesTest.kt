package com.openclassrooms.vitesse.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class RoutesTest {

    @Test
    fun detailWithId_retourne_la_bonne_route() {
        // GIVEN : un id de candidat
        val candidateId = 42L

        // WHEN : on construit la route
        val route = Routes.detailWithId(candidateId)

        // THEN : la route doit contenir l'id
        assertEquals("detail/42", route)
    }

    @Test
    fun detailWithId_fonctionne_avec_id_zero() {
        assertEquals("detail/0", Routes.detailWithId(0L))
    }
}