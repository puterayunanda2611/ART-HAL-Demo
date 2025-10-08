package com.example.art_hal_demo.utils

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ScrollView
import android.widget.TextView
import com.example.art_hal_demo.R
import com.example.art_hal_demo.interfaces.LoggingService

class Logger(
    private val logTextView: TextView,
    private val scrollView: ScrollView
) : LoggingService {

    private val context: Context = logTextView.context
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun log(message: String) {
        // Ensure UI updates happen on the main thread
        if (Looper.myLooper() == Looper.getMainLooper()) {
            appendMessageToLog(message)
            scrollToBottom()
        } else {
            mainHandler.post {
                appendMessageToLog(message)
                scrollToBottom()
            }
        }
    }

    override fun logPermissionResult(cameraGranted: Boolean, audioGranted: Boolean) {
        val permissionMessage = createPermissionResultMessage(cameraGranted, audioGranted)
        log(permissionMessage)
    }

    override fun logIntro() {
        logProcessInfo()
        logFrameworkInfo()
        logHalInfo()
    }

    private fun appendMessageToLog(message: String) {
        val formattedMessage = message + context.getString(R.string.newline)
        logTextView.append(formattedMessage)
    }

    private fun scrollToBottom() {
        scrollView.post {
            scrollView.fullScroll(View.FOCUS_DOWN)
        }
    }

    private fun createPermissionResultMessage(cameraGranted: Boolean, audioGranted: Boolean): String {
        return context.getString(R.string.permissions_format, cameraGranted, audioGranted)
    }

    private fun logProcessInfo() {
        val processMessage = context.getString(R.string.process_intro, android.os.Process.myPid())
        log(processMessage)
    }

    private fun logFrameworkInfo() {
        val frameworkMessage = context.getString(R.string.framework_intro)
        log(frameworkMessage)
    }

    private fun logHalInfo() {
        val halMessage = context.getString(R.string.hal_intro)
        log(halMessage)
    }
}
