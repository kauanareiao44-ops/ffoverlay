package com.example.ffoverlay

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent

class AimAssistService : AccessibilityService() {

    var smooth = 0.35f

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
    }

    fun pullAim(centerX: Float, centerY: Float, targetX: Float, targetY: Float) {
        val dx = (targetX - centerX) * smooth
        val dy = (targetY - centerY) * smooth
        if (dx == 0f && dy == 0f) return

        val path = Path().apply {
            moveTo(centerX, centerY)
            lineTo(centerX + dx, centerY + dy)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0, 60)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        dispatchGesture(gesture, null, null)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    companion object {
        var instance: AimAssistService? = null
    }
}
