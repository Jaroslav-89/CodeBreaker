package com.jaroapps.codebreaker

import com.jaroapps.codebreaker.presentation.game.GameRoute
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MainActivityOrientationTest {

    @Test
    fun onlyGameplayRouteRequestsLandscapeOrientation() {
        assertTrue(requiresLandscapeOrientation(GameRoute.GAME))
        assertFalse(requiresLandscapeOrientation(GameRoute.HOME))
        assertFalse(requiresLandscapeOrientation(GameRoute.RESULT))
        assertFalse(requiresLandscapeOrientation(GameRoute.STATISTICS))
        assertFalse(requiresLandscapeOrientation(GameRoute.RULES))
    }
}
