package com.example.ui.theme

import android.graphics.Path as AndroidPath
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.star
import androidx.graphics.shapes.toPath

/**
 * Android 17 / Material 3 Expressive procedural shapes and thread-safe morphing outlines.
 */
object ExpressivePolygons {
    val Cookie8: RoundedPolygon by lazy {
        RoundedPolygon.star(
            numVerticesPerRadius = 8,
            radius = 1f,
            innerRadius = 0.78f,
            rounding = CornerRounding(0.28f),
            innerRounding = CornerRounding(0.28f)
        )
    }

    val Cookie12: RoundedPolygon by lazy {
        RoundedPolygon.star(
            numVerticesPerRadius = 12,
            radius = 1f,
            innerRadius = 0.80f,
            rounding = CornerRounding(0.24f),
            innerRounding = CornerRounding(0.24f)
        )
    }

    val Clover4: RoundedPolygon by lazy {
        RoundedPolygon.star(
            numVerticesPerRadius = 4,
            radius = 1f,
            innerRadius = 0.62f,
            rounding = CornerRounding(0.45f),
            innerRounding = CornerRounding(0.24f)
        )
    }

    val SoftBurst10: RoundedPolygon by lazy {
        RoundedPolygon.star(
            numVerticesPerRadius = 10,
            radius = 1f,
            innerRadius = 0.82f,
            rounding = CornerRounding(0.22f),
            innerRounding = CornerRounding(0.22f)
        )
    }

    val Squircle: RoundedPolygon by lazy {
        RoundedPolygon(
            numVertices = 4,
            radius = 1f,
            rounding = CornerRounding(0.42f)
        )
    }

    val RoundedHexagon: RoundedPolygon by lazy {
        RoundedPolygon(
            numVertices = 6,
            radius = 1f,
            rounding = CornerRounding(0.28f)
        )
    }

    val GemDiamond: RoundedPolygon by lazy {
        RoundedPolygon(
            numVertices = 4,
            radius = 1f,
            rounding = CornerRounding(0.24f)
        )
    }

    val SoftCircle: RoundedPolygon by lazy {
        RoundedPolygon(
            numVertices = 12,
            radius = 1f,
            rounding = CornerRounding(1f)
        )
    }

    val SunnyBurst: RoundedPolygon by lazy {
        RoundedPolygon.star(
            numVerticesPerRadius = 14,
            radius = 1f,
            innerRadius = 0.84f,
            rounding = CornerRounding(0.20f),
            innerRounding = CornerRounding(0.20f)
        )
    }

    val Flower7: RoundedPolygon by lazy {
        RoundedPolygon.star(
            numVerticesPerRadius = 7,
            radius = 1f,
            innerRadius = 0.68f,
            rounding = CornerRounding(0.36f),
            innerRounding = CornerRounding(0.26f)
        )
    }

    val PuffyPill: RoundedPolygon by lazy {
        RoundedPolygon.star(
            numVerticesPerRadius = 6,
            radius = 1f,
            innerRadius = 0.76f,
            rounding = CornerRounding(0.34f),
            innerRounding = CornerRounding(0.28f)
        )
    }

    val Star5: RoundedPolygon by lazy {
        RoundedPolygon.star(
            numVerticesPerRadius = 5,
            radius = 1f,
            innerRadius = 0.60f,
            rounding = CornerRounding(0.32f),
            innerRounding = CornerRounding(0.22f)
        )
    }

    val PetalCircle: RoundedPolygon by lazy {
        RoundedPolygon.star(
            numVerticesPerRadius = 8,
            radius = 1f,
            innerRadius = 0.72f,
            rounding = CornerRounding(0.38f),
            innerRounding = CornerRounding(0.32f)
        )
    }

    val Clover6: RoundedPolygon by lazy {
        RoundedPolygon.star(
            numVerticesPerRadius = 6,
            radius = 1f,
            innerRadius = 0.64f,
            rounding = CornerRounding(0.42f),
            innerRounding = CornerRounding(0.24f)
        )
    }

    val Star8: RoundedPolygon by lazy {
        RoundedPolygon.star(
            numVerticesPerRadius = 8,
            radius = 1f,
            innerRadius = 0.58f,
            rounding = CornerRounding(0.24f),
            innerRounding = CornerRounding(0.18f)
        )
    }

    val Scallop10: RoundedPolygon by lazy {
        RoundedPolygon.star(
            numVerticesPerRadius = 10,
            radius = 1f,
            innerRadius = 0.76f,
            rounding = CornerRounding(0.36f),
            innerRounding = CornerRounding(0.30f)
        )
    }

    val SoftTriangle: RoundedPolygon by lazy {
        RoundedPolygon(
            numVertices = 3,
            radius = 1f,
            rounding = CornerRounding(0.34f)
        )
    }

    val PillStar: RoundedPolygon by lazy {
        RoundedPolygon.star(
            numVerticesPerRadius = 4,
            radius = 1f,
            innerRadius = 0.74f,
            rounding = CornerRounding(0.38f),
            innerRounding = CornerRounding(0.32f)
        )
    }

    val Diamond8: RoundedPolygon by lazy {
        RoundedPolygon.star(
            numVerticesPerRadius = 4,
            radius = 1f,
            innerRadius = 0.56f,
            rounding = CornerRounding(0.18f),
            innerRounding = CornerRounding(0.22f)
        )
    }

    val SoftWave8: RoundedPolygon by lazy {
        RoundedPolygon.star(
            numVerticesPerRadius = 8,
            radius = 1f,
            innerRadius = 0.70f,
            rounding = CornerRounding(0.46f),
            innerRounding = CornerRounding(0.42f)
        )
    }

    val Lotus10: RoundedPolygon by lazy {
        RoundedPolygon.star(
            numVerticesPerRadius = 10,
            radius = 1f,
            innerRadius = 0.66f,
            rounding = CornerRounding(0.32f),
            innerRounding = CornerRounding(0.38f)
        )
    }

    val RibbonOval: RoundedPolygon by lazy {
        RoundedPolygon.star(
            numVerticesPerRadius = 2,
            radius = 1f,
            innerRadius = 0.64f,
            rounding = CornerRounding(0.55f),
            innerRounding = CornerRounding(0.45f)
        )
    }

    val SoftOctagon: RoundedPolygon by lazy {
        RoundedPolygon(
            numVertices = 8,
            radius = 1f,
            rounding = CornerRounding(0.30f)
        )
    }

    val RippleBurst: RoundedPolygon by lazy {
        RoundedPolygon.star(
            numVerticesPerRadius = 16,
            radius = 1f,
            innerRadius = 0.84f,
            rounding = CornerRounding(0.26f),
            innerRounding = CornerRounding(0.26f)
        )
    }

    val WaveGear8: RoundedPolygon by lazy {
        RoundedPolygon.star(
            numVerticesPerRadius = 8,
            radius = 1f,
            innerRadius = 0.74f,
            rounding = CornerRounding(0.18f),
            innerRounding = CornerRounding(0.32f)
        )
    }

    val Bloom12: RoundedPolygon by lazy {
        RoundedPolygon.star(
            numVerticesPerRadius = 12,
            radius = 1f,
            innerRadius = 0.69f,
            rounding = CornerRounding(0.42f),
            innerRounding = CornerRounding(0.28f)
        )
    }

    val ShieldOval: RoundedPolygon by lazy {
        RoundedPolygon(
            numVertices = 5,
            radius = 1f,
            rounding = CornerRounding(0.38f)
        )
    }

    val CapsuleCross: RoundedPolygon by lazy {
        RoundedPolygon.star(
            numVerticesPerRadius = 4,
            radius = 1f,
            innerRadius = 0.54f,
            rounding = CornerRounding(0.48f),
            innerRounding = CornerRounding(0.34f)
        )
    }

    val TeardropStar: RoundedPolygon by lazy {
        RoundedPolygon.star(
            numVerticesPerRadius = 6,
            radius = 1f,
            innerRadius = 0.56f,
            rounding = CornerRounding(0.46f),
            innerRounding = CornerRounding(0.22f)
        )
    }

    val HexBurst: RoundedPolygon by lazy {
        RoundedPolygon.star(
            numVerticesPerRadius = 6,
            radius = 1f,
            innerRadius = 0.80f,
            rounding = CornerRounding(0.20f),
            innerRounding = CornerRounding(0.26f)
        )
    }

    val Squiggle14: RoundedPolygon by lazy {
        RoundedPolygon.star(
            numVerticesPerRadius = 14,
            radius = 1f,
            innerRadius = 0.78f,
            rounding = CornerRounding(0.36f),
            innerRounding = CornerRounding(0.36f)
        )
    }

    val Bubble6: RoundedPolygon by lazy {
        RoundedPolygon(
            numVertices = 6,
            radius = 1f,
            rounding = CornerRounding(0.46f)
        )
    }
}

private class CachedShapeOutline(
    val size: Size,
    val layoutDirection: LayoutDirection,
    val quantizedKey: Int,
    val outline: Outline
)

class PolygonShape(
    private val polygon: RoundedPolygon,
    private val rotationDegrees: Float = 0f
) : Shape {
    private val basePath = polygon.toPath().asComposePath()
    private val matrix = Matrix()

    @Volatile
    private var cached: CachedShapeOutline? = null

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        if (size.width <= 0f || size.height <= 0f || !size.width.isFinite() || !size.height.isFinite()) {
            return Outline.Rectangle(Rect.Zero)
        }
        val prev = cached
        if (prev != null && prev.size == size && prev.layoutDirection == layoutDirection) {
            return prev.outline
        }
        val outPath = Path().apply { addPath(basePath) }
        matrix.reset()
        matrix.scale(size.width / 2f, size.height / 2f)
        matrix.translate(1f, 1f)
        if (rotationDegrees != 0f) {
            matrix.rotateZ(rotationDegrees)
        }
        outPath.transform(matrix)
        val outline = Outline.Generic(outPath)
        cached = CachedShapeOutline(size, layoutDirection, 0, outline)
        return outline
    }
}

class MorphPolygonShape(
    private val morph: Morph,
    private val progress: Float,
    private val rotationDegrees: Float = 0f
) : Shape {
    private val reusableAndroidPath = AndroidPath()
    private val matrix = Matrix()

    @Volatile
    private var cached: CachedShapeOutline? = null

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        if (size.width <= 0f || size.height <= 0f || !size.width.isFinite() || !size.height.isFinite()) {
            return Outline.Rectangle(Rect.Zero)
        }
        val clampedProgress = progress.coerceIn(0f, 1f)
        val quantized = (clampedProgress * 200f).toInt() * 3600 + ((rotationDegrees % 360f) * 10f).toInt()
        val prev = cached
        if (prev != null && prev.size == size && prev.layoutDirection == layoutDirection && prev.quantizedKey == quantized) {
            return prev.outline
        }
        reusableAndroidPath.rewind()
        morph.toPath(progress = clampedProgress, path = reusableAndroidPath)
        val composePath = Path().apply { asAndroidPath().set(reusableAndroidPath) }
        matrix.reset()
        matrix.scale(size.width / 2f, size.height / 2f)
        matrix.translate(1f, 1f)
        if (rotationDegrees != 0f) {
            matrix.rotateZ(rotationDegrees)
        }
        composePath.transform(matrix)
        val outline = Outline.Generic(composePath)
        cached = CachedShapeOutline(size, layoutDirection, quantized, outline)
        return outline
    }
}

class MorphPathBuffer {
    private val androidPath = AndroidPath()
    private val matrix = Matrix()
    val composePath = Path()
    private val unscaledComposePath = Path()

    private var cachedMorph: Morph? = null
    private var cachedQuantizedProgress: Int = -1
    private var cachedWidth: Float = -1f
    private var cachedHeight: Float = -1f
    private var cachedRotBucket: Int = Int.MIN_VALUE
    private var cachedTopLeftX: Float = Float.NaN
    private var cachedTopLeftY: Float = Float.NaN

    fun build(
        morph: Morph,
        progress: Float,
        width: Float,
        height: Float,
        rotationDegrees: Float = 0f,
        topLeft: androidx.compose.ui.geometry.Offset = androidx.compose.ui.geometry.Offset.Zero
    ): Path {
        if (width <= 0f || height <= 0f) {
            composePath.rewind()
            cachedWidth = width
            cachedHeight = height
            return composePath
        }
        val clamped = progress.coerceIn(0f, 1f)
        val qProg = (clamped * 180f).toInt()
        val rotBucket = ((rotationDegrees % 360f) * 4f).toInt()

        if (cachedMorph === morph &&
            cachedQuantizedProgress == qProg &&
            cachedWidth == width &&
            cachedHeight == height &&
            cachedRotBucket == rotBucket &&
            cachedTopLeftX == topLeft.x &&
            cachedTopLeftY == topLeft.y
        ) {
            return composePath
        }

        if (cachedMorph !== morph || cachedQuantizedProgress != qProg) {
            androidPath.rewind()
            morph.toPath(progress = clamped, path = androidPath)
            unscaledComposePath.rewind()
            unscaledComposePath.asAndroidPath().set(androidPath)
            cachedMorph = morph
            cachedQuantizedProgress = qProg
        }

        composePath.rewind()
        composePath.addPath(unscaledComposePath)
        matrix.reset()
        if (topLeft.x != 0f || topLeft.y != 0f) {
            matrix.translate(topLeft.x, topLeft.y)
        }
        matrix.scale(width / 2f, height / 2f)
        matrix.translate(1f, 1f)
        if (rotationDegrees != 0f) {
            matrix.rotateZ(rotationDegrees)
        }
        composePath.transform(matrix)

        cachedWidth = width
        cachedHeight = height
        cachedRotBucket = rotBucket
        cachedTopLeftX = topLeft.x
        cachedTopLeftY = topLeft.y
        return composePath
    }
}

