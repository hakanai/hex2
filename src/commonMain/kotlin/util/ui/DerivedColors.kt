package garden.ephemeral.hex.ui

import androidx.compose.ui.graphics.Color
import garden.ephemeral.hex.util.ui.Okhsl
import garden.ephemeral.hex.util.ui.toColor
import garden.ephemeral.hex.util.ui.toOkhsl

internal fun derivedColor(
    baseColor: Color,
    saturationMultiplier: Float,
    lightnessAddend: Float,
    alphaMultiplier: Float
): Color {
    val baseColorHsl = baseColor.toOkhsl()
    val derivedColorHsl = Okhsl(
        hue = baseColorHsl.hue,
        saturation = (baseColorHsl.saturation * saturationMultiplier).coerceIn(0.0f, 1.0f),
        lightness = (baseColorHsl.lightness + lightnessAddend)
    )

    val newAlpha = (baseColor.alpha * alphaMultiplier).coerceIn(0.0f, 1.0f)

    return derivedColorHsl.toColor().copy(
        alpha = newAlpha
    )
}
