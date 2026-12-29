package com.example.game

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.opengl.GLES20
import android.opengl.GLUtils
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class GlMesh(
    val vertexBuffer: FloatBuffer,
    val normalBuffer: FloatBuffer,
    val vertexCount: Int
)

class GlTexturedQuad(
    val vertexBuffer: FloatBuffer,
    val uvBuffer: FloatBuffer
)

object GlShaderLib {
    const val LIT_VERT = """
        uniform mat4 uMVP;
        uniform mat4 uModel;
        attribute vec3 aPos;
        attribute vec3 aNormal;
        varying vec3 vNormal;
        varying vec3 vWorldPos;
        void main() {
            vec4 wp = uModel * vec4(aPos, 1.0);
            vWorldPos = wp.xyz;
            vNormal = normalize(mat3(uModel) * aNormal);
            gl_Position = uMVP * vec4(aPos, 1.0);
        }
    """

    const val LIT_FRAG = """
        precision mediump float;
        uniform vec4 uColor;
        uniform vec3 uSunDir;
        uniform vec3 uSunColor;
        uniform vec3 uSkyColor;
        uniform vec3 uGroundColor;
        uniform vec3 uFogColor;
        uniform float uFogDensity;
        uniform float uEmissive;
        uniform vec3 uCamPos;
        varying vec3 vNormal;
        varying vec3 vWorldPos;
        void main() {
            vec3 n = normalize(vNormal);
            float ndl = max(dot(n, normalize(uSunDir)), 0.0);
            float hemi = n.y * 0.5 + 0.5;
            vec3 ambient = mix(uGroundColor, uSkyColor, hemi);
            vec3 lit = uColor.rgb * (ambient + uSunColor * ndl * 0.88) + uColor.rgb * uEmissive;
            // Subtle warm rim highlight on silhouettes
            vec3 viewDir = normalize(uCamPos - vWorldPos);
            float rim = pow(1.0 - max(dot(n, viewDir), 0.0), 3.0) * 0.14;
            lit += uSunColor * rim * (0.25 + hemi * 0.75);
            // Distance exponential fog
            float dist = length(vWorldPos - uCamPos);
            float fogFactor = clamp(1.0 - exp(-uFogDensity * uFogDensity * dist * dist), 0.0, 0.92);
            vec3 finalColor = mix(lit, uFogColor, fogFactor);
            gl_FragColor = vec4(finalColor, uColor.a);
        }
    """

    const val TEX_VERT = """
        uniform mat4 uMVP;
        attribute vec3 aPos;
        attribute vec2 aUV;
        varying vec2 vUV;
        void main() {
            vUV = aUV;
            gl_Position = uMVP * vec4(aPos, 1.0);
        }
    """

    const val TEX_FRAG = """
        precision mediump float;
        uniform sampler2D uTex;
        uniform float uAlpha;
        varying vec2 vUV;
        void main() {
            vec4 c = texture2D(uTex, vUV);
            if (c.a < 0.08) discard;
            gl_FragColor = vec4(c.rgb, c.a * uAlpha);
        }
    """

    const val FLAT_VERT = """
        uniform mat4 uMVP;
        attribute vec3 aPos;
        void main() {
            gl_Position = uMVP * vec4(aPos, 1.0);
        }
    """

    const val FLAT_FRAG = """
        precision mediump float;
        uniform vec4 uColor;
        void main() {
            gl_FragColor = uColor;
        }
    """

    fun compileProgram(vertSrc: String, fragSrc: String): Int {
        val vs = compileShader(GLES20.GL_VERTEX_SHADER, vertSrc)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fragSrc)
        val prog = GLES20.glCreateProgram()
        GLES20.glAttachShader(prog, vs)
        GLES20.glAttachShader(prog, fs)
        GLES20.glLinkProgram(prog)
        return prog
    }

    private fun compileShader(type: Int, src: String): Int {
        val s = GLES20.glCreateShader(type)
        GLES20.glShaderSource(s, src)
        GLES20.glCompileShader(s)
        return s
    }
}

object GlMeshFactory {
    private fun toBuffer(arr: FloatArray): FloatBuffer =
        ByteBuffer.allocateDirect(arr.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
            put(arr)
            position(0)
        }

    private fun buildFromList(verts: List<Float>, norms: List<Float>): GlMesh =
        GlMesh(toBuffer(verts.toFloatArray()), toBuffer(norms.toFloatArray()), verts.size / 3)

    fun createBox(): GlMesh {
        val p = floatArrayOf(
            // Front +Z
            -0.5f,-0.5f, 0.5f,  0.5f,-0.5f, 0.5f,  0.5f, 0.5f, 0.5f,
            -0.5f,-0.5f, 0.5f,  0.5f, 0.5f, 0.5f, -0.5f, 0.5f, 0.5f,
            // Back -Z
             0.5f,-0.5f,-0.5f, -0.5f,-0.5f,-0.5f, -0.5f, 0.5f,-0.5f,
             0.5f,-0.5f,-0.5f, -0.5f, 0.5f,-0.5f,  0.5f, 0.5f,-0.5f,
            // Left -X
            -0.5f,-0.5f,-0.5f, -0.5f,-0.5f, 0.5f, -0.5f, 0.5f, 0.5f,
            -0.5f,-0.5f,-0.5f, -0.5f, 0.5f, 0.5f, -0.5f, 0.5f,-0.5f,
            // Right +X
             0.5f,-0.5f, 0.5f,  0.5f,-0.5f,-0.5f,  0.5f, 0.5f,-0.5f,
             0.5f,-0.5f, 0.5f,  0.5f, 0.5f,-0.5f,  0.5f, 0.5f, 0.5f,
            // Top +Y
            -0.5f, 0.5f, 0.5f,  0.5f, 0.5f, 0.5f,  0.5f, 0.5f,-0.5f,
            -0.5f, 0.5f, 0.5f,  0.5f, 0.5f,-0.5f, -0.5f, 0.5f,-0.5f,
            // Bottom -Y
            -0.5f,-0.5f,-0.5f,  0.5f,-0.5f,-0.5f,  0.5f,-0.5f, 0.5f,
            -0.5f,-0.5f,-0.5f,  0.5f,-0.5f, 0.5f, -0.5f,-0.5f, 0.5f
        )
        val n = floatArrayOf(
            0f,0f,1f, 0f,0f,1f, 0f,0f,1f, 0f,0f,1f, 0f,0f,1f, 0f,0f,1f,
            0f,0f,-1f, 0f,0f,-1f, 0f,0f,-1f, 0f,0f,-1f, 0f,0f,-1f, 0f,0f,-1f,
            -1f,0f,0f, -1f,0f,0f, -1f,0f,0f, -1f,0f,0f, -1f,0f,0f, -1f,0f,0f,
            1f,0f,0f, 1f,0f,0f, 1f,0f,0f, 1f,0f,0f, 1f,0f,0f, 1f,0f,0f,
            0f,1f,0f, 0f,1f,0f, 0f,1f,0f, 0f,1f,0f, 0f,1f,0f, 0f,1f,0f,
            0f,-1f,0f, 0f,-1f,0f, 0f,-1f,0f, 0f,-1f,0f, 0f,-1f,0f, 0f,-1f,0f
        )
        return GlMesh(toBuffer(p), toBuffer(n), 36)
    }

    /** Sloped triangular prism roof running along X axis */
    fun createGableRoof(): GlMesh {
        val v = mutableListOf<Float>()
        val n = mutableListOf<Float>()
        fun tri(ax: Float, ay: Float, az: Float, bx: Float, by: Float, bz: Float, cx: Float, cy: Float, cz: Float, nx: Float, ny: Float, nz: Float) {
            v += listOf(ax, ay, az, bx, by, bz, cx, cy, cz)
            n += listOf(nx, ny, nz, nx, ny, nz, nx, ny, nz)
        }
        // Front slope +Z
        tri(-0.58f, 0f, 0.58f, 0.58f, 0f, 0.58f, 0.58f, 0.55f, 0f, 0f, 0.72f, 0.69f)
        tri(-0.58f, 0f, 0.58f, 0.58f, 0.55f, 0f, -0.58f, 0.55f, 0f, 0f, 0.72f, 0.69f)
        // Back slope -Z
        tri(0.58f, 0f, -0.58f, -0.58f, 0f, -0.58f, -0.58f, 0.55f, 0f, 0f, 0.72f, -0.69f)
        tri(0.58f, 0f, -0.58f, -0.58f, 0.55f, 0f, 0.58f, 0.55f, 0f, 0f, 0.72f, -0.69f)
        // Left gable
        tri(-0.52f, 0f, -0.52f, -0.52f, 0f, 0.52f, -0.52f, 0.52f, 0f, -1f, 0f, 0f)
        // Right gable
        tri(0.52f, 0f, 0.52f, 0.52f, 0f, -0.52f, 0.52f, 0.52f, 0f, 1f, 0f, 0f)
        return buildFromList(v, n)
    }

    fun createCylinder(segments: Int = 14): GlMesh {
        val v = mutableListOf<Float>()
        val n = mutableListOf<Float>()
        for (i in 0 until segments) {
            val a0 = (i.toDouble() / segments) * 2.0 * PI
            val a1 = ((i + 1).toDouble() / segments) * 2.0 * PI
            val x0 = cos(a0).toFloat() * 0.5f
            val z0 = sin(a0).toFloat() * 0.5f
            val x1 = cos(a1).toFloat() * 0.5f
            val z1 = sin(a1).toFloat() * 0.5f
            val nx0 = cos(a0).toFloat()
            val nz0 = sin(a0).toFloat()
            val nx1 = cos(a1).toFloat()
            val nz1 = sin(a1).toFloat()
            // Side quad
            v += listOf(x0, -0.5f, z0, x1, -0.5f, z1, x1, 0.5f, z1)
            n += listOf(nx0, 0f, nz0, nx1, 0f, nz1, nx1, 0f, nz1)
            v += listOf(x0, -0.5f, z0, x1, 0.5f, z1, x0, 0.5f, z0)
            n += listOf(nx0, 0f, nz0, nx1, 0f, nz1, nx0, 0f, nz0)
            // Top cap
            v += listOf(0f, 0.5f, 0f, x0, 0.5f, z0, x1, 0.5f, z1)
            n += listOf(0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f)
            // Bottom cap
            v += listOf(0f, -0.5f, 0f, x1, -0.5f, z1, x0, -0.5f, z0)
            n += listOf(0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f)
        }
        return buildFromList(v, n)
    }

    fun createCone(segments: Int = 10): GlMesh {
        val v = mutableListOf<Float>()
        val n = mutableListOf<Float>()
        for (i in 0 until segments) {
            val a0 = (i.toDouble() / segments) * 2.0 * PI
            val a1 = ((i + 1).toDouble() / segments) * 2.0 * PI
            val x0 = cos(a0).toFloat() * 0.5f
            val z0 = sin(a0).toFloat() * 0.5f
            val x1 = cos(a1).toFloat() * 0.5f
            val z1 = sin(a1).toFloat() * 0.5f
            val am = (a0 + a1) * 0.5
            v += listOf(x0, -0.5f, z0, x1, -0.5f, z1, 0f, 0.5f, 0f)
            n += listOf(cos(a0).toFloat(), 0.5f, sin(a0).toFloat(), cos(a1).toFloat(), 0.5f, sin(a1).toFloat(), cos(am).toFloat(), 0.6f, sin(am).toFloat())
        }
        return buildFromList(v, n)
    }

    fun createSphere(stacks: Int = 8, slices: Int = 12): GlMesh {
        val v = mutableListOf<Float>()
        val n = mutableListOf<Float>()
        for (i in 0 until stacks) {
            val phi0 = (i.toDouble() / stacks) * PI - PI / 2.0
            val phi1 = ((i + 1).toDouble() / stacks) * PI - PI / 2.0
            val y0 = sin(phi0).toFloat()
            val y1 = sin(phi1).toFloat()
            val r0 = cos(phi0).toFloat()
            val r1 = cos(phi1).toFloat()
            for (j in 0 until slices) {
                val th0 = (j.toDouble() / slices) * 2.0 * PI
                val th1 = ((j + 1).toDouble() / slices) * 2.0 * PI
                val p00 = floatArrayOf(r0 * cos(th0).toFloat(), y0, r0 * sin(th0).toFloat())
                val p10 = floatArrayOf(r0 * cos(th1).toFloat(), y0, r0 * sin(th1).toFloat())
                val p11 = floatArrayOf(r1 * cos(th1).toFloat(), y1, r1 * sin(th1).toFloat())
                val p01 = floatArrayOf(r1 * cos(th0).toFloat(), y1, r1 * sin(th0).toFloat())
                v += listOf(
                    p00[0]*0.5f, p00[1]*0.5f, p00[2]*0.5f,
                    p10[0]*0.5f, p10[1]*0.5f, p10[2]*0.5f,
                    p11[0]*0.5f, p11[1]*0.5f, p11[2]*0.5f,
                    p00[0]*0.5f, p00[1]*0.5f, p00[2]*0.5f,
                    p11[0]*0.5f, p11[1]*0.5f, p11[2]*0.5f,
                    p01[0]*0.5f, p01[1]*0.5f, p01[2]*0.5f
                )
                n += listOf(
                    p00[0], p00[1], p00[2], p10[0], p10[1], p10[2], p11[0], p11[1], p11[2],
                    p00[0], p00[1], p00[2], p11[0], p11[1], p11[2], p01[0], p01[1], p01[2]
                )
            }
        }
        return buildFromList(v, n)
    }

    fun createGroundDisc(segments: Int = 24): GlMesh {
        val v = mutableListOf<Float>()
        val n = mutableListOf<Float>()
        for (i in 0 until segments) {
            val a0 = (i.toDouble() / segments) * 2.0 * PI
            val a1 = ((i + 1).toDouble() / segments) * 2.0 * PI
            v += listOf(0f, 0f, 0f, cos(a0).toFloat() * 0.5f, 0f, sin(a0).toFloat() * 0.5f, cos(a1).toFloat() * 0.5f, 0f, sin(a1).toFloat() * 0.5f)
            n += listOf(0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f)
        }
        return buildFromList(v, n)
    }

    fun createTexturedQuad(): GlTexturedQuad {
        val verts = floatArrayOf(
            -0.5f, -0.5f, 0f,
             0.5f, -0.5f, 0f,
             0.5f,  0.5f, 0f,
            -0.5f, -0.5f, 0f,
             0.5f,  0.5f, 0f,
            -0.5f,  0.5f, 0f
        )
        val uvs = floatArrayOf(
            0f, 1f,
            1f, 1f,
            1f, 0f,
            0f, 1f,
            1f, 0f,
            0f, 0f
        )
        return GlTexturedQuad(toBuffer(verts), toBuffer(uvs))
    }
}

object GlTextureFactory {
    private fun uploadBitmap(bmp: Bitmap): Int {
        val tex = IntArray(1)
        GLES20.glGenTextures(1, tex, 0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tex[0])
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0)
        bmp.recycle()
        return tex[0]
    }

    fun createSignTexture(textHi: String, bgHex: Int, textHex: Int, borderHex: Int): Int {
        val bmp = Bitmap.createBitmap(512, 160, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(bgHex)
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderHex
            style = Paint.Style.STROKE
            strokeWidth = 10f
        }
        c.drawRect(RectF(8f, 8f, 504f, 152f), border)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textHex
            textSize = 52f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        c.drawText(textHi, 256f, 98f, p)
        return uploadBitmap(bmp)
    }

    fun createFaceTexture(expr: Expression): Int {
        val bmp = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.TRANSPARENT)
        val eyePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF1F1610.toInt()
            style = Paint.Style.FILL
        }
        val browPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF2B1C14.toInt()
            strokeWidth = 5f
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }
        val blush = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x55D96654
            style = Paint.Style.FILL
        }
        // Eyes
        if (expr == Expression.LAUGHING) {
            c.drawArc(RectF(26f, 38f, 50f, 58f), 190f, 160f, false, browPaint)
            c.drawArc(RectF(78f, 38f, 102f, 58f), 190f, 160f, false, browPaint)
        } else {
            c.drawCircle(38f, 48f, 7f, eyePaint)
            c.drawCircle(90f, 48f, 7f, eyePaint)
            val white = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
            c.drawCircle(40f, 45f, 2.3f, white)
            c.drawCircle(92f, 45f, 2.3f, white)
        }
        // Eyebrows
        val by = if (expr == Expression.SURPRISED) 26f else if (expr == Expression.FOCUSED) 34f else 31f
        c.drawLine(25f, by + if (expr == Expression.FOCUSED) 3f else 0f, 50f, by, browPaint)
        c.drawLine(78f, by, 103f, by + if (expr == Expression.FOCUSED) 3f else 0f, browPaint)

        // Rosy warm cheeks when happy/laughing
        if (expr == Expression.HAPPY || expr == Expression.LAUGHING) {
            c.drawCircle(24f, 72f, 11f, blush)
            c.drawCircle(104f, 72f, 11f, blush)
        }

        // Mouth
        val mouth = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF6B2D23.toInt()
            strokeWidth = 6f
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }
        val mouthFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF7B2820.toInt()
            style = Paint.Style.FILL
        }
        when (expr) {
            Expression.HAPPY -> c.drawArc(RectF(42f, 64f, 86f, 96f), 10f, 160f, false, mouth)
            Expression.LAUGHING -> c.drawArc(RectF(40f, 66f, 88f, 104f), 0f, 180f, true, mouthFill)
            Expression.TALKING -> c.drawOval(RectF(50f, 76f, 78f, 96f), mouthFill)
            Expression.SURPRISED -> c.drawCircle(64f, 86f, 10f, mouth)
            Expression.FOCUSED -> c.drawLine(48f, 84f, 80f, 84f, mouth)
            Expression.NEUTRAL -> c.drawArc(RectF(46f, 72f, 82f, 90f), 15f, 150f, false, mouth)
        }
        return uploadBitmap(bmp)
    }

    fun createBlackboardTexture(line1: String, line2: String, line3: String): Int {
        val bmp = Bitmap.createBitmap(512, 256, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(0xFF1F3B2C.toInt())
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF8B5E34.toInt()
            style = Paint.Style.STROKE
            strokeWidth = 18f
        }
        c.drawRect(RectF(9f, 9f, 503f, 247f), border)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFF2F0E6.toInt()
            textSize = 40f
            textAlign = Paint.Align.CENTER
        }
        c.drawText(line1, 256f, 84f, p)
        p.textSize = 34f
        c.drawText(line2, 256f, 146f, p)
        p.color = 0xFFF7D774.toInt()
        p.textSize = 30f
        c.drawText(line3, 256f, 204f, p)
        return uploadBitmap(bmp)
    }
}
