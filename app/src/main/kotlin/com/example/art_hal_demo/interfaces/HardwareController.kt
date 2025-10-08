package com.example.art_hal_demo.interfaces

/**
 * Base interface for all hardware controllers following ISP
 * Each specific controller will implement only relevant methods
 */
interface HardwareController {
    fun isAvailable(): Boolean
}

/**
 * Interface for hardware that can be toggled on/off
 */
interface ToggleableHardware : HardwareController {
    fun toggle(onResult: (String) -> Unit)
}

/**
 * Interface for hardware that provides continuous data
 */
interface DataProvidingHardware : HardwareController {
    fun startListening(onDataChanged: (String) -> Unit, onResult: (String) -> Unit)
    fun stopListening()
}

/**
 * Interface for hardware that can record data
 */
interface RecordingHardware : HardwareController {
    fun startRecording(onDataReceived: (String) -> Unit, onResult: (String) -> Unit)
    fun stopRecording(onResult: (String) -> Unit)
    fun isRecording(): Boolean
}

/**
 * Interface for hardware that can trigger actions
 */
interface ActionHardware : HardwareController {
    fun triggerAction(onResult: (String) -> Unit)
}
