package com.example.game

import androidx.compose.runtime.Immutable

enum class InsectLocomotion {
    FLUTTER,
    HOVER_FAST,
    NOCTURNAL_BLINK,
    CRAWL,
    HOP,
    SLITHER
}

enum class InsectSpecies(
    val assetId: String,
    val displayName: String,
    val sizeCm: String,
    val tris: Int,
    val primaryColor: Triple<Float, Float, Float>,
    val accentColor: Triple<Float, Float, Float>,
    val locomotion: InsectLocomotion,
    val visualScale: Float
) {
    ANT(
        "shima_ant_01", "Hormiga", "2 x 4 x 1 cm", 284,
        Triple(0.24f, 0.14f, 0.10f), Triple(0.42f, 0.24f, 0.16f),
        InsectLocomotion.CRAWL, 0.42f
    ),
    ANT_LEAFCUTTER(
        "shima_ant_leafcutter_01", "Hormiga Cortahojas", "2 x 4 x 3 cm", 304,
        Triple(0.32f, 0.16f, 0.10f), Triple(0.22f, 0.78f, 0.32f),
        InsectLocomotion.CRAWL, 0.46f
    ),
    BEE(
        "shima_bee_01", "Abeja", "5 x 4 x 2 cm", 422,
        Triple(0.98f, 0.78f, 0.12f), Triple(0.16f, 0.14f, 0.12f),
        InsectLocomotion.HOVER_FAST, 0.50f
    ),
    BEETLE_RHINO(
        "shima_beetle_rhino_01", "Escarabajo Rinoceronte", "6 x 14 x 7 cm", 600,
        Triple(0.28f, 0.18f, 0.14f), Triple(0.48f, 0.30f, 0.20f),
        InsectLocomotion.CRAWL, 0.68f
    ),
    BEETLE_STAG(
        "shima_beetle_stag_01", "Escarabajo Ciervo", "5 x 12 x 2 cm", 604,
        Triple(0.18f, 0.14f, 0.20f), Triple(0.62f, 0.32f, 0.16f),
        InsectLocomotion.CRAWL, 0.66f
    ),
    BUTTERFLY_BLUE(
        "shima_butterfly_blue_01", "Mariposa Azul", "15 x 10 x 2 cm", 656,
        Triple(0.18f, 0.68f, 0.98f), Triple(0.08f, 0.25f, 0.58f),
        InsectLocomotion.FLUTTER, 0.72f
    ),
    BUTTERFLY_ORANGE(
        "shima_butterfly_orange_01", "Mariposa Monarca", "10 x 7 x 1 cm", 752,
        Triple(0.98f, 0.52f, 0.14f), Triple(0.16f, 0.14f, 0.14f),
        InsectLocomotion.FLUTTER, 0.62f
    ),
    BUTTERFLY_SWALLOWTAIL(
        "shima_butterfly_swallowtail_01", "Mariposa Cola de Golondrina", "11 x 10 x 1 cm", 704,
        Triple(0.96f, 0.86f, 0.26f), Triple(0.15f, 0.16f, 0.22f),
        InsectLocomotion.FLUTTER, 0.68f
    ),
    BUTTERFLY_WHITE(
        "shima_butterfly_white_01", "Mariposa Blanca", "6 x 4 x 1 cm", 560,
        Triple(0.95f, 0.97f, 1.00f), Triple(0.68f, 0.78f, 0.84f),
        InsectLocomotion.FLUTTER, 0.54f
    ),
    BUTTERFLY_YELLOW(
        "shima_butterfly_yellow_01", "Mariposa Amarilla", "7 x 5 x 1 cm", 608,
        Triple(0.98f, 0.88f, 0.20f), Triple(0.88f, 0.62f, 0.12f),
        InsectLocomotion.FLUTTER, 0.58f
    ),
    CATERPILLAR(
        "shima_caterpillar_01", "Oruga", "1 x 8 x 2 cm", 704,
        Triple(0.40f, 0.85f, 0.30f), Triple(0.95f, 0.80f, 0.22f),
        InsectLocomotion.SLITHER, 0.55f
    ),
    CICADA(
        "shima_cicada_01", "Cigarra", "3 x 7 x 2 cm", 380,
        Triple(0.38f, 0.56f, 0.32f), Triple(0.75f, 0.88f, 0.70f),
        InsectLocomotion.HOVER_FAST, 0.52f
    ),
    DRAGONFLY_BLUE(
        "shima_dragonfly_blue_01", "Libélula Azul", "17 x 10 x 2 cm", 586,
        Triple(0.14f, 0.78f, 0.95f), Triple(0.78f, 0.95f, 1.00f),
        InsectLocomotion.HOVER_FAST, 0.74f
    ),
    DRAGONFLY_RED(
        "shima_dragonfly_red_01", "Libélula Roja", "15 x 9 x 2 cm", 586,
        Triple(0.94f, 0.28f, 0.30f), Triple(0.98f, 0.78f, 0.76f),
        InsectLocomotion.HOVER_FAST, 0.70f
    ),
    FIREFLY(
        "shima_firefly_01", "Luciérnaga", "2 x 4 x 1 cm", 580,
        Triple(0.24f, 0.28f, 0.32f), Triple(0.80f, 1.00f, 0.28f),
        InsectLocomotion.NOCTURNAL_BLINK, 0.50f
    ),
    GRASSHOPPER(
        "shima_grasshopper_01", "Saltamontes", "3 x 9 x 3 cm", 322,
        Triple(0.36f, 0.78f, 0.24f), Triple(0.62f, 0.90f, 0.34f),
        InsectLocomotion.HOP, 0.58f
    ),
    LADYBUG(
        "shima_ladybug_01", "Mariquita", "2 x 3 x 1 cm", 675,
        Triple(0.94f, 0.18f, 0.20f), Triple(0.12f, 0.12f, 0.14f),
        InsectLocomotion.CRAWL, 0.48f
    ),
    MANTIS(
        "shima_mantis_01", "Mantis Religiosa", "6 x 10 x 7 cm", 436,
        Triple(0.32f, 0.82f, 0.38f), Triple(0.76f, 0.96f, 0.52f),
        InsectLocomotion.CRAWL, 0.66f
    ),
    MOTH_MOON(
        "shima_moth_moon_01", "Polilla Luna", "18 x 9 x 2 cm", 656,
        Triple(0.58f, 0.95f, 0.74f), Triple(0.90f, 0.98f, 0.82f),
        InsectLocomotion.NOCTURNAL_BLINK, 0.76f
    ),
    SNAIL(
        "shima_snail_01", "Caracol", "2 x 9 x 5 cm", 510,
        Triple(0.76f, 0.62f, 0.44f), Triple(0.62f, 0.36f, 0.22f),
        InsectLocomotion.SLITHER, 0.56f
    ),
    SPIDER(
        "shima_spider_01", "Araña", "11 x 12 x 3 cm", 316,
        Triple(0.20f, 0.18f, 0.24f), Triple(0.86f, 0.32f, 0.26f),
        InsectLocomotion.CRAWL, 0.60f
    )
}

@Immutable
data class LodSpec(
    val lod0: Int,
    val lod1: Int?,
    val lod2: Int?,
    val note: String? = null
)

enum class LodLevel {
    LOD0,
    LOD1,
    LOD2
}

enum class NaturePropType(
    val assetId: String,
    val displayName: String,
    val sizeCm: String,
    val tris: Int,
    val behaviorNote: String,
    val lodSpec: LodSpec? = null
) {
    ANTHILL(
        "shima_anthill_01", "Hormiguero", "115 x 105 x 35 cm", 658,
        "Refugio terrestre con hormigas patrullando"
    ),
    SPIDER_WEB(
        "shima_spider_web_01", "Telaraña", "196 x 126 x 240 cm", 2022,
        "Se rasga al caminar a través de ella",
        LodSpec(2022, null, null, "Sin LOD: mantiene detalle de malla")
    ),
    TERMITE_MOUND(
        "shima_termite_mound_01", "Termitero", "160 x 150 x 245 cm", 404,
        "Montículo tropical alto"
    ),
    BUSH_BOUGAINVILLEA(
        "shima_bush_bougainvillea_01", "Arbusto Buganvilla", "254 x 258 x 183 cm", 2648,
        "Hojas se mecen con el viento (±2°)",
        LodSpec(2648, 946, 484)
    ),
    BUSH_HIBISCUS_RED(
        "shima_bush_hibiscus_red_01", "Arbusto Hibisco Rojo", "163 x 187 x 172 cm", 2256,
        "Flores rojas y follaje con viento (±2°)",
        LodSpec(2256, 817, 413)
    ),
    PALM_COCONUT_A(
        "shima_palm_coconut_a_01", "Palmera Cocotero A", "856 x 853 x 1221 cm", 1914,
        "Copa se mece (±4°) y suelta 5 cocos al sacudirla",
        LodSpec(1914, 756, 426)
    ),
    PALM_COCONUT_B(
        "shima_palm_coconut_b_01", "Palmera Cocotero B", "855 x 931 x 1551 cm", 2098,
        "Palmera alta con 5 cocos desprendibles",
        LodSpec(2098, 824, 459)
    ),
    PLANT_BEACH_GRASS(
        "shima_plant_beach_grass_01", "Pasto de Playa", "143 x 167 x 52 cm", 842,
        "Pasto costero con brisa (±2°)"
    ),
    PLANT_FLOWER_PATCH(
        "shima_plant_flower_patch_a_01", "Parche de Flores", "165 x 149 x 44 cm", 1178,
        "Atrae mariposas y abejas",
        LodSpec(1178, null, null, "Sin LOD: conserva detalle floral")
    ),
    PLANT_JUNGLE_GRASS(
        "shima_plant_jungle_grass_01", "Helecho de Jungla", "212 x 219 x 112 cm", 962,
        "Vegetación densa tropical (±2°)"
    ),
    TREE_DOME_A(
        "shima_tree_dome_a_01", "Árbol Domo", "1084 x 1065 x 1422 cm", 2506,
        "Copa amplia sombreada (±4°)",
        LodSpec(2506, 1048, 620)
    ),
    BIOME_OAK_A(
        "oak_a", "Roble (Bosque)", "4.2 x 4.2 x 5.6 m", 320,
        "Colores planos sin textura • Escala 1m • Viento suave",
        LodSpec(320, 180, 96)
    ),
    BIOME_PINE_A(
        "pine_a", "Pino (Bosque)", "3.0 x 3.0 x 6.2 m", 240,
        "Pino cónico de colores planos • Origen base centro",
        LodSpec(240, 140, 72)
    ),
    BIOME_BUSH_A(
        "bush_a", "Arbusto Silvestre", "1.8 x 1.8 x 1.3 m", 148,
        "Arbusto low-poly con follaje plano y mecido",
        LodSpec(148, 84, 48)
    ),
    BIOME_FLOWERS_RED(
        "flowers_red", "Flores Rojas", "1.2 x 1.2 x 0.55 m", 112,
        "Flores carmesí planas de bosque y pradera"
    ),
    BIOME_MUSHROOM_RED(
        "mushroom_red", "Hongo Rojo", "0.75 x 0.75 x 0.72 m", 96,
        "Hongo de sombrero rojo y tallo marfil"
    ),
    BIOME_ROCK_B(
        "rock_b", "Roca de Bioma", "2.4 x 2.1 x 1.6 m", 124,
        "Roca facetada multifaceta para todos los biomas"
    ),
    BIOME_PALM_A(
        "palm_a", "Palmera Jungla", "4.6 x 4.6 x 6.4 m", 280,
        "Palmera tropical de jungla • Colores planos",
        LodSpec(280, 160, 88)
    ),
    BIOME_SNOWY_PINE_A(
        "snowy_pine_a", "Pino Nevado", "3.2 x 3.2 x 6.5 m", 276,
        "Bioma Invierno • Pino cubierto de nieve plana",
        LodSpec(276, 160, 84)
    ),
    BIOME_SAGUARO_A(
        "saguaro_a", "Cactus Saguaro", "2.0 x 1.2 x 4.4 m", 192,
        "Bioma Desierto • Cactus columnar con brazos"
    ),
    BIOME_TILE_GRASS(
        "tile_grass", "Baldosa Césped 8x8 m", "8.0 x 8.0 x 0.12 m", 64,
        "Mosaico de suelo 8x8 m con bordes a altura 0"
    );

    fun selectLod(distanceToCamera: Float): LodLevel {
        val spec = lodSpec ?: return LodLevel.LOD0
        if (spec.lod1 == null) return LodLevel.LOD0
        return when {
            distanceToCamera >= 34f && spec.lod2 != null -> LodLevel.LOD2
            distanceToCamera >= 20f -> LodLevel.LOD1
            else -> LodLevel.LOD0
        }
    }
}

@Immutable
data class InsectState(
    val id: String,
    val species: InsectSpecies,
    val x: Float,
    val z: Float,
    val homeX: Float,
    val homeZ: Float,
    val orbitRadius: Float,
    val phase: Float,
    val rotY: Float = 0f,
    val hoverY: Float = 0.2f
)

@Immutable
data class NaturePropState(
    val id: String,
    val type: NaturePropType,
    val x: Float,
    val z: Float,
    val rotY: Float = 0f,
    val scale: Float = 1f,
    val swayPhase: Float = 0f,
    val isTorn: Boolean = false,
    val coconutsDropped: Boolean = false,
    val coconutDropTimer: Float = 0f
)

object ShimaLevelBuilder {

    fun buildBioDomoLevel(): LevelDefinition = LevelDefinition(
        number = 5,
        name = "Bio-Domo Shima",
        subtitle = "5 Núcleos • 21 Insectos e Isla",
        worldWidth = 92f,
        worldHeight = 56f,
        spawnX = 8f,
        spawnZ = 28f,
        orbitSeconds = 210f,
        isTropicalBioDome = true,
        walls = listOf(
            // Perimeter dome glass-steel walls
            WallDef(46f, 0.5f, 92f, 1f),
            WallDef(46f, 55.5f, 92f, 1f),
            WallDef(0.5f, 28f, 1f, 56f),
            WallDef(91.5f, 28f, 1f, 56f),
            // Bio-sector dividers with wide open natural passages
            WallDef(18f, 11f, 1f, 20f),
            WallDef(18f, 45f, 1f, 20f),
            WallDef(38f, 8f, 1f, 14f),
            WallDef(38f, 28f, 1f, 12f),
            WallDef(38f, 48f, 1f, 14f),
            WallDef(62f, 10f, 1f, 18f),
            WallDef(62f, 46f, 1f, 18f),
            WallDef(50f, 19f, 14f, 1f),
            WallDef(50f, 37f, 14f, 1f),
            WallDef(77f, 28f, 1f, 18f)
        ),
        doors = listOf(
            DoorState("D1", "Esclusa Botánica", 18f, 28f, 1f, 14f, isOpen = true),
            DoorState("D2", "Paso Mariposa", 38f, 18.5f, 1f, 7f, isOpen = false),
            DoorState("D3", "Paso Luciérnaga", 38f, 37.5f, 1f, 7f, isOpen = false),
            DoorState("D4", "Arco Selva", 62f, 28f, 1f, 18f, isOpen = false)
        ),
        turrets = listOf(
            TurretState("T1", "Torreta Playa", 28f, 16f, 11f, active = true, fireCooldown = 1.9f),
            TurretState("T2", "Torreta Jungla", 50f, 46f, 11.5f, active = true, fireCooldown = 1.8f),
            TurretState("T3", "Torreta Cumbre", 72f, 14f, 12f, active = true, fireCooldown = 1.7f),
            TurretState("T4", "Torreta Domo", 83f, 42f, 12f, active = true, fireCooldown = 1.7f)
        ),
        drones = listOf(
            DroneState("DR1", 25f, 36f, 23f, 36f, 34f, 36f),
            DroneState("DR2", 45f, 28f, 43f, 28f, 57f, 28f),
            DroneState("DR3", 68f, 20f, 67f, 16f, 67f, 40f),
            DroneState("DR4", 84f, 18f, 84f, 12f, 84f, 44f)
        ),
        cores = listOf(
            CoreState("C1", "Núcleo Coral", 28f, 8f),
            CoreState("C2", "Núcleo Hibisco", 28f, 48f),
            CoreState("C3", "Núcleo Jungla", 50f, 28f),
            CoreState("C4", "Núcleo Palmera", 72f, 48f),
            CoreState("C5", "Núcleo Shima", 85f, 28f)
        ),
        allies = listOf(
            AllyState("A1", "Vega-1", 6.2f, 24.5f, offsetX = -2.2f, offsetZ = -2.4f),
            AllyState("A2", "Kael-2", 6.2f, 31.5f, offsetX = -2.2f, offsetZ = 2.4f)
        ),
        natureProps = buildShimaProps(),
        insects = buildAll21Insects()
    )

    fun stationBioPropsForLevel(levelNumber: Int): List<NaturePropState> = when (levelNumber) {
        1 -> listOf(
            NaturePropState("P_L1_1", NaturePropType.PLANT_FLOWER_PATCH, 12f, 14f, swayPhase = 0.2f),
            NaturePropState("P_L1_2", NaturePropType.BUSH_HIBISCUS_RED, 22f, 10f, swayPhase = 1.1f),
            NaturePropState("P_L1_3", NaturePropType.SPIDER_WEB, 56f, 23f, swayPhase = 0.4f)
        )
        2 -> listOf(
            NaturePropState("P_L2_1", NaturePropType.PLANT_JUNGLE_GRASS, 13f, 18f, swayPhase = 0.5f),
            NaturePropState("P_L2_2", NaturePropType.BUSH_BOUGAINVILLEA, 44f, 10f, swayPhase = 1.8f),
            NaturePropState("P_L2_3", NaturePropType.SPIDER_WEB, 54f, 23f, swayPhase = 0.9f)
        )
        3 -> listOf(
            NaturePropState("P_L3_1", NaturePropType.PALM_COCONUT_A, 12f, 10f, scale = 0.55f, swayPhase = 0.3f),
            NaturePropState("P_L3_2", NaturePropType.ANTHILL, 36f, 10f, swayPhase = 0.1f),
            NaturePropState("P_L3_3", NaturePropType.PLANT_FLOWER_PATCH, 48f, 25f, swayPhase = 1.4f)
        )
        4 -> listOf(
            NaturePropState("P_L4_1", NaturePropType.BUSH_BOUGAINVILLEA, 12f, 40f, swayPhase = 0.7f),
            NaturePropState("P_L4_2", NaturePropType.TERMITE_MOUND, 44f, 10f, swayPhase = 0.2f),
            NaturePropState("P_L4_3", NaturePropType.SPIDER_WEB, 50f, 26f, swayPhase = 1.2f)
        )
        else -> emptyList()
    }

    fun stationInsectsForLevel(levelNumber: Int): List<InsectState> = when (levelNumber) {
        1 -> listOf(
            InsectState("I_L1_1", InsectSpecies.BUTTERFLY_BLUE, 12f, 14f, 12f, 14f, 2.2f, 0.4f),
            InsectState("I_L1_2", InsectSpecies.FIREFLY, 22f, 10f, 22f, 10f, 2.8f, 1.5f),
            InsectState("I_L1_3", InsectSpecies.SPIDER, 54f, 23f, 54f, 23f, 1.6f, 2.1f)
        )
        2 -> listOf(
            InsectState("I_L2_1", InsectSpecies.MOTH_MOON, 44f, 10f, 44f, 10f, 2.6f, 0.8f),
            InsectState("I_L2_2", InsectSpecies.DRAGONFLY_BLUE, 34f, 23f, 34f, 23f, 3.0f, 1.9f),
            InsectState("I_L2_3", InsectSpecies.LADYBUG, 13f, 18f, 13f, 18f, 1.5f, 0.3f)
        )
        3 -> listOf(
            InsectState("I_L3_1", InsectSpecies.ANT_LEAFCUTTER, 36f, 10f, 36f, 10f, 2.0f, 0.5f),
            InsectState("I_L3_2", InsectSpecies.BEE, 48f, 25f, 48f, 25f, 2.4f, 1.2f),
            InsectState("I_L3_3", InsectSpecies.FIREFLY, 12f, 10f, 12f, 10f, 2.2f, 2.7f)
        )
        4 -> listOf(
            InsectState("I_L4_1", InsectSpecies.BUTTERFLY_ORANGE, 12f, 40f, 12f, 40f, 2.4f, 0.9f),
            InsectState("I_L4_2", InsectSpecies.BEETLE_RHINO, 44f, 10f, 44f, 10f, 1.8f, 1.6f),
            InsectState("I_L4_3", InsectSpecies.DRAGONFLY_RED, 59f, 26f, 59f, 26f, 3.0f, 2.3f)
        )
        else -> emptyList()
    }

    private fun buildShimaProps(): List<NaturePropState> = listOf(
        // Palms (A & B) with shaking/dropping coconuts
        NaturePropState("SP_PALM_A1", NaturePropType.PALM_COCONUT_A, 13f, 14f, rotY = 0.4f, scale = 0.58f, swayPhase = 0.2f),
        NaturePropState("SP_PALM_B1", NaturePropType.PALM_COCONUT_B, 14f, 42f, rotY = 1.9f, scale = 0.54f, swayPhase = 1.4f),
        NaturePropState("SP_PALM_A2", NaturePropType.PALM_COCONUT_A, 70f, 36f, rotY = 2.6f, scale = 0.58f, swayPhase = 2.3f),
        NaturePropState("SP_PALM_B2", NaturePropType.PALM_COCONUT_B, 83f, 12f, rotY = 0.9f, scale = 0.56f, swayPhase = 3.1f),

        // Dome Trees
        NaturePropState("SP_TREE_1", NaturePropType.TREE_DOME_A, 46f, 10f, scale = 0.56f, swayPhase = 0.8f),
        NaturePropState("SP_TREE_2", NaturePropType.TREE_DOME_A, 69f, 46f, scale = 0.56f, swayPhase = 2.1f),

        // Tearable Spider Webs across jungle corridors
        NaturePropState("SP_WEB_1", NaturePropType.SPIDER_WEB, 38f, 18.5f, rotY = 1.57f, scale = 1.0f, swayPhase = 0.5f),
        NaturePropState("SP_WEB_2", NaturePropType.SPIDER_WEB, 62f, 28f, rotY = 1.57f, scale = 1.05f, swayPhase = 1.6f),

        // Anthills & Termite Mounds
        NaturePropState("SP_ANTHILL_1", NaturePropType.ANTHILL, 23f, 22f, scale = 1.15f, swayPhase = 0.1f),
        NaturePropState("SP_TERMITE_1", NaturePropType.TERMITE_MOUND, 55f, 45f, scale = 0.95f, swayPhase = 0.3f),

        // Bushes (Bougainvillea & Red Hibiscus)
        NaturePropState("SP_BOUG_1", NaturePropType.BUSH_BOUGAINVILLEA, 24f, 12f, scale = 0.95f, swayPhase = 0.4f),
        NaturePropState("SP_BOUG_2", NaturePropType.BUSH_BOUGAINVILLEA, 57f, 12f, scale = 0.95f, swayPhase = 1.7f),
        NaturePropState("SP_HIB_1", NaturePropType.BUSH_HIBISCUS_RED, 25f, 45f, scale = 0.95f, swayPhase = 0.9f),
        NaturePropState("SP_HIB_2", NaturePropType.BUSH_HIBISCUS_RED, 74f, 24f, scale = 0.95f, swayPhase = 2.4f),

        // Flower Patches, Beach Grass & Jungle Grass
        NaturePropState("SP_FLOWERS_1", NaturePropType.PLANT_FLOWER_PATCH, 12f, 22f, scale = 1.15f, swayPhase = 0.3f),
        NaturePropState("SP_FLOWERS_2", NaturePropType.PLANT_FLOWER_PATCH, 32f, 28f, scale = 1.15f, swayPhase = 1.1f),
        NaturePropState("SP_FLOWERS_3", NaturePropType.PLANT_FLOWER_PATCH, 48f, 25f, scale = 1.15f, swayPhase = 2.0f),
        NaturePropState("SP_BGRASS_1", NaturePropType.PLANT_BEACH_GRASS, 10f, 34f, scale = 1.15f, swayPhase = 0.6f),
        NaturePropState("SP_BGRASS_2", NaturePropType.PLANT_BEACH_GRASS, 21f, 32f, scale = 1.15f, swayPhase = 1.5f),
        NaturePropState("SP_JGRASS_1", NaturePropType.PLANT_JUNGLE_GRASS, 43f, 42f, scale = 1.15f, swayPhase = 0.7f),
        NaturePropState("SP_JGRASS_2", NaturePropType.PLANT_JUNGLE_GRASS, 66f, 28f, scale = 1.15f, swayPhase = 2.2f),

        // Low Poly Nature Biomes accents integrated in Bio-Domo
        NaturePropState("SP_BIOME_OAK", NaturePropType.BIOME_OAK_A, 30f, 10f, scale = 0.9f, swayPhase = 0.5f),
        NaturePropState("SP_BIOME_ROCK", NaturePropType.BIOME_ROCK_B, 52f, 14f, rotY = 0.8f, scale = 0.9f),
        NaturePropState("SP_BIOME_MUSH", NaturePropType.BIOME_MUSHROOM_RED, 44f, 13f, scale = 1.2f),
        NaturePropState("SP_BIOME_FRED", NaturePropType.BIOME_FLOWERS_RED, 22f, 25f, scale = 1.1f, swayPhase = 1.1f)
    )

    fun buildMultiBiomeLevel(): LevelDefinition {
        val props = mutableListOf<NaturePropState>()
        // 8 x 8 m ground tiles (tile_grass) across Forest & Jungle zones
        var tileIdx = 1
        for (gx in listOf(12f, 20f, 28f, 36f, 44f, 52f)) {
            for (gz in listOf(10f, 18f, 26f, 34f, 42f)) {
                props.add(
                    NaturePropState(
                        id = "TILE_${tileIdx++}",
                        type = NaturePropType.BIOME_TILE_GRASS,
                        x = gx,
                        z = gz,
                        scale = 1.0f
                    )
                )
            }
        }
        // Forest Biome (Northwest & Center-West): oak_a, pine_a, bush_a, flowers_red, mushroom_red, rock_b
        props.addAll(
            listOf(
                NaturePropState("BM_OAK_1", NaturePropType.BIOME_OAK_A, 14f, 10f, scale = 1.0f, swayPhase = 0.2f),
                NaturePropState("BM_OAK_2", NaturePropType.BIOME_OAK_A, 30f, 13f, rotY = 1.1f, scale = 0.95f, swayPhase = 1.3f),
                NaturePropState("BM_PINE_1", NaturePropType.BIOME_PINE_A, 22f, 8f, scale = 1.0f, swayPhase = 0.7f),
                NaturePropState("BM_PINE_2", NaturePropType.BIOME_PINE_A, 42f, 11f, rotY = 0.5f, scale = 1.05f, swayPhase = 1.9f),
                NaturePropState("BM_BUSH_1", NaturePropType.BIOME_BUSH_A, 15f, 19f, scale = 1.0f, swayPhase = 0.4f),
                NaturePropState("BM_BUSH_2", NaturePropType.BIOME_BUSH_A, 27f, 21f, rotY = 1.6f, scale = 1.1f, swayPhase = 1.5f),
                NaturePropState("BM_FRED_1", NaturePropType.BIOME_FLOWERS_RED, 13f, 22f, scale = 1.1f, swayPhase = 0.6f),
                NaturePropState("BM_FRED_2", NaturePropType.BIOME_FLOWERS_RED, 34f, 16f, scale = 1.15f, swayPhase = 1.8f),
                NaturePropState("BM_MUSH_1", NaturePropType.BIOME_MUSHROOM_RED, 17f, 12f, scale = 1.35f),
                NaturePropState("BM_MUSH_2", NaturePropType.BIOME_MUSHROOM_RED, 32f, 11f, rotY = 0.9f, scale = 1.25f),
                NaturePropState("BM_ROCK_1", NaturePropType.BIOME_ROCK_B, 24f, 16f, rotY = 0.4f, scale = 1.0f)
            )
        )
        // Jungle Biome (Southwest): palm_a, bush_a, flowers_red, rock_b
        props.addAll(
            listOf(
                NaturePropState("BM_PALM_1", NaturePropType.BIOME_PALM_A, 14f, 44f, rotY = 0.3f, scale = 1.0f, swayPhase = 0.5f),
                NaturePropState("BM_PALM_2", NaturePropType.BIOME_PALM_A, 29f, 46f, rotY = 2.0f, scale = 1.05f, swayPhase = 1.7f),
                NaturePropState("BM_PALM_3", NaturePropType.BIOME_PALM_A, 46f, 40f, rotY = 1.1f, scale = 0.95f, swayPhase = 2.4f),
                NaturePropState("BM_BUSH_3", NaturePropType.BIOME_BUSH_A, 21f, 38f, scale = 1.15f, swayPhase = 0.9f),
                NaturePropState("BM_FRED_3", NaturePropType.BIOME_FLOWERS_RED, 23f, 43f, scale = 1.2f, swayPhase = 1.2f),
                NaturePropState("BM_ROCK_2", NaturePropType.BIOME_ROCK_B, 34f, 40f, rotY = 1.8f, scale = 1.1f)
            )
        )
        // Winter Biome (Northeast): snowy_pine_a, rock_b
        props.addAll(
            listOf(
                NaturePropState("BM_SPINE_1", NaturePropType.BIOME_SNOWY_PINE_A, 66f, 9f, scale = 1.05f, swayPhase = 0.3f),
                NaturePropState("BM_SPINE_2", NaturePropType.BIOME_SNOWY_PINE_A, 76f, 14f, rotY = 1.2f, scale = 1.0f, swayPhase = 1.4f),
                NaturePropState("BM_SPINE_3", NaturePropType.BIOME_SNOWY_PINE_A, 87f, 10f, rotY = 2.4f, scale = 1.1f, swayPhase = 2.1f),
                NaturePropState("BM_ROCK_3", NaturePropType.BIOME_ROCK_B, 72f, 19f, rotY = 0.7f, scale = 1.15f)
            )
        )
        // Desert Biome (Southeast): saguaro_a, rock_b
        props.addAll(
            listOf(
                NaturePropState("BM_SAG_1", NaturePropType.BIOME_SAGUARO_A, 67f, 45f, rotY = 0.2f, scale = 1.05f, swayPhase = 0.5f),
                NaturePropState("BM_SAG_2", NaturePropType.BIOME_SAGUARO_A, 78f, 39f, rotY = 1.5f, scale = 1.0f, swayPhase = 1.1f),
                NaturePropState("BM_SAG_3", NaturePropType.BIOME_SAGUARO_A, 88f, 46f, rotY = 2.6f, scale = 1.1f, swayPhase = 1.8f),
                NaturePropState("BM_ROCK_4", NaturePropType.BIOME_ROCK_B, 83f, 28f, rotY = 2.1f, scale = 1.0f)
            )
        )

        return LevelDefinition(
            number = 6,
            name = "Biomas Naturales",
            subtitle = "5 Núcleos • 4 Biomas (10 modelos)",
            worldWidth = 96f,
            worldHeight = 56f,
            spawnX = 7f,
            spawnZ = 28f,
            orbitSeconds = 220f,
            isTropicalBioDome = true,
            walls = listOf(
                WallDef(48f, 0.5f, 96f, 1f),
                WallDef(48f, 55.5f, 96f, 1f),
                WallDef(0.5f, 28f, 1f, 56f),
                WallDef(95.5f, 28f, 1f, 56f),
                WallDef(19f, 11f, 1f, 20f),
                WallDef(19f, 45f, 1f, 20f),
                WallDef(39f, 10f, 1f, 18f),
                WallDef(39f, 46f, 1f, 18f),
                WallDef(59f, 12f, 1f, 22f),
                WallDef(59f, 44f, 1f, 22f),
                WallDef(77f, 28f, 1f, 18f)
            ),
            doors = listOf(
                DoorState("D1", "Portal Bosque", 19f, 28f, 1f, 14f, isOpen = true),
                DoorState("D2", "Senda Roble", 39f, 28f, 1f, 18f, isOpen = false),
                DoorState("D3", "Paso Glaciar-Desierto", 59f, 28f, 1f, 10f, isOpen = false),
                DoorState("D4", "Bóveda Bioma", 77f, 12f, 1f, 14f, isOpen = false)
            ),
            turrets = listOf(
                TurretState("T1", "Torreta Bosque", 28f, 16f, 11f, active = true, fireCooldown = 1.8f),
                TurretState("T2", "Torreta Jungla", 29f, 41f, 11f, active = true, fireCooldown = 1.8f),
                TurretState("T3", "Torreta Invierno", 72f, 13f, 12f, active = true, fireCooldown = 1.7f),
                TurretState("T4", "Torreta Desierto", 72f, 43f, 12f, active = true, fireCooldown = 1.7f)
            ),
            drones = listOf(
                DroneState("DR1", 26f, 28f, 24f, 28f, 35f, 28f),
                DroneState("DR2", 49f, 18f, 48f, 14f, 48f, 42f),
                DroneState("DR3", 68f, 28f, 65f, 28f, 74f, 28f),
                DroneState("DR4", 88f, 20f, 88f, 12f, 88f, 44f)
            ),
            cores = listOf(
                CoreState("C1", "Núcleo Bosque", 28f, 9f),
                CoreState("C2", "Núcleo Jungla", 29f, 48f),
                CoreState("C3", "Núcleo Pradera", 49f, 28f),
                CoreState("C4", "Núcleo Invierno", 85f, 12f),
                CoreState("C5", "Núcleo Desierto", 85f, 44f)
            ),
            allies = listOf(
                AllyState("A1", "Vega-1", 5.5f, 24.5f, offsetX = -2.2f, offsetZ = -2.4f),
                AllyState("A2", "Kael-2", 5.5f, 31.5f, offsetX = -2.2f, offsetZ = 2.4f)
            ),
            natureProps = props,
            insects = listOf(
                InsectState("BM_IN_1", InsectSpecies.BUTTERFLY_BLUE, 13f, 22f, 13f, 22f, 2.4f, 0.2f),
                InsectState("BM_IN_2", InsectSpecies.LADYBUG, 17f, 12f, 17f, 12f, 1.8f, 1.1f),
                InsectState("BM_IN_3", InsectSpecies.BEE, 34f, 16f, 34f, 16f, 2.5f, 0.7f),
                InsectState("BM_IN_4", InsectSpecies.MOTH_MOON, 76f, 14f, 76f, 14f, 3.0f, 1.6f),
                InsectState("BM_IN_5", InsectSpecies.BEETLE_RHINO, 78f, 39f, 78f, 39f, 2.2f, 2.4f),
                InsectState("BM_IN_6", InsectSpecies.FIREFLY, 49f, 28f, 49f, 28f, 3.2f, 0.9f)
            )
        )
    }

    private fun buildAll21Insects(): List<InsectState> = listOf(
        InsectState("IN_01", InsectSpecies.ANT, 23.5f, 22.5f, 23f, 22f, 2.2f, 0.2f),
        InsectState("IN_02", InsectSpecies.ANT_LEAFCUTTER, 22.5f, 21.5f, 23f, 22f, 2.5f, 1.4f),
        InsectState("IN_03", InsectSpecies.BEE, 12f, 22f, 12f, 22f, 2.4f, 0.5f),
        InsectState("IN_04", InsectSpecies.BEETLE_RHINO, 55f, 43f, 55f, 45f, 2.3f, 0.8f),
        InsectState("IN_05", InsectSpecies.BEETLE_STAG, 46f, 12f, 46f, 10f, 2.4f, 1.9f),
        InsectState("IN_06", InsectSpecies.BUTTERFLY_BLUE, 24f, 12f, 24f, 12f, 3.0f, 0.3f),
        InsectState("IN_07", InsectSpecies.BUTTERFLY_ORANGE, 32f, 28f, 32f, 28f, 2.8f, 1.1f),
        InsectState("IN_08", InsectSpecies.BUTTERFLY_SWALLOWTAIL, 48f, 25f, 48f, 25f, 3.2f, 2.2f),
        InsectState("IN_09", InsectSpecies.BUTTERFLY_WHITE, 13f, 23f, 12f, 22f, 2.5f, 2.9f),
        InsectState("IN_10", InsectSpecies.BUTTERFLY_YELLOW, 25f, 45f, 25f, 45f, 2.8f, 0.7f),
        InsectState("IN_11", InsectSpecies.CATERPILLAR, 43f, 42f, 43f, 42f, 1.8f, 1.3f),
        InsectState("IN_12", InsectSpecies.CICADA, 69f, 44f, 69f, 46f, 2.1f, 2.5f),
        InsectState("IN_13", InsectSpecies.DRAGONFLY_BLUE, 21f, 32f, 21f, 32f, 3.4f, 0.6f),
        InsectState("IN_14", InsectSpecies.DRAGONFLY_RED, 74f, 24f, 74f, 24f, 3.2f, 1.8f),
        InsectState("IN_15", InsectSpecies.FIREFLY, 57f, 12f, 57f, 12f, 3.5f, 0.4f),
        InsectState("IN_16", InsectSpecies.GRASSHOPPER, 10f, 34f, 10f, 34f, 2.4f, 2.1f),
        InsectState("IN_17", InsectSpecies.LADYBUG, 33f, 27f, 32f, 28f, 1.8f, 0.9f),
        InsectState("IN_18", InsectSpecies.MANTIS, 66f, 28f, 66f, 28f, 2.0f, 1.7f),
        InsectState("IN_19", InsectSpecies.MOTH_MOON, 83f, 28f, 83f, 28f, 3.4f, 2.6f),
        InsectState("IN_20", InsectSpecies.SNAIL, 15f, 40f, 14f, 42f, 1.7f, 1.2f),
        InsectState("IN_21", InsectSpecies.SPIDER, 37f, 18.5f, 38f, 18.5f, 1.8f, 0.1f)
    )
}
