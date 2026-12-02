package com.m21go.optimizer.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.Display
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.content.pm.ServiceInfo
import com.m21go.optimizer.MainActivity
import com.m21go.optimizer.data.DeviceMonitor
import com.m21go.optimizer.model.DeviceStatus

class FloatingHudService : Service() {

    companion object {
        const val ACTION_START = "com.m21go.optimizer.action.START_HUD"
        private const val CHANNEL_ID = "m21go_hud_channel"
        private const val NOTIFICATION_ID = 2101
        private const val PREFS = "m21go_state"
        private const val KEY_HUD_RUNNING = "hud_running"
    }

    private lateinit var windowManager: WindowManager
    private val handler = Handler(Looper.getMainLooper())
    private var overlayView: View? = null
    private var windowParams: WindowManager.LayoutParams? = null
    private var expanded = false

    private var fpsValue: TextView? = null
    private var displayValue: TextView? = null
    private var ramValue: TextView? = null
    private var batteryValue: TextView? = null
    private var thermalValue: TextView? = null
    private var fpsHint: TextView? = null

    private val refreshTask = object : Runnable {
        override fun run() {
            refreshMetrics()
            handler.postDelayed(this, if (expanded) 5000L else 30000L)
        }
    }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }

        startAsForeground()
        if (overlayView == null) addOverlay()
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(KEY_HUD_RUNNING, true).apply()
        handler.removeCallbacks(refreshTask)
        handler.post(refreshTask)
        return START_STICKY
    }

    private fun startAsForeground() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "M21 GO floating HUD", NotificationManager.IMPORTANCE_LOW)
            )
        }

        val openApp = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setContentTitle("M21 GO HUD aktif")
            .setContentText("Floating gaming monitor berjalan. Ketuk untuk membuka M21 GO.")
            .setContentIntent(openApp)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()

        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun addOverlay() {
        val previousX = windowParams?.x ?: 18
        val previousY = windowParams?.y ?: 280
        val width = if (expanded) dp(270) else dp(72)
        val height = if (expanded) dp(152) else dp(72)
        val params = WindowManager.LayoutParams(
            width,
            height,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = previousX
            y = previousY
        }
        windowParams = params
        val view = if (expanded) buildExpandedHud() else buildBubble()
        overlayView = view
        runCatching { windowManager.addView(view, params) }
            .onFailure { overlayView = null; stopSelf() }
        refreshMetrics()
    }

    private fun buildBubble(): View {
        val bubble = FrameLayout(this).apply {
            background = rounded(0xF018201B.toInt(), 100, 0xFF9BEA36.toInt(), dp(2))
            elevation = dp(8).toFloat()
        }
        val stack = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        val title = label("FPS", 9, 0xFF9BEA36.toInt(), true).apply {
            gravity = Gravity.CENTER
            textAlignment = View.TEXT_ALIGNMENT_CENTER
        }
        val value = label("--", 22, 0xFFFFFFFF.toInt(), true).apply {
            gravity = Gravity.CENTER
            textAlignment = View.TEXT_ALIGNMENT_CENTER
        }
        fpsValue = value
        stack.addView(title, LinearLayout.LayoutParams(-1, dp(15)))
        stack.addView(value, LinearLayout.LayoutParams(-1, dp(29)))
        bubble.addView(stack, FrameLayout.LayoutParams(-1, -1, Gravity.CENTER))
        bubble.setOnTouchListener(createDragTouchListener { setExpanded(true) })
        return bubble
    }

    private fun buildExpandedHud(): View {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(13), dp(10), dp(13), dp(10))
            background = rounded(0xF018201B.toInt(), 20, 0xFF9BEA36.toInt(), dp(1))
            elevation = dp(8).toFloat()
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val heading = label("M21 GO  /  LIVE HUD", 11, 0xFF9BEA36.toInt(), true)
        heading.setOnTouchListener(createDragTouchListener { })
        header.addView(heading, LinearLayout.LayoutParams(0, dp(28), 1f))
        header.addView(actionChip("MIN") { setExpanded(false) })
        header.addView(actionChip("HIDE") { stopSelf() }, LinearLayout.LayoutParams(-2, dp(28)).apply { leftMargin = dp(5) })
        panel.addView(header)

        val metricsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(7), 0, dp(4))
        }
        val fpsColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }
        val fpsCaption = label("FPS", 9, 0xFF9BEA36.toInt(), true).apply { gravity = Gravity.CENTER }
        val fps = label("--", 27, 0xFFFFFFFF.toInt(), true).apply { gravity = Gravity.CENTER }
        fpsValue = fps
        fpsHint = label("NEED FPS SOURCE", 8, 0xFFADB8B0.toInt(), false)
        fpsColumn.addView(fpsCaption)
        fpsColumn.addView(fps)
        fpsColumn.addView(fpsHint)
        metricsRow.addView(fpsColumn, LinearLayout.LayoutParams(0, -2, 1f))

        val systemColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.END
        }
        val displayText = label("DISPLAY  -- Hz", 10, 0xFFFFFFFF.toInt(), true)
        val ramText = label("RAM  -- FREE", 10, 0xFFFFFFFF.toInt(), true)
        val batteryText = label("BAT  --", 10, 0xFFFFFFFF.toInt(), true)
        val thermalText = label("THERMAL  --", 10, 0xFF9BEA36.toInt(), true)
        displayValue = displayText
        ramValue = ramText
        batteryValue = batteryText
        thermalValue = thermalText
        systemColumn.addView(displayText, LinearLayout.LayoutParams(-2, dp(20)))
        systemColumn.addView(ramText, LinearLayout.LayoutParams(-2, dp(20)))
        systemColumn.addView(batteryText, LinearLayout.LayoutParams(-2, dp(20)))
        systemColumn.addView(thermalText, LinearLayout.LayoutParams(-2, dp(20)))
        metricsRow.addView(systemColumn)
        panel.addView(metricsRow)
        return panel
    }

    private fun actionChip(text: String, action: () -> Unit): TextView {
        return label(text, 9, 0xFF0B0D0E.toInt(), true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(8), 0, dp(8), 0)
            background = rounded(0xFF9BEA36.toInt(), 30, 0xFF9BEA36.toInt(), 0)
            setOnClickListener { action() }
        }
    }

    private fun createDragTouchListener(onClick: () -> Unit): View.OnTouchListener {
        var downRawX = 0f
        var downRawY = 0f
        var startX = 0
        var startY = 0
        var moved = false
        val threshold = ViewConfiguration.get(this).scaledTouchSlop
        return View.OnTouchListener { _, event ->
            val params = windowParams ?: return@OnTouchListener false
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downRawX = event.rawX
                    downRawY = event.rawY
                    startX = params.x
                    startY = params.y
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - downRawX
                    val dy = event.rawY - downRawY
                    if (kotlin.math.abs(dx) > threshold || kotlin.math.abs(dy) > threshold) moved = true
                    if (moved) {
                        params.x = startX + dx.toInt()
                        params.y = startY + dy.toInt()
                        val currentView = overlayView
                        if (currentView != null) {
                            runCatching { windowManager.updateViewLayout(currentView, params) }
                        }
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) onClick()
                    true
                }
                MotionEvent.ACTION_CANCEL -> true
                else -> false
            }
        }
    }

    private fun setExpanded(value: Boolean) {
        if (expanded == value) return
        val old = overlayView
        if (old != null) runCatching { windowManager.removeView(old) }
        overlayView = null
        expanded = value
        addOverlay()
        // Refresh immediately after expanding, then use the expanded HUD interval.
        handler.removeCallbacks(refreshTask)
        handler.post(refreshTask)
    }

    private fun refreshMetrics() {
        // The compact bubble only shows the FPS placeholder. Do not poll system metrics
        // every few seconds while a game is in the foreground.
        if (!expanded) return
        val status: DeviceStatus = runCatching { DeviceMonitor(this).readStatus() }.getOrNull() ?: return
        fpsValue?.text = "--"
        fpsHint?.text = "ACTUAL FPS NEEDS SHIZUKU"
        displayValue?.text = "DISPLAY  ${"%.0f".format(currentRefreshRate())} Hz"
        ramValue?.text = "RAM  ${"%.1f".format(status.availableRamMb / 1024f)} GB FREE"
        batteryValue?.text = "BAT  ${status.batteryTemperatureC?.let { "%.1f°C".format(it) } ?: "N/A"}"
        thermalValue?.text = "THERMAL  ${status.thermalLabel.uppercase()}"
        thermalValue?.setTextColor(
            if ((status.thermalStatus ?: 0) >= 3) 0xFFFF7777.toInt() else 0xFF9BEA36.toInt()
        )
    }

    private fun currentRefreshRate(): Float {
        val displayManager = getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
        val display = displayManager.getDisplay(Display.DEFAULT_DISPLAY)
        return display?.mode?.refreshRate ?: display?.refreshRate ?: 0f
    }

    private fun label(text: String, sizeSp: Int, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            this.text = text
            textSize = sizeSp.toFloat()
            setTextColor(color)
            typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            includeFontPadding = false
        }

    private fun rounded(color: Int, radiusDp: Int, strokeColor: Int, strokeDp: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radiusDp).toFloat()
            if (strokeDp > 0) setStroke(dp(strokeDp), strokeColor)
        }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        handler.removeCallbacks(refreshTask)
        overlayView?.let { view -> runCatching { windowManager.removeView(view) } }
        overlayView = null
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(KEY_HUD_RUNNING, false).apply()
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
