package com.example.art_hal_demo.hardware

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import androidx.core.app.ActivityCompat
import com.example.art_hal_demo.R
import com.example.art_hal_demo.interfaces.ToggleableHardware

class TorchController(private val context: Context) : ToggleableHardware {

    private var torchOn = false
    private var backCameraId: String? = null
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager

    init {
        findBackCameraWithFlash()
    }

    private fun findBackCameraWithFlash() {
        cameraManager.cameraIdList.forEach { id ->
            val characteristics = cameraManager.getCameraCharacteristics(id)
            val hasFlash = characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            val isBackCamera = characteristics.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK

            if (hasFlash && isBackCamera) {
                backCameraId = id
                return
            }
        }
    }

    override fun toggle(onResult: (String) -> Unit) {
        val cameraId = backCameraId
            ?: return onResult(context.getString(R.string.no_torch_capable_camera))

        if (!hasCameraPermission()) {
            return onResult(context.getString(R.string.camera_permission_required))
        }

        try {
            torchOn = !torchOn
            cameraManager.setTorchMode(cameraId, torchOn)
            onResult(createTorchStatusMessage(cameraId, torchOn))
        } catch (e: Exception) {
            onResult(createErrorMessage(e))
        }
    }

    override fun isAvailable(): Boolean = backCameraId != null

    private fun hasCameraPermission(): Boolean {
        return ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun createTorchStatusMessage(cameraId: String, isOn: Boolean): String {
        return context.getString(R.string.torch_hal_flow, cameraId, isOn)
    }

    private fun createErrorMessage(exception: Exception): String {
        return context.getString(R.string.torch_error, exception.message)
    }
}
