package com.example.game

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

class VillageSimulation(context: Context, val audio: VillageAudioEngine) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("mera_gaon_save", Context.MODE_PRIVATE)

    // World entities
    val buildings = VillageWorldData.buildings
    val trees = VillageWorldData.trees
    val cropPatches = VillageWorldData.cropPatches
    val props = VillageWorldData.props
    val vehicles = VillageWorldData.createInitialVehicles()
    val animals = VillageWorldData.createInitialAnimals()
    val npcs = VillageWorldData.createInitialNpcs()

    // Player & camera state
    @Volatile var gameStarted = false
    @Volatile var playerX = -6f
    @Volatile var playerZ = 18f
    @Volatile var playerYaw = 155f // facing toward home/chowk
    @Volatile var playerWalkCycle = 0f
    @Volatile var playerSpeed = 0f
    @Volatile var playerActionTimer = 0f
    @Volatile var isRunning = false

    @Volatile var currentVehicle: VehicleEntity? = null
    @Volatile var currentInterior: InteriorId = InteriorId.NONE

    // Interior local position
    @Volatile var indoorX = 0f
    @Volatile var indoorZ = 2.8f
    @Volatile var indoorYaw = 180f

    // Orbit camera state
    @Volatile var camYawDeg = 180f
    @Volatile var camPitchDeg = 20f
    @Volatile var camDist = 9.5f

    // Movement input from virtual joystick
    @Volatile var inputMoveX = 0f // -1..1
    @Volatile var inputMoveY = 0f // -1..1 (forward positive)

    // Time, weather & world animation
    @Volatile var timeHours = 7.5f
    @Volatile var dayNumber = 1
    @Volatile var weather = WeatherType.SUNNY
        private set
    @Volatile var worldTime = 0f
    @Volatile var tubewellActiveTimer = 0f
    @Volatile var handpumpActiveTimer = 0f
    @Volatile var cropsWatered = false
    @Volatile var radioPlaying = false
    @Volatile var radioStationIndex = 0
    @Volatile var lanternLit = false
    @Volatile var autoWeatherTimer = 110f

    // Economy & inventory (loaded from SharedPreferences)
    @Volatile var rupees = prefs.getInt("rupees", 120)
    @Volatile var energy = prefs.getInt("energy", 95)
    @Volatile var wheatHarvestedCount = prefs.getInt("wheat_count", 0)
    @Volatile var milkCollectedCount = prefs.getInt("milk_count", 0)
    private val inventory: MutableMap<String, Int> = mutableMapOf<String, Int>().apply {
        VillageWorldData.shopItems.forEach { item ->
            val count = prefs.getInt("inv_${item.id}", if (item.id == "mango_candy") 1 else 0)
            if (count > 0) put(item.id, count)
        }
    }
    private val quizzesAnswered: MutableSet<String> =
        prefs.getStringSet("quizzes", emptySet())?.toMutableSet() ?: mutableSetOf()

    // UI overlay state
    @Volatile var showEnglishSubtitles = prefs.getBoolean("sub_en", true)
    @Volatile var activeDialogue: ActiveDialogueState? = null
    @Volatile var activeDialogueNpc: NpcEntity? = null
    @Volatile var shopOpen = false
    @Volatile var bagOpen = false
    @Volatile var mapOpen = false
    @Volatile var settingsOpen = false
    @Volatile var charpaiOpen = false
    @Volatile var toastMessage: String? = null
    @Volatile var toastTimer = 0f

    @Volatile private var lastPrompt: InteractPrompt? = null
    private var hudThrottle = 0f

    private val _hudState = MutableStateFlow(buildSnapshot())
    val hudState: StateFlow<HudSnapshot> = _hudState.asStateFlow()

    @Volatile private var lastTimeMs = System.currentTimeMillis()

    fun startGame() {
        gameStarted = true
        audio.playDoor()
        showToast("नमस्ते! मेरा गाँव (1994) में आपका स्वागत है")
        pushSnapshot()
    }

    fun updateFrame() {
        val now = System.currentTimeMillis()
        val rawDt = (now - lastTimeMs) / 1000f
        lastTimeMs = now
        val dt = rawDt.coerceIn(0.001f, 0.06f)

        worldTime += dt

        // Advance toast
        if (toastTimer > 0f) {
            toastTimer -= dt
            if (toastTimer <= 0f) toastMessage = null
        }

        if (playerActionTimer > 0f) playerActionTimer -= dt
        if (tubewellActiveTimer > 0f) tubewellActiveTimer -= dt
        if (handpumpActiveTimer > 0f) handpumpActiveTimer -= dt

        // Update time of day smoothly (approx 1 real sec = 1.2 game minutes => 1 full day ~20 min)
        if (gameStarted && !charpaiOpen && activeDialogue == null && !shopOpen) {
            timeHours += dt * 0.02f
            if (timeHours >= 24f) {
                timeHours -= 24f
                dayNumber += 1
            }
            // Subtle auto weather change every ~2 min
            autoWeatherTimer -= dt
            if (autoWeatherTimer <= 0f) {
                autoWeatherTimer = 115f
                weather = when (weather) {
                    WeatherType.SUNNY -> WeatherType.CLOUDY
                    WeatherType.CLOUDY -> WeatherType.RAINY
                    WeatherType.RAINY -> WeatherType.SUNNY
                }
            }
        }

        // Sync audio state
        audio.weather = weather
        audio.timeHours = timeHours
        audio.radioPlaying = radioPlaying
        audio.drivingVehicle = currentVehicle?.type
        audio.vehicleSpeedRatio = currentVehicle?.let { abs(it.speed) / it.type.maxSpeed } ?: 0f

        // Update NPCs & animals continuously for a living world
        updateNpcs(dt)
        updateAnimals(dt)

        // Update player/vehicle movement when gameplay is active and no modal covers controls
        val controlsLocked = !gameStarted || activeDialogue != null || shopOpen || bagOpen || mapOpen || charpaiOpen
        if (!controlsLocked) {
            if (currentInterior != InteriorId.NONE) {
                updateIndoorMovement(dt)
            } else if (currentVehicle != null) {
                updateVehicleDriving(dt, currentVehicle!!)
            } else {
                updatePlayerWalk(dt)
            }
        } else {
            playerSpeed *= 0.85f
            currentVehicle?.let { it.speed *= 0.9f }
        }

        // Update vehicle horn visual pulse
        vehicles.forEach { if (it.hornPulse > 0f) it.hornPulse -= dt }

        // Compute nearest interactive prompt
        lastPrompt = if (gameStarted && !controlsLocked) findNearestPrompt() else null

        // Push HUD snapshot at ~15 Hz to keep Compose silky smooth
        hudThrottle += dt
        if (hudThrottle >= 0.066f) {
            hudThrottle = 0f
            pushSnapshot()
        }
    }

    private fun updatePlayerWalk(dt: Float) {
        val ix = inputMoveX
        val iy = inputMoveY
        val mag = hypot(ix, iy).coerceAtMost(1f)
        if (mag > 0.08f) {
            // Convert joystick relative to camera yaw
            val yawRad = Math.toRadians(camYawDeg.toDouble())
            val forwardX = -sin(yawRad).toFloat()
            val forwardZ = -cos(yawRad).toFloat()
            val rightX = cos(yawRad).toFloat()
            val rightZ = -sin(yawRad).toFloat()

            val dirX = forwardX * iy + rightX * ix
            val dirZ = forwardZ * iy + rightZ * ix
            val len = hypot(dirX, dirZ).coerceAtLeast(0.001f)
            val nx = dirX / len
            val nz = dirZ / len

            val candyBoost = if ((inventory["mango_candy"] ?: 0) > 0) 1.06f else 1.0f
            val baseSpeed = if (isRunning) 7.6f else 4.2f
            val targetSpeed = baseSpeed * mag * candyBoost
            playerSpeed += (targetSpeed - playerSpeed) * (dt * 10f).coerceAtMost(1f)

            val moveX = nx * playerSpeed * dt
            val moveZ = nz * playerSpeed * dt
            val resolved = resolveWorldCollision(playerX + moveX, playerZ + moveZ, 0.55f)
            playerX = resolved.x
            playerZ = resolved.z

            val targetYaw = Math.toDegrees(atan2(nx.toDouble(), nz.toDouble())).toFloat()
            playerYaw = lerpAngle(playerYaw, targetYaw, dt * 11f)
            playerWalkCycle += dt * (playerSpeed * 2.2f)
        } else {
            playerSpeed *= (1f - dt * 12f).coerceAtLeast(0f)
        }
    }

    private fun updateIndoorMovement(dt: Float) {
        val ix = inputMoveX
        val iy = inputMoveY
        val mag = hypot(ix, iy).coerceAtMost(1f)
        if (mag > 0.08f) {
            val yawRad = Math.toRadians(camYawDeg.toDouble())
            val fx = -sin(yawRad).toFloat()
            val fz = -cos(yawRad).toFloat()
            val rx = cos(yawRad).toFloat()
            val rz = -sin(yawRad).toFloat()
            val dx = fx * iy + rx * ix
            val dz = fz * iy + rz * ix
            val len = hypot(dx, dz).coerceAtLeast(0.001f)
            val nx = dx / len
            val nz = dz / len
            val spd = 3.8f * mag
            playerSpeed = spd
            indoorX = (indoorX + nx * spd * dt).coerceIn(-4.8f, 4.8f)
            indoorZ = (indoorZ + nz * spd * dt).coerceIn(-3.6f, 4.4f)
            val targetYaw = Math.toDegrees(atan2(nx.toDouble(), nz.toDouble())).toFloat()
            indoorYaw = lerpAngle(indoorYaw, targetYaw, dt * 10f)
            playerWalkCycle += dt * (spd * 2.3f)
        } else {
            playerSpeed = 0f
        }
    }

    private fun updateVehicleDriving(dt: Float, v: VehicleEntity) {
        val spec = v.type
        val throttle = inputMoveY
        val steer = inputMoveX

        if (abs(throttle) > 0.06f) {
            v.speed += throttle * spec.accel * dt
        } else {
            val drag = 3.2f * dt
            if (abs(v.speed) <= drag) v.speed = 0f
            else v.speed -= kotlin.math.sign(v.speed) * drag
        }
        v.speed = v.speed.coerceIn(-spec.maxSpeed * 0.4f, spec.maxSpeed)
        v.steerAngle = steer * 26f

        if (abs(v.speed) > 0.15f) {
            val dirSign = if (v.speed >= 0f) 1f else -1f
            val turn = -steer * spec.turnRate * dirSign * (abs(v.speed) / spec.maxSpeed).coerceIn(0.35f, 1f) * 58f * dt
            v.yaw += turn
            // Smooth camera follow slightly behind vehicle
            camYawDeg = lerpAngle(camYawDeg, v.yaw + 180f, dt * 2.8f)
        }

        val rad = Math.toRadians(v.yaw.toDouble())
        val dx = sin(rad).toFloat() * v.speed * dt
        val dz = cos(rad).toFloat() * v.speed * dt
        val next = resolveWorldCollision(v.x + dx, v.z + dz, if (v.type == VehicleType.BULLOCK_CART) 1.7f else 1.25f)
        val hitWall = hypot(next.x - (v.x + dx), next.z - (v.z + dz)) > 0.05f
        v.x = next.x
        v.z = next.z
        if (hitWall) v.speed *= 0.25f

        v.wheelAngle += v.speed * dt * 2.6f
        playerX = v.x
        playerZ = v.z
        playerYaw = v.yaw
        playerWalkCycle += dt * abs(v.speed) * 1.4f
    }

    private fun updateNpcs(dt: Float) {
        for (npc in npcs) {
            if (npc.talking && activeDialogueNpc?.id == npc.id) {
                npc.speed = 0f
                val dx = playerX - npc.x
                val dz = playerZ - npc.z
                npc.yaw = lerpAngle(npc.yaw, Math.toDegrees(atan2(dx.toDouble(), dz.toDouble())).toFloat(), dt * 8f)
                continue
            }
            if (npc.speechTimer > 0f) {
                npc.speechTimer -= dt
                if (npc.speechTimer <= 0f) npc.speechBubbleHi = ""
            }
            val routine = npc.routines.firstOrNull { timeHours >= it.startHour && timeHours < it.endHour }
                ?: npc.routines.first()
            npc.indoor = routine.indoor
            npc.expression = routine.expression

            val tx = routine.x
            val tz = routine.z
            val dx = tx - npc.x
            val dz = tz - npc.z
            val dist = hypot(dx, dz)
            if (dist > 0.45f) {
                val moveSpd = if (npc.role == NpcRole.SCHOOL_STUDENT) 2.2f else 1.65f
                val step = moveSpd * dt
                val nx = dx / dist
                val nz = dz / dist
                npc.x += nx * step.coerceAtMost(dist)
                npc.z += nz * step.coerceAtMost(dist)
                npc.yaw = lerpAngle(npc.yaw, Math.toDegrees(atan2(nx.toDouble(), nz.toDouble())).toFloat(), dt * 6f)
                npc.speed = moveSpd
                npc.walkCycle += dt * moveSpd * 3.1f
            } else {
                npc.speed = 0f
                // Occasional subtle ambient bubble for students/villagers
                if (npc.speechTimer <= 0f && ((worldTime.toInt() + npc.id.hashCode()) % 18 == 0)) {
                    npc.speechBubbleHi = npc.ambientLineHi
                    npc.speechTimer = 3.2f
                }
            }
        }
    }

    private fun updateAnimals(dt: Float) {
        for (a in animals) {
            a.grazePhase += dt * 1.4f
            val dx = a.targetX - a.x
            val dz = a.targetZ - a.z
            val dist = hypot(dx, dz)
            if (dist > 0.4f) {
                val spd = 0.65f
                a.x += (dx / dist) * spd * dt
                a.z += (dz / dist) * spd * dt
                a.yaw = lerpAngle(a.yaw, Math.toDegrees(atan2(dx.toDouble(), dz.toDouble())).toFloat(), dt * 3f)
            } else {
                a.idleTimer -= dt
                if (a.idleTimer <= 0f) {
                    a.idleTimer = 4f + (Math.random() * 5.0).toFloat()
                    val angle = Math.random() * Math.PI * 2.0
                    val r = 2f + Math.random().toFloat() * 5.5f
                    a.targetX = a.homeX + (cos(angle) * r).toFloat()
                    a.targetZ = a.homeZ + (sin(angle) * r).toFloat()
                }
            }
        }
    }

    private fun resolveWorldCollision(nx: Float, nz: Float, radius: Float): Vec2 {
        val lim = VillageWorldData.WORLD_HALF_SIZE - 4f
        var rx = nx.coerceIn(-lim, lim)
        var rz = nz.coerceIn(-lim, lim)

        // Keep outside deep pond water
        val pdx = (rx - VillageWorldData.POND_X) / (VillageWorldData.POND_RADIUS_X - 1.5f)
        val pdz = (rz - VillageWorldData.POND_Z) / (VillageWorldData.POND_RADIUS_Z - 1.5f)
        val pdist = sqrt(pdx * pdx + pdz * pdz)
        if (pdist < 1f && pdist > 0.001f) {
            val scale = 1f / pdist
            rx = VillageWorldData.POND_X + pdx * scale * (VillageWorldData.POND_RADIUS_X - 1.5f)
            rz = VillageWorldData.POND_Z + pdz * scale * (VillageWorldData.POND_RADIUS_Z - 1.5f)
        }

        // Building AABBs
        for (b in buildings) {
            val hw = (if (abs(b.rotationDeg - 90f) < 5f) b.depth else b.width) * 0.5f + radius
            val hd = (if (abs(b.rotationDeg - 90f) < 5f) b.width else b.depth) * 0.5f + radius
            val dx = rx - b.x
            val dz = rz - b.z
            if (abs(dx) < hw && abs(dz) < hd) {
                val penX = hw - abs(dx)
                val penZ = hd - abs(dz)
                if (penX < penZ) {
                    rx += if (dx >= 0f) penX else -penX
                } else {
                    rz += if (dz >= 0f) penZ else -penZ
                }
            }
        }
        return Vec2(rx, rz)
    }

    private fun findNearestPrompt(): InteractPrompt? {
        if (currentInterior != InteriorId.NONE) {
            // Exit door at z > 3.0
            if (indoorZ > 2.5f && abs(indoorX) < 2.2f) {
                return InteractPrompt(PromptActionType.EXIT_BUILDING, "बाहर निकलें", "Exit Building", "exit")
            }
            when (currentInterior) {
                InteriorId.HOME -> {
                    if (hypot(indoorX + 2.4f, indoorZ + 1.0f) < 2.8f) {
                        return InteractPrompt(PromptActionType.REST_CHARPAI, "चारपाई पर आराम करें", "Rest on Charpai", "charpai")
                    }
                    if (hypot(indoorX - 2.3f, indoorZ + 1.4f) < 2.8f) {
                        return InteractPrompt(PromptActionType.PLAY_RADIO, "पुराना रेडियो चलाएँ", "Toggle Radio", "radio")
                    }
                }
                InteriorId.KIRANA_SHOP -> {
                    if (indoorZ < 1.8f) {
                        return InteractPrompt(PromptActionType.OPEN_SHOP, "सामान खरीदें", "Open Kirana Shop", "shop")
                    }
                }
                InteriorId.SCHOOL -> {
                    if (indoorZ < -0.5f) {
                        return InteractPrompt(PromptActionType.READ_BLACKBOARD, "ब्लैकबोर्ड पढ़ें", "Read Blackboard", "blackboard")
                    }
                }
                InteriorId.COLLEGE -> {
                    if (indoorZ < -0.5f) {
                        return InteractPrompt(PromptActionType.READ_BLACKBOARD, "नोटिस बोर्ड पढ़ें", "Read Notice Board", "college_board")
                    }
                }
                InteriorId.NONE -> Unit
            }
            return null
        }

        // If driving, prompt is exit vehicle
        currentVehicle?.let {
            return InteractPrompt(PromptActionType.ENTER_VEHICLE, "${it.type.labelHi} से उतरें", "Exit ${it.type.labelEn}", it.id)
        }

        // Check nearby enterable buildings
        for (b in buildings) {
            if (b.interior != InteriorId.NONE) {
                val dx = playerX - (b.x + b.doorOffsetX)
                val dz = playerZ - (b.z + b.doorOffsetZ)
                if (hypot(dx, dz) < 3.6f) {
                    return InteractPrompt(PromptActionType.ENTER_BUILDING, "${b.nameHi} में जाएँ", "Enter ${b.nameEn}", b.id)
                }
            }
        }

        // Check nearby NPCs
        var closestNpc: NpcEntity? = null
        var closestNpcDist = 3.8f
        for (npc in npcs) {
            if (npc.indoor != InteriorId.NONE) continue
            val d = hypot(playerX - npc.x, playerZ - npc.z)
            if (d < closestNpcDist) {
                closestNpcDist = d
                closestNpc = npc
            }
        }
        if (closestNpc != null) {
            return InteractPrompt(
                PromptActionType.TALK,
                "${closestNpc.nameHi} से बात करें",
                "Talk to ${closestNpc.nameEn}",
                closestNpc.id
            )
        }

        // Check nearby vehicles
        var closestVeh: VehicleEntity? = null
        var closestVehDist = 4.6f
        for (v in vehicles) {
            val d = hypot(playerX - v.x, playerZ - v.z)
            if (d < v.type.mountRadius && d < closestVehDist) {
                closestVehDist = d
                closestVeh = v
            }
        }
        if (closestVeh != null) {
            return InteractPrompt(
                PromptActionType.ENTER_VEHICLE,
                "${closestVeh.type.labelHi} चलाएँ",
                "Drive ${closestVeh.type.labelEn}",
                closestVeh.id
            )
        }

        // Interactive village landmarks
        if (hypot(playerX - VillageWorldData.HANDPUMP_X, playerZ - VillageWorldData.HANDPUMP_Z) < 3.4f) {
            return InteractPrompt(PromptActionType.PUMP_WATER, "हैंडपंप से पानी पिएँ", "Pump Cool Water", "handpump")
        }
        if (hypot(playerX - VillageWorldData.TUBEWELL_X, playerZ - VillageWorldData.TUBEWELL_Z) < 4.5f) {
            return InteractPrompt(PromptActionType.RUN_TUBEWELL, "ट्यूबवेल चलाकर सिंचाई करें", "Start Tube Well", "tubewell")
        }
        if (hypot(playerX - VillageWorldData.CHARPAI_HOME_X, playerZ - VillageWorldData.CHARPAI_HOME_Z) < 3.2f) {
            return InteractPrompt(PromptActionType.REST_CHARPAI, "चारपाई पर आराम करें", "Rest on Charpai", "charpai")
        }
        if (hypot(playerX - VillageWorldData.RADIO_OUTSIDE_X, playerZ - VillageWorldData.RADIO_OUTSIDE_Z) < 3.0f) {
            return InteractPrompt(PromptActionType.PLAY_RADIO, "रेडियो स्टेशन बदलें", "Play/Switch Radio", "radio")
        }

        // Harvest wheat in wheat patch
        val wheatPatch = cropPatches.firstOrNull { it.kind == CropKind.WHEAT &&
            abs(playerX - it.x) < it.width * 0.5f && abs(playerZ - it.z) < it.depth * 0.5f
        }
        if (wheatPatch != null) {
            return InteractPrompt(PromptActionType.HARVEST_WHEAT, "गेहूँ काटें (+₹30)", "Harvest Wheat (+₹30)", wheatPatch.id)
        }

        // Milk cows
        val nearCow = animals.firstOrNull { it.kind == AnimalKind.COW && hypot(playerX - it.x, playerZ - it.z) < 4.0f }
        if (nearCow != null) {
            return InteractPrompt(PromptActionType.MILK_COW, "गाय दुहें (+₹20)", "Milk Cow (+₹20)", nearCow.id)
        }

        return null
    }

    fun triggerPrimaryInteract() {
        val prompt = lastPrompt ?: return
        when (prompt.action) {
            PromptActionType.TALK -> {
                val npc = npcs.firstOrNull { it.id == prompt.targetId } ?: return
                openDialogue(npc)
            }
            PromptActionType.ENTER_VEHICLE -> {
                if (currentVehicle != null) {
                    val v = currentVehicle!!
                    currentVehicle = null
                    v.speed = 0f
                    playerX = v.x + cos(Math.toRadians(v.yaw.toDouble())).toFloat() * 2.2f
                    playerZ = v.z - sin(Math.toRadians(v.yaw.toDouble())).toFloat() * 2.2f
                    audio.playDoor()
                    showToast("${v.type.labelHi} से बाहर आ गए")
                } else {
                    val v = vehicles.firstOrNull { it.id == prompt.targetId } ?: return
                    currentVehicle = v
                    camYawDeg = v.yaw + 180f
                    audio.playHorn(v.type)
                    showToast("${v.type.labelHi} चालू है! हॉर्न दबाकर चलाएँ")
                }
            }
            PromptActionType.ENTER_BUILDING -> {
                val b = buildings.firstOrNull { it.id == prompt.targetId } ?: return
                if (b.interior != InteriorId.NONE) {
                    currentInterior = b.interior
                    indoorX = 0f
                    indoorZ = 2.8f
                    indoorYaw = 180f
                    camYawDeg = 0f
                    audio.playDoor()
                    showToast("${b.nameHi} में प्रवेश किया")
                }
            }
            PromptActionType.EXIT_BUILDING -> {
                val prev = currentInterior
                currentInterior = InteriorId.NONE
                playerX = prev.exitX
                playerZ = prev.exitZ
                playerYaw = prev.exitYaw
                camYawDeg = 180f
                audio.playDoor()
                showToast("गाँव की खुली हवा में वापस आ गए")
            }
            PromptActionType.OPEN_SHOP -> {
                shopOpen = true
                audio.playTalk()
            }
            PromptActionType.PUMP_WATER -> {
                handpumpActiveTimer = 3.2f
                playerActionTimer = 1.2f
                energy = (energy + 22).coerceAtMost(100)
                audio.playWaterPump()
                showToast("ठंडा पानी पिया! (+22 ऊर्जा)")
            }
            PromptActionType.RUN_TUBEWELL -> {
                tubewellActiveTimer = 8.0f
                playerActionTimer = 1.4f
                audio.playWaterPump()
                if (!cropsWatered) {
                    cropsWatered = true
                    addRupees(25)
                    showToast("सिंचाई हो गई! रामू काका ने ₹25 दिए")
                } else {
                    showToast("खेतों में ताज़ा पानी बह रहा है!")
                }
            }
            PromptActionType.HARVEST_WHEAT -> {
                playerActionTimer = 1.2f
                wheatHarvestedCount += 1
                energy = (energy - 8).coerceAtLeast(10)
                addRupees(30)
                saveProgress()
                showToast("सुनहरा गेहूँ काटा! (+₹30)")
            }
            PromptActionType.MILK_COW -> {
                playerActionTimer = 1.2f
                milkCollectedCount += 1
                addRupees(20)
                saveProgress()
                showToast("ताज़ा दूध जमा किया! (+₹20)")
            }
            PromptActionType.REST_CHARPAI -> {
                charpaiOpen = true
            }
            PromptActionType.PLAY_RADIO -> {
                if (!radioPlaying) {
                    radioPlaying = true
                } else {
                    radioStationIndex = (radioStationIndex + 1) % VillageWorldData.radioStations.size
                }
                audio.playTalk()
                showToast("📻 ${VillageWorldData.radioStations[radioStationIndex]}")
            }
            PromptActionType.READ_BLACKBOARD -> {
                audio.playTalk()
                if (currentInterior == InteriorId.SCHOOL) {
                    showToast("ब्लैकबोर्ड: क ख ग • विद्या ददाति विनयम्")
                } else {
                    showToast("कॉलेज नोटिस: विज्ञान प्रदर्शनी इस रविवार 10 बजे!")
                }
            }
        }
        pushSnapshot()
    }

    fun triggerHornOrJump() {
        val v = currentVehicle
        if (v != null) {
            v.hornPulse = 0.6f
            audio.playHorn(v.type)
            val msg = when (v.type) {
                VehicleType.BICYCLE -> "ट्रिंग-ट्रिंग! 🔔"
                VehicleType.BULLOCK_CART -> "अरे हटो भैया, बैलगाड़ी आ रही है!"
                else -> "पों-पों! 📯"
            }
            showToast(msg)
        } else {
            playerActionTimer = 0.55f
            isRunning = !isRunning
            showToast(if (isRunning) "दौड़ना चालू (Run Mode)" else "टहलना चालू (Walk Mode)")
        }
        pushSnapshot()
    }

    fun onCameraDrag(deltaX: Float, deltaY: Float) {
        camYawDeg = (camYawDeg - deltaX * 0.24f) % 360f
        camPitchDeg = (camPitchDeg + deltaY * 0.16f).coerceIn(8f, 54f)
    }

    private fun openDialogue(npc: NpcEntity) {
        activeDialogueNpc = npc
        npc.talking = true
        audio.playTalk()
        activeDialogue = VillageDialogues.buildDialogue(
            npc = npc,
            hour = timeHours,
            weather = weather,
            cropsWatered = cropsWatered,
            wheatCount = wheatHarvestedCount,
            milkCount = milkCollectedCount,
            quizzesAnswered = quizzesAnswered
        )
        pushSnapshot()
    }

    fun selectDialogueQuestion(question: DialogueQuestion) {
        val cur = activeDialogue ?: return
        val npc = activeDialogueNpc
        var banner: String? = null
        if (question.quizChoiceCorrect && question.id !in quizzesAnswered && question.rewardRupees > 0) {
            quizzesAnswered += question.id
            addRupees(question.rewardRupees)
            banner = "+₹${question.rewardRupees} शाबाशी इनाम!"
            saveProgress()
        } else {
            audio.playTalk()
        }
        npc?.expression = question.expression
        activeDialogue = cur.copy(
            currentTextHi = question.answerHi,
            currentTextEn = question.answerEn,
            expression = question.expression,
            rewardBanner = banner
        )
        pushSnapshot()
    }

    fun openShopFromDialogue() {
        closeDialogue()
        shopOpen = true
        pushSnapshot()
    }

    fun closeDialogue() {
        activeDialogueNpc?.talking = false
        activeDialogueNpc = null
        activeDialogue = null
        pushSnapshot()
    }

    fun buyShopItem(item: ShopItemDef) {
        if (rupees < item.price) {
            showToast("पर्याप्त रुपये नहीं हैं! खेत या गाय दुहकर कमाएँ")
            return
        }
        rupees -= item.price
        inventory[item.id] = (inventory[item.id] ?: 0) + 1
        if (item.id == "lantern") lanternLit = true
        audio.playCoin()
        saveProgress()
        showToast("${item.nameHi} खरीदी! (-₹${item.price})")
        pushSnapshot()
    }

    fun useInventoryItem(itemId: String) {
        val count = inventory[itemId] ?: 0
        if (count <= 0) return
        val def = VillageWorldData.shopItems.firstOrNull { it.id == itemId } ?: return
        if (def.energyRestore > 0) {
            energy = (energy + def.energyRestore).coerceAtMost(100)
            inventory[itemId] = count - 1
            if ((inventory[itemId] ?: 0) <= 0) inventory.remove(itemId)
            audio.playCoin()
            saveProgress()
            showToast("${def.nameHi} खाई! (+${def.energyRestore} ऊर्जा)")
        } else if (itemId == "lantern") {
            lanternLit = !lanternLit
            showToast(if (lanternLit) "लालटेन जल गई 🏮" else "लालटेन बुझा दी")
        } else {
            showToast("${def.nameHi} थैले में सुरक्षित है")
        }
        pushSnapshot()
    }

    fun changeWeather(newWeather: WeatherType) {
        weather = newWeather
        showToast("मौसम बदला: ${newWeather.labelHi} (${newWeather.labelEn})")
        pushSnapshot()
    }

    fun setTimePreset(hour: Float, labelHi: String) {
        timeHours = hour
        charpaiOpen = false
        energy = 100
        showToast("समय: $labelHi")
        pushSnapshot()
    }

    fun toggleSubtitles() {
        showEnglishSubtitles = !showEnglishSubtitles
        prefs.edit().putBoolean("sub_en", showEnglishSubtitles).apply()
        pushSnapshot()
    }

    fun toggleMusicMute() {
        audio.musicMuted = !audio.musicMuted
        pushSnapshot()
    }

    fun toggleSfxMute() {
        audio.sfxMuted = !audio.sfxMuted
        pushSnapshot()
    }

    fun fastTravel(x: Float, z: Float, labelHi: String) {
        currentInterior = InteriorId.NONE
        currentVehicle = null
        playerX = x
        playerZ = z
        mapOpen = false
        audio.playDoor()
        showToast("पहुँच गए: $labelHi")
        pushSnapshot()
    }

    fun toggleShop(open: Boolean) { shopOpen = open; pushSnapshot() }
    fun toggleBag(open: Boolean) { bagOpen = open; pushSnapshot() }
    fun toggleMap(open: Boolean) { mapOpen = open; pushSnapshot() }
    fun toggleSettings(open: Boolean) { settingsOpen = open; pushSnapshot() }
    fun toggleCharpai(open: Boolean) { charpaiOpen = open; pushSnapshot() }

    private fun addRupees(amount: Int) {
        rupees += amount
        audio.playCoin()
        saveProgress()
    }

    private fun saveProgress() {
        val e = prefs.edit()
            .putInt("rupees", rupees)
            .putInt("energy", energy)
            .putInt("wheat_count", wheatHarvestedCount)
            .putInt("milk_count", milkCollectedCount)
            .putStringSet("quizzes", quizzesAnswered)
        VillageWorldData.shopItems.forEach { item ->
            e.putInt("inv_${item.id}", inventory[item.id] ?: 0)
        }
        e.apply()
    }

    private fun showToast(msg: String) {
        toastMessage = msg
        toastTimer = 2.8f
    }

    private fun formatTime(hour: Float): String {
        val h24 = ((hour.toInt() % 24) + 24) % 24
        val mins = ((hour - hour.toInt()) * 60f).toInt().coerceIn(0, 59)
        val amPm = if (h24 >= 12) "PM" else "AM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return "%02d:%02d %s".format(h12, mins, amPm)
    }

    private fun buildSnapshot(): HudSnapshot {
        val (areaHi, areaEn) = VillageWorldData.areaNameAt(playerX, playerZ, currentInterior)
        val mini = mutableListOf<MinimapEntity>()
        buildings.forEach {
            val k = when (it.type) {
                BuildingType.HOME -> "home"
                BuildingType.KIRANA_SHOP -> "shop"
                BuildingType.SCHOOL -> "school"
                BuildingType.COLLEGE -> "college"
                BuildingType.TEMPLE -> "temple"
                else -> "house"
            }
            mini += MinimapEntity(it.x, it.z, k)
        }
        mini += MinimapEntity(VillageWorldData.POND_X, VillageWorldData.POND_Z, "pond")
        cropPatches.forEach { mini += MinimapEntity(it.x, it.z, "field") }
        npcs.filter { it.indoor == InteriorId.NONE }.forEach {
            val k = if (it.role == NpcRole.SCHOOL_STUDENT || it.role == NpcRole.COLLEGE_STUDENT) "student" else "npc"
            mini += MinimapEntity(it.x, it.z, k)
        }
        vehicles.forEach { mini += MinimapEntity(it.x, it.z, "vehicle") }

        val spdKmh = currentVehicle?.let { (abs(it.speed) * 3.1f).toInt() } ?: 0

        return HudSnapshot(
            gameStarted = gameStarted,
            timeHours = timeHours,
            timeLabel = formatTime(timeHours),
            dayNumber = dayNumber,
            weather = weather,
            rupees = rupees,
            energy = energy,
            cropsWatered = cropsWatered,
            wheatHarvestedCount = wheatHarvestedCount,
            milkCollectedCount = milkCollectedCount,
            currentVehicle = currentVehicle?.type,
            vehicleSpeedKmh = spdKmh,
            currentInterior = currentInterior,
            areaNameHi = areaHi,
            areaNameEn = areaEn,
            playerX = playerX,
            playerZ = playerZ,
            playerYaw = playerYaw,
            radioStationIndex = radioStationIndex,
            radioPlaying = radioPlaying,
            radioSongTitle = VillageWorldData.radioStations[radioStationIndex],
            lanternLit = lanternLit,
            showEnglishSubtitles = showEnglishSubtitles,
            musicMuted = audio.musicMuted,
            sfxMuted = audio.sfxMuted,
            activePrompt = lastPrompt,
            activeDialogue = activeDialogue,
            shopOpen = shopOpen,
            bagOpen = bagOpen,
            mapOpen = mapOpen,
            settingsOpen = settingsOpen,
            charpaiOpen = charpaiOpen,
            toastMessage = toastMessage,
            inventory = inventory.toMap(),
            minimapEntities = mini,
            quizzesAnswered = quizzesAnswered.toSet(),
            cameraHeadingDeg = camYawDeg,
            isMoving = playerSpeed > 0.2f,
            isRunning = isRunning
        )
    }

    private fun pushSnapshot() {
        _hudState.value = buildSnapshot()
    }

    private fun lerpAngle(fromDeg: Float, toDeg: Float, t: Float): Float {
        var diff = ((toDeg - fromDeg + 540f) % 360f) - 180f
        return fromDeg + diff * t.coerceIn(0f, 1f)
    }
}
