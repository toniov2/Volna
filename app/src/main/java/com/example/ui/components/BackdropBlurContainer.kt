package com.example.ui.components

import android.content.Context
import android.graphics.Canvas
import android.graphics.Path
import android.graphics.RectF
import android.graphics.RenderEffect
import android.graphics.RenderNode
import android.graphics.Shader
import android.os.Build
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import androidx.annotation.RequiresApi
import androidx.compose.ui.platform.ComposeView
import kotlin.math.roundToInt

/**
 * Container hosting:
 *  0: [contentContainer] (holds NavHost ComposeView; notifies [blurView] whenever it draws)
 *  1: [blurView] (API 31+ hardware RenderNode backdrop blur clipped to mini-player bounds)
 *  2: [bottomOverlayView] (WRAP_CONTENT bottom overlay for Mini-Player + NavigationBar + Snackbar)
 *  3: [fullOverlayView] (Full-screen overlay for FullScreenPlayerOverlay when visible)
 */
class VolnaBackdropHostLayout(context: Context) : FrameLayout(context) {

    private var isCapturingBackdrop = false

    val contentComposeView = ComposeView(context)

    private val contentWrapper = object : FrameLayout(context) {
        override fun dispatchDraw(canvas: Canvas) {
            super.dispatchDraw(canvas)
            if (!isCapturingBackdrop) {
                blurView.notifySourceDrawn()
            }
        }
    }.apply {
        addView(
            contentComposeView,
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
        )
    }

    val blurView: MiniPlayerBackdropBlurView = MiniPlayerBackdropBlurView(
        context = context,
        sourceView = contentWrapper,
        onCaptureStateChanged = { capturing -> isCapturingBackdrop = capturing }
    )

    val bottomOverlayComposeView = ComposeView(context).apply {
        setBackgroundColor(android.graphics.Color.TRANSPARENT)
    }

    val fullOverlayComposeView = ComposeView(context).apply {
        setBackgroundColor(android.graphics.Color.TRANSPARENT)
        visibility = View.GONE
    }

    init {
        setBackgroundColor(android.graphics.Color.TRANSPARENT)
        addView(contentWrapper, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        addView(blurView, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        addView(
            bottomOverlayComposeView,
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT, Gravity.BOTTOM)
        )
        addView(fullOverlayComposeView, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
    }

    fun updateMiniPlayerBlurSpec(
        enabled: Boolean,
        radiusPx: Float,
        cornerRadiusPx: Float,
        windowLeft: Float,
        windowTop: Float,
        windowRight: Float,
        windowBottom: Float
    ) {
        blurView.updateSpec(
            enabled = enabled,
            radiusPx = radiusPx,
            cornerRadiusPx = cornerRadiusPx,
            windowLeft = windowLeft,
            windowTop = windowTop,
            windowRight = windowRight,
            windowBottom = windowBottom
        )
    }
}

class MiniPlayerBackdropBlurView(
    context: Context,
    private val sourceView: View,
    private val onCaptureStateChanged: (Boolean) -> Unit
) : View(context) {

    private var blurEnabled = false
    private var blurRadiusPx = 24f
    private var cornerRadiusPx = 44f
    private val targetWindowRect = RectF()
    private val localRect = RectF()
    private val clipPath = Path()
    private val windowLocation = IntArray(2)
    private var api31Renderer: Any? = null

    init {
        isClickable = false
        isFocusable = false
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
        setWillNotDraw(false)
    }

    fun updateSpec(
        enabled: Boolean,
        radiusPx: Float,
        cornerRadiusPx: Float,
        windowLeft: Float,
        windowTop: Float,
        windowRight: Float,
        windowBottom: Float
    ) {
        val clampedRadius = radiusPx.coerceIn(4f, 64f)
        val hasChanged = blurEnabled != enabled ||
            kotlin.math.abs(blurRadiusPx - clampedRadius) > 0.5f ||
            kotlin.math.abs(this.cornerRadiusPx - cornerRadiusPx) > 0.5f ||
            kotlin.math.abs(targetWindowRect.left - windowLeft) > 0.5f ||
            kotlin.math.abs(targetWindowRect.top - windowTop) > 0.5f ||
            kotlin.math.abs(targetWindowRect.right - windowRight) > 0.5f ||
            kotlin.math.abs(targetWindowRect.bottom - windowBottom) > 0.5f

        blurEnabled = enabled
        blurRadiusPx = clampedRadius
        this.cornerRadiusPx = cornerRadiusPx
        targetWindowRect.set(windowLeft, windowTop, windowRight, windowBottom)

        val shouldShow = enabled &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            targetWindowRect.width() > 4f &&
            targetWindowRect.height() > 4f

        visibility = if (shouldShow) VISIBLE else GONE
        if (shouldShow && hasChanged) {
            invalidate()
        }
    }

    fun notifySourceDrawn() {
        if (visibility == VISIBLE && blurEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            invalidate()
        }
    }

    override fun onDraw(canvas: Canvas) {
        if (!blurEnabled ||
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            !canvas.isHardwareAccelerated ||
            targetWindowRect.width() <= 4f ||
            targetWindowRect.height() <= 4f
        ) {
            return
        }

        getLocationInWindow(windowLocation)
        val left = (targetWindowRect.left - windowLocation[0]).coerceAtLeast(0f)
        val top = (targetWindowRect.top - windowLocation[1]).coerceAtLeast(0f)
        val right = (targetWindowRect.right - windowLocation[0]).coerceAtMost(width.toFloat())
        val bottom = (targetWindowRect.bottom - windowLocation[1]).coerceAtMost(height.toFloat())

        val w = (right - left).roundToInt()
        val h = (bottom - top).roundToInt()
        if (w <= 2 || h <= 2) return

        localRect.set(left, top, right, bottom)
        clipPath.reset()
        clipPath.addRoundRect(localRect, cornerRadiusPx, cornerRadiusPx, Path.Direction.CW)

        val renderer = (api31Renderer as? Api31BlurRenderer)
            ?: Api31BlurRenderer().also { api31Renderer = it }

        val saveCount = canvas.save()
        try {
            canvas.clipPath(clipPath)
            onCaptureStateChanged(true)
            renderer.drawBlurredRegion(
                canvas = canvas,
                sourceView = sourceView,
                left = left,
                top = top,
                width = w,
                height = h,
                radiusPx = blurRadiusPx
            )
        } finally {
            onCaptureStateChanged(false)
            canvas.restoreToCount(saveCount)
        }
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private class Api31BlurRenderer {
        private val renderNode = RenderNode("VolnaMiniPlayerBackdrop")
        private var lastRadius = -1f

        fun drawBlurredRegion(
            canvas: Canvas,
            sourceView: View,
            left: Float,
            top: Float,
            width: Int,
            height: Int,
            radiusPx: Float
        ) {
            renderNode.setPosition(0, 0, width, height)
            if (kotlin.math.abs(lastRadius - radiusPx) > 0.5f) {
                lastRadius = radiusPx
                renderNode.setRenderEffect(
                    RenderEffect.createBlurEffect(radiusPx, radiusPx, Shader.TileMode.CLAMP)
                )
            }
            val recording = renderNode.beginRecording(width, height)
            try {
                recording.translate(-left, -top)
                sourceView.draw(recording)
            } finally {
                renderNode.endRecording()
            }
            canvas.translate(left, top)
            canvas.drawRenderNode(renderNode)
        }
    }
}
