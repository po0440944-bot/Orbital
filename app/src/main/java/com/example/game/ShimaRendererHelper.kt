package com.example.game

import android.opengl.GLES20
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

internal fun interface ShimaMeshDrawer {
    fun draw(
        mesh: MeshData,
        tx: Float,
        ty: Float,
        tz: Float,
        sx: Float,
        sy: Float,
        sz: Float,
        rotYDeg: Float,
        rotXDeg: Float,
        rotZDeg: Float,
        r: Float,
        g: Float,
        b: Float,
        a: Float,
        er: Float,
        eg: Float,
        eb: Float,
        lighting: Float
    )
}

internal class ShimaRendererHelper(
    private val cubeMesh: MeshData,
    private val octaMesh: MeshData,
    private val coneMesh: MeshData,
    private val lowPolyConeMesh: MeshData,
    private val leftWingMesh: MeshData,
    private val rightWingMesh: MeshData,
    private val webMesh: MeshData,
    private val thinRingMesh: MeshData
) {
    fun drawNatureProp(
        prop: NaturePropState,
        animTime: Float,
        isNight: Boolean,
        camX: Float,
        camZ: Float,
        drawer: ShimaMeshDrawer
    ) {
        val s = prop.scale
        val rotDeg = prop.rotY * 180f / PI.toFloat()
        val nightDim = if (isNight) 0.65f else 1.0f
        val distToCam = kotlin.math.hypot(prop.x - camX, prop.z - camZ)
        val lod = prop.type.selectLod(distToCam)
        val activeCone = if (lod == LodLevel.LOD0) coneMesh else lowPolyConeMesh

        when (prop.type) {
            NaturePropType.PALM_COCONUT_A, NaturePropType.PALM_COCONUT_B -> {
                val isB = prop.type == NaturePropType.PALM_COCONUT_B
                val swayDeg = sin(animTime * 1.4f + prop.swayPhase) * 4.0f
                val trunkHeight = if (isB) 6.6f * s else 5.2f * s
                val leanX = if (isB) -0.45f * s else 0.25f * s

                // Curved segmented trunk (LOD0=4, LOD1=3, LOD2=2 segments)
                val segments = when (lod) {
                    LodLevel.LOD0 -> 4
                    LodLevel.LOD1 -> 3
                    LodLevel.LOD2 -> 2
                }
                for (i in 0 until segments) {
                    val t = (i + 0.5f) / segments
                    val segH = trunkHeight / segments
                    val w = (0.42f - i * 0.05f) * s
                    drawer.draw(
                        cubeMesh,
                        prop.x + leanX * t, t * trunkHeight, prop.z,
                        w, segH * 1.08f, w,
                        rotDeg, 0f, -leanX * 14f,
                        0.48f * nightDim, 0.32f * nightDim, 0.20f * nightDim, 1f,
                        0.02f, 0.01f, 0.01f, 1f
                    )
                }

                // Swaying crown of palm fronds (LOD0=6, LOD1=4, LOD2=3)
                val crownX = prop.x + leanX
                val crownY = trunkHeight
                val frondCount = when (lod) {
                    LodLevel.LOD0 -> 6
                    LodLevel.LOD1 -> 4
                    LodLevel.LOD2 -> 3
                }
                val frondStep = 360f / frondCount
                for (f in 0 until frondCount) {
                    val frondAngle = f * frondStep + rotDeg
                    val rad = frondAngle * PI.toFloat() / 180f
                    val frondLen = (2.7f + (if (isB) 0.4f else 0f)) * s
                    drawer.draw(
                        activeCone,
                        crownX + sin(rad) * (frondLen * 0.42f),
                        crownY + 0.1f * s,
                        prop.z + cos(rad) * (frondLen * 0.42f),
                        0.75f * s, frondLen, 0.22f * s,
                        frondAngle, 68f + swayDeg, 0f,
                        0.18f * nightDim, 0.66f * nightDim, 0.28f * nightDim, 1f,
                        0.03f, 0.12f, 0.04f, 1f
                    )
                }

                // 5 Coconuts (hidden at far LOD2 unless dropped so collision/drop remains visible)
                val nutCount = if (lod == LodLevel.LOD2 && !prop.coconutsDropped) 2 else 5
                for (n in 0 until nutCount) {
                    val angle = n * 72f * PI.toFloat() / 180f
                    val nutOff = 0.55f * s
                    val startY = crownY - 0.35f * s
                    val yPos = if (prop.coconutsDropped) {
                        val t = prop.coconutDropTimer
                        val fall = startY - 0.5f * 14f * t * t
                        max(0.20f * s, fall)
                    } else {
                        startY + sin(animTime * 2f + n) * 0.03f
                    }
                    val spread = if (prop.coconutsDropped) {
                        nutOff + minOf(1.1f, prop.coconutDropTimer * 1.2f) * 0.6f
                    } else {
                        nutOff
                    }
                    drawer.draw(
                        octaMesh,
                        crownX + cos(angle) * spread,
                        yPos,
                        prop.z + sin(angle) * spread,
                        0.32f * s, 0.36f * s, 0.32f * s,
                        n * 35f, 0f, 0f,
                        0.36f * nightDim, 0.22f * nightDim, 0.12f * nightDim, 1f,
                        0.02f, 0.01f, 0.01f, 1f
                    )
                }
            }

            NaturePropType.TREE_DOME_A -> {
                val swayDeg = sin(animTime * 1.2f + prop.swayPhase) * 4.0f
                val trunkH = 3.8f * s
                drawer.draw(
                    activeCone,
                    prop.x, 0f, prop.z,
                    0.95f * s, trunkH, 0.95f * s,
                    rotDeg, 0f, 0f,
                    0.44f * nightDim, 0.28f * nightDim, 0.18f * nightDim, 1f,
                    0.02f, 0.01f, 0.01f, 1f
                )
                drawer.draw(
                    octaMesh,
                    prop.x, trunkH + 0.9f * s, prop.z,
                    4.2f * s, 2.6f * s, 4.2f * s,
                    rotDeg + swayDeg * 0.5f, swayDeg * 0.6f, 0f,
                    0.16f * nightDim, 0.58f * nightDim, 0.28f * nightDim, 1f,
                    0.02f, 0.10f, 0.04f, 1f
                )
                if (lod != LodLevel.LOD2) {
                    drawer.draw(
                        octaMesh,
                        prop.x + 0.7f * s, trunkH + 1.4f * s, prop.z - 0.5f * s,
                        2.6f * s, 1.8f * s, 2.6f * s,
                        rotDeg, -swayDeg * 0.5f, 0f,
                        0.24f * nightDim, 0.72f * nightDim, 0.34f * nightDim, 1f,
                        0.03f, 0.12f, 0.05f, 1f
                    )
                }
            }

            NaturePropType.BUSH_BOUGAINVILLEA, NaturePropType.BUSH_HIBISCUS_RED -> {
                val swayDeg = sin(animTime * 2.1f + prop.swayPhase) * 2.0f
                val isBoug = prop.type == NaturePropType.BUSH_BOUGAINVILLEA
                val flowerR = if (isBoug) 0.92f else 0.94f
                val flowerG = if (isBoug) 0.22f else 0.16f
                val flowerB = if (isBoug) 0.68f else 0.24f

                drawer.draw(
                    octaMesh,
                    prop.x, 0.65f * s, prop.z,
                    1.9f * s, 1.25f * s, 1.9f * s,
                    rotDeg, swayDeg, 0f,
                    0.18f * nightDim, 0.60f * nightDim, 0.26f * nightDim, 1f,
                    0.02f, 0.08f, 0.03f, 1f
                )
                // Blossom clusters (LOD0=4, LOD1=2, LOD2=0)
                val blossomCount = when (lod) {
                    LodLevel.LOD0 -> 4
                    LodLevel.LOD1 -> 2
                    LodLevel.LOD2 -> 0
                }
                for (b in 0 until blossomCount) {
                    val a = (b * (360f / blossomCount.coerceAtLeast(1))) * PI.toFloat() / 180f
                    drawer.draw(
                        octaMesh,
                        prop.x + cos(a) * 0.62f * s,
                        0.95f * s + (b % 2) * 0.22f * s,
                        prop.z + sin(a) * 0.62f * s,
                        0.45f * s, 0.42f * s, 0.45f * s,
                        b * 45f, swayDeg, 0f,
                        flowerR * nightDim, flowerG * nightDim, flowerB * nightDim, 1f,
                        flowerR * 0.18f, flowerG * 0.12f, flowerB * 0.18f, 1f
                    )
                }
            }

            NaturePropType.PLANT_FLOWER_PATCH -> {
                val swayDeg = sin(animTime * 2.3f + prop.swayPhase) * 2.0f
                drawer.draw(
                    thinRingMesh,
                    prop.x, 0.04f, prop.z,
                    1.1f * s, 1f, 1.1f * s,
                    0f, 0f, 0f,
                    0.20f * nightDim, 0.64f * nightDim, 0.28f * nightDim, 0.7f,
                    0.04f, 0.14f, 0.05f, 0f
                )
                val colors = arrayOf(
                    Triple(0.98f, 0.84f, 0.22f),
                    Triple(0.96f, 0.40f, 0.68f),
                    Triple(0.38f, 0.82f, 0.98f)
                )
                for (i in 0 until 5) {
                    val a = i * 72f * PI.toFloat() / 180f
                    val col = colors[i % colors.size]
                    drawer.draw(
                        coneMesh,
                        prop.x + cos(a) * 0.48f * s, 0f, prop.z + sin(a) * 0.48f * s,
                        0.16f * s, 0.45f * s, 0.16f * s,
                        0f, swayDeg, 0f,
                        0.22f * nightDim, 0.68f * nightDim, 0.26f * nightDim, 1f,
                        0.02f, 0.06f, 0.02f, 1f
                    )
                    drawer.draw(
                        octaMesh,
                        prop.x + cos(a) * 0.48f * s, 0.48f * s, prop.z + sin(a) * 0.48f * s,
                        0.28f * s, 0.18f * s, 0.28f * s,
                        animTime * 15f, swayDeg, 0f,
                        col.first * nightDim, col.second * nightDim, col.third * nightDim, 1f,
                        col.first * 0.2f, col.second * 0.2f, col.third * 0.2f, 1f
                    )
                }
            }

            NaturePropType.PLANT_BEACH_GRASS, NaturePropType.PLANT_JUNGLE_GRASS -> {
                val swayDeg = sin(animTime * 2.2f + prop.swayPhase) * 2.0f
                val isJungle = prop.type == NaturePropType.PLANT_JUNGLE_GRASS
                val h = if (isJungle) 0.95f * s else 0.55f * s
                val rCol = if (isJungle) 0.16f else 0.46f
                val gCol = if (isJungle) 0.68f else 0.78f
                val bCol = if (isJungle) 0.26f else 0.34f
                for (b in 0 until 5) {
                    val a = b * 72f * PI.toFloat() / 180f
                    drawer.draw(
                        coneMesh,
                        prop.x + cos(a) * 0.28f * s, 0f, prop.z + sin(a) * 0.28f * s,
                        0.24f * s, h, 0.24f * s,
                        b * 72f, 14f + swayDeg, 0f,
                        rCol * nightDim, gCol * nightDim, bCol * nightDim, 1f,
                        0.02f, 0.08f, 0.03f, 1f
                    )
                }
            }

            NaturePropType.ANTHILL -> {
                drawer.draw(
                    coneMesh,
                    prop.x, 0f, prop.z,
                    1.55f * s, 0.58f * s, 1.55f * s,
                    rotDeg, 0f, 0f,
                    0.56f * nightDim, 0.36f * nightDim, 0.22f * nightDim, 1f,
                    0.03f, 0.02f, 0.01f, 1f
                )
                drawer.draw(
                    cubeMesh,
                    prop.x, 0.48f * s, prop.z,
                    0.32f * s, 0.16f * s, 0.32f * s,
                    0f, 0f, 0f,
                    0.12f, 0.08f, 0.06f, 1f,
                    0f, 0f, 0f, 1f
                )
            }

            NaturePropType.TERMITE_MOUND -> {
                drawer.draw(
                    coneMesh,
                    prop.x, 0f, prop.z,
                    1.5f * s, 2.25f * s, 1.5f * s,
                    rotDeg, 0f, 0f,
                    0.64f * nightDim, 0.42f * nightDim, 0.26f * nightDim, 1f,
                    0.04f, 0.02f, 0.01f, 1f
                )
                drawer.draw(
                    coneMesh,
                    prop.x + 0.38f * s, 0f, prop.z + 0.22f * s,
                    0.75f * s, 1.35f * s, 0.75f * s,
                    rotDeg, 0f, 0f,
                    0.58f * nightDim, 0.38f * nightDim, 0.24f * nightDim, 1f,
                    0.03f, 0.02f, 0.01f, 1f
                )
            }

            NaturePropType.SPIDER_WEB -> {
                val swayDeg = sin(animTime * 1.8f + prop.swayPhase) * 2.0f
                GLES20.glLineWidth(2.2f)
                if (!prop.isTorn) {
                    drawer.draw(
                        webMesh,
                        prop.x, 0f, prop.z,
                        1.15f * s, 1.1f * s, 1f,
                        rotDeg, swayDeg, 0f,
                        0.88f, 0.94f, 1.0f, 0.85f,
                        0.15f, 0.22f, 0.28f, 0f
                    )
                } else {
                    // Torn sagging web halves
                    drawer.draw(
                        webMesh,
                        prop.x, -0.35f, prop.z - 0.8f,
                        0.45f * s, 0.45f * s, 1f,
                        rotDeg, 35f, -25f,
                        0.72f, 0.80f, 0.88f, 0.42f,
                        0.05f, 0.08f, 0.10f, 0f
                    )
                }
            }

            NaturePropType.BIOME_TILE_GRASS -> {
                // 8 x 8 m flat-shaded grass tile, outer rim at height 0, subtle raised center
                drawer.draw(
                    cubeMesh,
                    prop.x, 0.01f * s, prop.z,
                    7.88f * s, 0.02f * s, 7.88f * s,
                    rotDeg, 0f, 0f,
                    0.18f * nightDim, 0.48f * nightDim, 0.22f * nightDim, 1f,
                    0.01f, 0.03f, 0.01f, 1f
                )
                drawer.draw(
                    cubeMesh,
                    prop.x, 0.028f * s, prop.z,
                    6.8f * s, 0.02f * s, 6.8f * s,
                    rotDeg, 0f, 0f,
                    0.24f * nightDim, 0.58f * nightDim, 0.27f * nightDim, 1f,
                    0.02f, 0.05f, 0.02f, 1f
                )
            }

            NaturePropType.BIOME_OAK_A -> {
                val swayDeg = sin(animTime * 1.5f + prop.swayPhase) * 2.8f
                val trunkH = 2.4f * s
                drawer.draw(
                    cubeMesh,
                    prop.x, trunkH * 0.5f, prop.z,
                    0.58f * s, trunkH, 0.58f * s,
                    rotDeg, 0f, 0f,
                    0.46f * nightDim, 0.29f * nightDim, 0.17f * nightDim, 1f,
                    0.02f, 0.01f, 0.01f, 1f
                )
                drawer.draw(
                    octaMesh,
                    prop.x, trunkH + 1.15f * s, prop.z,
                    3.8f * s, 2.5f * s, 3.8f * s,
                    rotDeg, swayDeg, 0f,
                    0.22f * nightDim, 0.62f * nightDim, 0.24f * nightDim, 1f,
                    0.02f, 0.08f, 0.02f, 1f
                )
                if (lod != LodLevel.LOD2) {
                    drawer.draw(
                        octaMesh,
                        prop.x + 0.65f * s, trunkH + 1.85f * s, prop.z - 0.5f * s,
                        2.3f * s, 1.7f * s, 2.3f * s,
                        rotDeg + 32f, -swayDeg * 0.7f, 0f,
                        0.28f * nightDim, 0.72f * nightDim, 0.28f * nightDim, 1f,
                        0.03f, 0.10f, 0.03f, 1f
                    )
                }
            }

            NaturePropType.BIOME_PINE_A -> {
                val swayDeg = sin(animTime * 1.4f + prop.swayPhase) * 2.4f
                drawer.draw(
                    cubeMesh,
                    prop.x, 0.9f * s, prop.z,
                    0.45f * s, 1.8f * s, 0.45f * s,
                    rotDeg, 0f, 0f,
                    0.42f * nightDim, 0.26f * nightDim, 0.15f * nightDim, 1f,
                    0.01f, 0.01f, 0.01f, 1f
                )
                val tiers = if (lod == LodLevel.LOD2) 2 else 3
                for (t in 0 until tiers) {
                    val baseY = (1.3f + t * 1.35f) * s
                    val radius = (2.8f - t * 0.65f) * s
                    val height = (2.2f - t * 0.25f) * s
                    drawer.draw(
                        activeCone,
                        prop.x, baseY, prop.z,
                        radius, height, radius,
                        rotDeg + t * 24f, swayDeg * (t + 1) * 0.4f, 0f,
                        0.12f * nightDim, (0.46f + t * 0.06f) * nightDim, 0.22f * nightDim, 1f,
                        0.01f, 0.05f, 0.02f, 1f
                    )
                }
            }

            NaturePropType.BIOME_SNOWY_PINE_A -> {
                val swayDeg = sin(animTime * 1.3f + prop.swayPhase) * 2.2f
                drawer.draw(
                    cubeMesh,
                    prop.x, 0.9f * s, prop.z,
                    0.45f * s, 1.8f * s, 0.45f * s,
                    rotDeg, 0f, 0f,
                    0.38f * nightDim, 0.25f * nightDim, 0.18f * nightDim, 1f,
                    0.01f, 0.01f, 0.01f, 1f
                )
                val tiers = if (lod == LodLevel.LOD2) 2 else 3
                for (t in 0 until tiers) {
                    val baseY = (1.35f + t * 1.4f) * s
                    val radius = (2.9f - t * 0.65f) * s
                    val height = (2.25f - t * 0.2f) * s
                    drawer.draw(
                        activeCone,
                        prop.x, baseY, prop.z,
                        radius, height, radius,
                        rotDeg + t * 20f, swayDeg * (t + 1) * 0.35f, 0f,
                        0.12f * nightDim, 0.38f * nightDim, 0.30f * nightDim, 1f,
                        0.02f, 0.06f, 0.06f, 1f
                    )
                    // Flat-shaded snow cap sitting cleanly atop each cone tier
                    drawer.draw(
                        activeCone,
                        prop.x, baseY + height * 0.38f, prop.z,
                        radius * 0.72f, height * 0.64f, radius * 0.72f,
                        rotDeg + t * 20f, swayDeg * (t + 1) * 0.35f, 0f,
                        0.92f * nightDim, 0.96f * nightDim, 1.00f * nightDim, 1f,
                        0.12f, 0.16f, 0.22f, 1f
                    )
                }
            }

            NaturePropType.BIOME_BUSH_A -> {
                val swayDeg = sin(animTime * 2.2f + prop.swayPhase) * 2.5f
                drawer.draw(
                    octaMesh,
                    prop.x, 0.55f * s, prop.z,
                    1.65f * s, 1.15f * s, 1.65f * s,
                    rotDeg, swayDeg, 0f,
                    0.22f * nightDim, 0.64f * nightDim, 0.26f * nightDim, 1f,
                    0.02f, 0.08f, 0.03f, 1f
                )
                if (lod != LodLevel.LOD2) {
                    drawer.draw(
                        octaMesh,
                        prop.x + 0.45f * s, 0.42f * s, prop.z + 0.32f * s,
                        1.05f * s, 0.85f * s, 1.05f * s,
                        rotDeg + 40f, -swayDeg, 0f,
                        0.28f * nightDim, 0.74f * nightDim, 0.30f * nightDim, 1f,
                        0.03f, 0.09f, 0.03f, 1f
                    )
                }
            }

            NaturePropType.BIOME_FLOWERS_RED -> {
                val swayDeg = sin(animTime * 2.4f + prop.swayPhase) * 2.5f
                for (i in 0 until 4) {
                    val a = i * 90f * PI.toFloat() / 180f
                    val fx = prop.x + cos(a) * 0.35f * s
                    val fz = prop.z + sin(a) * 0.35f * s
                    drawer.draw(
                        coneMesh,
                        fx, 0f, fz,
                        0.12f * s, 0.42f * s, 0.12f * s,
                        0f, swayDeg, 0f,
                        0.20f * nightDim, 0.64f * nightDim, 0.24f * nightDim, 1f,
                        0.02f, 0.06f, 0.02f, 1f
                    )
                    drawer.draw(
                        octaMesh,
                        fx, 0.46f * s, fz,
                        0.28f * s, 0.18f * s, 0.28f * s,
                        i * 30f, swayDeg, 0f,
                        0.94f * nightDim, 0.18f * nightDim, 0.24f * nightDim, 1f,
                        0.20f, 0.03f, 0.05f, 1f
                    )
                }
            }

            NaturePropType.BIOME_MUSHROOM_RED -> {
                // Cream stalk (origin at bottom center)
                drawer.draw(
                    coneMesh,
                    prop.x, 0f, prop.z,
                    0.28f * s, 0.48f * s, 0.28f * s,
                    rotDeg, 0f, 0f,
                    0.94f * nightDim, 0.89f * nightDim, 0.78f * nightDim, 1f,
                    0.06f, 0.05f, 0.04f, 1f
                )
                // Bright red flat-shaded cap + white spot pips
                drawer.draw(
                    coneMesh,
                    prop.x, 0.42f * s, prop.z,
                    0.74f * s, 0.36f * s, 0.74f * s,
                    rotDeg, 0f, 0f,
                    0.90f * nightDim, 0.16f * nightDim, 0.18f * nightDim, 1f,
                    0.18f, 0.03f, 0.03f, 1f
                )
                for (i in 0 until 3) {
                    val a = i * 120f * PI.toFloat() / 180f
                    drawer.draw(
                        cubeMesh,
                        prop.x + cos(a) * 0.18f * s, 0.62f * s, prop.z + sin(a) * 0.18f * s,
                        0.12f * s, 0.08f * s, 0.12f * s,
                        0f, 0f, 0f,
                        0.98f * nightDim, 0.96f * nightDim, 0.92f * nightDim, 1f,
                        0.08f, 0.08f, 0.08f, 1f
                    )
                }
            }

            NaturePropType.BIOME_ROCK_B -> {
                drawer.draw(
                    octaMesh,
                    prop.x, 0.62f * s, prop.z,
                    2.1f * s, 1.35f * s, 1.85f * s,
                    rotDeg, 10f, 6f,
                    0.48f * nightDim, 0.52f * nightDim, 0.58f * nightDim, 1f,
                    0.03f, 0.04f, 0.05f, 1f
                )
                drawer.draw(
                    octaMesh,
                    prop.x + 0.68f * s, 0.38f * s, prop.z - 0.35f * s,
                    1.15f * s, 0.85f * s, 1.15f * s,
                    rotDeg + 45f, -8f, 0f,
                    0.38f * nightDim, 0.42f * nightDim, 0.48f * nightDim, 1f,
                    0.02f, 0.03f, 0.04f, 1f
                )
            }

            NaturePropType.BIOME_PALM_A -> {
                val swayDeg = sin(animTime * 1.6f + prop.swayPhase) * 3.5f
                val trunkH = 4.6f * s
                val leanX = 0.36f * s
                for (i in 0 until 4) {
                    val t = (i + 0.5f) / 4f
                    val w = (0.36f - i * 0.04f) * s
                    drawer.draw(
                        cubeMesh,
                        prop.x + leanX * t, t * trunkH, prop.z,
                        w, (trunkH / 4f) * 1.08f, w,
                        rotDeg, 0f, -8f,
                        0.52f * nightDim, 0.36f * nightDim, 0.22f * nightDim, 1f,
                        0.02f, 0.01f, 0.01f, 1f
                    )
                }
                val fronds = if (lod == LodLevel.LOD2) 4 else 6
                val crownX = prop.x + leanX
                for (f in 0 until fronds) {
                    val angle = f * (360f / fronds) + rotDeg
                    val rad = angle * PI.toFloat() / 180f
                    val len = 2.4f * s
                    drawer.draw(
                        activeCone,
                        crownX + sin(rad) * (len * 0.42f),
                        trunkH + 0.05f * s,
                        prop.z + cos(rad) * (len * 0.42f),
                        0.68f * s, len, 0.18f * s,
                        angle, 66f + swayDeg, 0f,
                        0.20f * nightDim, 0.72f * nightDim, 0.28f * nightDim, 1f,
                        0.03f, 0.10f, 0.03f, 1f
                    )
                }
            }

            NaturePropType.BIOME_SAGUARO_A -> {
                // Tall desert cactus trunk (bottom center y = 0)
                drawer.draw(
                    cubeMesh,
                    prop.x, 1.95f * s, prop.z,
                    0.56f * s, 3.9f * s, 0.56f * s,
                    rotDeg, 0f, 0f,
                    0.22f * nightDim, 0.66f * nightDim, 0.32f * nightDim, 1f,
                    0.02f, 0.08f, 0.03f, 1f
                )
                // Top rounded dome
                drawer.draw(
                    octaMesh,
                    prop.x, 3.95f * s, prop.z,
                    0.56f * s, 0.45f * s, 0.56f * s,
                    rotDeg, 0f, 0f,
                    0.24f * nightDim, 0.70f * nightDim, 0.34f * nightDim, 1f,
                    0.02f, 0.08f, 0.03f, 1f
                )
                // Right and left saguaro arms rotated cleanly with rotY
                val rx = cos(prop.rotY)
                val rz = -sin(prop.rotY)
                // Right arm horizontal + vertical
                drawer.draw(
                    cubeMesh,
                    prop.x + rx * 0.58f * s, 2.0f * s, prop.z + rz * 0.58f * s,
                    0.72f * s, 0.38f * s, 0.38f * s,
                    rotDeg, 0f, 0f,
                    0.20f * nightDim, 0.62f * nightDim, 0.30f * nightDim, 1f,
                    0.02f, 0.07f, 0.03f, 1f
                )
                drawer.draw(
                    cubeMesh,
                    prop.x + rx * 0.84f * s, 2.75f * s, prop.z + rz * 0.84f * s,
                    0.38f * s, 1.4f * s, 0.38f * s,
                    rotDeg, 0f, 0f,
                    0.24f * nightDim, 0.70f * nightDim, 0.34f * nightDim, 1f,
                    0.02f, 0.08f, 0.03f, 1f
                )
                // Left arm horizontal + vertical
                drawer.draw(
                    cubeMesh,
                    prop.x - rx * 0.54f * s, 1.45f * s, prop.z - rz * 0.54f * s,
                    0.66f * s, 0.36f * s, 0.36f * s,
                    rotDeg, 0f, 0f,
                    0.20f * nightDim, 0.62f * nightDim, 0.30f * nightDim, 1f,
                    0.02f, 0.07f, 0.03f, 1f
                )
                drawer.draw(
                    cubeMesh,
                    prop.x - rx * 0.78f * s, 2.08f * s, prop.z - rz * 0.78f * s,
                    0.36f * s, 1.15f * s, 0.36f * s,
                    rotDeg, 0f, 0f,
                    0.24f * nightDim, 0.70f * nightDim, 0.34f * nightDim, 1f,
                    0.02f, 0.08f, 0.03f, 1f
                )
            }
        }
    }

    fun drawInsect(
        insect: InsectState,
        animTime: Float,
        isNight: Boolean,
        drawer: ShimaMeshDrawer
    ) {
        val sp = insect.species
        val s = sp.visualScale
        val rotDeg = insect.rotY * 180f / PI.toFloat()
        val (pr, pg, pb) = sp.primaryColor
        val (ar, ag, ab) = sp.accentColor
        val y = insect.hoverY

        when (sp.locomotion) {
            InsectLocomotion.FLUTTER, InsectLocomotion.HOVER_FAST, InsectLocomotion.NOCTURNAL_BLINK -> {
                val isFirefly = sp == InsectSpecies.FIREFLY
                val isMoth = sp == InsectSpecies.MOTH_MOON
                val flapFreq = if (sp.locomotion == InsectLocomotion.HOVER_FAST) 28f else 12f
                val flapAngle = sin(animTime * flapFreq + insect.phase) * 48f

                // Nocturnal firefly blink & moth highlight
                val blinkWave = (sin(animTime * 4.5f + insect.phase) * 0.5f + 0.5f)
                val lampEmit = when {
                    isFirefly && isNight -> 0.45f + 0.95f * blinkWave
                    isFirefly -> 0.20f + 0.35f * blinkWave
                    isMoth && isNight -> 0.42f
                    else -> 0.12f
                }

                // Body
                drawer.draw(
                    cubeMesh,
                    insect.x, y, insect.z,
                    0.18f * s, 0.16f * s, 0.65f * s,
                    rotDeg, 0f, 0f,
                    pr, pg, pb, 1f,
                    lampEmit * 0.2f, lampEmit * 0.35f, lampEmit * 0.1f, 1f
                )

                if (isFirefly) {
                    // Glowing firefly tail lamp (Kobo_Emissive)
                    val fwdX = sin(insect.rotY)
                    val fwdZ = cos(insect.rotY)
                    drawer.draw(
                        octaMesh,
                        insect.x - fwdX * 0.36f * s, y, insect.z - fwdZ * 0.36f * s,
                        0.28f * s, 0.26f * s, 0.32f * s,
                        rotDeg, 0f, 0f,
                        ar, ag, ab, 1f,
                        ar * lampEmit, ag * lampEmit, ab * lampEmit * 0.6f, 0.2f
                    )
                }

                // Articulated Left & Right Wings
                val wingSpan = if (sp.locomotion == InsectLocomotion.HOVER_FAST) 0.95f * s else 0.85f * s
                val wingDepth = if (sp.locomotion == InsectLocomotion.HOVER_FAST) 0.38f * s else 0.82f * s
                drawer.draw(
                    leftWingMesh,
                    insect.x, y + 0.05f * s, insect.z,
                    wingSpan, 1f, wingDepth,
                    rotDeg, 0f, flapAngle,
                    pr, pg, pb, 0.92f,
                    pr * lampEmit * 0.4f, pg * lampEmit * 0.4f, pb * lampEmit * 0.4f, 0.7f
                )
                drawer.draw(
                    rightWingMesh,
                    insect.x, y + 0.05f * s, insect.z,
                    wingSpan, 1f, wingDepth,
                    rotDeg, 0f, -flapAngle,
                    pr, pg, pb, 0.92f,
                    pr * lampEmit * 0.4f, pg * lampEmit * 0.4f, pb * lampEmit * 0.4f, 0.7f
                )

                // Accent wing trim for Swallowtail / Monarch / Moth
                if (sp == InsectSpecies.BUTTERFLY_ORANGE || sp == InsectSpecies.BUTTERFLY_SWALLOWTAIL || isMoth) {
                    drawer.draw(
                        leftWingMesh,
                        insect.x, y + 0.06f * s, insect.z,
                        wingSpan * 0.55f, 1f, wingDepth * 0.55f,
                        rotDeg, 0f, flapAngle,
                        ar, ag, ab, 0.95f,
                        ar * 0.15f, ag * 0.15f, ab * 0.15f, 0.7f
                    )
                    drawer.draw(
                        rightWingMesh,
                        insect.x, y + 0.06f * s, insect.z,
                        wingSpan * 0.55f, 1f, wingDepth * 0.55f,
                        rotDeg, 0f, -flapAngle,
                        ar, ag, ab, 0.95f,
                        ar * 0.15f, ag * 0.15f, ab * 0.15f, 0.7f
                    )
                }
            }

            InsectLocomotion.CRAWL, InsectLocomotion.HOP, InsectLocomotion.SLITHER -> {
                val wiggle = sin(animTime * 10f + insect.phase) * 14f
                // Carapace / torso
                drawer.draw(
                    octaMesh,
                    insect.x, y + 0.12f * s, insect.z,
                    0.46f * s, 0.30f * s, 0.72f * s,
                    rotDeg + wiggle * 0.25f, 0f, 0f,
                    pr, pg, pb, 1f,
                    pr * 0.12f, pg * 0.12f, pb * 0.12f, 1f
                )

                // Species-specific recognizable details
                val fwdX = sin(insect.rotY)
                val fwdZ = cos(insect.rotY)
                when (sp) {
                    InsectSpecies.SNAIL -> {
                        // Spiral shell dome on back
                        drawer.draw(
                            octaMesh,
                            insect.x - fwdX * 0.10f * s, y + 0.34f * s, insect.z - fwdZ * 0.10f * s,
                            0.50f * s, 0.50f * s, 0.50f * s,
                            rotDeg, 0f, 0f,
                            ar, ag, ab, 1f,
                            ar * 0.12f, ag * 0.12f, ab * 0.12f, 1f
                        )
                    }
                    InsectSpecies.BEETLE_RHINO, InsectSpecies.BEETLE_STAG -> {
                        // Prominent beetle horn / mandibles
                        drawer.draw(
                            coneMesh,
                            insect.x + fwdX * 0.38f * s, y + 0.16f * s, insect.z + fwdZ * 0.38f * s,
                            0.18f * s, 0.48f * s, 0.18f * s,
                            rotDeg, 55f, 0f,
                            ar, ag, ab, 1f,
                            ar * 0.15f, ag * 0.15f, ab * 0.15f, 1f
                        )
                    }
                    InsectSpecies.ANT_LEAFCUTTER -> {
                        // Carried green leaf fragment
                        drawer.draw(
                            cubeMesh,
                            insect.x, y + 0.38f * s, insect.z,
                            0.36f * s, 0.08f * s, 0.44f * s,
                            rotDeg + 20f, 15f, wiggle,
                            ar, ag, ab, 1f,
                            0.05f, 0.22f, 0.08f, 1f
                        )
                    }
                    InsectSpecies.CATERPILLAR -> {
                        // Segmented undulating body
                        for (seg in 1..3) {
                            val bobSeg = abs(sin(animTime * 7f + seg * 0.9f)) * 0.08f * s
                            drawer.draw(
                                octaMesh,
                                insect.x - fwdX * seg * 0.24f * s, y + 0.10f * s + bobSeg, insect.z - fwdZ * seg * 0.24f * s,
                                0.28f * s, 0.26f * s, 0.28f * s,
                                rotDeg, 0f, 0f,
                                if (seg % 2 == 0) ar else pr,
                                if (seg % 2 == 0) ag else pg,
                                if (seg % 2 == 0) ab else pb,
                                1f,
                                0.06f, 0.14f, 0.04f, 1f
                            )
                        }
                    }
                    else -> {
                        // Accent thorax / spots (Ladybug, Spider, Mantis, Grasshopper, Ant)
                        drawer.draw(
                            cubeMesh,
                            insect.x + fwdX * 0.20f * s, y + 0.20f * s, insect.z + fwdZ * 0.20f * s,
                            0.24f * s, 0.18f * s, 0.24f * s,
                            rotDeg, 0f, 0f,
                            ar, ag, ab, 1f,
                            ar * 0.12f, ag * 0.12f, ab * 0.12f, 1f
                        )
                    }
                }
            }
        }
    }
}
