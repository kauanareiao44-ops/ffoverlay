package com.example.ffoverlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.core.app.NotificationCompat

class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var overlayView: OverlayView? = null

    var fovRadius = 350f
    var fovColor = Color.RED
    var fovStroke = 3f
    var espEnabled = true
    var aimEnabled = true

    override fun onCreate() {
        super.onCreate()
        instance = this
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val notif = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(1, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(1, notif)
        }
        attachOverlay()
    }

    override fun onDestroy() {
        super.onDestroy()
        overlayView?.let { try { windowManager.removeView(it) } catch (_: Exception) {} }
        overlayView = null
        instance = null
    }

    private fun buildNotification(): Notification {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel("ov", "Overlay", NotificationManager.IMPORTANCE_LOW)
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(ch)
        }
        return NotificationCompat.Builder(this, "ov")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setContentTitle("FFOverlay ativo")
            .build()
    }

    private fun attachOverlay() {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else WindowManager.LayoutParams.TYPE_PHONE

        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START }

        overlayView = OverlayView().apply {
            fovRadiusPx = fovRadius
            fovPaint.color = fovColor
            fovPaint.strokeWidth = fovStroke
            espOn = espEnabled
        }
        windowManager.addView(overlayView, lp)
    }

    inner class OverlayView : View(this@OverlayService) {
        val fovPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; color = Color.GREEN; strokeWidth = 2f
        }
        val crossPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE; strokeWidth = 2f
        }
        var fovRadiusPx = 350f
        var espOn = true
        var boxes: List<RectF> = emptyList()

        override fun onDraw(canvas: Canvas) {
            val cx = width / 2f
            val cy = height / 2f
            canvas.drawLine(cx - 20f, cy, cx + 20f, cy, crossPaint)
            canvas.drawLine(cx, cy - 20f, cx, cy + 20f, crossPaint)
            canvas.drawCircle(cx, cy, fovRadiusPx, fovPaint)
            if (espOn) {
                for (b in boxes) {
                    val r = RectF(b.left * width, b.top * height, b.right * width, b.bottom * height)
                    canvas.drawRect(r, boxPaint)
                }
            }
        }
    }

    fun updateBoxes(normalized: List<RectF>) {
        overlayView?.boxes = normalized
        overlayView?.postInvalidate()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        var instance: OverlayService? = null
    }
}
