package com.cinemotion.colorengine

import android.app.Activity
import android.graphics.Color
import android.opengl.GLSurfaceView
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView

/**
 * CINEMOTION Color Studio — first interactive Android prototype.
 * The current preview is the renderer's calibration chart; video decoding
 * and export are planned for the next milestone.
 */
class MainActivity : Activity() {
    private lateinit var glView: GLSurfaceView
    private lateinit var renderer: ColorPreviewRenderer
    private val labels = mutableMapOf<String, TextView>()
    private val sliders = mutableMapOf<String, SeekBar>()
    private val initialProgress = mapOf(
        "Exposure" to 500, "Contrast" to 500, "Saturation" to 500,
        "Temperature" to 500, "Brightness" to 500
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(12, 14, 18)
        window.navigationBarColor = Color.rgb(12, 14, 18)
        window.decorView.setBackgroundColor(Color.rgb(12, 14, 18))

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(12, 14, 18))
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 18, 20, 14)
            setBackgroundColor(Color.rgb(20, 23, 29))
        }
        header.addView(text("CINEMOTION", 22f, Color.WHITE, true))
        header.addView(text("COLOR STUDIO  •  ENGINE PREVIEW", 10f, Color.rgb(110, 190, 170), true))
        root.addView(header)

        val previewFrame = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 12, 12, 8)
        }
        renderer = ColorPreviewRenderer()
        glView = GLSurfaceView(this).apply {
            setEGLContextClientVersion(2)
            setRenderer(renderer)
            renderMode = GLSurfaceView.RENDERMODE_WHEN_DIRTY
            setBackgroundColor(Color.BLACK)
        }
        previewFrame.addView(glView, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        previewFrame.addView(text(
            "CALIBRATION PREVIEW  •  VIDEO IMPORT IS COMING NEXT",
            10f, Color.rgb(145, 153, 166), true
        ).apply { gravity = Gravity.CENTER; setPadding(0, 8, 0, 4) })
        root.addView(previewFrame, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.15f
        ))

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 12, 18, 18)
            setBackgroundColor(Color.rgb(20, 23, 29))
        }
        controls.addView(text("PRIMARY CORRECTION", 12f, Color.WHITE, true))
        controls.addView(text("Adjust the live GPU preview", 10f, Color.rgb(145, 153, 166), false)
            .apply { setPadding(0, 3, 0, 8) })

        addSlider(controls, "Exposure", -4f, 4f, 0f) { value ->
            renderer.updateParameters { it.copy(exposure = value) }
        }
        addSlider(controls, "Contrast", 0f, 2f, 1f) { value ->
            renderer.updateParameters { it.copy(contrast = value) }
        }
        addSlider(controls, "Saturation", 0f, 2f, 1f) { value ->
            renderer.updateParameters { it.copy(saturation = value) }
        }
        addSlider(controls, "Temperature", -1f, 1f, 0f) { value ->
            renderer.updateParameters { it.copy(temperature = value) }
        }
        addSlider(controls, "Brightness", -1f, 1f, 0f) { value ->
            renderer.updateParameters { it.copy(brightness = value) }
        }

        val reset = TextView(this).apply {
            text = "RESET ALL CONTROLS"
            textSize = 11f
            setTextColor(Color.rgb(110, 190, 170))
            gravity = Gravity.CENTER
            setPadding(12, 12, 12, 8)
            setOnClickListener {
                renderer.updateParameters { ColorParameters() }
                sliders.forEach { (name, seek) ->
                    seek.progress = initialProgress[name] ?: 500
                }
                glView.requestRender()
            }
        }
        controls.addView(reset)
        root.addView(controls, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        setContentView(root)
    }

    private fun addSlider(
        parent: LinearLayout,
        name: String,
        min: Float,
        max: Float,
        initial: Float,
        onValue: (Float) -> Unit
    ) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        row.addView(text(name.uppercase(), 10f, Color.rgb(190, 198, 210), true),
            LinearLayout.LayoutParams(92, ViewGroup.LayoutParams.WRAP_CONTENT))
        val valueLabel = text("%.2f".format(initial), 10f, Color.WHITE, true).apply {
            gravity = Gravity.END or Gravity.CENTER_VERTICAL
        }
        labels[name] = valueLabel
        row.addView(valueLabel, LinearLayout.LayoutParams(42, ViewGroup.LayoutParams.WRAP_CONTENT))
        parent.addView(row)

        val seek = SeekBar(this).apply {
            max = 1000
            progress = initialProgress[name] ?: 500
            progressTintList = android.content.res.ColorStateList.valueOf(Color.rgb(110, 190, 170))
            thumbTintList = android.content.res.ColorStateList.valueOf(Color.rgb(110, 190, 170))
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(Color.rgb(62, 70, 82))
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    val value = min + (max - min) * progress / 1000f
                    valueLabel.text = "%.2f".format(value)
                    onValue(value)
                    if (::glView.isInitialized) glView.requestRender()
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
                override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
            })
        }
        sliders[name] = seek
        parent.addView(seek, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
        }

    override fun onPause() {
        super.onPause()
        if (::glView.isInitialized) glView.onPause()
    }

    override fun onResume() {
        super.onResume()
        if (::glView.isInitialized) glView.onResume()
    }
}
