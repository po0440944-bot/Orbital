package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.game.GameEngine
import com.example.game.GameEvent
import com.example.game.GameMode
import com.example.game.GameSnapshot
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ToastMessage(
    val text: String,
    val isAlert: Boolean = false
)

class GameViewModel : ViewModel() {
    val engine = GameEngine()

    val snapshot: StateFlow<GameSnapshot> = engine.snapshot

    private val _isTerminalOpen = MutableStateFlow(false)
    val isTerminalOpen: StateFlow<Boolean> = _isTerminalOpen.asStateFlow()

    private val _toast = MutableStateFlow<ToastMessage?>(null)
    val toast: StateFlow<ToastMessage?> = _toast.asStateFlow()

    private val _haptics = MutableSharedFlow<GameEvent>(extraBufferCapacity = 16)
    val haptics: SharedFlow<GameEvent> = _haptics.asSharedFlow()

    private var toastJob: Job? = null

    init {
        viewModelScope.launch {
            engine.events.collect { event ->
                when (event) {
                    is GameEvent.Toast -> showToast(event.message, event.isAlert)
                    GameEvent.HapticLight, GameEvent.HapticSuccess -> _haptics.tryEmit(event)
                }
            }
        }
    }

    fun startGame(mode: GameMode) {
        _isTerminalOpen.value = false
        engine.startGame(mode, snapshot.value.levelNumber)
    }

    fun selectCharacterSkin(skin: com.example.game.CharacterSkin) {
        engine.setCharacterSkin(skin)
    }

    fun toggleAutoMove() {
        engine.toggleAutoMove()
    }

    fun toggleNightMode() {
        engine.toggleNightMode()
    }

    fun pauseGame() {
        _isTerminalOpen.value = false
        engine.pauseGame()
    }

    fun resumeGame() {
        engine.resumeGame()
    }

    fun returnToMenu() {
        _isTerminalOpen.value = false
        engine.returnToMenu()
    }

    fun toggleTerminal() {
        val next = !_isTerminalOpen.value
        _isTerminalOpen.value = next
        if (next) {
            engine.pauseGame()
        } else {
            engine.resumeGame()
        }
    }

    fun setJoystickVector(x: Float, z: Float) {
        engine.setJoystickVector(x, z)
    }

    fun shootAuto() {
        engine.shootAuto()
    }

    fun sendPing(message: String) {
        engine.sendPositivePing(message)
    }

    fun toggleDoorRemote(doorId: String) {
        engine.toggleDoorRemote(doorId)
    }

    fun toggleTurretRemote(turretId: String) {
        engine.toggleTurretRemote(turretId)
    }

    private fun showToast(message: String, isAlert: Boolean) {
        toastJob?.cancel()
        _toast.value = ToastMessage(message, isAlert)
        toastJob = viewModelScope.launch {
            delay(2400L)
            _toast.value = null
        }
    }
}
