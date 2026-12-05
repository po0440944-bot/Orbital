package com.example.game

import androidx.compose.runtime.Immutable

enum class GameMode {
    RELAXED,
    STANDARD
}

enum class GameStatus {
    MENU,
    PLAYING,
    PAUSED,
    VICTORY,
    RETREAT
}

enum class CharacterSkin {
    EXPLORER,
    STEWARD
}

@Immutable
data class WallDef(
    val x: Float,
    val z: Float,
    val w: Float,
    val d: Float
)

@Immutable
data class DoorState(
    val id: String,
    val label: String,
    val x: Float,
    val z: Float,
    val w: Float,
    val d: Float,
    val isOpen: Boolean
)

@Immutable
data class TurretState(
    val id: String,
    val label: String,
    val x: Float,
    val z: Float,
    val range: Float,
    val active: Boolean,
    val aimAngle: Float = 0f,
    val disabledTimer: Float = 0f,
    val fireCooldown: Float = 1.5f
)

@Immutable
data class DroneState(
    val id: String,
    val x: Float,
    val z: Float,
    val startX: Float,
    val startZ: Float,
    val endX: Float,
    val endZ: Float,
    val progress: Float = 0f,
    val direction: Float = 1f,
    val active: Boolean = true,
    val hp: Int = 2,
    val stunTimer: Float = 0f,
    val fireCooldown: Float = 2.0f
)

@Immutable
data class CoreState(
    val id: String,
    val label: String,
    val x: Float,
    val z: Float,
    val collected: Boolean = false
)

@Immutable
data class AllyState(
    val id: String,
    val name: String,
    val x: Float,
    val z: Float,
    val rotY: Float = 0f,
    val offsetX: Float,
    val offsetZ: Float,
    val cheerTimer: Float = 0f,
    val fireCooldown: Float = 1.8f,
    val moveSpeed: Float = 0f
)

@Immutable
data class LaserBolt(
    val id: Int,
    val x: Float,
    val z: Float,
    val vx: Float,
    val vz: Float,
    val isFriendly: Boolean,
    val life: Float
)

@Immutable
data class PulseBurst(
    val id: Int,
    val x: Float,
    val z: Float,
    val colorType: Int, // 0 = cyan core, 1 = emerald friendly, 2 = coral stun
    val age: Float,
    val maxAge: Float = 0.45f
)

@Immutable
data class PlayerState(
    val x: Float = 7f,
    val z: Float = 23f,
    val rotY: Float = 0f,
    val radius: Float = 0.65f,
    val shield: Float = 100f,
    val moveSpeed: Float = 0f,
    val lastShotTime: Float = -1f
)

@Immutable
data class ExtractionZone(
    val x: Float = 7f,
    val z: Float = 23f,
    val radius: Float = 5f
)

@Immutable
data class LevelDefinition(
    val number: Int,
    val name: String,
    val subtitle: String,
    val worldWidth: Float,
    val worldHeight: Float,
    val spawnX: Float,
    val spawnZ: Float,
    val orbitSeconds: Float,
    val isTropicalBioDome: Boolean = false,
    val walls: List<WallDef>,
    val doors: List<DoorState>,
    val turrets: List<TurretState>,
    val drones: List<DroneState>,
    val cores: List<CoreState>,
    val allies: List<AllyState>,
    val natureProps: List<NaturePropState> = emptyList(),
    val insects: List<InsectState> = emptyList()
)

@Immutable
data class GameSnapshot(
    val levelNumber: Int = 1,
    val levelName: String = "Ala Orbital Alfa",
    val completedLevels: Set<Int> = emptySet(),
    val worldWidth: Float = 76f,
    val worldHeight: Float = 46f,
    val isTropicalBioDome: Boolean = false,
    val isNightMode: Boolean = false,
    val status: GameStatus = GameStatus.MENU,
    val mode: GameMode = GameMode.RELAXED,
    val characterSkin: CharacterSkin = CharacterSkin.EXPLORER,
    val isAutoMoving: Boolean = true,
    val elapsedTime: Float = 0f,
    val oxygen: Float = 100f,
    val orbitTime: Float = 150f,
    val hackEnergy: Float = 100f,
    val coresCollected: Int = 0,
    val player: PlayerState = PlayerState(),
    val extractionZone: ExtractionZone = ExtractionZone(),
    val walls: List<WallDef> = emptyList(),
    val doors: List<DoorState> = emptyList(),
    val turrets: List<TurretState> = emptyList(),
    val drones: List<DroneState> = emptyList(),
    val cores: List<CoreState> = emptyList(),
    val allies: List<AllyState> = emptyList(),
    val lasers: List<LaserBolt> = emptyList(),
    val bursts: List<PulseBurst> = emptyList(),
    val natureProps: List<NaturePropState> = emptyList(),
    val insects: List<InsectState> = emptyList(),
    val discoveredSpecies: Set<InsectSpecies> = emptySet()
)

object LevelConfig {
    val ALL_LEVELS: List<LevelDefinition> = listOf(
        // NIVEL 1: Ala Orbital Alfa
        LevelDefinition(
            number = 1,
            name = "Ala Orbital Alfa",
            subtitle = "3 Núcleos • Estación inicial",
            worldWidth = 76f,
            worldHeight = 46f,
            spawnX = 7f,
            spawnZ = 23f,
            orbitSeconds = 150f,
            walls = listOf(
                WallDef(38f, 0.5f, 76f, 1f),
                WallDef(38f, 45.5f, 76f, 1f),
                WallDef(0.5f, 23f, 1f, 46f),
                WallDef(75.5f, 23f, 1f, 46f),
                WallDef(16f, 9f, 1f, 16f),
                WallDef(16f, 37f, 1f, 16f),
                WallDef(36f, 7f, 1f, 12f),
                WallDef(36f, 23f, 1f, 8f),
                WallDef(36f, 39f, 1f, 12f),
                WallDef(56f, 8f, 1f, 14f),
                WallDef(56f, 38f, 1f, 14f),
                WallDef(26f, 17f, 12f, 1f),
                WallDef(46f, 29f, 12f, 1f)
            ),
            doors = listOf(
                DoorState("D1", "Compuerta Alfa", 16f, 23f, 1f, 12f, isOpen = true),
                DoorState("D2", "Esclusa Norte", 36f, 16f, 1f, 6f, isOpen = false),
                DoorState("D3", "Esclusa Sur", 36f, 30f, 1f, 6f, isOpen = false),
                DoorState("D4", "Bóveda Central", 56f, 23f, 1f, 16f, isOpen = false)
            ),
            turrets = listOf(
                TurretState("T1", "Torreta Ala B", 30f, 35f, 11f, active = true, fireCooldown = 1.6f),
                TurretState("T2", "Torreta Módulo C", 48f, 11f, 12f, active = true, fireCooldown = 2.0f),
                TurretState("T3", "Torreta Reactor", 66f, 11f, 12f, active = true, fireCooldown = 1.8f)
            ),
            drones = listOf(
                DroneState("DR1", 22f, 25f, 21f, 25f, 32f, 25f),
                DroneState("DR2", 42f, 19f, 41f, 19f, 51f, 19f),
                DroneState("DR3", 62f, 35f, 61f, 35f, 71f, 35f)
            ),
            cores = listOf(
                CoreState("C1", "Núcleo Alfa", 26f, 8f),
                CoreState("C2", "Núcleo Beta", 46f, 38f),
                CoreState("C3", "Núcleo Omega", 67f, 23f)
            ),
            allies = listOf(
                AllyState("A1", "Vega-1", 5.2f, 19.5f, offsetX = -2.2f, offsetZ = -2.4f),
                AllyState("A2", "Kael-2", 5.2f, 26.5f, offsetX = -2.2f, offsetZ = 2.4f)
            ),
            natureProps = ShimaLevelBuilder.stationBioPropsForLevel(1),
            insects = ShimaLevelBuilder.stationInsectsForLevel(1)
        ),

        // NIVEL 2: Laboratorio Criogénico
        LevelDefinition(
            number = 2,
            name = "Lab. Criogénico",
            subtitle = "4 Núcleos • Pasillos dobles",
            worldWidth = 76f,
            worldHeight = 46f,
            spawnX = 7f,
            spawnZ = 23f,
            orbitSeconds = 165f,
            walls = listOf(
                WallDef(38f, 0.5f, 76f, 1f),
                WallDef(38f, 45.5f, 76f, 1f),
                WallDef(0.5f, 23f, 1f, 46f),
                WallDef(75.5f, 23f, 1f, 46f),
                WallDef(18f, 7f, 1f, 12f),
                WallDef(18f, 23f, 1f, 10f),
                WallDef(18f, 39f, 1f, 12f),
                WallDef(34f, 15f, 22f, 1f),
                WallDef(34f, 31f, 22f, 1f),
                WallDef(54f, 10f, 1f, 18f),
                WallDef(54f, 36f, 1f, 18f),
                WallDef(64f, 23f, 1f, 22f)
            ),
            doors = listOf(
                DoorState("D1", "Acceso Norte", 18f, 15.5f, 1f, 5f, isOpen = true),
                DoorState("D2", "Acceso Sur", 18f, 30.5f, 1f, 5f, isOpen = false),
                DoorState("D3", "Compuerta Central", 54f, 23f, 1f, 8f, isOpen = false),
                DoorState("D4", "Cámara Fría", 64f, 39.5f, 1f, 11f, isOpen = false)
            ),
            turrets = listOf(
                TurretState("T1", "Torreta Nexo", 26f, 23f, 11f, active = true, fireCooldown = 1.6f),
                TurretState("T2", "Torreta Norte", 42f, 8f, 11.5f, active = true, fireCooldown = 1.9f),
                TurretState("T3", "Torreta Sur", 42f, 38f, 11.5f, active = true, fireCooldown = 1.7f),
                TurretState("T4", "Torreta Bóveda", 68f, 9f, 12f, active = true, fireCooldown = 1.8f)
            ),
            drones = listOf(
                DroneState("DR1", 24f, 9f, 23f, 9f, 44f, 9f),
                DroneState("DR2", 44f, 37f, 23f, 37f, 44f, 37f),
                DroneState("DR3", 48f, 19f, 48f, 18f, 48f, 28f),
                DroneState("DR4", 60f, 12f, 60f, 10f, 60f, 36f)
            ),
            cores = listOf(
                CoreState("C1", "Núcleo Crio-1", 34f, 8f),
                CoreState("C2", "Núcleo Crio-2", 34f, 38f),
                CoreState("C3", "Núcleo Nexo", 44f, 23f),
                CoreState("C4", "Núcleo Criostato", 70f, 23f)
            ),
            allies = listOf(
                AllyState("A1", "Vega-1", 5.2f, 19.5f, offsetX = -2.2f, offsetZ = -2.4f),
                AllyState("A2", "Kael-2", 5.2f, 26.5f, offsetX = -2.2f, offsetZ = 2.4f)
            ),
            natureProps = ShimaLevelBuilder.stationBioPropsForLevel(2),
            insects = ShimaLevelBuilder.stationInsectsForLevel(2)
        ),

        // NIVEL 3: Reactor Solar
        LevelDefinition(
            number = 3,
            name = "Reactor Solar",
            subtitle = "4 Núcleos • Anillo energético",
            worldWidth = 84f,
            worldHeight = 50f,
            spawnX = 7f,
            spawnZ = 25f,
            orbitSeconds = 180f,
            walls = listOf(
                WallDef(42f, 0.5f, 84f, 1f),
                WallDef(42f, 49.5f, 84f, 1f),
                WallDef(0.5f, 25f, 1f, 50f),
                WallDef(83.5f, 25f, 1f, 50f),
                WallDef(16f, 10f, 1f, 18f),
                WallDef(16f, 40f, 1f, 18f),
                WallDef(26f, 8f, 1f, 14f),
                WallDef(26f, 42f, 1f, 14f),
                WallDef(44f, 16f, 20f, 1f),
                WallDef(44f, 34f, 20f, 1f),
                WallDef(34f, 19.5f, 1f, 6f),
                WallDef(34f, 30.5f, 1f, 6f),
                WallDef(54f, 19.5f, 1f, 6f),
                WallDef(54f, 30.5f, 1f, 6f),
                WallDef(64f, 9f, 1f, 16f),
                WallDef(64f, 41f, 1f, 16f)
            ),
            doors = listOf(
                DoorState("D1", "Escotilla Solar", 16f, 25f, 1f, 12f, isOpen = true),
                DoorState("D2", "Núcleo Oeste", 34f, 25f, 1f, 5f, isOpen = false),
                DoorState("D3", "Núcleo Este", 54f, 25f, 1f, 5f, isOpen = false),
                DoorState("D4", "Colector Este", 64f, 25f, 1f, 16f, isOpen = false)
            ),
            turrets = listOf(
                TurretState("T1", "Torreta Escotilla", 29f, 25f, 11f, active = true, fireCooldown = 1.6f),
                TurretState("T2", "Torreta Anillo N", 44f, 9f, 12f, active = true, fireCooldown = 1.8f),
                TurretState("T3", "Torreta Anillo S", 44f, 41f, 12f, active = true, fireCooldown = 1.8f),
                TurretState("T4", "Torreta Colector N", 70f, 12f, 12f, active = true, fireCooldown = 1.7f),
                TurretState("T5", "Torreta Colector S", 70f, 38f, 12f, active = true, fireCooldown = 1.7f)
            ),
            drones = listOf(
                DroneState("DR1", 31f, 8f, 30f, 8f, 58f, 8f),
                DroneState("DR2", 57f, 42f, 30f, 42f, 58f, 42f),
                DroneState("DR3", 21f, 18f, 21f, 16f, 21f, 34f),
                DroneState("DR4", 59f, 16f, 59f, 14f, 59f, 36f),
                DroneState("DR5", 74f, 12f, 74f, 10f, 74f, 40f)
            ),
            cores = listOf(
                CoreState("C1", "Núcleo Plasma-N", 21f, 8f),
                CoreState("C2", "Núcleo Plasma-S", 21f, 42f),
                CoreState("C3", "Núcleo Reactor", 44f, 25f),
                CoreState("C4", "Núcleo Colector", 75f, 25f)
            ),
            allies = listOf(
                AllyState("A1", "Vega-1", 5.2f, 21.5f, offsetX = -2.2f, offsetZ = -2.4f),
                AllyState("A2", "Kael-2", 5.2f, 28.5f, offsetX = -2.2f, offsetZ = 2.4f)
            ),
            natureProps = ShimaLevelBuilder.stationBioPropsForLevel(3),
            insects = ShimaLevelBuilder.stationInsectsForLevel(3)
        ),

        // NIVEL 4: Puente de Mando Omega
        LevelDefinition(
            number = 4,
            name = "Puente Omega",
            subtitle = "5 Núcleos • Desafío final",
            worldWidth = 88f,
            worldHeight = 52f,
            spawnX = 7f,
            spawnZ = 26f,
            orbitSeconds = 200f,
            walls = listOf(
                WallDef(44f, 0.5f, 88f, 1f),
                WallDef(44f, 51.5f, 88f, 1f),
                WallDef(0.5f, 26f, 1f, 52f),
                WallDef(87.5f, 26f, 1f, 52f),
                WallDef(16f, 10.5f, 1f, 19f),
                WallDef(16f, 41.5f, 1f, 19f),
                WallDef(32f, 7.5f, 1f, 13f),
                WallDef(32f, 26f, 1f, 12f),
                WallDef(32f, 44.5f, 1f, 13f),
                WallDef(24f, 19f, 10f, 1f),
                WallDef(41f, 33f, 12f, 1f),
                WallDef(59f, 18f, 12f, 1f),
                WallDef(50f, 9f, 1f, 16f),
                WallDef(50f, 43f, 1f, 16f),
                WallDef(68f, 11f, 1f, 20f),
                WallDef(68f, 41f, 1f, 20f)
            ),
            doors = listOf(
                DoorState("D1", "Puerta Puente", 16f, 26f, 1f, 12f, isOpen = true),
                DoorState("D2", "Sector Alto", 32f, 17f, 1f, 6f, isOpen = false),
                DoorState("D3", "Sector Bajo", 32f, 35f, 1f, 6f, isOpen = false),
                DoorState("D4", "Mamparo Central", 50f, 26f, 1f, 18f, isOpen = false),
                DoorState("D5", "Cámara Omega", 68f, 26f, 1f, 10f, isOpen = false)
            ),
            turrets = listOf(
                TurretState("T1", "Torreta Vestíbulo", 24f, 28f, 11f, active = true, fireCooldown = 1.6f),
                TurretState("T2", "Torreta Cubierta N", 41f, 10f, 11.5f, active = true, fireCooldown = 1.7f),
                TurretState("T3", "Torreta Cubierta S", 41f, 44f, 11.5f, active = true, fireCooldown = 1.7f),
                TurretState("T4", "Torreta Mando", 59f, 36f, 12f, active = true, fireCooldown = 1.6f),
                TurretState("T5", "Torreta Omega N", 76f, 12f, 12f, active = true, fireCooldown = 1.5f),
                TurretState("T6", "Torreta Omega S", 76f, 40f, 12f, active = true, fireCooldown = 1.5f)
            ),
            drones = listOf(
                DroneState("DR1", 23f, 14f, 21f, 14f, 29f, 14f),
                DroneState("DR2", 37f, 22f, 35f, 22f, 46f, 22f),
                DroneState("DR3", 45f, 42f, 35f, 42f, 46f, 42f),
                DroneState("DR4", 55f, 28f, 53f, 28f, 65f, 28f),
                DroneState("DR5", 74f, 18f, 74f, 15f, 74f, 37f),
                DroneState("DR6", 82f, 36f, 82f, 14f, 82f, 38f)
            ),
            cores = listOf(
                CoreState("C1", "Núcleo Proa N", 24f, 8f),
                CoreState("C2", "Núcleo Proa S", 24f, 44f),
                CoreState("C3", "Núcleo Mando", 41f, 26f),
                CoreState("C4", "Núcleo Estribor", 59f, 10f),
                CoreState("C5", "Núcleo Omega", 78f, 26f)
            ),
            allies = listOf(
                AllyState("A1", "Vega-1", 5.2f, 22.5f, offsetX = -2.2f, offsetZ = -2.4f),
                AllyState("A2", "Kael-2", 5.2f, 29.5f, offsetX = -2.2f, offsetZ = 2.4f)
            ),
            natureProps = ShimaLevelBuilder.stationBioPropsForLevel(4),
            insects = ShimaLevelBuilder.stationInsectsForLevel(4)
        ),

        // NIVEL 5: Bio-Domo Shima (Isla Tropical + 21 Insectos + Flora Interactiva)
        ShimaLevelBuilder.buildBioDomoLevel(),

        // NIVEL 6: Biomas Naturales (10 modelos Low Poly Nature Biomes + baldosas 8x8 m)
        ShimaLevelBuilder.buildMultiBiomeLevel()
    )

    fun getLevel(number: Int): LevelDefinition =
        ALL_LEVELS.firstOrNull { it.number == number } ?: ALL_LEVELS.first()
}
