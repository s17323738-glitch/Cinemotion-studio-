package com.cinemotion.colorengine

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

/**
 * OpenGL preview foundation. It renders a test pattern until decoded video
 * frames are connected through the MediaCodec input path.
 */
internal class ColorPreviewRenderer : GLSurfaceView.Renderer {
    private val vertices = floatArrayOf(
        -1f, -1f, 0f, 1f,  1f, -1f, 1f, 1f,
        -1f, 1f, 0f, 0f,   1f, 1f, 1f, 0f
    )
    private lateinit var vertexBuffer: FloatBuffer
    private var program = 0
    private var texture = 0
    private var parameters = ColorParameters()

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0f, 0f, 0f, 1f)
        vertexBuffer = ByteBuffer.allocateDirect(vertices.size * 4)
            .order(ByteOrder.nativeOrder()).asFloatBuffer().apply { put(vertices); position(0) }
        program = createProgram(ColorShader.VERTEX, ColorShader.FRAGMENT)
        texture = createTestTexture()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
        if (program == 0 || texture == 0) return
        GLES20.glUseProgram(program)

        val position = GLES20.glGetAttribLocation(program, "aPosition")
        val texCoord = GLES20.glGetAttribLocation(program, "aTexCoord")
        vertexBuffer.position(0)
        GLES20.glEnableVertexAttribArray(position)
        GLES20.glVertexAttribPointer(position, 2, GLES20.GL_FLOAT, false, 16, vertexBuffer)
        vertexBuffer.position(2)
        GLES20.glEnableVertexAttribArray(texCoord)
        GLES20.glVertexAttribPointer(texCoord, 2, GLES20.GL_FLOAT, false, 16, vertexBuffer)

        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture)
        GLES20.glUniform1i(GLES20.glGetUniformLocation(program, "uTexture"), 0)
        val p = parameters.validated()
        GLES20.glUniform1f(GLES20.glGetUniformLocation(program, "uBrightness"), p.brightness)
        GLES20.glUniform1f(GLES20.glGetUniformLocation(program, "uExposure"), p.exposure)
        GLES20.glUniform1f(GLES20.glGetUniformLocation(program, "uContrast"), p.contrast)
        GLES20.glUniform1f(GLES20.glGetUniformLocation(program, "uSaturation"), p.saturation)
        GLES20.glUniform1f(GLES20.glGetUniformLocation(program, "uTemperature"), p.temperature)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
        GLES20.glDisableVertexAttribArray(position)
        GLES20.glDisableVertexAttribArray(texCoord)
    }

    private fun createTestTexture(): Int {
        val data = byteArrayOf(
            -1, 24, 24, -1, 24, -1, 24, -1, 24, 24, -1, -1, -1, -1, -1, -1,
            -1, 80, 24, -1, 24, -1, 80, -1, 80, 24, -1, -1, -1, -1, -1, -1,
            40, 24, -1, -1, -1, 80, 24, -1, 24, -1, 80, -1, -1, -1, -1, -1,
            10, 10, 10, -1, 70, 70, 70, -1, -1, -1, -1, -1, -1, -1, -1, -1
        )
        val pixels = ByteBuffer.allocateDirect(data.size).order(ByteOrder.nativeOrder()).put(data)
        pixels.position(0)
        val ids = IntArray(1)
        GLES20.glGenTextures(1, ids, 0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, ids[0])
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGBA, 4, 4, 0, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, pixels)
        return ids[0]
    }

    private fun createProgram(vertexSource: String, fragmentSource: String): Int {
        val vertex = compileShader(GLES20.GL_VERTEX_SHADER, vertexSource)
        val fragment = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentSource)
        val id = GLES20.glCreateProgram()
        GLES20.glAttachShader(id, vertex)
        GLES20.glAttachShader(id, fragment)
        GLES20.glLinkProgram(id)
        val status = IntArray(1)
        GLES20.glGetProgramiv(id, GLES20.GL_LINK_STATUS, status, 0)
        check(status[0] == GLES20.GL_TRUE) { GLES20.glGetProgramInfoLog(id) }
        GLES20.glDeleteShader(vertex)
        GLES20.glDeleteShader(fragment)
        return id
    }

    private fun compileShader(type: Int, source: String): Int {
        val id = GLES20.glCreateShader(type)
        GLES20.glShaderSource(id, source)
        GLES20.glCompileShader(id)
        val status = IntArray(1)
        GLES20.glGetShaderiv(id, GLES20.GL_COMPILE_STATUS, status, 0)
        check(status[0] == GLES20.GL_TRUE) { GLES20.glGetShaderInfoLog(id) }
        return id
    }
}
