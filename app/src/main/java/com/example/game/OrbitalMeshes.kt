package com.example.game

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal class MeshData(
    vertices: FloatArray,
    normals: FloatArray,
    val vertexCount: Int,
    val drawMode: Int = GLES20.GL_TRIANGLES,
    uvs: FloatArray = FloatArray(vertexCount * 2)
) {
    val vertexBuffer: FloatBuffer = ByteBuffer.allocateDirect(vertices.size * 4)
        .order(ByteOrder.nativeOrder())
        .asFloatBuffer()
        .apply {
            put(vertices)
            position(0)
        }

    val normalBuffer: FloatBuffer = ByteBuffer.allocateDirect(normals.size * 4)
        .order(ByteOrder.nativeOrder())
        .asFloatBuffer()
        .apply {
            put(normals)
            position(0)
        }

    val uvBuffer: FloatBuffer = ByteBuffer.allocateDirect(uvs.size * 4)
        .order(ByteOrder.nativeOrder())
        .asFloatBuffer()
        .apply {
            put(uvs)
            position(0)
        }
}

internal object OrbitalMeshes {

    fun createUnitCube(
        uMin: Float = 0f,
        vMin: Float = 0f,
        uMax: Float = 1f,
        vMax: Float = 1f
    ): MeshData {
        // 6 faces * 2 triangles * 3 vertices = 36 vertices
        val p = floatArrayOf(
            // Front (+Z)
            -0.5f, -0.5f,  0.5f,   0.5f, -0.5f,  0.5f,   0.5f,  0.5f,  0.5f,
            -0.5f, -0.5f,  0.5f,   0.5f,  0.5f,  0.5f,  -0.5f,  0.5f,  0.5f,
            // Back (-Z)
             0.5f, -0.5f, -0.5f,  -0.5f, -0.5f, -0.5f,  -0.5f,  0.5f, -0.5f,
             0.5f, -0.5f, -0.5f,  -0.5f,  0.5f, -0.5f,   0.5f,  0.5f, -0.5f,
            // Left (-X)
            -0.5f, -0.5f, -0.5f,  -0.5f, -0.5f,  0.5f,  -0.5f,  0.5f,  0.5f,
            -0.5f, -0.5f, -0.5f,  -0.5f,  0.5f,  0.5f,  -0.5f,  0.5f, -0.5f,
            // Right (+X)
             0.5f, -0.5f,  0.5f,   0.5f, -0.5f, -0.5f,   0.5f,  0.5f, -0.5f,
             0.5f, -0.5f,  0.5f,   0.5f,  0.5f, -0.5f,   0.5f,  0.5f,  0.5f,
            // Top (+Y)
            -0.5f,  0.5f,  0.5f,   0.5f,  0.5f,  0.5f,   0.5f,  0.5f, -0.5f,
            -0.5f,  0.5f,  0.5f,   0.5f,  0.5f, -0.5f,  -0.5f,  0.5f, -0.5f,
            // Bottom (-Y)
            -0.5f, -0.5f, -0.5f,   0.5f, -0.5f, -0.5f,   0.5f, -0.5f,  0.5f,
            -0.5f, -0.5f, -0.5f,   0.5f, -0.5f,  0.5f,  -0.5f, -0.5f,  0.5f
        )

        val n = floatArrayOf(
            0f, 0f, 1f,  0f, 0f, 1f,  0f, 0f, 1f,  0f, 0f, 1f,  0f, 0f, 1f,  0f, 0f, 1f,
            0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f,
            -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f,
            1f, 0f, 0f,  1f, 0f, 0f,  1f, 0f, 0f,  1f, 0f, 0f,  1f, 0f, 0f,  1f, 0f, 0f,
            0f, 1f, 0f,  0f, 1f, 0f,  0f, 1f, 0f,  0f, 1f, 0f,  0f, 1f, 0f,  0f, 1f, 0f,
            0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f
        )

        val faceUv = floatArrayOf(
            uMin, vMax,  uMax, vMax,  uMax, vMin,
            uMin, vMax,  uMax, vMin,  uMin, vMin
        )
        val uvs = FloatArray(36 * 2)
        for (face in 0 until 6) {
            System.arraycopy(faceUv, 0, uvs, face * 12, 12)
        }
        return MeshData(p, n, 36, uvs = uvs)
    }

    fun createFrontFaceQuad(
        uMin: Float = 0f,
        vMin: Float = 0f,
        uMax: Float = 1f,
        vMax: Float = 1f
    ): MeshData {
        val p = floatArrayOf(
            -0.5f, -0.5f, 0f,
             0.5f, -0.5f, 0f,
             0.5f,  0.5f, 0f,
            -0.5f, -0.5f, 0f,
             0.5f,  0.5f, 0f,
            -0.5f,  0.5f, 0f
        )
        val n = floatArrayOf(
            0f, 0f, 1f,
            0f, 0f, 1f,
            0f, 0f, 1f,
            0f, 0f, 1f,
            0f, 0f, 1f,
            0f, 0f, 1f
        )
        val uv = floatArrayOf(
            uMin, vMax,
            uMax, vMax,
            uMax, vMin,
            uMin, vMax,
            uMax, vMin,
            uMin, vMin
        )
        return MeshData(p, n, 6, uvs = uv)
    }

    fun createFloorPlane(width: Float, depth: Float, tileSize: Float = 8f): MeshData {
        val hw = width * 0.5f
        val hd = depth * 0.5f
        val uMax = (width / tileSize).coerceAtLeast(1f)
        val vMax = (depth / tileSize).coerceAtLeast(1f)
        val p = floatArrayOf(
            -hw, 0f,  hd,
             hw, 0f,  hd,
             hw, 0f, -hd,
            -hw, 0f,  hd,
             hw, 0f, -hd,
            -hw, 0f, -hd
        )
        val n = floatArrayOf(
            0f, 1f, 0f,
            0f, 1f, 0f,
            0f, 1f, 0f,
            0f, 1f, 0f,
            0f, 1f, 0f,
            0f, 1f, 0f
        )
        val uvs = floatArrayOf(
            0f, vMax,
            uMax, vMax,
            uMax, 0f,
            0f, vMax,
            uMax, 0f,
            0f, 0f
        )
        return MeshData(p, n, 6, uvs = uvs)
    }

    fun createFloorQuad(
        uMin: Float = 0f,
        vMin: Float = 0f,
        uMax: Float = 1f,
        vMax: Float = 1f
    ): MeshData {
        val p = floatArrayOf(
            -0.5f, 0f,  0.5f,
             0.5f, 0f,  0.5f,
             0.5f, 0f, -0.5f,
            -0.5f, 0f,  0.5f,
             0.5f, 0f, -0.5f,
            -0.5f, 0f, -0.5f
        )
        val n = floatArrayOf(
            0f, 1f, 0f,
            0f, 1f, 0f,
            0f, 1f, 0f,
            0f, 1f, 0f,
            0f, 1f, 0f,
            0f, 1f, 0f
        )
        val uv = floatArrayOf(
            uMin, vMax,
            uMax, vMax,
            uMax, vMin,
            uMin, vMax,
            uMax, vMin,
            uMin, vMin
        )
        return MeshData(p, n, 6, uvs = uv)
    }

    fun createOctahedron(): MeshData {
        val top = floatArrayOf(0f, 0.8f, 0f)
        val bot = floatArrayOf(0f, -0.8f, 0f)
        val v0 = floatArrayOf(0.55f, 0f, 0f)
        val v1 = floatArrayOf(0f, 0f, 0.55f)
        val v2 = floatArrayOf(-0.55f, 0f, 0f)
        val v3 = floatArrayOf(0f, 0f, -0.55f)

        val verts = ArrayList<Float>(8 * 9)
        val norms = ArrayList<Float>(8 * 9)

        fun addTri(a: FloatArray, b: FloatArray, c: FloatArray) {
            verts.addAll(a.toList())
            verts.addAll(b.toList())
            verts.addAll(c.toList())
            val ux = b[0] - a[0]; val uy = b[1] - a[1]; val uz = b[2] - a[2]
            val vx = c[0] - a[0]; val vy = c[1] - a[1]; val vz = c[2] - a[2]
            var nx = uy * vz - uz * vy
            var ny = uz * vx - ux * vz
            var nz = ux * vy - uy * vx
            val len = kotlin.math.sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(0.0001f)
            nx /= len; ny /= len; nz /= len
            repeat(3) {
                norms.add(nx); norms.add(ny); norms.add(nz)
            }
        }

        addTri(top, v1, v0)
        addTri(top, v2, v1)
        addTri(top, v3, v2)
        addTri(top, v0, v3)
        addTri(bot, v0, v1)
        addTri(bot, v1, v2)
        addTri(bot, v2, v3)
        addTri(bot, v3, v0)

        return MeshData(verts.toFloatArray(), norms.toFloatArray(), 24)
    }

    fun createRing(innerRatio: Float, segments: Int = 36): MeshData {
        val verts = ArrayList<Float>(segments * 6 * 3)
        val norms = ArrayList<Float>(segments * 6 * 3)
        for (i in 0 until segments) {
            val a0 = (i.toFloat() / segments) * 2f * PI.toFloat()
            val a1 = ((i + 1).toFloat() / segments) * 2f * PI.toFloat()
            val c0 = cos(a0); val s0 = sin(a0)
            val c1 = cos(a1); val s1 = sin(a1)

            val ox0 = c0; val oz0 = s0
            val ox1 = c1; val oz1 = s1
            val ix0 = c0 * innerRatio; val iz0 = s0 * innerRatio
            val ix1 = c1 * innerRatio; val iz1 = s1 * innerRatio

            val triPts = floatArrayOf(
                ix0, 0f, iz0,  ox0, 0f, oz0,  ox1, 0f, oz1,
                ix0, 0f, iz0,  ox1, 0f, oz1,  ix1, 0f, iz1
            )
            for (v in triPts) verts.add(v)
            repeat(6) {
                norms.add(0f); norms.add(1f); norms.add(0f)
            }
        }
        return MeshData(verts.toFloatArray(), norms.toFloatArray(), segments * 6)
    }

    fun createGridLines(width: Float, depth: Float, step: Float, isMajor: Boolean): MeshData {
        val verts = ArrayList<Float>()
        val norms = ArrayList<Float>()
        val cols = (width / step).toInt()
        val rows = (depth / step).toInt()

        for (i in 0..cols) {
            val majorIdx = i % 4 == 0
            if (majorIdx != isMajor) continue
            val x = i * step
            verts.add(x); verts.add(0.02f); verts.add(0f)
            verts.add(x); verts.add(0.02f); verts.add(depth)
            repeat(2) { norms.add(0f); norms.add(1f); norms.add(0f) }
        }
        for (j in 0..rows) {
            val majorIdx = j % 4 == 0
            if (majorIdx != isMajor) continue
            val z = j * step
            verts.add(0f); verts.add(0.02f); verts.add(z)
            verts.add(width); verts.add(0.02f); verts.add(z)
            repeat(2) { norms.add(0f); norms.add(1f); norms.add(0f) }
        }
        return MeshData(
            verts.toFloatArray(),
            norms.toFloatArray(),
            verts.size / 3,
            drawMode = GLES20.GL_LINES
        )
    }

    fun createConeMesh(
        segments: Int = 8,
        uMin: Float = 0f,
        vMin: Float = 0f,
        uMax: Float = 1f,
        vMax: Float = 1f
    ): MeshData {
        val verts = ArrayList<Float>()
        val norms = ArrayList<Float>()
        val uvs = ArrayList<Float>()
        val uMid = (uMin + uMax) * 0.5f
        for (i in 0 until segments) {
            val a0 = (i.toFloat() / segments) * 2f * PI.toFloat()
            val a1 = ((i + 1).toFloat() / segments) * 2f * PI.toFloat()
            val x0 = cos(a0) * 0.5f; val z0 = sin(a0) * 0.5f
            val x1 = cos(a1) * 0.5f; val z1 = sin(a1) * 0.5f
            val mx = cos((a0 + a1) * 0.5f)
            val mz = sin((a0 + a1) * 0.5f)
            val u0 = uMin + (uMax - uMin) * (i.toFloat() / segments)
            val u1 = uMin + (uMax - uMin) * ((i + 1).toFloat() / segments)

            // Side triangle (base y=0 to apex y=1)
            verts.add(x0); verts.add(0f); verts.add(z0)
            verts.add(x1); verts.add(0f); verts.add(z1)
            verts.add(0f); verts.add(1f); verts.add(0f)
            repeat(3) { norms.add(mx); norms.add(0.45f); norms.add(mz) }
            uvs.add(u0); uvs.add(vMax)
            uvs.add(u1); uvs.add(vMax)
            uvs.add(uMid); uvs.add(vMin)

            // Base triangle
            verts.add(0f); verts.add(0f); verts.add(0f)
            verts.add(x1); verts.add(0f); verts.add(z1)
            verts.add(x0); verts.add(0f); verts.add(z0)
            repeat(3) { norms.add(0f); norms.add(-1f); norms.add(0f) }
            uvs.add(uMid); uvs.add(vMax)
            uvs.add(u1); uvs.add(vMax)
            uvs.add(u0); uvs.add(vMax)
        }
        return MeshData(verts.toFloatArray(), norms.toFloatArray(), verts.size / 3, uvs = uvs.toFloatArray())
    }

    fun createWingMesh(isLeft: Boolean): MeshData {
        // Wing extending along -X (left) or +X (right) with pivot at X = 0
        val dir = if (isLeft) -1f else 1f
        val p = if (isLeft) {
            floatArrayOf(
                0f, 0f, -0.35f,
                dir * 1.0f, 0f, -0.55f,
                dir * 1.0f, 0f, 0.45f,
                0f, 0f, -0.35f,
                dir * 1.0f, 0f, 0.45f,
                0f, 0f, 0.30f
            )
        } else {
            floatArrayOf(
                0f, 0f, -0.35f,
                dir * 1.0f, 0f, 0.45f,
                dir * 1.0f, 0f, -0.55f,
                0f, 0f, -0.35f,
                0f, 0f, 0.30f,
                dir * 1.0f, 0f, 0.45f
            )
        }
        val n = FloatArray(18) { idx -> if (idx % 3 == 1) 1f else 0f }
        return MeshData(p, n, 6)
    }

    fun createSpiderWebMesh(): MeshData {
        // Upright web in XY plane (from y=0 to y=2.2, x=-1 to +1)
        val verts = ArrayList<Float>()
        val norms = ArrayList<Float>()
        val cx = 0f
        val cy = 1.15f
        val spokes = 8
        for (i in 0 until spokes) {
            val a = (i.toFloat() / spokes) * 2f * PI.toFloat()
            val ex = cx + cos(a) * 1.0f
            val ey = cy + sin(a) * 1.05f
            verts.add(cx); verts.add(cy); verts.add(0f)
            verts.add(ex); verts.add(ey); verts.add(0f)
            repeat(2) { norms.add(0f); norms.add(0f); norms.add(1f) }
        }
        val rings = floatArrayOf(0.32f, 0.64f, 0.96f)
        for (r in rings) {
            for (i in 0 until spokes) {
                val a0 = (i.toFloat() / spokes) * 2f * PI.toFloat()
                val a1 = ((i + 1).toFloat() / spokes) * 2f * PI.toFloat()
                verts.add(cx + cos(a0) * r); verts.add(cy + sin(a0) * r * 1.05f); verts.add(0f)
                verts.add(cx + cos(a1) * r); verts.add(cy + sin(a1) * r * 1.05f); verts.add(0f)
                repeat(2) { norms.add(0f); norms.add(0f); norms.add(1f) }
            }
        }
        return MeshData(
            verts.toFloatArray(),
            norms.toFloatArray(),
            verts.size / 3,
            drawMode = GLES20.GL_LINES
        )
    }
}
