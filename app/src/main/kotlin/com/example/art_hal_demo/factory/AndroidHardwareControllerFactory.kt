package com.example.art_hal_demo.factory

import android.content.Context
import com.example.art_hal_demo.hardware.AccelerometerManager
import com.example.art_hal_demo.hardware.AudioController
import com.example.art_hal_demo.hardware.TorchController
import com.example.art_hal_demo.hardware.VibrationController
import com.example.art_hal_demo.interfaces.ActionHardware
import com.example.art_hal_demo.interfaces.DataProvidingHardware
import com.example.art_hal_demo.interfaces.HardwareControllerFactory
import com.example.art_hal_demo.interfaces.RecordingHardware
import com.example.art_hal_demo.interfaces.ToggleableHardware

/**
 * Factory implementation following DIP - depends on abstractions, not concretions
 * Allows easy substitution of different implementations
 */
class AndroidHardwareControllerFactory(
    private val context: Context
) : HardwareControllerFactory {

    override fun createTorchController(): ToggleableHardware {
        return TorchController(context)
    }

    override fun createAudioController(): RecordingHardware {
        return AudioController(context)
    }

    override fun createVibrationController(): ActionHardware {
        return VibrationController(context)
    }

    override fun createAccelerometerManager(): DataProvidingHardware {
        return AccelerometerManager(context)
    }
}
