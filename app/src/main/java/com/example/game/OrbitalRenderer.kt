package com.example.game

import android.content.Context
import android.graphics.BitmapFactory
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.GLUtils
import android.opengl.Matrix
import com.example.R
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

class OrbitalRenderer(
    private val engine: GameEngine,
    private val context: Context
) : GLSurfaceView.Renderer {

    private var program = 0
    private var aPosition = 0
    private var aNormal = 0
    private var aTexCoord = 0
    private var uMvpMatrix = 0
    private var uModelMatrix = 0
    private var uColor = 0
    private var uEmissive = 0
    private var uUseLighting = 0
    private var uUseTexture = 0
    private var uTexture = 0
    private var uUseAo = 0
    private var uAoTexture = 0
    private var uUsePbrFloor = 0
    private var uUseDispFloor = 0
    private var uNormalMap = 0
    private var uOrmMap = 0
    private var uHeightMap = 0
    private var uEnvMap = 0
    private var uNightFactor = 0
    private var uFogScale = 0
    private var uFogColor = 0
    private var uCameraPos = 0

    private var npcFaceTextureId = 0
    private var playerAtlasTextureId = 0
    private var stewardAtlasTextureId = 0
    private var bulletAoTextureId = 0
    private var sksAlbedoTextureId = 0
    private var sksAoTextureId = 0
    private var palette32ToneTextureId = 0
    private var shadowBlobTextureId = 0
    private var graniteDiffuseTextureId = 0
    private var graniteNormalTextureId = 0
    private var graniteOrmTextureId = 0
    private var graniteHeightTextureId = 0
    private var roadDiffuseTextureId = 0
    private var roadDispTextureId = 0
    private var eveningSkyTextureId = 0

    private data class CharacterRigMeshes(
        val torso: MeshData,
        val legs: MeshData,
        val shoes: MeshData,
        val skin: MeshData,
        val hair: MeshData,
        val face: MeshData,
        val textureId: Int
    )

    private data class SksRifleMeshes(
        val stockWood: MeshData,
        val forendWood: MeshData,
        val gripWood: MeshData,
        val receiverSteel: MeshData,
        val risRail: MeshData,
        val barrelSteel: MeshData,
        val magazineSteel: MeshData,
        val muzzleTip: MeshData
    )

    private data class Palette32Meshes(
        val doorOpenLamp: MeshData,
        val doorClosedLamp: MeshData,
        val turretBase: MeshData,
        val turretArmor: MeshData,
        val turretActiveLens: MeshData,
        val turretSafeLens: MeshData,
        val droneChassis: MeshData,
        val droneTrim: MeshData,
        val droneEye: MeshData,
        val lanternWood: MeshData,
        val lanternRoof: MeshData,
        val lanternSlate: MeshData
    )

    private lateinit var cubeMesh: MeshData
    private lateinit var faceQuadMesh: MeshData
    private lateinit var skyBackdropMesh: MeshData
    private lateinit var shadowQuadMesh: MeshData
    private lateinit var bulletBodyMesh: MeshData
    private lateinit var bulletTipMesh: MeshData
    private lateinit var bulletPrimerMesh: MeshData
    private lateinit var sksRifleMeshes: SksRifleMeshes
    private lateinit var paletteMeshes: Palette32Meshes
    private lateinit var explorerRig: CharacterRigMeshes
    private lateinit var stewardRig: CharacterRigMeshes
    private lateinit var floorMesh: MeshData
    private lateinit var majorGridMesh: MeshData
    private lateinit var minorGridMesh: MeshData
    private lateinit var octaMesh: MeshData
    private lateinit var wideRingMesh: MeshData
    private lateinit var thinRingMesh: MeshData
    private lateinit var coneMesh: MeshData
    private lateinit var lowPolyConeMesh: MeshData
    private lateinit var leftWingMesh: MeshData
    private lateinit var rightWingMesh: MeshData
    private lateinit var webMesh: MeshData
    private lateinit var shimaHelper: ShimaRendererHelper

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    private var camX = 7f
    private var camZ = 23f
    private var renderedWorldWidth = 0f
    private var renderedWorldHeight = 0f
    private var lastFrameNs = 0L
    private var animTime = 0f

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        // #0D192B scene background
        GLES20.glClearColor(0.051f, 0.098f, 0.169f, 1.0f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        program = createProgram(VERTEX_SHADER, FRAGMENT_SHADER)
        aPosition = GLES20.glGetAttribLocation(program, "aPosition")
        aNormal = GLES20.glGetAttribLocation(program, "aNormal")
        aTexCoord = GLES20.glGetAttribLocation(program, "aTexCoord")
        uMvpMatrix = GLES20.glGetUniformLocation(program, "uMvpMatrix")
        uModelMatrix = GLES20.glGetUniformLocation(program, "uModelMatrix")
        uColor = GLES20.glGetUniformLocation(program, "uColor")
        uEmissive = GLES20.glGetUniformLocation(program, "uEmissive")
        uUseLighting = GLES20.glGetUniformLocation(program, "uUseLighting")
        uUseTexture = GLES20.glGetUniformLocation(program, "uUseTexture")
        uTexture = GLES20.glGetUniformLocation(program, "uTexture")
        uUseAo = GLES20.glGetUniformLocation(program, "uUseAo")
        uAoTexture = GLES20.glGetUniformLocation(program, "uAoTexture")
        uUsePbrFloor = GLES20.glGetUniformLocation(program, "uUsePbrFloor")
        uUseDispFloor = GLES20.glGetUniformLocation(program, "uUseDispFloor")
        uNormalMap = GLES20.glGetUniformLocation(program, "uNormalMap")
        uOrmMap = GLES20.glGetUniformLocation(program, "uOrmMap")
        uHeightMap = GLES20.glGetUniformLocation(program, "uHeightMap")
        uEnvMap = GLES20.glGetUniformLocation(program, "uEnvMap")
        uNightFactor = GLES20.glGetUniformLocation(program, "uNightFactor")
        uFogScale = GLES20.glGetUniformLocation(program, "uFogScale")
        uFogColor = GLES20.glGetUniformLocation(program, "uFogColor")
        uCameraPos = GLES20.glGetUniformLocation(program, "uCameraPos")

        npcFaceTextureId = loadTexture(R.drawable.img_npc_face_beard)
        playerAtlasTextureId = loadTexture(R.drawable.img_player_character_atlas)
        stewardAtlasTextureId = loadTexture(R.drawable.img_steward_character_atlas)
        bulletAoTextureId = loadTexture(R.drawable.img_bullet_ao)
        sksAlbedoTextureId = loadTexture(R.drawable.img_sks_albedo)
        sksAoTextureId = loadTexture(R.drawable.img_sks_ao)
        palette32ToneTextureId = loadTexture(R.drawable.img_palette32_tone)
        shadowBlobTextureId = loadTexture(R.drawable.img_shadow_blob)
        graniteDiffuseTextureId = loadTexture(R.drawable.img_granite_floor_d, repeat = true)
        graniteNormalTextureId = loadTexture(R.drawable.img_granite_floor_n, repeat = true)
        graniteOrmTextureId = loadTexture(R.drawable.img_granite_floor_orm, repeat = true)
        graniteHeightTextureId = loadTexture(R.drawable.img_granite_floor_ht, repeat = true)
        roadDiffuseTextureId = loadTexture(R.drawable.img_road_damaged_diff, repeat = true)
        roadDispTextureId = loadTexture(R.drawable.img_road_damaged_disp, repeat = true)
        eveningSkyTextureId = loadTexture(R.drawable.img_evening_sky_hdri)

        cubeMesh = OrbitalMeshes.createUnitCube()
        faceQuadMesh = OrbitalMeshes.createFrontFaceQuad()
        skyBackdropMesh = OrbitalMeshes.createFrontFaceQuad(uMin = 0.22f, vMin = 0.16f, uMax = 0.78f, vMax = 0.47f)
        shadowQuadMesh = OrbitalMeshes.createFloorQuad()
        bulletBodyMesh = OrbitalMeshes.createUnitCube(uMin = 0.08f, vMin = 0.62f, uMax = 0.80f, vMax = 0.96f)
        bulletTipMesh = OrbitalMeshes.createConeMesh(segments = 10, uMin = 0.44f, vMin = 0.24f, uMax = 0.92f, vMax = 0.58f)
        bulletPrimerMesh = OrbitalMeshes.createFrontFaceQuad(uMin = 0.81f, vMin = 0.01f, uMax = 0.99f, vMax = 0.18f)
        sksRifleMeshes = SksRifleMeshes(
            stockWood = OrbitalMeshes.createUnitCube(uMin = 0.36f, vMin = 0.42f, uMax = 0.76f, vMax = 0.58f),
            forendWood = OrbitalMeshes.createUnitCube(uMin = 0.08f, vMin = 0.28f, uMax = 0.78f, vMax = 0.35f),
            gripWood = OrbitalMeshes.createUnitCube(uMin = 0.01f, vMin = 0.80f, uMax = 0.24f, vMax = 0.91f),
            receiverSteel = OrbitalMeshes.createUnitCube(uMin = 0.06f, vMin = 0.18f, uMax = 0.48f, vMax = 0.24f),
            risRail = OrbitalMeshes.createUnitCube(uMin = 0.02f, vMin = 0.01f, uMax = 0.44f, vMax = 0.11f),
            barrelSteel = OrbitalMeshes.createUnitCube(uMin = 0.12f, vMin = 0.12f, uMax = 0.65f, vMax = 0.17f),
            magazineSteel = OrbitalMeshes.createUnitCube(uMin = 0.04f, vMin = 0.52f, uMax = 0.14f, vMax = 0.72f),
            muzzleTip = OrbitalMeshes.createConeMesh(segments = 8, uMin = 0.15f, vMin = 0.12f, uMax = 0.35f, vMax = 0.17f)
        )
        paletteMeshes = Palette32Meshes(
            doorOpenLamp = OrbitalMeshes.createPaletteCube(Palette32Color.SIGNAL_GREEN),
            doorClosedLamp = OrbitalMeshes.createPaletteCube(Palette32Color.SIGNAL_AMBER),
            turretBase = OrbitalMeshes.createPaletteCube(Palette32Color.KON_DARK),
            turretArmor = OrbitalMeshes.createPaletteCube(Palette32Color.SLATE),
            turretActiveLens = OrbitalMeshes.createPaletteCube(Palette32Color.SIGNAL_RED),
            turretSafeLens = OrbitalMeshes.createPaletteCube(Palette32Color.SIGNAL_GREEN),
            droneChassis = OrbitalMeshes.createPaletteCube(Palette32Color.INDIGO),
            droneTrim = OrbitalMeshes.createPaletteCube(Palette32Color.GOLD),
            droneEye = OrbitalMeshes.createPaletteCube(Palette32Color.SIGNAL_RED),
            lanternWood = OrbitalMeshes.createPaletteCube(Palette32Color.WOOD),
            lanternRoof = OrbitalMeshes.createPaletteCube(Palette32Color.ACCENT_RED),
            lanternSlate = OrbitalMeshes.createPaletteCube(Palette32Color.SLATE)
        )
        explorerRig = CharacterRigMeshes(
            torso = OrbitalMeshes.createUnitCube(uMin = 0.36f, vMin = 0.18f, uMax = 0.56f, vMax = 0.44f),
            legs = OrbitalMeshes.createUnitCube(uMin = 0.25f, vMin = 0.33f, uMax = 0.39f, vMax = 0.55f),
            shoes = OrbitalMeshes.createUnitCube(uMin = 0.72f, vMin = 0.74f, uMax = 0.85f, vMax = 0.80f),
            skin = OrbitalMeshes.createUnitCube(uMin = 0.86f, vMin = 0.14f, uMax = 0.94f, vMax = 0.22f),
            hair = OrbitalMeshes.createUnitCube(uMin = 0.43f, vMin = 0.07f, uMax = 0.52f, vMax = 0.12f),
            face = OrbitalMeshes.createFrontFaceQuad(uMin = 0.91f, vMin = 0.29f, uMax = 0.99f, vMax = 0.37f),
            textureId = playerAtlasTextureId
        )
        stewardRig = CharacterRigMeshes(
            torso = OrbitalMeshes.createUnitCube(uMin = 0.04f, vMin = 0.56f, uMax = 0.18f, vMax = 0.72f),
            legs = OrbitalMeshes.createUnitCube(uMin = 0.36f, vMin = 0.46f, uMax = 0.52f, vMax = 0.68f),
            shoes = OrbitalMeshes.createUnitCube(uMin = 0.45f, vMin = 0.06f, uMax = 0.57f, vMax = 0.16f),
            skin = OrbitalMeshes.createUnitCube(uMin = 0.92f, vMin = 0.38f, uMax = 0.99f, vMax = 0.45f),
            hair = OrbitalMeshes.createUnitCube(uMin = 0.18f, vMin = 0.31f, uMax = 0.31f, vMax = 0.39f),
            face = OrbitalMeshes.createFrontFaceQuad(uMin = 0.25f, vMin = 0.36f, uMax = 0.37f, vMax = 0.48f),
            textureId = stewardAtlasTextureId
        )
        val initSnap = engine.latestSnapshot
        renderedWorldWidth = initSnap.worldWidth
        renderedWorldHeight = initSnap.worldHeight
        floorMesh = OrbitalMeshes.createFloorPlane(renderedWorldWidth, renderedWorldHeight)
        majorGridMesh = OrbitalMeshes.createGridLines(renderedWorldWidth, renderedWorldHeight, 2f, isMajor = true)
        minorGridMesh = OrbitalMeshes.createGridLines(renderedWorldWidth, renderedWorldHeight, 2f, isMajor = false)
        octaMesh = OrbitalMeshes.createOctahedron()
        wideRingMesh = OrbitalMeshes.createRing(innerRatio = 0.875f, segments = 40)
        thinRingMesh = OrbitalMeshes.createRing(innerRatio = 0.93f, segments = 36)
        coneMesh = OrbitalMeshes.createConeMesh(segments = 8)
        lowPolyConeMesh = OrbitalMeshes.createConeMesh(segments = 4)
        leftWingMesh = OrbitalMeshes.createWingMesh(isLeft = true)
        rightWingMesh = OrbitalMeshes.createWingMesh(isLeft = false)
        webMesh = OrbitalMeshes.createSpiderWebMesh()
        shimaHelper = ShimaRendererHelper(
            cubeMesh = cubeMesh,
            octaMesh = octaMesh,
            coneMesh = coneMesh,
            lowPolyConeMesh = lowPolyConeMesh,
            leftWingMesh = leftWingMesh,
            rightWingMesh = rightWingMesh,
            webMesh = webMesh,
            thinRingMesh = thinRingMesh
        )

        lastFrameNs = System.nanoTime()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val aspect = width.toFloat() / height.coerceAtLeast(1).toFloat()
        val fov = if (aspect < 1f) 66f else 56f
        Matrix.perspectiveM(projMatrix, 0, fov, aspect, 0.5f, 160f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        val dt = ((now - lastFrameNs) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
        lastFrameNs = now
        animTime += dt

        engine.step(dt)
        val snap = engine.latestSnapshot

        if (snap.worldWidth != renderedWorldWidth || snap.worldHeight != renderedWorldHeight) {
            renderedWorldWidth = snap.worldWidth
            renderedWorldHeight = snap.worldHeight
            floorMesh = OrbitalMeshes.createFloorPlane(renderedWorldWidth, renderedWorldHeight)
            majorGridMesh = OrbitalMeshes.createGridLines(renderedWorldWidth, renderedWorldHeight, 2f, isMajor = true)
            minorGridMesh = OrbitalMeshes.createGridLines(renderedWorldWidth, renderedWorldHeight, 2f, isMajor = false)
        }

        when {
            snap.isNightMode -> GLES20.glClearColor(0.020f, 0.036f, 0.082f, 1.0f)
            snap.isTropicalBioDome -> GLES20.glClearColor(0.055f, 0.145f, 0.175f, 1.0f)
            else -> GLES20.glClearColor(0.051f, 0.098f, 0.169f, 1.0f)
        }
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(program)

        // Smooth camera follow
        val lerpAlpha = (dt * 7.5f).coerceIn(0f, 1f)
        camX += (snap.player.x - camX) * lerpAlpha
        camZ += (snap.player.z - camZ) * lerpAlpha

        val eyeX = camX
        val eyeY = 17.5f
        val eyeZ = camZ + 14.5f
        Matrix.setLookAtM(
            viewMatrix, 0,
            eyeX, eyeY, eyeZ,
            camX, 0.5f, camZ - 1.2f,
            0f, 1f, 0f
        )
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)
        GLES20.glUniform3f(uCameraPos, eyeX, eyeY, eyeZ)
        GLES20.glUniform1f(uNightFactor, if (snap.isNightMode) 1f else 0f)

        val fogR = when {
            snap.isNightMode -> 0.024f
            snap.isTropicalBioDome -> 0.24f
            else -> 0.075f
        }
        val fogG = when {
            snap.isNightMode -> 0.040f
            snap.isTropicalBioDome -> 0.36f
            else -> 0.130f
        }
        val fogB = when {
            snap.isNightMode -> 0.095f
            snap.isTropicalBioDome -> 0.44f
            else -> 0.220f
        }
        GLES20.glUniform3f(uFogColor, fogR, fogG, fogB)
        GLES20.glActiveTexture(GLES20.GL_TEXTURE5)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, eveningSkyTextureId)
        GLES20.glUniform1i(uEnvMap, 5)
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)

        // 0. Distant EveningSkyHDRI Horizon Backdrop
        val skyR = when {
            snap.isNightMode -> 0.16f
            snap.isTropicalBioDome -> 0.95f
            else -> 0.42f
        }
        val skyG = when {
            snap.isNightMode -> 0.22f
            snap.isTropicalBioDome -> 0.96f
            else -> 0.56f
        }
        val skyB = when {
            snap.isNightMode -> 0.40f
            snap.isTropicalBioDome -> 1.00f
            else -> 0.78f
        }
        GLES20.glDisable(GLES20.GL_DEPTH_TEST)
        GLES20.glDepthMask(false)
        GLES20.glUniform1f(uFogScale, 0.12f)
        drawMesh(
            skyBackdropMesh,
            tx = camX, ty = 11f, tz = camZ - 26f,
            sx = 128f, sy = 44f, sz = 1f,
            rotXDeg = -18f,
            r = skyR, g = skyG, b = skyB, a = 1f,
            er = 0f, eg = 0f, eb = 0f,
            lighting = 0f,
            textureId = eveningSkyTextureId
        )
        GLES20.glUniform1f(uFogScale, 1.0f)
        GLES20.glDepthMask(true)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)

        // 1. Floor: Damaged Earth/Stone Displacement Terrain in Bio-Domes, PBR Granite Grating in Station
        val floorR = when {
            snap.isTropicalBioDome && snap.isNightMode -> 0.44f
            snap.isTropicalBioDome -> 0.88f
            snap.isNightMode -> 0.34f
            else -> 0.62f
        }
        val floorG = when {
            snap.isTropicalBioDome && snap.isNightMode -> 0.54f
            snap.isTropicalBioDome -> 0.92f
            snap.isNightMode -> 0.42f
            else -> 0.74f
        }
        val floorB = when {
            snap.isTropicalBioDome && snap.isNightMode -> 0.62f
            snap.isTropicalBioDome -> 0.84f
            snap.isNightMode -> 0.56f
            else -> 0.88f
        }
        if (snap.isTropicalBioDome) {
            drawMesh(
                floorMesh,
                tx = snap.worldWidth * 0.5f, ty = 0f, tz = snap.worldHeight * 0.5f,
                sx = 1f, sy = 1f, sz = 1f,
                r = floorR, g = floorG, b = floorB, a = 1f,
                er = 0.01f, eg = 0.02f, eb = 0.02f,
                lighting = 1f,
                textureId = roadDiffuseTextureId,
                heightTextureId = roadDispTextureId
            )
            GLES20.glLineWidth(1.6f)
            drawMesh(
                majorGridMesh,
                tx = 0f, ty = 0.005f, tz = 0f,
                sx = 1f, sy = 1f, sz = 1f,
                r = 0.22f, g = 0.74f, b = 0.97f, a = 0.10f,
                er = 0.02f, eg = 0.08f, eb = 0.12f,
                lighting = 0f
            )
        } else {
            drawMesh(
                floorMesh,
                tx = snap.worldWidth * 0.5f, ty = 0f, tz = snap.worldHeight * 0.5f,
                sx = 1f, sy = 1f, sz = 1f,
                r = floorR, g = floorG, b = floorB, a = 1f,
                er = 0.01f, eg = 0.02f, eb = 0.03f,
                lighting = 1f,
                textureId = graniteDiffuseTextureId,
                normalTextureId = graniteNormalTextureId,
                ormTextureId = graniteOrmTextureId,
                heightTextureId = graniteHeightTextureId
            )
            GLES20.glLineWidth(1.2f)
            drawMesh(
                minorGridMesh,
                tx = 0f, ty = 0f, tz = 0f,
                sx = 1f, sy = 1f, sz = 1f,
                r = 0.118f, g = 0.227f, b = 0.373f, a = 0.16f,
                er = 0.02f, eg = 0.05f, eb = 0.08f,
                lighting = 0f
            )
            GLES20.glLineWidth(2.0f)
            drawMesh(
                majorGridMesh,
                tx = 0f, ty = 0.005f, tz = 0f,
                sx = 1f, sy = 1f, sz = 1f,
                r = 0.22f, g = 0.74f, b = 0.97f, a = 0.24f,
                er = 0.05f, eg = 0.18f, eb = 0.28f,
                lighting = 0f
            )
        }

        // 2. Extraction Zone Ring + Palette32 Stylized Signal Beacons
        val readyToExtract = snap.coresCollected >= snap.cores.size && snap.cores.isNotEmpty()
        val extPulse = 1f + 0.04f * sin(animTime * 3.5f)
        if (readyToExtract) {
            drawMesh(
                wideRingMesh,
                tx = snap.extractionZone.x, ty = 0.05f, tz = snap.extractionZone.z,
                sx = snap.extractionZone.radius * extPulse, sy = 1f, sz = snap.extractionZone.radius * extPulse,
                rotYDeg = animTime * 35f,
                r = 0.204f, g = 0.827f, b = 0.600f, a = 0.95f,
                er = 0.16f, eg = 0.65f, eb = 0.45f,
                lighting = 0f
            )
        } else {
            drawMesh(
                wideRingMesh,
                tx = snap.extractionZone.x, ty = 0.05f, tz = snap.extractionZone.z,
                sx = snap.extractionZone.radius * extPulse, sy = 1f, sz = snap.extractionZone.radius * extPulse,
                rotYDeg = animTime * 20f,
                r = 0.220f, g = 0.741f, b = 0.973f, a = 0.92f,
                er = 0.12f, eg = 0.48f, eb = 0.70f,
                lighting = 0f
            )
        }
        // Stylized Palette32 corner signal lanterns around Extraction Zone
        val beaconOffset = snap.extractionZone.radius * 0.78f
        for (sign in floatArrayOf(-1f, 1f)) {
            val bx = snap.extractionZone.x - beaconOffset * 0.85f
            val bz = snap.extractionZone.z + sign * beaconOffset
            drawShadowBlob(bx, bz, 1.15f, 1.15f, 0.48f)
            drawMesh(
                paletteMeshes.lanternSlate,
                tx = bx, ty = 0.22f, tz = bz,
                sx = 0.46f, sy = 0.44f, sz = 0.46f,
                r = 1f, g = 1f, b = 1f, a = 1f,
                er = 0.02f, eg = 0.02f, eb = 0.02f,
                lighting = 1f, textureId = palette32ToneTextureId
            )
            drawMesh(
                paletteMeshes.lanternWood,
                tx = bx, ty = 0.78f, tz = bz,
                sx = 0.22f, sy = 0.72f, sz = 0.22f,
                r = 1f, g = 1f, b = 1f, a = 1f,
                er = 0.02f, eg = 0.02f, eb = 0.02f,
                lighting = 1f, textureId = palette32ToneTextureId
            )
            drawMesh(
                if (readyToExtract) paletteMeshes.doorOpenLamp else paletteMeshes.doorClosedLamp,
                tx = bx, ty = 1.24f, tz = bz,
                sx = 0.36f, sy = 0.28f, sz = 0.36f,
                r = 1f, g = 1f, b = 1f, a = 1f,
                er = if (readyToExtract) 0.15f else 0.35f,
                eg = if (readyToExtract) 0.65f else 0.24f,
                eb = if (readyToExtract) 0.45f else 0.04f,
                lighting = 0.35f, textureId = palette32ToneTextureId
            )
            drawMesh(
                paletteMeshes.lanternRoof,
                tx = bx, ty = 1.46f, tz = bz,
                sx = 0.56f, sy = 0.16f, sz = 0.56f,
                r = 1f, g = 1f, b = 1f, a = 1f,
                er = 0.04f, eg = 0.02f, eb = 0.02f,
                lighting = 1f, textureId = palette32ToneTextureId
            )
        }

        // 3. Station Walls (#264163) with clean architectural caps
        for (w in snap.walls) {
            drawMesh(
                cubeMesh,
                tx = w.x, ty = 1.3f, tz = w.z,
                sx = w.w, sy = 2.6f, sz = w.d,
                r = 0.149f, g = 0.255f, b = 0.388f, a = 1f,
                er = 0.02f, eg = 0.04f, eb = 0.08f,
                lighting = 1f
            )
            drawMesh(
                cubeMesh,
                tx = w.x, ty = 2.64f, tz = w.z,
                sx = w.w, sy = 0.08f, sz = w.d,
                r = 0.22f, g = 0.48f, b = 0.72f, a = 1f,
                er = 0.05f, eg = 0.14f, eb = 0.25f,
                lighting = 0.5f
            )
        }

        // 4. Doors (Closed = Amber + Signal Amber Lamp; Open = Emerald + Signal Green Lamp)
        for (door in snap.doors) {
            if (door.isOpen) {
                drawMesh(
                    cubeMesh,
                    tx = door.x, ty = 0.12f, tz = door.z,
                    sx = door.w, sy = 0.24f, sz = door.d,
                    r = 0.204f, g = 0.827f, b = 0.600f, a = 0.45f,
                    er = 0.10f, eg = 0.45f, eb = 0.30f,
                    lighting = 0.5f
                )
                drawMesh(
                    paletteMeshes.doorOpenLamp,
                    tx = door.x, ty = 0.30f, tz = door.z,
                    sx = 0.45f, sy = 0.22f, sz = 0.45f,
                    r = 1f, g = 1f, b = 1f, a = 1f,
                    er = 0.12f, eg = 0.55f, eb = 0.42f,
                    lighting = 0.3f, textureId = palette32ToneTextureId
                )
            } else {
                drawMesh(
                    cubeMesh,
                    tx = door.x, ty = 1.2f, tz = door.z,
                    sx = door.w, sy = 2.4f, sz = door.d,
                    r = 0.984f, g = 0.749f, b = 0.141f, a = 0.95f,
                    er = 0.45f, eg = 0.22f, eb = 0.03f,
                    lighting = 1f
                )
                drawMesh(
                    paletteMeshes.doorClosedLamp,
                    tx = door.x, ty = 2.52f, tz = door.z,
                    sx = 0.52f, sy = 0.28f, sz = 0.52f,
                    r = 1f, g = 1f, b = 1f, a = 1f,
                    er = 0.48f, eg = 0.28f, eb = 0.02f,
                    lighting = 0.3f, textureId = palette32ToneTextureId
                )
            }
        }

        // 5. Energy Cores (Spinning glowing Cyan Octahedra + floor ring + contact shadow)
        for ((idx, core) in snap.cores.withIndex()) {
            if (core.collected) continue
            val bobWave = sin(animTime * 3f + idx * 1.5f)
            val bob = 1.15f + 0.22f * bobWave
            val spin = animTime * 75f + idx * 45f
            drawShadowBlob(core.x, core.z, 1.35f - bobWave * 0.15f, 1.35f - bobWave * 0.15f, 0.46f)
            drawMesh(
                thinRingMesh,
                tx = core.x, ty = 0.06f, tz = core.z,
                sx = 1.55f, sy = 1f, sz = 1.55f,
                rotYDeg = -spin * 0.5f,
                r = 0.220f, g = 0.741f, b = 0.973f, a = 0.75f,
                er = 0.15f, eg = 0.55f, eb = 0.80f,
                lighting = 0f
            )
            drawMesh(
                octaMesh,
                tx = core.x, ty = bob, tz = core.z,
                sx = 0.85f, sy = 1.1f, sz = 0.85f,
                rotYDeg = spin,
                r = 0.220f, g = 0.82f, b = 1.0f, a = 1f,
                er = 0.22f, eg = 0.68f, eb = 0.92f,
                lighting = 1f
            )
        }

        // 6. Turrets (Palette32 3-tone Kon Dark / Slate armor + Signal Red/Green lens + contact shadow)
        for (turret in snap.turrets) {
            drawShadowBlob(turret.x, turret.z, 1.75f, 1.75f, 0.55f)
            if (turret.active) {
                drawMesh(
                    thinRingMesh,
                    tx = turret.x, ty = 0.04f, tz = turret.z,
                    sx = turret.range, sy = 1f, sz = turret.range,
                    r = 0.984f, g = 0.443f, b = 0.522f, a = 0.24f,
                    er = 0.40f, eg = 0.12f, eb = 0.18f,
                    lighting = 0f
                )
            }
            drawMesh(
                paletteMeshes.turretBase,
                tx = turret.x, ty = 0.55f, tz = turret.z,
                sx = 1.12f, sy = 1.1f, sz = 1.12f,
                r = 1f, g = 1f, b = 1f, a = 1f,
                er = 0.03f, eg = 0.04f, eb = 0.06f,
                lighting = 1f, textureId = palette32ToneTextureId
            )
            val aimDeg = (turret.aimAngle * 180f / PI.toFloat())
            drawMesh(
                paletteMeshes.turretArmor,
                tx = turret.x, ty = 1.35f, tz = turret.z,
                sx = 0.74f, sy = 0.55f, sz = 1.02f,
                rotYDeg = aimDeg,
                r = 1f, g = 1f, b = 1f, a = 1f,
                er = 0.04f, eg = 0.05f, eb = 0.06f,
                lighting = 1f, textureId = palette32ToneTextureId
            )
            // Emissive Signal Red / Green turret optics lens
            drawMesh(
                if (turret.active) paletteMeshes.turretActiveLens else paletteMeshes.turretSafeLens,
                tx = turret.x + sin(turret.aimAngle) * 0.48f,
                ty = 1.36f,
                tz = turret.z + cos(turret.aimAngle) * 0.48f,
                sx = 0.34f, sy = 0.26f, sz = 0.26f,
                rotYDeg = aimDeg,
                r = 1f, g = 1f, b = 1f, a = 1f,
                er = if (turret.active) 0.72f else 0.15f,
                eg = if (turret.active) 0.10f else 0.58f,
                eb = if (turret.active) 0.08f else 0.45f,
                lighting = 0.25f, textureId = palette32ToneTextureId
            )
        }

        // 7. Patrol Drones (Palette32 Indigo + Gold + Signal Red eye + hover contact shadow)
        for ((idx, drone) in snap.drones.withIndex()) {
            val hoverWave = if (drone.active) sin(animTime * 4f + idx) else 0f
            val hoverY = if (drone.active) 1.05f + 0.15f * hoverWave else 0.35f
            val droneRot = animTime * (if (drone.active) 60f else 10f)
            val shadowSize = if (drone.active) 1.35f - hoverWave * 0.12f else 1.15f
            drawShadowBlob(drone.x, drone.z, shadowSize, shadowSize, if (drone.active) 0.52f else 0.36f)
            drawMesh(
                paletteMeshes.droneChassis,
                tx = drone.x, ty = hoverY, tz = drone.z,
                sx = 0.92f, sy = 0.58f, sz = 0.92f,
                rotYDeg = droneRot,
                r = 1f, g = 1f, b = 1f, a = if (drone.active) 1f else 0.65f,
                er = if (drone.active) 0.08f else 0.02f,
                eg = if (drone.active) 0.10f else 0.03f,
                eb = if (drone.active) 0.16f else 0.06f,
                lighting = 1f, textureId = palette32ToneTextureId
            )
            drawMesh(
                paletteMeshes.droneTrim,
                tx = drone.x, ty = hoverY + 0.32f, tz = drone.z,
                sx = 0.58f, sy = 0.14f, sz = 0.58f,
                rotYDeg = droneRot,
                r = 1f, g = 1f, b = 1f, a = if (drone.active) 1f else 0.65f,
                er = 0.12f, eg = 0.09f, eb = 0.03f,
                lighting = 1f, textureId = palette32ToneTextureId
            )
            drawMesh(
                if (drone.active) paletteMeshes.droneEye else paletteMeshes.turretSafeLens,
                tx = drone.x, ty = hoverY + 0.04f, tz = drone.z,
                sx = 1.00f, sy = 0.22f, sz = 0.34f,
                rotYDeg = droneRot,
                r = 1f, g = 1f, b = 1f, a = if (drone.active) 1f else 0.65f,
                er = if (drone.active) 0.68f else 0.12f,
                eg = if (drone.active) 0.08f else 0.45f,
                eb = if (drone.active) 0.06f else 0.35f,
                lighting = 0.3f, textureId = palette32ToneTextureId
            )
        }

        // 8. Allied Squadmates: Ally 0 = NPC Face (Beard), Ally 1 = Other Articulated Character
        for ((idx, ally) in snap.allies.withIndex()) {
            val cheering = ally.cheerTimer > 0f
            drawShadowBlob(ally.x, ally.z, 1.32f, 1.32f, 0.50f)
            drawMesh(
                thinRingMesh,
                tx = ally.x, ty = 0.05f, tz = ally.z,
                sx = if (cheering) 1.25f else 0.85f,
                sy = 1f,
                sz = if (cheering) 1.25f else 0.85f,
                r = 0.204f, g = 0.827f, b = 0.600f, a = if (cheering) 0.9f else 0.55f,
                er = 0.12f, eg = 0.55f, eb = 0.38f,
                lighting = 0f
            )
            if (idx == 0) {
                val bob = 0.72f + 0.10f * sin(animTime * 3.5f + idx * 2f)
                val aRotDeg = ally.rotY * 180f / PI.toFloat()
                drawMesh(
                    cubeMesh,
                    tx = ally.x, ty = bob, tz = ally.z,
                    sx = 0.78f, sy = 0.86f, sz = 0.72f,
                    rotYDeg = aRotDeg,
                    r = 0.204f, g = 0.827f, b = 0.600f, a = 1f,
                    er = if (cheering) 0.25f else 0.08f,
                    eg = if (cheering) 0.65f else 0.28f,
                    eb = if (cheering) 0.45f else 0.20f,
                    lighting = 1f
                )
                val headY = bob + 0.72f
                drawMesh(
                    cubeMesh,
                    tx = ally.x, ty = headY, tz = ally.z,
                    sx = 0.62f, sy = 0.60f, sz = 0.62f,
                    rotYDeg = aRotDeg,
                    r = 0.82f, g = 0.75f, b = 0.68f, a = 1f,
                    er = 0.10f, eg = 0.12f, eb = 0.14f,
                    lighting = 1f
                )
                drawMesh(
                    faceQuadMesh,
                    tx = ally.x + sin(ally.rotY) * 0.32f,
                    ty = headY - 0.03f,
                    tz = ally.z + cos(ally.rotY) * 0.32f,
                    sx = 0.56f, sy = 0.54f, sz = 1f,
                    rotYDeg = aRotDeg,
                    r = 1f, g = 1f, b = 1f, a = 1f,
                    er = 0.15f, eg = 0.15f, eb = 0.15f,
                    lighting = 0.3f,
                    textureId = npcFaceTextureId
                )
            } else {
                val companionRig = if (snap.characterSkin == CharacterSkin.EXPLORER) stewardRig else explorerRig
                drawArticulatedCharacter(
                    rig = companionRig,
                    x = ally.x,
                    z = ally.z,
                    rotY = ally.rotY,
                    moveSpeed = ally.moveSpeed,
                    scale = 0.92f,
                    phaseOffset = 1.6f
                )
            }
        }

        // 9. Articulated Player Character (Selectable Explorer or Security Steward)
        drawShadowBlob(snap.player.x, snap.player.z, 1.50f, 1.50f, 0.60f)
        drawMesh(
            thinRingMesh,
            tx = snap.player.x, ty = 0.06f, tz = snap.player.z,
            sx = 1.05f, sy = 1f, sz = 1.05f,
            r = 0.220f, g = 0.741f, b = 0.973f, a = 0.85f,
            er = 0.15f, eg = 0.52f, eb = 0.75f,
            lighting = 0f
        )
        val playerRig = if (snap.characterSkin == CharacterSkin.STEWARD) stewardRig else explorerRig
        val recoil = if (snap.player.lastShotTime >= 0f) {
            (1f - (snap.elapsedTime - snap.player.lastShotTime) / 0.18f).coerceIn(0f, 1f)
        } else {
            0f
        }
        drawArticulatedCharacter(
            rig = playerRig,
            x = snap.player.x,
            z = snap.player.z,
            rotY = snap.player.rotY,
            moveSpeed = snap.player.moveSpeed,
            scale = 1.0f,
            phaseOffset = 0f,
            showSksRifle = true,
            recoil = recoil
        )

        if (readyToExtract) {
            val toExtAngle = atan2(snap.extractionZone.x - snap.player.x, snap.extractionZone.z - snap.player.z)
            val indX = snap.player.x + sin(toExtAngle) * 1.9f
            val indZ = snap.player.z + cos(toExtAngle) * 1.9f
            drawMesh(
                octaMesh,
                tx = indX, ty = 0.75f, tz = indZ,
                sx = 0.45f, sy = 0.35f, sz = 0.75f,
                rotYDeg = toExtAngle * 180f / PI.toFloat(),
                r = 0.204f, g = 0.827f, b = 0.600f, a = 0.95f,
                er = 0.20f, eg = 0.80f, eb = 0.55f,
                lighting = 0.4f
            )
        }

        // 10. AO-Textured 3D Projectiles (T_Bullet_AO) & Pulse Bursts
        for (bolt in snap.lasers) {
            val rad = atan2(bolt.vx, bolt.vz)
            val angle = rad * 180f / PI.toFloat()
            val dirX = sin(rad)
            val dirZ = cos(rad)
            if (bolt.isFriendly) {
                // Casing body
                drawMesh(
                    bulletBodyMesh,
                    tx = bolt.x, ty = 0.95f, tz = bolt.z,
                    sx = 0.24f, sy = 0.24f, sz = 0.68f,
                    rotYDeg = angle,
                    r = 0.35f, g = 0.98f, b = 0.82f, a = 1f,
                    er = 0.14f, eg = 0.55f, eb = 0.38f,
                    lighting = 1f,
                    textureId = bulletAoTextureId
                )
                // Ogive bullet nose cone pointing forward
                drawMesh(
                    bulletTipMesh,
                    tx = bolt.x + dirX * 0.34f, ty = 0.95f, tz = bolt.z + dirZ * 0.34f,
                    sx = 0.25f, sy = 0.42f, sz = 0.25f,
                    rotYDeg = angle, rotXDeg = 90f,
                    r = 0.85f, g = 1.0f, b = 0.94f, a = 1f,
                    er = 0.20f, eg = 0.72f, eb = 0.52f,
                    lighting = 1f,
                    textureId = bulletAoTextureId
                )
                // Swirling turbine primer tail cap
                drawMesh(
                    bulletPrimerMesh,
                    tx = bolt.x - dirX * 0.35f, ty = 0.95f, tz = bolt.z - dirZ * 0.35f,
                    sx = 0.24f, sy = 0.24f, sz = 1f,
                    rotYDeg = angle + 180f, rotZDeg = animTime * 720f,
                    r = 0.35f, g = 1.0f, b = 0.85f, a = 1f,
                    er = 0.25f, eg = 0.85f, eb = 0.60f,
                    lighting = 0.3f,
                    textureId = bulletAoTextureId
                )
            } else {
                // Hostile turret / drone round with Coral-Amber AO metallic shading
                drawMesh(
                    bulletBodyMesh,
                    tx = bolt.x, ty = 0.95f, tz = bolt.z,
                    sx = 0.26f, sy = 0.26f, sz = 0.58f,
                    rotYDeg = angle,
                    r = 1.0f, g = 0.48f, b = 0.56f, a = 1f,
                    er = 0.55f, eg = 0.16f, eb = 0.22f,
                    lighting = 1f,
                    textureId = bulletAoTextureId
                )
                drawMesh(
                    bulletTipMesh,
                    tx = bolt.x + dirX * 0.29f, ty = 0.95f, tz = bolt.z + dirZ * 0.29f,
                    sx = 0.26f, sy = 0.38f, sz = 0.26f,
                    rotYDeg = angle, rotXDeg = 90f,
                    r = 1.0f, g = 0.78f, b = 0.45f, a = 1f,
                    er = 0.65f, eg = 0.25f, eb = 0.14f,
                    lighting = 1f,
                    textureId = bulletAoTextureId
                )
            }
        }

        for (burst in snap.bursts) {
            val t = (burst.age / burst.maxAge).coerceIn(0f, 1f)
            val radius = 0.6f + t * 2.4f
            val alpha = 1f - t
            val (br, bg, bb) = when (burst.colorType) {
                0 -> Triple(0.22f, 0.74f, 0.97f)
                1 -> Triple(0.20f, 0.83f, 0.60f)
                else -> Triple(0.98f, 0.44f, 0.52f)
            }
            drawMesh(
                thinRingMesh,
                tx = burst.x, ty = 0.25f, tz = burst.z,
                sx = radius, sy = 1f, sz = radius,
                r = br, g = bg, b = bb, a = alpha,
                er = br * 0.8f, eg = bg * 0.8f, eb = bb * 0.8f,
                lighting = 0f
            )
        }

        // 11. Shima Nature Props & 21 Animated Insects
        val shimaDrawer = ShimaMeshDrawer { mesh, tx, ty, tz, sx, sy, sz, rotYDeg, rotXDeg, rotZDeg, r, g, b, a, er, eg, eb, lighting ->
            drawMesh(
                mesh = mesh,
                tx = tx, ty = ty, tz = tz,
                sx = sx, sy = sy, sz = sz,
                rotYDeg = rotYDeg, rotXDeg = rotXDeg, rotZDeg = rotZDeg,
                r = r, g = g, b = b, a = a,
                er = er, eg = eg, eb = eb,
                lighting = lighting
            )
        }
        for (prop in snap.natureProps) {
            if (prop.type != NaturePropType.BIOME_TILE_GRASS && prop.type != NaturePropType.SPIDER_WEB) {
                val blobSize = when (prop.type) {
                    NaturePropType.PALM_COCONUT_A, NaturePropType.PALM_COCONUT_B,
                    NaturePropType.TREE_DOME_A, NaturePropType.BIOME_OAK_A,
                    NaturePropType.BIOME_PINE_A, NaturePropType.BIOME_SNOWY_PINE_A,
                    NaturePropType.BIOME_PALM_A -> 3.0f * prop.scale
                    NaturePropType.BIOME_ROCK_B, NaturePropType.BUSH_BOUGAINVILLEA,
                    NaturePropType.BUSH_HIBISCUS_RED, NaturePropType.BIOME_BUSH_A -> 2.1f * prop.scale
                    else -> 1.35f * prop.scale
                }
                drawShadowBlob(prop.x, prop.z, blobSize, blobSize, 0.42f)
            }
            shimaHelper.drawNatureProp(prop, animTime, snap.isNightMode, eyeX, eyeZ, shimaDrawer)
        }
        for (insect in snap.insects) {
            shimaHelper.drawInsect(insect, animTime, snap.isNightMode, shimaDrawer)
        }
    }

    private fun drawShadowBlob(
        x: Float,
        z: Float,
        sx: Float,
        sz: Float,
        alpha: Float
    ) {
        if (shadowBlobTextureId == 0) return
        GLES20.glDepthMask(false)
        drawMesh(
            mesh = shadowQuadMesh,
            tx = x, ty = 0.036f, tz = z,
            sx = sx, sy = 1f, sz = sz,
            r = 0.03f, g = 0.05f, b = 0.09f, a = alpha,
            er = 0f, eg = 0f, eb = 0f,
            lighting = 0f,
            textureId = shadowBlobTextureId
        )
        GLES20.glDepthMask(true)
    }

    private fun drawArticulatedCharacter(
        rig: CharacterRigMeshes,
        x: Float,
        z: Float,
        rotY: Float,
        moveSpeed: Float,
        scale: Float,
        phaseOffset: Float,
        showSksRifle: Boolean = false,
        recoil: Float = 0f
    ) {
        val rotDeg = rotY * 180f / PI.toFloat()
        val fwdX = sin(rotY)
        val fwdZ = cos(rotY)
        val rightX = cos(rotY)
        val rightZ = -sin(rotY)
        val walkSwing = sin(animTime * 11f + phaseOffset) * 28f * moveSpeed
        val walkBounce = abs(sin(animTime * 11f + phaseOffset)) * 0.08f * moveSpeed * scale

        val legOffset = 0.17f * scale
        val legHeight = 0.60f * scale
        val legSwingZ = sin(walkSwing * PI.toFloat() / 180f) * 0.18f * scale

        // Left & Right Legs + Shoes
        drawMesh(
            rig.legs,
            tx = x - rightX * legOffset + fwdX * legSwingZ,
            ty = 0.36f * scale + walkBounce * 0.5f,
            tz = z - rightZ * legOffset + fwdZ * legSwingZ,
            sx = 0.26f * scale, sy = legHeight, sz = 0.28f * scale,
            rotYDeg = rotDeg, rotXDeg = walkSwing,
            r = 1f, g = 1f, b = 1f, a = 1f,
            er = 0.05f, eg = 0.08f, eb = 0.14f,
            lighting = 1f, textureId = rig.textureId
        )
        drawMesh(
            rig.shoes,
            tx = x - rightX * legOffset + fwdX * (legSwingZ + 0.05f * scale),
            ty = 0.10f * scale + walkBounce * 0.5f,
            tz = z - rightZ * legOffset + fwdZ * (legSwingZ + 0.05f * scale),
            sx = 0.27f * scale, sy = 0.18f * scale, sz = 0.36f * scale,
            rotYDeg = rotDeg,
            r = 1f, g = 1f, b = 1f, a = 1f,
            er = 0.08f, eg = 0.09f, eb = 0.10f,
            lighting = 1f, textureId = rig.textureId
        )

        drawMesh(
            rig.legs,
            tx = x + rightX * legOffset - fwdX * legSwingZ,
            ty = 0.36f * scale + walkBounce * 0.5f,
            tz = z + rightZ * legOffset - fwdZ * legSwingZ,
            sx = 0.26f * scale, sy = legHeight, sz = 0.28f * scale,
            rotYDeg = rotDeg, rotXDeg = -walkSwing,
            r = 1f, g = 1f, b = 1f, a = 1f,
            er = 0.05f, eg = 0.08f, eb = 0.14f,
            lighting = 1f, textureId = rig.textureId
        )
        drawMesh(
            rig.shoes,
            tx = x + rightX * legOffset + fwdX * (-legSwingZ + 0.05f * scale),
            ty = 0.10f * scale + walkBounce * 0.5f,
            tz = z + rightZ * legOffset + fwdZ * (-legSwingZ + 0.05f * scale),
            sx = 0.27f * scale, sy = 0.18f * scale, sz = 0.36f * scale,
            rotYDeg = rotDeg,
            r = 1f, g = 1f, b = 1f, a = 1f,
            er = 0.08f, eg = 0.09f, eb = 0.10f,
            lighting = 1f, textureId = rig.textureId
        )

        // Torso
        val torsoY = 1.02f * scale + walkBounce
        drawMesh(
            rig.torso,
            tx = x, ty = torsoY, tz = z,
            sx = 0.64f * scale, sy = 0.74f * scale, sz = 0.38f * scale,
            rotYDeg = rotDeg,
            r = 1f, g = 1f, b = 1f, a = 1f,
            er = 0.06f, eg = 0.08f, eb = 0.12f,
            lighting = 1f, textureId = rig.textureId
        )

        // Arms
        val armOffset = 0.44f * scale
        val leftArmPitch = if (showSksRifle) -46f else -walkSwing * 0.85f
        val rightArmPitch = if (showSksRifle) -62f - recoil * 12f else walkSwing * 0.85f
        val leftArmFwd = if (showSksRifle) 0.12f * scale else -legSwingZ * 0.8f
        val rightArmFwd = if (showSksRifle) (0.18f - recoil * 0.06f) * scale else legSwingZ * 0.8f
        drawMesh(
            rig.torso,
            tx = x - rightX * armOffset + fwdX * leftArmFwd,
            ty = torsoY + 0.02f * scale,
            tz = z - rightZ * armOffset + fwdZ * leftArmFwd,
            sx = 0.22f * scale, sy = 0.64f * scale, sz = 0.24f * scale,
            rotYDeg = rotDeg, rotXDeg = leftArmPitch,
            r = 1f, g = 1f, b = 1f, a = 1f,
            er = 0.05f, eg = 0.07f, eb = 0.11f,
            lighting = 1f, textureId = rig.textureId
        )
        drawMesh(
            rig.torso,
            tx = x + rightX * armOffset + fwdX * rightArmFwd,
            ty = torsoY + 0.02f * scale,
            tz = z + rightZ * armOffset + fwdZ * rightArmFwd,
            sx = 0.22f * scale, sy = 0.64f * scale, sz = 0.24f * scale,
            rotYDeg = rotDeg, rotXDeg = rightArmPitch,
            r = 1f, g = 1f, b = 1f, a = 1f,
            er = 0.05f, eg = 0.07f, eb = 0.11f,
            lighting = 1f, textureId = rig.textureId
        )

        if (showSksRifle) {
            drawSksRifle(
                x = x,
                torsoY = torsoY,
                z = z,
                rotY = rotY,
                rotDeg = rotDeg,
                fwdX = fwdX,
                fwdZ = fwdZ,
                rightX = rightX,
                rightZ = rightZ,
                scale = scale,
                recoil = recoil
            )
        }

        // Head + Hair + Face
        val headY = torsoY + 0.64f * scale
        drawMesh(
            rig.skin,
            tx = x, ty = headY, tz = z,
            sx = 0.50f * scale, sy = 0.50f * scale, sz = 0.50f * scale,
            rotYDeg = rotDeg,
            r = 1f, g = 1f, b = 1f, a = 1f,
            er = 0.10f, eg = 0.08f, eb = 0.08f,
            lighting = 1f, textureId = rig.textureId
        )
        drawMesh(
            rig.hair,
            tx = x, ty = headY + 0.22f * scale, tz = z,
            sx = 0.54f * scale, sy = 0.18f * scale, sz = 0.54f * scale,
            rotYDeg = rotDeg,
            r = 1f, g = 1f, b = 1f, a = 1f,
            er = 0.03f, eg = 0.03f, eb = 0.05f,
            lighting = 1f, textureId = rig.textureId
        )
        drawMesh(
            rig.face,
            tx = x + fwdX * (0.26f * scale),
            ty = headY - 0.02f * scale,
            tz = z + fwdZ * (0.26f * scale),
            sx = 0.44f * scale, sy = 0.44f * scale, sz = 1f,
            rotYDeg = rotDeg,
            r = 1f, g = 1f, b = 1f, a = 1f,
            er = 0.15f, eg = 0.14f, eb = 0.14f,
            lighting = 0.4f, textureId = rig.textureId
        )
    }

    private fun drawSksRifle(
        x: Float,
        torsoY: Float,
        z: Float,
        rotY: Float,
        rotDeg: Float,
        fwdX: Float,
        fwdZ: Float,
        rightX: Float,
        rightZ: Float,
        scale: Float,
        recoil: Float
    ) {
        val baseRight = 0.34f * scale
        val baseUp = torsoY + 0.06f * scale
        val baseFwd = (0.34f - recoil * 0.13f) * scale
        val kickPitch = -recoil * 6f
        val kickRad = (-kickPitch) * PI.toFloat() / 180f

        fun drawPart(
            mesh: MeshData,
            lx: Float,
            ly: Float,
            lf: Float,
            sx: Float,
            sy: Float,
            sz: Float,
            extraRotX: Float = 0f
        ) {
            val wx = x + rightX * (baseRight + lx * scale) + fwdX * (baseFwd + lf * scale)
            val wy = baseUp + (ly + lf * sin(kickRad)) * scale
            val wz = z + rightZ * (baseRight + lx * scale) + fwdZ * (baseFwd + lf * scale)
            drawMesh(
                mesh = mesh,
                tx = wx, ty = wy, tz = wz,
                sx = sx * scale, sy = sy * scale, sz = sz * scale,
                rotYDeg = rotDeg, rotXDeg = kickPitch + extraRotX,
                r = 1f, g = 1f, b = 1f, a = 1f,
                er = 0.08f, eg = 0.08f, eb = 0.08f,
                lighting = 1f,
                textureId = sksAlbedoTextureId,
                aoTextureId = sksAoTextureId
            )
        }

        // Weathered walnut buttstock ("T4870")
        drawPart(sksRifleMeshes.stockWood, lx = 0f, ly = -0.04f, lf = -0.34f, sx = 0.10f, sy = 0.16f, sz = 0.38f)
        // Grip / stock neck wood
        drawPart(sksRifleMeshes.gripWood, lx = 0f, ly = -0.10f, lf = -0.14f, sx = 0.08f, sy = 0.15f, sz = 0.10f, extraRotX = 18f)
        // Wooden forend / handguard
        drawPart(sksRifleMeshes.forendWood, lx = 0f, ly = -0.01f, lf = 0.22f, sx = 0.095f, sy = 0.11f, sz = 0.64f)
        // Blued steel receiver ("E 45761И")
        drawPart(sksRifleMeshes.receiverSteel, lx = 0f, ly = 0.065f, lf = 0.05f, sx = 0.09f, sy = 0.10f, sz = 0.38f)
        // Tactical RIS Picatinny rail ("RIS 0801 MV")
        drawPart(sksRifleMeshes.risRail, lx = 0f, ly = 0.125f, lf = 0.10f, sx = 0.075f, sy = 0.036f, sz = 0.32f)
        // 10-round internal box magazine
        drawPart(sksRifleMeshes.magazineSteel, lx = 0f, ly = -0.10f, lf = 0.08f, sx = 0.075f, sy = 0.14f, sz = 0.16f)
        // Gunmetal barrel
        drawPart(sksRifleMeshes.barrelSteel, lx = 0f, ly = 0.06f, lf = 0.68f, sx = 0.052f, sy = 0.052f, sz = 0.56f)
        // Muzzle brake / bayonet tip
        drawPart(sksRifleMeshes.muzzleTip, lx = 0f, ly = 0.06f, lf = 0.96f, sx = 0.07f, sy = 0.14f, sz = 0.07f, extraRotX = 90f)

        // Muzzle flash burst on shot
        if (recoil > 0.62f) {
            val flashAlpha = ((recoil - 0.62f) / 0.38f).coerceIn(0f, 1f)
            val mx = x + rightX * baseRight + fwdX * (baseFwd + 1.08f * scale)
            val my = baseUp + 0.06f * scale
            val mz = z + rightZ * baseRight + fwdZ * (baseFwd + 1.08f * scale)
            drawMesh(
                mesh = octaMesh,
                tx = mx, ty = my, tz = mz,
                sx = 0.22f * scale, sy = 0.22f * scale, sz = 0.36f * scale,
                rotYDeg = rotDeg,
                r = 0.35f, g = 1.0f, b = 0.80f, a = flashAlpha,
                er = 0.45f, eg = 0.98f, eb = 0.65f,
                lighting = 0f
            )
        }
    }

    private fun drawMesh(
        mesh: MeshData,
        tx: Float,
        ty: Float,
        tz: Float,
        sx: Float,
        sy: Float,
        sz: Float,
        rotYDeg: Float = 0f,
        rotXDeg: Float = 0f,
        rotZDeg: Float = 0f,
        r: Float,
        g: Float,
        b: Float,
        a: Float,
        er: Float,
        eg: Float,
        eb: Float,
        lighting: Float,
        textureId: Int = 0,
        aoTextureId: Int = 0,
        normalTextureId: Int = 0,
        ormTextureId: Int = 0,
        heightTextureId: Int = 0
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, tx, ty, tz)
        if (rotYDeg != 0f) {
            Matrix.rotateM(modelMatrix, 0, rotYDeg, 0f, 1f, 0f)
        }
        if (rotXDeg != 0f) {
            Matrix.rotateM(modelMatrix, 0, rotXDeg, 1f, 0f, 0f)
        }
        if (rotZDeg != 0f) {
            Matrix.rotateM(modelMatrix, 0, rotZDeg, 0f, 0f, 1f)
        }
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)

        GLES20.glUniformMatrix4fv(uMvpMatrix, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(uModelMatrix, 1, false, modelMatrix, 0)
        GLES20.glUniform4f(uColor, r, g, b, a)
        GLES20.glUniform3f(uEmissive, er, eg, eb)
        GLES20.glUniform1f(uUseLighting, lighting)

        if (textureId != 0) {
            GLES20.glUniform1f(uUseTexture, 1f)
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
            GLES20.glUniform1i(uTexture, 0)
        } else {
            GLES20.glUniform1f(uUseTexture, 0f)
        }

        if (aoTextureId != 0) {
            GLES20.glUniform1f(uUseAo, 1f)
            GLES20.glActiveTexture(GLES20.GL_TEXTURE1)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, aoTextureId)
            GLES20.glUniform1i(uAoTexture, 1)
        } else {
            GLES20.glUniform1f(uUseAo, 0f)
        }

        if (normalTextureId != 0 && ormTextureId != 0 && heightTextureId != 0) {
            GLES20.glUniform1f(uUsePbrFloor, 1f)
            GLES20.glUniform1f(uUseDispFloor, 0f)
            GLES20.glActiveTexture(GLES20.GL_TEXTURE2)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, normalTextureId)
            GLES20.glUniform1i(uNormalMap, 2)
            GLES20.glActiveTexture(GLES20.GL_TEXTURE3)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, ormTextureId)
            GLES20.glUniform1i(uOrmMap, 3)
            GLES20.glActiveTexture(GLES20.GL_TEXTURE4)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, heightTextureId)
            GLES20.glUniform1i(uHeightMap, 4)
        } else if (heightTextureId != 0) {
            GLES20.glUniform1f(uUsePbrFloor, 0f)
            GLES20.glUniform1f(uUseDispFloor, 1f)
            GLES20.glActiveTexture(GLES20.GL_TEXTURE4)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, heightTextureId)
            GLES20.glUniform1i(uHeightMap, 4)
        } else {
            GLES20.glUniform1f(uUsePbrFloor, 0f)
            GLES20.glUniform1f(uUseDispFloor, 0f)
        }
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)

        GLES20.glEnableVertexAttribArray(aPosition)
        GLES20.glVertexAttribPointer(aPosition, 3, GLES20.GL_FLOAT, false, 0, mesh.vertexBuffer)

        GLES20.glEnableVertexAttribArray(aNormal)
        GLES20.glVertexAttribPointer(aNormal, 3, GLES20.GL_FLOAT, false, 0, mesh.normalBuffer)

        GLES20.glEnableVertexAttribArray(aTexCoord)
        GLES20.glVertexAttribPointer(aTexCoord, 2, GLES20.GL_FLOAT, false, 0, mesh.uvBuffer)

        GLES20.glDrawArrays(mesh.drawMode, 0, mesh.vertexCount)

        GLES20.glDisableVertexAttribArray(aPosition)
        GLES20.glDisableVertexAttribArray(aNormal)
        GLES20.glDisableVertexAttribArray(aTexCoord)
    }

    private fun loadTexture(resId: Int, repeat: Boolean = false): Int {
        val textures = IntArray(1)
        GLES20.glGenTextures(1, textures, 0)
        val id = textures[0]
        if (id != 0) {
            val opts = BitmapFactory.Options().apply { inScaled = false }
            val bitmap = BitmapFactory.decodeResource(context.resources, resId, opts)
            if (bitmap != null) {
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, id)
                val wrap = if (repeat) GLES20.GL_REPEAT else GLES20.GL_CLAMP_TO_EDGE
                val minFilter = if (repeat) GLES20.GL_LINEAR_MIPMAP_LINEAR else GLES20.GL_LINEAR
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, minFilter)
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, wrap)
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, wrap)
                GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0)
                if (repeat) {
                    GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D)
                }
                bitmap.recycle()
            }
        }
        return id
    }

    private fun createProgram(vertexSrc: String, fragmentSrc: String): Int {
        val vs = compileShader(GLES20.GL_VERTEX_SHADER, vertexSrc)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentSrc)
        return GLES20.glCreateProgram().also { prog ->
            GLES20.glAttachShader(prog, vs)
            GLES20.glAttachShader(prog, fs)
            GLES20.glLinkProgram(prog)
        }
    }

    private fun compileShader(type: Int, src: String): Int {
        return GLES20.glCreateShader(type).also { shader ->
            GLES20.glShaderSource(shader, src)
            GLES20.glCompileShader(shader)
        }
    }

    companion object {
        private const val VERTEX_SHADER = """
            uniform mat4 uMvpMatrix;
            uniform mat4 uModelMatrix;
            attribute vec4 aPosition;
            attribute vec3 aNormal;
            attribute vec2 aTexCoord;
            varying vec3 vWorldPos;
            varying vec3 vWorldNormal;
            varying vec2 vTexCoord;
            void main() {
                vec4 wp = uModelMatrix * aPosition;
                vWorldPos = wp.xyz;
                vWorldNormal = normalize((uModelMatrix * vec4(aNormal, 0.0)).xyz);
                vTexCoord = aTexCoord;
                gl_Position = uMvpMatrix * aPosition;
            }
        """

        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform vec4 uColor;
            uniform vec3 uEmissive;
            uniform float uUseLighting;
            uniform float uUseTexture;
            uniform sampler2D uTexture;
            uniform float uUseAo;
            uniform sampler2D uAoTexture;
            uniform float uUsePbrFloor;
            uniform float uUseDispFloor;
            uniform sampler2D uNormalMap;
            uniform sampler2D uOrmMap;
            uniform sampler2D uHeightMap;
            uniform sampler2D uEnvMap;
            uniform float uNightFactor;
            uniform float uFogScale;
            uniform vec3 uFogColor;
            uniform vec3 uCameraPos;
            varying vec3 vWorldPos;
            varying vec3 vWorldNormal;
            varying vec2 vTexCoord;

            vec2 sampleHdriSkyUv(vec3 dir) {
                float az = dir.x * 0.24 + dir.z * 0.14;
                return vec2(0.5 + az, 0.46 - clamp(dir.y, 0.0, 1.0) * 0.28);
            }

            void main() {
                vec2 uv = vTexCoord;
                vec3 viewDir = normalize(uCameraPos - vWorldPos);
                float heightSample = 0.5;
                if (uUsePbrFloor > 0.5 || uUseDispFloor > 0.5) {
                    heightSample = texture2D(uHeightMap, uv).r;
                    float parallaxScale = (uUsePbrFloor > 0.5) ? 0.018 : 0.024;
                    uv += vec2(viewDir.x, viewDir.z) * ((heightSample - 0.5) * parallaxScale);
                }

                vec4 baseColor = uColor;
                if (uUseTexture > 0.5) {
                    vec4 texColor = texture2D(uTexture, uv);
                    baseColor = vec4(texColor.rgb * uColor.rgb, texColor.a * uColor.a);
                }
                if (uUseAo > 0.5) {
                    float ao = texture2D(uAoTexture, uv).r;
                    baseColor.rgb *= mix(0.45, 1.05, ao);
                }

                vec3 lightDir = normalize(vec3(0.45, 0.85, 0.45));
                vec3 n = normalize(vWorldNormal);
                vec3 specTerm = vec3(0.0);
                float cavity = 1.0;
                float envSpecWeight = 0.28;

                if (uUsePbrFloor > 0.5) {
                    vec3 nSample = texture2D(uNormalMap, uv).xyz * 2.0 - 1.0;
                    n = normalize(vec3(nSample.x * 0.9, max(nSample.z, 0.15), -nSample.y * 0.9));
                    vec3 orm = texture2D(uOrmMap, uv).rgb;
                    float ormAo = orm.r;
                    float roughness = clamp(orm.g, 0.08, 1.0);
                    float metallic = orm.b;
                    cavity = mix(0.44, 1.10, ormAo * mix(0.72, 1.0, heightSample));
                    baseColor.rgb *= (1.0 - metallic * 0.35);
                    envSpecWeight = ormAo * mix(0.75, 0.16, roughness);

                    vec3 halfVec = normalize(lightDir + viewDir);
                    float shininess = mix(42.0, 6.0, roughness);
                    float specPow = pow(max(dot(n, halfVec), 0.0), shininess);
                    vec3 specTint = mix(vec3(0.35, 0.48, 0.62), baseColor.rgb * 1.35 + vec3(0.28), metallic);
                    specTerm = specTint * specPow * (1.0 - roughness * 0.60) * ormAo * 0.65;
                } else if (uUseDispFloor > 0.5) {
                    float eps = 0.0025;
                    float hL = texture2D(uHeightMap, uv - vec2(eps, 0.0)).r;
                    float hR = texture2D(uHeightMap, uv + vec2(eps, 0.0)).r;
                    float hU = texture2D(uHeightMap, uv - vec2(0.0, eps)).r;
                    float hD = texture2D(uHeightMap, uv + vec2(0.0, eps)).r;
                    float dhdu = (hR - hL) * 4.5;
                    float dhdv = (hD - hU) * 4.5;
                    n = normalize(vec3(-dhdu, 1.0, -dhdv));
                    cavity = mix(0.50, 1.12, smoothstep(0.15, 0.85, heightSample));
                    envSpecWeight = 0.14 * smoothstep(0.25, 0.80, heightSample);

                    vec3 halfVec = normalize(lightDir + viewDir);
                    float specPow = pow(max(dot(n, halfVec), 0.0), 14.0);
                    specTerm = vec3(0.16, 0.14, 0.12) * specPow * smoothstep(0.25, 0.80, heightSample);
                }

                float diff = max(dot(n, lightDir), 0.0);
                float hemi = n.y * 0.5 + 0.5;
                vec3 skyEnv = texture2D(uEnvMap, sampleHdriSkyUv(n)).rgb;
                skyEnv = mix(skyEnv, skyEnv * vec3(0.28, 0.36, 0.62), uNightFactor);
                vec3 reflDir = reflect(-viewDir, n);
                vec3 reflEnv = texture2D(uEnvMap, sampleHdriSkyUv(reflDir)).rgb;
                reflEnv = mix(reflEnv, reflEnv * vec3(0.32, 0.42, 0.72), uNightFactor);
                float fresnel = pow(1.0 - max(dot(n, viewDir), 0.0), 3.0);

                vec3 groundBounce = mix(vec3(0.16, 0.23, 0.32), vec3(0.08, 0.11, 0.19), uNightFactor);
                vec3 ambient = mix(groundBounce, skyEnv * 0.85, hemi) * 0.68;
                vec3 iblSpec = reflEnv * (0.08 + 0.26 * fresnel) * envSpecWeight;
                vec3 litColor = baseColor.rgb * (ambient + vec3(0.58) * diff) * cavity + specTerm + iblSpec + uEmissive;
                vec3 finalRgb = mix(baseColor.rgb + uEmissive, litColor, uUseLighting);

                float dist = length(uCameraPos - vWorldPos) * uFogScale;
                float fogFactor = exp(-pow(dist * 0.014, 2.0));
                vec3 outColor = mix(uFogColor, finalRgb, clamp(fogFactor, 0.0, 1.0));
                gl_FragColor = vec4(outColor, baseColor.a);
            }
        """
    }
}
