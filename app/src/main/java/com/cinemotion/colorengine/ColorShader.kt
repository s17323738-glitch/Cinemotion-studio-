package com.cinemotion.colorengine

/** OpenGL ES 2.0 fragment shader for real-time image color adjustments. */
internal object ColorShader {
    const val VERTEX = """
        attribute vec4 aPosition;
        attribute vec2 aTexCoord;
        varying vec2 vTexCoord;
        void main() {
            gl_Position = aPosition;
            vTexCoord = aTexCoord;
        }
    """

    const val FRAGMENT = """
        precision mediump float;
        varying vec2 vTexCoord;
        uniform sampler2D uTexture;
        uniform float uBrightness;
        uniform float uExposure;
        uniform float uContrast;
        uniform float uSaturation;
        uniform float uTemperature;

        void main() {
            vec4 source = texture2D(uTexture, vTexCoord);
            vec3 color = source.rgb;
            color *= exp2(uExposure);
            color += vec3(uBrightness);
            color = (color - vec3(0.5)) * uContrast + vec3(0.5);
            color.r += uTemperature * 0.10;
            color.b -= uTemperature * 0.10;
            float luma = dot(color, vec3(0.2126, 0.7152, 0.0722));
            color = mix(vec3(luma), color, uSaturation);
            gl_FragColor = vec4(clamp(color, 0.0, 1.0), source.a);
        }
    """
}
