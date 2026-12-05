package com.example.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameSnapshot
import com.example.ui.theme.AmberDoor
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.HudGlassSurface
import com.example.ui.theme.IceTextPrimary
import com.example.ui.theme.IceTextSecondary
import com.example.ui.theme.SpaceAbyss
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

@Composable
fun MinimapHudCard(
    snapshot: GameSnapshot,
    onOpenTerminal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "minimapPulse")
    val pulse by infinite.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val readyToExtract = snapshot.coresCollected >= snapshot.cores.size && snapshot.cores.isNotEmpty()

    Surface(
        modifier = modifier
            .size(width = 116.dp, height = 98.dp)
            .testTag("hud_minimap")
            .semantics {
                contentDescription = "Minimapa táctico mostrando ubicación del jugador, objetivos y muros cercanos"
            }
            .clickable(onClick = onOpenTerminal),
        shape = RoundedCornerShape(14.dp),
        color = HudGlassSurface,
        border = BorderStroke(1.2.dp, CyanPulse.copy(alpha = 0.45f)),
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clipToBounds()
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // World radar span centered on player (in level coordinates)
                    val px = snapshot.player.x
                    val pz = snapshot.player.z
                    val halfViewWorld = 17f
                    val scale = size.minDimension / (halfViewWorld * 2f)
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.5f

                    fun toMiniX(wx: Float) = cx + (wx - px) * scale
                    fun toMiniY(wz: Float) = cy + (wz - pz) * scale

                    // Subtle background tint
                    drawRect(color = SpaceAbyss.copy(alpha = 0.72f))

                    // Level coordinate grid lines (every 4 world units)
                    val minGridX = floor((px - size.width / (2f * scale)) / 4f).toInt() * 4
                    val maxGridX = ceil((px + size.width / (2f * scale)) / 4f).toInt() * 4
                    val minGridZ = floor((pz - size.height / (2f * scale)) / 4f).toInt() * 4
                    val maxGridZ = ceil((pz + size.height / (2f * scale)) / 4f).toInt() * 4

                    val worldW = snapshot.worldWidth.toInt()
                    val worldH = snapshot.worldHeight.toInt()
                    for (gx in minGridX..maxGridX step 4) {
                        if (gx < 0 || gx > worldW) continue
                        val sx = toMiniX(gx.toFloat())
                        drawLine(
                            color = CyanPulse.copy(alpha = 0.12f),
                            start = Offset(sx, 0f),
                            end = Offset(sx, size.height),
                            strokeWidth = 1f
                        )
                    }
                    for (gz in minGridZ..maxGridZ step 4) {
                        if (gz < 0 || gz > worldH) continue
                        val sy = toMiniY(gz.toFloat())
                        drawLine(
                            color = CyanPulse.copy(alpha = 0.12f),
                            start = Offset(0f, sy),
                            end = Offset(size.width, sy),
                            strokeWidth = 1f
                        )
                    }

                    // Extraction Zone objective (Blue when collecting, Emerald when ready)
                    val extColor = if (readyToExtract) EmeraldSafe else CyanPulse
                    val extX = toMiniX(snapshot.extractionZone.x)
                    val extY = toMiniY(snapshot.extractionZone.z)
                    val extR = snapshot.extractionZone.radius * scale
                    drawCircle(
                        color = extColor.copy(alpha = 0.18f * pulse),
                        radius = extR,
                        center = Offset(extX, extY)
                    )
                    drawCircle(
                        color = extColor.copy(alpha = 0.8f),
                        radius = extR,
                        center = Offset(extX, extY),
                        style = Stroke(width = 1.6f)
                    )

                    // Nearby Walls within level coordinate system
                    val viewRadiusX = (size.width * 0.5f) / scale + 2f
                    val viewRadiusZ = (size.height * 0.5f) / scale + 2f
                    for (wall in snapshot.walls) {
                        val halfW = wall.w * 0.5f
                        val halfD = wall.d * 0.5f
                        if (wall.x + halfW < px - viewRadiusX || wall.x - halfW > px + viewRadiusX) continue
                        if (wall.z + halfD < pz - viewRadiusZ || wall.z - halfD > pz + viewRadiusZ) continue

                        val left = toMiniX(wall.x - halfW)
                        val top = toMiniY(wall.z - halfD)
                        val rw = max(2f, wall.w * scale)
                        val rh = max(2f, wall.d * scale)
                        drawRect(
                            color = Color(0xFF3A608B),
                            topLeft = Offset(left, top),
                            size = Size(rw, rh)
                        )
                        drawRect(
                            color = Color(0xFF7DD3FC).copy(alpha = 0.45f),
                            topLeft = Offset(left, top),
                            size = Size(rw, rh),
                            style = Stroke(width = 0.8f)
                        )
                    }

                    // Doors (Amber closed / Emerald open)
                    for (door in snapshot.doors) {
                        val left = toMiniX(door.x - door.w * 0.5f)
                        val top = toMiniY(door.z - door.d * 0.5f)
                        val rw = max(2.5f, door.w * scale)
                        val rh = max(2.5f, door.d * scale)
                        drawRect(
                            color = if (door.isOpen) EmeraldSafe.copy(alpha = 0.55f) else AmberDoor,
                            topLeft = Offset(left, top),
                            size = Size(rw, rh)
                        )
                    }

                    // Nearby Threats (Turrets & Active Drones)
                    for (turret in snapshot.turrets) {
                        val tx = toMiniX(turret.x)
                        val ty = toMiniY(turret.z)
                        if (tx in -6f..(size.width + 6f) && ty in -6f..(size.height + 6f)) {
                            drawCircle(
                                color = if (turret.active) CoralAlert else IceTextSecondary.copy(alpha = 0.45f),
                                radius = 3.2f,
                                center = Offset(tx, ty)
                            )
                        }
                    }
                    for (drone in snapshot.drones) {
                        if (!drone.active) continue
                        val dx = toMiniX(drone.x)
                        val dy = toMiniY(drone.z)
                        if (dx in -6f..(size.width + 6f) && dy in -6f..(size.height + 6f)) {
                            drawCircle(
                                color = AmberDoor,
                                radius = 2.6f,
                                center = Offset(dx, dy)
                            )
                        }
                    }

                    // Nature Props (Trees, Palms, Bushes, Mounds, Webs)
                    for (prop in snapshot.natureProps) {
                        val nx = toMiniX(prop.x)
                        val ny = toMiniY(prop.z)
                        if (nx in -4f..(size.width + 4f) && ny in -4f..(size.height + 4f)) {
                            val propColor = when (prop.type) {
                                com.example.game.NaturePropType.SPIDER_WEB ->
                                    if (prop.isTorn) IceTextSecondary.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.7f)
                                com.example.game.NaturePropType.ANTHILL,
                                com.example.game.NaturePropType.TERMITE_MOUND -> AmberDoor.copy(alpha = 0.65f)
                                else -> EmeraldSafe.copy(alpha = 0.50f)
                            }
                            drawCircle(
                                color = propColor,
                                radius = 2.0f,
                                center = Offset(nx, ny)
                            )
                        }
                    }

                    // Shima Insects (glow brighter in Night Mode for fireflies/moths)
                    for (insect in snapshot.insects) {
                        val ix = toMiniX(insect.x)
                        val iy = toMiniY(insect.z)
                        if (ix in -4f..(size.width + 4f) && iy in -4f..(size.height + 4f)) {
                            drawCircle(
                                color = Color(
                                    red = insect.species.primaryColor.first,
                                    green = insect.species.primaryColor.second,
                                    blue = insect.species.primaryColor.third,
                                    alpha = 0.85f
                                ),
                                radius = 1.6f,
                                center = Offset(ix, iy)
                            )
                        }
                    }

                    // Friendly Allies
                    for (ally in snapshot.allies) {
                        val ax = toMiniX(ally.x)
                        val ay = toMiniY(ally.z)
                        drawCircle(
                            color = EmeraldSafe,
                            radius = 2.8f,
                            center = Offset(ax, ay)
                        )
                    }

                    // Active Objectives: Uncollected Energy Cores (or edge beacon if off-radar)
                    val margin = 7f
                    for (core in snapshot.cores) {
                        if (core.collected) continue
                        val ox = toMiniX(core.x)
                        val oy = toMiniY(core.z)
                        val inside = ox in margin..(size.width - margin) && oy in margin..(size.height - margin)
                        if (inside) {
                            val r = 4.8f * (0.9f + 0.15f * pulse)
                            val diamond = Path().apply {
                                moveTo(ox, oy - r)
                                lineTo(ox + r, oy)
                                lineTo(ox, oy + r)
                                lineTo(ox - r, oy)
                                close()
                            }
                            drawPath(diamond, color = CyanPulse)
                            drawCircle(
                                color = CyanPulse.copy(alpha = 0.35f * pulse),
                                radius = r * 1.6f,
                                center = Offset(ox, oy)
                            )
                        } else {
                            // Edge directional beacon pointing to objective in level coords
                            val clampedX = ox.coerceIn(margin, size.width - margin)
                            val clampedY = oy.coerceIn(margin, size.height - margin)
                            drawCircle(
                                color = CyanPulse.copy(alpha = pulse),
                                radius = 3.4f,
                                center = Offset(clampedX, clampedY)
                            )
                        }
                    }

                    // If all 3 cores collected and Extraction Zone is off-radar, pin emerald edge beacon
                    if (readyToExtract) {
                        val insideExt = extX in margin..(size.width - margin) && extY in margin..(size.height - margin)
                        if (!insideExt) {
                            val bx = extX.coerceIn(margin, size.width - margin)
                            val by = extY.coerceIn(margin, size.height - margin)
                            drawCircle(
                                color = EmeraldSafe.copy(alpha = pulse),
                                radius = 4.2f,
                                center = Offset(bx, by)
                            )
                        }
                    }

                    // Player Location & Heading Cone at center
                    val fwdX = sin(snapshot.player.rotY)
                    val fwdZ = cos(snapshot.player.rotY)
                    val len = hypot(fwdX, fwdZ).coerceAtLeast(0.001f)
                    val dirX = fwdX / len
                    val dirY = fwdZ / len
                    val perpX = -dirY
                    val perpY = dirX

                    val cone = Path().apply {
                        moveTo(cx, cy)
                        lineTo(cx + dirX * 14f + perpX * 6f, cy + dirY * 14f + perpY * 6f)
                        lineTo(cx + dirX * 14f - perpX * 6f, cy + dirY * 14f - perpY * 6f)
                        close()
                    }
                    drawPath(cone, color = CyanPulse.copy(alpha = 0.28f))

                    drawCircle(
                        color = CyanPulse,
                        radius = 4.5f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = IceTextPrimary,
                        radius = 2.4f,
                        center = Offset(cx, cy)
                    )
                }
            }

            // Compact coordinate footer bar inside minimap card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 7.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RADAR",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = CyanPulse
                )
                Text(
                    text = "X:${snapshot.player.x.toInt()} Z:${snapshot.player.z.toInt()}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                    color = IceTextSecondary
                )
            }
        }
    }
}
