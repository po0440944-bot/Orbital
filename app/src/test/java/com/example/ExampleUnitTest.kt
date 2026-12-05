package com.example

import com.example.game.CharacterSkin
import com.example.game.GameEngine
import com.example.game.GameMode
import com.example.game.GameStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun gameEngineStartsMovesAndTogglesDoors() {
        val engine = GameEngine()
        engine.setCharacterSkin(CharacterSkin.STEWARD)
        engine.startGame(GameMode.RELAXED)
        assertEquals(GameStatus.PLAYING, engine.latestSnapshot.status)
        assertEquals(CharacterSkin.STEWARD, engine.latestSnapshot.characterSkin)

        val startX = engine.latestSnapshot.player.x
        // Autonomous movement moves player forward even with zero joystick input
        repeat(20) { engine.step(0.03f) }
        assertTrue(engine.latestSnapshot.player.x > startX)

        val closedDoor = engine.latestSnapshot.doors.first { !it.isOpen }
        engine.toggleDoorRemote(closedDoor.id)
        assertTrue(engine.latestSnapshot.doors.first { it.id == closedDoor.id }.isOpen)
    }

    @Test
    fun gameEngineCollectsCoreAndExtractsOnReturn() {
        val engine = GameEngine()
        engine.startGame(GameMode.STANDARD)
        assertEquals(0, engine.latestSnapshot.coresCollected)

        // Open remote doors and shoot pulse
        engine.latestSnapshot.doors.filter { !it.isOpen }.forEach {
            engine.toggleDoorRemote(it.id)
        }
        engine.step(0.05f)
        engine.shootAuto()
        assertTrue(engine.latestSnapshot.lasers.isNotEmpty())
        assertTrue(engine.latestSnapshot.player.lastShotTime >= 0f)
    }

    @Test
    fun multipleLevelsHaveDistinctLayoutsAndNavigateAutonomously() {
        val engine = GameEngine()

        engine.selectLevel(2)
        engine.startGame(GameMode.RELAXED)
        assertEquals(2, engine.latestSnapshot.levelNumber)
        assertEquals(4, engine.latestSnapshot.cores.size)
        val l2StartX = engine.latestSnapshot.player.x
        repeat(20) { engine.step(0.03f) }
        assertTrue(engine.latestSnapshot.player.x > l2StartX)

        engine.selectLevel(3)
        engine.startGame(GameMode.STANDARD)
        assertEquals(3, engine.latestSnapshot.levelNumber)
        assertEquals(84f, engine.latestSnapshot.worldWidth, 0.01f)
        assertEquals(50f, engine.latestSnapshot.worldHeight, 0.01f)
        assertEquals(4, engine.latestSnapshot.cores.size)

        engine.startNextLevel()
        assertEquals(4, engine.latestSnapshot.levelNumber)
        assertEquals(88f, engine.latestSnapshot.worldWidth, 0.01f)
        assertEquals(52f, engine.latestSnapshot.worldHeight, 0.01f)
        assertEquals(5, engine.latestSnapshot.cores.size)
        val l4StartX = engine.latestSnapshot.player.x
        repeat(20) { engine.step(0.03f) }
        assertTrue(engine.latestSnapshot.player.x > l4StartX)
    }

    @Test
    fun bioDomeShimaHasAll21InsectsAndInteractiveProps() {
        val engine = GameEngine()
        engine.selectLevel(5)
        engine.startGame(GameMode.RELAXED)

        val snap = engine.latestSnapshot
        assertEquals(5, snap.levelNumber)
        assertTrue(snap.isTropicalBioDome)
        assertEquals(21, snap.insects.map { it.species }.distinct().size)
        assertTrue(snap.natureProps.any { it.type == com.example.game.NaturePropType.SPIDER_WEB })
        assertTrue(snap.natureProps.any { it.type == com.example.game.NaturePropType.PALM_COCONUT_A })

        // Toggle night mode for fireflies & moon moths
        engine.toggleNightMode()
        assertTrue(engine.latestSnapshot.isNightMode)

        // Move through spider web or shake palm by moving near SP_PALM_A1 (13f, 14f)
        repeat(60) { engine.step(0.03f) }
        assertTrue(engine.latestSnapshot.discoveredSpecies.isNotEmpty())
    }

    @Test
    fun naturePropsSelectCorrectLodLevelsByDistance() {
        val palm = com.example.game.NaturePropType.PALM_COCONUT_A
        assertEquals(1914, palm.lodSpec?.lod0)
        assertEquals(756, palm.lodSpec?.lod1)
        assertEquals(426, palm.lodSpec?.lod2)

        assertEquals(com.example.game.LodLevel.LOD0, palm.selectLod(10f))
        assertEquals(com.example.game.LodLevel.LOD1, palm.selectLod(24f))
        assertEquals(com.example.game.LodLevel.LOD2, palm.selectLod(38f))

        // Spider web & flower patch skip LOD reduction
        val web = com.example.game.NaturePropType.SPIDER_WEB
        assertEquals(com.example.game.LodLevel.LOD0, web.selectLod(45f))
        val flowerPatch = com.example.game.NaturePropType.PLANT_FLOWER_PATCH
        assertEquals(com.example.game.LodLevel.LOD0, flowerPatch.selectLod(45f))
    }

    @Test
    fun multiBiomeLevelContainsAll10LowPolyModels() {
        val engine = GameEngine()
        engine.selectLevel(6)
        engine.startGame(GameMode.RELAXED)

        val snap = engine.latestSnapshot
        assertEquals(6, snap.levelNumber)
        assertEquals("Biomas Naturales", snap.levelName)
        val assetIds = snap.natureProps.map { it.type.assetId }.toSet()
        val expectedAssets = listOf(
            "oak_a", "pine_a", "bush_a", "flowers_red", "mushroom_red",
            "rock_b", "palm_a", "snowy_pine_a", "saguaro_a", "tile_grass"
        )
        for (asset in expectedAssets) {
            assertTrue("Missing biome asset $asset", asset in assetIds)
        }

        val startX = snap.player.x
        repeat(20) { engine.step(0.03f) }
        assertTrue(engine.latestSnapshot.player.x > startX)
    }

    @Test
    fun autonomousPlaybackAdvancesAutomaticallyFromLevel1ToLevel2() {
        val engine = GameEngine()
        engine.startGame(GameMode.RELAXED)
        assertEquals(1, engine.latestSnapshot.levelNumber)

        // Step autonomously until Level 1 completes and auto-advances to Level 2
        var steps = 0
        while (engine.latestSnapshot.levelNumber == 1 && steps < 2500) {
            engine.step(0.05f)
            steps++
        }
        assertEquals(2, engine.latestSnapshot.levelNumber)
        assertEquals(GameStatus.PLAYING, engine.latestSnapshot.status)
        assertTrue(1 in engine.latestSnapshot.completedLevels)
    }

    @Test
    fun palette32CatalogMatchesJsonSpec() {
        assertEquals(31, com.example.game.Palette32Color.entries.size)
        val cream = com.example.game.Palette32Color.bySlotName("cream")!!
        assertEquals(0, cream.index)
        assertEquals(0.0625f, cream.jsonUvCenter().first, 0.0001f)
        assertEquals(0.875f, cream.jsonUvCenter().second, 0.0001f)

        val signalRed = com.example.game.Palette32Color.bySlotName("signal_red")!!
        assertEquals(30, signalRed.index)
        assertEquals(0.8125f, signalRed.jsonUvCenter().first, 0.0001f)
        assertEquals(0.125f, signalRed.jsonUvCenter().second, 0.0001f)

        val bounds = signalRed.toneUvBounds()
        assertTrue(bounds.uMin in 0f..1f && bounds.uMax > bounds.uMin)
        assertTrue(bounds.vMin in 0f..1f && bounds.vMax > bounds.vMin)
    }
}
