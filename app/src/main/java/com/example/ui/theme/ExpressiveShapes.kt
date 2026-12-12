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
}

class PolygonShape(
    private val polygon: RoundedPolygon,
    private val rotationDegrees: Float = 0f
) : Shape {
    private val basePath = polygon.toPath().asComposePath()

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        if (size.width <= 0f || size.height <= 0f || !size.width.isFinite() || !size.height.isFinite()) {
            return Outline.Rectangle(Rect.Zero)
        }
        val outPath = Path().apply { addPath(basePath) }
        val matrix = Matrix().apply {
            scale(size.width / 2f, size.height / 2f)
            translate(1f, 1f)
            if (rotationDegrees != 0f) {
                rotateZ(rotationDegrees)
            }
        }
        outPath.transform(matrix)
        return Outline.Generic(outPath)
    }
}

class MorphPolygonShape(
    private val morph: Morph,
    private val progress: Float,
    private val rotationDegrees: Float = 0f
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        if (size.width <= 0f || size.height <= 0f || !size.width.isFinite() || !size.height.isFinite()) {
            return Outline.Rectangle(Rect.Zero)
        }
        val androidPath = AndroidPath()
        morph.toPath(progress = progress.coerceIn(0f, 1f), path = androidPath)
        val composePath = Path().apply { asAndroidPath().set(androidPath) }
        val matrix = Matrix().apply {
            scale(size.width / 2f, size.height / 2f)
            translate(1f, 1f)
            if (rotationDegrees != 0f) {
                rotateZ(rotationDegrees)
            }
        }
        composePath.transform(matrix)
        return Outline.Generic(composePath)
    }
}
