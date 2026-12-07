/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.util

import org.junit.Assert.assertEquals
import org.junit.Test

class PomodoroManagerTest {
    @Test
    fun phaseDurationsMatchStandardPomodoro() {
        assertEquals(25 * 60, PomodoroManager.Phase.Focus.durationSeconds)
        assertEquals(5 * 60, PomodoroManager.Phase.ShortBreak.durationSeconds)
        assertEquals(15 * 60, PomodoroManager.Phase.LongBreak.durationSeconds)
    }

    @Test
    fun defaultSessionStartsInactiveInFocusPhase() {
        val session = PomodoroManager.Session()
        assertEquals(false, session.active)
        assertEquals(PomodoroManager.Phase.Focus, session.phase)
        assertEquals(0, session.completedFocusCycles)
    }
}
