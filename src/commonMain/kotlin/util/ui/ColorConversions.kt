package garden.ephemeral.hex.ui

import androidx.compose.ui.graphics.Color
import kotlin.math.atan2
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

internal data class Okhsl(val hue: Float, val saturation: Float, val lightness: Float)

private data class LinearSrgb(val red: Float, val green: Float, val blue: Float)
private data class Oklab(val lightness: Float, val a: Float, val b: Float)
private data class Cusp(val cuspL: Float, val cuspC: Float)
private data class Cs(val c0: Float, val cMid: Float, val cMax: Float)
private data class STMax(val a: Float, val b: Float)

private const val PI = kotlin.math.PI.toFloat()

internal fun Color.toOkhsl(): Okhsl {
    val (lightness, a, b) = linearSrgbToOklab(
        LinearSrgb(
            red = srgbTransferFunctionInverse(red),
            green = srgbTransferFunctionInverse(green),
            blue = srgbTransferFunctionInverse(blue),
        )
    )

    val c = sqrt(a * a + b * b)
    val a1 = a / c
    val b1 = b / c

    val hue = 0.5f + (0.5f * atan2(-b, -a)) / PI

    val (c0, cMid, cMax) = getCs(Oklab(lightness = lightness, a = a1, b = b1))

    var saturation: Float
    if (c < cMid) {
        val k0 = 0.0f
        val k1 = 0.8f * c0
        val k2 = 1.0f - k1 / cMid

        val t = (c - k0) / (k1 + k2 * (c - k0))
        saturation = t * 0.8f
    } else {
        val k0 = cMid
        val k1 = (0.2f * cMid * cMid * 1.25f * 1.25f) / c0
        val k2 = 1.0f - k1 / (cMax - cMid)

        val t = (c - k0) / (k1 + k2 * (c - k0))
        saturation = 0.8f + 0.2f * t
    }

    val lightnessOut = toe(lightness)
    return Okhsl(hue = hue, saturation = saturation, lightness = lightnessOut)
}

internal fun Okhsl.toColor(): Color {
    if (lightness == 1.0f) {
        return Color.White
    } else if (lightness == 0.0f) {
        return Color.Black
    }

    val a = cos(2 * PI * hue)
    val b = sin(2 * PI * hue)
    val lightness2 = toeInverse(lightness)

    val (c0, cMid, cMax) = getCs(Oklab(lightness = lightness2, a = a, b = b))

    val t: Float
    val k0: Float
    val k1: Float
    val k2: Float
    if (saturation < 0.8) {
        t = 1.25f * saturation
        k0 = 0.0f
        k1 = 0.8f * c0
        k2 = 1.0f - k1 / cMid
    } else {
        t = 5.0f * (saturation - 0.8f)
        k0 = cMid
        k1 = (0.2f * cMid * cMid * 1.25f * 1.25f) / c0
        k2 = 1.0f - k1 / (cMax - cMid)
    }

    val c = k0 + (t * k1) / (1 - k2 * t)

    // If we would only use one of the Cs:
    // C = s * C_0
    // C = s * 1.25 * C_mid
    // C = s * C_max

    val (red, green, blue) = oklabToLinearSrgb(Oklab(lightness = lightness2, a = c * a, b = c * b))
    return Color(
        red = 255 * srgbTransferFunction(red),
        green = 255 * srgbTransferFunction(green),
        blue = 255 * srgbTransferFunction(blue),
    )
}

private fun getCs(lab: Oklab): Cs {
    val (l, a, b) = lab
    val cusp = findCusp(a, b)

    val cMax = findGamutIntersection(a, b, l, 1.0f, l, cusp)
    val stMax = getSTMax(a, b, cusp)

    val sMid =
        0.11516993f + 1.0f / (+7.4477897f + 4.1590123f * b + a * (-2.1955736f + 1.751984f * b + a * (-2.1370494f - 10.02301f * b + a * (-4.2489457f + 5.387708f * b + 4.69891f * a))))

    val tMid =
        0.11239642f + 1.0f / (+1.6132032f - 0.6812438f * b + a * (+0.40370613f + 0.9014812f * b + a * (-0.27087942f + 0.6122399f * b + a * (+0.00299215f - 0.45399567f * b - 0.14661872f * a))))

    val k = cMax / min(l * stMax.a, (1.0f - l) * stMax.b)

    var cMid = 0.0f
    {
        val cA = l * sMid
        val cB = (1 - l) * tMid
        cMid = 0.9f * k * sqrt(sqrt(1.0f / (1.0f / (cA * cA * cA * cA) + 1.0f / (cB * cB * cB * cB))))
    }

    var c0 = 0.0f
    {
        val cA = l * 0.4f
        val cB = (1.0f - l) * 0.8f
        c0 = sqrt(1.0f / (1.0f / (cA * cA) + 1.0f / (cB * cB)))
    }

    return Cs(c0 = c0, cMid = cMid, cMax = cMax)
}

private fun toe(x: Float): Float {
    val k1 = 0.206f
    val k2 = 0.03f
    val k3 = (1 + k1) / (1 + k2)
    return 0.5f * (k3 * x - k1 + sqrt((k3 * x - k1) * (k3 * x - k1) + 4.0f * k2 * k3 * x))
}

private fun toeInverse(x: Float): Float {
    val k1 = 0.206f
    val k2 = 0.03f
    val k3 = (1 + k1) / (1 + k2)
    return (x * x + k1 * x) / (k3 * (x + k2))
}

private fun srgbTransferFunction(a: Float): Float {
    return if (0.0031308f >= a) {
        12.92f * a
    } else {
        1.055f * a.pow(0.41666666f) - 0.055f
    }
}

private fun srgbTransferFunctionInverse(a: Float): Float {
    return if (0.04045f < a) {
        ((a + 0.055f) / 1.055f).pow(2.4f)
    } else {
        a / 12.92f
    }
}

private fun oklabToLinearSrgb(lab: Oklab): LinearSrgb {
    val (lightness, a, b) = lab
    val long = lightness + 0.39633778f * a + 0.21580376f * b
    val medium = lightness - 0.105561346f * a - 0.06385417f * b
    val short = lightness - 0.08948418f * a - 1.2914855f * b

    val longCubed = long * long * long
    val mediumCubed = medium * medium * medium
    val shortCubed = short * short * short

    return LinearSrgb(
        red = +4.0767417f * longCubed - 3.3077116f * mediumCubed + 0.23096994f * shortCubed,
        green = -1.268438f * longCubed + 2.6097574f * mediumCubed - 0.34131938f * shortCubed,
        blue = -0.0041960864f * longCubed - 0.7034186f * mediumCubed + 1.7076147f * shortCubed
    )
}

private fun linearSrgbToOklab(rgb: LinearSrgb): Oklab {
    val (red, green, blue) = rgb
    val longCubed = 0.41222146f * red + 0.53633255f * green + 0.051445995f * blue
    val mediumCubed = 0.2119035f * red + 0.6806995f * green + 0.10739696f * blue
    val shortCubed = 0.08830246f * red + 0.28171885f * green + 0.6299787f * blue

    val long = cbrt(longCubed)
    val medium = cbrt(mediumCubed)
    val short = cbrt(shortCubed)

    return Oklab(
        lightness = 0.21045426f * long + 0.7936178f * medium - 0.004072047f * short,
        a = 1.9779985f * long - 2.4285922f * medium + 0.4505937f * short,
        b = 0.025904037f * long + 0.78277177f * medium - 0.80867577f * short
    )
}

private fun findCusp(a: Float, b: Float): Cusp {
    // First, find the maximum saturation (saturation S = C/L)
    val cuspS = computeMaxSaturation(a, b)

    // Convert to linear sRGB to find the first point where at least one of r,g or b >= 1:
    val (red, green, blue) = oklabToLinearSrgb(Oklab(lightness = 1.0f, a = cuspS * a, b = cuspS * b))
    val cuspL = cbrt(1.0f / maxOf(red, green, blue))
    val cuspC = cuspL * cuspS

    return Cusp(cuspL, cuspC)
}

// Finds intersection of the line defined by
// L = L0 * (1 - t) + t * L1
// C = t * C1
// a and b must be normalized so a^2 + b^2 == 1
private fun findGamutIntersection(
    a: Float,
    b: Float,
    l1: Float,
    c1: Float,
    l0: Float,
    cuspIn: Cusp? = null,
): Float {
    // Find the cusp of the gamut triangle
    val (cuspL, cuspC) = cuspIn ?: findCusp(a, b)

    // Find the intersection for upper and lower half separately
    var t: Float
    if ((l1 - l0) * cuspC - (cuspL - l0) * c1 <= 0.0f) {
        // Lower half
        t = (cuspC * l0) / (c1 * cuspL + cuspC * (l0 - l1))
    } else {
        // Upper half

        // First intersect with triangle
        t = (cuspC * (l0 - 1)) / (c1 * (cuspL - 1) + cuspC * (l0 - l1))

        // Then one-step Halley's method
        {
            val dL = l1 - l0
            val dC = c1

            val kLong = +0.39633778f * a + 0.21580376f * b
            val kMedium = -0.105561346f * a - 0.06385417f * b
            val kShort = -0.08948418f * a - 1.2914855f * b

            val longDt = dL + dC * kLong
            val mediumDt = dL + dC * kMedium
            val shortDt = dL + dC * kShort

            // If higher accuracy is required, 2 or 3 iterations of the following block can be used:
            {
                val l = l0 * (1.0f - t) + t * l1
                val c = t * c1

                val long = l + c * kLong
                val medium = l + c * kMedium
                val short = l + c * kShort

                val longCubed = long * long * long
                val mediumCubed = medium * medium * medium
                val shortCubed = short * short * short

                val longDt1 = 3.0f * longDt * long * long
                val mediumDt1 = 3.0f * mediumDt * medium * medium
                val shortDt1 = 3.0f * shortDt * short * short

                val longDt2 = 6.0f * longDt * longDt * long
                val mediumDt2 = 6.0f * mediumDt * mediumDt * medium
                val shortDt2 = 6.0f * shortDt * shortDt * short

                val r = 4.0767417f * longCubed - 3.3077116f * mediumCubed + 0.23096994f * shortCubed - 1
                val r1 = 4.0767417f * longDt1 - 3.3077116f * mediumDt1 + 0.23096994f * shortDt1
                val r2 = 4.0767417f * longDt2 - 3.3077116f * mediumDt2 + 0.23096994f * shortDt2

                val uR = r1 / (r1 * r1 - 0.5f * r * r2)
                var tR = -r * uR

                val g = -1.268438f * longCubed + 2.6097574f * mediumCubed - 0.34131938f * shortCubed - 1
                val g1 = -1.268438f * longDt1 + 2.6097574f * mediumDt1 - 0.34131938f * shortDt1
                val g2 = -1.268438f * longDt2 + 2.6097574f * mediumDt2 - 0.34131938f * shortDt2

                val uG = g1 / (g1 * g1 - 0.5f * g * g2)
                var tG = -g * uG

                val b = -0.0041960864f * longCubed - 0.7034186f * mediumCubed + 1.7076147f * shortCubed - 1
                val b1 = -0.0041960864f * longDt1 - 0.7034186f * mediumDt1 + 1.7076147f * shortDt1
                val b2 = -0.0041960864f * longDt2 - 0.7034186f * mediumDt2 + 1.7076147f * shortDt2

                val uB = b1 / (b1 * b1 - 0.5f * b * b2)
                var tB = -b * uB

                tR = if (uR >= 0.0f) tR else 10e5f
                tG = if (uG >= 0.0f) tG else 10e5f
                tB = if (uB >= 0.0f) tB else 10e5f

                t += minOf(tR, tG, tB)
            }
        }
    }

    return t
}

private fun getSTMax(a: Float, b: Float, cuspIn: Cusp? = null): STMax {
    val (l, c) = cuspIn ?: findCusp(a, b)

    return STMax(a = c / l, b = c / (1.0f - l))
}

// Finds the maximum saturation possible for a given hue that fits in sRGB
// Saturation here is defined as S = C/L
// a and b must be normalized so a^2 + b^2 == 1
private fun computeMaxSaturation(a: Float, b: Float): Float {
    // Max saturation will be when one of r, g or b goes below zero.

    // Select different coefficients depending on which component goes below zero first
    val k0: Float
    val k1: Float
    val k2: Float
    val k3: Float
    val k4: Float
    val wl: Float
    val wm: Float
    val ws: Float

    if (-1.88170328 * a - 0.80936493 * b > 1) {
        // Red component
        k0 = +1.1908628f
        k1 = +1.7657673f
        k2 = +0.5966264f
        k3 = +0.755152f
        k4 = +0.5677124f
        wl = +4.0767417f
        wm = -3.3077116f
        ws = +0.23096994f
    } else if (1.81444104 * a - 1.19445276 * b > 1) {
        // Green component
        k0 = +0.73956513f
        k1 = -0.45954403f
        k2 = +0.08285427f
        k3 = +0.1254107f
        k4 = +0.14503203f
        wl = -1.268438f
        wm = +2.6097574f
        ws = -0.34131938f
    } else {
        // Blue component
        k0 = +1.3573365f
        k1 = -0.00915799f
        k2 = -1.1513021f
        k3 = -0.50559604f
        k4 = +0.00692167f
        wl = -0.0041960864f
        wm = -0.7034186f
        ws = +1.7076147f
    }

    // Approximate max saturation using a polynomial:
    var saturation = k0 + k1 * a + k2 * b + k3 * a * a + k4 * a * b

    // Do one-step Halley's method to get closer
    // this gives an error less than 10e6, except for some blue hues where the dS/dh is close to infinite
    // this should be enough for most applications, otherwise do two/three steps

    val kLong = +0.39633778f * a + 0.21580376f * b
    val kMedium = -0.105561346f * a - 0.06385417f * b
    val kShort = -0.08948418f * a - 1.2914855f * b

    {
        val long = 1 + saturation * kLong
        val medium = 1 + saturation * kMedium
        val short = 1 + saturation * kShort

        val longCubed = long * long * long
        val mediumCubed = medium * medium * medium
        val shortCubed = short * short * short

        val longDs = 3 * kLong * long * long
        val mediumDs = 3 * kMedium * medium * medium
        val shortDs = 3 * kShort * short * short

        val longDs2 = 6 * kLong * kLong * long
        val mediumDs2 = 6 * kMedium * kMedium * medium
        val shortDs2 = 6 * kShort * kShort * short

        val f = wl * longCubed + wm * mediumCubed + ws * shortCubed
        val f1 = wl * longDs + wm * mediumDs + ws * shortDs
        val f2 = wl * longDs2 + wm * mediumDs2 + ws * shortDs2

        saturation = saturation - (f * f1) / (f1 * f1 - 0.5f * f * f2)
    }

    return saturation
}
