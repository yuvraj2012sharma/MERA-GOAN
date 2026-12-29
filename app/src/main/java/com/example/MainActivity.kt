package com.example

import android.opengl.GLSurfaceView
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.CharpaiRestModal
import com.example.game.EnvironmentSettingsModal
import com.example.game.HindiDialogueOverlay
import com.example.game.InventoryBagModal
import com.example.game.KiranaShopModal
import com.example.game.TitleStartOverlay
import com.example.game.VillageAudioEngine
import com.example.game.VillageHudLayer
import com.example.game.VillageMapModal
import com.example.game.VillageRenderer
import com.example.game.VillageSimulation
import com.example.ui.theme.MeraGaonTheme

class MainActivity : ComponentActivity() {
    private lateinit var audioEngine: VillageAudioEngine
    private lateinit var simulation: VillageSimulation
    private var glSurfaceView: GLSurfaceView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        audioEngine = VillageAudioEngine()
        simulation = VillageSimulation(applicationContext, audioEngine)

        setContent {
            val hud by simulation.hudState.collectAsStateWithLifecycle()

            DisposableEffect(Unit) {
                audioEngine.start()
                onDispose {
                    audioEngine.stop()
                }
            }

            BackHandler(
                enabled = hud.activeDialogue != null || hud.shopOpen || hud.bagOpen ||
                    hud.mapOpen || hud.settingsOpen || hud.charpaiOpen
            ) {
                when {
                    hud.activeDialogue != null -> simulation.closeDialogue()
                    hud.shopOpen -> simulation.toggleShop(false)
                    hud.bagOpen -> simulation.toggleBag(false)
                    hud.mapOpen -> simulation.toggleMap(false)
                    hud.settingsOpen -> simulation.toggleSettings(false)
                    hud.charpaiOpen -> simulation.toggleCharpai(false)
                }
            }

            MeraGaonTheme(darkTheme = false) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Full-screen real-time 3D OpenGL ES 2.0 Village Canvas
                    AndroidView(
                        factory = { ctx ->
                            GLSurfaceView(ctx).apply {
                                setEGLContextClientVersion(2)
                                preserveEGLContextOnPause = true
                                setRenderer(VillageRenderer(simulation))
                                renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                                glSurfaceView = this
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    // Golden-hour editorial Title / Start screen before entering village
                    AnimatedVisibility(
                        visible = !hud.gameStarted,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        TitleStartOverlay(
                            onStart = { simulation.startGame() }
                        )
                    }

                    // Active 3D village HUD overlays
                    if (hud.gameStarted) {
                        VillageHudLayer(
                            hud = hud,
                            onMoveInput = { x, y ->
                                simulation.inputMoveX = x
                                simulation.inputMoveY = y
                            },
                            onCameraDrag = { dx, dy -> simulation.onCameraDrag(dx, dy) },
                            onInteract = { simulation.triggerPrimaryInteract() },
                            onHornOrRun = { simulation.triggerHornOrJump() },
                            onOpenMap = { simulation.toggleMap(true) },
                            onOpenBag = { simulation.toggleBag(true) },
                            onOpenSettings = { simulation.toggleSettings(true) },
                            onOpenShop = { simulation.toggleShop(true) }
                        )
                    }

                    // Branching Hindi Dialogue Overlay
                    hud.activeDialogue?.let { dlg ->
                        HindiDialogueOverlay(
                            dialogue = dlg,
                            showEnglish = hud.showEnglishSubtitles,
                            onSelectQuestion = { simulation.selectDialogueQuestion(it) },
                            onOpenShop = { simulation.openShopFromDialogue() },
                            onClose = { simulation.closeDialogue() }
                        )
                    }

                    // Kirana Grocery Shop Modal
                    if (hud.shopOpen) {
                        KiranaShopModal(
                            rupees = hud.rupees,
                            inventory = hud.inventory,
                            onBuy = { simulation.buyShopItem(it) },
                            onClose = { simulation.toggleShop(false) }
                        )
                    }

                    // Inventory Bag Modal
                    if (hud.bagOpen) {
                        InventoryBagModal(
                            hud = hud,
                            onUseItem = { simulation.useInventoryItem(it) },
                            onClose = { simulation.toggleBag(false) }
                        )
                    }

                    // Day/Night & Weather Settings Modal
                    if (hud.settingsOpen) {
                        EnvironmentSettingsModal(
                            hud = hud,
                            onSetWeather = { simulation.changeWeather(it) },
                            onSetTime = { hr, lbl -> simulation.setTimePreset(hr, lbl) },
                            onToggleSubtitles = { simulation.toggleSubtitles() },
                            onToggleMusic = { simulation.toggleMusicMute() },
                            onToggleSfx = { simulation.toggleSfxMute() },
                            onClose = { simulation.toggleSettings(false) }
                        )
                    }

                    // Charpai Rest Modal
                    if (hud.charpaiOpen) {
                        CharpaiRestModal(
                            onPickTime = { hr, lbl -> simulation.setTimePreset(hr, lbl) },
                            onClose = { simulation.toggleCharpai(false) }
                        )
                    }

                    // Village Map & Fast Travel Modal
                    if (hud.mapOpen) {
                        VillageMapModal(
                            onTravel = { x, z, lbl -> simulation.fastTravel(x, z, lbl) },
                            onClose = { simulation.toggleMap(false) }
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        glSurfaceView?.onResume()
        if (::audioEngine.isInitialized) audioEngine.start()
    }

    override fun onPause() {
        glSurfaceView?.onPause()
        if (::audioEngine.isInitialized) audioEngine.stop()
        super.onPause()
    }

    override fun onDestroy() {
        if (::audioEngine.isInitialized) audioEngine.stop()
        super.onDestroy()
    }
}
