package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.GameSnapshot
import com.example.ui.theme.AmberDoor
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.IceTextPrimary
import com.example.ui.theme.IceTextSecondary
import com.example.ui.theme.SpaceAbyss
import kotlin.math.hypot
import kotlin.math.max

@Composable
fun RadarTerminalModal(
    snapshot: GameSnapshot,
    onToggleDoor: (String) -> Unit,
    onToggleTurret: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SpaceAbyss.copy(alpha = 0.94f))
            .padding(horizontal = 16.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.terminal_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = CyanPulse
                )
                Text(
                    text = "${stringResource(R.string.hud_terminal)}: ${snapshot.hackEnergy.toInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldSafe
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = buildAnnotatedString {
                    append("Toca las ")
                    withStyle(SpanStyle(color = AmberDoor, fontWeight = FontWeight.Bold)) {
                        append(stringResource(R.string.terminal_hint_doors))
                    }
                    append(" para abrir o las ")
                    withStyle(SpanStyle(color = CoralAlert, fontWeight = FontWeight.Bold)) {
                        append(stringResource(R.string.terminal_hint_turrets))
                    }
                    append(" para desactivar")
                },
                style = MaterialTheme.typography.bodyMedium,
                color = IceTextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(snapshot.worldWidth / snapshot.worldHeight),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF0F1B2E),
                border = BorderStroke(2.dp, CyanPulse)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("radar_canvas")
                        .pointerInput(snapshot.doors, snapshot.turrets, snapshot.worldWidth, snapshot.worldHeight) {
                            detectTapGestures { offset ->
                                val worldX = (offset.x / size.width) * snapshot.worldWidth
                                val worldZ = (offset.y / size.height) * snapshot.worldHeight

                                // Check Turrets first (radius 3.4 world units for comfortable touch)
                                val hitTurret = snapshot.turrets.minByOrNull {
                                    hypot(it.x - worldX, it.z - worldZ)
                                }?.takeIf { hypot(it.x - worldX, it.z - worldZ) < 3.8f }

                                if (hitTurret != null) {
                                    onToggleTurret(hitTurret.id)
                                    return@detectTapGestures
                                }

                                // Check Doors (expanded hit box for easy finger tap)
                                val hitDoor = snapshot.doors.firstOrNull { d ->
                                    worldX in (d.x - max(2.8f, d.w * 0.5f + 2.2f))..(d.x + max(2.8f, d.w * 0.5f + 2.2f)) &&
                                        worldZ in (d.z - max(3.2f, d.d * 0.5f + 1.5f))..(d.z + max(3.2f, d.d * 0.5f + 1.5f))
                                }
                                if (hitDoor != null) {
                                    onToggleDoor(hitDoor.id)
                                }
                            }
                        }
                ) {
                    val sx = size.width / snapshot.worldWidth
                    val sz = size.height / snapshot.worldHeight

                    // Grid lines
                    for (gx in 0..snapshot.worldWidth.toInt() step 4) {
                        drawLine(
                            color = CyanPulse.copy(alpha = 0.08f),
                            start = Offset(gx * sx, 0f),
                            end = Offset(gx * sx, size.height),
                            strokeWidth = 1f
                        )
                    }
                    for (gz in 0..snapshot.worldHeight.toInt() step 4) {
                        drawLine(
                            color = CyanPulse.copy(alpha = 0.08f),
                            start = Offset(0f, gz * sz),
                            end = Offset(size.width, gz * sz),
                            strokeWidth = 1f
                        )
                    }

                    // Extraction Zone
                    val ready = snapshot.coresCollected >= snapshot.cores.size
                    val extColor = if (ready) EmeraldSafe else CyanPulse
                    drawCircle(
                        color = extColor.copy(alpha = 0.18f),
                        radius = snapshot.extractionZone.radius * sx,
                        center = Offset(snapshot.extractionZone.x * sx, snapshot.extractionZone.z * sz)
                    )
                    drawCircle(
                        color = extColor,
                        radius = snapshot.extractionZone.radius * sx,
                        center = Offset(snapshot.extractionZone.x * sx, snapshot.extractionZone.z * sz),
                        style = Stroke(width = 2.5f)
                    )

                    // Station Walls
                    for (wall in snapshot.walls) {
                        drawRect(
                            color = Color(0xFF2B4B72),
                            topLeft = Offset((wall.x - wall.w * 0.5f) * sx, (wall.z - wall.d * 0.5f) * sz),
                            size = Size(wall.w * sx, wall.d * sz)
                        )
                    }

                    // Interactive Doors
                    for (door in snapshot.doors) {
                        val color = if (door.isOpen) EmeraldSafe else AmberDoor
                        val left = (door.x - door.w * 0.5f) * sx
                        val top = (door.z - door.d * 0.5f) * sz
                        val w = max(8f, door.w * sx)
                        val h = door.d * sz

                        drawRect(
                            color = color.copy(alpha = if (door.isOpen) 0.35f else 0.92f),
                            topLeft = Offset(left, top),
                            size = Size(w, h)
                        )
                        drawCircle(
                            color = color.copy(alpha = 0.25f),
                            radius = 18f,
                            center = Offset(door.x * sx, door.z * sz),
                            style = Stroke(width = 2f)
                        )
                    }

                    // Interactive Turrets
                    for (turret in snapshot.turrets) {
                        val tx = turret.x * sx
                        val ty = turret.z * sz
                        val tColor = if (turret.active) CoralAlert else EmeraldSafe.copy(alpha = 0.6f)
                        if (turret.active) {
                            drawCircle(
                                color = CoralAlert.copy(alpha = 0.14f),
                                radius = turret.range * sx,
                                center = Offset(tx, ty)
                            )
                        }
                        drawCircle(
                            color = tColor,
                            radius = 11f,
                            center = Offset(tx, ty)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.7f),
                            radius = 15f,
                            center = Offset(tx, ty),
                            style = Stroke(width = 1.8f)
                        )
                    }

                    // Patrol Drones
                    for (drone in snapshot.drones) {
                        drawCircle(
                            color = if (drone.active) AmberDoor else IceTextSecondary.copy(alpha = 0.4f),
                            radius = 6.5f,
                            center = Offset(drone.x * sx, drone.z * sz)
                        )
                    }

                    // Energy Cores
                    for (core in snapshot.cores) {
                        if (core.collected) continue
                        val cx = core.x * sx
                        val cy = core.z * sz
                        val r = 10f
                        val diamond = Path().apply {
                            moveTo(cx, cy - r)
                            lineTo(cx + r, cy)
                            lineTo(cx, cy + r)
                            lineTo(cx - r, cy)
                            close()
                        }
                        drawPath(diamond, color = CyanPulse)
                        drawCircle(
                            color = CyanPulse.copy(alpha = 0.35f),
                            radius = 18f,
                            center = Offset(cx, cy),
                            style = Stroke(width = 2f)
                        )
                    }

                    // Allies
                    for (ally in snapshot.allies) {
                        drawCircle(
                            color = EmeraldSafe,
                            radius = 7f,
                            center = Offset(ally.x * sx, ally.z * sz)
                        )
                    }

                    // Player
                    drawCircle(
                        color = IceTextPrimary,
                        radius = 9f,
                        center = Offset(snapshot.player.x * sx, snapshot.player.z * sz)
                    )
                    drawCircle(
                        color = CyanPulse,
                        radius = 14f,
                        center = Offset(snapshot.player.x * sx, snapshot.player.z * sz),
                        style = Stroke(width = 2.5f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onClose,
                modifier = Modifier
                    .testTag("close_terminal_button")
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyanPulse,
                    contentColor = SpaceAbyss
                )
            ) {
                Text(
                    text = stringResource(R.string.terminal_close),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
