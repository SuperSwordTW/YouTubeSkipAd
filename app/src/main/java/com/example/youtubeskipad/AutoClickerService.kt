package com.example.youtubeskipad

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class AutoClickerService : AccessibilityService() {

    companion object {
        var isEnabled = false
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (!isEnabled) return

        // Use rootInActiveWindow safely
        val rootNode = rootInActiveWindow ?: return

        try {
            findAndClick(rootNode)
        } catch (e: Exception) {
            // This prevents the "App keeps stopping" dialog
            e.printStackTrace()
        } finally {
            // Ensure we don't leak memory, but check if it's already recycled
            try { rootNode.recycle() } catch (e: Exception) {}
        }
    }

    private fun findAndClick(node: AccessibilityNodeInfo?) {
        if (node == null) return

        // 1. Check for the "Skip" text
        val text = node.text?.toString()
        val desc = node.contentDescription?.toString()

        if ((text != null && text.contains("Skip Ad", ignoreCase = true)) ||
            (desc != null && desc.contains("Skip Ad", ignoreCase = true))) {

            val rect = Rect()
            node.getBoundsInScreen(rect)

            // Only click if the button is actually visible on screen
            if (rect.width() > 0 && rect.height() > 0) {
                click(rect.centerX().toFloat(), rect.centerY().toFloat())
                return // Exit early once found
            }
        }

        // 2. Safely loop through children
        for (i in 0 until node.childCount) {
            val child = try { node.getChild(i) } catch (e: Exception) { null }
            if (child != null) {
                findAndClick(child)
                try { child.recycle() } catch (e: Exception) {}
            }
        }
    }

    private fun click(x: Float, y: Float) {
        val path = Path()
        path.moveTo(x, y)
        val builder = GestureDescription.Builder()
        builder.addStroke(GestureDescription.StrokeDescription(path, 0, 100))
        dispatchGesture(builder.build(), null, null)
    }

    override fun onInterrupt() {}
}