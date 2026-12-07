/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.util

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Lightweight Pomodoro focus & break cycle controller backed by [InAppTimer] (#173).
 */
object PomodoroManager {
    enum class Phase(val durationSeconds: Int, val label: String) {
        Focus(25 * 60, "Focus"),
        ShortBreak(5 * 60, "Short Break"),
        LongBreak(15 * 60, "Long Break")
    }

    data class Session(
        val active: Boolean = false,
        val phase: Phase = Phase.Focus,
        val completedFocusCycles: Int = 0
    )

    private val _session = MutableStateFlow(Session())
    val session: StateFlow<Session> = _session.asStateFlow()

    fun startFocus(context: Context) {
        _session.value = Session(active = true, phase = Phase.Focus, completedFocusCycles = _session.value.completedFocusCycles)
        InAppTimer.start(context, Phase.Focus.durationSeconds)
    }

    fun advancePhase(context: Context) {
        val current = _session.value
        val nextPhase: Phase
        val nextCycles: Int
        if (current.phase == Phase.Focus) {
            nextCycles = current.completedFocusCycles + 1
            nextPhase = if (nextCycles % 4 == 0) Phase.LongBreak else Phase.ShortBreak
        } else {
            nextCycles = current.completedFocusCycles
            nextPhase = Phase.Focus
        }
        _session.value = Session(active = true, phase = nextPhase, completedFocusCycles = nextCycles)
        InAppTimer.start(context, nextPhase.durationSeconds)
    }

    fun toggle(context: Context) {
        if (_session.value.active && InAppTimer.isActive) {
            stop(context)
        } else {
            startFocus(context)
        }
    }

    fun stop(context: Context) {
        _session.value = Session()
        InAppTimer.stop(context)
    }
}
