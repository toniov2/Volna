package com.example.ui.components

import android.content.Context
import android.graphics.Canvas
import android.graphics.Path
import android.graphics.RectF
import android.graphics.RenderEffect
import android.graphics.RenderNode
import android.graphics.Shader
import android.os.Build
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
        maxRadiusDp: Float = 20f
    ) {
        val clamped = fraction.coerceIn(0f, 1f)
        val targetRadiusPx = maxRadiusDp.coerceIn(4f, 32f) * resources.displayMetrics.density * clamped
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            applyOverlayBlurApi31(if (clamped <= 0.02f || targetRadiusPx < 1f) 0f else targetRadiusPx)
        }
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private fun applyOverlayBlurApi31(radiusPx: Float) {
        if (radiusPx <= 0f) {
            if (appliedOverlayBlurRadiusPx != 0f) {
                appliedOverlayBlurRadiusPx = 0f
                contentWrapper.setRenderEffect(null)
                bottomOverlayComposeView.setRenderEffect(null)
            }
            return
        }
        if (abs(appliedOverlayBlurRadiusPx - radiusPx) < 0.8f) return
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
        val clipPath = Path()
    }

    private var sourceView: View? = null
    private var onCaptureStateChanged: ((Boolean) -> Unit)? = null
    private val regions = Array(2) { BlurRegionSpec() }
    private val windowLocation = IntArray(2)
    private var pendingInvalidate = false

    private val renderers: Array<Any?> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Array(2) { Api31BlurRenderer("VolnaBackdropRegion$it") }
    } else {
        arrayOfNulls(2)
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

        val anyVisible = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            regions.any { it.enabled && it.windowRect.width() > 4f && it.windowRect.height() > 4f }

        visibility = if (anyVisible) VISIBLE else GONE
        if (anyVisible && hasChanged) {
            scheduleFrameInvalidate()
        }
    }

    fun notifySourceDrawn() {
        if (isVisible && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            regions.any { it.enabled && it.windowRect.width() > 4f && it.windowRect.height() > 4f }
        ) {
            scheduleFrameInvalidate()
        }
    }

    private fun scheduleFrameInvalidate() {
        if (!pendingInvalidate) {
            pendingInvalidate = true
            postInvalidateOnAnimation()
        }
    }

    override fun onDraw(canvas: Canvas) {
        pendingInvalidate = false
        val src = sourceView ?: return
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || !canvas.isHardwareAccelerated) {
            return
        }

        getLocationInWindow(windowLocation)
        val winX = windowLocation[0].toFloat()
        val winY = windowLocation[1].toFloat()
        val viewW = width.toFloat()
        val viewH = height.toFloat()

        for (i in regions.indices) {
            val region = regions[i]
            if (!region.enabled || region.windowRect.width() <= 4f || region.windowRect.height() <= 4f) {
                continue
            }
            val left = (region.windowRect.left - winX).coerceAtLeast(0f)
            val top = (region.windowRect.top - winY).coerceAtLeast(0f)
            val right = (region.windowRect.right - winX).coerceAtMost(viewW)
            val bottom = (region.windowRect.bottom - winY).coerceAtMost(viewH)

            val w = (right - left).roundToInt()
            val h = (bottom - top).roundToInt()
            if (w <= 2 || h <= 2) continue

            region.localRect.set(left, top, right, bottom)
            region.clipPath.reset()
            region.clipPath.addRoundRect(
                region.localRect,
                region.cornerRadiusPx,
                region.cornerRadiusPx,
                Path.Direction.CW
            )

            val renderer = renderers[i] as? Api31BlurRenderer ?: continue
            val saveCount = canvas.save()
            try {
                canvas.clipPath(region.clipPath)
                onCaptureStateChanged?.invoke(true)
                renderer.drawBlurredRegion(
                    canvas = canvas,
                    sourceView = src,
                    left = left,
                    top = top,
                    width = w,
                    height = h,
                    radiusPx = region.radiusPx
                )
            } finally {
                onCaptureStateChanged?.invoke(false)
                canvas.restoreToCount(saveCount)
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private class Api31BlurRenderer(name: String) {
        private val renderNode = RenderNode(name)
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
            // Downscale by 0.5x for 4x faster GPU blur fill-rate and cleaner glass falloff.
            val scale = 0.5f
            val scaledW = (width * scale).roundToInt().coerceAtLeast(2)
            val scaledH = (height * scale).roundToInt().coerceAtLeast(2)
            val scaledRadius = (radiusPx * scale).coerceIn(2f, 32f)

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
