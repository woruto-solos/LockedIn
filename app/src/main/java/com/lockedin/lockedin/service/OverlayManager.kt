package com.lockedin.lockedin.service

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.view.*
import android.widget.FrameLayout
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import com.lockedin.lockedin.domain.model.Question
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.lockedin.lockedin.ui.theme.LockedInTheme
import kotlinx.coroutines.launch
import android.widget.TextView
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.LinearLayout

class OverlayManager(private val context: Context) {

    private var windowManager: WindowManager? = null
    private var overlayView: View? = null
    private var isShowing = false

    // Callbacks for communication with service
    var onUnlock: (() -> Unit)? = null
    var onWrongAnswer: (() -> Unit)? = null
    var onEmergencyUnlock: (() -> Unit)? = null

    fun showLockOverlay(question: Question, attemptsLeft: Int = 3) {
        if (isShowing) return

        windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

        val params = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            )
        } else {
            // For older versions
            WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            )
        }

        // Set the window position to cover the entire screen
        params.gravity = Gravity.CENTER

        // Create the overlay view programmatically
        overlayView = createOverlayView(question, attemptsLeft)

        try {
            windowManager?.addView(overlayView, params)
            isShowing = true
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun createOverlayView(question: Question, attemptsLeft: Int): View {
        val linearLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.parseColor("#80000000")) // Semi-transparent dark background
            setPadding(48, 48, 48, 48)
        }

        // Title
        val title = TextView(context).apply {
            text = "Unlock Challenge"
            textSize = 24f
            setTextColor(android.graphics.Color.WHITE)
            gravity = android.view.Gravity.CENTER
        }
        linearLayout.addView(title)

        // Attempts left indicator
        val attemptsText = TextView(context).apply {
            text = "Attempts remaining: $attemptsLeft"
            textSize = 16f
            setTextColor(android.graphics.Color.WHITE)
            gravity = android.view.Gravity.CENTER
            setPadding(0, 8, 0, 16)
        }
        linearLayout.addView(attemptsText)

        // Question text
        val questionText = TextView(context).apply {
            text = question.questionText
            textSize = 18f
            setTextColor(android.graphics.Color.WHITE)
            setPadding(0, 0, 0, 16)
        }
        linearLayout.addView(questionText)

        // Options (if multiple choice)
        val radioGroup = RadioGroup(context).apply {
            orientation = RadioGroup.VERTICAL
        }

        if (question.options.isNotEmpty()) {
            question.options.forEachIndexed { index, option ->
                val radioButton = RadioButton(context).apply {
                    text = option
                    setTextColor(android.graphics.Color.WHITE)
                    id = index
                }
                radioGroup.addView(radioButton)
            }
        }

        linearLayout.addView(radioGroup)

        // Submit button
        val submitButton = Button(context).apply {
            text = "Submit Answer"
            setOnClickListener {
                val selectedId = radioGroup.checkedRadioButtonId
                if (selectedId != -1) {
                    if (selectedId == question.correctAnswer) {
                        onUnlock?.invoke()
                        hideOverlay()
                    } else {
                        onWrongAnswer?.invoke()
                    }
                }
            }
        }
        linearLayout.addView(submitButton)

        // Emergency unlock button (small, in corner)
        val emergencyButton = Button(context).apply {
            text = "Emergency Unlock"
            setBackgroundResource(android.R.drawable.btn_default_small)
            setOnClickListener {
                onEmergencyUnlock?.invoke()
                hideOverlay()
            }
        }
        linearLayout.addView(emergencyButton)

        return linearLayout
    }

    fun hideOverlay() {
        try {
            overlayView?.let { view ->
                windowManager?.removeView(view)
                isShowing = false
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}