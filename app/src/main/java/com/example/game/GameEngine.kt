package com.example.game

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.ArrayDeque
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

sealed interface GameEvent {
    data class Toast(val message: String, val isAlert: Boolean = false) : GameEvent
    data object HapticLight : GameEvent
    data object HapticSuccess : GameEvent
}

class GameEngine {
    private val _snapshot = MutableStateFlow(
        buildInitialSnapshot(GameStatus.MENU, GameMode.RELAXED, CharacterSkin.EXPLORER, isAutoMoving = true)
    )
    val snapshot: StateFlow<GameSnapshot> = _snapshot.asStateFlow()

    @Volatile
    var latestSnapshot: GameSnapshot = _snapshot.value
        private set

    private val _events = MutableSharedFlow<GameEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<GameEvent> = _events.asSharedFlow()

    @Volatile
    private var joyX = 0f

    @Volatile
    private var joyZ = 0f

    private var nextBoltId = 1
    private var nextBurstId = 1
    private var timeSinceHit = 5f
    private var playerFireCooldown = 0f
    private var autoFireCooldown = 0f

    fun setJoystickVector(x: Float, z: Float) {
        joyX = x.coerceIn(-1f, 1f)
        joyZ = z.coerceIn(-1f, 1f)
    }

    @Synchronized
    fun setCharacterSkin(skin: CharacterSkin) {
        publish(latestSnapshot.copy(characterSkin = skin))
    }

    @Synchronized
    fun toggleAutoMove() {
        val cur = latestSnapshot
        val next = !cur.isAutoMoving
        publish(cur.copy(isAutoMoving = next))
        _events.tryEmit(
            GameEvent.Toast(
                if (next) "Piloto automático activado" else "Control manual activado"
            )
        )
        _events.tryEmit(GameEvent.HapticLight)
    }

    @Synchronized
    fun toggleNightMode() {
        val cur = latestSnapshot
        val next = !cur.isNightMode
        publish(cur.copy(isNightMode = next))
        _events.tryEmit(
            GameEvent.Toast(
                if (next) "Modo Noche: luciérnagas y polillas luna activas" else "Modo Día: mariposas y libélulas activas"
            )
        )
        _events.tryEmit(GameEvent.HapticLight)
    }

    @Synchronized
    fun selectLevel(levelNumber: Int) {
        joyX = 0f
        joyZ = 0f
        val cur = latestSnapshot
        publish(
            buildInitialSnapshot(
                status = GameStatus.MENU,
                mode = cur.mode,
                skin = cur.characterSkin,
                isAutoMoving = true,
                levelNumber = levelNumber,
                completedLevels = cur.completedLevels,
                discoveredSpecies = cur.discoveredSpecies,
                isNightMode = cur.isNightMode
            )
        )
    }

    @Synchronized
    fun startGame(mode: GameMode, levelNumber: Int = latestSnapshot.levelNumber) {
        joyX = 0f
        joyZ = 0f
        timeSinceHit = 5f
        playerFireCooldown = 0f
        autoFireCooldown = 0f
        val cur = latestSnapshot
        val fresh = buildInitialSnapshot(
            status = GameStatus.PLAYING,
            mode = mode,
            skin = cur.characterSkin,
            isAutoMoving = true,
            levelNumber = levelNumber,
            completedLevels = cur.completedLevels,
            discoveredSpecies = cur.discoveredSpecies,
            isNightMode = cur.isNightMode
        )
        publish(fresh)
        val greeting = if (mode == GameMode.RELAXED) {
            "Nv.${fresh.levelNumber} ${fresh.levelName}: piloto automático explorando"
        } else {
            "Nv.${fresh.levelNumber} ${fresh.levelName}: ¡recupera los ${fresh.cores.size} núcleos!"
        }
        _events.tryEmit(GameEvent.Toast(greeting))
    }

    @Synchronized
    fun startNextLevel() {
        val cur = latestSnapshot
        val nextLevel = (cur.levelNumber + 1).coerceAtMost(LevelConfig.ALL_LEVELS.size)
        startGame(cur.mode, nextLevel)
    }

    @Synchronized
    fun pauseGame() {
        val cur = latestSnapshot
        if (cur.status == GameStatus.PLAYING) {
            publish(cur.copy(status = GameStatus.PAUSED))
        }
    }

    @Synchronized
    fun resumeGame() {
        val cur = latestSnapshot
        if (cur.status == GameStatus.PAUSED) {
            publish(cur.copy(status = GameStatus.PLAYING))
        }
    }

    @Synchronized
    fun returnToMenu() {
        joyX = 0f
        joyZ = 0f
        publish(latestSnapshot.copy(status = GameStatus.MENU))
    }

    @Synchronized
    fun sendPositivePing(message: String) {
        val cur = latestSnapshot
        val boostedAllies = cur.allies.map { it.copy(cheerTimer = 3.0f) }
        val bursts = cur.bursts.toMutableList()
        boostedAllies.forEach { ally ->
            bursts.add(PulseBurst(id = nextBurstId++, x = ally.x, z = ally.z, colorType = 1, age = 0f))
        }
        publish(cur.copy(allies = boostedAllies, bursts = bursts))
        _events.tryEmit(GameEvent.Toast(message))
        _events.tryEmit(GameEvent.HapticLight)
    }

    @Synchronized
    fun shootAuto() {
        val cur = latestSnapshot
        if (cur.status != GameStatus.PLAYING || playerFireCooldown > 0f) return
        playerFireCooldown = 0.22f

        val px = cur.player.x
        val pz = cur.player.z

        var targetX: Float? = null
        var targetZ: Float? = null
        var bestDist = 16f

        for (drone in cur.drones) {
            if (!drone.active) continue
            val d = hypot(drone.x - px, drone.z - pz)
            if (d < bestDist && hasLineOfSight(px, pz, drone.x, drone.z, cur.walls, cur.doors)) {
                bestDist = d
                targetX = drone.x
                targetZ = drone.z
            }
        }
        for (turret in cur.turrets) {
            if (!turret.active) continue
            val d = hypot(turret.x - px, turret.z - pz)
            if (d < bestDist && hasLineOfSight(px, pz, turret.x, turret.z, cur.walls, cur.doors)) {
                bestDist = d
                targetX = turret.x
                targetZ = turret.z
            }
        }

        val angle = if (targetX != null && targetZ != null) {
            atan2(targetX - px, targetZ - pz)
        } else {
            cur.player.rotY
        }

        val speed = 26f
        val vx = sin(angle) * speed
        val vz = cos(angle) * speed
        val spawnX = px + sin(angle) * 0.9f
        val spawnZ = pz + cos(angle) * 0.9f

        val newBolt = LaserBolt(
            id = nextBoltId++,
            x = spawnX,
            z = spawnZ,
            vx = vx,
            vz = vz,
            isFriendly = true,
            life = 1.15f
        )
        publish(
            cur.copy(
                player = cur.player.copy(rotY = angle, lastShotTime = cur.elapsedTime),
                lasers = cur.lasers + newBolt
            )
        )
        _events.tryEmit(GameEvent.HapticLight)
    }

    @Synchronized
    fun toggleDoorRemote(doorId: String) {
        val cur = latestSnapshot
        val cost = if (cur.mode == GameMode.RELAXED) 0f else 12f
        if (cur.hackEnergy < cost) {
            _events.tryEmit(GameEvent.Toast("Terminal recargando energía...", isAlert = true))
            return
        }
        var toggledOpen = false
        var label = ""
        val updatedDoors = cur.doors.map { door ->
            if (door.id == doorId) {
                toggledOpen = !door.isOpen
                label = door.label
                door.copy(isOpen = toggledOpen)
            } else {
                door
            }
        }
        publish(
            cur.copy(
                hackEnergy = (cur.hackEnergy - cost).coerceAtLeast(0f),
                doors = updatedDoors
            )
        )
        _events.tryEmit(
            GameEvent.Toast(
                if (toggledOpen) "$label abierta remotamente" else "$label sellada remotamente"
            )
        )
        _events.tryEmit(GameEvent.HapticLight)
    }

    @Synchronized
    fun toggleTurretRemote(turretId: String) {
        val cur = latestSnapshot
        val cost = if (cur.mode == GameMode.RELAXED) 0f else 18f
        if (cur.hackEnergy < cost) {
            _events.tryEmit(GameEvent.Toast("Energía de terminal insuficiente", isAlert = true))
            return
        }
        var becameActive = false
        var label = ""
        val updatedTurrets = cur.turrets.map { turret ->
            if (turret.id == turretId) {
                becameActive = !turret.active
                label = turret.label
                turret.copy(
                    active = becameActive,
                    disabledTimer = if (becameActive) 0f else if (cur.mode == GameMode.RELAXED) 999f else 22f
                )
            } else {
                turret
            }
        }
        publish(
            cur.copy(
                hackEnergy = (cur.hackEnergy - cost).coerceAtLeast(0f),
                turrets = updatedTurrets
            )
        )
        _events.tryEmit(
            GameEvent.Toast(
                if (becameActive) "$label reactivada" else "$label desactivada con éxito"
            )
        )
        _events.tryEmit(GameEvent.HapticLight)
    }

    @Synchronized
    fun step(rawDt: Float) {
        val cur = latestSnapshot
        if (cur.status != GameStatus.PLAYING) return
        val dt = rawDt.coerceIn(0.001f, 0.05f)

        playerFireCooldown = max(0f, playerFireCooldown - dt)
        autoFireCooldown = max(0f, autoFireCooldown - dt)
        timeSinceHit += dt

        val isRelaxed = cur.mode == GameMode.RELAXED
        val elapsed = cur.elapsedTime + dt

        var currentDoors = cur.doors
        var currentHackEnergy = cur.hackEnergy
        val bolts = cur.lasers.toMutableList()

        // 1. Player movement: manual joystick overrides; otherwise autonomous BFS pathfinder
        val speed = 10.5f
        val manualMag = hypot(joyX, joyZ)
        var px = cur.player.x
        var pz = cur.player.z
        var rotY = cur.player.rotY
        var moveSpeed = 0f
        var lastShotTime = cur.player.lastShotTime

        if (manualMag > 0.06f) {
            val nx = joyX / max(1f, manualMag)
            val nz = joyZ / max(1f, manualMag)
            val moveScale = min(1f, manualMag)
            moveSpeed = moveScale
            val targetX = px + nx * speed * moveScale * dt
            val targetZ = pz + nz * speed * moveScale * dt

            if (!collidesWithObstacles(targetX, pz, cur.player.radius, cur.walls, currentDoors)) {
                px = targetX
            }
            if (!collidesWithObstacles(px, targetZ, cur.player.radius, cur.walls, currentDoors)) {
                pz = targetZ
            }
            rotY = atan2(nx, nz)
        } else if (cur.isAutoMoving) {
            val targetObjective = pickAutoTarget(px, pz, cur)
            // Compute path ignoring closed doors so autonomous character knows when to unlock one
            val waypoint = findNextWaypoint(
                px,
                pz,
                targetObjective.first,
                targetObjective.second,
                cur.walls,
                cur.worldWidth,
                cur.worldHeight
            )

            // If approaching a closed door anywhere along its span, automatically open it remotely
            val blockingDoor = currentDoors.firstOrNull { d ->
                !d.isOpen && circleIntersectsRect(px, pz, 2.6f, d.x, d.z, d.w, d.d)
            }
            if (blockingDoor != null) {
                val unlockCost = if (isRelaxed) 0f else 12f
                if (currentHackEnergy >= unlockCost) {
                    currentHackEnergy -= unlockCost
                    currentDoors = currentDoors.map {
                        if (it.id == blockingDoor.id) it.copy(isOpen = true) else it
                    }
                    _events.tryEmit(GameEvent.Toast("${blockingDoor.label} abierta automáticamente"))
                }
            }

            val dx = waypoint.first - px
            val dz = waypoint.second - pz
            val wDist = hypot(dx, dz)
            if (wDist > 0.1f) {
                val nx = dx / wDist
                val nz = dz / wDist
                val autoSpeed = 8.4f
                moveSpeed = 0.85f
                val targetX = px + nx * autoSpeed * dt
                val targetZ = pz + nz * autoSpeed * dt

                if (!collidesWithObstacles(targetX, pz, cur.player.radius, cur.walls, currentDoors)) {
                    px = targetX
                }
                if (!collidesWithObstacles(px, targetZ, cur.player.radius, cur.walls, currentDoors)) {
                    pz = targetZ
                }
                rotY = atan2(nx, nz)
            }

            // Auto defensive pulse when a hostile drone/turret is nearby in line of sight
            if (autoFireCooldown <= 0f) {
                val threat = cur.drones.firstOrNull { d ->
                    d.active && hypot(d.x - px, d.z - pz) < 12f &&
                        hasLineOfSight(px, pz, d.x, d.z, cur.walls, currentDoors)
                }?.let { it.x to it.z } ?: cur.turrets.firstOrNull { t ->
                    t.active && hypot(t.x - px, t.z - pz) < 12f &&
                        hasLineOfSight(px, pz, t.x, t.z, cur.walls, currentDoors)
                }?.let { it.x to it.z }

                if (threat != null) {
                    autoFireCooldown = 0.65f
                    lastShotTime = elapsed
                    val ang = atan2(threat.first - px, threat.second - pz)
                    rotY = ang
                    bolts.add(
                        LaserBolt(
                            id = nextBoltId++,
                            x = px + sin(ang) * 0.9f,
                            z = pz + cos(ang) * 0.9f,
                            vx = sin(ang) * 26f,
                            vz = cos(ang) * 26f,
                            isFriendly = true,
                            life = 1.1f
                        )
                    )
                }
            }
        }

        var shield = cur.player.shield
        var oxygen = cur.oxygen
        val inExtractionZone = hypot(px - cur.extractionZone.x, pz - cur.extractionZone.z) <= cur.extractionZone.radius

        if (isRelaxed) {
            if (timeSinceHit > 2.0f) {
                shield = min(100f, shield + 6f * dt)
            }
            oxygen = 100f
        } else {
            oxygen = if (inExtractionZone) {
                min(100f, oxygen + 12f * dt)
            } else {
                max(0f, oxygen - 0.45f * dt)
            }
            if (timeSinceHit > 5.0f) {
                shield = min(100f, shield + 1.5f * dt)
            }
        }

        val orbitTime = if (isRelaxed) cur.orbitTime else max(0f, cur.orbitTime - dt)
        val hackRegenRate = if (isRelaxed) 25f else 6.5f
        val hackEnergy = min(100f, currentHackEnergy + hackRegenRate * dt)

        // 2. Collect Energy Cores
        val bursts = cur.bursts.mapNotNull { burst ->
            val newAge = burst.age + dt
            if (newAge < burst.maxAge) burst.copy(age = newAge) else null
        }.toMutableList()

        var coresCount = 0
        val updatedCores = cur.cores.map { core ->
            if (!core.collected && hypot(px - core.x, pz - core.z) < 1.85f) {
                coresCount++
                shield = min(100f, shield + 15f)
                oxygen = min(100f, oxygen + 25f)
                bursts.add(PulseBurst(id = nextBurstId++, x = core.x, z = core.z, colorType = 0, age = 0f))
                val totalNow = cur.cores.count { it.collected } + 1
                if (totalNow >= cur.cores.size) {
                    _events.tryEmit(GameEvent.Toast("¡$totalNow/${cur.cores.size} Núcleos recuperados! Regresa a la Zona Segura (Azul)"))
                } else {
                    _events.tryEmit(GameEvent.Toast("${core.label} asegurado ($totalNow/${cur.cores.size})"))
                }
                _events.tryEmit(GameEvent.HapticSuccess)
                core.copy(collected = true)
            } else {
                if (core.collected) coresCount++
                core
            }
        }

        // 3. Patrol Drones movement & gentle fire
        val updatedDrones = cur.drones.map { drone ->
            if (!drone.active) {
                val newStun = drone.stunTimer - dt
                if (!isRelaxed && newStun <= 0f) {
                    drone.copy(active = true, hp = 2, stunTimer = 0f)
                } else {
                    drone.copy(stunTimer = max(0f, newStun))
                }
            } else {
                var prog = drone.progress + drone.direction * 0.22f * dt
                var dir = drone.direction
                if (prog >= 1f) {
                    prog = 1f
                    dir = -1f
                } else if (prog <= 0f) {
                    prog = 0f
                    dir = 1f
                }
                val dx = drone.startX + (drone.endX - drone.startX) * prog
                val dz = drone.startZ + (drone.endZ - drone.startZ) * prog

                var cd = drone.fireCooldown - dt
                val distToPlayer = hypot(px - dx, pz - dz)
                if (cd <= 0f && distToPlayer < 10.5f && hasLineOfSight(dx, dz, px, pz, cur.walls, currentDoors)) {
                    cd = if (isRelaxed) 2.9f else 1.85f
                    val ang = atan2(px - dx, pz - dz)
                    val boltSpeed = if (isRelaxed) 11f else 14.5f
                    bolts.add(
                        LaserBolt(
                            id = nextBoltId++,
                            x = dx + sin(ang) * 0.8f,
                            z = dz + cos(ang) * 0.8f,
                            vx = sin(ang) * boltSpeed,
                            vz = cos(ang) * boltSpeed,
                            isFriendly = false,
                            life = 1.4f
                        )
                    )
                }

                drone.copy(x = dx, z = dz, progress = prog, direction = dir, fireCooldown = cd)
            }
        }.toMutableList()

        // 4. Turrets tracking & firing
        val updatedTurrets = cur.turrets.map { turret ->
            if (!turret.active) {
                val rem = turret.disabledTimer - dt
                if (!isRelaxed && rem <= 0f) {
                    turret.copy(active = true, disabledTimer = 0f)
                } else {
                    turret.copy(disabledTimer = max(0f, rem))
                }
            } else {
                val dist = hypot(px - turret.x, pz - turret.z)
                var aim = turret.aimAngle
                var cd = turret.fireCooldown - dt
                if (dist <= turret.range && hasLineOfSight(turret.x, turret.z, px, pz, cur.walls, currentDoors)) {
                    aim = atan2(px - turret.x, pz - turret.z)
                    if (cd <= 0f) {
                        cd = if (isRelaxed) 2.6f else 1.65f
                        val boltSpeed = if (isRelaxed) 11.5f else 15.5f
                        bolts.add(
                            LaserBolt(
                                id = nextBoltId++,
                                x = turret.x + sin(aim) * 0.9f,
                                z = turret.z + cos(aim) * 0.9f,
                                vx = sin(aim) * boltSpeed,
                                vz = cos(aim) * boltSpeed,
                                isFriendly = false,
                                life = 1.4f
                            )
                        )
                    }
                } else {
                    aim += 0.6f * dt
                }
                turret.copy(aimAngle = aim, fireCooldown = cd)
            }
        }.toMutableList()

        // 5. Allied Squadmates follow & support
        val updatedAllies = cur.allies.map { ally ->
            val targetX = px + ally.offsetX
            val targetZ = pz + ally.offsetZ
            val dx = targetX - ally.x
            val dz = targetZ - ally.z
            val dist = hypot(dx, dz)
            var ax = ally.x
            var az = ally.z
            var aRot = ally.rotY
            var allySpeed = 0f

            if (dist > 0.7f) {
                val moveDist = min(dist, 8.2f * dt)
                allySpeed = (moveDist / (8.2f * dt)).coerceIn(0f, 1f)
                val stepX = (dx / dist) * moveDist
                val stepZ = (dz / dist) * moveDist
                if (!collidesWithObstacles(ax + stepX, az, 0.5f, cur.walls, currentDoors)) ax += stepX
                if (!collidesWithObstacles(ax, az + stepZ, 0.5f, cur.walls, currentDoors)) az += stepZ
                aRot = atan2(dx, dz)
            }

            var cd = ally.fireCooldown - dt
            val boostRange = if (ally.cheerTimer > 0f) 13f else 9.5f
            if (cd <= 0f) {
                val nearestDrone = updatedDrones.firstOrNull { d ->
                    d.active && hypot(d.x - ax, d.z - az) < boostRange &&
                        hasLineOfSight(ax, az, d.x, d.z, cur.walls, currentDoors)
                }
                if (nearestDrone != null) {
                    cd = if (ally.cheerTimer > 0f) 1.3f else 2.2f
                    val ang = atan2(nearestDrone.x - ax, nearestDrone.z - az)
                    aRot = ang
                    bolts.add(
                        LaserBolt(
                            id = nextBoltId++,
                            x = ax + sin(ang) * 0.7f,
                            z = az + cos(ang) * 0.7f,
                            vx = sin(ang) * 20f,
                            vz = cos(ang) * 20f,
                            isFriendly = true,
                            life = 0.9f
                        )
                    )
                }
            }

            ally.copy(
                x = ax,
                z = az,
                rotY = aRot,
                cheerTimer = max(0f, ally.cheerTimer - dt),
                fireCooldown = cd,
                moveSpeed = allySpeed
            )
        }

        // 6. Update Laser Bolts & Collisions
        val survivingBolts = mutableListOf<LaserBolt>()
        for (bolt in bolts) {
            val nx = bolt.x + bolt.vx * dt
            val nz = bolt.z + bolt.vz * dt
            val remLife = bolt.life - dt
            if (remLife <= 0f || collidesWithObstacles(nx, nz, 0.18f, cur.walls, currentDoors)) {
                continue
            }

            var consumed = false
            if (bolt.isFriendly) {
                for (i in updatedDrones.indices) {
                    val d = updatedDrones[i]
                    if (d.active && hypot(nx - d.x, nz - d.z) < 0.95f) {
                        val newHp = d.hp - 1
                        if (newHp <= 0) {
                            updatedDrones[i] = d.copy(active = false, hp = 0, stunTimer = 15f)
                            bursts.add(PulseBurst(id = nextBurstId++, x = d.x, z = d.z, colorType = 1, age = 0f))
                        } else {
                            updatedDrones[i] = d.copy(hp = newHp)
                            bursts.add(PulseBurst(id = nextBurstId++, x = nx, z = nz, colorType = 1, age = 0f))
                        }
                        consumed = true
                        break
                    }
                }
                if (!consumed) {
                    for (i in updatedTurrets.indices) {
                        val t = updatedTurrets[i]
                        if (t.active && hypot(nx - t.x, nz - t.z) < 1.05f) {
                            updatedTurrets[i] = t.copy(active = false, disabledTimer = if (isRelaxed) 999f else 12f)
                            bursts.add(PulseBurst(id = nextBurstId++, x = t.x, z = t.z, colorType = 1, age = 0f))
                            _events.tryEmit(GameEvent.Toast("${t.label} en modo espera"))
                            consumed = true
                            break
                        }
                    }
                }
            } else {
                if (hypot(nx - px, nz - pz) < cur.player.radius + 0.25f) {
                    val dmg = if (isRelaxed) 5f else 12f
                    shield = max(0f, shield - dmg)
                    timeSinceHit = 0f
                    bursts.add(PulseBurst(id = nextBurstId++, x = px, z = pz, colorType = 2, age = 0f))
                    _events.tryEmit(GameEvent.HapticLight)
                    consumed = true
                }
            }

            if (!consumed) {
                survivingBolts.add(bolt.copy(x = nx, z = nz, life = remLife))
            }
        }

        // 6b. Update Shima Insects & Register Nearby Species
        val updatedDiscovered = cur.discoveredSpecies.toMutableSet()
        val updatedInsects = cur.insects.map { insect ->
            val sp = insect.species
            val speedFactor = when (sp.locomotion) {
                InsectLocomotion.HOVER_FAST -> 2.1f
                InsectLocomotion.FLUTTER -> 1.15f
                InsectLocomotion.NOCTURNAL_BLINK -> if (cur.isNightMode) 1.55f else 0.7f
                InsectLocomotion.HOP -> 1.35f
                InsectLocomotion.CRAWL -> 0.85f
                InsectLocomotion.SLITHER -> 0.45f
            }
            val newPhase = insect.phase + dt * speedFactor
            val ix = insect.homeX + cos(newPhase) * insect.orbitRadius
            val iz = insect.homeZ + sin(newPhase * 1.3f) * insect.orbitRadius * 0.8f
            val dx = -sin(newPhase) * insect.orbitRadius
            val dz = cos(newPhase * 1.3f) * 1.3f * insect.orbitRadius * 0.8f
            val iRot = atan2(dx, dz)

            val hover = when (sp.locomotion) {
                InsectLocomotion.FLUTTER -> {
                    val nightSleep = if (cur.isNightMode) 0.55f else 1.25f
                    nightSleep + 0.35f * sin(newPhase * 2.4f)
                }
                InsectLocomotion.HOVER_FAST -> 1.35f + 0.25f * sin(newPhase * 3.1f)
                InsectLocomotion.NOCTURNAL_BLINK -> {
                    val base = if (cur.isNightMode) 1.55f else 0.55f
                    base + 0.32f * sin(newPhase * 2.0f)
                }
                InsectLocomotion.HOP -> 0.14f + abs(sin(newPhase * 2.6f)) * 0.55f
                InsectLocomotion.CRAWL -> 0.14f
                InsectLocomotion.SLITHER -> 0.12f
            }

            if (hypot(px - ix, pz - iz) < 4.5f && updatedDiscovered.add(sp)) {
                _events.tryEmit(
                    GameEvent.Toast("Bio-Escáner: ${sp.displayName} (${updatedDiscovered.size}/${InsectSpecies.entries.size})")
                )
            }

            insect.copy(
                x = ix,
                z = iz,
                phase = newPhase,
                rotY = iRot,
                hoverY = hover
            )
        }

        // 6c. Update Shima Nature Props (Spider Web tears when walked through; Palms drop coconuts)
        val updatedProps = cur.natureProps.map { prop ->
            when (prop.type) {
                NaturePropType.SPIDER_WEB -> {
                    if (!prop.isTorn && hypot(px - prop.x, pz - prop.z) < 1.85f) {
                        bursts.add(PulseBurst(id = nextBurstId++, x = prop.x, z = prop.z, colorType = 0, age = 0f))
                        _events.tryEmit(GameEvent.Toast("¡Telaraña rasgada al atravesarla!"))
                        _events.tryEmit(GameEvent.HapticLight)
                        prop.copy(isTorn = true)
                    } else {
                        prop
                    }
                }
                NaturePropType.PALM_COCONUT_A, NaturePropType.PALM_COCONUT_B -> {
                    val hitByPlayer = hypot(px - prop.x, pz - prop.z) < 2.6f
                    val hitByBolt = !prop.coconutsDropped && survivingBolts.any { b ->
                        b.isFriendly && hypot(b.x - prop.x, b.z - prop.z) < 1.9f
                    }
                    if (!prop.coconutsDropped && (hitByPlayer || hitByBolt)) {
                        _events.tryEmit(GameEvent.Toast("¡Palmera sacudida: cocos cayendo!"))
                        _events.tryEmit(GameEvent.HapticLight)
                        prop.copy(coconutsDropped = true, coconutDropTimer = 0.01f)
                    } else if (prop.coconutsDropped) {
                        prop.copy(coconutDropTimer = prop.coconutDropTimer + dt)
                    } else {
                        prop
                    }
                }
                else -> prop
            }
        }

        // 7. Auto-Advance Level / Comfort Retreat Check
        if (coresCount >= updatedCores.size && inExtractionZone) {
            val updatedCompleted = cur.completedLevels + cur.levelNumber
            val nextLevelNumber = if (cur.levelNumber < LevelConfig.ALL_LEVELS.size) {
                cur.levelNumber + 1
            } else {
                1
            }
            val nextSnapshot = buildInitialSnapshot(
                status = GameStatus.PLAYING,
                mode = cur.mode,
                skin = cur.characterSkin,
                isAutoMoving = cur.isAutoMoving,
                levelNumber = nextLevelNumber,
                completedLevels = updatedCompleted,
                discoveredSpecies = updatedDiscovered,
                isNightMode = cur.isNightMode
            )
            publish(nextSnapshot)
            _events.tryEmit(GameEvent.HapticSuccess)
            _events.tryEmit(
                GameEvent.Toast(
                    "¡Nv.${cur.levelNumber} completado! Iniciando Nv.${nextSnapshot.levelNumber}: ${nextSnapshot.levelName}"
                )
            )
            return
        }

        val nextStatus = when {
            !isRelaxed && (shield <= 0f || oxygen <= 0f || orbitTime <= 0f) -> {
                GameStatus.RETREAT
            }
            isRelaxed && shield <= 0f -> {
                shield = 35f
                _events.tryEmit(GameEvent.Toast("Escudo estabilizado automáticamente"))
                GameStatus.PLAYING
            }
            else -> GameStatus.PLAYING
        }

        val updatedCompleted = cur.completedLevels

        publish(
            cur.copy(
                completedLevels = updatedCompleted,
                discoveredSpecies = updatedDiscovered,
                status = nextStatus,
                elapsedTime = elapsed,
                oxygen = oxygen,
                orbitTime = orbitTime,
                hackEnergy = hackEnergy,
                coresCollected = coresCount,
                player = cur.player.copy(
                    x = px,
                    z = pz,
                    rotY = rotY,
                    shield = shield,
                    moveSpeed = moveSpeed,
                    lastShotTime = lastShotTime
                ),
                doors = currentDoors,
                turrets = updatedTurrets,
                drones = updatedDrones,
                cores = updatedCores,
                allies = updatedAllies,
                lasers = survivingBolts,
                bursts = bursts,
                natureProps = updatedProps,
                insects = updatedInsects
            )
        )
    }

    private fun pickAutoTarget(px: Float, pz: Float, snap: GameSnapshot): Pair<Float, Float> {
        val nextCore = snap.cores
            .filter { !it.collected }
            .minByOrNull { hypot(it.x - px, it.z - pz) }
        return if (nextCore != null) {
            nextCore.x to nextCore.z
        } else {
            snap.extractionZone.x to snap.extractionZone.z
        }
    }

    private fun findNextWaypoint(
        startX: Float,
        startZ: Float,
        goalX: Float,
        goalZ: Float,
        walls: List<WallDef>,
        worldWidth: Float,
        worldHeight: Float
    ): Pair<Float, Float> {
        val step = 2f
        val cols = (worldWidth / step).toInt()
        val rows = (worldHeight / step).toInt()

        val sx = ((startX / step).roundToInt()).coerceIn(1, cols - 2)
        val sz = ((startZ / step).roundToInt()).coerceIn(1, rows - 2)
        val gx = ((goalX / step).roundToInt()).coerceIn(1, cols - 2)
        val gz = ((goalZ / step).roundToInt()).coerceIn(1, rows - 2)

        if (sx == gx && sz == gz) return goalX to goalZ

        val total = cols * rows
        val parent = IntArray(total) { -1 }
        val visited = BooleanArray(total)
        val queue = ArrayDeque<Int>()

        val startIdx = sz * cols + sx
        val goalIdx = gz * cols + gx
        visited[startIdx] = true
        queue.add(startIdx)

        val dirs = arrayOf(
            intArrayOf(1, 0), intArrayOf(-1, 0),
            intArrayOf(0, 1), intArrayOf(0, -1),
            intArrayOf(1, 1), intArrayOf(1, -1),
            intArrayOf(-1, 1), intArrayOf(-1, -1)
        )

        var found = false
        while (queue.isNotEmpty()) {
            val curIdx = queue.removeFirst()
            if (curIdx == goalIdx) {
                found = true
                break
            }
            val cx = curIdx % cols
            val cz = curIdx / cols
            for (d in dirs) {
                val nx = cx + d[0]
                val nz = cz + d[1]
                if (nx !in 1 until (cols - 1) || nz !in 1 until (rows - 1)) continue
                val nIdx = nz * cols + nx
                if (visited[nIdx]) continue

                val wx = nx * step
                val wz = nz * step
                if (collidesWithWallsOnly(wx, wz, 0.72f, walls)) continue
                // Prevent diagonal corner cutting through walls
                if (d[0] != 0 && d[1] != 0) {
                    if (collidesWithWallsOnly((cx + d[0]) * step, cz * step, 0.72f, walls) ||
                        collidesWithWallsOnly(cx * step, (cz + d[1]) * step, 0.72f, walls)
                    ) continue
                }
                visited[nIdx] = true
                parent[nIdx] = curIdx
                queue.add(nIdx)
            }
        }

        if (!found) return goalX to goalZ

        val path = ArrayList<Int>()
        var curr = goalIdx
        while (curr != -1 && curr != startIdx) {
            path.add(curr)
            curr = parent[curr]
        }
        if (path.isEmpty()) return goalX to goalZ
        // path.last() is the first step after startIdx; advance one cell if we're already close to it
        var chosenIdx = path.last()
        if (path.size >= 2) {
            val wx = (chosenIdx % cols) * step
            val wz = (chosenIdx / cols) * step
            if (hypot(wx - startX, wz - startZ) < 1.1f) {
                chosenIdx = path[path.size - 2]
            }
        }
        return (chosenIdx % cols) * step to (chosenIdx / cols) * step
    }

    private fun publish(snapshot: GameSnapshot) {
        latestSnapshot = snapshot
        _snapshot.value = snapshot
    }

    private fun buildInitialSnapshot(
        status: GameStatus,
        mode: GameMode,
        skin: CharacterSkin,
        isAutoMoving: Boolean,
        levelNumber: Int = 1,
        completedLevels: Set<Int> = emptySet(),
        discoveredSpecies: Set<InsectSpecies> = emptySet(),
        isNightMode: Boolean = false
    ): GameSnapshot {
        val level = LevelConfig.getLevel(levelNumber)
        return GameSnapshot(
            levelNumber = level.number,
            levelName = level.name,
            completedLevels = completedLevels,
            worldWidth = level.worldWidth,
            worldHeight = level.worldHeight,
            isTropicalBioDome = level.isTropicalBioDome,
            isNightMode = isNightMode,
            status = status,
            mode = mode,
            characterSkin = skin,
            isAutoMoving = isAutoMoving,
            elapsedTime = 0f,
            oxygen = 100f,
            orbitTime = level.orbitSeconds,
            hackEnergy = 100f,
            coresCollected = 0,
            player = PlayerState(x = level.spawnX, z = level.spawnZ, rotY = 1.5708f, shield = 100f),
            extractionZone = ExtractionZone(x = level.spawnX, z = level.spawnZ, radius = 5f),
            walls = level.walls,
            doors = level.doors,
            turrets = level.turrets,
            drones = level.drones,
            cores = level.cores,
            allies = level.allies,
            lasers = emptyList(),
            bursts = emptyList(),
            natureProps = level.natureProps,
            insects = level.insects,
            discoveredSpecies = discoveredSpecies
        )
    }

    private fun collidesWithWallsOnly(
        cx: Float,
        cz: Float,
        radius: Float,
        walls: List<WallDef>
    ): Boolean {
        for (w in walls) {
            if (circleIntersectsRect(cx, cz, radius, w.x, w.z, w.w, w.d)) return true
        }
        return false
    }

    private fun collidesWithObstacles(
        cx: Float,
        cz: Float,
        radius: Float,
        walls: List<WallDef>,
        doors: List<DoorState>
    ): Boolean {
        for (w in walls) {
            if (circleIntersectsRect(cx, cz, radius, w.x, w.z, w.w, w.d)) return true
        }
        for (d in doors) {
            if (!d.isOpen && circleIntersectsRect(cx, cz, radius, d.x, d.z, d.w, d.d)) return true
        }
        return false
    }

    private fun circleIntersectsRect(
        cx: Float,
        cz: Float,
        radius: Float,
        rx: Float,
        rz: Float,
        rw: Float,
        rd: Float
    ): Boolean {
        val halfW = rw * 0.5f
        val halfD = rd * 0.5f
        val closestX = cx.coerceIn(rx - halfW, rx + halfW)
        val closestZ = cz.coerceIn(rz - halfD, rz + halfD)
        val dx = cx - closestX
        val dz = cz - closestZ
        return dx * dx + dz * dz < radius * radius
    }

    private fun hasLineOfSight(
        x1: Float,
        z1: Float,
        x2: Float,
        z2: Float,
        walls: List<WallDef>,
        doors: List<DoorState>
    ): Boolean {
        val dist = hypot(x2 - x1, z2 - z1)
        val steps = max(2, (dist * 2f).toInt())
        for (i in 1 until steps) {
            val t = i.toFloat() / steps.toFloat()
            val sx = x1 + (x2 - x1) * t
            val sz = z1 + (z2 - z1) * t
            for (w in walls) {
                if (abs(sx - w.x) <= w.w * 0.5f && abs(sz - w.z) <= w.d * 0.5f) return false
            }
            for (d in doors) {
                if (!d.isOpen && abs(sx - d.x) <= d.w * 0.5f && abs(sz - d.z) <= d.d * 0.5f) return false
            }
        }
        return true
    }
}
