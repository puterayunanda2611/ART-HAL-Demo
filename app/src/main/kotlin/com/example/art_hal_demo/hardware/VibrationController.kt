package com.example.art_hal_demo.hardware

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.annotation.RequiresPermission
import com.example.art_hal_demo.R
import com.example.art_hal_demo.interfaces.ActionHardware

class VibrationController(private val context: Context) : ActionHardware {

    private val vibrator: Vibrator by lazy {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    @RequiresPermission(android.Manifest.permission.VIBRATE)
    override fun triggerAction(onResult: (String) -> Unit) {
        vibrateWithDefaultDuration(onResult)
    }

    @RequiresPermission(android.Manifest.permission.VIBRATE)
    fun vibrateWithCustomDuration(durationMs: Long, onResult: (String) -> Unit) {
        performVibration(durationMs, onResult)
    }

    private fun vibrateWithDefaultDuration(onResult: (String) -> Unit) {
        performVibration(DEFAULT_VIBRATION_DURATION, onResult)
    }

    private fun performVibration(durationMs: Long, onResult: (String) -> Unit) {
        val vibrationEffect = VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
        vibrator.vibrate(vibrationEffect)
        onResult(context.getString(R.string.vibrator_hal_flow))
    }

    override fun isAvailable(): Boolean = vibrator.hasVibrator()

    companion object {
        private const val DEFAULT_VIBRATION_DURATION = 200L
    }
}
