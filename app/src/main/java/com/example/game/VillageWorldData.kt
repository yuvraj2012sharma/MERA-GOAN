package com.example.game

object VillageWorldData {
    const val WORLD_HALF_SIZE = 105f

    // Pond centered in southeast scenic nook
    const val POND_X = 36f
    const val POND_Z = 34f
    const val POND_RADIUS_X = 18f
    const val POND_RADIUS_Z = 14f

    // Central banyan tree platform
    const val CHOWK_X = 0f
    const val CHOWK_Z = 0f

    // Key interactive spots
    const val HANDPUMP_X = -5f
    const val HANDPUMP_Z = -9.5f

    const val TUBEWELL_X = -32f
    const val TUBEWELL_Z = 38f

    const val CHARPAI_HOME_X = -12f
    const val CHARPAI_HOME_Z = 20f

    const val RADIO_OUTSIDE_X = -10.5f
    const val RADIO_OUTSIDE_Z = 16.5f

    val buildings: List<BuildingDef> = listOf(
        // Enterable Player Mud House (Home)
        BuildingDef(
            id = "home",
            nameHi = "मेरा घर",
            nameEn = "My Home",
            type = BuildingType.HOME,
            x = -16f, z = 12f,
            width = 11f, depth = 8f, height = 4.6f,
            rotationDeg = 0f,
            wallColor = 0xFFD9B68C.toInt(),
            roofColor = 0xFFA74728.toInt(),
            trimColor = 0xFFF5EBDC.toInt(),
            interior = InteriorId.HOME,
            doorOffsetX = 0f, doorOffsetZ = 4.2f,
            signTextHi = "निवास"
        ),
        // Enterable Kirana Grocery Shop
        BuildingDef(
            id = "kirana_shop",
            nameHi = "शर्मा किराना स्टोर",
            nameEn = "Sharma Kirana Shop",
            type = BuildingType.KIRANA_SHOP,
            x = 14f, z = -11f,
            width = 11.5f, depth = 8f, height = 5.0f,
            rotationDeg = 0f,
            wallColor = 0xFFEAC98A.toInt(),
            roofColor = 0xFF8C3B2B.toInt(),
            trimColor = 0xFF2D6A74.toInt(),
            interior = InteriorId.KIRANA_SHOP,
            doorOffsetX = 0f, doorOffsetZ = 4.2f,
            signTextHi = "शर्मा किराना स्टोर"
        ),
        // Enterable Primary School
        BuildingDef(
            id = "school",
            nameHi = "प्राथमिक पाठशाला",
            nameEn = "Primary School",
            type = BuildingType.SCHOOL,
            x = -36f, z = -34f,
            width = 18f, depth = 10f, height = 5.6f,
            rotationDeg = 0f,
            wallColor = 0xFFEBC89E.toInt(),
            roofColor = 0xFFB35432.toInt(),
            trimColor = 0xFF3E6B48.toInt(),
            interior = InteriorId.SCHOOL,
            doorOffsetX = 0f, doorOffsetZ = 5.2f,
            signTextHi = "प्राथमिक पाठशाला"
        ),
        // Enterable College Campus
        BuildingDef(
            id = "college",
            nameHi = "रामपुर महाविद्यालय",
            nameEn = "Rampur College",
            type = BuildingType.COLLEGE,
            x = 48f, z = -36f,
            width = 22f, depth = 13f, height = 7.4f,
            rotationDeg = 0f,
            wallColor = 0xFFF2E2C4.toInt(),
            roofColor = 0xFF9C4730.toInt(),
            trimColor = 0xFF7D2E20.toInt(),
            interior = InteriorId.COLLEGE,
            doorOffsetX = 0f, doorOffsetZ = 6.7f,
            signTextHi = "रामपुर महाविद्यालय"
        ),
        // Village Mandir (Temple) by the pond
        BuildingDef(
            id = "temple",
            nameHi = "गाँव का मंदिर",
            nameEn = "Village Temple",
            type = BuildingType.TEMPLE,
            x = 14f, z = 25f,
            width = 7.5f, depth = 7.5f, height = 7.2f,
            rotationDeg = 0f,
            wallColor = 0xFFF4DFC0.toInt(),
            roofColor = 0xFFD96B27.toInt(),
            trimColor = 0xFFC0392B.toInt(),
            signTextHi = "श्री मंदिर"
        ),
        // Scenic Village Houses forming narrow lanes & courtyards
        BuildingDef(
            id = "house_mud_1", nameHi = "रामू काका का घर", nameEn = "Ramu Kaka's House",
            type = BuildingType.MUD_HOUSE,
            x = -34f, z = 12f, width = 9.5f, depth = 7.5f, height = 4.3f,
            rotationDeg = 0f, wallColor = 0xFFCEAA7E.toInt(), roofColor = 0xFF9A5630.toInt(), trimColor = 0xFFEDE2CC.toInt()
        ),
        BuildingDef(
            id = "house_brick_1", nameHi = "नीला पक्का घर", nameEn = "Blue Brick House",
            type = BuildingType.BRICK_HOUSE,
            x = 34f, z = -10f, width = 10f, depth = 8.5f, height = 5.4f,
            rotationDeg = 0f, wallColor = 0xFFAEC7CE.toInt(), roofColor = 0xFF8E4D37.toInt(), trimColor = 0xFFEAF2F4.toInt()
        ),
        BuildingDef(
            id = "house_mud_2", nameHi = "मिट्टी का घर", nameEn = "Mud Cottage",
            type = BuildingType.MUD_HOUSE,
            x = -16f, z = -22f, width = 9f, depth = 7f, height = 4.2f,
            rotationDeg = 90f, wallColor = 0xFFD2A67C.toInt(), roofColor = 0xFFAB6538.toInt(), trimColor = 0xFFF8EEDC.toInt()
        ),
        BuildingDef(
            id = "house_brick_2", nameHi = "हवेलीनुमा घर", nameEn = "Terracotta House",
            type = BuildingType.BRICK_HOUSE,
            x = 18f, z = -34f, width = 10.5f, depth = 8f, height = 6.0f,
            rotationDeg = 0f, wallColor = 0xFFE5B49A.toInt(), roofColor = 0xFF7D3423.toInt(), trimColor = 0xFFFCF3E3.toInt()
        ),
        BuildingDef(
            id = "house_mud_3", nameHi = "दक्षिण की कुटिया", nameEn = "South Cottage",
            type = BuildingType.MUD_HOUSE,
            x = -10f, z = 44f, width = 9.5f, depth = 7f, height = 4.1f,
            rotationDeg = 0f, wallColor = 0xFFCCA375.toInt(), roofColor = 0xFF9C6937.toInt(), trimColor = 0xFFF2E6D0.toInt()
        ),
        BuildingDef(
            id = "barn_dairy", nameHi = "गौशाला / तबेला", nameEn = "Cattle Barn",
            type = BuildingType.BARN,
            x = 48f, z = 10f, width = 12f, depth = 7.5f, height = 4.2f,
            rotationDeg = 0f, wallColor = 0xFFB8875E.toInt(), roofColor = 0xFF7B4828.toInt(), trimColor = 0xFFEAD7BC.toInt()
        )
    )

    val cropPatches: List<CropPatchDef> = listOf(
        CropPatchDef("wheat_north", -54f, 26f, 28f, 18f, CropKind.WHEAT),
        CropPatchDef("mustard_south", -54f, 54f, 28f, 20f, CropKind.MUSTARD),
        CropPatchDef("wheat_west", -76f, -6f, 20f, 28f, CropKind.WHEAT),
        CropPatchDef("sugarcane_east", 74f, 24f, 20f, 26f, CropKind.SUGARCANE),
        CropPatchDef("mustard_south_far", 14f, 66f, 34f, 18f, CropKind.MUSTARD)
    )

    val trees: List<TreeDef> = buildList {
        // Grand Banyan in central chowk
        add(TreeDef(0f, 0f, TreeKind.BANYAN, 1.55f, 1))
        // Courtyard & road shade neem/mango trees
        val fixed = listOf(
            TreeDef(-26f, -12f, TreeKind.NEEM, 1.15f, 2),
            TreeDef(-8f, 26f, TreeKind.MANGO, 1.1f, 3),
            TreeDef(22f, 4f, TreeKind.NEEM, 1.05f, 4),
            TreeDef(-52f, -20f, TreeKind.MANGO, 1.25f, 5),
            TreeDef(-22f, -44f, TreeKind.NEEM, 1.1f, 6),
            TreeDef(30f, -26f, TreeKind.MANGO, 1.15f, 7),
            TreeDef(66f, -34f, TreeKind.NEEM, 1.2f, 8),
            TreeDef(62f, -16f, TreeKind.MANGO, 1.1f, 9),
            TreeDef(-4f, -46f, TreeKind.NEEM, 1.1f, 10),
            TreeDef(-42f, 42f, TreeKind.MANGO, 1.2f, 11),
            TreeDef(-24f, 64f, TreeKind.NEEM, 1.1f, 12),
            TreeDef(6f, 48f, TreeKind.MANGO, 1.15f, 13),
            // Palm & Banana grove near the pond
            TreeDef(20f, 46f, TreeKind.BANANA, 1.0f, 14),
            TreeDef(25f, 52f, TreeKind.PALM, 1.15f, 15),
            TreeDef(50f, 48f, TreeKind.PALM, 1.2f, 16),
            TreeDef(56f, 34f, TreeKind.BANANA, 1.05f, 17),
            TreeDef(54f, 24f, TreeKind.PALM, 1.1f, 18),
            TreeDef(24f, 20f, TreeKind.BANANA, 0.95f, 19),
            TreeDef(46f, 56f, TreeKind.MANGO, 1.15f, 20),
            // Outer countryside ring
            TreeDef(-78f, 32f, TreeKind.NEEM, 1.25f, 21),
            TreeDef(-76f, 56f, TreeKind.MANGO, 1.3f, 22),
            TreeDef(-72f, -34f, TreeKind.NEEM, 1.25f, 23),
            TreeDef(-56f, -56f, TreeKind.MANGO, 1.2f, 24),
            TreeDef(-16f, -66f, TreeKind.NEEM, 1.3f, 25),
            TreeDef(16f, -62f, TreeKind.MANGO, 1.25f, 26),
            TreeDef(46f, -62f, TreeKind.NEEM, 1.2f, 27),
            TreeDef(78f, -54f, TreeKind.MANGO, 1.3f, 28),
            TreeDef(80f, -12f, TreeKind.NEEM, 1.25f, 29),
            TreeDef(82f, 56f, TreeKind.PALM, 1.25f, 30),
            TreeDef(42f, 76f, TreeKind.NEEM, 1.2f, 31),
            TreeDef(-4f, 82f, TreeKind.MANGO, 1.25f, 32),
            TreeDef(-46f, 78f, TreeKind.NEEM, 1.25f, 33),
            TreeDef(66f, 62f, TreeKind.MANGO, 1.2f, 34),
            TreeDef(-36f, -62f, TreeKind.PALM, 1.15f, 35)
        )
        addAll(fixed)
    }

    val props: List<PropDef> = listOf(
        // Home courtyard props: Charpai, clay pots, radio stool
        PropDef(CHARPAI_HOME_X, CHARPAI_HOME_Z, "charpai", 0f),
        PropDef(-20f, 17.8f, "pot", 0f, 1.0f),
        PropDef(-21f, 17.2f, "pot", 0f, 0.8f),
        PropDef(RADIO_OUTSIDE_X, RADIO_OUTSIDE_Z, "radio_stool", 15f),
        // Chowk benches & water well/handpump
        PropDef(4.5f, 4.2f, "charpai", 90f),
        PropDef(HANDPUMP_X, HANDPUMP_Z, "handpump", 0f),
        PropDef(-23f, 20f, "well", 0f),
        // Farm props: Tube well + haystacks
        PropDef(TUBEWELL_X, TUBEWELL_Z, "tubewell", 0f),
        PropDef(-36f, 18f, "haystack", 0f, 1.2f),
        PropDef(-39f, 15.5f, "haystack", 25f, 0.9f),
        PropDef(-30f, 16f, "pot", 0f, 1.0f),
        // School flagpole & benches
        PropDef(-36f, -21f, "flagpole", 0f),
        PropDef(-44f, -23f, "bench", 0f),
        PropDef(-28f, -23f, "bench", 0f),
        // College courtyard benches
        PropDef(42f, -23f, "bench", 0f),
        PropDef(54f, -23f, "bench", 0f),
        // Shop outdoor pots/sacks
        PropDef(10f, -5.5f, "pot", 0f, 0.95f),
        PropDef(18.5f, -5.5f, "sack", 0f, 1.0f),
        PropDef(19.5f, -6.2f, "sack", 0f, 0.9f),
        // Streetlamps that light up warm yellow at dusk/night
        PropDef(7f, 6f, "lamp", 0f),
        PropDef(-9f, 6f, "lamp", 0f),
        PropDef(7f, -6f, "lamp", 0f),
        PropDef(-24f, -6f, "lamp", 0f),
        PropDef(28f, -6f, "lamp", 0f),
        PropDef(-32f, -18f, "lamp", 0f),
        PropDef(42f, -18f, "lamp", 0f),
        PropDef(22f, 24f, "lamp", 0f),
        PropDef(-26f, 28f, "lamp", 0f),
        // Temple bell pots
        PropDef(10f, 29f, "pot", 0f, 0.9f)
    )

    val shopItems: List<ShopItemDef> = listOf(
        ShopItemDef("chai_patti", "चाय पत्ती", "Chai Patti", 18, "असली असम की खुशबूदार चायपत्ती", "Fragrant Assam tea leaves", "🍵", 10),
        ShopItemDef("jalebi", "ताज़ी जलेबी", "Fresh Jalebi", 15, "गरमा-गरम मीठी जलेबी (+45 ऊर्जा)", "Hot sweet jalebi (+45 energy)", "🥨", 45),
        ShopItemDef("mango_candy", "आम पापड़", "Mango Candy", 10, "खट्टा-मीठा बचपन का स्वाद (+25 ऊर्जा)", "Sweet-tangy 90s favorite (+25 energy)", "🍬", 25),
        ShopItemDef("cheeni", "चीनी (1 किलो)", "Sugar (1 kg)", 12, "दानेदार सफ़ेद चीनी", "Fine white sugar", "🧂", 0),
        ShopItemDef("atta", "गेहूँ का आटा", "Wheat Flour", 22, "चक्की का ताज़ा पिसा आटा", "Fresh stone-ground flour", "🌾", 0),
        ShopItemDef("fodder", "पशु चारा", "Cattle Fodder", 16, "गाय-भैंस के लिए हरा चारा", "Nutritious fodder for dairy cows", "🌿", 0),
        ShopItemDef("lantern", "पीतल की लालटेन", "Brass Lantern", 35, "रात में रास्ते को उजाला देती है", "Warm glowing oil lantern for night", "🏮", 0),
        ShopItemDef("seeds", "गेहूँ के बीज", "Wheat Seeds", 20, "अगली बुआई के लिए बढ़िया बीज", "Quality seeds for the fields", "🌱", 0)
    )

    val radioStations: List<String> = listOf(
        "विविध भारती • मधुर गीत",
        "आकाशवाणी • गाँव समाचार 1994",
        "बांसुरी • राग भूपाली",
        "क्रिकेट कमेंट्री • इंडिया मैच"
    )

    fun createInitialVehicles(): List<VehicleEntity> = listOf(
        VehicleEntity("tractor_1", VehicleType.TRACTOR, 0xFFC02D28.toInt(), 0xFF282828.toInt(), -36f, 25f, 90f),
        VehicleEntity("bicycle_1", VehicleType.BICYCLE, 0xFF242429.toInt(), 0xFFD2A45A.toInt(), -9f, 18f, 35f),
        VehicleEntity("scooter_1", VehicleType.SCOOTER, 0xFFD7C8A6.toInt(), 0xFF425461.toInt(), 17f, -2.5f, -75f),
        VehicleEntity("motorcycle_1", VehicleType.MOTORCYCLE, 0xFF2A2A2D.toInt(), 0xFFBA2F26.toInt(), 5f, -15f, 180f),
        VehicleEntity("bullock_cart_1", VehicleType.BULLOCK_CART, 0xFF8B5E34.toInt(), 0xFFE6D8C3.toInt(), -24f, 44f, -90f)
    )

    fun createInitialAnimals(): List<AnimalEntity> = listOf(
        AnimalEntity("cow_1", AnimalKind.COW, 0xFFF2ECE1.toInt(), 40f, 12f, 40f, 12f, 40f),
        AnimalEntity("cow_2", AnimalKind.COW, 0xFFB07B4E.toInt(), 32f, 15f, 32f, 15f, -35f),
        AnimalEntity("cow_3", AnimalKind.COW, 0xFFE6D4BC.toInt(), 20f, 32f, 20f, 32f, 120f),
        AnimalEntity("buffalo_1", AnimalKind.BUFFALO, 0xFF333135.toInt(), 26f, 42f, 26f, 42f, 160f),
        AnimalEntity("buffalo_2", AnimalKind.BUFFALO, 0xFF2A282C.toInt(), 46f, 17f, 46f, 17f, -110f)
    )

    fun createInitialNpcs(): List<NpcEntity> = listOf(
        NpcEntity(
            id = "ramu_kaka", nameHi = "रामू काका", nameEn = "Ramu Kaka", role = NpcRole.FARMER,
            isFemale = false, shirtColor = 0xFFF0E6D0.toInt(), lowerColor = 0xFFD9CDB5.toInt(),
            skinColor = 0xFFB97D52.toInt(), hairColor = 0xFFCCCCCC.toInt(), accentColor = 0xFFE07A22.toInt(),
            heightScale = 1.0f,
            routines = listOf(
                NpcRoutineTarget(0f, 17.5f, -35f, 32f, InteriorId.NONE, Expression.FOCUSED),
                NpcRoutineTarget(17.5f, 21f, -3f, 5f, InteriorId.NONE, Expression.HAPPY),
                NpcRoutineTarget(21f, 24f, -30f, 18f, InteriorId.NONE, Expression.NEUTRAL)
            ),
            ambientLineHi = "आज गेहूँ बढ़िया लहरा रहे हैं!",
            startX = -35f, startZ = 32f
        ),
        NpcEntity(
            id = "sharma_ji", nameHi = "शर्मा जी", nameEn = "Sharma Ji", role = NpcRole.SHOPKEEPER,
            isFemale = false, shirtColor = 0xFFE6D2A2.toInt(), lowerColor = 0xFF8B7355.toInt(),
            skinColor = 0xFFC68A5E.toInt(), hairColor = 0xFF3E352F.toInt(), accentColor = 0xFFB3392B.toInt(),
            heightScale = 0.98f,
            routines = listOf(
                NpcRoutineTarget(0f, 24f, 14f, -4.5f, InteriorId.NONE, Expression.HAPPY)
            ),
            ambientLineHi = "ताज़ी जलेबी ले लो!",
            startX = 14f, startZ = -4.5f
        ),
        NpcEntity(
            id = "dadi_maa", nameHi = "दादी माँ", nameEn = "Dadi Maa", role = NpcRole.ELDER,
            isFemale = true, shirtColor = 0xFFF2E9DC.toInt(), lowerColor = 0xFFE5D4BE.toInt(),
            skinColor = 0xFFC48B64.toInt(), hairColor = 0xFFEAEAEA.toInt(), accentColor = 0xFFCD6C5A.toInt(),
            heightScale = 0.92f,
            routines = listOf(
                NpcRoutineTarget(0f, 20f, -12.8f, 18.2f, InteriorId.NONE, Expression.HAPPY),
                NpcRoutineTarget(20f, 24f, -15f, 17f, InteriorId.HOME, Expression.NEUTRAL)
            ),
            ambientLineHi = "जीते रहो बेटा!",
            startX = -12.8f, startZ = 18.2f
        ),
        NpcEntity(
            id = "master_ji", nameHi = "मास्टर जी", nameEn = "Master Ji", role = NpcRole.TEACHER,
            isFemale = false, shirtColor = 0xFFE8E4DA.toInt(), lowerColor = 0xFF6B5C4E.toInt(),
            skinColor = 0xFFBE8157.toInt(), hairColor = 0xFF423A35.toInt(), accentColor = 0xFF2B4C6F.toInt(),
            heightScale = 1.02f,
            routines = listOf(
                NpcRoutineTarget(0f, 9f, -36f, -24.5f, InteriorId.NONE, Expression.FOCUSED),
                NpcRoutineTarget(9f, 14.5f, -36f, -25.5f, InteriorId.SCHOOL, Expression.FOCUSED),
                NpcRoutineTarget(14.5f, 18f, -33f, -22f, InteriorId.NONE, Expression.HAPPY),
                NpcRoutineTarget(18f, 24f, 4f, -2f, InteriorId.NONE, Expression.NEUTRAL)
            ),
            ambientLineHi = "चलो बच्चों, पाठशाला का समय!",
            startX = -36f, startZ = -24.5f
        ),
        NpcEntity(
            id = "prof_verma", nameHi = "प्रो. वर्मा", nameEn = "Prof. Verma", role = NpcRole.PROFESSOR,
            isFemale = false, shirtColor = 0xFFD9E3E8.toInt(), lowerColor = 0xFF494D54.toInt(),
            skinColor = 0xFFC58C63.toInt(), hairColor = 0xFF5C5855.toInt(), accentColor = 0xFF7D2E20.toInt(),
            heightScale = 1.03f,
            routines = listOf(
                NpcRoutineTarget(0f, 10f, 48f, -24f, InteriorId.NONE, Expression.HAPPY),
                NpcRoutineTarget(10f, 15.5f, 48f, -24f, InteriorId.COLLEGE, Expression.FOCUSED),
                NpcRoutineTarget(15.5f, 24f, 46f, -22f, InteriorId.NONE, Expression.HAPPY)
            ),
            ambientLineHi = "ज्ञान ही भविष्य की चाबी है।",
            startX = 48f, startZ = -24f
        ),
        NpcEntity(
            id = "sunita_didi", nameHi = "सुनीता दीदी", nameEn = "Sunita Didi", role = NpcRole.VILLAGER,
            isFemale = true, shirtColor = 0xFFD9534F.toInt(), lowerColor = 0xFFE8A438.toInt(),
            skinColor = 0xFFC68A5C.toInt(), hairColor = 0xFF1F1A17.toInt(), accentColor = 0xFFF2C14E.toInt(),
            heightScale = 0.95f,
            routines = listOf(
                NpcRoutineTarget(0f, 12f, -3.5f, -9f, InteriorId.NONE, Expression.HAPPY),
                NpcRoutineTarget(12f, 17f, -15f, -14f, InteriorId.NONE, Expression.NEUTRAL),
                NpcRoutineTarget(17f, 24f, -3f, -8.5f, InteriorId.NONE, Expression.HAPPY)
            ),
            ambientLineHi = "ठंडा पानी पी लो!",
            startX = -3.5f, startZ = -9f
        ),
        NpcEntity(
            id = "gopal", nameHi = "गोपाल", nameEn = "Gopal", role = NpcRole.FARMER,
            isFemale = false, shirtColor = 0xFF4F7942.toInt(), lowerColor = 0xFFE4DAC6.toInt(),
            skinColor = 0xFFB07348.toInt(), hairColor = 0xFF211C18.toInt(), accentColor = 0xFFD4A24E.toInt(),
            heightScale = 1.0f,
            routines = listOf(
                NpcRoutineTarget(0f, 14f, 34f, 16f, InteriorId.NONE, Expression.HAPPY),
                NpcRoutineTarget(14f, 20f, 24f, 28f, InteriorId.NONE, Expression.NEUTRAL),
                NpcRoutineTarget(20f, 24f, 40f, 14f, InteriorId.NONE, Expression.NEUTRAL)
            ),
            ambientLineHi = "ताज़ा दूध तैयार है!",
            startX = 34f, startZ = 16f
        ),
        // 1990s School Students walking together in pairs/groups!
        NpcEntity(
            id = "student_rajesh", nameHi = "राजेश", nameEn = "Rajesh", role = NpcRole.SCHOOL_STUDENT,
            isFemale = false, shirtColor = 0xFFEFF4F8.toInt(), lowerColor = 0xFF2F5580.toInt(),
            skinColor = 0xFFC58A5E.toInt(), hairColor = 0xFF1E1A18.toInt(), accentColor = 0xFF8B4513.toInt(),
            heightScale = 0.78f,
            routines = listOf(
                NpcRoutineTarget(0f, 8.8f, -12f, -4f, InteriorId.NONE, Expression.LAUGHING),
                NpcRoutineTarget(8.8f, 14f, -38f, -20f, InteriorId.NONE, Expression.HAPPY),
                NpcRoutineTarget(14f, 17f, -24f, -12f, InteriorId.NONE, Expression.LAUGHING),
                NpcRoutineTarget(17f, 24f, -18f, 18f, InteriorId.NONE, Expression.HAPPY)
            ),
            ambientLineHi = "चलो कबड्डी खेलें!",
            startX = -12f, startZ = -4f
        ),
        NpcEntity(
            id = "student_meena", nameHi = "मीना", nameEn = "Meena", role = NpcRole.SCHOOL_STUDENT,
            isFemale = true, shirtColor = 0xFFEFF4F8.toInt(), lowerColor = 0xFF2F5580.toInt(),
            skinColor = 0xFFCB9268.toInt(), hairColor = 0xFF1A1614.toInt(), accentColor = 0xFFD94A5A.toInt(),
            heightScale = 0.76f,
            routines = listOf(
                NpcRoutineTarget(0f, 8.8f, -10.5f, -3.5f, InteriorId.NONE, Expression.HAPPY),
                NpcRoutineTarget(8.8f, 14f, -34f, -20f, InteriorId.NONE, Expression.LAUGHING),
                NpcRoutineTarget(14f, 17f, -22f, -11.5f, InteriorId.NONE, Expression.HAPPY),
                NpcRoutineTarget(17f, 24f, -14f, 22f, InteriorId.NONE, Expression.HAPPY)
            ),
            ambientLineHi = "आज विज्ञान का पाठ मज़ेदार है!",
            startX = -10.5f, startZ = -3.5f
        ),
        NpcEntity(
            id = "student_sonu", nameHi = "सोनू", nameEn = "Sonu", role = NpcRole.SCHOOL_STUDENT,
            isFemale = false, shirtColor = 0xFFEFF4F8.toInt(), lowerColor = 0xFF2F5580.toInt(),
            skinColor = 0xFFB87A50.toInt(), hairColor = 0xFF1D1815.toInt(), accentColor = 0xFF2F6F4E.toInt(),
            heightScale = 0.75f,
            routines = listOf(
                NpcRoutineTarget(0f, 8.5f, -26f, -16f, InteriorId.NONE, Expression.LAUGHING),
                NpcRoutineTarget(8.5f, 14.5f, -41f, -19f, InteriorId.NONE, Expression.LAUGHING),
                NpcRoutineTarget(14.5f, 24f, 1f, 7f, InteriorId.NONE, Expression.HAPPY)
            ),
            ambientLineHi = "हाहा, दौड़ो जल्दी!",
            startX = -26f, startZ = -16f
        ),
        NpcEntity(
            id = "student_kavita", nameHi = "कविता", nameEn = "Kavita", role = NpcRole.SCHOOL_STUDENT,
            isFemale = true, shirtColor = 0xFFEFF4F8.toInt(), lowerColor = 0xFF2F5580.toInt(),
            skinColor = 0xFFC78E64.toInt(), hairColor = 0xFF1A1512.toInt(), accentColor = 0xFFE69F24.toInt(),
            heightScale = 0.77f,
            routines = listOf(
                NpcRoutineTarget(0f, 8.5f, -24.5f, -16.5f, InteriorId.NONE, Expression.HAPPY),
                NpcRoutineTarget(8.5f, 14.5f, -31f, -19f, InteriorId.NONE, Expression.HAPPY),
                NpcRoutineTarget(14.5f, 24f, 3f, 6.5f, InteriorId.NONE, Expression.LAUGHING)
            ),
            ambientLineHi = "स्कूल में आज चित्रकला है!",
            startX = -24.5f, startZ = -16.5f
        ),
        // 1990s College Students
        NpcEntity(
            id = "college_amit", nameHi = "अमित", nameEn = "Amit", role = NpcRole.COLLEGE_STUDENT,
            isFemale = false, shirtColor = 0xFF4A789C.toInt(), lowerColor = 0xFF2F323A.toInt(),
            skinColor = 0xFFC4885D.toInt(), hairColor = 0xFF1A1614.toInt(), accentColor = 0xFFB85A34.toInt(),
            heightScale = 1.02f,
            routines = listOf(
                NpcRoutineTarget(0f, 9.5f, 20f, -2f, InteriorId.NONE, Expression.HAPPY),
                NpcRoutineTarget(9.5f, 15.5f, 44f, -20f, InteriorId.NONE, Expression.HAPPY),
                NpcRoutineTarget(15.5f, 24f, 12f, -2f, InteriorId.NONE, Expression.LAUGHING)
            ),
            ambientLineHi = "कॉलेज चलें या पहले चाय?",
            startX = 20f, startZ = -2f
        ),
        NpcEntity(
            id = "college_priya", nameHi = "प्रिया", nameEn = "Priya", role = NpcRole.COLLEGE_STUDENT,
            isFemale = true, shirtColor = 0xFFD99A2E.toInt(), lowerColor = 0xFF3E6E64.toInt(),
            skinColor = 0xFFD0986E.toInt(), hairColor = 0xFF1D1714.toInt(), accentColor = 0xFFF2D29B.toInt(),
            heightScale = 0.96f,
            routines = listOf(
                NpcRoutineTarget(0f, 9.5f, 21.6f, -2.5f, InteriorId.NONE, Expression.LAUGHING),
                NpcRoutineTarget(9.5f, 15.5f, 46f, -20f, InteriorId.NONE, Expression.LAUGHING),
                NpcRoutineTarget(15.5f, 24f, 13.5f, -1.5f, InteriorId.NONE, Expression.HAPPY)
            ),
            ambientLineHi = "नोट्स मिल गए क्या?",
            startX = 21.6f, startZ = -2.5f
        )
    )

    fun areaNameAt(x: Float, z: Float, interior: InteriorId): Pair<String, String> {
        if (interior != InteriorId.NONE) return interior.titleHi to interior.titleEn
        return when {
            x < -28f && z > 14f -> "खेत और ट्यूबवेल" to "Fields & Tube Well"
            x < -22f && z < -18f -> "प्राथमिक पाठशाला" to "Primary School"
            x > 30f && z < -18f -> "रामपुर महाविद्यालय" to "Rampur College"
            x > 16f && z > 16f -> "गाँव का तालाब" to "Village Pond"
            x in -24f..-4f && z in 4f..26f -> "मेरा आँगन और घर" to "My Courtyard & Home"
            x in 6f..26f && z in -18f..-1f -> "किराना बाज़ार" to "Kirana Market"
            x in -18f..18f && z in -12f..12f -> "बरगद का चौक" to "Banyan Chowk"
            else -> "गाँव की गलियाँ" to "Village Lanes"
        }
    }
}
