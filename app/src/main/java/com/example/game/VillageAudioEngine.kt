package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.sin

class VillageAudioEngine {
    private val sampleRate = 22050
    @Volatile private var running = false
    @Volatile var musicMuted = false
    @Volatile var sfxMuted = false
    @Volatile var weather: WeatherType = WeatherType.SUNNY
    @Volatile var timeHours: Float = 7.5f
    @Volatile var radioPlaying: Boolean = false
    @Volatile var drivingVehicle: VehicleType? = null
    @Volatile var vehicleSpeedRatio: Float = 0f

    private var audioThread: Thread? = null

    // Triggerable SFX pulses
    @Volatile private var bellTimer = 0f
    @Volatile private var hornTimer = 0f
    @Volatile private var hornPitch = 420f
    @Volatile private var coinTimer = 0f
    @Volatile private var pumpTimer = 0f
    @Volatile private var doorTimer = 0f
    @Volatile private var talkTimer = 0f
    @Volatile private var cowTimer = 0f

    fun start() {
        if (running) return
        running = true
        audioThread = thread(start = true, isDaemon = true, name = "VillageAudioThread") {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Throwable) {
                return@thread
            }

            try {
                track.play()
                val chunk = ShortArray(1024)
                val dt = 1.0f / sampleRate
                var t = 0.0
                var noiseState = 1234567L

                // Raag Bhupali pentatonic scale (Sa, Re, Ga, Pa, Dha, Sa') in Hz around D4
                val melody = doubleArrayOf(293.66, 329.63, 369.99, 440.0, 493.88, 587.33, 493.88, 440.0, 369.99, 329.63, 440.0, 369.99)
                var birdPhase = 0.0
                var birdNext = 2.4
                var birdDur = 0.0
                var birdBase = 2400.0

                while (running) {
                    val isNight = timeHours >= 19.5f || timeHours < 5.5f
                    val isRain = weather == WeatherType.RAINY
                    val isMorning = timeHours in 5.5f..11.5f

                    for (i in chunk.indices) {
                        t += dt
                        // Pseudo-random white noise
                        noiseState = noiseState * 1103515245L + 12345L
                        val white = (((noiseState shr 16) and 0x7FFF).toFloat() / 16384f) - 1f

                        var sample = 0f

                        // 1) Gentle ambient music: Tanpura drone + soft bansuri flute melody
                        if (!musicMuted) {
                            val vol = if (radioPlaying) 0.14f else 0.065f
                            val drone = (sin(2 * PI * 146.83 * t) * 0.25 +
                                sin(2 * PI * 220.0 * t) * 0.18 +
                                sin(2 * PI * 293.66 * t) * 0.08).toFloat()
                            val noteLen = if (radioPlaying) 0.65 else 1.15
                            val notePos = t / noteLen
                            val idx = (notePos.toInt()) % melody.size
                            val frac = (notePos - notePos.toInt()).toFloat()
                            val env = sin(frac * PI).toFloat()
                            val freq = melody[idx]
                            val flute = (sin(2 * PI * freq * t + sin(t * 28.0) * 0.04) * env * 0.55).toFloat()
                            sample += (drone * 0.4f + flute * 0.85f) * vol
                        }

                        // 2) Adaptive village ambience (rain / morning birds / night crickets)
                        if (!sfxMuted) {
                            if (isRain) {
                                sample += white * 0.055f
                            }
                            if (isMorning && !isRain) {
                                birdNext -= dt
                                if (birdNext <= 0.0) {
                                    birdDur = 0.22
                                    birdBase = 1900.0 + ((noiseState and 1023L) * 1.1)
                                    birdNext = 2.6 + ((noiseState and 255L) / 90.0)
                                }
                                if (birdDur > 0.0) {
                                    birdDur -= dt
                                    birdPhase += dt
                                    val chirpEnv = sin((1.0 - birdDur / 0.22) * PI).toFloat().coerceAtLeast(0f)
                                    val f = birdBase + sin(birdPhase * 42.0) * 520.0
                                    sample += sin(2 * PI * f * t).toFloat() * chirpEnv * 0.042f
                                }
                            } else if (isNight && !isRain) {
                                val cricketPulse = ((sin(2 * PI * 3.8 * t) + 1.0) * 0.5).toFloat()
                                val cricket = sin(2 * PI * 3950.0 * t).toFloat() * cricketPulse * cricketPulse
                                sample += cricket * 0.015f
                            }

                            // 3) Subtle vehicle engine rumble
                            val veh = drivingVehicle
                            if (veh != null && veh != VehicleType.BICYCLE && veh != VehicleType.BULLOCK_CART) {
                                val baseHz = when (veh) {
                                    VehicleType.TRACTOR -> 34.0 + vehicleSpeedRatio * 48.0
                                    VehicleType.SCOOTER -> 72.0 + vehicleSpeedRatio * 105.0
                                    VehicleType.MOTORCYCLE -> 56.0 + vehicleSpeedRatio * 120.0
                                    else -> 50.0
                                }
                                val eng = (sin(2 * PI * baseHz * t) * 0.6 + sin(2 * PI * baseHz * 2.0 * t) * 0.4).toFloat()
                                sample += eng * (0.04f + vehicleSpeedRatio * 0.045f)
                            }

                            // 4) One-shot SFX
                            if (bellTimer > 0f) {
                                bellTimer -= dt
                                val p = bellTimer.coerceAtLeast(0f)
                                val ring = sin(2 * PI * 2280.0 * t) * 0.5 + sin(2 * PI * 3120.0 * t) * 0.5
                                val pulse = if ((p * 12f).toInt() % 2 == 0) 1f else 0.35f
                                sample += ring.toFloat() * p * pulse * 0.28f
                            }
                            if (hornTimer > 0f) {
                                hornTimer -= dt
                                val env = (hornTimer / 0.35f).coerceIn(0f, 1f)
                                sample += (sin(2 * PI * hornPitch * t) * 0.6 + sin(2 * PI * hornPitch * 1.25 * t) * 0.4).toFloat() * env * 0.2f
                            }
                            if (coinTimer > 0f) {
                                coinTimer -= dt
                                val f = if (coinTimer > 0.14f) 1046.5 else 1318.5
                                sample += sin(2 * PI * f * t).toFloat() * (coinTimer / 0.28f).coerceIn(0f, 1f) * 0.18f
                            }
                            if (pumpTimer > 0f) {
                                pumpTimer -= dt
                                val clank = sin(2 * PI * 190.0 * t) * (pumpTimer / 0.45f)
                                sample += (clank.toFloat() * 0.12f) + white * 0.06f
                            }
                            if (doorTimer > 0f) {
                                doorTimer -= dt
                                sample += sin(2 * PI * 145.0 * t).toFloat() * (doorTimer / 0.18f) * 0.18f
                            }
                            if (talkTimer > 0f) {
                                talkTimer -= dt
                                sample += sin(2 * PI * 520.0 * t).toFloat() * (talkTimer / 0.14f) * 0.1f
                            }
                            if (cowTimer > 0f) {
                                cowTimer -= dt
                                val f = 140.0 - (0.6f - cowTimer) * 35.0
                                sample += (sin(2 * PI * f * t) + 0.35 * sin(2 * PI * f * 2 * t)).toFloat() * (cowTimer / 0.6f) * 0.14f
                            }
                        }

                        val clamped = (sample.coerceIn(-0.92f, 0.92f) * 32767f).toInt().toShort()
                        chunk[i] = clamped
                    }
                    track.write(chunk, 0, chunk.size)
                }
            } catch (_: Throwable) {
                // Safe ignore on emulator audio edge cases
            } finally {
                try {
                    track.stop()
                    track.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    fun stop() {
        running = false
        audioThread?.interrupt()
        audioThread = null
    }

    fun playBell() {
        bellTimer = 0.55f
    }

    fun playHorn(vehicle: VehicleType) {
        when (vehicle) {
            VehicleType.BICYCLE -> bellTimer = 0.6f
            VehicleType.BULLOCK_CART -> cowTimer = 0.55f
            VehicleType.TRACTOR -> {
                hornPitch = 210f
                hornTimer = 0.42f
            }
            VehicleType.SCOOTER -> {
                hornPitch = 520f
                hornTimer = 0.3f
            }
            VehicleType.MOTORCYCLE -> {
                hornPitch = 390f
                hornTimer = 0.34f
            }
        }
    }

    fun playCoin() {
        coinTimer = 0.28f
    }

    fun playWaterPump() {
        pumpTimer = 0.45f
    }

    fun playDoor() {
        doorTimer = 0.18f
    }

    fun playTalk() {
        talkTimer = 0.14f
    }
}
