package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.game.GameEngine
import com.example.game.GameMode
import com.example.game.GameStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Extracción Orbital", appName)
    }

    @Test
    fun `game engine starts, moves player, and toggles doors remotely`() {
        val engine = GameEngine()
        engine.startGame(GameMode.RELAXED)
        assertEquals(GameStatus.PLAYING, engine.latestSnapshot.status)

        val startX = engine.latestSnapshot.player.x
        engine.setJoystickVector(1f, 0f)
        repeat(10) { engine.step(0.03f) }
        assertTrue(engine.latestSnapshot.player.x > startX)

        val closedDoor = engine.latestSnapshot.doors.first { !it.isOpen }
        engine.toggleDoorRemote(closedDoor.id)
        assertTrue(engine.latestSnapshot.doors.first { it.id == closedDoor.id }.isOpen)
    }
}
