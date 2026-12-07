/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.agupta07505.smartisland.data.SmartIslandSettings
import com.agupta07505.smartisland.model.IslandMode
import com.agupta07505.smartisland.model.IslandNotification

/**
 * Auto-hide of the collapsed pill: any change of cards or selection counts as a touch, and when the pill stays
 * collapsed for the configured time with auto-hide on, [IslandInteractionState.isAutoHidden] turns on — unless
 * an active ongoing live activity (Music, Call, Navigation, Recording, Timer, Stopwatch, Hotspot, Flashlight) is running.
 */
@Composable
internal fun AutoHideEffects(
    expanded: Boolean,
    notifications: List<IslandNotification>,
    selectedIndex: Int,
    settings: SmartIslandSettings,
    ui: IslandInteractionState
) {
    val hasPersistentActiveAlert = notifications.any { n ->
        n.mode == IslandMode.Music ||
            n.mode == IslandMode.IncomingCall ||
            n.mode == IslandMode.Navigation ||
            n.mode == IslandMode.ScreenRecording ||
            n.mode == IslandMode.AudioRecording ||
            n.mode == IslandMode.Hotspot ||
            n.mode == IslandMode.Flashlight ||
            n.mode == IslandMode.Timer ||
            n.mode == IslandMode.Stopwatch
    }

    LaunchedEffect(notifications.map { it.key }, selectedIndex) {
        ui.isAutoHidden = false
        ui.touch()
    }

    LaunchedEffect(expanded, hasPersistentActiveAlert, settings.autoHidePill, settings.autoHideTimeoutSeconds, ui.userInteractionTimestamp, ui.widgetIslandOpen) {
        // An open widget island or persistent active alert keeps the pill visible.
        if (expanded || ui.widgetIslandOpen || !settings.autoHidePill || hasPersistentActiveAlert) {
            ui.isAutoHidden = false
            return@LaunchedEffect
        }
        val timeoutMs = (settings.autoHideTimeoutSeconds.coerceAtLeast(1) * 1000L)
        kotlinx.coroutines.delay(timeoutMs)
        ui.isAutoHidden = true
    }
}
