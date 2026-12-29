package com.example.game

import androidx.compose.runtime.Immutable

enum class WeatherType(val labelHi: String, val labelEn: String) {
    SUNNY("धूप", "Sunny"),
    CLOUDY("बादल", "Cloudy"),
    RAINY("बारिश", "Rain")
}

enum class VehicleType(
    val labelHi: String,
    val labelEn: String,
    val maxSpeed: Float,
    val accel: Float,
    val turnRate: Float,
    val mountRadius: Float
) {
    TRACTOR("ट्रैक्टर", "Tractor", 10.5f, 6.2f, 1.85f, 4.2f),
    BICYCLE("साइकिल", "Bicycle", 9.8f, 7.8f, 2.8f, 3.0f),
    SCOOTER("स्कूटर", "Scooter", 14.5f, 10.5f, 2.5f, 3.1f),
    MOTORCYCLE("मोटरसाइकिल", "Motorcycle", 17.5f, 13.0f, 2.3f, 3.2f),
    BULLOCK_CART("बैलगाड़ी", "Bullock Cart", 5.6f, 3.2f, 1.3f, 4.5f)
}

enum class BuildingType {
    HOME,
    KIRANA_SHOP,
    SCHOOL,
    COLLEGE,
    TEMPLE,
    MUD_HOUSE,
    BRICK_HOUSE,
    BARN
}

enum class InteriorId(val titleHi: String, val titleEn: String, val exitX: Float, val exitZ: Float, val exitYaw: Float) {
    NONE("", "", 0f, 0f, 0f),
    HOME("मेरा घर", "My Home", -16f, 18.5f, 0f),
    KIRANA_SHOP("शर्मा किराना स्टोर", "Sharma Kirana Shop", 14f, -3.5f, 0f),
    SCHOOL("प्राथमिक पाठशाला", "Primary School", -36f, -26.5f, 0f),
    COLLEGE("रामपुर महाविद्यालय", "Rampur College", 48f, -25.5f, 0f)
}

enum class Expression {
    NEUTRAL,
    HAPPY,
    LAUGHING,
    TALKING,
    SURPRISED,
    FOCUSED
}

enum class NpcRole {
    FARMER,
    SHOPKEEPER,
    TEACHER,
    PROFESSOR,
    ELDER,
    VILLAGER,
    SCHOOL_STUDENT,
    COLLEGE_STUDENT
}

enum class TreeKind {
    BANYAN,
    NEEM,
    MANGO,
    PALM,
    BANANA
}

enum class AnimalKind {
    COW,
    BUFFALO
}

enum class CropKind {
    WHEAT,
    MUSTARD,
    SUGARCANE
}

enum class PromptActionType {
    TALK,
    ENTER_VEHICLE,
    ENTER_BUILDING,
    OPEN_SHOP,
    PUMP_WATER,
    RUN_TUBEWELL,
    HARVEST_WHEAT,
    MILK_COW,
    REST_CHARPAI,
    PLAY_RADIO,
    READ_BLACKBOARD,
    EXIT_BUILDING
}

data class Vec2(val x: Float, val z: Float)

data class BuildingDef(
    val id: String,
    val nameHi: String,
    val nameEn: String,
    val type: BuildingType,
    val x: Float,
    val z: Float,
    val width: Float,
    val depth: Float,
    val height: Float,
    val rotationDeg: Float,
    val wallColor: Int,
    val roofColor: Int,
    val trimColor: Int,
    val interior: InteriorId = InteriorId.NONE,
    val doorOffsetX: Float = 0f,
    val doorOffsetZ: Float = 0f,
    val signTextHi: String = ""
)

data class TreeDef(
    val x: Float,
    val z: Float,
    val kind: TreeKind,
    val scale: Float,
    val seed: Int
)

data class CropPatchDef(
    val id: String,
    val x: Float,
    val z: Float,
    val width: Float,
    val depth: Float,
    val kind: CropKind
)

data class PropDef(
    val x: Float,
    val z: Float,
    val kind: String, // "charpai", "pot", "haystack", "bench", "lamp", "well", "handpump", "tubewell", "flagpole", "fence", "radio_stool", "table"
    val rotDeg: Float = 0f,
    val scale: Float = 1f
)

data class NpcRoutineTarget(
    val startHour: Float,
    val endHour: Float,
    val x: Float,
    val z: Float,
    val indoor: InteriorId = InteriorId.NONE,
    val expression: Expression = Expression.NEUTRAL
)

class NpcEntity(
    val id: String,
    val nameHi: String,
    val nameEn: String,
    val role: NpcRole,
    val isFemale: Boolean,
    val shirtColor: Int,
    val lowerColor: Int,
    val skinColor: Int,
    val hairColor: Int,
    val accentColor: Int, // dupatta/turban/bag
    val heightScale: Float,
    val routines: List<NpcRoutineTarget>,
    val ambientLineHi: String,
    val startX: Float,
    val startZ: Float
) {
    var x: Float = startX
    var z: Float = startZ
    var yaw: Float = 0f
    var speed: Float = 0f
    var walkCycle: Float = 0f
    var expression: Expression = Expression.NEUTRAL
    var indoor: InteriorId = InteriorId.NONE
    var talking: Boolean = false
    var speechBubbleHi: String = ""
    var speechTimer: Float = 0f
}

class VehicleEntity(
    val id: String,
    val type: VehicleType,
    val primaryColor: Int,
    val secondaryColor: Int,
    var x: Float,
    var z: Float,
    var yaw: Float
) {
    var speed: Float = 0f
    var steerAngle: Float = 0f
    var wheelAngle: Float = 0f
    var hornPulse: Float = 0f
}

class AnimalEntity(
    val id: String,
    val kind: AnimalKind,
    val color: Int,
    val homeX: Float,
    val homeZ: Float,
    var x: Float,
    var z: Float,
    var yaw: Float,
    var targetX: Float = homeX,
    var targetZ: Float = homeZ,
    var idleTimer: Float = 0f,
    var grazePhase: Float = 0f
)

@Immutable
data class ShopItemDef(
    val id: String,
    val nameHi: String,
    val nameEn: String,
    val price: Int,
    val descriptionHi: String,
    val descriptionEn: String,
    val emoji: String,
    val energyRestore: Int = 0
)

@Immutable
data class DialogueQuestion(
    val id: String,
    val labelHi: String,
    val labelEn: String,
    val answerHi: String,
    val answerEn: String,
    val expression: Expression = Expression.HAPPY,
    val rewardRupees: Int = 0,
    val quizChoiceCorrect: Boolean = false
)

@Immutable
data class ActiveDialogueState(
    val npcId: String,
    val npcNameHi: String,
    val npcNameEn: String,
    val npcRoleLabelHi: String,
    val currentTextHi: String,
    val currentTextEn: String,
    val expression: Expression,
    val questions: List<DialogueQuestion>,
    val rewardBanner: String? = null
)

@Immutable
data class InteractPrompt(
    val action: PromptActionType,
    val labelHi: String,
    val labelEn: String,
    val targetId: String
)

@Immutable
data class MinimapEntity(
    val x: Float,
    val z: Float,
    val kind: String // "home", "shop", "school", "college", "temple", "pond", "field", "npc", "student", "vehicle"
)

@Immutable
data class HudSnapshot(
    val gameStarted: Boolean = false,
    val timeHours: Float = 7.5f,
    val timeLabel: String = "07:30 AM",
    val dayNumber: Int = 1,
    val weather: WeatherType = WeatherType.SUNNY,
    val rupees: Int = 120,
    val energy: Int = 92,
    val cropsWatered: Boolean = false,
    val wheatHarvestedCount: Int = 0,
    val milkCollectedCount: Int = 0,
    val currentVehicle: VehicleType? = null,
    val vehicleSpeedKmh: Int = 0,
    val currentInterior: InteriorId = InteriorId.NONE,
    val areaNameHi: String = "गाँव का चौक",
    val areaNameEn: String = "Village Chowk",
    val playerX: Float = -6f,
    val playerZ: Float = 16f,
    val playerYaw: Float = 0f,
    val radioStationIndex: Int = 0,
    val radioPlaying: Boolean = false,
    val radioSongTitle: String = "विविध भारती • मधुर गीत",
    val lanternLit: Boolean = false,
    val showEnglishSubtitles: Boolean = true,
    val musicMuted: Boolean = false,
    val sfxMuted: Boolean = false,
    val activePrompt: InteractPrompt? = null,
    val activeDialogue: ActiveDialogueState? = null,
    val shopOpen: Boolean = false,
    val bagOpen: Boolean = false,
    val mapOpen: Boolean = false,
    val settingsOpen: Boolean = false,
    val charpaiOpen: Boolean = false,
    val toastMessage: String? = null,
    val inventory: Map<String, Int> = emptyMap(),
    val minimapEntities: List<MinimapEntity> = emptyList(),
    val villageNpcNames: List<String> = emptyList(),
    val quizzesAnswered: Set<String> = emptySet(),
    val cameraHeadingDeg: Float = 0f,
    val isMoving: Boolean = false,
    val isRunning: Boolean = false
)
