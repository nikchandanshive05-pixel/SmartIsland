/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.util

import android.content.Context
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.media.AudioRecordingConfiguration
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ConcurrentHashMap

/**
 * Tracks active system camera and microphone usage using standard Android callbacks
 * to drive iPhone-style privacy indicator dots (#59, #121).
 */
object PrivacyIndicatorMonitor {
    private val _isCameraActive = MutableStateFlow(false)
    val isCameraActive: StateFlow<Boolean> = _isCameraActive.asStateFlow()

    private val _isMicActive = MutableStateFlow(false)
    val isMicActive: StateFlow<Boolean> = _isMicActive.asStateFlow()

    private val unavailableCameras = ConcurrentHashMap.newKeySet<String>()
    private val handler = Handler(Looper.getMainLooper())

    private var registered = false
    private var cameraCallback: CameraManager.AvailabilityCallback? = null
    private var audioCallback: AudioManager.AudioRecordingCallback? = null

    fun start(context: Context) {
        if (registered) return
        val app = context.applicationContext
        val cm = app.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
        val am = app.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

        val camCb = object : CameraManager.AvailabilityCallback() {
            override fun onCameraUnavailable(cameraId: String) {
                unavailableCameras.add(cameraId)
                _isCameraActive.value = unavailableCameras.isNotEmpty()
            }

            override fun onCameraAvailable(cameraId: String) {
                unavailableCameras.remove(cameraId)
                _isCameraActive.value = unavailableCameras.isNotEmpty()
            }
        }
        val audCb = object : AudioManager.AudioRecordingCallback() {
            override fun onRecordingConfigChanged(configs: List<AudioRecordingConfiguration>?) {
                _isMicActive.value = !configs.isNullOrEmpty()
            }
        }

        runCatching { cm?.registerAvailabilityCallback(camCb, handler) }
        runCatching {
            am?.registerAudioRecordingCallback(audCb, handler)
            _isMicActive.value = am?.activeRecordingConfigurations?.isNotEmpty() == true
        }
        cameraCallback = camCb
        audioCallback = audCb
        registered = true
    }

    fun stop(context: Context) {
        if (!registered) return
        val app = context.applicationContext
        val cm = app.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
        val am = app.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        cameraCallback?.let { runCatching { cm?.unregisterAvailabilityCallback(it) } }
        audioCallback?.let { runCatching { am?.unregisterAudioRecordingCallback(it) } }
        cameraCallback = null
        audioCallback = null
        unavailableCameras.clear()
        _isCameraActive.value = false
        _isMicActive.value = false
        registered = false
    }
}
