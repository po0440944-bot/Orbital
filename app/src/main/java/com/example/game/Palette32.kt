package com.example.game

/**
 * 31-slot stylized tonal color palette matching palette32_49313686.json & palette32_tone_67a3a2ba.png
 * (512 x 256 grid: 8 columns x 4 rows; each slot holds 3 vertical tonal bands).
 */
enum class Palette32Color(
    val index: Int,
    val slotName: String,
    val hex: String,
    val r: Int,
    val g: Int,
    val b: Int
) {
    CREAM(0, "cream", "#F3E9D6", 243, 233, 214),
    TEAL(1, "teal", "#4D9F94", 77, 159, 148),
    LIGHT_OCHRE(2, "light_ochre", "#D8BD72", 216, 189, 114),
    BAKED_BROWN(3, "baked_brown", "#95613B", 149, 97, 59),
    COFFEE(4, "coffee", "#4B3025", 75, 48, 37),
    WOOD(5, "wood", "#B58A58", 181, 138, 88),
    ACCENT_RED(6, "accent_red", "#D9573B", 217, 87, 59),
    METAL_GRAY(7, "metal_gray", "#879599", 135, 149, 153),
    MOSS(8, "moss", "#5C6A4C", 92, 106, 76),
    LEAF_GREEN(9, "leaf_green", "#7FA05A", 127, 160, 90),
    INDIGO(10, "indigo", "#3E5277", 62, 82, 119),
    PLUM(11, "plum", "#6B4A6B", 107, 74, 107),
    SAKURA(12, "sakura", "#E8A9A3", 232, 169, 163),
    SKIN(13, "skin", "#E2B48C", 226, 180, 140),
    STONE(14, "stone", "#A8A197", 168, 161, 151),
    IRON(15, "iron", "#34353A", 52, 53, 58),
    WHITE(16, "white", "#F8F8F4", 248, 248, 244),
    GOLD(17, "gold", "#D9A62E", 217, 166, 46),
    MINT(18, "mint", "#96CCBA", 150, 204, 186),
    PINE(19, "pine", "#2E6B4B", 46, 107, 75),
    SALMON(20, "salmon", "#EE8450", 238, 132, 80),
    TUNA(21, "tuna", "#B23A3F", 178, 58, 63),
    NORI(22, "nori", "#1F2B24", 31, 43, 36),
    CYAN(23, "cyan", "#5BB8D6", 91, 184, 214),
    SKIN_SHADE(24, "skin_shade", "#C48E6A", 196, 142, 106),
    KON_DARK(25, "kon_dark", "#2B3448", 43, 52, 72),
    OLD_GOLD(26, "old_gold", "#9A8452", 154, 132, 82),
    SLATE(27, "slate", "#5E5B57", 94, 91, 87),
    SIGNAL_GREEN(28, "signal_green", "#00B39A", 0, 179, 154),
    SIGNAL_AMBER(29, "signal_amber", "#FFB000", 255, 176, 0),
    SIGNAL_RED(30, "signal_red", "#FF1A0A", 255, 26, 10);

    data class UvBounds(
        val uMin: Float,
        val vMin: Float,
        val uMax: Float,
        val vMax: Float
    )

    /**
     * UV center matching palette32_49313686.json convention (V=1 at top row, V=0 at bottom row).
     */
    fun jsonUvCenter(): Pair<Float, Float> {
        val col = index % 8
        val row = index / 8
        val u = (col + 0.5f) / 8f
        val v = 1f - (row + 0.5f) / 4f
        return u to v
    }

    /**
     * UV bounds for OpenGL Bitmap upload (V=0 at top row, V=1 at bottom row), inset to prevent
     * bilinear bleeding across adjacent 8x4 cells in palette32_tone.
     */
    fun toneUvBounds(): UvBounds {
        val col = index % 8
        val row = index / 8
        val padU = 0.015f
        val padV = 0.018f
        return UvBounds(
            uMin = col / 8f + padU,
            vMin = row / 4f + padV,
            uMax = (col + 1) / 8f - padU,
            vMax = (row + 1) / 4f - padV
        )
    }

    companion object {
        const val USED_SLOTS = 31

        fun bySlotName(name: String): Palette32Color? =
            entries.firstOrNull { it.slotName == name }
    }
}

internal fun OrbitalMeshes.createPaletteCube(color: Palette32Color): MeshData {
    val b = color.toneUvBounds()
    return createUnitCube(uMin = b.uMin, vMin = b.vMin, uMax = b.uMax, vMax = b.vMax)
}
