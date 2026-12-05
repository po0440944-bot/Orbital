package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.example.R
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WbSunny
import com.example.game.CharacterSkin
import com.example.game.GameEvent
import com.example.game.GameMode
import com.example.game.GameSnapshot
import com.example.game.GameStatus
import com.example.game.InsectSpecies
import com.example.game.LevelConfig
import com.example.game.OrbitalGLSurfaceView
import com.example.ui.theme.AmberDoor
import com.example.ui.theme.CardSlateSurface
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.EmeraldInk
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.HudGlassSurface
import com.example.ui.theme.IceTextPrimary
import com.example.ui.theme.IceTextSecondary
import com.example.ui.theme.SpaceAbyss
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun ExtraccionOrbitalScreen(
    viewModel: GameViewModel = viewModel()
) {
    val snapshot by viewModel.snapshot.collectAsStateWithLifecycle()
    val isTerminalOpen by viewModel.isTerminalOpen.collectAsStateWithLifecycle()
    val toast by viewModel.toast.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current
    var isBioCatalogOpen by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.haptics.collect { event ->
            when (event) {
                GameEvent.HapticLight -> haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                GameEvent.HapticSuccess -> haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                else -> Unit
            }
        }
    }

    BackHandler(enabled = isBioCatalogOpen || isTerminalOpen || snapshot.status == GameStatus.PLAYING) {
        if (isBioCatalogOpen) {
            isBioCatalogOpen = false
        } else if (isTerminalOpen) {
            viewModel.toggleTerminal()
        } else if (snapshot.status == GameStatus.PLAYING) {
            viewModel.pauseGame()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Fullscreen 3D Comfort Space Station Viewport
        OrbitalGLSurfaceView(
            engine = viewModel.engine,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Active HUD + Top-Right Minimap + Touch Controls
        if (snapshot.status == GameStatus.PLAYING || snapshot.status == GameStatus.PAUSED) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                val isCompact = maxWidth < 640.dp

                // Top Section: Left Stats + Pings, Top-Right Minimap
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HudStatsCard(
                            snapshot = snapshot,
                            isCompact = isCompact,
                            onPause = { viewModel.pauseGame() }
                        )

                        PingBar(
                            onSendPing = { msg -> viewModel.sendPing(msg) }
                        )

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NpcSquadBadge(snapshot = snapshot)
                            AutoMoveToggleChip(
                                isAutoMoving = snapshot.isAutoMoving,
                                onToggle = { viewModel.toggleAutoMove() }
                            )
                            NightModeChip(
                                isNightMode = snapshot.isNightMode,
                                onToggle = { viewModel.toggleNightMode() }
                            )
                            BioCatalogChip(
                                discoveredCount = snapshot.discoveredSpecies.size,
                                totalCount = InsectSpecies.entries.size,
                                onClick = { isBioCatalogOpen = true }
                            )
                        }
                    }

                    // Top-Right Corner Minimap
                    MinimapHudCard(
                        snapshot = snapshot,
                        onOpenTerminal = { viewModel.toggleTerminal() }
                    )
                }

                // Toast Notification Pill
                AnimatedVisibility(
                    visible = toast != null,
                    enter = fadeIn() + slideInVertically { -it / 2 },
                    exit = fadeOut() + slideOutVertically { -it / 2 },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = if (isCompact) 184.dp else 148.dp)
                ) {
                    toast?.let { t ->
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = if (t.isAlert) CoralAlert.copy(alpha = 0.94f) else EmeraldSafe.copy(alpha = 0.94f),
                            shadowElevation = 6.dp
                        ) {
                            Text(
                                text = t.text,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                color = if (t.isAlert) SpaceAbyss else EmeraldInk
                            )
                        }
                    }
                }

                // Bottom Touch Controls: Virtual Joystick (Left) + Action Buttons (Right)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    VirtualJoystick(
                        onVectorChanged = { x, z -> viewModel.setJoystickVector(x, z) }
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularActionButton(
                            label = stringResource(R.string.btn_remote_map),
                            containerColor = CyanPulse,
                            contentColor = SpaceAbyss,
                            icon = Icons.Filled.Radar,
                            testTag = "btn_remote_map",
                            contentDesc = stringResource(R.string.cd_remote_map),
                            onClick = { viewModel.toggleTerminal() }
                        )

                        CircularActionButton(
                            label = stringResource(R.string.btn_laser_pulse),
                            containerColor = EmeraldSafe,
                            contentColor = EmeraldInk,
                            icon = Icons.Filled.Bolt,
                            testTag = "btn_laser_pulse",
                            contentDesc = stringResource(R.string.cd_laser_pulse),
                            onClick = { viewModel.shootAuto() }
                        )
                    }
                }
            }
        }

        // 3. Remote Tactical Radar Terminal Modal
        AnimatedVisibility(
            visible = isTerminalOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            RadarTerminalModal(
                snapshot = snapshot,
                onToggleDoor = { viewModel.toggleDoorRemote(it) },
                onToggleTurret = { viewModel.toggleTurretRemote(it) },
                onClose = { viewModel.toggleTerminal() }
            )
        }

        // 4. Bio-Shima 21-Insect & Nature Catalog Modal
        AnimatedVisibility(
            visible = isBioCatalogOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            BioCatalogModal(
                snapshot = snapshot,
                onClose = { isBioCatalogOpen = false }
            )
        }

        // 5. Welcome / Pause / Victory / Safe Retreat Overlay
        val showOverlay = !isTerminalOpen && !isBioCatalogOpen && snapshot.status != GameStatus.PLAYING
        AnimatedVisibility(
            visible = showOverlay,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            MissionOverlay(
                snapshot = snapshot,
                onSelectSkin = { skin -> viewModel.selectCharacterSkin(skin) },
                onStartMode = { mode -> viewModel.startGame(mode) },
                onOpenBioCatalog = { isBioCatalogOpen = true },
                onResume = { viewModel.resumeGame() }
            )
        }
    }
}

@Composable
private fun HudStatsCard(
    snapshot: GameSnapshot,
    isCompact: Boolean,
    onPause: () -> Unit
) {
    val shieldPct = snapshot.player.shield.roundToInt()
    val shieldColor = when {
        shieldPct >= 60 -> EmeraldSafe
        shieldPct >= 30 -> AmberDoor
        else -> CoralAlert
    }
    val oxygenPct = snapshot.oxygen.roundToInt()
    val oxygenColor = if (oxygenPct >= 35) CyanPulse else AmberDoor
    val orbitText = if (snapshot.mode == GameMode.RELAXED) {
        stringResource(R.string.hud_infinite)
    } else {
        "${snapshot.orbitTime.roundToInt()}s"
    }
    val orbitColor = if (snapshot.mode == GameMode.RELAXED || snapshot.orbitTime > 35f) {
        CyanPulse
    } else {
        AmberDoor
    }
    val coresColor = if (snapshot.coresCollected >= snapshot.cores.size) EmeraldSafe else CyanPulse
    val termPct = snapshot.hackEnergy.roundToInt()
    val termColor = if (termPct >= 25) EmeraldSafe else AmberDoor

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = HudGlassSurface,
        border = BorderStroke(1.dp, CyanPulse.copy(alpha = 0.35f)),
        shadowElevation = 6.dp
    ) {
        if (isCompact) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatCell(stringResource(R.string.hud_shield), "$shieldPct%", shieldColor)
                    StatCell(stringResource(R.string.hud_oxygen), "$oxygenPct%", oxygenColor)
                    StatCell(stringResource(R.string.hud_orbit), orbitText, orbitColor)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatCell(
                        "NIVEL",
                        "${snapshot.levelNumber}/${LevelConfig.ALL_LEVELS.size}",
                        CyanPulse
                    )
                    StatCell(
                        stringResource(R.string.hud_cores),
                        "${snapshot.coresCollected}/${snapshot.cores.size}",
                        coresColor
                    )
                    StatCell(stringResource(R.string.hud_terminal), "$termPct%", termColor)
                    IconButton(
                        onClick = onPause,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("hud_pause_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Pause,
                            contentDescription = stringResource(R.string.hud_menu_cd),
                            tint = IceTextPrimary
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatCell(
                    "NIVEL",
                    "${snapshot.levelNumber}/${LevelConfig.ALL_LEVELS.size}",
                    CyanPulse
                )
                StatCell(stringResource(R.string.hud_shield), "$shieldPct%", shieldColor)
                StatCell(stringResource(R.string.hud_oxygen), "$oxygenPct%", oxygenColor)
                StatCell(stringResource(R.string.hud_orbit), orbitText, orbitColor)
                StatCell(
                    stringResource(R.string.hud_cores),
                    "${snapshot.coresCollected} / ${snapshot.cores.size}",
                    coresColor
                )
                StatCell(stringResource(R.string.hud_terminal), "$termPct%", termColor)
                IconButton(
                    onClick = onPause,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("hud_pause_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Pause,
                        contentDescription = stringResource(R.string.hud_menu_cd),
                        tint = IceTextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCell(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = IceTextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
            color = valueColor
        )
    }
}

@Composable
private fun PingBar(onSendPing: (String) -> Unit) {
    val advMsg = stringResource(R.string.ping_advance_msg)
    val clrMsg = stringResource(R.string.ping_clear_msg)
    val cheerMsg = stringResource(R.string.ping_cheer_msg)

    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PingChip(
            label = stringResource(R.string.ping_advance_label),
            testTag = "ping_advance",
            onClick = { onSendPing(advMsg) }
        )
        PingChip(
            label = stringResource(R.string.ping_clear_label),
            testTag = "ping_clear",
            onClick = { onSendPing(clrMsg) }
        )
        PingChip(
            label = stringResource(R.string.ping_cheer_label),
            testTag = "ping_cheer",
            onClick = { onSendPing(cheerMsg) }
        )
    }
}

@Composable
private fun PingChip(
    label: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = HudGlassSurface,
        border = BorderStroke(1.dp, CyanPulse.copy(alpha = 0.4f))
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = IceTextPrimary
        )
    }
}

@Composable
private fun NpcSquadBadge(snapshot: GameSnapshot) {
    val leadAlly = snapshot.allies.firstOrNull() ?: return
    val cheering = leadAlly.cheerTimer > 0f
    Surface(
        modifier = Modifier.testTag("npc_squad_badge"),
        shape = RoundedCornerShape(24.dp),
        color = HudGlassSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (cheering) EmeraldSafe else CyanPulse.copy(alpha = 0.35f)
        )
    ) {
        Row(
            modifier = Modifier.padding(start = 5.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_npc_face_beard),
                contentDescription = "Rostro de aliado NPC ${leadAlly.name}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .border(
                        width = 1.5.dp,
                        color = if (cheering) EmeraldSafe else CyanPulse,
                        shape = CircleShape
                    )
            )
            Column {
                Text(
                    text = leadAlly.name,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = IceTextPrimary
                )
                Text(
                    text = if (cheering) "¡Escuadrón impulsado!" else "Escolta en línea",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = if (cheering) EmeraldSafe else IceTextSecondary
                )
            }
        }
    }
}

@Composable
private fun AutoMoveToggleChip(
    isAutoMoving: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        modifier = Modifier
            .testTag("btn_auto_move")
            .semantics {
                contentDescription = if (isAutoMoving) "Piloto automático activado" else "Piloto automático desactivado"
            }
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(24.dp),
        color = if (isAutoMoving) EmeraldSafe.copy(alpha = 0.92f) else HudGlassSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isAutoMoving) EmeraldSafe else CyanPulse.copy(alpha = 0.45f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                contentDescription = null,
                tint = if (isAutoMoving) EmeraldInk else CyanPulse,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = if (isAutoMoving) "AUTO ON" else "MANUAL",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = if (isAutoMoving) EmeraldInk else IceTextPrimary
            )
        }
    }
}

@Composable
private fun NightModeChip(
    isNightMode: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        modifier = Modifier
            .testTag("btn_night_mode")
            .semantics {
                contentDescription = if (isNightMode) "Modo Noche activo" else "Modo Día activo"
            }
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(24.dp),
        color = if (isNightMode) Color(0xFF1A2954) else HudGlassSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isNightMode) AmberDoor else CyanPulse.copy(alpha = 0.45f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = if (isNightMode) Icons.Filled.NightsStay else Icons.Filled.WbSunny,
                contentDescription = null,
                tint = if (isNightMode) AmberDoor else CyanPulse,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = if (isNightMode) "NOCHE" else "DÍA",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = if (isNightMode) AmberDoor else IceTextPrimary
            )
        }
    }
}

@Composable
private fun BioCatalogChip(
    discoveredCount: Int,
    totalCount: Int,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .testTag("btn_bio_catalog")
            .semantics {
                contentDescription = "Catálogo Bio-Shima: $discoveredCount de $totalCount insectos"
            }
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = HudGlassSurface,
        border = BorderStroke(1.dp, EmeraldSafe.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.BugReport,
                contentDescription = null,
                tint = EmeraldSafe,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = "BIO $discoveredCount/$totalCount",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = IceTextPrimary
            )
        }
    }
}

@Composable
private fun VirtualJoystick(
    onVectorChanged: (Float, Float) -> Unit
) {
    val zoneSize = 124.dp
    val knobSize = 48.dp
    val maxRadiusPx = with(LocalDensity.current) { ((zoneSize - knobSize) / 2f).toPx() }
    var knobOffsetX by remember { mutableStateOf(0f) }
    var knobOffsetY by remember { mutableStateOf(0f) }
    val cdText = stringResource(R.string.cd_joystick)

    Box(
        modifier = Modifier
            .size(zoneSize)
            .testTag("virtual_joystick")
            .semantics { contentDescription = cdText }
            .clip(CircleShape)
            .background(CyanPulse.copy(alpha = 0.13f))
            .border(2.dp, CyanPulse.copy(alpha = 0.42f), CircleShape)
            .pointerInput(maxRadiusPx) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val centerX = size.width * 0.5f
                    val centerY = size.height * 0.5f

                    fun updateKnob(posX: Float, posY: Float) {
                        val dx = posX - centerX
                        val dy = posY - centerY
                        val dist = hypot(dx, dy)
                        val clamped = dist.coerceAtMost(maxRadiusPx)
                        val scale = if (dist > 0.001f) clamped / dist else 0f
                        knobOffsetX = dx * scale
                        knobOffsetY = dy * scale
                        onVectorChanged(
                            (knobOffsetX / maxRadiusPx).coerceIn(-1f, 1f),
                            (knobOffsetY / maxRadiusPx).coerceIn(-1f, 1f)
                        )
                    }

                    updateKnob(down.position.x, down.position.y)

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            change.consume()
                            break
                        }
                        change.consume()
                        updateKnob(change.position.x, change.position.y)
                    }

                    knobOffsetX = 0f
                    knobOffsetY = 0f
                    onVectorChanged(0f, 0f)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(knobOffsetX.roundToInt(), knobOffsetY.roundToInt()) }
                .size(knobSize)
                .clip(CircleShape)
                .background(CyanPulse.copy(alpha = 0.82f))
                .border(1.5.dp, IceTextPrimary.copy(alpha = 0.7f), CircleShape)
        )
    }
}

@Composable
private fun CircularActionButton(
    label: String,
    containerColor: Color,
    contentColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String,
    contentDesc: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(74.dp)
            .testTag(testTag)
            .semantics { contentDescription = contentDesc }
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(2.dp, Color.White.copy(alpha = 0.28f)),
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    lineHeight = 11.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = contentColor,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun MissionOverlay(
    snapshot: GameSnapshot,
    onSelectSkin: (CharacterSkin) -> Unit,
    onStartMode: (GameMode) -> Unit,
    onOpenBioCatalog: () -> Unit,
    onResume: () -> Unit
) {
    val isVictory = snapshot.status == GameStatus.VICTORY
    val isRetreat = snapshot.status == GameStatus.RETREAT
    val isPaused = snapshot.status == GameStatus.PAUSED

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceAbyss.copy(alpha = 0.92f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = CardSlateSurface,
            border = BorderStroke(1.2.dp, CyanPulse.copy(alpha = 0.4f)),
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_orbital_banner_1796441296115),
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        CardSlateSurface.copy(alpha = 0.85f),
                                        CardSlateSurface
                                    )
                                )
                            )
                    )
                }

                Column(
                    modifier = Modifier.padding(horizontal = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = when {
                            isVictory -> stringResource(R.string.victory_title)
                            isRetreat -> stringResource(R.string.retreat_title)
                            else -> stringResource(R.string.overlay_title)
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = if (isVictory) EmeraldSafe else CyanPulse,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = when {
                            isVictory -> stringResource(R.string.victory_desc)
                            isRetreat -> stringResource(R.string.retreat_desc)
                            else -> stringResource(R.string.overlay_subtitle)
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = IceTextPrimary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (isVictory || isRetreat) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SpaceAbyss.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, CyanPulse.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp, horizontal = 16.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                StatCell(
                                    stringResource(R.string.hud_cores),
                                    "${snapshot.coresCollected}/${snapshot.cores.size}",
                                    EmeraldSafe
                                )
                                StatCell(
                                    stringResource(R.string.hud_shield),
                                    "${snapshot.player.shield.roundToInt()}%",
                                    CyanPulse
                                )
                                StatCell(
                                    "TIEMPO",
                                    "${snapshot.elapsedTime.roundToInt()}s",
                                    IceTextPrimary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                    } else {
                        FeatureRow(
                            icon = Icons.Filled.CheckCircle,
                            tint = CyanPulse,
                            title = stringResource(R.string.overlay_feature_1_title),
                            desc = stringResource(R.string.overlay_feature_1_desc)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FeatureRow(
                            icon = Icons.Filled.Spa,
                            tint = EmeraldSafe,
                            title = stringResource(R.string.overlay_feature_2_title),
                            desc = stringResource(R.string.overlay_feature_2_desc)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Automatic level progression banner (no manual level selector)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CyanPulse.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, CyanPulse.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "REPRODUCCIÓN AUTOMÁTICA DE NIVELES • Nv. ${snapshot.levelNumber}/${LevelConfig.ALL_LEVELS.size}: ${snapshot.levelName}",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = CyanPulse,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    // Character Selector (Explorador vs Oficial)
                    Text(
                        text = "ELIGE TU PERSONAJE",
                        style = MaterialTheme.typography.labelSmall,
                        color = IceTextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CharacterChoiceCard(
                            title = "Explorador",
                            subtitle = "Chaqueta • Carabina SKS",
                            icon = Icons.Filled.Person,
                            selected = snapshot.characterSkin == CharacterSkin.EXPLORER,
                            testTag = "skin_explorer",
                            modifier = Modifier.weight(1f),
                            onClick = { onSelectSkin(CharacterSkin.EXPLORER) }
                        )
                        CharacterChoiceCard(
                            title = "Oficial",
                            subtitle = "Uniforme • Carabina SKS",
                            icon = Icons.Filled.Security,
                            selected = snapshot.characterSkin == CharacterSkin.STEWARD,
                            testTag = "skin_steward",
                            modifier = Modifier.weight(1f),
                            onClick = { onSelectSkin(CharacterSkin.STEWARD) }
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    if (isPaused) {
                        Button(
                            onClick = onResume,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("btn_resume"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldSafe,
                                contentColor = EmeraldInk
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.btn_resume),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Button(
                        onClick = { onStartMode(GameMode.RELAXED) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("btn_mode_relaxed"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldSafe,
                            contentColor = EmeraldInk
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Spa,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.btn_mode_relaxed),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = { onStartMode(GameMode.STANDARD) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("btn_mode_standard"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, CyanPulse),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = CyanPulse.copy(alpha = 0.14f),
                            contentColor = CyanPulse
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.btn_mode_standard),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = onOpenBioCatalog,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_overlay_bio_catalog"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, EmeraldSafe.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = EmeraldSafe.copy(alpha = 0.08f),
                            contentColor = EmeraldSafe
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.BugReport,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CATÁLOGO BIO-SHIMA (${snapshot.discoveredSpecies.size}/${InsectSpecies.entries.size})",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    title: String,
    desc: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                color = IceTextPrimary
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodyMedium,
                color = IceTextSecondary
            )
        }
    }
}

@Composable
private fun CharacterChoiceCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) CyanPulse.copy(alpha = 0.16f) else SpaceAbyss.copy(alpha = 0.55f),
        border = BorderStroke(
            width = if (selected) 1.8.dp else 1.dp,
            color = if (selected) CyanPulse else CyanPulse.copy(alpha = 0.25f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (selected) CyanPulse else CardSlateSurface,
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (selected) SpaceAbyss else CyanPulse,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                    color = if (selected) CyanPulse else IceTextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = IceTextSecondary
                )
            }
        }
    }
}


