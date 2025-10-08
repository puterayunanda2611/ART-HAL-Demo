package com.example.art_hal_demo

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.art_hal_demo.databinding.ActivityMainBinding
import com.example.art_hal_demo.factory.AndroidHardwareControllerFactory
import com.example.art_hal_demo.interfaces.ActionHardware
import com.example.art_hal_demo.interfaces.DataProvidingHardware
import com.example.art_hal_demo.interfaces.HardwareControllerFactory
import com.example.art_hal_demo.interfaces.LoggingService
import com.example.art_hal_demo.interfaces.PermissionManager
import com.example.art_hal_demo.interfaces.RecordingHardware
import com.example.art_hal_demo.interfaces.ToggleableHardware
import com.example.art_hal_demo.utils.Logger
import com.example.art_hal_demo.utils.PermissionHandler

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // Dependencies - now using interfaces (DIP)
    private lateinit var torchController: ToggleableHardware
    private lateinit var audioController: RecordingHardware
    private lateinit var vibrationController: ActionHardware
    private lateinit var accelerometerManager: DataProvidingHardware
    private lateinit var logger: LoggingService
    private lateinit var permissionManager: PermissionManager

    // Factory for creating hardware controllers (DIP)
    private lateinit var hardwareFactory: HardwareControllerFactory

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initializeDependencies()
        setupUI()
        startAccelerometerListening()
        logger.logIntro()
    }

    /**
     * Initialize all dependencies using Dependency Injection
     * This follows the Dependency Inversion Principle
     */
    private fun initializeDependencies() {
        // Create factory for hardware controllers
        hardwareFactory = AndroidHardwareControllerFactory(this)

        // Initialize utilities using interfaces
        logger = Logger(binding.tvLog, binding.scrollLog)
        permissionManager = PermissionHandler(this)

        // Create hardware controllers through factory (follows OCP and DIP)
        torchController = hardwareFactory.createTorchController()
        audioController = hardwareFactory.createAudioController()
        vibrationController = hardwareFactory.createVibrationController()
        accelerometerManager = hardwareFactory.createAccelerometerManager()
    }

    private fun setupUI() {
        binding.apply {
            btnToggleTorch.setOnClickListener {
                handleTorchToggle()
            }
            btnStartAudio.setOnClickListener {
                handleAudioStart()
            }
            btnStopAudio.setOnClickListener {
                handleAudioStop()
            }
            btnVibrate.setOnClickListener {
                handleVibration()
            }
        }
    }

    private fun handleTorchToggle() {
        if (!torchController.isAvailable()) {
            logger.log(getString(R.string.no_torch_capable_camera))
            return
        }

        torchController.toggle { result ->
            if (result.contains(getString(R.string.permission))) {
                requestPermissions()
            } else {
                logger.log(result)
            }
        }
    }

    private fun handleAudioStart() {
        audioController.startRecording(
            onDataReceived = { level ->
                runOnUiThread {
                    binding.tvAudioLevel.text = level
                }
            },
            onResult = { result ->
                if (result.contains(getString(R.string.permission))) {
                    requestPermissions()
                } else {
                    logger.log(result)
                }
            }
        )
    }

    private fun handleAudioStop() {
        audioController.stopRecording { result ->
            logger.log(result)
            binding.tvAudioLevel.text = getString(R.string.audio_stopped)
        }
    }

    private fun handleVibration() {
        vibrationController.triggerAction { result ->
            logger.log(result)
        }
    }

    private fun startAccelerometerListening() {
        accelerometerManager.startListening(
            onDataChanged = { formattedData ->
                runOnUiThread {
                    binding.tvAccel.text = formattedData
                }
            },
            onResult = { result ->
                logger.log(result)
            }
        )
    }

    private fun requestPermissions() {
        permissionManager.requestPermissions { cameraGranted, audioGranted ->
            logger.logPermissionResult(cameraGranted, audioGranted)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        audioController.stopRecording { }
        accelerometerManager.stopListening()
    }
}