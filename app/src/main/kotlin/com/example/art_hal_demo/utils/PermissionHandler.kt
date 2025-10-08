package com.example.art_hal_demo.utils

import android.Manifest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.art_hal_demo.interfaces.PermissionManager

class PermissionHandler(private val activity: AppCompatActivity) : PermissionManager {

    private var onPermissionResult: ((Boolean, Boolean) -> Unit)? = null

    private val permissionLauncher = activity.registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val results = extractPermissionResults(permissions)
        notifyPermissionResults(results)
    }

    override fun requestPermissions(onResult: (Boolean, Boolean) -> Unit) {
        onPermissionResult = onResult
        launchPermissionRequest()
    }

    private fun extractPermissionResults(permissions: Map<String, Boolean>): PermissionResults {
        return PermissionResults(
            cameraGranted = permissions[Manifest.permission.CAMERA] == true,
            audioGranted = permissions[Manifest.permission.RECORD_AUDIO] == true
        )
    }

    private fun notifyPermissionResults(results: PermissionResults) {
        onPermissionResult?.invoke(results.cameraGranted, results.audioGranted)
    }

    private fun launchPermissionRequest() {
        val requiredPermissions = arrayOf(
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO
        )
        permissionLauncher.launch(requiredPermissions)
    }

    private data class PermissionResults(
        val cameraGranted: Boolean,
        val audioGranted: Boolean
    )
}
