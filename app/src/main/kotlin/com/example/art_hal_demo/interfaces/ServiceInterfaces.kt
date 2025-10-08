package com.example.art_hal_demo.interfaces

/**
 * Interface for permission management following ISP
 */
interface PermissionManager {
    fun requestPermissions(onResult: (Boolean, Boolean) -> Unit)
}

/**
 * Interface for logging functionality following ISP
 */
interface LoggingService {
    fun log(message: String)
    fun logPermissionResult(cameraGranted: Boolean, audioGranted: Boolean)
    fun logIntro()
}

/**
 * Factory interface for creating hardware controllers following DIP
 */
interface HardwareControllerFactory {
    fun createTorchController(): ToggleableHardware
    fun createAudioController(): RecordingHardware
    fun createVibrationController(): ActionHardware
    fun createAccelerometerManager(): DataProvidingHardware
}
