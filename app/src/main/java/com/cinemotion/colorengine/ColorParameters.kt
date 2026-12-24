package com.cinemotion.colorengine

/**
 * Normalized controls for Cinemotion's first color pipeline.
 * brightness: -1..1, exposure: -4..4 EV, contrast/saturation: 0..2,
 * temperature: -1..1 (cool to warm).
 */
data class ColorParameters(
    val brightness: Float = 0f,
    val exposure: Float = 0f,
    val contrast: Float = 1f,
    val saturation: Float = 1f,
    val temperature: Float = 0f
) {
    fun validated() = copy(
        brightness = brightness.coerceIn(-1f, 1f),
        exposure = exposure.coerceIn(-4f, 4f),
        contrast = contrast.coerceIn(0f, 2f),
        saturation = saturation.coerceIn(0f, 2f),
        temperature = temperature.coerceIn(-1f, 1f)
    )
}
