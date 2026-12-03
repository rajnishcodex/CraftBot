package com.craftbot.app.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.craftbot.app.data.BotPreferences
import com.craftbot.app.data.LogStore
import com.craftbot.app.runner.RunnerStatus
import com.craftbot.app.runner.StepRunner
import com.craftbot.app.spec.MapSpec
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class OverlayService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var windowManager: WindowManager
    private var rootView: LinearLayout? = null
    private lateinit var statusText: TextView
    private lateinit var approvalBox: LinearLayout
    private lateinit var approvalLabel: TextView
    private lateinit var preferences: BotPreferences

    override fun onCreate() {
        super.onCreate()
        preferences = BotPreferences(this)
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        startForegroundCompat()
        buildOverlayView()
        observeRunnerAndLogs()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        scope.cancel()
        rootView?.let { windowManager.removeView(it) }
        rootView = null
        super.onDestroy()
    }

    private fun startForegroundCompat() {
        val channelId = "craftbot_overlay"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "CraftBot Overlay",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val notification = Notification.Builder(this, channelId)
            .setContentTitle("CraftBot Controller")
            .setContentText("Floating controls active for Free Fire MAX")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .build()
        startForeground(101, notification)
    }

    private fun buildOverlayView() {
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 40
            y = 180
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.argb(215, 22, 24, 30))
            setPadding(20, 16, 20, 16)
        }

        val title = TextView(this).apply {
            text = "CraftBot (drag)"
            setTextColor(Color.WHITE)
            textSize = 13f
        }
        makeDraggable(title, params, container)
        container.addView(title)

        val btnRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val startBtn = Button(this).apply {
            text = "Start"
            setOnClickListener {
                val spec = selectedSpec
                if (spec != null) {
                    StepRunner.start(spec, preferences)
                } else {
                    StepRunner.resume()
                }
            }
        }
        val pauseBtn = Button(this).apply {
            text = "Pause"
            setOnClickListener {
                if (StepRunner.state.value.status == RunnerStatus.PAUSED) {
                    StepRunner.resume()
                } else {
                    StepRunner.pause()
                }
            }
        }
        val stopBtn = Button(this).apply {
            text = "Stop"
            setBackgroundColor(Color.rgb(180, 40, 40))
            setTextColor(Color.WHITE)
            setOnClickListener { StepRunner.stop() }
        }
        btnRow.addView(startBtn)
        btnRow.addView(pauseBtn)
        btnRow.addView(stopBtn)
        container.addView(btnRow)

        statusText = TextView(this).apply {
            text = "Idle"
            setTextColor(Color.LTGRAY)
            textSize = 11f
            maxLines = 2
        }
        container.addView(statusText)

        approvalLabel = TextView(this).apply {
            setTextColor(Color.YELLOW)
            textSize = 12f
        }
        val approveBtn = Button(this).apply {
            text = "Approve"
            setOnClickListener { StepRunner.resolveApproval(true) }
        }
        val rejectBtn = Button(this).apply {
            text = "Reject"
            setOnClickListener { StepRunner.resolveApproval(false) }
        }
        val approvalButtons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(approveBtn)
            addView(rejectBtn)
        }
        approvalBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            addView(approvalLabel)
            addView(approvalButtons)
        }
        container.addView(approvalBox)

        rootView = container
        windowManager.addView(container, params)
    }

    private fun observeRunnerAndLogs() {
        scope.launch {
            StepRunner.state.collectLatest { st ->
                val latestLog = LogStore.logs.value.lastOrNull()?.message.orEmpty()
                statusText.text = "[${st.status}] ${st.statusMessage}\n$latestLog".trim()
                val pending = st.pendingApproval
                if (pending != null) {
                    approvalLabel.text = "APPROVAL REQUIRED: ${pending.reason}"
                    approvalBox.visibility = View.VISIBLE
                } else {
                    approvalBox.visibility = View.GONE
                }
            }
        }
    }

    private fun makeDraggable(handle: View, params: WindowManager.LayoutParams, root: View) {
        var initialX = 0
        var initialY = 0
        var touchX = 0f
        var touchY = 0f
        handle.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = initialX + (event.rawX - touchX).toInt()
                    params.y = initialY + (event.rawY - touchY).toInt()
                    windowManager.updateViewLayout(root, params)
                    true
                }
                else -> false
            }
        }
    }

    companion object {
        @Volatile
        var selectedSpec: MapSpec? = null
    }
}
