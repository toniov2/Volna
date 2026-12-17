package com.example.ui.components

import android.content.Context
import android.graphics.Canvas
import android.graphics.Path
import android.graphics.RectF
import android.graphics.RenderEffect
import android.graphics.RenderNode
import android.graphics.Shader
import android.os.Build
import android.os.SystemClock
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import androidx.annotation.RequiresApi
import androidx.compose.ui.platform.ComposeView
import androidx.core.view.isVisible
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Container hosting:
 *  0: [contentWrapper] (holds NavHost ComposeView; coalesces redraw notifications for [blurView])
 *  1: [blurView] (API 31+ hardware RenderNode backdrop blur clipped to mini-player and bottom nav bar bounds)
 *  2: [bottomOverlayComposeView] (WRAP_CONTENT bottom overlay for Mini-Player + NavigationBar + Snackbar)
 *  3: [fullOverlayComposeView] (Full-screen overlay for FullScreenPlayerOverlay when visible)
 */
class VolnaBackdropHostLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private var isCapturingBackdrop = false

    val contentComposeView = ComposeView(context)

    private val contentWrapper = object : FrameLayout(context) {
        override fun dispatchDraw(canvas: Canvas) {
            super.dispatchDraw(canvas)
            if (!isCapturingBackdrop && blurView.isTrackingRequired()) {
                blurView.notifySourceDrawn()
            }
        }
    }.apply {
        addView(
            contentComposeView,
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
        )
    }

    val blurView: MiniPlayerBackdropBlurView = MiniPlayerBackdropBlurView(context).apply {
        attachSource(
            sourceView = contentWrapper,
            onCaptureStateChanged = { capturing -> isCapturingBackdrop = capturing }
        )
    }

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
        blurView.updateRegionSpec(
            regionIndex = MiniPlayerBackdropBlurView.REGION_MINI_PLAYER,
            enabled = enabled,
            radiusPx = radiusPx,
            cornerRadiusPx = cornerRadiusPx,
            windowLeft = windowLeft,
            windowTop = windowTop,
            windowRight = windowRight,
            windowBottom = windowBottom
        )
    }

    fun updateNavBarBlurSpec(
        enabled: Boolean,
        radiusPx: Float,
        cornerRadiusPx: Float,
        windowLeft: Float,
        windowTop: Float,
        windowRight: Float,
        windowBottom: Float
    ) {
        blurView.updateRegionSpec(
            regionIndex = MiniPlayerBackdropBlurView.REGION_NAV_BAR,
            enabled = enabled,
            radiusPx = radiusPx,
            cornerRadiusPx = cornerRadiusPx,
            windowLeft = windowLeft,
            windowTop = windowTop,
            windowRight = windowRight,
            windowBottom = windowBottom
        )
    }

    private var appliedOverlayBlurRadiusPx: Float = -1f

    fun setBackgroundBlurFraction(
        fraction: Float,
        maxRadiusDp: Float = 20f,
        isOpaqueFullOverlay: Boolean = false
    ) {
        val clamped = fraction.coerceIn(0f, 1f)
        blurView.setOverlaySuppressed(clamped >= 0.12f)
        if (isOpaqueFullOverlay && clamped >= 0.98f) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                applyOverlayBlurApi31(0f, minStepPx = 0.8f)
            }
            return
        }
        val targetRadiusPx = maxRadiusDp.coerceIn(4f, 32f) * resources.displayMetrics.density * clamped
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val effectiveRadius = if (clamped <= 0.02f || targetRadiusPx < 1f) 0f else targetRadiusPx
            val minStep = if (clamped >= 0.98f) 0.8f else 4.0f
            applyOverlayBlurApi31(effectiveRadius, minStepPx = minStep)
        }
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private fun applyOverlayBlurApi31(radiusPx: Float, minStepPx: Float = 4.0f) {
        if (radiusPx <= 0f) {
            if (appliedOverlayBlurRadiusPx != 0f) {
                appliedOverlayBlurRadiusPx = 0f
                contentWrapper.setRenderEffect(null)
                bottomOverlayComposeView.setRenderEffect(null)
            }
            return
        }
        if (abs(appliedOverlayBlurRadiusPx - radiusPx) < minStepPx) return
        appliedOverlayBlurRadiusPx = radiusPx
        val effect = RenderEffect.createBlurEffect(radiusPx, radiusPx, Shader.TileMode.CLAMP)
        contentWrapper.setRenderEffect(effect)
        bottomOverlayComposeView.setRenderEffect(effect)
    }
}

class MiniPlayerBackdropBlurView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private class BlurRegionSpec {
        var enabled = false
        var radiusPx = 24f
        var cornerRadiusPx = 44f
        val windowRect = RectF()
        val localRect = RectF()
        val cachedClipRect = RectF()
        var cachedClipCorner = -1f
        val clipPath = Path()
    }

    private var sourceView: View? = null
    private var onCaptureStateChanged: ((Boolean) -> Unit)? = null
    private val regions = Array(2) { BlurRegionSpec() }
    private val windowLocation = IntArray(2)
    private var pendingInvalidate = false
    private var delayedSettleScheduled = false
    private var lastCaptureUptimeMs = 0L
    private var overlaySuppressed = false
    private var hasAnyVisibleRegion = false
    private var sourceDirty = true
    private val settleRunnable = Runnable {
        delayedSettleScheduled = false
        if (isVisible && hasAnyVisibleRegion && !overlaySuppressed && !pendingInvalidate) {
            pendingInvalidate = true
            postInvalidateOnAnimation()
        }
    }

    private val sharedRenderer: Any? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Api31BlurRenderer("VolnaBackdropShared")
    } else {
        null
    }

    init {
        isClickable = false
        isFocusable = false
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
        setWillNotDraw(false)
        visibility = GONE
    }

    fun attachSource(
        sourceView: View,
        onCaptureStateChanged: (Boolean) -> Unit
    ) {
        this.sourceView = sourceView
        this.onCaptureStateChanged = onCaptureStateChanged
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
        updateRegionSpec(
            regionIndex = REGION_MINI_PLAYER,
            enabled = enabled,
            radiusPx = radiusPx,
            cornerRadiusPx = cornerRadiusPx,
            windowLeft = windowLeft,
            windowTop = windowTop,
            windowRight = windowRight,
            windowBottom = windowBottom
        )
    }

    fun updateRegionSpec(
        regionIndex: Int,
        enabled: Boolean,
        radiusPx: Float,
        cornerRadiusPx: Float,
        windowLeft: Float,
        windowTop: Float,
        windowRight: Float,
        windowBottom: Float
    ) {
        if (regionIndex !in regions.indices) return
        val region = regions[regionIndex]
        val clampedRadius = radiusPx.coerceIn(4f, 64f)
        val hasChanged = region.enabled != enabled ||
            abs(region.radiusPx - clampedRadius) > 0.5f ||
            abs(region.cornerRadiusPx - cornerRadiusPx) > 0.5f ||
            abs(region.windowRect.left - windowLeft) > 0.5f ||
            abs(region.windowRect.top - windowTop) > 0.5f ||
            abs(region.windowRect.right - windowRight) > 0.5f ||
            abs(region.windowRect.bottom - windowBottom) > 0.5f

        region.enabled = enabled
        region.radiusPx = clampedRadius
        region.cornerRadiusPx = cornerRadiusPx
        region.windowRect.set(windowLeft, windowTop, windowRight, windowBottom)

        val wasAnyVisible = hasAnyVisibleRegion
        val anyVisible = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            regions.any { it.enabled && it.windowRect.width() > 4f && it.windowRect.height() > 4f }
        hasAnyVisibleRegion = anyVisible
        if (!wasAnyVisible && anyVisible) {
            sourceDirty = true
        }

        visibility = if (anyVisible && !overlaySuppressed) VISIBLE else GONE
        if (anyVisible && !overlaySuppressed && hasChanged) {
            scheduleFrameInvalidate()
        }
    }

    fun setOverlaySuppressed(suppressed: Boolean) {
        if (overlaySuppressed == suppressed) return
        overlaySuppressed = suppressed
        if (suppressed) {
            removeCallbacks(settleRunnable)
            delayedSettleScheduled = false
            pendingInvalidate = false
            visibility = GONE
        } else {
            sourceDirty = true
            visibility = if (hasAnyVisibleRegion) VISIBLE else GONE
            if (hasAnyVisibleRegion) {
                scheduleFrameInvalidate()
            }
        }
    }

    fun isTrackingRequired(): Boolean =
        !overlaySuppressed && hasAnyVisibleRegion && isVisible

    fun notifySourceDrawn() {
        if (!isTrackingRequired()) return
        sourceDirty = true
        scheduleFrameInvalidate()
    }

    private fun scheduleFrameInvalidate() {
        if (pendingInvalidate || overlaySuppressed) return
        val now = SystemClock.uptimeMillis()
        val elapsed = now - lastCaptureUptimeMs
        if (elapsed >= 64L) {
            pendingInvalidate = true
            postInvalidateOnAnimation()
        } else if (!delayedSettleScheduled) {
            delayedSettleScheduled = true
            postDelayed(settleRunnable, (64L - elapsed).coerceAtLeast(1L))
        }
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(settleRunnable)
        delayedSettleScheduled = false
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        pendingInvalidate = false
        if (overlaySuppressed) return
        val src = sourceView ?: return
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || !canvas.isHardwareAccelerated) {
            return
        }
        val renderer = sharedRenderer as? Api31BlurRenderer ?: return
        lastCaptureUptimeMs = SystemClock.uptimeMillis()

        getLocationInWindow(windowLocation)
        val winX = windowLocation[0].toFloat()
        val winY = windowLocation[1].toFloat()
        val viewW = width.toFloat()
        val viewH = height.toFloat()

        var uLeft = Float.MAX_VALUE
        var uTop = Float.MAX_VALUE
        var uRight = -Float.MAX_VALUE
        var uBottom = -Float.MAX_VALUE
        var maxRadius = 0f
        var activeCount = 0

        for (i in regions.indices) {
            val region = regions[i]
            if (!region.enabled || region.windowRect.width() <= 4f || region.windowRect.height() <= 4f) {
                region.localRect.setEmpty()
                continue
            }
            val left = (region.windowRect.left - winX).coerceAtLeast(0f)
            val top = (region.windowRect.top - winY).coerceAtLeast(0f)
            val right = (region.windowRect.right - winX).coerceAtMost(viewW)
            val bottom = (region.windowRect.bottom - winY).coerceAtMost(viewH)
            if ((right - left) <= 2f || (bottom - top) <= 2f) {
                region.localRect.setEmpty()
                continue
            }
            region.localRect.set(left, top, right, bottom)
            if (region.cachedClipRect != region.localRect || abs(region.cachedClipCorner - region.cornerRadiusPx) > 0.5f) {
                region.cachedClipRect.set(region.localRect)
                region.cachedClipCorner = region.cornerRadiusPx
                region.clipPath.reset()
                region.clipPath.addRoundRect(
                    region.localRect,
                    region.cornerRadiusPx,
                    region.cornerRadiusPx,
                    Path.Direction.CW
                )
            }
            if (left < uLeft) uLeft = left
            if (top < uTop) uTop = top
            if (right > uRight) uRight = right
            if (bottom > uBottom) uBottom = bottom
            if (region.radiusPx > maxRadius) maxRadius = region.radiusPx
            activeCount++
        }

        if (activeCount == 0) return

        val unionW = (uRight - uLeft).roundToInt()
        val unionH = (uBottom - uTop).roundToInt()
        if (unionW <= 2 || unionH <= 2) return

        val needsCapture = sourceDirty || renderer.needsRecapture(uLeft, uTop, unionW, unionH, maxRadius)
        if (needsCapture) {
            sourceDirty = false
            onCaptureStateChanged?.invoke(true)
            try {
                renderer.captureUnionRegion(
                    sourceView = src,
                    left = uLeft,
                    top = uTop,
                    width = unionW,
                    height = unionH,
                    radiusPx = maxRadius
                )
            } finally {
                onCaptureStateChanged?.invoke(false)
            }
        }

        for (i in regions.indices) {
            val region = regions[i]
            if (region.localRect.isEmpty) continue
            val saveCount = canvas.save()
            try {
                canvas.clipPath(region.clipPath)
                renderer.drawCapturedUnion(canvas, uLeft, uTop, unionW, unionH)
            } finally {
                canvas.restoreToCount(saveCount)
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private class Api31BlurRenderer(name: String) {
        private val renderNode = RenderNode(name)
        private var lastRadius = -1f
        private var scaledW = 2
        private var scaledH = 2
        private var lastLeft = Float.NaN
        private var lastTop = Float.NaN
        private var lastUnionW = -1
        private var lastUnionH = -1
        private var lastInputRadius = -1f

        fun needsRecapture(
            left: Float,
            top: Float,
            width: Int,
            height: Int,
            radiusPx: Float
        ): Boolean {
            return !renderNode.hasDisplayList() ||
                abs(lastLeft - left) > 1f ||
                abs(lastTop - top) > 1f ||
                abs(lastUnionW - width) > 2 ||
                abs(lastUnionH - height) > 2 ||
                abs(lastInputRadius - radiusPx) > 1f
        }

        fun captureUnionRegion(
            sourceView: View,
            left: Float,
            top: Float,
            width: Int,
            height: Int,
            radiusPx: Float
        ) {
            lastLeft = left
            lastTop = top
            lastUnionW = width
            lastUnionH = height
            lastInputRadius = radiusPx

            // Downscale by 0.20x for ultra-fast GPU blur fill-rate and smooth glass falloff.
            val scale = 0.20f
            scaledW = (width * scale).roundToInt().coerceAtLeast(2)
            scaledH = (height * scale).roundToInt().coerceAtLeast(2)
            val scaledRadius = (radiusPx * scale).coerceIn(2f, 25f)

            renderNode.setPosition(0, 0, scaledW, scaledH)
            if (abs(lastRadius - scaledRadius) > 0.5f) {
                lastRadius = scaledRadius
                renderNode.setRenderEffect(
                    RenderEffect.createBlurEffect(scaledRadius, scaledRadius, Shader.TileMode.CLAMP)
                )
            }
            val recording = renderNode.beginRecording(scaledW, scaledH)
            try {
                recording.scale(scale, scale)
                recording.translate(-left, -top)
                sourceView.draw(recording)
            } finally {
                renderNode.endRecording()
            }
        }

        fun drawCapturedUnion(
            canvas: Canvas,
            left: Float,
            top: Float,
            width: Int,
            height: Int
        ) {
            canvas.translate(left, top)
            canvas.scale(width.toFloat() / scaledW.toFloat(), height.toFloat() / scaledH.toFloat())
            canvas.drawRenderNode(renderNode)
        }
    }

    companion object {
        const val REGION_MINI_PLAYER = 0
        const val REGION_NAV_BAR = 1
    }
}
