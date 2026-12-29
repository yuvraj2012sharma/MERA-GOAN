package com.example.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.DoorFront
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.CharcoalInk
import com.example.ui.theme.DarkGlass
import com.example.ui.theme.DarkGlassBorder
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.HindiFontFamily
import com.example.ui.theme.MustardGold
import com.example.ui.theme.NeemGreen
import com.example.ui.theme.PondTeal
import com.example.ui.theme.SoftCreamText
import com.example.ui.theme.Terracotta
import com.example.ui.theme.TerracottaDark
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun TitleStartOverlay(
    onStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_village_hero_1798567104512)
    } else null

    Box(modifier = modifier.fillMaxSize()) {
        AsyncImage(
            model = R.drawable.img_village_hero_1798567104512,
            contentDescription = stringResource(R.string.hero_content_desc),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Rich cinematic golden-to-espresso scrim for crisp contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color(0x661C120B),
                        0.45f to Color(0x331C120B),
                        0.82f to Color(0xCC1A1109),
                        1f to Color(0xEB150E07)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(WindowInsets.safeDrawing.asPaddingValues())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top vintage 1994 badge
            Surface(
                color = DarkGlass,
                shape = RoundedCornerShape(50.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkGlassBorder)
            ) {
                Text(
                    text = "1994 • ग्रामीण भारत",
                    color = MustardGold,
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = HindiFontFamily),
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                )
            }

            // Bottom editorial title block + CTA
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.title_hindi),
                    color = SoftCreamText,
                    fontFamily = DisplayFontFamily,
                    fontSize = 56.sp,
                    lineHeight = 62.sp
                )
                Text(
                    text = "MERA GAON  •  OPEN 3D VILLAGE",
                    color = MustardGold,
                    style = MaterialTheme.typography.labelLarge,
                    letterSpacing = 2.2.sp
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 24.dp)
                ) {
                    FeaturePill("🚜 5 वाहन")
                    FeaturePill("🏫 पाठशाला")
                    FeaturePill("🌧 मौसम")
                    FeaturePill("💬 हिंदी")
                }

                Button(
                    onClick = onStart,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Terracotta,
                        contentColor = SoftCreamText
                    ),
                    shape = RoundedCornerShape(28.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("start_game_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Start",
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${stringResource(R.string.title_play)}  •  ${stringResource(R.string.title_play_en)}",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = HindiFontFamily)
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturePill(label: String) {
    Surface(
        color = DarkGlass,
        shape = RoundedCornerShape(50.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkGlassBorder)
    ) {
        Text(
            text = label,
            color = SoftCreamText,
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = HindiFontFamily),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun VillageHudLayer(
    hud: HudSnapshot,
    onMoveInput: (Float, Float) -> Unit,
    onCameraDrag: (Float, Float) -> Unit,
    onInteract: () -> Unit,
    onHornOrRun: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenBag: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safePad = WindowInsets.safeDrawing.asPaddingValues()

    Box(modifier = modifier.fillMaxSize()) {
        // Free-orbit camera touch gesture surface (entire background when not dragging joystick)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(hud.gameStarted, hud.activeDialogue) {
                    if (hud.gameStarted && hud.activeDialogue == null) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            onCameraDrag(dragAmount.x, dragAmount.y)
                        }
                    }
                }
        )

        // Top Bar: Minimap + Area Label (left) & Status Chips + Icons (right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(safePad)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Left cluster: Minimap radar + Area label
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MiniMapCard(
                    hud = hud,
                    onClick = onOpenMap
                )
                Surface(
                    color = DarkGlass,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DarkGlassBorder)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)) {
                        Text(
                            text = hud.areaNameHi,
                            color = SoftCreamText,
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = HindiFontFamily),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (hud.showEnglishSubtitles) {
                            Text(
                                text = hud.areaNameEn,
                                color = Color(0xFFD6C2A3),
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Right cluster: Rupees, Energy, Time/Weather, Bag, Settings
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Rupees pill
                    Surface(
                        color = DarkGlass,
                        shape = RoundedCornerShape(20.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MustardGold.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "₹${hud.rupees}",
                                color = MustardGold,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    // Energy pill
                    Surface(
                        color = DarkGlass,
                        shape = RoundedCornerShape(20.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, DarkGlassBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = "Energy",
                                tint = NeemGreen,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "${hud.energy}%",
                                color = SoftCreamText,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                // Time & Weather chip
                Surface(
                    color = DarkGlass,
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DarkGlassBorder),
                    modifier = Modifier
                        .clickable { onOpenSettings() }
                        .testTag("time_weather_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        val wIcon = when (hud.weather) {
                            WeatherType.SUNNY -> Icons.Rounded.WbSunny
                            WeatherType.CLOUDY -> Icons.Rounded.Cloud
                            WeatherType.RAINY -> Icons.Rounded.WaterDrop
                        }
                        Icon(
                            imageVector = wIcon,
                            contentDescription = hud.weather.labelEn,
                            tint = MustardGold,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${hud.timeLabel} • ${hud.weather.labelHi}",
                            color = SoftCreamText,
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = HindiFontFamily)
                        )
                    }
                }

                // Quick icon buttons (Bag, Map, Shop, Settings) — full 48.dp touch targets!
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    HudCircleIconButton(
                        icon = Icons.Rounded.Backpack,
                        contentDescription = "Inventory Bag",
                        tag = "bag_button",
                        onClick = onOpenBag
                    )
                    HudCircleIconButton(
                        icon = Icons.Rounded.Storefront,
                        contentDescription = "Kirana Shop",
                        tag = "shop_quick_button",
                        onClick = onOpenShop
                    )
                    HudCircleIconButton(
                        icon = Icons.Rounded.Tune,
                        contentDescription = "Environment & Audio Settings",
                        tag = "settings_button",
                        onClick = onOpenSettings
                    )
                }

                // Speedometer when driving a vehicle
                AnimatedVisibility(visible = hud.currentVehicle != null) {
                    Surface(
                        color = TerracottaDark.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MustardGold.copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Rounded.Speed, contentDescription = "Speed", tint = MustardGold, modifier = Modifier.size(16.dp))
                            Text(
                                text = "${hud.currentVehicle?.labelHi ?: ""} • ${hud.vehicleSpeedKmh} km/h",
                                color = SoftCreamText,
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = HindiFontFamily)
                            )
                        }
                    }
                }

                // Now playing radio pill
                AnimatedVisibility(visible = hud.radioPlaying) {
                    Surface(
                        color = DarkGlass,
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MustardGold.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Radio, contentDescription = "Radio", tint = MustardGold, modifier = Modifier.size(14.dp))
                            Text(
                                text = hud.radioSongTitle,
                                color = SoftCreamText,
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = HindiFontFamily),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Floating Toast Banner (top-center)
        AnimatedVisibility(
            visible = hud.toastMessage != null && hud.activeDialogue == null,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(safePad)
                .padding(top = 74.dp, start = 20.dp, end = 20.dp)
        ) {
            Surface(
                color = CharcoalInk.copy(alpha = 0.9f),
                shape = RoundedCornerShape(22.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MustardGold.copy(alpha = 0.7f))
            ) {
                Text(
                    text = hud.toastMessage ?: "",
                    color = SoftCreamText,
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = HindiFontFamily),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        // Bottom gameplay controls: Virtual Joystick (left) + Contextual Action Buttons (right)
        val showControls = hud.activeDialogue == null && !hud.shopOpen && !hud.bagOpen && !hud.mapOpen && !hud.charpaiOpen
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(safePad)
                .padding(horizontal = 16.dp, vertical = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                VirtualJoystick(
                    onMove = onMoveInput,
                    modifier = Modifier.testTag("virtual_joystick")
                )

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Contextual interaction button when near NPC / Vehicle / Door / Farm / Well
                    hud.activePrompt?.let { prompt ->
                        Surface(
                            color = Terracotta,
                            shape = RoundedCornerShape(26.dp),
                            shadowElevation = 6.dp,
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, MustardGold),
                            modifier = Modifier
                                .clickable { onInteract() }
                                .testTag("interact_prompt_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val pIcon = when (prompt.action) {
                                    PromptActionType.TALK -> Icons.Rounded.Forum
                                    PromptActionType.ENTER_VEHICLE -> Icons.Rounded.DirectionsBike
                                    PromptActionType.ENTER_BUILDING, PromptActionType.EXIT_BUILDING -> Icons.Rounded.DoorFront
                                    PromptActionType.OPEN_SHOP -> Icons.Rounded.Storefront
                                    else -> Icons.Rounded.PlayArrow
                                }
                                Icon(pIcon, contentDescription = prompt.labelEn, tint = SoftCreamText, modifier = Modifier.size(20.dp))
                                Column {
                                    Text(
                                        text = prompt.labelHi,
                                        color = SoftCreamText,
                                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = HindiFontFamily)
                                    )
                                    if (hud.showEnglishSubtitles) {
                                        Text(
                                            text = prompt.labelEn,
                                            color = SoftCreamText.copy(alpha = 0.85f),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Run toggle / Horn-Bell button (56.dp accessible target)
                    Surface(
                        color = if (hud.isRunning || hud.currentVehicle != null) MustardGold else DarkGlass,
                        shape = CircleShape,
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, SoftCreamText.copy(alpha = 0.55f)),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .size(56.dp)
                            .clickable { onHornOrRun() }
                            .testTag("run_horn_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (hud.currentVehicle != null) Icons.Rounded.NotificationsActive else Icons.Rounded.DirectionsRun,
                                contentDescription = if (hud.currentVehicle != null) "Horn or Bell" else "Toggle Run",
                                tint = if (hud.isRunning || hud.currentVehicle != null) CharcoalInk else SoftCreamText,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HudCircleIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        color = DarkGlass,
        shape = CircleShape,
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkGlassBorder),
        modifier = Modifier.testTag(tag)
    ) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = SoftCreamText,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun MiniMapCard(
    hud: HudSnapshot,
    onClick: () -> Unit
) {
    Surface(
        color = Color(0xCC1E261B),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, DarkGlassBorder),
        modifier = Modifier
            .size(92.dp)
            .clickable { onClick() }
            .testTag("minimap_button")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                val scale = size.minDimension / 160f
                val cx = size.width / 2f
                val cy = size.height / 2f
                fun tx(wx: Float) = cx + wx * scale
                fun tz(wz: Float) = cy + wz * scale

                // Roads
                drawLine(Color(0xFFBFA173), Offset(0f, tz(-1.5f)), Offset(size.width, tz(-1.5f)), strokeWidth = 5f)
                drawLine(Color(0xFFBFA173), Offset(tx(-1.5f), 0f), Offset(tx(-1.5f), size.height), strokeWidth = 5f)

                // Entities
                hud.minimapEntities.forEach { e ->
                    when (e.kind) {
                        "pond" -> drawCircle(PondTeal, radius = 11f, center = Offset(tx(e.x), tz(e.z)))
                        "field" -> drawRoundRect(
                            Color(0x88C8B844),
                            topLeft = Offset(tx(e.x) - 8f, tz(e.z) - 6f),
                            size = Size(16f, 12f),
                            cornerRadius = CornerRadius(2f, 2f)
                        )
                        "home" -> drawCircle(Terracotta, radius = 4.5f, center = Offset(tx(e.x), tz(e.z)))
                        "shop" -> drawCircle(MustardGold, radius = 4.5f, center = Offset(tx(e.x), tz(e.z)))
                        "school", "college" -> drawCircle(Color(0xFF7CD4E8), radius = 4.8f, center = Offset(tx(e.x), tz(e.z)))
                        "temple" -> drawCircle(Color(0xFFFF8F33), radius = 4.2f, center = Offset(tx(e.x), tz(e.z)))
                        "vehicle" -> drawRect(Color.White, topLeft = Offset(tx(e.x) - 2.5f, tz(e.z) - 2.5f), size = Size(5f, 5f))
                        "student" -> drawCircle(Color(0xFF9EE5A8), radius = 2.4f, center = Offset(tx(e.x), tz(e.z)))
                        "npc" -> drawCircle(Color(0xFFFFD8A6), radius = 2.6f, center = Offset(tx(e.x), tz(e.z)))
                        else -> drawCircle(Color(0x99C7A782), radius = 2.5f, center = Offset(tx(e.x), tz(e.z)))
                    }
                }

                // Player arrow
                val px = tx(hud.playerX).coerceIn(6f, size.width - 6f)
                val pz = tz(hud.playerZ).coerceIn(6f, size.height - 6f)
                rotate(degrees = -hud.playerYaw + 180f, pivot = Offset(px, pz)) {
                    val arrow = Path().apply {
                        moveTo(px, pz - 6f)
                        lineTo(px - 4.5f, pz + 4.5f)
                        lineTo(px + 4.5f, pz + 4.5f)
                        close()
                    }
                    drawPath(arrow, color = Color(0xFFFFF4D2))
                }
            }
            Icon(
                imageVector = Icons.Rounded.Map,
                contentDescription = "Open Village Map",
                tint = SoftCreamText.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .size(14.dp)
            )
        }
    }
}

@Composable
private fun VirtualJoystick(
    onMove: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    val maxRadiusPx = 92f

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(116.dp)
            .clip(CircleShape)
            .background(Color(0x661C140E))
            .border(1.5.dp, Color(0x77F2CFA0), CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        knobOffset = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        knobOffset = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val cand = knobOffset + dragAmount
                        val len = hypot(cand.x, cand.y)
                        val clamped = if (len > maxRadiusPx) {
                            Offset(cand.x / len * maxRadiusPx, cand.y / len * maxRadiusPx)
                        } else cand
                        knobOffset = clamped
                        // Forward is negative screen Y
                        onMove(clamped.x / maxRadiusPx, -clamped.y / maxRadiusPx)
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            // Subtle compass ticks
            for (i in 0 until 4) {
                val a = Math.toRadians(i * 90.0)
                val p1 = Offset(c.x + cos(a).toFloat() * 34f, c.y + sin(a).toFloat() * 34f)
                val p2 = Offset(c.x + cos(a).toFloat() * 46f, c.y + sin(a).toFloat() * 46f)
                drawLine(Color(0x55FFF0D4), p1, p2, strokeWidth = 3f)
            }
            // Inner knob
            val knobPos = c + knobOffset * 0.42f
            drawCircle(Color(0xD8E8C28A), radius = 26.dp.toPx(), center = knobPos)
            drawCircle(Terracotta, radius = 19.dp.toPx(), center = knobPos)
        }
    }
}
