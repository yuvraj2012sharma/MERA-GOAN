package com.example.game

object VillageDialogues {

    private fun weatherNote(weather: WeatherType): Pair<String, String> = when (weather) {
        WeatherType.SUNNY -> "आज धूप बड़ी सुहानी है!" to "The sunshine feels lovely today!"
        WeatherType.CLOUDY -> "आसमान में बादल छाए हैं, ठंडी हवा चल रही है।" to "Clouds have gathered and a cool breeze is blowing."
        WeatherType.RAINY -> "वाह, सावन की ऐसी झमाझम बारिश! मिट्टी की खुशबू आ रही है।" to "What lovely monsoon rain! You can smell the fresh wet earth."
    }

    private fun timeGreeting(hour: Float): Pair<String, String> = when {
        hour < 11.5f -> "सुप्रभात बेटा!" to "Good morning!"
        hour < 16.5f -> "राम-राम जी!" to "Hello there!"
        hour < 19.8f -> "संध्या नमस्कार!" to "Good evening!"
        else -> "अरे, रात हो चली है, लालटेन साथ रखना!" to "It's getting late at night, keep a lantern handy!"
    }

    fun buildDialogue(
        npc: NpcEntity,
        hour: Float,
        weather: WeatherType,
        cropsWatered: Boolean,
        wheatCount: Int,
        milkCount: Int,
        quizzesAnswered: Set<String>
    ): ActiveDialogueState {
        val (greetHi, greetEn) = timeGreeting(hour)
        val (wHi, wEn) = weatherNote(weather)

        val roleLabelHi = when (npc.role) {
            NpcRole.FARMER -> "किसान"
            NpcRole.SHOPKEEPER -> "दुकानदार"
            NpcRole.TEACHER -> "अध्यापक"
            NpcRole.PROFESSOR -> "प्रोफ़ेसर"
            NpcRole.ELDER -> "बुज़ुर्ग"
            NpcRole.VILLAGER -> "ग्रामवासी"
            NpcRole.SCHOOL_STUDENT -> "स्कूली छात्र"
            NpcRole.COLLEGE_STUDENT -> "कॉलेज छात्र"
        }

        val opening: Pair<String, String>
        val questions: MutableList<DialogueQuestion> = mutableListOf()

        when (npc.id) {
            "ramu_kaka" -> {
                opening = "$greetHi खेतों में आपका स्वागत है। $wHi" to
                    "$greetEn Welcome to the fields. $wEn"
                questions += DialogueQuestion(
                    id = "ramu_work",
                    labelHi = "खेत में आज क्या काम है?",
                    labelEn = "What farm work needs doing?",
                    answerHi = if (!cropsWatered) {
                        "बेटा, पहले ट्यूबवेल चालू करके गेहूँ की सिंचाई कर दो, फिर सुनहरी फ़सल काट लो! मेहनत का इनाम भी मिलेगा।"
                    } else {
                        "शाबाश! सिंचाई तो हो चुकी है। अब फ़सल लहलहा रही है, चाहो तो और गेहूँ काटकर मंडी ले जाओ।"
                    },
                    answerEn = if (!cropsWatered) {
                        "Start the tube well to irrigate the wheat field first, then harvest the golden crop! I'll reward your help."
                    } else {
                        "Well done! The irrigation is done and the wheat is thriving. Feel free to harvest more bundles!"
                    },
                    expression = if (cropsWatered) Expression.HAPPY else Expression.FOCUSED
                )
                questions += DialogueQuestion(
                    id = "ramu_tractor",
                    labelHi = "यह लाल ट्रैक्टर किसका है?",
                    labelEn = "Whose red tractor is that?",
                    answerHi = "मेरा ही है! 1991 में बैंक से कर्ज़ लेकर लिया था। चाहो तो पास जाकर चला कर देखो, गाँव की सड़क पर शानदार दौड़ता है।",
                    answerEn = "It's mine! Bought it in 1991. Walk up to it and take it for a spin along the village roads!",
                    expression = Expression.LAUGHING
                )
                questions += DialogueQuestion(
                    id = "ramu_weather",
                    labelHi = "मौसम और फ़सल के बारे में बताइए",
                    labelEn = "How is the weather for crops?",
                    answerHi = when (weather) {
                        WeatherType.RAINY -> "ऐसी बारिश सरसों और गेहूँ के लिए अमृत जैसी है। अबकी बार अच्छी पैदावार होगी!"
                        WeatherType.CLOUDY -> "बादल घने हैं, लगता है शाम तक पानी बरसेगा। चारा ढँक देना होगा।"
                        WeatherType.SUNNY -> "तेज़ धूप से दाने बढ़िया सूखते हैं। बस दोपहर में ट्यूबवेल से पानी चलाते रहना।"
                    },
                    answerEn = when (weather) {
                        WeatherType.RAINY -> "This rain is nectar for wheat and mustard! We'll have a great harvest."
                        WeatherType.CLOUDY -> "Heavy clouds—it might rain by evening. Better cover the fodder."
                        WeatherType.SUNNY -> "Bright sunshine ripens the grain well. Keep the tube well running."
                    },
                    expression = Expression.HAPPY
                )
                questions += DialogueQuestion(
                    id = "ramu_story",
                    labelHi = "1990 के गाँव की कोई याद सुनाइए",
                    labelEn = "Share a 1990s village memory",
                    answerHi = "रविवार सुबह सारा गाँव एक ही ब्लैक-एंड-व्हाइट टीवी के सामने 'रामायण' और 'चित्रहार' देखने बैठ जाता था। वह भी क्या सादा ज़माना था!",
                    answerEn = "Every Sunday morning the whole village squeezed around one black-and-white TV. Such simple, joyful days!",
                    expression = Expression.HAPPY
                )
            }

            "sharma_ji" -> {
                opening = "$greetHi शर्मा किराना स्टोर में आइए! गरम चायपत्ती, चीनी, आटा, और बच्चों के लिए ताज़ी जलेबी सब मिलेगी।" to
                    "$greetEn Welcome to Sharma Kirana Store! Tea leaves, sugar, flour, and fresh jalebi—all right here."
                questions += DialogueQuestion(
                    id = "sharma_rates",
                    labelHi = "आजकल बाज़ार का क्या भाव है?",
                    labelEn = "How are market prices these days?",
                    answerHi = "अरे 1994 में अभी तो सब सस्ता ही है—चाय ₹18, चीनी ₹12, और गरमा-गरम जलेबी ₹15! शहर जाने की कोई ज़रूरत नहीं।",
                    answerEn = "In 1994 things are still affordable—tea is ₹18, sugar ₹12, fresh jalebi ₹15! No need to travel to the city.",
                    expression = Expression.HAPPY
                )
                questions += DialogueQuestion(
                    id = "sharma_news",
                    labelHi = "गाँव में कोई नई ख़बर?",
                    labelEn = "Any village news?",
                    answerHi = "शहर से नया रेडियो आया है। शाम को बरगद के चबूतरे पर सब बैठकर विविध भारती और क्रिकेट कमेंट्री सुनेंगे!",
                    answerEn = "A new radio broadcast arrived! Everyone will gather under the banyan tree tonight for Vividh Bharati and cricket commentary.",
                    expression = Expression.LAUGHING
                )
                questions += DialogueQuestion(
                    id = "sharma_scooter",
                    labelHi = "बाहर स्कूटर बड़ा चमक रहा है!",
                    labelEn = "That scooter outside looks shiny!",
                    answerHi = "हाँ, नया पेंट करवाया है। तुमको गाँव घूमना हो तो बेझिझक चलाकर देख आना, बस हॉर्न बजाते रहना!",
                    answerEn = "Just got it polished! Take it around the village lanes anytime—just honk at the crossroads!",
                    expression = Expression.HAPPY
                )
            }

            "master_ji" -> {
                opening = "$greetHi प्राथमिक पाठशाला में आपका स्वागत है। शिक्षा ही गाँव की सबसे बड़ी ताकत है!" to
                    "$greetEn Welcome to the Primary School. Education is our village's greatest strength!"
                questions += DialogueQuestion(
                    id = "master_students",
                    labelHi = "स्कूल के बच्चे कैसे पढ़ रहे हैं?",
                    labelEn = "How are the students studying?",
                    answerHi = "राजेश, मीना, सोनू और कविता बहुत होशियार हैं! सुबह प्रार्थना के बाद पहाड़े, हिंदी और विज्ञान बड़े मन से पढ़ते हैं।",
                    answerEn = "Rajesh, Meena, Sonu and Kavita are very bright! After morning assembly they study tables, Hindi, and science eagerly.",
                    expression = Expression.HAPPY
                )
                val qDone = "quiz_master" in quizzesAnswered
                questions += DialogueQuestion(
                    id = "quiz_master",
                    labelHi = if (qDone) "कोई और ज्ञान की बात बताइए" else "सवाल पूछिए! (₹15 इनाम)",
                    labelEn = if (qDone) "Tell me another wise thought" else "Ask me a quiz! (₹15 prize)",
                    answerHi = if (qDone) {
                        "याद रखना—सच्चाई, मेहनत और आपसी भाईचारा यही हमारे गाँव की असली पहचान है।"
                    } else {
                        "शाबाश सही सोचा! भारत की राजधानी नई दिल्ली है और हमारा राष्ट्रीय पक्षी मोर है। यह लो ₹15 की शाबाशी!"
                    },
                    answerEn = if (qDone) {
                        "Remember—honesty, hard work, and brotherhood are the true identity of our village."
                    } else {
                        "Correct! India's capital is New Delhi and our national bird is the peacock. Here is ₹15 as a prize!"
                    },
                    expression = Expression.LAUGHING,
                    rewardRupees = if (qDone) 0 else 15,
                    quizChoiceCorrect = !qDone
                )
                questions += DialogueQuestion(
                    id = "master_games",
                    labelHi = "मैदान में बच्चे कौन-सा खेल खेलते हैं?",
                    labelEn = "What games do kids play outside?",
                    answerHi = "कबड्डी, खो-खो, गिल्ली-डंडा और कंचे! आजकल शाम को सब मिलकर पतंग भी उड़ाते हैं।",
                    answerEn = "Kabaddi, kho-kho, gilli-danda, and marbles! On sunny evenings they fly kites too.",
                    expression = Expression.HAPPY
                )
            }

            "prof_verma" -> {
                opening = "$greetHi रामपुर महाविद्यालय में आइए। शहर जैसा ही माहौल है पर गाँव की सादगी के साथ।" to
                    "$greetEn Welcome to Rampur College. Big ambitions with peaceful village simplicity."
                questions += DialogueQuestion(
                    id = "verma_1994",
                    labelHi = "1990 के दशक में कॉलेज कैसा बदल रहा है?",
                    labelEn = "How is college life changing in the 90s?",
                    answerHi = "अमित और प्रिया जैसे छात्र विज्ञान और कंप्यूटर के बारे में पूछते रहते हैं। कुछ सालों में हर घर में फ़ोन और कंप्यूटर होगा!",
                    answerEn = "Students like Amit and Priya keep asking about science and computers. Soon every town will have them!",
                    expression = Expression.FOCUSED
                )
                val qDone = "quiz_verma" in quizzesAnswered
                questions += DialogueQuestion(
                    id = "quiz_verma",
                    labelHi = if (qDone) "किताबों के बारे में कुछ बताइए" else "विज्ञान का सवाल पूछिए (₹20 इनाम)",
                    labelEn = if (qDone) "Tell me about the library" else "Ask a science quiz (₹20 prize)",
                    answerHi = if (qDone) {
                        "पुस्तकालय में प्रेमचंद के उपन्यास से लेकर भौतिकी की नई किताबें रखी हैं। जब जी चाहे आकर पढ़ना।"
                    } else {
                        "अद्भुत! पौधे धूप में प्रकाश-संश्लेषण (Photosynthesis) से अपना भोजन बनाते हैं। लो ₹20, चाय-जलेबी खा लेना!"
                    },
                    answerEn = if (qDone) {
                        "Our library holds everything from Premchand novels to modern physics books. Visit anytime!"
                    } else {
                        "Spot on! Plants make food using sunlight through photosynthesis. Take ₹20 for chai and jalebi!"
                    },
                    expression = Expression.HAPPY,
                    rewardRupees = if (qDone) 0 else 20,
                    quizChoiceCorrect = !qDone
                )
                questions += DialogueQuestion(
                    id = "verma_weather",
                    labelHi = "आज के मौसम पर आपका क्या कहना है?",
                    labelEn = "What do you think of today's weather?",
                    answerHi = "$wHi कॉलेज के आँगन में बैठकर कविता पढ़ने का एकदम सही दिन है।",
                    answerEn = "$wEn A perfect day to sit in the college courtyard and read poetry.",
                    expression = Expression.HAPPY
                )
            }

            "dadi_maa" -> {
                opening = "आओ मेरे लाल! बैठो चारपाई पर। दिन भर गाँव घूमते रहते हो, कुछ खाया या नहीं?" to
                    "Come, dear! Sit on the charpai. You've been roaming the village all day—have you eaten?"
                questions += DialogueQuestion(
                    id = "dadi_blessing",
                    labelHi = "दादी, कोई अच्छी कहानी सुनाइए",
                    labelEn = "Dadi, tell me a village story",
                    answerHi = "हमारे गाँव का यह बरगद सौ साल से भी पुराना है। हर तीज-त्योहार और सावन के झूले इसी की छाया में सजते हैं।",
                    answerEn = "This banyan tree is over a hundred years old. Every festival and monsoon swing gathers under its shade.",
                    expression = Expression.HAPPY
                )
                questions += DialogueQuestion(
                    id = "dadi_radio",
                    labelHi = "पुराने रेडियो पर क्या बज रहा है?",
                    labelEn = "What's playing on the old radio?",
                    answerHi = "मोहम्मद रफ़ी और लता मंगेशकर के पुराने गीत सुनकर मन खुश हो जाता है। शाम को आवाज़ थोड़ा बढ़ा देना!",
                    answerEn = "Listening to classic Hindi songs on the transistor lifts the spirit. Turn it up in the evening!",
                    expression = Expression.LAUGHING
                )
                questions += DialogueQuestion(
                    id = "dadi_rest",
                    labelHi = "मैं थक गया हूँ, थोड़ा आराम करूँ?",
                    labelEn = "I'm tired—can I rest a bit?",
                    answerHi = "बिलकुल बेटा! घर के अंदर चारपाई बिछी है, आराम करके नई सुबह ताज़े मन से उठना।",
                    answerEn = "Of course! The charpai is ready inside home. Rest and wake up refreshed for any time of day.",
                    expression = Expression.HAPPY
                )
            }

            "sunita_didi" -> {
                opening = "$greetHi हैंडपंप से ठंडा पानी भरने आई थी। $wHi" to
                    "$greetEn I came to fetch cool water from the hand pump. $wEn"
                questions += DialogueQuestion(
                    id = "sunita_water",
                    labelHi = "क्या मैं हैंडपंप चलाकर पानी निकालूँ?",
                    labelEn = "Can I pump water here?",
                    answerHi = "हाँ बिलकुल! हैंडल ज़ोर से ऊपर-नीचे करना, ताज़ा ठंडा पानी पीकर सारी थकान दूर हो जाएगी।",
                    answerEn = "Yes! Pump the handle right here—a drink of cool water refreshes your energy instantly.",
                    expression = Expression.HAPPY
                )
                questions += DialogueQuestion(
                    id = "sunita_milk",
                    labelHi = "गाय और भैंसें कहाँ चर रही हैं?",
                    labelEn = "Where are the cows and buffaloes?",
                    answerHi = "गोपाल भैया तालाब के पास हैं। चाहो तो चारा खिलाकर ताज़ा दूध इकट्ठा कर सकते हो!",
                    answerEn = "Gopal is with them by the pond and pasture. You can feed fodder and collect fresh milk!",
                    expression = Expression.HAPPY
                )
            }

            "gopal" -> {
                opening = "$greetHi तालाब के किनारे बड़ी ठंडक रहती है! गायों-भैंसों का ध्यान रख रहा हूँ।" to
                    "$greetEn It's so cool by the pond! Taking care of the cows and buffaloes."
                questions += DialogueQuestion(
                    id = "gopal_milk",
                    labelHi = "अब तक कितना दूध जमा हुआ?",
                    labelEn = "How much milk have we collected?",
                    answerHi = if (milkCount == 0) {
                        "अभी तुमने एक बार भी नहीं दुहा! पास खड़ी गाय के पास जाकर मदद करो, ₹20 मिल जाएँगे।"
                    } else {
                        "वाह! तुमने $milkCount बार ताज़ा दूध जमा किया है। गाँव की डेयरी खुश है!"
                    },
                    answerEn = if (milkCount == 0) {
                        "Walk up to the cow nearby and help milk her—you'll earn ₹20!"
                    } else {
                        "Great job! You've collected fresh milk $milkCount times so far!"
                    },
                    expression = Expression.HAPPY
                )
                questions += DialogueQuestion(
                    id = "gopal_cart",
                    labelHi = "बैलगाड़ी पर सवारी कर सकता हूँ?",
                    labelEn = "Can I ride the bullock cart?",
                    answerHi = "हाँ! धीमे-धीमे खेत की पगडंडी पर बैलगाड़ी चलाने का अलग ही सुकून है।",
                    answerEn = "Sure! Driving the bullock cart gently down the dusty field lane is pure peace.",
                    expression = Expression.LAUGHING
                )
            }

            "student_rajesh", "student_meena", "student_sonu", "student_kavita" -> {
                opening = "नमस्ते भैया! हम सब साथ में पाठशाला जा रहे हैं—आज खेल की घंटी भी है!" to
                    "Hello! We're all walking to school together—today we have games period too!"
                questions += DialogueQuestion(
                    id = "${npc.id}_fun",
                    labelHi = "आज स्कूल में सबसे मज़ेदार क्या है?",
                    labelEn = "What's the most fun at school today?",
                    answerHi = "लंच में सब मिलकर आमपापड़ और जलेबी बाँटेंगे, फिर मैदान में कबड्डी खेलेंगे! हाहाहा!",
                    answerEn = "We'll share mango candy and jalebi at lunch, then play kabaddi on the playground! Haha!",
                    expression = Expression.LAUGHING
                )
                questions += DialogueQuestion(
                    id = "${npc.id}_subject",
                    labelHi = "तुम्हारा पसंदीदा विषय कौन-सा है?",
                    labelEn = "What is your favorite subject?",
                    answerHi = "मुझे विज्ञान और चित्रकला बहुत पसंद है। बड़े होकर मैं भी डॉक्टर या इंजीनियर बनना चाहता हूँ!",
                    answerEn = "I love science and drawing! When I grow up, I want to become a doctor or engineer.",
                    expression = Expression.HAPPY
                )
                questions += DialogueQuestion(
                    id = "${npc.id}_cycle",
                    labelHi = "गाँव में साइकिल चलाना कैसा लगता है?",
                    labelEn = "Do you enjoy cycling in the village?",
                    answerHi = "बहुत मज़ा आता है! ट्रिंग-ट्रिंग घंटी बजाते हुए नीम के पेड़ों के नीचे से निकलना कमाल है!",
                    answerEn = "So much fun! Ringing 'tring-tring!' while breezing under the neem trees is awesome!",
                    expression = Expression.LAUGHING
                )
            }

            "college_amit", "college_priya" -> {
                opening = "हाय! हम रामपुर कॉलेज जा रहे हैं। $wHi" to
                    "Hi! We're heading to Rampur College. $wEn"
                questions += DialogueQuestion(
                    id = "${npc.id}_campus",
                    labelHi = "कॉलेज की पढ़ाई कैसी चल रही है?",
                    labelEn = "How are college studies going?",
                    answerHi = "परीक्षा पास है इसलिए नोट्स बाँट रहे हैं, पर शाम को किराना दुकान पर चाय-समौसा पक्का!",
                    answerEn = "Exams are near so we're sharing notes—and definitely grabbing evening chai at the shop!",
                    expression = Expression.HAPPY
                )
                questions += DialogueQuestion(
                    id = "${npc.id}_music",
                    labelHi = "कौन-सा नया गाना पसंद है?",
                    labelEn = "Which 90s song is your favorite?",
                    answerHi = "आजकल कैसेट प्लेयर पर नब्बे के दशक के मीठे गाने सुनते रहते हैं। पूरा गाँव गुनगुनाता है!",
                    answerEn = "We keep replaying classic 90s cassette melodies! The whole village hums along.",
                    expression = Expression.LAUGHING
                )
                questions += DialogueQuestion(
                    id = "${npc.id}_wheat",
                    labelHi = "रामू काका के खेत गए थे क्या?",
                    labelEn = "Did you visit Ramu Kaka's farm?",
                    answerHi = if (wheatCount > 0) {
                        "हाँ! सुना है तुमने $wheatCount गट्ठर गेहूँ काटकर मदद की। बहुत अच्छे!"
                    } else {
                        "हाँ, सरसों और गेहूँ पीले-हरे लहरा रहे हैं। वहाँ ट्रैक्टर और बैलगाड़ी दोनों हैं!"
                    },
                    answerEn = if (wheatCount > 0) {
                        "Yes! Heard you helped harvest $wheatCount bundles of wheat. Awesome!"
                    } else {
                        "Yes, the wheat and mustard fields are glowing! Both the tractor and bullock cart are there."
                    },
                    expression = Expression.HAPPY
                )
            }

            else -> {
                opening = "$greetHi हमारे शांत गाँव में आपका स्वागत है! $wHi" to
                    "$greetEn Welcome to our peaceful village! $wEn"
            }
        }

        return ActiveDialogueState(
            npcId = npc.id,
            npcNameHi = npc.nameHi,
            npcNameEn = npc.nameEn,
            npcRoleLabelHi = roleLabelHi,
            currentTextHi = opening.first,
            currentTextEn = opening.second,
            expression = npc.expression,
            questions = questions
        )
    }
}
