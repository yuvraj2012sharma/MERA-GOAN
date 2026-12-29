package com.example.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CharcoalInk
import com.example.ui.theme.HindiFontFamily
import com.example.ui.theme.MudBrown
import com.example.ui.theme.MustardGold
import com.example.ui.theme.MustardSoft
import com.example.ui.theme.NeemGreen
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentCard
import com.example.ui.theme.SoftCreamText
import com.example.ui.theme.Terracotta

@Composable
fun HindiDialogueOverlay(
    dialogue: ActiveDialogueState,
    showEnglish: Boolean,
    onSelectQuestion: (DialogueQuestion) -> Unit,
    onOpenShop: () -> Unit,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x44160F08))
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .padding(14.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            color = ParchmentCard,
            shape = RoundedCornerShape(24.dp),
            shadowElevation = 10.dp,
            border = BorderStroke(2.dp, ParchmentBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dialogue_card")
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        val avatarEmoji = when (dialogue.expression) {
                            Expression.LAUGHING -> "😄"
                            Expression.HAPPY -> "😊"
                            Expression.FOCUSED -> "🧐"
                            Expression.SURPRISED -> "😲"
                            Expression.TALKING -> "🙂"
                            Expression.NEUTRAL -> "😌"
                        }
                        Surface(
                            color = MustardSoft,
                            shape = CircleShape,
                            border = BorderStroke(1.5.dp, Terracotta),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(avatarEmoji, fontSize = 24.sp)
                            }
                        }
                        Column {
                            Text(
                                text = "${dialogue.npcNameHi} (${dialogue.npcRoleLabelHi})",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = HindiFontFamily),
                                color = CharcoalInk
                            )
                            if (showEnglish) {
                                Text(
                                    text = dialogue.npcNameEn,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MudBrown
                                )
                            }
                        }
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("dialogue_close_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close dialogue", tint = MudBrown)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                dialogue.rewardBanner?.let { reward ->
                    Surface(
                        color = NeemGreen,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = "🎉 $reward",
                            color = SoftCreamText,
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = HindiFontFamily),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Text(
                    text = dialogue.currentTextHi,
                    style = MaterialTheme.typography.bodyLarge.copy(fontFamily = HindiFontFamily),
                    color = CharcoalInk,
                    fontWeight = FontWeight.Medium
                )
                if (showEnglish) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dialogue.currentTextEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MudBrown
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = ParchmentBorder)
                Spacer(modifier = Modifier.height(10.dp))

                dialogue.questions.forEach { q ->
                    Surface(
                        color = Color(0xFFFFF8EC),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ParchmentBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { onSelectQuestion(q) }
                            .testTag("dialogue_q_${q.id}")
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Text(
                                text = "💬 ${q.labelHi}",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = HindiFontFamily),
                                color = Terracotta
                            )
                            if (showEnglish) {
                                Text(
                                    text = q.labelEn,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MudBrown
                                )
                            }
                        }
                    }
                }

                if (dialogue.npcId == "sharma_ji") {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onOpenShop,
                        colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Storefront, contentDescription = "Open shop", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("किराना दुकान खोलें • Browse Shop", fontFamily = HindiFontFamily)
                    }
                }
            }
        }
    }
}

@Composable
fun KiranaShopModal(
    rupees: Int,
    inventory: Map<String, Int>,
    onBuy: (ShopItemDef) -> Unit,
    onClose: () -> Unit
) {
    ModalContainer(
        titleHi = "शर्मा किराना स्टोर",
        titleEn = "1994 Village Grocery Shop • Wallet: ₹$rupees",
        onClose = onClose
    ) {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.heightIn(max = 380.dp)
        ) {
            items(VillageWorldData.shopItems, key = { it.id }) { item ->
                val owned = inventory[item.id] ?: 0
                Surface(
                    color = Color(0xFFFFF8EC),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ParchmentBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(item.emoji, fontSize = 26.sp)
                            Column {
                                Text(
                                    text = "${item.nameHi} ${if (owned > 0) "($owned)" else ""}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = HindiFontFamily),
                                    color = CharcoalInk
                                )
                                Text(
                                    text = "${item.nameEn} — ${item.descriptionHi}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = HindiFontFamily),
                                    color = MudBrown
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { onBuy(item) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (rupees >= item.price) NeemGreen else Color(0xFF9C9184)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp).testTag("buy_${item.id}")
                        ) {
                            Text("₹${item.price}", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InventoryBagModal(
    hud: HudSnapshot,
    onUseItem: (String) -> Unit,
    onClose: () -> Unit
) {
    ModalContainer(
        titleHi = "मेरा थैला और काम",
        titleEn = "Bag, Crops Harvested & Dairy",
        onClose = onClose
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatBadge("₹${hud.rupees}", "रुपये")
            StatBadge("${hud.wheatHarvestedCount}", "गेहूँ")
            StatBadge("${hud.milkCollectedCount}", "दूध")
            StatBadge(if (hud.cropsWatered) "✓" else "…", "सिंचाई")
        }
        val ownedItems = VillageWorldData.shopItems.filter { (hud.inventory[it.id] ?: 0) > 0 }
        if (ownedItems.isEmpty()) {
            Text(
                text = "थैला खाली है। शर्मा किराना स्टोर से जलेबी, चायपत्ती या लालटेन खरीदें!",
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = HindiFontFamily),
                color = MudBrown,
                modifier = Modifier.padding(vertical = 20.dp)
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.heightIn(max = 280.dp)) {
                items(ownedItems, key = { it.id }) { item ->
                    val count = hud.inventory[item.id] ?: 0
                    Surface(
                        color = Color(0xFFFFF8EC),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ParchmentBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(item.emoji, fontSize = 24.sp)
                                Column {
                                    Text("${item.nameHi} × $count", style = MaterialTheme.typography.titleMedium.copy(fontFamily = HindiFontFamily), color = CharcoalInk)
                                    Text(item.nameEn, style = MaterialTheme.typography.labelMedium, color = MudBrown)
                                }
                            }
                            if (item.energyRestore > 0 || item.id == "lantern") {
                                Button(
                                    onClick = { onUseItem(item.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text(if (item.id == "lantern") (if (hud.lanternLit) "बुझाएँ" else "जलाएँ") else "खाएँ", fontFamily = HindiFontFamily)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBadge(value: String, labelHi: String) {
    Surface(
        color = MustardSoft,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, ParchmentBorder)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text(value, fontWeight = FontWeight.Bold, color = CharcoalInk, fontSize = 16.sp)
            Text(labelHi, style = MaterialTheme.typography.labelMedium.copy(fontFamily = HindiFontFamily), color = MudBrown)
        }
    }
}

@Composable
fun EnvironmentSettingsModal(
    hud: HudSnapshot,
    onSetWeather: (WeatherType) -> Unit,
    onSetTime: (Float, String) -> Unit,
    onToggleSubtitles: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSfx: () -> Unit,
    onClose: () -> Unit
) {
    ModalContainer(
        titleHi = "मौसम, समय और आवाज़",
        titleEn = "Day/Night Cycle, Weather & Audio",
        onClose = onClose
    ) {
        Text("मौसम चुनें (Weather)", style = MaterialTheme.typography.labelLarge.copy(fontFamily = HindiFontFamily), color = MudBrown)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
            WeatherType.entries.forEach { w ->
                val selected = hud.weather == w
                FilterChip(
                    selected = selected,
                    onClick = { onSetWeather(w) },
                    label = { Text("${w.labelHi} (${w.labelEn})", fontFamily = HindiFontFamily) },
                    leadingIcon = {
                        val icon = when (w) {
                            WeatherType.SUNNY -> Icons.Rounded.WbSunny
                            WeatherType.CLOUDY -> Icons.Rounded.Cloud
                            WeatherType.RAINY -> Icons.Rounded.WaterDrop
                        }
                        Icon(icon, contentDescription = w.labelEn, modifier = Modifier.size(16.dp))
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Terracotta,
                        selectedLabelColor = SoftCreamText,
                        selectedLeadingIconColor = SoftCreamText
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text("दिन-रात का समय (Time of Day)", style = MaterialTheme.typography.labelLarge.copy(fontFamily = HindiFontFamily), color = MudBrown)
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            TimeBtn("सुबह", 7.0f, Icons.Rounded.WbSunny, Modifier.weight(1f)) { onSetTime(7.0f, "सुप्रभात 07:00 AM") }
            TimeBtn("दोपहर", 12.5f, Icons.Rounded.WbSunny, Modifier.weight(1f)) { onSetTime(12.5f, "दोपहर 12:30 PM") }
            TimeBtn("शाम", 17.8f, Icons.Rounded.WbTwilight, Modifier.weight(1f)) { onSetTime(17.8f, "संध्या 05:45 PM") }
            TimeBtn("रात", 21.0f, Icons.Rounded.Bedtime, Modifier.weight(1f)) { onSetTime(21.0f, "शुभ रात्रि 09:00 PM") }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = onToggleMusic,
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Icon(if (hud.musicMuted) Icons.Rounded.MusicOff else Icons.Rounded.MusicNote, contentDescription = "Music", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (hud.musicMuted) "Music Off" else "Bansuri On", fontSize = 12.sp)
            }
            OutlinedButton(
                onClick = onToggleSfx,
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Icon(if (hud.sfxMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp, contentDescription = "SFX", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (hud.sfxMuted) "SFX Off" else "Sounds On", fontSize = 12.sp)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = onToggleSubtitles,
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.Rounded.Subtitles, contentDescription = "Subtitles", modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (hud.showEnglishSubtitles) "अंग्रेज़ी उपशीर्षक चालू (English ON)" else "केवल हिंदी (Hindi Only)", fontFamily = HindiFontFamily)
        }
    }
}

@Composable
private fun TimeBtn(
    label: String,
    hour: Float,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = Color(0xFFFFF8EC),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, ParchmentBorder),
        modifier = modifier.height(54.dp).clickable { onClick() }
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, contentDescription = label, tint = Terracotta, modifier = Modifier.size(18.dp))
            Text(label, style = MaterialTheme.typography.labelMedium.copy(fontFamily = HindiFontFamily), color = CharcoalInk)
        }
    }
}

@Composable
fun CharpaiRestModal(
    onPickTime: (Float, String) -> Unit,
    onClose: () -> Unit
) {
    ModalContainer(
        titleHi = "चारपाई पर आराम करें",
        titleEn = "Rest to Restore 100% Energy & Advance Time",
        onClose = onClose
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                Triple("🌅 सुबह तक आराम (07:00 AM)", 7.0f, "नई सुबह 07:00 AM"),
                Triple("☀️ दोपहर तक आराम (12:30 PM)", 12.5f, "दोपहर 12:30 PM"),
                Triple("🌇 सुनहरी शाम तक (05:45 PM)", 17.8f, "संध्या 05:45 PM"),
                Triple("🌙 तारों भरी रात तक (09:00 PM)", 21.0f, "रात्रि 09:00 PM")
            ).forEach { (txt, hr, lbl) ->
                Button(
                    onClick = { onPickTime(hr, lbl) },
                    colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(txt, fontFamily = HindiFontFamily)
                }
            }
        }
    }
}

@Composable
fun VillageMapModal(
    onTravel: (Float, Float, String) -> Unit,
    onClose: () -> Unit
) {
    val spots = listOf(
        Triple("🌳 बरगद का चौक (Banyan Chowk)", -2f to 9f, "बरगद का चौक"),
        Triple("🏠 मेरा घर व साइकिल (Home & Bicycle)", -14f to 19f, "मेरा घर"),
        Triple("🛒 शर्मा किराना स्टोर व स्कूटर (Kirana Shop)", 14f to -2f, "शर्मा किराना स्टोर"),
        Triple("🏫 प्राथमिक पाठशाला (Primary School)", -36f to -23f, "प्राथमिक पाठशाला"),
        Triple("🎓 रामपुर महाविद्यालय (College Campus)", 48f to -22f, "रामपुर महाविद्यालय"),
        Triple("🚜 गेहूँ खेत व लाल ट्रैक्टर (Farm & Tractor)", -33f to 27f, "खेत और ट्रैक्टर"),
        Triple("🐂 बैलगाड़ी व ट्यूबवेल (Bullock Cart & Well)", -26f to 40f, "बैलगाड़ी और ट्यूबवेल"),
        Triple("🛕 मंदिर व गाँव का तालाब (Temple & Pond)", 18f to 31f, "मंदिर व तालाब"),
        Triple("🐄 गौशाला व गाय-भैंस (Dairy & Cows)", 38f to 14f, "गौशाला")
    )
    ModalContainer(
        titleHi = "गाँव का नक्शा",
        titleEn = "Tap any landmark to walk/travel there instantly",
        onClose = onClose
    ) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.heightIn(max = 380.dp)) {
            items(spots) { (title, coord, shortHi) ->
                Surface(
                    color = Color(0xFFFFF8EC),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ParchmentBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onTravel(coord.first, coord.second, shortHi) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Place, contentDescription = shortHi, tint = Terracotta, modifier = Modifier.size(20.dp))
                        Text(title, style = MaterialTheme.typography.titleMedium.copy(fontFamily = HindiFontFamily), color = CharcoalInk)
                    }
                }
            }
        }
    }
}

@Composable
private fun ModalContainer(
    titleHi: String,
    titleEn: String,
    onClose: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x66150E07))
            .clickable { onClose() }
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .padding(18.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = ParchmentCard,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(2.dp, ParchmentBorder),
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) { }
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(titleHi, style = MaterialTheme.typography.headlineMedium.copy(fontFamily = HindiFontFamily), color = CharcoalInk)
                        Text(titleEn, style = MaterialTheme.typography.labelMedium, color = MudBrown)
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("modal_close_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = MudBrown)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = ParchmentBorder)
                Spacer(modifier = Modifier.height(12.dp))
                content()
            }
        }
    }
}
