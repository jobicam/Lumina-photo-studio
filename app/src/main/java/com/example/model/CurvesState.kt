package com.example.model

import kotlin.math.abs
import kotlin.math.sqrt

enum class CurveChannel(val label: String) {
    RGB("RGB"),
    RED("Red"),
    GREEN("Green"),
    BLUE("Blue")
}

enum class CurvePreset {
    LINEAR,
    SOFT_S,
    CRISP_S,
    MATTE_FADE,
    HIGH_KEY,
    MOODY_DARK;

    fun toSingleCurve(): SingleCurve = when (this) {
        LINEAR -> SingleCurve()
        SOFT_S -> SingleCurve(
            listOf(
                CurvePoint(0f, 0f),
                CurvePoint(0.25f, 0.21f),
                CurvePoint(0.75f, 0.79f),
                CurvePoint(1f, 1f)
            )
        )
        CRISP_S -> SingleCurve(
            listOf(
                CurvePoint(0f, 0f),
                CurvePoint(0.22f, 0.15f),
                CurvePoint(0.50f, 0.50f),
                CurvePoint(0.78f, 0.85f),
                CurvePoint(1f, 1f)
            )
        )
        MATTE_FADE -> SingleCurve(
            listOf(
                CurvePoint(0f, 0.09f),
                CurvePoint(0.24f, 0.24f),
                CurvePoint(0.76f, 0.78f),
                CurvePoint(1f, 0.94f)
            )
        )
        HIGH_KEY -> SingleCurve(
            listOf(
                CurvePoint(0f, 0.02f),
                CurvePoint(0.45f, 0.58f),
                CurvePoint(1f, 1f)
            )
        )
        MOODY_DARK -> SingleCurve(
            listOf(
                CurvePoint(0f, 0f),
                CurvePoint(0.35f, 0.25f),
                CurvePoint(0.75f, 0.68f),
                CurvePoint(1f, 0.92f)
            )
        )
    }

    fun matches(curve: SingleCurve, tolerance: Float = 0.015f): Boolean {
        val target = toSingleCurve().points
        if (curve.points.size != target.size) return false
        return curve.points.zip(target).all { (a, b) ->
            abs(a.x - b.x) <= tolerance && abs(a.y - b.y) <= tolerance
        }
    }
}

data class CurvePoint(
    val x: Float, // 0.0 to 1.0
    val y: Float  // 0.0 to 1.0
)

data class SingleCurve(
    val points: List<CurvePoint> = listOf(CurvePoint(0f, 0f), CurvePoint(1f, 1f))
) {
    fun isLinear(): Boolean {
        if (points.size < 2) return true
        val first = points.first()
        val last = points.last()
        if (first.x > 0.002f || last.x < 0.998f) return false
        return points.all { abs(it.y - it.x) < 0.003f }
    }

    /**
     * Prepares strictly increasing control points and Fritsch-Carlson monotonic cubic Hermite
     * tangents so evaluation and batch sampling produce smooth, overshoot-free curves.
     */
    private class SplineCache(rawPoints: List<CurvePoint>) {
        val pts: List<CurvePoint>
        val tangents: FloatArray

        init {
            val sorted = rawPoints
                .map { CurvePoint(it.x.coerceIn(0f, 1f), it.y.coerceIn(0f, 1f)) }
                .sortedBy { it.x }

            val sanitized = ArrayList<CurvePoint>(sorted.size)
            for (pt in sorted) {
                if (sanitized.isEmpty() || pt.x - sanitized.last().x >= 0.0005f) {
                    sanitized.add(pt)
                } else {
                    sanitized[sanitized.lastIndex] = pt
                }
            }
            pts = sanitized
            val n = pts.size
            tangents = FloatArray(n)

            if (n >= 3) {
                val deltas = FloatArray(n - 1)
                for (k in 0 until n - 1) {
                    val dx = (pts[k + 1].x - pts[k].x).coerceAtLeast(0.0001f)
                    deltas[k] = (pts[k + 1].y - pts[k].y) / dx
                }

                tangents[0] = deltas[0]
                tangents[n - 1] = deltas[n - 2]

                for (k in 1 until n - 1) {
                    val d0 = deltas[k - 1]
                    val d1 = deltas[k]
                    tangents[k] = if (d0 * d1 <= 0f) {
                        0f
                    } else {
                        0.5f * (d0 + d1)
                    }
                }

                // Fritsch-Carlson monotonicity clamp to prevent overshoot
                for (k in 0 until n - 1) {
                    val d = deltas[k]
                    if (abs(d) < 1e-6f) {
                        tangents[k] = 0f
                        tangents[k + 1] = 0f
                    } else {
                        val alpha = tangents[k] / d
                        val beta = tangents[k + 1] / d
                        val magSq = alpha * alpha + beta * beta
                        if (magSq > 9f) {
                            val tau = 3f / sqrt(magSq)
                            tangents[k] = tau * alpha * d
                            tangents[k + 1] = tau * beta * d
                        }
                    }
                }
            }
        }

        fun evaluateAt(x: Float): Float {
            val clampedX = x.coerceIn(0f, 1f)
            val n = pts.size
            if (n == 0) return clampedX
            if (n == 1) return pts[0].y.coerceIn(0f, 1f)
            if (clampedX <= pts[0].x) return pts[0].y.coerceIn(0f, 1f)
            if (clampedX >= pts[n - 1].x) return pts[n - 1].y.coerceIn(0f, 1f)

            if (n == 2) {
                val h = (pts[1].x - pts[0].x).coerceAtLeast(0.0001f)
                val t = ((clampedX - pts[0].x) / h).coerceIn(0f, 1f)
                return (pts[0].y + (pts[1].y - pts[0].y) * t).coerceIn(0f, 1f)
            }

            // Locate segment containing clampedX
            var seg = 0
            for (i in 0 until n - 1) {
                if (clampedX <= pts[i + 1].x) {
                    seg = i
                    break
                }
            }
            val pA = pts[seg]
            val pB = pts[seg + 1]
            val h = (pB.x - pA.x).coerceAtLeast(0.0001f)
            val t = ((clampedX - pA.x) / h).coerceIn(0f, 1f)
            val t2 = t * t
            val t3 = t2 * t

            val h00 = 2f * t3 - 3f * t2 + 1f
            val h10 = t3 - 2f * t2 + t
            val h01 = -2f * t3 + 3f * t2
            val h11 = t3 - t2

            val y = h00 * pA.y + h10 * h * tangents[seg] + h01 * pB.y + h11 * h * tangents[seg + 1]
            return y.coerceIn(0f, 1f)
        }
    }

    /**
     * Evaluates y given an input x in [0f, 1f] using Fritsch-Carlson monotonic cubic spline
     * (exact linear interpolation for 2 collinear endpoints).
     */
    fun evaluate(x: Float): Float = SplineCache(points).evaluateAt(x)

    /**
     * Samples [sampleCount] evenly spaced normalized Y values across [0f..1f] in a single pass.
     */
    fun sampleNormalized(sampleCount: Int = 65): FloatArray {
        val count = sampleCount.coerceAtLeast(2)
        val cache = SplineCache(points)
        val denom = (count - 1).toFloat()
        return FloatArray(count) { idx ->
            cache.evaluateAt(idx / denom)
        }
    }

    /**
     * Builds a 256-entry lookup table (LUT) in a single spline pass.
     */
    fun buildLut(): IntArray {
        val cache = SplineCache(points)
        return IntArray(256) { i ->
            val normY = cache.evaluateAt(i / 255f)
            (normY * 255f + 0.5f).toInt().coerceIn(0, 255)
        }
    }
}

data class CurvesState(
    val rgb: SingleCurve = SingleCurve(),
    val red: SingleCurve = SingleCurve(),
    val green: SingleCurve = SingleCurve(),
    val blue: SingleCurve = SingleCurve(),
    val activeChannel: CurveChannel = CurveChannel.RGB
) {
    val isDefault: Boolean
        get() = rgb.isLinear() && red.isLinear() && green.isLinear() && blue.isLinear()

    fun getCurve(channel: CurveChannel): SingleCurve = when (channel) {
        CurveChannel.RGB -> rgb
        CurveChannel.RED -> red
        CurveChannel.GREEN -> green
        CurveChannel.BLUE -> blue
    }

    fun editedChannelCount(): Int = listOf(rgb, red, green, blue).count { !it.isLinear() }

    fun getActiveCurve(): SingleCurve = getCurve(activeChannel)

    fun updateActiveCurve(newCurve: SingleCurve): CurvesState = when (activeChannel) {
        CurveChannel.RGB -> copy(rgb = newCurve)
        CurveChannel.RED -> copy(red = newCurve)
        CurveChannel.GREEN -> copy(green = newCurve)
        CurveChannel.BLUE -> copy(blue = newCurve)
    }

    fun resetActiveCurve(): CurvesState = updateActiveCurve(SingleCurve())

    fun resetAll(): CurvesState = CurvesState(activeChannel = activeChannel)
}
