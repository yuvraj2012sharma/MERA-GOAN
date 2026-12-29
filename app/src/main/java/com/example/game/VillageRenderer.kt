package com.example.game

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

class VillageRenderer(private val sim: VillageSimulation) : GLSurfaceView.Renderer {

    private var litProgram = 0
    private var texProgram = 0
    private var flatProgram = 0

    // Uniform/Attrib handles (Lit)
    private var lMvp = 0; private var lModel = 0; private var lPos = 0; private var lNorm = 0
    private var lColor = 0; private var lSunDir = 0; private var lSunCol = 0; private var lSkyCol = 0
    private var lGndCol = 0; private var lFogCol = 0; private var lFogDens = 0; private var lEmis = 0; private var lCamPos = 0

    // Textured quad handles
    private var tMvp = 0; private var tPos = 0; private var tUv = 0; private var tTex = 0; private var tAlpha = 0

    // Flat handles
    private var fMvp = 0; private var fPos = 0; private var fColor = 0

    // Shared procedural meshes
    private lateinit var box: GlMesh
    private lateinit var roof: GlMesh
    private lateinit var cylinder: GlMesh
    private lateinit var cone: GlMesh
    private lateinit var sphere: GlMesh
    private lateinit var disc: GlMesh
    private lateinit var quad: GlTexturedQuad

    // Procedural Hindi signs & face expression textures
    private val signTextures = mutableMapOf<String, Int>()
    private val faceTextures = mutableMapOf<Expression, Int>()
    private var schoolBoardTex = 0
    private var collegeBoardTex = 0

    // Matrices
    private val projM = FloatArray(16)
    private val viewM = FloatArray(16)
    private val vpM = FloatArray(16)
    private val modelM = FloatArray(16)
    private val mvpM = FloatArray(16)

    // Lighting state per frame
    private var sunDir = floatArrayOf(0.5f, 0.7f, 0.4f)
    private var sunColor = floatArrayOf(1f, 0.95f, 0.85f)
    private var skyColor = floatArrayOf(0.45f, 0.72f, 0.95f)
    private var groundBounce = floatArrayOf(0.32f, 0.28f, 0.22f)
    private var fogColor = floatArrayOf(0.75f, 0.85f, 0.92f)
    private var fogDensity = 0.0068f
    private var camX = 0f; private var camY = 5f; private var camZ = 15f
    private var isNightGlow = 0f
    private var wetness = 0f

    // Rain particle seeds
    private val rainSeeds = FloatArray(180) { i -> (i * 0.6180339f) % 1f }
    private val starSeeds = FloatArray(150) { i -> (i * 0.754877f) % 1f }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        litProgram = GlShaderLib.compileProgram(GlShaderLib.LIT_VERT, GlShaderLib.LIT_FRAG)
        texProgram = GlShaderLib.compileProgram(GlShaderLib.TEX_VERT, GlShaderLib.TEX_FRAG)
        flatProgram = GlShaderLib.compileProgram(GlShaderLib.FLAT_VERT, GlShaderLib.FLAT_FRAG)

        lMvp = GLES20.glGetUniformLocation(litProgram, "uMVP")
        lModel = GLES20.glGetUniformLocation(litProgram, "uModel")
        lPos = GLES20.glGetAttribLocation(litProgram, "aPos")
        lNorm = GLES20.glGetAttribLocation(litProgram, "aNormal")
        lColor = GLES20.glGetUniformLocation(litProgram, "uColor")
        lSunDir = GLES20.glGetUniformLocation(litProgram, "uSunDir")
        lSunCol = GLES20.glGetUniformLocation(litProgram, "uSunColor")
        lSkyCol = GLES20.glGetUniformLocation(litProgram, "uSkyColor")
        lGndCol = GLES20.glGetUniformLocation(litProgram, "uGroundColor")
        lFogCol = GLES20.glGetUniformLocation(litProgram, "uFogColor")
        lFogDens = GLES20.glGetUniformLocation(litProgram, "uFogDensity")
        lEmis = GLES20.glGetUniformLocation(litProgram, "uEmissive")
        lCamPos = GLES20.glGetUniformLocation(litProgram, "uCamPos")

        tMvp = GLES20.glGetUniformLocation(texProgram, "uMVP")
        tPos = GLES20.glGetAttribLocation(texProgram, "aPos")
        tUv = GLES20.glGetAttribLocation(texProgram, "aUV")
        tTex = GLES20.glGetUniformLocation(texProgram, "uTex")
        tAlpha = GLES20.glGetUniformLocation(texProgram, "uAlpha")

        fMvp = GLES20.glGetUniformLocation(flatProgram, "uMVP")
        fPos = GLES20.glGetAttribLocation(flatProgram, "aPos")
        fColor = GLES20.glGetUniformLocation(flatProgram, "uColor")

        box = GlMeshFactory.createBox()
        roof = GlMeshFactory.createGableRoof()
        cylinder = GlMeshFactory.createCylinder(12)
        cone = GlMeshFactory.createCone(10)
        sphere = GlMeshFactory.createSphere(7, 10)
        disc = GlMeshFactory.createGroundDisc(24)
        quad = GlMeshFactory.createTexturedQuad()

        // Generate crisp Hindi signboard textures once
        signTextures["kirana_shop"] = GlTextureFactory.createSignTexture("शर्मा किराना स्टोर", 0xFFF3E2BA.toInt(), 0xFF7D2418.toInt(), 0xFF2B6770.toInt())
        signTextures["school"] = GlTextureFactory.createSignTexture("प्राथमिक पाठशाला", 0xFF21573A.toInt(), 0xFFFFF8E2.toInt(), 0xFFE3A82B.toInt())
        signTextures["college"] = GlTextureFactory.createSignTexture("रामपुर महाविद्यालय", 0xFF7B2D20.toInt(), 0xFFFFF6DE.toInt(), 0xFFDAB156.toInt())
        signTextures["home"] = GlTextureFactory.createSignTexture("मेरा घर • 1994", 0xFF6B4226.toInt(), 0xFFFFF3DC.toInt(), 0xFFE0B46C.toInt())
        signTextures["temple"] = GlTextureFactory.createSignTexture("श्री ग्राम मंदिर", 0xFFD96B27.toInt(), 0xFFFFF8E8.toInt(), 0xFF8C2512.toInt())

        // Generate animated facial expressions
        Expression.entries.forEach { expr ->
            faceTextures[expr] = GlTextureFactory.createFaceTexture(expr)
        }
        schoolBoardTex = GlTextureFactory.createBlackboardTexture("प्राथमिक पाठशाला", "क ख ग घ  •  1 + 1 = 2", "विद्या ददाति विनयम्")
        collegeBoardTex = GlTextureFactory.createBlackboardTexture("रामपुर महाविद्यालय", "विज्ञान प्रदर्शनी • 1994", "समय: सुबह 10:00 बजे")
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val aspect = width.toFloat() / height.coerceAtLeast(1).toFloat()
        Matrix.perspectiveM(projM, 0, 56f, aspect, 0.25f, 320f)
    }

    override fun onDrawFrame(gl: GL10?) {
        sim.updateFrame()
        updateAtmosphere()

        GLES20.glClearColor(skyColor[0], skyColor[1], skyColor[2], 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        updateCamera()
        Matrix.multiplyMM(vpM, 0, projM, 0, viewM, 0)

        if (sim.currentInterior != InteriorId.NONE) {
            drawInteriorScene(sim.currentInterior)
        } else {
            drawExteriorScene()
        }
    }

    private fun updateAtmosphere() {
        val h = sim.timeHours
        val isRain = sim.weather == WeatherType.RAINY
        val isCloudy = sim.weather == WeatherType.CLOUDY
        wetness = if (isRain) 0.22f else if (isCloudy) 0.08f else 0f

        // Smooth sky/sun/fog color curve from dawn -> noon -> sunset -> night
        val sunAngle = ((h - 6f) / 12f) * PI
        val sunY = sin(sunAngle).toFloat()
        val sunX = cos(sunAngle).toFloat()
        sunDir = floatArrayOf(sunX * 0.85f, sunY.coerceAtLeast(0.18f), 0.42f)

        val nightFactor = when {
            h < 5.2f || h > 20.2f -> 1f
            h < 6.8f -> (6.8f - h) / 1.6f
            h > 18.6f -> (h - 18.6f) / 1.6f
            else -> 0f
        }.coerceIn(0f, 1f)
        val sunsetFactor = when {
            h in 16.5f..19.6f -> sin(((h - 16.5f) / 3.1f) * PI).toFloat()
            h in 5.2f..7.8f -> sin(((h - 5.2f) / 2.6f) * PI).toFloat()
            else -> 0f
        }.coerceIn(0f, 1f)

        isNightGlow = nightFactor.coerceAtLeast(if (isRain) 0.2f else 0f)

        // Base day sky
        var sr = 0.44f; var sg = 0.72f; var sb = 0.96f
        var lr = 1.0f; var lg = 0.94f; var lb = 0.82f
        var fr = 0.72f; var fg = 0.84f; var fb = 0.92f

        // Warm golden hour / sunrise
        sr = lerp(sr, 0.93f, sunsetFactor * 0.8f)
        sg = lerp(sg, 0.56f, sunsetFactor * 0.8f)
        sb = lerp(sb, 0.36f, sunsetFactor * 0.8f)
        lr = lerp(lr, 1.0f, sunsetFactor)
        lg = lerp(lg, 0.65f, sunsetFactor)
        lb = lerp(lb, 0.36f, sunsetFactor)
        fr = lerp(fr, 0.95f, sunsetFactor * 0.7f)
        fg = lerp(fg, 0.68f, sunsetFactor * 0.7f)
        fb = lerp(fb, 0.48f, sunsetFactor * 0.7f)

        // Deep peaceful indigo night
        sr = lerp(sr, 0.06f, nightFactor)
        sg = lerp(sg, 0.09f, nightFactor)
        sb = lerp(sb, 0.20f, nightFactor)
        lr = lerp(lr, 0.36f, nightFactor)
        lg = lerp(lg, 0.44f, nightFactor)
        lb = lerp(lb, 0.66f, nightFactor)
        fr = lerp(fr, 0.08f, nightFactor)
        fg = lerp(fg, 0.11f, nightFactor)
        fb = lerp(fb, 0.22f, nightFactor)

        // Cloudy & Rain overcast tint
        val cloudMix = if (isRain) 0.62f else if (isCloudy) 0.38f else 0f
        sr = lerp(sr, 0.38f * (1f - nightFactor * 0.75f), cloudMix)
        sg = lerp(sg, 0.42f * (1f - nightFactor * 0.75f), cloudMix)
        sb = lerp(sb, 0.48f * (1f - nightFactor * 0.75f), cloudMix)
        fr = lerp(fr, 0.44f * (1f - nightFactor * 0.75f), cloudMix)
        fg = lerp(fg, 0.48f * (1f - nightFactor * 0.75f), cloudMix)
        fb = lerp(fb, 0.54f * (1f - nightFactor * 0.75f), cloudMix)
        lr *= (1f - cloudMix * 0.45f)
        lg *= (1f - cloudMix * 0.45f)
        lb *= (1f - cloudMix * 0.40f)

        // Subtle lightning flash during heavy rain
        if (isRain && ((sim.worldTime * 0.45f) % 14f) > 13.86f) {
            sr = (sr + 0.32f).coerceAtMost(1f)
            sg = (sg + 0.34f).coerceAtMost(1f)
            sb = (sb + 0.38f).coerceAtMost(1f)
        }

        skyColor = floatArrayOf(sr, sg, sb)
        sunColor = floatArrayOf(lr, lg, lb)
        groundBounce = floatArrayOf(0.24f * (1f - nightFactor * 0.6f), 0.22f * (1f - nightFactor * 0.6f), 0.16f * (1f - nightFactor * 0.6f))
        fogColor = floatArrayOf(fr, fg, fb)
        fogDensity = if (isRain) 0.0125f else if (isCloudy) 0.0085f else 0.0062f
    }

    private fun updateCamera() {
        val dlgNpc = sim.activeDialogueNpc
        val targetX: Float
        val targetY: Float
        val targetZ: Float
        val dist: Float
        val pitchRad: Double
        val yawRad: Double

        if (sim.currentInterior != InteriorId.NONE) {
            targetX = sim.indoorX * 0.6f
            targetY = 1.6f
            targetZ = sim.indoorZ * 0.5f - 0.5f
            dist = 6.2f
            yawRad = Math.toRadians(sim.camYawDeg.toDouble())
            pitchRad = Math.toRadians(18.0)
        } else if (!sim.gameStarted) {
            // Sweeping cinematic title screen camera gliding above Banyan Chowk
            val orbit = sim.worldTime * 0.12f
            targetX = -4f
            targetY = 2.8f
            targetZ = 4f
            camX = targetX + cos(orbit.toDouble()).toFloat() * 34f
            camY = 12f + sin(orbit.toDouble() * 0.5).toFloat() * 2.5f
            camZ = targetZ + sin(orbit.toDouble()).toFloat() * 34f
            Matrix.setLookAtM(viewM, 0, camX, camY, camZ, targetX, targetY, targetZ, 0f, 1f, 0f)
            return
        } else if (dlgNpc != null && sim.currentInterior == InteriorId.NONE) {
            targetX = (sim.playerX + dlgNpc.x) * 0.5f
            targetY = 1.5f
            targetZ = (sim.playerZ + dlgNpc.z) * 0.5f
            dist = 4.9f
            yawRad = Math.toRadians(sim.camYawDeg.toDouble())
            pitchRad = Math.toRadians(13.0)
        } else {
            targetX = sim.playerX
            targetY = if (sim.currentVehicle != null) 1.75f else 1.5f
            targetZ = sim.playerZ
            dist = if (sim.currentVehicle != null) 11.4f else sim.camDist
            yawRad = Math.toRadians(sim.camYawDeg.toDouble())
            pitchRad = Math.toRadians(sim.camPitchDeg.toDouble())
        }

        val hor = (dist * cos(pitchRad)).toFloat()
        camX = targetX + (sin(yawRad) * hor).toFloat()
        camZ = targetZ + (cos(yawRad) * hor).toFloat()
        camY = (targetY + (dist * sin(pitchRad)).toFloat()).coerceAtLeast(1.1f)
        Matrix.setLookAtM(viewM, 0, camX, camY, camZ, targetX, targetY, targetZ, 0f, 1f, 0f)
    }

    private fun prepareLitShader() {
        GLES20.glUseProgram(litProgram)
        GLES20.glUniform3fv(lSunDir, 1, sunDir, 0)
        GLES20.glUniform3fv(lSunCol, 1, sunColor, 0)
        GLES20.glUniform3fv(lSkyCol, 1, skyColor, 0)
        GLES20.glUniform3fv(lGndCol, 1, groundBounce, 0)
        GLES20.glUniform3fv(lFogCol, 1, fogColor, 0)
        GLES20.glUniform1f(lFogDens, fogDensity)
        GLES20.glUniform3f(lCamPos, camX, camY, camZ)
    }

    private fun drawMesh(
        mesh: GlMesh,
        tx: Float, ty: Float, tz: Float,
        sx: Float, sy: Float, sz: Float,
        colorInt: Int,
        rotY: Float = 0f,
        rotX: Float = 0f,
        rotZ: Float = 0f,
        emissive: Float = 0f,
        alpha: Float = 1f
    ) {
        Matrix.setIdentityM(modelM, 0)
        Matrix.translateM(modelM, 0, tx, ty, tz)
        if (rotY != 0f) Matrix.rotateM(modelM, 0, rotY, 0f, 1f, 0f)
        if (rotX != 0f) Matrix.rotateM(modelM, 0, rotX, 1f, 0f, 0f)
        if (rotZ != 0f) Matrix.rotateM(modelM, 0, rotZ, 0f, 0f, 1f)
        Matrix.scaleM(modelM, 0, sx, sy, sz)
        Matrix.multiplyMM(mvpM, 0, vpM, 0, modelM, 0)

        val dark = 1f - wetness * 0.45f
        val r = (((colorInt shr 16) and 0xFF) / 255f) * dark
        val g = (((colorInt shr 8) and 0xFF) / 255f) * dark
        val b = ((colorInt and 0xFF) / 255f) * dark

        GLES20.glUniformMatrix4fv(lMvp, 1, false, mvpM, 0)
        GLES20.glUniformMatrix4fv(lModel, 1, false, modelM, 0)
        GLES20.glUniform4f(lColor, r, g, b, alpha)
        GLES20.glUniform1f(lEmis, emissive)

        GLES20.glEnableVertexAttribArray(lPos)
        GLES20.glVertexAttribPointer(lPos, 3, GLES20.GL_FLOAT, false, 0, mesh.vertexBuffer)
        GLES20.glEnableVertexAttribArray(lNorm)
        GLES20.glVertexAttribPointer(lNorm, 3, GLES20.GL_FLOAT, false, 0, mesh.normalBuffer)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, mesh.vertexCount)
        GLES20.glDisableVertexAttribArray(lPos)
        GLES20.glDisableVertexAttribArray(lNorm)
    }

    private fun drawShadowDisc(x: Float, z: Float, rx: Float, rz: Float, alpha: Float = 0.28f) {
        GLES20.glUseProgram(flatProgram)
        Matrix.setIdentityM(modelM, 0)
        Matrix.translateM(modelM, 0, x, 0.04f, z)
        Matrix.scaleM(modelM, 0, rx, 1f, rz)
        Matrix.multiplyMM(mvpM, 0, vpM, 0, modelM, 0)
        GLES20.glUniformMatrix4fv(fMvp, 1, false, mvpM, 0)
        GLES20.glUniform4f(fColor, 0.08f, 0.06f, 0.04f, alpha * (1f - isNightGlow * 0.5f))
        GLES20.glEnableVertexAttribArray(fPos)
        GLES20.glVertexAttribPointer(fPos, 3, GLES20.GL_FLOAT, false, 0, disc.vertexBuffer)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, disc.vertexCount)
        GLES20.glDisableVertexAttribArray(fPos)
        prepareLitShader()
    }

    private fun drawTexturedQuad(
        texId: Int,
        tx: Float, ty: Float, tz: Float,
        w: Float, h: Float,
        rotY: Float,
        alpha: Float = 1f
    ) {
        if (texId == 0) return
        GLES20.glUseProgram(texProgram)
        Matrix.setIdentityM(modelM, 0)
        Matrix.translateM(modelM, 0, tx, ty, tz)
        if (rotY != 0f) Matrix.rotateM(modelM, 0, rotY, 0f, 1f, 0f)
        Matrix.scaleM(modelM, 0, w, h, 1f)
        Matrix.multiplyMM(mvpM, 0, vpM, 0, modelM, 0)

        GLES20.glUniformMatrix4fv(tMvp, 1, false, mvpM, 0)
        GLES20.glUniform1f(tAlpha, alpha)
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texId)
        GLES20.glUniform1i(tTex, 0)

        GLES20.glEnableVertexAttribArray(tPos)
        GLES20.glVertexAttribPointer(tPos, 3, GLES20.GL_FLOAT, false, 0, quad.vertexBuffer)
        GLES20.glEnableVertexAttribArray(tUv)
        GLES20.glVertexAttribPointer(tUv, 2, GLES20.GL_FLOAT, false, 0, quad.uvBuffer)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 6)
        GLES20.glDisableVertexAttribArray(tPos)
        GLES20.glDisableVertexAttribArray(tUv)
        prepareLitShader()
    }

    private fun drawExteriorScene() {
        drawSkyObjects()
        prepareLitShader()
        drawTerrainAndRoads()
        drawPond()
        drawCrops()
        drawBuildings()
        drawProps()
        drawTrees()
        drawAnimals()
        drawVehicles()
        drawNpcs()
        if (sim.currentVehicle == null) {
            drawHumanoid(
                x = sim.playerX, z = sim.playerZ, yaw = sim.playerYaw,
                walkCycle = sim.playerWalkCycle, speed = sim.playerSpeed,
                shirtColor = 0xFF3E6B48.toInt(), lowerColor = 0xFF42526B.toInt(),
                skinColor = 0xFFC58A5E.toInt(), hairColor = 0xFF1F1814.toInt(),
                accentColor = 0xFFD99A2E.toInt(), isFemale = false,
                heightScale = 1.0f, expression = Expression.HAPPY,
                hasBag = false, isPlayer = true,
                lanternLit = sim.lanternLit
            )
        }
        drawBirdsAndKite()
        if (sim.weather == WeatherType.RAINY) {
            drawRain()
        }
        if (isNightGlow > 0.55f && sim.weather != WeatherType.RAINY) {
            drawFireflies()
        }
    }

    private fun drawSkyObjects() {
        prepareLitShader()
        val h = sim.timeHours
        val sunAngle = ((h - 6f) / 12f) * PI
        // Glowing sun disc
        if (h in 5.2f..19.5f && sim.weather != WeatherType.RAINY) {
            val sx = camX + (cos(sunAngle) * 140.0).toFloat()
            val sy = (sin(sunAngle) * 95.0).toFloat().coerceAtLeast(8f)
            val sz = camZ - 110f
            drawMesh(sphere, sx, sy, sz, 14f, 14f, 14f, 0xFFFFE599.toInt(), emissive = 1.2f)
        }
        // Crescent/full moon at night
        if (isNightGlow > 0.4f) {
            drawMesh(sphere, camX - 75f, 78f, camZ - 115f, 10f, 10f, 10f, 0xFFF4F0DA.toInt(), emissive = 1.1f)
            // Twinkling stars
            for (i in 0 until 50) {
                val a = starSeeds[i * 3] * 6.283f
                val el = 0.25f + starSeeds[i * 3 + 1] * 0.6f
                val twinkle = 0.6f + 0.4f * sin(sim.worldTime * 2.5f + i)
                val sx = camX + cos(a) * cos(el) * 145f
                val sy = sin(el) * 120f + 12f
                val sz = camZ + sin(a) * cos(el) * 145f
                drawMesh(box, sx, sy, sz, 0.8f * twinkle, 0.8f * twinkle, 0.8f * twinkle, 0xFFFFFFFF.toInt(), emissive = 1.2f * isNightGlow)
            }
        }
        // Drifting stylized clouds
        val cloudCol = if (sim.weather == WeatherType.RAINY) 0xFF6B737E.toInt()
            else if (sim.weather == WeatherType.CLOUDY) 0xFFB8C0C8.toInt()
            else if (isNightGlow > 0.6f) 0xFF313A52.toInt()
            else 0xFFFDF8EE.toInt()
        for (i in 0 until 12) {
            val drift = (sim.worldTime * 1.4f + i * 32f) % 240f - 120f
            val cz = -70f + (i % 4) * 44f
            val cy = 44f + (i % 3) * 7f
            drawMesh(sphere, drift, cy, cz, 22f, 5.5f, 12f, cloudCol, emissive = 0.15f)
            drawMesh(sphere, drift + 8f, cy + 2f, cz - 1f, 14f, 6f, 10f, cloudCol, emissive = 0.15f)
            drawMesh(sphere, drift - 8f, cy + 1f, cz + 1f, 12f, 5f, 9f, cloudCol, emissive = 0.15f)
        }
    }

    private fun drawTerrainAndRoads() {
        // Expansive lush countryside grass ground
        drawMesh(box, 0f, -0.5f, 0f, 340f, 1.0f, 340f, 0xFF6B8E4E.toInt())

        // Distant rolling countryside hills for horizon depth
        val hillCol = 0xFF537544.toInt()
        val hillPos = listOf(
            Triple(-110f, -145f, 58f), Triple(-20f, -152f, 70f), Triple(75f, -148f, 64f),
            Triple(150f, -40f, 60f), Triple(152f, 60f, 56f), Triple(-148f, 40f, 62f),
            Triple(-60f, 148f, 66f), Triple(45f, 148f, 60f)
        )
        hillPos.forEach { (hx, hz, hs) ->
            drawMesh(sphere, hx, -6f, hz, hs, 24f, hs * 0.7f, hillCol)
        }

        // Packed-dirt dusty village road crossroads (East-West & North-South)
        val roadCol = 0xFFC8A677.toInt()
        val laneCol = 0xFFB89466.toInt()
        // Main E-W road
        drawMesh(box, 0f, 0.015f, -1.5f, 165f, 0.03f, 8.2f, roadCol)
        // Main N-S road
        drawMesh(box, -1.5f, 0.016f, 0f, 7.6f, 0.03f, 150f, roadCol)
        // Home lane & field track
        drawMesh(box, -20f, 0.018f, 20f, 36f, 0.03f, 5.2f, laneCol)
        drawMesh(box, -34f, 0.017f, -2f, 5.0f, 0.03f, 46f, laneCol)
        // College campus road
        drawMesh(box, 42f, 0.018f, -18f, 28f, 0.03f, 5.5f, laneCol)
        // School playground packed sand
        drawMesh(box, -36f, 0.018f, -22f, 24f, 0.03f, 16f, 0xFFD4B589.toInt())
        // College courtyard lawn border
        drawMesh(box, 48f, 0.018f, -24f, 28f, 0.03f, 16f, 0xFF7FA35B.toInt())
        drawMesh(box, 48f, 0.022f, -24f, 5f, 0.03f, 16f, 0xFFCBB18A.toInt())

        // Central Banyan Chowk brick-paved plaza & raised chabutra platform
        drawMesh(disc, 0f, 0.025f, 0f, 20f, 1f, 20f, 0xFFB98B66.toInt())
        drawMesh(cylinder, 0f, 0.35f, 0f, 6.2f, 0.7f, 6.2f, 0xFF9F5B3D.toInt())
        drawMesh(cylinder, 0f, 0.72f, 0f, 6.6f, 0.14f, 6.6f, 0xFFE5D1B3.toInt())
    }

    private fun drawPond() {
        val px = VillageWorldData.POND_X
        val pz = VillageWorldData.POND_Z
        // Mud embankment ring
        drawMesh(disc, px, 0.02f, pz, VillageWorldData.POND_RADIUS_X * 2.25f, 1f, VillageWorldData.POND_RADIUS_Z * 2.25f, 0xFF9F845D.toInt())
        // Shimmering animated water surface
        val shimmer = sin(sim.worldTime * 2.2f) * 0.03f
        val waterCol = if (isNightGlow > 0.6f) 0xFF1D3B4F.toInt()
            else if (sim.weather == WeatherType.RAINY) 0xFF3E6570.toInt()
            else 0xFF358091.toInt()
        drawMesh(disc, px, 0.05f + shimmer * 0.4f, pz, VillageWorldData.POND_RADIUS_X * 1.98f, 1f, VillageWorldData.POND_RADIUS_Z * 1.98f, waterCol, emissive = 0.08f)
        // Animated ripple rings
        for (i in 0 until 3) {
            val phase = ((sim.worldTime * 0.55f + i * 0.33f) % 1f)
            val rad = 3f + phase * 18f
            val alpha = (1f - phase) * (if (sim.weather == WeatherType.RAINY) 0.45f else 0.2f)
            drawMesh(disc, px - 3f + i * 4f, 0.07f, pz - 2f + i * 2f, rad, 1f, rad * 0.8f, 0xFFCDEEF5.toInt(), emissive = 0.2f, alpha = alpha)
        }
        // Stone Ghat steps near temple
        for (s in 0 until 4) {
            drawMesh(box, 20f + s * 0.8f, 0.35f - s * 0.09f, 28f + s * 0.4f, 5.2f, 0.25f, 1.3f, 0xFFBFB19A.toInt(), rotY = -30f)
        }
    }

    private fun drawCrops() {
        val sway = sin(sim.worldTime * 1.8f) * 4.5f
        for (patch in sim.cropPatches) {
            // Tilled moist earth base
            val soil = if (sim.cropsWatered || sim.weather == WeatherType.RAINY) 0xFF543C24.toInt() else 0xFF6B4E30.toInt()
            drawMesh(box, patch.x, 0.03f, patch.z, patch.width, 0.06f, patch.depth, soil)

            val rows = (patch.depth / 3.2f).toInt().coerceAtLeast(3)
            val cols = (patch.width / 3.2f).toInt().coerceAtLeast(3)
            val stalkColor = when (patch.kind) {
                CropKind.WHEAT -> if (sim.cropsWatered) 0xFFD9B24C.toInt() else 0xFF9EA64E.toInt()
                CropKind.MUSTARD -> 0xFF4D8A38.toInt()
                CropKind.SUGARCANE -> 0xFF5D9640.toInt()
            }
            val topColor = when (patch.kind) {
                CropKind.WHEAT -> 0xFFE8C65B.toInt()
                CropKind.MUSTARD -> 0xFFF2C92E.toInt()
                CropKind.SUGARCANE -> 0xFF7CB84F.toInt()
            }
            val h = when (patch.kind) {
                CropKind.SUGARCANE -> 2.1f
                CropKind.MUSTARD -> 1.15f
                CropKind.WHEAT -> 1.05f
            }
            for (r in 0 until rows) {
                val cz = patch.z - patch.depth * 0.42f + r * (patch.depth * 0.84f / (rows - 1).coerceAtLeast(1))
                for (c in 0 until cols) {
                    val cx = patch.x - patch.width * 0.42f + c * (patch.width * 0.84f / (cols - 1).coerceAtLeast(1))
                    drawMesh(box, cx, h * 0.5f, cz, 1.8f, h, 0.65f, stalkColor, rotZ = sway * 0.3f)
                    drawMesh(box, cx, h + 0.14f, cz, 1.9f, 0.36f, 0.72f, topColor, rotZ = sway * 0.4f)
                }
            }
        }
    }

    private fun drawBuildings() {
        val winGlow = if (isNightGlow > 0.45f) 0.9f else 0f
        val winCol = if (isNightGlow > 0.45f) 0xFFFFD166.toInt() else 0xFF3E4F59.toInt()

        for (b in sim.buildings) {
            drawShadowDisc(b.x, b.z, b.width * 0.75f, b.depth * 0.75f, 0.25f)

            if (b.type == BuildingType.TEMPLE) {
                drawTemple(b)
                continue
            }

            // Lime-wash plinth foundation
            drawMesh(box, b.x, 0.25f, b.z, b.width + 0.9f, 0.5f, b.depth + 0.9f, 0xFF9E7B59.toInt(), rotY = b.rotationDeg)
            // Main walls
            drawMesh(box, b.x, b.height * 0.5f + 0.4f, b.z, b.width, b.height, b.depth, b.wallColor, rotY = b.rotationDeg)
            // Painted trim band near bottom
            drawMesh(box, b.x, 1.0f, b.z, b.width + 0.08f, 0.7f, b.depth + 0.08f, b.trimColor, rotY = b.rotationDeg)

            // Roof style: Gable terracotta for mud/shop/school/barn; flat parapet for brick/college
            if (b.type == BuildingType.BRICK_HOUSE || b.type == BuildingType.COLLEGE) {
                drawMesh(box, b.x, b.height + 0.55f, b.z, b.width + 0.8f, 0.38f, b.depth + 0.8f, b.roofColor, rotY = b.rotationDeg)
                // Parapet lip
                drawMesh(box, b.x, b.height + 0.9f, b.z - b.depth * 0.46f, b.width + 0.7f, 0.55f, 0.3f, b.trimColor, rotY = b.rotationDeg)
                drawMesh(box, b.x, b.height + 0.9f, b.z + b.depth * 0.46f, b.width + 0.7f, 0.55f, 0.3f, b.trimColor, rotY = b.rotationDeg)
                if (b.type == BuildingType.COLLEGE) {
                    // Grand college entrance portico arch pillars
                    drawMesh(cylinder, b.x - 4.2f, 2.8f, b.z + b.depth * 0.5f + 1.6f, 0.65f, 5.2f, 0.65f, 0xFFFCF4E6.toInt())
                    drawMesh(cylinder, b.x + 4.2f, 2.8f, b.z + b.depth * 0.5f + 1.6f, 0.65f, 5.2f, 0.65f, 0xFFFCF4E6.toInt())
                    drawMesh(box, b.x, 5.5f, b.z + b.depth * 0.5f + 1.0f, 10.2f, 0.9f, 2.6f, b.roofColor)
                }
            } else {
                drawMesh(roof, b.x, b.height + 0.35f, b.z, b.width, b.height * 0.68f, b.depth, b.roofColor, rotY = b.rotationDeg)
            }

            // Wooden front door (facing +Z by default)
            val dx = b.x + b.doorOffsetX
            val dz = b.z + (if (abs(b.rotationDeg - 90f) < 5f) b.width * 0.5f else b.depth * 0.5f) + 0.08f
            if (b.rotationDeg == 0f) {
                drawMesh(box, dx, 1.85f, dz, 2.1f, 2.8f, 0.16f, 0xFF5A3720.toInt())
                // Windows with night glow
                drawMesh(box, b.x - b.width * 0.3f, 2.3f, dz, 1.5f, 1.3f, 0.16f, winCol, emissive = winGlow)
                drawMesh(box, b.x + b.width * 0.3f, 2.3f, dz, 1.5f, 1.3f, 0.16f, winCol, emissive = winGlow)

                // Shop striped awning canopy
                if (b.type == BuildingType.KIRANA_SHOP) {
                    drawMesh(box, b.x, 3.3f, dz + 1.2f, b.width + 0.2f, 0.22f, 2.6f, 0xFFC0392B.toInt(), rotX = 16f)
                    drawMesh(box, b.x - 4.8f, 1.7f, dz + 2.1f, 0.25f, 3.2f, 0.25f, 0xFF4F321E.toInt())
                    drawMesh(box, b.x + 4.8f, 1.7f, dz + 2.1f, 0.25f, 3.2f, 0.25f, 0xFF4F321E.toInt())
                    // Colorful counter jars
                    drawMesh(box, b.x - 2.6f, 1.0f, dz + 0.9f, 1.2f, 1.2f, 0.9f, 0xFF7D4E2D.toInt())
                    drawMesh(sphere, b.x - 2.8f, 1.85f, dz + 0.9f, 0.4f, 0.45f, 0.4f, 0xFFE69F24.toInt())
                    drawMesh(sphere, b.x - 2.3f, 1.85f, dz + 0.9f, 0.4f, 0.45f, 0.4f, 0xFFD94A5A.toInt())
                }

                // School verandah pillars
                if (b.type == BuildingType.SCHOOL) {
                    drawMesh(box, b.x, 0.2f, dz + 1.4f, b.width, 0.4f, 2.8f, 0xFFC5A882.toInt())
                    for (pxOff in listOf(-7.2f, -3.2f, 3.2f, 7.2f)) {
                        drawMesh(cylinder, b.x + pxOff, 2.2f, dz + 2.3f, 0.35f, 3.8f, 0.35f, 0xFFF5EBD8.toInt())
                    }
                    drawMesh(box, b.x, 4.1f, dz + 1.4f, b.width + 0.4f, 0.25f, 3.0f, b.roofColor, rotX = 8f)
                }

                // Crisp Hindi signboard texture
                val signId = signTextures[b.id] ?: 0
                if (signId != 0) {
                    val sy = if (b.type == BuildingType.COLLEGE) 5.65f else if (b.type == BuildingType.SCHOOL) 4.85f else 4.2f
                    val sz = if (b.type == BuildingType.COLLEGE) dz + 2.35f else if (b.type == BuildingType.KIRANA_SHOP) dz + 0.14f else dz + 0.12f
                    val sw = if (b.type == BuildingType.COLLEGE) 7.4f else 5.2f
                    drawTexturedQuad(signId, b.x, sy, sz, sw, sw * 0.31f, 0f)
                }
            }
        }
    }

    private fun drawTemple(b: BuildingDef) {
        drawMesh(box, b.x, 0.4f, b.z, 8.6f, 0.8f, 8.6f, 0xFFE5D2B5.toInt())
        drawMesh(box, b.x, 2.4f, b.z, 5.6f, 3.4f, 5.6f, b.wallColor)
        // Stepped Shikhara spire
        drawMesh(box, b.x, 4.6f, b.z, 4.6f, 1.4f, 4.6f, 0xFFE88B3A.toInt())
        drawMesh(box, b.x, 5.8f, b.z, 3.2f, 1.4f, 3.2f, 0xFFD96B27.toInt())
        drawMesh(cone, b.x, 7.6f, b.z, 2.6f, 2.6f, 2.6f, 0xFFC8561A.toInt())
        // Kalash gold finial + waving saffron flag
        drawMesh(sphere, b.x, 9.1f, b.z, 0.65f, 0.65f, 0.65f, 0xFFF2C92E.toInt(), emissive = 0.25f)
        drawMesh(cylinder, b.x, 10.1f, b.z, 0.08f, 2.0f, 0.08f, 0xFF6B4226.toInt())
        val wave = sin(sim.worldTime * 3.8f) * 14f
        drawMesh(box, b.x + 0.55f, 10.7f, b.z, 1.1f, 0.55f, 0.05f, 0xFFFF6F00.toInt(), rotY = wave)
        // Temple door
        drawMesh(box, b.x, 1.9f, b.z + 2.86f, 1.9f, 2.6f, 0.14f, 0xFF5A2E14.toInt())
        signTextures["temple"]?.let {
            drawTexturedQuad(it, b.x, 3.6f, b.z + 2.95f, 3.4f, 1.05f, 0f)
        }
    }

    private fun drawProps() {
        for (p in sim.props) {
            when (p.kind) {
                "charpai" -> {
                    drawMesh(box, p.x, 0.45f, p.z, 1.35f, 0.12f, 2.3f, 0xFFD2A466.toInt(), rotY = p.rotDeg)
                    drawMesh(box, p.x, 0.22f, p.z, 1.25f, 0.45f, 2.15f, 0xFF7B4E2A.toInt(), rotY = p.rotDeg)
                    drawMesh(box, p.x, 0.52f, p.z, 1.18f, 0.06f, 2.0f, 0xFFC59B62.toInt(), rotY = p.rotDeg)
                }
                "pot" -> {
                    drawMesh(sphere, p.x, 0.36f * p.scale, p.z, 0.65f * p.scale, 0.72f * p.scale, 0.65f * p.scale, 0xFFA64B2A.toInt())
                    drawMesh(cylinder, p.x, 0.75f * p.scale, p.z, 0.28f * p.scale, 0.2f * p.scale, 0.28f * p.scale, 0xFF8C3B1E.toInt())
                }
                "sack" -> {
                    drawMesh(sphere, p.x, 0.45f, p.z, 0.85f, 1.0f, 0.75f, 0xFFC29F70.toInt())
                }
                "haystack" -> {
                    drawMesh(cylinder, p.x, 0.7f * p.scale, p.z, 2.4f * p.scale, 1.4f * p.scale, 2.4f * p.scale, 0xFFD4AD50.toInt())
                    drawMesh(cone, p.x, 2.0f * p.scale, p.z, 2.6f * p.scale, 1.6f * p.scale, 2.6f * p.scale, 0xFFE3BE62.toInt())
                }
                "bench" -> {
                    drawMesh(box, p.x, 0.48f, p.z, 2.4f, 0.14f, 0.7f, 0xFF754A2B.toInt(), rotY = p.rotDeg)
                    drawMesh(box, p.x - 0.9f, 0.24f, p.z, 0.18f, 0.48f, 0.6f, 0xFF423225.toInt(), rotY = p.rotDeg)
                    drawMesh(box, p.x + 0.9f, 0.24f, p.z, 0.18f, 0.48f, 0.6f, 0xFF423225.toInt(), rotY = p.rotDeg)
                }
                "lamp" -> {
                    drawMesh(cylinder, p.x, 2.6f, p.z, 0.18f, 5.2f, 0.18f, 0xFF3A3C40.toInt())
                    drawMesh(box, p.x + 0.45f, 5.1f, p.z, 0.95f, 0.14f, 0.14f, 0xFF3A3C40.toInt())
                    val bulbCol = if (isNightGlow > 0.35f) 0xFFFFE082.toInt() else 0xFFD9D5CC.toInt()
                    drawMesh(sphere, p.x + 0.85f, 4.92f, p.z, 0.42f, 0.42f, 0.42f, bulbCol, emissive = isNightGlow * 1.4f)
                    if (isNightGlow > 0.35f) {
                        drawMesh(sphere, p.x + 0.85f, 4.9f, p.z, 1.5f, 1.5f, 1.5f, 0xFFFFD166.toInt(), emissive = 0.8f, alpha = isNightGlow * 0.22f)
                    }
                }
                "well" -> {
                    drawMesh(cylinder, p.x, 0.65f, p.z, 2.8f, 1.3f, 2.8f, 0xFFA36E4E.toInt())
                    drawMesh(cylinder, p.x, 1.32f, p.z, 2.2f, 0.1f, 2.2f, 0xFF213D47.toInt())
                    drawMesh(cylinder, p.x - 1.25f, 2.0f, p.z, 0.18f, 2.8f, 0.18f, 0xFF6B4226.toInt())
                    drawMesh(cylinder, p.x + 1.25f, 2.0f, p.z, 0.18f, 2.8f, 0.18f, 0xFF6B4226.toInt())
                    drawMesh(box, p.x, 3.35f, p.z, 2.9f, 0.2f, 0.2f, 0xFF6B4226.toInt())
                }
                "handpump" -> {
                    drawMesh(cylinder, p.x, 0.08f, p.z, 2.4f, 0.16f, 2.4f, 0xFFA8A095.toInt())
                    drawMesh(cylinder, p.x, 0.78f, p.z, 0.28f, 1.35f, 0.28f, 0xFF3E6F8C.toInt())
                    val pumpTilt = if (sim.handpumpActiveTimer > 0f) sin(sim.worldTime * 11f) * 28f else 0f
                    drawMesh(box, p.x + 0.42f, 1.15f, p.z, 0.9f, 0.1f, 0.1f, 0xFF243D4D.toInt(), rotZ = pumpTilt)
                    if (sim.handpumpActiveTimer > 0f) {
                        drawMesh(cylinder, p.x - 0.3f, 0.55f, p.z, 0.14f, 0.75f, 0.14f, 0xFF7CD4E8.toInt(), emissive = 0.25f)
                    }
                }
                "tubewell" -> {
                    // Brick pump house + cistern + animated water stream
                    drawMesh(box, p.x, 1.2f, p.z, 2.8f, 2.4f, 2.8f, 0xFFB85D3B.toInt())
                    drawMesh(box, p.x, 2.5f, p.z, 3.2f, 0.28f, 3.2f, 0xFFE5D2B5.toInt())
                    drawMesh(box, p.x - 2.4f, 0.45f, p.z, 2.2f, 0.9f, 2.0f, 0xFF9C8E7C.toInt())
                    val waterActive = sim.tubewellActiveTimer > 0f || sim.cropsWatered
                    drawMesh(box, p.x - 2.4f, 0.85f, p.z, 1.85f, 0.2f, 1.65f, if (waterActive) 0xFF42A8C2.toInt() else 0xFF6B5D4A.toInt())
                    if (sim.tubewellActiveTimer > 0f) {
                        drawMesh(cylinder, p.x - 1.55f, 1.2f, p.z, 0.22f, 1.4f, 0.22f, 0xFF8BE2F5.toInt(), rotZ = 65f, emissive = 0.35f)
                    }
                }
                "flagpole" -> {
                    drawMesh(cylinder, p.x, 0.35f, p.z, 1.6f, 0.7f, 1.6f, 0xFFEAE2D3.toInt())
                    drawMesh(cylinder, p.x, 3.8f, p.z, 0.12f, 7.2f, 0.12f, 0xFFD9D9D9.toInt())
                    val wv = sin(sim.worldTime * 3.0f) * 10f
                    drawMesh(box, p.x + 0.9f, 6.95f, p.z, 1.8f, 0.36f, 0.05f, 0xFFFF9933.toInt(), rotY = wv)
                    drawMesh(box, p.x + 0.9f, 6.6f, p.z, 1.8f, 0.36f, 0.05f, 0xFFFFFFFF.toInt(), rotY = wv)
                    drawMesh(box, p.x + 0.9f, 6.25f, p.z, 1.8f, 0.36f, 0.05f, 0xFF138808.toInt(), rotY = wv)
                }
                "radio_stool" -> {
                    drawMesh(box, p.x, 0.42f, p.z, 0.85f, 0.84f, 0.85f, 0xFF6B4226.toInt(), rotY = p.rotDeg)
                    // 1990s Transistor Radio
                    drawMesh(box, p.x, 1.0f, p.z, 0.62f, 0.38f, 0.32f, 0xFF33261E.toInt(), rotY = p.rotDeg)
                    drawMesh(box, p.x, 1.0f, p.z + 0.17f, 0.48f, 0.16f, 0.03f, if (sim.radioPlaying) 0xFFFFD166.toInt() else 0xFFB0A088.toInt(), rotY = p.rotDeg, emissive = if (sim.radioPlaying) 0.9f else 0f)
                }
            }
        }
    }

    private fun drawTrees() {
        for (t in sim.trees) {
            val sway = sin(sim.worldTime * 1.15f + t.seed) * 1.8f
            val s = t.scale
            when (t.kind) {
                TreeKind.BANYAN -> {
                    drawShadowDisc(t.x, t.z, 13f, 13f, 0.32f)
                    // Thick central gnarled trunk + hanging aerial roots
                    drawMesh(cylinder, t.x, 3.2f, t.z, 2.4f, 5.8f, 2.4f, 0xFF5E4229.toInt())
                    for (r in 0 until 6) {
                        val ang = r * 1.05
                        drawMesh(cylinder, t.x + cos(ang).toFloat() * 4.5f, 2.6f, t.z + sin(ang).toFloat() * 4.5f, 0.25f, 5.0f, 0.25f, 0xFF6B4C30.toInt())
                    }
                    // Massive lush canopy clusters
                    drawMesh(sphere, t.x, 7.6f, t.z, 12.5f, 5.5f, 12.0f, 0xFF2E5C2A.toInt(), rotZ = sway * 0.25f)
                    drawMesh(sphere, t.x + 5.2f, 6.8f, t.z + 2.4f, 7.8f, 4.4f, 7.8f, 0xFF3A7034.toInt(), rotZ = sway * 0.35f)
                    drawMesh(sphere, t.x - 5.2f, 6.9f, t.z - 2.0f, 8.2f, 4.6f, 7.5f, 0xFF356830.toInt(), rotZ = sway * 0.3f)
                    drawMesh(sphere, t.x, 8.6f, t.z - 4.0f, 7.0f, 4.0f, 6.5f, 0xFF427C3A.toInt(), rotZ = sway * 0.35f)
                }
                TreeKind.NEEM -> {
                    drawShadowDisc(t.x, t.z, 4.4f * s, 4.4f * s, 0.25f)
                    drawMesh(cylinder, t.x, 2.2f * s, t.z, 0.72f * s, 4.4f * s, 0.72f * s, 0xFF5E442D.toInt())
                    drawMesh(sphere, t.x, 5.2f * s, t.z, 5.2f * s, 3.8f * s, 5.2f * s, 0xFF3E6E35.toInt(), rotZ = sway * 0.5f)
                    drawMesh(sphere, t.x + 1.4f * s, 4.7f * s, t.z + 0.8f * s, 3.4f * s, 2.8f * s, 3.4f * s, 0xFF4F8241.toInt(), rotZ = sway * 0.6f)
                }
                TreeKind.MANGO -> {
                    drawShadowDisc(t.x, t.z, 4.8f * s, 4.8f * s, 0.26f)
                    drawMesh(cylinder, t.x, 2.0f * s, t.z, 0.85f * s, 4.0f * s, 0.85f * s, 0xFF5A3D28.toInt())
                    drawMesh(sphere, t.x, 5.0f * s, t.z, 5.8f * s, 4.2f * s, 5.5f * s, 0xFF2D632C.toInt(), rotZ = sway * 0.45f)
                    drawMesh(sphere, t.x - 1.5f * s, 4.6f * s, t.z + 1.2f * s, 3.8f * s, 3.0f * s, 3.6f * s, 0xFF3D7838.toInt())
                    // Tiny golden mangoes peeking out
                    drawMesh(sphere, t.x + 1.8f * s, 4.2f * s, t.z + 1.6f * s, 0.4f * s, 0.5f * s, 0.4f * s, 0xFFF2B62E.toInt())
                    drawMesh(sphere, t.x - 1.4f * s, 4.0f * s, t.z + 1.8f * s, 0.38f * s, 0.48f * s, 0.38f * s, 0xFFF29C1E.toInt())
                }
                TreeKind.PALM -> {
                    drawShadowDisc(t.x, t.z, 3.2f * s, 3.2f * s, 0.2f)
                    drawMesh(cylinder, t.x, 4.2f * s, t.z, 0.48f * s, 8.4f * s, 0.48f * s, 0xFF7D5C3E.toInt(), rotZ = 4f)
                    for (f in 0 until 6) {
                        val a = f * 60f + sway * 1.5f
                        drawMesh(box, t.x + cos(Math.toRadians(a.toDouble())).toFloat() * 1.7f * s, 8.2f * s, t.z + sin(Math.toRadians(a.toDouble())).toFloat() * 1.7f * s, 3.6f * s, 0.16f, 0.72f * s, 0xFF4F873D.toInt(), rotY = -a, rotZ = -18f)
                    }
                }
                TreeKind.BANANA -> {
                    drawShadowDisc(t.x, t.z, 2.8f * s, 2.8f * s, 0.2f)
                    drawMesh(cylinder, t.x, 1.4f * s, t.z, 0.42f * s, 2.8f * s, 0.42f * s, 0xFF6B8F41.toInt())
                    for (f in 0 until 5) {
                        val a = f * 72f + sway * 1.8f
                        drawMesh(box, t.x + cos(Math.toRadians(a.toDouble())).toFloat() * 1.3f * s, 2.9f * s, t.z + sin(Math.toRadians(a.toDouble())).toFloat() * 1.3f * s, 2.7f * s, 0.12f, 0.78f * s, 0xFF5FA344.toInt(), rotY = -a, rotZ = -15f)
                    }
                }
            }
        }
    }

    private fun drawAnimals() {
        for (a in sim.animals) {
            drawShadowDisc(a.x, a.z, 1.5f, 1.0f, 0.24f)
            val rad = Math.toRadians(a.yaw.toDouble())
            val fx = sin(rad).toFloat()
            val fz = cos(rad).toFloat()
            val headBob = sin(a.grazePhase) * 0.15f
            val bodyY = if (a.kind == AnimalKind.BUFFALO) 1.05f else 0.98f
            // Body
            drawMesh(box, a.x, bodyY, a.z, 0.95f, 0.85f, 1.85f, a.color, rotY = a.yaw)
            // Legs
            for (lx in listOf(-0.32f, 0.32f)) {
                for (lz in listOf(-0.62f, 0.62f)) {
                    val wx = a.x + lx * cos(rad).toFloat() + lz * fx
                    val wz = a.z - lx * sin(rad).toFloat() + lz * fz
                    drawMesh(box, wx, 0.42f, wz, 0.19f, 0.84f, 0.19f, a.color, rotY = a.yaw)
                }
            }
            // Head + horns
            val hx = a.x + fx * 1.15f
            val hz = a.z + fz * 1.15f
            drawMesh(box, hx, bodyY + 0.18f + headBob, hz, 0.48f, 0.48f, 0.62f, a.color, rotY = a.yaw, rotX = 12f + headBob * 40f)
            drawMesh(cylinder, hx, bodyY + 0.52f + headBob, hz, 0.08f, 0.68f, 0.08f, 0xFFDDD2BE.toInt(), rotY = a.yaw, rotZ = 90f)
        }
    }

    private fun drawVehicles() {
        for (v in sim.vehicles) {
            val isDriving = sim.currentVehicle?.id == v.id
            when (v.type) {
                VehicleType.TRACTOR -> drawTractor(v, isDriving)
                VehicleType.BICYCLE -> drawBicycle(v, isDriving)
                VehicleType.SCOOTER -> drawScooter(v, isDriving)
                VehicleType.MOTORCYCLE -> drawMotorcycle(v, isDriving)
                VehicleType.BULLOCK_CART -> drawBullockCart(v, isDriving)
            }
        }
    }

    private fun drawTractor(v: VehicleEntity, occupied: Boolean) {
        drawShadowDisc(v.x, v.z, 2.2f, 3.0f, 0.34f)
        val r = Math.toRadians(v.yaw.toDouble())
        val fx = sin(r).toFloat(); val fz = cos(r).toFloat()
        val rx = cos(r).toFloat(); val rz = -sin(r).toFloat()
        // Chassis & Red Engine Hood
        drawMesh(box, v.x, 1.05f, v.z, 1.65f, 0.6f, 3.2f, 0xFF28282B.toInt(), rotY = v.yaw)
        drawMesh(box, v.x + fx * 0.65f, 1.6f, v.z + fz * 0.65f, 1.15f, 0.9f, 1.85f, v.primaryColor, rotY = v.yaw)
        // Rear big wheels
        drawMesh(cylinder, v.x - rx * 1.05f - fx * 0.85f, 0.82f, v.z - rz * 1.05f - fz * 0.85f, 1.65f, 0.52f, 1.65f, 0xFF1F1F22.toInt(), rotY = v.yaw, rotZ = 90f)
        drawMesh(cylinder, v.x + rx * 1.05f - fx * 0.85f, 0.82f, v.z + rz * 1.05f - fz * 0.85f, 1.65f, 0.52f, 1.65f, 0xFF1F1F22.toInt(), rotY = v.yaw, rotZ = 90f)
        // Front small wheels
        drawMesh(cylinder, v.x - rx * 0.88f + fx * 1.2f, 0.45f, v.z - rz * 0.88f + fz * 1.2f, 0.9f, 0.32f, 0.9f, 0xFF222226.toInt(), rotY = v.yaw + v.steerAngle, rotZ = 90f)
        drawMesh(cylinder, v.x + rx * 0.88f + fx * 1.2f, 0.45f, v.z + rz * 0.88f + fz * 1.2f, 0.9f, 0.32f, 0.9f, 0xFF222226.toInt(), rotY = v.yaw + v.steerAngle, rotZ = 90f)
        // Mudguards & exhaust pipe
        drawMesh(cylinder, v.x + fx * 1.15f + rx * 0.45f, 2.35f, v.z + fz * 1.15f + rz * 0.45f, 0.14f, 1.2f, 0.14f, 0xFF2A2A2D.toInt())
        // Tractor exhaust smoke puff when driving!
        if (occupied && abs(v.speed) > 0.2f) {
            val puff = (sim.worldTime * 3.5f) % 1f
            drawMesh(sphere, v.x + fx * 1.15f + rx * 0.45f, 2.95f + puff * 1.4f, v.z + fz * 1.15f + rz * 0.45f, 0.3f + puff * 0.55f, 0.25f + puff * 0.4f, 0.3f + puff * 0.55f, 0xFFDDDDDD.toInt(), alpha = (1f - puff) * 0.45f)
        }
        // Headlight glow at night
        drawMesh(sphere, v.x + fx * 1.62f, 1.65f, v.z + fz * 1.62f, 0.26f, 0.26f, 0.18f, 0xFFFFE599.toInt(), emissive = isNightGlow * 1.5f)
        // Driver seat & seated player if occupied
        drawMesh(box, v.x - fx * 0.78f, 1.5f, v.z - fz * 0.78f, 0.7f, 0.2f, 0.65f, 0xFF3A281E.toInt(), rotY = v.yaw)
        if (occupied) {
            drawHumanoid(v.x - fx * 0.75f, v.z - fz * 0.75f, v.yaw, 0f, 0f, 0xFF3E6B48.toInt(), 0xFF42526B.toInt(), 0xFFC58A5E.toInt(), 0xFF1F1814.toInt(), 0xFFD99A2E.toInt(), false, 0.95f, Expression.HAPPY, false, true, false, seatedYOffset = 0.75f)
        }
    }

    private fun drawBicycle(v: VehicleEntity, occupied: Boolean) {
        drawShadowDisc(v.x, v.z, 0.8f, 1.6f, 0.2f)
        val r = Math.toRadians(v.yaw.toDouble())
        val fx = sin(r).toFloat(); val fz = cos(r).toFloat()
        drawMesh(cylinder, v.x + fx * 0.72f, 0.46f, v.z + fz * 0.72f, 0.88f, 0.08f, 0.88f, 0xFF1F1F22.toInt(), rotY = v.yaw, rotZ = 90f)
        drawMesh(cylinder, v.x - fx * 0.72f, 0.46f, v.z - fz * 0.72f, 0.88f, 0.08f, 0.88f, 0xFF1F1F22.toInt(), rotY = v.yaw, rotZ = 90f)
        drawMesh(box, v.x, 0.86f, v.z, 0.1f, 0.1f, 1.4f, v.primaryColor, rotY = v.yaw)
        drawMesh(box, v.x + fx * 0.62f, 1.24f, v.z + fz * 0.62f, 0.82f, 0.08f, 0.08f, 0xFFCCCCCC.toInt(), rotY = v.yaw)
        drawMesh(box, v.x - fx * 0.35f, 1.05f, v.z - fz * 0.35f, 0.26f, 0.12f, 0.34f, 0xFF3E2A1E.toInt(), rotY = v.yaw)
        if (occupied) {
            drawHumanoid(v.x - fx * 0.2f, v.z - fz * 0.2f, v.yaw, sim.playerWalkCycle * 1.4f, abs(v.speed), 0xFF3E6B48.toInt(), 0xFF42526B.toInt(), 0xFFC58A5E.toInt(), 0xFF1F1814.toInt(), 0xFFD99A2E.toInt(), false, 0.96f, Expression.HAPPY, false, true, false, seatedYOffset = 0.38f)
        }
    }

    private fun drawScooter(v: VehicleEntity, occupied: Boolean) {
        drawShadowDisc(v.x, v.z, 1.0f, 1.9f, 0.25f)
        val r = Math.toRadians(v.yaw.toDouble())
        val fx = sin(r).toFloat(); val fz = cos(r).toFloat()
        drawMesh(cylinder, v.x + fx * 0.8f, 0.32f, v.z + fz * 0.8f, 0.62f, 0.22f, 0.62f, 0xFF1F1F22.toInt(), rotY = v.yaw, rotZ = 90f)
        drawMesh(cylinder, v.x - fx * 0.8f, 0.32f, v.z - fz * 0.8f, 0.62f, 0.22f, 0.62f, 0xFF1F1F22.toInt(), rotY = v.yaw, rotZ = 90f)
        // Retro rounded leg shield & body
        drawMesh(box, v.x - fx * 0.15f, 0.66f, v.z - fz * 0.15f, 0.72f, 0.45f, 1.7f, v.primaryColor, rotY = v.yaw)
        drawMesh(box, v.x + fx * 0.65f, 0.98f, v.z + fz * 0.65f, 0.76f, 0.95f, 0.3f, v.primaryColor, rotY = v.yaw)
        drawMesh(box, v.x - fx * 0.35f, 0.98f, v.z - fz * 0.35f, 0.56f, 0.22f, 0.95f, 0xFF2D2824.toInt(), rotY = v.yaw)
        drawMesh(sphere, v.x + fx * 0.78f, 1.38f, v.z + fz * 0.78f, 0.22f, 0.22f, 0.22f, 0xFFFFE599.toInt(), emissive = isNightGlow * 1.4f)
        if (occupied) {
            drawHumanoid(v.x - fx * 0.25f, v.z - fz * 0.25f, v.yaw, 0f, 0f, 0xFF3E6B48.toInt(), 0xFF42526B.toInt(), 0xFFC58A5E.toInt(), 0xFF1F1814.toInt(), 0xFFD99A2E.toInt(), false, 0.96f, Expression.HAPPY, false, true, false, seatedYOffset = 0.35f)
        }
    }

    private fun drawMotorcycle(v: VehicleEntity, occupied: Boolean) {
        drawShadowDisc(v.x, v.z, 1.0f, 2.0f, 0.26f)
        val r = Math.toRadians(v.yaw.toDouble())
        val fx = sin(r).toFloat(); val fz = cos(r).toFloat()
        drawMesh(cylinder, v.x + fx * 0.92f, 0.44f, v.z + fz * 0.92f, 0.86f, 0.22f, 0.86f, 0xFF1D1D20.toInt(), rotY = v.yaw, rotZ = 90f)
        drawMesh(cylinder, v.x - fx * 0.92f, 0.44f, v.z - fz * 0.92f, 0.86f, 0.22f, 0.86f, 0xFF1D1D20.toInt(), rotY = v.yaw, rotZ = 90f)
        drawMesh(box, v.x + fx * 0.2f, 0.95f, v.z + fz * 0.2f, 0.46f, 0.42f, 0.9f, v.secondaryColor, rotY = v.yaw)
        drawMesh(box, v.x - fx * 0.45f, 0.88f, v.z - fz * 0.45f, 0.44f, 0.2f, 0.85f, 0xFF2B2826.toInt(), rotY = v.yaw)
        drawMesh(sphere, v.x + fx * 0.82f, 1.2f, v.z + fz * 0.82f, 0.24f, 0.24f, 0.24f, 0xFFFFE599.toInt(), emissive = isNightGlow * 1.5f)
        if (occupied) {
            drawHumanoid(v.x - fx * 0.35f, v.z - fz * 0.35f, v.yaw, 0f, 0f, 0xFF3E6B48.toInt(), 0xFF42526B.toInt(), 0xFFC58A5E.toInt(), 0xFF1F1814.toInt(), 0xFFD99A2E.toInt(), false, 0.96f, Expression.HAPPY, false, true, false, seatedYOffset = 0.32f)
        }
    }

    private fun drawBullockCart(v: VehicleEntity, occupied: Boolean) {
        drawShadowDisc(v.x, v.z, 2.2f, 3.8f, 0.32f)
        val r = Math.toRadians(v.yaw.toDouble())
        val fx = sin(r).toFloat(); val fz = cos(r).toFloat()
        val rx = cos(r).toFloat(); val rz = -sin(r).toFloat()
        // Wooden flatbed cart
        drawMesh(box, v.x - fx * 0.8f, 1.05f, v.z - fz * 0.8f, 1.9f, 0.24f, 2.9f, v.primaryColor, rotY = v.yaw)
        drawMesh(box, v.x - fx * 0.8f - rx * 0.9f, 1.48f, v.z - fz * 0.8f - rz * 0.9f, 0.14f, 0.72f, 2.8f, 0xFF6B4624.toInt(), rotY = v.yaw)
        drawMesh(box, v.x - fx * 0.8f + rx * 0.9f, 1.48f, v.z - fz * 0.8f + rz * 0.9f, 0.14f, 0.72f, 2.8f, 0xFF6B4624.toInt(), rotY = v.yaw)
        // Big spoked wooden wheels
        drawMesh(cylinder, v.x - fx * 0.8f - rx * 1.1f, 0.82f, v.z - fz * 0.8f - rz * 1.1f, 1.6f, 0.18f, 1.6f, 0xFF5A3B20.toInt(), rotY = v.yaw, rotZ = 90f)
        drawMesh(cylinder, v.x - fx * 0.8f + rx * 1.1f, 0.82f, v.z - fz * 0.8f + rz * 1.1f, 1.6f, 0.18f, 1.6f, 0xFF5A3B20.toInt(), rotY = v.yaw, rotZ = 90f)
        // Wooden yoke beam
        drawMesh(box, v.x + fx * 1.1f, 1.08f, v.z + fz * 1.1f, 0.14f, 0.14f, 2.9f, 0xFF6B4624.toInt(), rotY = v.yaw)
        // Two white bullocks pulling ahead
        val bob = sin(sim.worldTime * (if (abs(v.speed) > 0.2f) 6f else 1.5f)) * 0.08f
        for (side in listOf(-0.72f, 0.72f)) {
            val bx = v.x + fx * 2.2f + rx * side
            val bz = v.z + fz * 2.2f + rz * side
            drawMesh(box, bx, 1.0f + bob, bz, 0.65f, 0.7f, 1.5f, 0xFFECE4D6.toInt(), rotY = v.yaw)
            drawMesh(box, bx + fx * 0.9f, 1.18f + bob, bz + fz * 0.9f, 0.4f, 0.4f, 0.5f, 0xFFECE4D6.toInt(), rotY = v.yaw)
            drawMesh(cylinder, bx + fx * 0.9f, 1.44f + bob, bz + fz * 0.9f, 0.07f, 0.56f, 0.07f, 0xFFCCB89E.toInt(), rotY = v.yaw, rotZ = 90f)
        }
        if (occupied) {
            drawHumanoid(v.x - fx * 0.2f, v.z - fz * 0.2f, v.yaw, 0f, 0f, 0xFF3E6B48.toInt(), 0xFF42526B.toInt(), 0xFFC58A5E.toInt(), 0xFF1F1814.toInt(), 0xFFD99A2E.toInt(), false, 0.95f, Expression.HAPPY, false, true, false, seatedYOffset = 0.5f)
        }
    }

    private fun drawNpcs() {
        for (npc in sim.npcs) {
            if (npc.indoor != InteriorId.NONE) continue
            val expr = if (npc.talking) {
                if (((sim.worldTime * 4f).toInt() % 2) == 0) Expression.TALKING else Expression.HAPPY
            } else npc.expression
            drawHumanoid(
                x = npc.x, z = npc.z, yaw = npc.yaw,
                walkCycle = npc.walkCycle, speed = npc.speed,
                shirtColor = npc.shirtColor, lowerColor = npc.lowerColor,
                skinColor = npc.skinColor, hairColor = npc.hairColor,
                accentColor = npc.accentColor, isFemale = npc.isFemale,
                heightScale = npc.heightScale, expression = expr,
                hasBag = npc.role == NpcRole.SCHOOL_STUDENT || npc.role == NpcRole.COLLEGE_STUDENT,
                isPlayer = false, lanternLit = false
            )
        }
    }

    private fun drawHumanoid(
        x: Float, z: Float, yaw: Float,
        walkCycle: Float, speed: Float,
        shirtColor: Int, lowerColor: Int, skinColor: Int, hairColor: Int, accentColor: Int,
        isFemale: Boolean, heightScale: Float, expression: Expression,
        hasBag: Boolean, isPlayer: Boolean, lanternLit: Boolean,
        seatedYOffset: Float = 0f
    ) {
        if (seatedYOffset == 0f) {
            drawShadowDisc(x, z, 0.72f * heightScale, 0.72f * heightScale, 0.25f)
        }
        val s = heightScale
        val swing = if (speed > 0.15f) sin(walkCycle) * 28f else 0f
        val rad = Math.toRadians(yaw.toDouble())
        val rx = cos(rad).toFloat(); val rz = -sin(rad).toFloat()
        val fx = sin(rad).toFloat(); val fz = cos(rad).toFloat()
        val y0 = seatedYOffset

        // Legs
        drawMesh(box, x - rx * 0.16f * s, y0 + 0.44f * s, z - rz * 0.16f * s, 0.22f * s, 0.82f * s, 0.22f * s, lowerColor, rotY = yaw, rotX = swing)
        drawMesh(box, x + rx * 0.16f * s, y0 + 0.44f * s, z + rz * 0.16f * s, 0.22f * s, 0.82f * s, 0.22f * s, lowerColor, rotY = yaw, rotX = -swing)
        // Torso
        drawMesh(box, x, y0 + 1.15f * s, z, 0.56f * s, 0.68f * s, 0.34f * s, shirtColor, rotY = yaw)
        if (isFemale) {
            // Traditional Dupatta / Saree drape accent
            drawMesh(box, x + rx * 0.16f * s, y0 + 1.12f * s, z + rz * 0.16f * s, 0.28f * s, 0.76f * s, 0.38f * s, accentColor, rotY = yaw, rotZ = 14f)
        }
        if (hasBag) {
            // Vintage 1990s cloth school/college bag on back
            drawMesh(box, x - fx * 0.25f * s, y0 + 1.14f * s, z - fz * 0.25f * s, 0.42f * s, 0.5f * s, 0.2f * s, accentColor, rotY = yaw)
        }
        // Arms
        drawMesh(box, x - rx * 0.38f * s, y0 + 1.12f * s, z - rz * 0.38f * s, 0.18f * s, 0.62f * s, 0.18f * s, skinColor, rotY = yaw, rotX = -swing)
        drawMesh(box, x + rx * 0.38f * s, y0 + 1.12f * s, z + rz * 0.38f * s, 0.18f * s, 0.62f * s, 0.18f * s, skinColor, rotY = yaw, rotX = swing)
        // Head
        val hy = y0 + 1.72f * s
        drawMesh(sphere, x, hy, z, 0.44f * s, 0.46f * s, 0.44f * s, skinColor)
        // Hair / Turban
        if (!isFemale && !isPlayer && !hasBag && accentColor == 0xFFE07A22.toInt()) {
            // Farmer saffron pagri/turban
            drawMesh(sphere, x, hy + 0.18f * s, z, 0.50f * s, 0.28f * s, 0.50f * s, accentColor)
        } else {
            drawMesh(sphere, x, hy + 0.14f * s, z - fz * 0.04f * s, 0.46f * s, 0.30f * s, 0.46f * s, hairColor)
        }
        // Dynamic animated facial expression texture on front of head!
        faceTextures[expression]?.let { tex ->
            drawTexturedQuad(tex, x + fx * 0.23f * s, hy - 0.02f * s, z + fz * 0.23f * s, 0.36f * s, 0.34f * s, yaw)
        }
        // Player holding warm brass oil lantern at night
        if (isPlayer && lanternLit) {
            val lx = x + rx * 0.52f; val lz = z + rz * 0.52f
            drawMesh(sphere, lx, y0 + 0.85f, lz, 0.24f, 0.32f, 0.24f, 0xFFFFD166.toInt(), emissive = 1.4f)
            drawMesh(sphere, lx, y0 + 0.85f, lz, 1.4f, 1.4f, 1.4f, 0xFFFFC145.toInt(), emissive = 0.8f, alpha = 0.2f)
        }
    }

    private fun drawBirdsAndKite() {
        val h = sim.timeHours
        if (h in 5.5f..18.5f && sim.weather != WeatherType.RAINY) {
            for (i in 0 until 6) {
                val a = sim.worldTime * 0.45f + i * 1.05f
                val bx = cos(a) * (18f + i * 5f)
                val bz = sin(a) * (16f + i * 4f)
                val by = 18f + (i % 3) * 3.5f
                val flap = sin(sim.worldTime * 8.5f + i) * 28f
                drawMesh(box, bx, by, bz, 0.9f, 0.06f, 0.22f, 0xFF282422.toInt(), rotY = -a * 57f, rotZ = flap)
            }
            // Nostalgic diamond kite flying in sunny sky!
            if (sim.weather == WeatherType.SUNNY) {
                val kx = -18f + sin(sim.worldTime * 0.9f) * 3.5f
                val ky = 22f + cos(sim.worldTime * 1.1f) * 1.2f
                val kz = 8f
                drawMesh(box, kx, ky, kz, 1.2f, 1.2f, 0.06f, 0xFFE63946.toInt(), rotZ = 45f + sin(sim.worldTime * 2f) * 12f, emissive = 0.2f)
            }
        }
    }

    private fun drawRain() {
        val t = sim.worldTime
        for (i in 0 until 60) {
            val sx = ((rainSeeds[i * 3] - 0.5f) * 36f) + sim.playerX
            val sz = ((rainSeeds[i * 3 + 1] - 0.5f) * 36f) + sim.playerZ
            val fall = ((t * 18f + rainSeeds[i * 3 + 2] * 22f) % 22f)
            val sy = 20f - fall
            drawMesh(box, sx, sy, sz, 0.045f, 1.35f, 0.045f, 0xFFCDE5F5.toInt(), rotZ = 10f, emissive = 0.35f, alpha = 0.65f)
        }
    }

    private fun drawFireflies() {
        val t = sim.worldTime
        for (i in 0 until 24) {
            val a = i * 0.7f + t * 0.5f
            val fx = sim.playerX + cos(a) * (4f + (i % 6) * 2.4f)
            val fz = sim.playerZ + sin(a * 0.8f) * (4f + (i % 5) * 2.2f)
            val fy = 1.2f + sin(t * 2f + i) * 0.7f
            val pulse = (sin(t * 4f + i * 2f) * 0.5f + 0.5f)
            drawMesh(sphere, fx, fy, fz, 0.14f, 0.14f, 0.14f, 0xFFFFE566.toInt(), emissive = 1.6f * pulse, alpha = pulse)
        }
    }

    /** Cozy 3D enterable interiors for Home, Kirana Shop, Primary School & Rampur College */
    private fun drawInteriorScene(interior: InteriorId) {
        prepareLitShader()
        val floorCol = when (interior) {
            InteriorId.HOME -> 0xFFB08962.toInt()
            InteriorId.KIRANA_SHOP -> 0xFF9E8C75.toInt()
            InteriorId.SCHOOL -> 0xFFC2B29A.toInt()
            InteriorId.COLLEGE -> 0xFFD9CEBC.toInt()
            InteriorId.NONE -> 0xFF999999.toInt()
        }
        val wallCol = when (interior) {
            InteriorId.HOME -> 0xFFE5CEAE.toInt()
            InteriorId.KIRANA_SHOP -> 0xFFF2DCB0.toInt()
            InteriorId.SCHOOL -> 0xFFE8D8B5.toInt()
            InteriorId.COLLEGE -> 0xFFF0E6D2.toInt()
            InteriorId.NONE -> 0xFFEEEEEE.toInt()
        }

        // Room box: floor, back wall, side walls, wooden ceiling beams
        drawMesh(box, 0f, -0.25f, 0f, 12f, 0.5f, 10f, floorCol)
        drawMesh(box, 0f, 2.5f, -4.8f, 12f, 5.2f, 0.4f, wallCol)
        drawMesh(box, -5.8f, 2.5f, 0f, 0.4f, 5.2f, 10f, wallCol)
        drawMesh(box, 5.8f, 2.5f, 0f, 0.4f, 5.2f, 10f, wallCol)
        // Warm overhead ceiling lamp glowing softly
        drawMesh(sphere, 0f, 4.4f, -0.5f, 0.55f, 0.55f, 0.55f, 0xFFFFE082.toInt(), emissive = 1.2f)
        // Exit doorway mat on floor (front +Z)
        drawMesh(box, 0f, 0.04f, 4.1f, 2.4f, 0.08f, 1.3f, 0xFF9E3B28.toInt())

        // Window showing live outside sky color
        val outsideSky = ((skyColor[0] * 255).toInt() shl 16) or ((skyColor[1] * 255).toInt() shl 8) or (skyColor[2] * 255).toInt()
        drawMesh(box, -3.4f, 2.6f, -4.55f, 2.2f, 1.6f, 0.1f, outsideSky, emissive = 0.7f)

        when (interior) {
            InteriorId.HOME -> {
                // Cozy handwoven rug + Charpai + 1990s Transistor Radio + Clay Matka
                drawMesh(box, 0f, 0.03f, -0.2f, 4.2f, 0.06f, 3.0f, 0xFFB84C35.toInt())
                drawMesh(box, -2.5f, 0.48f, -1.0f, 1.7f, 0.18f, 2.9f, 0xFFC59B62.toInt())
                drawMesh(box, -2.5f, 0.24f, -1.0f, 1.55f, 0.45f, 2.7f, 0xFF6B4226.toInt())
                drawMesh(box, 2.4f, 0.55f, -1.4f, 1.3f, 1.1f, 0.9f, 0xFF6B4226.toInt())
                drawMesh(box, 2.4f, 1.35f, -1.4f, 0.85f, 0.5f, 0.45f, 0xFF33261E.toInt())
                drawMesh(box, 2.4f, 1.35f, -1.16f, 0.65f, 0.2f, 0.05f, if (sim.radioPlaying) 0xFFFFD166.toInt() else 0xFFA69882.toInt(), emissive = if (sim.radioPlaying) 1.0f else 0f)
                drawMesh(sphere, 3.9f, 0.5f, -3.4f, 0.85f, 0.95f, 0.85f, 0xFFA64B2A.toInt())
            }
            InteriorId.KIRANA_SHOP -> {
                // Shelves stacked with colorful jars + counter + Sharma Ji
                drawMesh(box, 0f, 0.72f, -1.4f, 7.6f, 1.44f, 1.1f, 0xFF7B4E2D.toInt())
                drawMesh(box, 0f, 2.2f, -4.3f, 8.8f, 3.2f, 0.5f, 0xFF6B4226.toInt())
                val jarColors = listOf(0xFFE69F24.toInt(), 0xFFD94A5A.toInt(), 0xFF3E8C5B.toInt(), 0xFF42A8C2.toInt(), 0xFFF2C92E.toInt())
                for (r in 0 until 3) {
                    for (c in 0 until 7) {
                        drawMesh(box, -3.0f + c * 1.0f, 1.2f + r * 0.95f, -4.0f, 0.55f, 0.65f, 0.45f, jarColors[(r + c) % jarColors.size])
                    }
                }
                drawHumanoid(0f, -2.5f, 0f, 0f, 0f, 0xFFE6D2A2.toInt(), 0xFF8B7355.toInt(), 0xFFC68A5E.toInt(), 0xFF3E352F.toInt(), 0xFFB3392B.toInt(), false, 1.0f, Expression.HAPPY, false, false, false)
            }
            InteriorId.SCHOOL -> {
                // Green blackboard + teacher desk + wooden student benches + Master Ji
                drawTexturedQuad(schoolBoardTex, 0f, 2.65f, -4.5f, 5.4f, 2.6f, 0f)
                drawMesh(box, 0f, 0.6f, -2.8f, 2.6f, 1.2f, 1.0f, 0xFF754A2B.toInt())
                for (bz in listOf(0.0f, 1.7f)) {
                    for (bx in listOf(-2.5f, 2.5f)) {
                        drawMesh(box, bx, 0.45f, bz, 2.2f, 0.14f, 0.7f, 0xFF8C5B32.toInt())
                        drawMesh(box, bx, 0.78f, bz - 0.55f, 2.2f, 0.12f, 0.5f, 0xFF6B4226.toInt())
                    }
                }
                drawHumanoid(-1.8f, -2.6f, 0f, 0f, 0f, 0xFFE8E4DA.toInt(), 0xFF6B5C4E.toInt(), 0xFFBE8157.toInt(), 0xFF423A35.toInt(), 0xFF2B4C6F.toInt(), false, 1.02f, Expression.HAPPY, false, false, false)
            }
            InteriorId.COLLEGE -> {
                // Notice board + library shelf + lecture benches + Prof. Verma
                drawTexturedQuad(collegeBoardTex, 0f, 2.75f, -4.5f, 5.8f, 2.7f, 0f)
                drawMesh(box, 4.3f, 1.9f, -2.5f, 1.8f, 3.6f, 0.8f, 0xFF613D23.toInt())
                for (bx in listOf(-2.6f, 2.2f)) {
                    drawMesh(box, bx, 0.52f, 0.6f, 2.6f, 0.16f, 0.9f, 0xFF754A2B.toInt())
                }
                drawHumanoid(0f, -2.8f, 0f, 0f, 0f, 0xFFD9E3E8.toInt(), 0xFF494D54.toInt(), 0xFFC58C63.toInt(), 0xFF5C5855.toInt(), 0xFF7D2E20.toInt(), false, 1.03f, Expression.HAPPY, false, false, false)
            }
            InteriorId.NONE -> Unit
        }

        // Player inside the room
        drawHumanoid(
            x = sim.indoorX, z = sim.indoorZ, yaw = sim.indoorYaw,
            walkCycle = sim.playerWalkCycle, speed = sim.playerSpeed,
            shirtColor = 0xFF3E6B48.toInt(), lowerColor = 0xFF42526B.toInt(),
            skinColor = 0xFFC58A5E.toInt(), hairColor = 0xFF1F1814.toInt(),
            accentColor = 0xFFD99A2E.toInt(), isFemale = false,
            heightScale = 1.0f, expression = Expression.HAPPY,
            hasBag = false, isPlayer = true, lanternLit = false
        )
    }

    private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t
}
