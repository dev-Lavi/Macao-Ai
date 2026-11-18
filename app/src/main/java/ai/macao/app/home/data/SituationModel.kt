package ai.macao.app.home.data

import ai.macao.app.R
import ai.macao.app.data.LanguageConfig
import ai.macao.app.data.LanguageRegistry

enum class SituationStepType {
    // Generalized Universal 5-Step Mission Pipeline
    SCENE_INTRO,
    PRONUNCIATION_PRACTICE,
    VERIFICATION_GRID,
    SPEAKING_CHALLENGE,
    MISSION_COMPLETE,

    // Legacy step values for compatibility
    INTRO,
    PACKING,
    LEARN_PLACES,
    LISTENING_ANNOUNCEMENT,
    FIND_SEAT,
    HOTEL_RECEPTION,
    HOTEL_VERIFICATION,
    HOTEL_SPEAKING,
    PHARMACY_COUNTER,
    PHARMACY_VERIFICATION,
    PHARMACY_SPEAKING,
}

enum class MissionType {
    AIRPORT,
    HOTEL,
    PHARMACY,
}

data class HotelGreetingOption(
    val id: String = "",
    val targetText: String = "",
    val nativeTranslation: String = "",
    val iconType: String = "key", // "key", "id", "wifi"
)

data class HotelMissionDetails(
    val hotelName: String = "Le Petit Marais",
    val roomNumber: String = "204",
    val sceneAudioText: String = "Buenos días, bienvenido al hotel Le Petit Marais. ¿Tiene una reserva?",
    val greetingOptions: List<HotelGreetingOption> = emptyList(),
    val culturalTip: String = "",
    val conciergeDialogue: String = "Por favor, sus documentos de registro y pasaporte.",
    val pronunciationTip: String = "Try emphasizing 'llave' (ya-veh).",
)

data class PharmacySymptomOption(
    val id: String = "",
    val targetText: String = "",
    val nativeTranslation: String = "",
    val iconType: String = "kit", // "kit", "bottle", "clock"
)

data class PharmacyMissionDetails(
    val pharmacyName: String = "Farmacia San Jerónimo",
    val counterTitle: String = "En el Mostrador",
    val sceneAudioText: String = "Buenos días, bienvenido a la Farmacia San Jerónimo. ¿En qué le puedo ayudar hoy?",
    val symptomOptions: List<PharmacySymptomOption> = emptyList(),
    val pharmaceuticalTip: String = "In Spain, pharmacists can recommend effective over-the-counter medication (like Paracetamol or Ibuprofeno) directly without a doctor's prescription for mild headaches.",
    val requestedMedicineName: String = "Paracetamol (Para el dolor)",
    val pharmacistFeedback: String = "The pharmacist confirms this is suitable for headache and pain relief.",
    val pronunciationTip: String = "Roll the \"r\" gently in \"para\" and emphasize the soft \"d\" in \"dolor\".",
)

data class AirportDialogueOption(
    val id: String = "",
    val targetText: String = "",
    val nativeTranslation: String = "",
    val iconType: String = "ticket",
    val isCorrect: Boolean = false,
)

data class AirportMissionDetails(
    val gateNumber: String = "A24",
    val sceneAudioText: String = "",
    val prompt: String = "Listen carefully. Which gate was announced?",
    val gateOptions: List<AirportDialogueOption> = emptyList(),
    val gateStaffDialogue: String = "Please show your boarding pass and passport.",
    val culturalTip: String = "",
)

data class PackingItem(
    val id: String = "",
    val targetName: String = "",
    val nativeTranslation: String = "",
    val imageRes: Int = R.drawable.passport,
    val assetKey: String? = null,
    val isRequired: Boolean = true,
) {
    fun getResolvedImageRes(): Int {
        return when (assetKey) {
            "passport" -> R.drawable.passport
            "headphones" -> R.drawable.headphones
            "glasses" -> R.drawable.glasses
            "bottles" -> R.drawable.bottles
            "book1" -> R.drawable.book1
            "coffee" -> R.drawable.coffee
            "sittingarea" -> R.drawable.sittingarea
            "hotel" -> R.drawable.hotel
            "bags" -> R.drawable.bags
            "keys" -> R.drawable.keys
            "capsule" -> R.drawable.capsule
            "meds" -> R.drawable.meds
            "pharmacy" -> R.drawable.pharmacy
            "lemons" -> R.drawable.lemons
            else -> imageRes
        }
    }
}

data class MissionDialogueOption(
    val id: String = "",
    val targetText: String = "",
    val nativeTranslation: String = "",
    val iconType: String = "key",
)

data class PlaceItem(
    val id: String = "",
    val targetName: String = "",
    val nativeTranslation: String = "",
    val iconRes: Int = R.drawable.takeoff,
    val iconKey: String? = null,
) {
    fun resolveIconRes(): Int {
        if (!iconKey.isNullOrBlank()) {
            return when (iconKey.lowercase()) {
                "bus", "bus_stop" -> R.drawable.ic_bus
                "train", "station", "railway", "railway_station" -> R.drawable.ic_train
                "departure", "departures" -> R.drawable.ic_departure
                "airport", "takeoff" -> R.drawable.takeoff
                "baggage", "bags", "luggage" -> R.drawable.bags
                "keys" -> R.drawable.keys
                "hotel", "room" -> R.drawable.hotel
                "passport" -> R.drawable.passport
                "coffee" -> R.drawable.coffee
                "pharmacy" -> R.drawable.pharmacy
                "meds" -> R.drawable.meds
                "capsule" -> R.drawable.capsule
                "bottles" -> R.drawable.bottles
                "book" -> R.drawable.book1
                else -> iconRes
            }
        }

        // Smart text fallback matching any language (Hindi, Japanese, Spanish, English, etc.)
        val combined = (targetName + " " + nativeTranslation).lowercase()
        return when {
            combined.contains("bus") || combined.contains("बस") || combined.contains("バス") || combined.contains("autobús") -> R.drawable.ic_bus
            combined.contains("train") || combined.contains("railway") || combined.contains("station") || combined.contains("रेलवे") || combined.contains("駅") || combined.contains("estación") -> R.drawable.ic_train
            combined.contains("depart") || combined.contains("प्रस्थान") || combined.contains("出発") || combined.contains("salida") -> R.drawable.ic_departure
            combined.contains("baggage") || combined.contains("luggage") || combined.contains("सामान") || combined.contains("手荷物") || combined.contains("equipaje") -> R.drawable.bags
            combined.contains("airport") || combined.contains("हवाई") || combined.contains("空港") || combined.contains("aeropuerto") -> R.drawable.takeoff
            combined.contains("hotel") || combined.contains("ryokan") || combined.contains("旅館") || combined.contains("heya") || combined.contains("部屋") -> R.drawable.hotel
            combined.contains("key") || combined.contains("kagi") || combined.contains("鍵") || combined.contains("llave") -> R.drawable.keys
            combined.contains("coffee") || combined.contains("kōhī") || combined.contains("コーヒー") || combined.contains("café") -> R.drawable.coffee
            combined.contains("pharmacy") || combined.contains("farmacia") || combined.contains("薬局") -> R.drawable.pharmacy
            else -> iconRes
        }
    }

    fun isVectorIcon(): Boolean {
        val res = resolveIconRes()
        return res == R.drawable.takeoff ||
               res == R.drawable.ic_bus ||
               res == R.drawable.ic_train ||
               res == R.drawable.ic_departure ||
               res == R.drawable.compass
    }
}

data class ListeningQuestion(
    val audioText: String = "",
    val prompt: String = "",
    val options: List<String> = emptyList(),
    val correctAnswer: String = "",
)

data class SeatChallenge(
    val boardingPassSeat: String = "18A",
    val prompt: String = "",
    val options: List<String> = emptyList(),
    val correctAnswer: String = "",
    val vocabulary: List<Pair<String, String>> = emptyList(), // Target -> Native
)

data class SpeakingChallenge(
    val phrase: String = "",
    val translation: String = "",
    val phoneticHint: String = "",
    val imageRes: Int = R.drawable.coffee,
    val assetKey: String? = null,
) {
    fun getResolvedImageRes(): Int {
        return when (assetKey) {
            "coffee" -> R.drawable.coffee
            "passport" -> R.drawable.passport
            "headphones" -> R.drawable.headphones
            "sittingarea" -> R.drawable.sittingarea
            "hotel" -> R.drawable.hotel
            "bags" -> R.drawable.bags
            "keys" -> R.drawable.keys
            "capsule" -> R.drawable.capsule
            "meds" -> R.drawable.meds
            "pharmacy" -> R.drawable.pharmacy
            "lemons" -> R.drawable.lemons
            else -> imageRes
        }
    }
}

data class MissionSummary(
    val title: String = "",
    val subtitle: String = "",
    val wordsCount: Int = 12,
    val phrasesCount: Int = 3,
    val situationsCount: Int = 4,
    val skills: List<String> = emptyList(),
    val tip: String = "",
)

data class MissionData(
    val id: String = "mission_airport_01",
    val missionNumber: String = "Mission 01",
    val levelId: String = "level_1",
    val languageCode: String = "es",
    val title: String = "",
    val subtitle: String = "",
    val goalDescription: String = "",
    val arrivalCode: String = "MAD",
    val rewardTitle: String = "Café con leche",
    val destination: String = "Spain",
    val heroImageRes: Int = R.drawable.sittingarea,
    val heroAssetKey: String? = "sittingarea",
    val order: Int = 1,
    val published: Boolean = true,
    val packingItems: List<PackingItem> = emptyList(),
    val places: List<PlaceItem> = emptyList(),
    val announcement: ListeningQuestion = ListeningQuestion(),
    val seatChallenge: SeatChallenge = SeatChallenge(),
    val speakingChallenge: SpeakingChallenge = SpeakingChallenge(),
    val summary: MissionSummary = MissionSummary(),
    val missionType: MissionType = MissionType.AIRPORT,
    val hotelDetails: HotelMissionDetails? = null,
    val pharmacyDetails: PharmacyMissionDetails? = null,
    val airportDetails: AirportMissionDetails? = null,
) {
    fun resolveHeroImageRes(): Int {
        return when {
            heroAssetKey == "airport_tokyo" || (missionType == MissionType.AIRPORT && (languageCode.startsWith("ja") || destination.equals("Japan", ignoreCase = true))) -> R.drawable.airport_tokyo
            heroAssetKey == "sittingarea" -> R.drawable.sittingarea
            heroAssetKey == "passport" -> R.drawable.passport
            heroAssetKey == "hotel" -> R.drawable.hotel
            heroAssetKey == "bags" -> R.drawable.bags
            heroAssetKey == "keys" -> R.drawable.keys
            heroAssetKey == "capsule" -> R.drawable.capsule
            heroAssetKey == "meds" -> R.drawable.meds
            heroAssetKey == "pharmacy" -> R.drawable.pharmacy
            heroAssetKey == "lemons" -> R.drawable.lemons
            else -> heroImageRes
        }
    }

    fun getSceneAudioText(): String {
        return airportDetails?.sceneAudioText?.takeIf { it.isNotBlank() }
            ?: hotelDetails?.sceneAudioText?.takeIf { it.isNotBlank() }
            ?: pharmacyDetails?.sceneAudioText?.takeIf { it.isNotBlank() }
            ?: announcement.audioText.takeIf { it.isNotBlank() }
            ?: "Welcome!"
    }

    fun getSceneSectionTitle(): String {
        return when (missionType) {
            MissionType.HOTEL -> "At the Reception"
            MissionType.PHARMACY -> "At the Counter"
            MissionType.AIRPORT -> "At the Departure Gate"
        }
    }

    fun getDialogueOptions(): List<MissionDialogueOption> {
        airportDetails?.gateOptions?.takeIf { it.isNotEmpty() }?.let { options ->
            return options.map { MissionDialogueOption(it.id, it.targetText, it.nativeTranslation, it.iconType) }
        }
        hotelDetails?.greetingOptions?.takeIf { it.isNotEmpty() }?.let { options ->
            return options.map { MissionDialogueOption(it.id, it.targetText, it.nativeTranslation, it.iconType) }
        }
        pharmacyDetails?.symptomOptions?.takeIf { it.isNotEmpty() }?.let { options ->
            return options.map { MissionDialogueOption(it.id, it.targetText, it.nativeTranslation, it.iconType) }
        }
        if (announcement.options.isNotEmpty()) {
            return announcement.options.mapIndexed { idx, opt ->
                val (target, trans) = if (opt.contains("(") && opt.endsWith(")")) {
                    val pTarget = opt.substringBefore("(").trim()
                    val pTrans = opt.substringAfter("(").substringBefore(")").trim()
                    pTarget to pTrans
                } else {
                    opt to ""
                }
                MissionDialogueOption("d$idx", target, trans, "ticket")
            }
        }
        return emptyList()
    }

    fun getScenePrompt(): String {
        return when (missionType) {
            MissionType.AIRPORT -> airportDetails?.prompt?.takeIf { it.isNotBlank() }
                ?: announcement.prompt.takeIf { it.isNotBlank() }
                ?: "Listen carefully. Which gate was announced?"
            MissionType.HOTEL -> "Greet the front desk concierge to begin check-in:"
            MissionType.PHARMACY -> "Describe your symptom or request medication:"
        }
    }

    fun getSceneHeaderLabel(): String {
        return when (missionType) {
            MissionType.AIRPORT -> "ANNOUNCED GATE"
            MissionType.HOTEL -> "SELECT YOUR GREETING"
            MissionType.PHARMACY -> "DESCRIBE YOUR SYMPTOMS"
        }
    }

    fun getHostDialogue(): String {
        return airportDetails?.gateStaffDialogue?.takeIf { it.isNotBlank() }
            ?: hotelDetails?.conciergeDialogue?.takeIf { it.isNotBlank() }
            ?: pharmacyDetails?.pharmacistFeedback?.takeIf { it.isNotBlank() }
            ?: "Please show your required items."
    }

    fun getHostTitle(): String {
        return when (missionType) {
            MissionType.HOTEL -> "Concierge says:"
            MissionType.PHARMACY -> "Pharmacist says:"
            MissionType.AIRPORT -> "Flight Attendant says:"
        }
    }

    fun getRequestedItemName(): Pair<String, String> {
        val firstReq = packingItems.firstOrNull { it.isRequired } ?: packingItems.firstOrNull()
        return if (firstReq != null) {
            firstReq.targetName to firstReq.nativeTranslation
        } else {
            "Required Items" to "Travel Documents"
        }
    }

    fun getPronunciationTip(): String {
        return hotelDetails?.pronunciationTip?.takeIf { it.isNotBlank() }
            ?: pharmacyDetails?.pronunciationTip?.takeIf { it.isNotBlank() }
            ?: speakingChallenge.phoneticHint
    }
}

/**
 * Localized content repository for Situation-Based Missions.
 */
object MissionRepository {

    fun getMissionById(missionId: String, languageCode: String): MissionData {
        return when {
            missionId == "mission_pharmacy_03" || missionId.contains("pharmacy") -> getPharmacyMission(languageCode)
            missionId == "mission_hotel_02" || missionId.contains("hotel") -> getHotelMission(languageCode)
            else -> getAirportMission(languageCode)
        }
    }

    fun getPharmacyMission(languageCode: String): MissionData {
        val normalizedLang = languageCode.lowercase().replace("_", "-")
        val lang = normalizedLang.split("-").firstOrNull() ?: normalizedLang
        return when {
            lang.startsWith("es") || lang == "spanish" -> createSpanishPharmacyMission()
            lang.startsWith("ja") || lang == "japanese" -> createJapanesePharmacyMission()
            lang.startsWith("fr") || lang == "french" -> createFrenchPharmacyMission()
            lang.startsWith("de") || lang == "german" -> createGermanPharmacyMission()
            lang.startsWith("pt") || lang == "portuguese" -> createPortuguesePharmacyMission()
            lang.startsWith("it") || lang == "italian" -> createItalianPharmacyMission()
            lang.startsWith("hi") || lang == "hindi" -> createHindiPharmacyMission()
            else -> createSpanishPharmacyMission()
        }
    }

    fun getHotelMission(languageCode: String): MissionData {
        val normalizedLang = languageCode.lowercase().replace("_", "-")
        val lang = normalizedLang.split("-").firstOrNull() ?: normalizedLang
        return when {
            lang.startsWith("es") || lang == "spanish" -> createSpanishHotelMission()
            lang.startsWith("ja") || lang == "japanese" -> createJapaneseHotelMission()
            lang.startsWith("fr") || lang == "french" -> createFrenchHotelMission()
            lang.startsWith("de") || lang == "german" -> createGermanHotelMission()
            lang.startsWith("pt") || lang == "portuguese" -> createPortugueseHotelMission()
            lang.startsWith("it") || lang == "italian" -> createItalianHotelMission()
            lang.startsWith("hi") || lang == "hindi" -> createHindiHotelMission()
            else -> createSpanishHotelMission()
        }
    }

    fun getAirportMission(languageCode: String): MissionData {
        val config = LanguageRegistry.getByCode(languageCode)
        return when (config.code) {
            "es" -> createSpanishAirportMission()
            "ja" -> createJapaneseAirportMission()
            "fr" -> createFrenchAirportMission()
            "de" -> createGermanAirportMission()
            "pt" -> createPortugueseAirportMission()
            "it" -> createItalianAirportMission()
            "hi" -> createHindiAirportMission()
            "vi" -> createVietnameseAirportMission()
            else -> createUniversalAirportMission(config)
        }
    }

    private fun createUniversalAirportMission(config: LanguageConfig): MissionData {
        val (gateWord, audioPhrase) = when (config.code) {
            "th" -> "ประตู" to "เที่ยวบินไป${config.arrivalCity} ออกจากประตู A24"
            "zh" -> "登机口" to "前往${config.arrivalCity}的航班在A24登机口。"
            "ko" -> "탑승구" to "${config.arrivalCity}행 항공편은 A24 탑승구에서 출발합니다."
            "ru" -> "Выход" to "Рейс в ${config.arrivalCity} отправляется от выхода A24."
            "tr" -> "Kapı" to "${config.arrivalCity} uçuşu A24 kapısından kalkmaktadır."
            "nl" -> "Gate" to "De vlucht naar ${config.arrivalCity} vertrekt vanaf gate A24."
            "pl" -> "Bramka" to "Lot do ${config.arrivalCity} odlatuje z bramki A24."
            "sv" -> "Gate" to "Flyget till ${config.arrivalCity} avgår från gate A24."
            "ar" -> "البوابة" to "الرحلة إلى ${config.arrivalCity} تغادر من البوابة A24."
            "el" -> "Πύλη" to "Η πτήση για ${config.arrivalCity} αναχωρεί από την πύλη A24."
            "id" -> "Gerbang" to "Penerbangan ke ${config.arrivalCity} berangkat dari gerbang A24."
            else -> "Gate" to "The flight to ${config.arrivalCity} departs from Gate A24."
        }

        val optA24 = if (gateWord == "Gate") "Gate A24" else "$gateWord A24"
        val optB12 = if (gateWord == "Gate") "Gate B12" else "$gateWord B12"
        val optC18 = if (gateWord == "Gate") "Gate C18" else "$gateWord C18"
        val optD05 = if (gateWord == "Gate") "Gate D05" else "$gateWord D05"

        val gateOptions = listOf(
            AirportDialogueOption("d0", optA24, "Gate A24", "ticket", isCorrect = true),
            AirportDialogueOption("d1", optB12, "Gate B12", "ticket", isCorrect = false),
            AirportDialogueOption("d2", optC18, "Gate C18", "ticket", isCorrect = false),
            AirportDialogueOption("d3", optD05, "Gate D05", "ticket", isCorrect = false),
        )

        return MissionData(
            id = "mission_airport_01",
            missionNumber = "Mission 01",
            levelId = "level_1",
            languageCode = config.code,
            title = "Arrival in ${config.arrivalCity}",
            subtitle = "Your first morning in ${config.arrivalCity}.",
            goalDescription = "Find your gate, locate your seat, and order your first beverage.",
            arrivalCode = config.airportCode,
            rewardTitle = config.signatureBeverage,
            destination = config.arrivalCity,
            heroImageRes = R.drawable.sittingarea,
            heroAssetKey = "sittingarea",
            order = 1,
            published = true,
            airportDetails = AirportMissionDetails(
                gateNumber = "A24",
                sceneAudioText = audioPhrase,
                prompt = "Listen carefully. Which gate was announced for the flight?",
                gateOptions = gateOptions,
                gateStaffDialogue = "Boarding pass and passport, please.",
                culturalTip = "Gate announcements are usually made in ${config.name}."
            ),
            packingItems = listOf(
                PackingItem("1", "Passport", "Passport", R.drawable.passport, isRequired = true),
                PackingItem("2", "Headphones", "Headphones", R.drawable.headphones, isRequired = true),
                PackingItem("3", "Sunglasses", "Sunglasses", R.drawable.glasses, isRequired = true),
                PackingItem("4", "Water Bottle", "Water Bottle", R.drawable.bottles, isRequired = false),
                PackingItem("5", "Magazine", "Magazine", R.drawable.book1, isRequired = false),
            ),
            places = listOf(
                PlaceItem("p1", "Airport", "Airport"),
                PlaceItem("p2", "Station", "Railway Station"),
                PlaceItem("p3", "Bus Stop", "Bus Stop"),
                PlaceItem("p4", "Departures", "Departures"),
                PlaceItem("p5", "Baggage Claim", "Baggage Claim"),
            ),
            announcement = ListeningQuestion(
                audioText = audioPhrase,
                prompt = "Listen carefully. Which gate was announced for the flight?",
                options = listOf("$optA24 (Gate A24)", "$optB12 (Gate B12)", "$optC18 (Gate C18)", "$optD05 (Gate D05)"),
                correctAnswer = "$optA24 (Gate A24)"
            ),
            seatChallenge = SeatChallenge(
                boardingPassSeat = "18A",
                prompt = "Your boarding pass says 18A. Select your row & seat position.",
                options = listOf("Row 18 - Window A", "Row 12 - Aisle B", "Row 24 - Middle C", "Row 18 - Aisle D"),
                correctAnswer = "Row 18 - Window A",
                vocabulary = listOf(
                    "Seat" to "Seat",
                    "Row" to "Row",
                    "Window" to "Window",
                    "Aisle" to "Aisle"
                )
            ),
            speakingChallenge = SpeakingChallenge(
                phrase = config.initialSentence,
                translation = config.initialMeaning,
                phoneticHint = config.initialRomanization,
                imageRes = R.drawable.coffee
            ),
            summary = MissionSummary(
                title = "Mission Accomplished",
                subtitle = "You can now handle your first airport morning in ${config.name}.",
                wordsCount = 12,
                phrasesCount = 3,
                situationsCount = 4,
                skills = listOf(
                    "Pack your travel essentials",
                    "Understand basic airport signs",
                    "Understand an airport announcement",
                    "Find your seat",
                    "Order ${config.signatureBeverage}"
                ),
                tip = "Enjoy your journey in ${config.arrivalCity}!"
            )
        )
    }

    private fun createSpanishAirportMission() = MissionData(
        id = "mission_airport_01",
        missionNumber = "Mission 01",
        levelId = "level_1",
        languageCode = "es",
        title = "Arrival in Madrid",
        subtitle = "Your first morning in Spain.",
        goalDescription = "Find your gate, locate your seat, and order your first coffee.",
        arrivalCode = "MAD",
        rewardTitle = "Café con leche",
        destination = "Spain",
        heroImageRes = R.drawable.sittingarea,
        heroAssetKey = "sittingarea",
        order = 1,
        published = true,
        airportDetails = AirportMissionDetails(
            gateNumber = "A24",
            sceneAudioText = "El vuelo a Madrid sale de la puerta A24.",
            prompt = "Listen carefully. Which gate was announced?",
            gateOptions = listOf(
                AirportDialogueOption("d0", "Puerta A24", "Gate A24", "ticket", isCorrect = true),
                AirportDialogueOption("d1", "Puerta B12", "Gate B12", "ticket", isCorrect = false),
                AirportDialogueOption("d2", "Puerta C18", "Gate C18", "ticket", isCorrect = false),
                AirportDialogueOption("d3", "Puerta D05", "Gate D05", "ticket", isCorrect = false),
            ),
            gateStaffDialogue = "Por favor, prepare su tarjeta de embarque y pasaporte.",
            culturalTip = "In Spanish airports, gates are referred to as 'Puerta'."
        ),
        packingItems = listOf(
            PackingItem("1", "El Pasaporte", "Passport", R.drawable.passport, isRequired = true),
            PackingItem("2", "Los Auriculares", "Headphones", R.drawable.headphones, isRequired = true),
            PackingItem("3", "Las Gafas de Sol", "Sunglasses", R.drawable.glasses, isRequired = true),
            PackingItem("4", "La Botella de Agua", "Water Bottle", R.drawable.bottles, isRequired = false),
            PackingItem("5", "La Revista", "Magazine", R.drawable.book1, isRequired = false),
        ),
        places = listOf(
            PlaceItem("p1", "Aeropuerto", "Airport"),
            PlaceItem("p2", "Estación de tren", "Railway Station"),
            PlaceItem("p3", "Parada de autobús", "Bus Stop"),
            PlaceItem("p4", "Salidas", "Departures"),
            PlaceItem("p5", "Equipaje", "Baggage Claim"),
        ),
        announcement = ListeningQuestion(
            audioText = "El vuelo a Madrid sale de la puerta A24.",
            prompt = "Listen carefully. Which gate was announced for the flight?",
            options = listOf("Puerta A24 (Gate A24)", "Puerta B12 (Gate B12)", "Puerta C18 (Gate C18)", "Puerta D05 (Gate D05)"),
            correctAnswer = "Puerta A24 (Gate A24)"
        ),
        seatChallenge = SeatChallenge(
            boardingPassSeat = "18A",
            prompt = "Your boarding pass says 18A. Select your row & seat position.",
            options = listOf("Row 18 - Window A", "Row 12 - Aisle B", "Row 24 - Middle C", "Row 18 - Aisle D"),
            correctAnswer = "Row 18 - Window A",
            vocabulary = listOf(
                "Asiento" to "Seat",
                "Fila" to "Row",
                "Ventana" to "Window",
                "Pasillo" to "Aisle"
            )
        ),
        speakingChallenge = SpeakingChallenge(
            phrase = "Café con leche",
            translation = "Coffee with milk",
            phoneticHint = "Try emphasizing the \"leche\".",
            imageRes = R.drawable.coffee
        ),
        summary = MissionSummary(
            title = "Mission Accomplished",
            subtitle = "You can now handle your first airport morning in Spanish.",
            wordsCount = 12,
            phrasesCount = 3,
            situationsCount = 4,
            skills = listOf(
                "Pack your travel essentials",
                "Understand basic airport signs",
                "Understand an airport announcement",
                "Find your seat",
                "Order coffee"
            ),
            tip = "Most locals in Madrid appreciate a polite \"Hola\" before ordering."
        )
    )

    private fun createJapaneseAirportMission() = MissionData(
        id = "mission_airport_01",
        missionNumber = "Mission 01",
        levelId = "level_1",
        languageCode = "ja",
        title = "Arrival in Tokyo",
        subtitle = "Your first morning in Japan.",
        goalDescription = "Find your gate, locate your seat, and order your first coffee.",
        arrivalCode = "HND",
        rewardTitle = "Kōhī (コーヒー)",
        destination = "Japan",
        heroImageRes = R.drawable.airport_tokyo,
        heroAssetKey = "airport_tokyo",
        order = 1,
        published = true,
        airportDetails = AirportMissionDetails(
            gateNumber = "24",
            sceneAudioText = "東京行きは24番ゲートからです。",
            prompt = "Listen carefully. Which gate was announced?",
            gateOptions = listOf(
                AirportDialogueOption("d0", "24番ゲート (Nijūyon-ban gēto)", "Gate 24 (A24)", "ticket", isCorrect = true),
                AirportDialogueOption("d1", "12番ゲート (Jūni-ban gēto)", "Gate 12 (B12)", "ticket", isCorrect = false),
                AirportDialogueOption("d2", "18番ゲート (Jūhachi-ban gēto)", "Gate 18 (C18)", "ticket", isCorrect = false),
                AirportDialogueOption("d3", "5番ゲート (Go-ban gēto)", "Gate 5 (D05)", "ticket", isCorrect = false),
            ),
            gateStaffDialogue = "搭乗券とパスポートをお見せください。",
            culturalTip = "In Japanese airports, announcements often use the gate number followed by 番ゲート (ban gēto)."
        ),
        packingItems = listOf(
            PackingItem("1", "パスポート (Pasupōto)", "Passport", R.drawable.passport, isRequired = true),
            PackingItem("2", "ヘッドフォン (Heddofon)", "Headphones", R.drawable.headphones, isRequired = true),
            PackingItem("3", "サングラス (Sangurasu)", "Sunglasses", R.drawable.glasses, isRequired = true),
            PackingItem("4", "水筒 (Suitō)", "Water Bottle", R.drawable.bottles, isRequired = false),
            PackingItem("5", "雑誌 (Zasshi)", "Magazine", R.drawable.book1, isRequired = false),
        ),
        places = listOf(
            PlaceItem("p1", "空港 (Kūkō)", "Airport"),
            PlaceItem("p2", "駅 (Eki)", "Railway Station"),
            PlaceItem("p3", "バス停 (Basutei)", "Bus Stop"),
            PlaceItem("p4", "出発 (Shuppatsu)", "Departures"),
            PlaceItem("p5", "手荷物受取所 (Tenimotsu)", "Baggage Claim"),
        ),
        announcement = ListeningQuestion(
            audioText = "東京行きは24番ゲートからです。",
            prompt = "Listen carefully. Which gate was announced?",
            options = listOf("24番ゲート (Gate 24)", "12番ゲート (Gate 12)", "18番ゲート (Gate 18)", "5番ゲート (Gate 5)"),
            correctAnswer = "24番ゲート (Gate 24)"
        ),
        seatChallenge = SeatChallenge(
            boardingPassSeat = "18A",
            prompt = "Your boarding pass says 18A. Select your row & seat.",
            options = listOf("Row 18 - Window A", "Row 12 - Aisle B", "Row 24 - Middle C", "Row 18 - Aisle D"),
            correctAnswer = "Row 18 - Window A",
            vocabulary = listOf(
                "席 (Seki)" to "Seat",
                "列 (Retsui)" to "Row",
                "窓側 (Madogawa)" to "Window",
                "通路側 (Tsūrogawa)" to "Aisle"
            )
        ),
        speakingChallenge = SpeakingChallenge(
            phrase = "コーヒーをお願いします",
            translation = "Coffee please",
            phoneticHint = "Kōhī o onegaishimasu",
            imageRes = R.drawable.coffee
        ),
        summary = MissionSummary(
            title = "Mission Accomplished",
            subtitle = "You can now handle your first airport morning in Japanese.",
            wordsCount = 12,
            phrasesCount = 3,
            situationsCount = 4,
            skills = listOf(
                "Pack your travel essentials",
                "Understand basic airport signs",
                "Understand an airport announcement",
                "Find your seat",
                "Order coffee"
            ),
            tip = "Saying \"Sumimasen\" (Excuse me) gets the staff's attention politely."
        )
    )

    private fun createFrenchAirportMission() = MissionData(
        id = "mission_airport_01",
        missionNumber = "Mission 01",
        levelId = "level_1",
        languageCode = "fr",
        title = "Arrival in Paris",
        subtitle = "Your first morning in France.",
        goalDescription = "Find your gate, locate your seat, and order your first coffee.",
        arrivalCode = "CDG",
        rewardTitle = "Café au lait",
        destination = "France",
        heroImageRes = R.drawable.sittingarea,
        heroAssetKey = "sittingarea",
        order = 1,
        published = true,
        airportDetails = AirportMissionDetails(
            gateNumber = "A24",
            sceneAudioText = "Le vol pour Paris part de la porte A24.",
            prompt = "Listen carefully. Which gate was announced for the flight?",
            gateOptions = listOf(
                AirportDialogueOption("d0", "Porte A24", "Gate A24", "ticket", isCorrect = true),
                AirportDialogueOption("d1", "Porte B12", "Gate B12", "ticket", isCorrect = false),
                AirportDialogueOption("d2", "Porte C18", "Gate C18", "ticket", isCorrect = false),
                AirportDialogueOption("d3", "Porte D05", "Gate D05", "ticket", isCorrect = false),
            ),
            gateStaffDialogue = "Votre carte d'embarquement et votre passeport, s'il vous plaît.",
            culturalTip = "In French airports, gates are referred to as 'Porte'."
        ),
        packingItems = listOf(
            PackingItem("1", "Le Passeport", "Passport", R.drawable.passport, isRequired = true),
            PackingItem("2", "Le Casque", "Headphones", R.drawable.headphones, isRequired = true),
            PackingItem("3", "Les Lunettes de soleil", "Sunglasses", R.drawable.glasses, isRequired = true),
            PackingItem("4", "La Bouteille d'eau", "Water Bottle", R.drawable.bottles, isRequired = false),
            PackingItem("5", "Le Magazine", "Magazine", R.drawable.book1, isRequired = false),
        ),
        places = listOf(
            PlaceItem("p1", "Aéroport", "Airport"),
            PlaceItem("p2", "Gare", "Railway Station"),
            PlaceItem("p3", "Arrêt de bus", "Bus Stop"),
            PlaceItem("p4", "Départs", "Departures"),
            PlaceItem("p5", "Livraison des bagages", "Baggage Claim"),
        ),
        announcement = ListeningQuestion(
            audioText = "Le vol pour Paris part de la porte A24.",
            prompt = "Listen carefully. Which gate was announced for the flight?",
            options = listOf("Porte A24 (Gate A24)", "Porte B12 (Gate B12)", "Porte C18 (Gate C18)", "Porte D05 (Gate D05)"),
            correctAnswer = "Porte A24 (Gate A24)"
        ),
        seatChallenge = SeatChallenge(
            boardingPassSeat = "18A",
            prompt = "Your boarding pass says 18A. Select your row & seat position.",
            options = listOf("Row 18 - Window A", "Row 12 - Aisle B", "Row 24 - Middle C", "Row 18 - Aisle D"),
            correctAnswer = "Row 18 - Window A",
            vocabulary = listOf(
                "Siège" to "Seat",
                "Rangée" to "Row",
                "Hublot" to "Window",
                "Couloir" to "Aisle"
            )
        ),
        speakingChallenge = SpeakingChallenge(
            phrase = "Un café au lait, s'il vous plaît",
            translation = "A coffee with milk, please",
            phoneticHint = "Remember a friendly \"s'il vous plaît\".",
            imageRes = R.drawable.coffee
        ),
        summary = MissionSummary(
            title = "Mission Accomplished",
            subtitle = "You can now handle your first airport morning in French.",
            wordsCount = 12,
            phrasesCount = 3,
            situationsCount = 4,
            skills = listOf(
                "Pack your travel essentials",
                "Understand basic airport signs",
                "Understand an airport announcement",
                "Find your seat",
                "Order coffee"
            ),
            tip = "Always start with a polite \"Bonjour\" when addressing service staff."
        )
    )

    private fun createGermanAirportMission() = MissionData(
        id = "mission_airport_01",
        missionNumber = "Mission 01",
        levelId = "level_1",
        languageCode = "de",
        title = "Arrival in Berlin",
        subtitle = "Your first morning in Germany.",
        goalDescription = "Find your gate, locate your seat, and order your first coffee.",
        arrivalCode = "BER",
        rewardTitle = "Kaffee mit Milch",
        destination = "Germany",
        heroImageRes = R.drawable.sittingarea,
        heroAssetKey = "sittingarea",
        order = 1,
        published = true,
        airportDetails = AirportMissionDetails(
            gateNumber = "A24",
            sceneAudioText = "Der Flug nach Berlin startet von Flugsteig A24.",
            prompt = "Listen carefully. Which gate was announced?",
            gateOptions = listOf(
                AirportDialogueOption("d0", "Flugsteig A24", "Gate A24", "ticket", isCorrect = true),
                AirportDialogueOption("d1", "Flugsteig B12", "Gate B12", "ticket", isCorrect = false),
                AirportDialogueOption("d2", "Flugsteig C18", "Gate C18", "ticket", isCorrect = false),
                AirportDialogueOption("d3", "Flugsteig D05", "Gate D05", "ticket", isCorrect = false),
            ),
            gateStaffDialogue = "Bitte halten Sie Ihre Bordkarte und Ihren Reisepass bereit.",
            culturalTip = "In German airports, gates are called 'Flugsteig' or 'Gate'."
        ),
        packingItems = listOf(
            PackingItem("1", "Der Reisepass", "Passport", R.drawable.passport, isRequired = true),
            PackingItem("2", "Die Kopfhörer", "Headphones", R.drawable.headphones, isRequired = true),
            PackingItem("3", "Die Sonnenbrille", "Sunglasses", R.drawable.glasses, isRequired = true),
            PackingItem("4", "Die Wasserflasche", "Water Bottle", R.drawable.bottles, isRequired = false),
            PackingItem("5", "Das Magazin", "Magazine", R.drawable.book1, isRequired = false),
        ),
        places = listOf(
            PlaceItem("p1", "Flughafen", "Airport"),
            PlaceItem("p2", "Bahnhof", "Railway Station"),
            PlaceItem("p3", "Bushaltestelle", "Bus Stop"),
            PlaceItem("p4", "Abflug", "Departures"),
            PlaceItem("p5", "Gepäckausgabe", "Baggage Claim"),
        ),
        announcement = ListeningQuestion(
            audioText = "Der Flug nach Berlin startet von Flugsteig A24.",
            prompt = "Listen carefully. Which gate was announced?",
            options = listOf("Flugsteig A24 (Gate A24)", "Flugsteig B12 (Gate B12)", "Flugsteig C18 (Gate C18)", "Flugsteig D05 (Gate D05)"),
            correctAnswer = "Flugsteig A24 (Gate A24)"
        ),
        seatChallenge = SeatChallenge(
            boardingPassSeat = "18A",
            prompt = "Your boarding pass says 18A. Select your row & seat position.",
            options = listOf("Row 18 - Window A", "Row 12 - Aisle B", "Row 24 - Middle C", "Row 18 - Aisle D"),
            correctAnswer = "Row 18 - Window A",
            vocabulary = listOf(
                "Sitzplatz" to "Seat",
                "Reihe" to "Row",
                "Fensterplatz" to "Window",
                "Gangplatz" to "Aisle"
            )
        ),
        speakingChallenge = SpeakingChallenge(
            phrase = "Kaffee mit Milch, bitte",
            translation = "Coffee with milk, please",
            phoneticHint = "Emphasize \"bitte\" at the end.",
            imageRes = R.drawable.coffee
        ),
        summary = MissionSummary(
            title = "Mission Accomplished",
            subtitle = "You can now handle your first airport morning in German.",
            wordsCount = 12,
            phrasesCount = 3,
            situationsCount = 4,
            skills = listOf(
                "Pack your travel essentials",
                "Understand basic airport signs",
                "Understand an airport announcement",
                "Find your seat",
                "Order coffee"
            ),
            tip = "Saying \"Guten Tag\" is customary when entering any café or store."
        )
    )

    private fun createPortugueseAirportMission() = MissionData(
        id = "mission_airport_01",
        missionNumber = "Mission 01",
        levelId = "level_1",
        languageCode = "pt",
        title = "Arrival in Lisbon",
        subtitle = "Your first morning in Portugal.",
        goalDescription = "Find your gate, locate your seat, and order your first coffee.",
        arrivalCode = "LIS",
        rewardTitle = "Café com leite",
        destination = "Portugal",
        heroImageRes = R.drawable.sittingarea,
        heroAssetKey = "sittingarea",
        order = 1,
        published = true,
        airportDetails = AirportMissionDetails(
            gateNumber = "A24",
            sceneAudioText = "O voo para Lisboa parte do portão A24.",
            prompt = "Listen carefully. Which gate was announced for the flight?",
            gateOptions = listOf(
                AirportDialogueOption("d0", "Portão A24", "Gate A24", "ticket", isCorrect = true),
                AirportDialogueOption("d1", "Portão B12", "Gate B12", "ticket", isCorrect = false),
                AirportDialogueOption("d2", "Portão C18", "Gate C18", "ticket", isCorrect = false),
                AirportDialogueOption("d3", "Portão D05", "Gate D05", "ticket", isCorrect = false),
            ),
            gateStaffDialogue = "Por favor, prepare o seu cartão de embarque e passaporte.",
            culturalTip = "In Portuguese airports, gates are designated as 'Portão'."
        ),
        packingItems = listOf(
            PackingItem("1", "O Passaporte", "Passport", R.drawable.passport, isRequired = true),
            PackingItem("2", "Os Fones de ouvido", "Headphones", R.drawable.headphones, isRequired = true),
            PackingItem("3", "Os Óculos de sol", "Sunglasses", R.drawable.glasses, isRequired = true),
            PackingItem("4", "A Garrafa de água", "Water Bottle", R.drawable.bottles, isRequired = false),
            PackingItem("5", "A Revista", "Magazine", R.drawable.book1, isRequired = false),
        ),
        places = listOf(
            PlaceItem("p1", "Aeroporto", "Airport"),
            PlaceItem("p2", "Estação de trem", "Railway Station"),
            PlaceItem("p3", "Ponto de ônibus", "Bus Stop"),
            PlaceItem("p4", "Partidas", "Departures"),
            PlaceItem("p5", "Bagagens", "Baggage Claim"),
        ),
        announcement = ListeningQuestion(
            audioText = "O voo para Lisboa parte do portão A24.",
            prompt = "Listen carefully. Which gate was announced for the flight?",
            options = listOf("Portão A24 (Gate A24)", "Portão B12 (Gate B12)", "Portão C18 (Gate C18)", "Portão D05 (Gate D05)"),
            correctAnswer = "Portão A24 (Gate A24)"
        ),
        seatChallenge = SeatChallenge(
            boardingPassSeat = "18A",
            prompt = "Your boarding pass says 18A. Select your row & seat position.",
            options = listOf("Row 18 - Window A", "Row 12 - Aisle B", "Row 24 - Middle C", "Row 18 - Aisle D"),
            correctAnswer = "Row 18 - Window A",
            vocabulary = listOf(
                "Assento" to "Seat",
                "Fileira" to "Row",
                "Janela" to "Window",
                "Corredor" to "Aisle"
            )
        ),
        speakingChallenge = SpeakingChallenge(
            phrase = "Café com leite, por favor",
            translation = "Coffee with milk, please",
            phoneticHint = "Say \"por favor\" warmly.",
            imageRes = R.drawable.coffee
        ),
        summary = MissionSummary(
            title = "Mission Accomplished",
            subtitle = "You can now handle your first airport morning in Portuguese.",
            wordsCount = 12,
            phrasesCount = 3,
            situationsCount = 4,
            skills = listOf(
                "Pack your travel essentials",
                "Understand basic airport signs",
                "Understand an airport announcement",
                "Find your seat",
                "Order coffee"
            ),
            tip = "Saying \"Bom dia\" in the morning is always appreciated!"
        )
    )

    private fun createItalianAirportMission() = MissionData(
        id = "mission_airport_01",
        missionNumber = "Mission 01",
        levelId = "level_1",
        languageCode = "it",
        title = "Arrival in Rome",
        subtitle = "Your first morning in Italy.",
        goalDescription = "Find your gate, locate your seat, and order your first coffee.",
        arrivalCode = "FCO",
        rewardTitle = "Cappuccino",
        destination = "Italy",
        heroImageRes = R.drawable.sittingarea,
        heroAssetKey = "sittingarea",
        order = 1,
        published = true,
        airportDetails = AirportMissionDetails(
            gateNumber = "A24",
            sceneAudioText = "Il volo per Roma parte dall'uscita A24.",
            prompt = "Listen carefully. Which gate was announced?",
            gateOptions = listOf(
                AirportDialogueOption("d0", "Uscita A24", "Gate A24", "ticket", isCorrect = true),
                AirportDialogueOption("d1", "Uscita B12", "Gate B12", "ticket", isCorrect = false),
                AirportDialogueOption("d2", "Uscita C18", "Gate C18", "ticket", isCorrect = false),
                AirportDialogueOption("d3", "Uscita D05", "Gate D05", "ticket", isCorrect = false),
            ),
            gateStaffDialogue = "Prego, carta d'imbarco e passaporto.",
            culturalTip = "In Italian airports, gates are referred to as 'Uscita' or 'Gate'."
        ),
        packingItems = listOf(
            PackingItem("1", "Il Passaporto", "Passport", R.drawable.passport, isRequired = true),
            PackingItem("2", "Le Cuffie", "Headphones", R.drawable.headphones, isRequired = true),
            PackingItem("3", "Gli Occhiali da sole", "Sunglasses", R.drawable.glasses, isRequired = true),
            PackingItem("4", "La Bottiglia d'acqua", "Water Bottle", R.drawable.bottles, isRequired = false),
            PackingItem("5", "La Rivista", "Magazine", R.drawable.book1, isRequired = false),
        ),
        places = listOf(
            PlaceItem("p1", "Aeroporto", "Airport"),
            PlaceItem("p2", "Stazione ferroviaria", "Railway Station"),
            PlaceItem("p3", "Fermata dell'autobus", "Bus Stop"),
            PlaceItem("p4", "Partenze", "Departures"),
            PlaceItem("p5", "Ritiro bagagli", "Baggage Claim"),
        ),
        announcement = ListeningQuestion(
            audioText = "Il volo per Roma parte dall'uscita A24.",
            prompt = "Listen carefully. Which gate was announced?",
            options = listOf("Uscita A24 (Gate A24)", "Uscita B12 (Gate B12)", "Uscita C18 (Gate C18)", "Uscita D05 (Gate D05)"),
            correctAnswer = "Uscita A24 (Gate A24)"
        ),
        seatChallenge = SeatChallenge(
            boardingPassSeat = "18A",
            prompt = "Your boarding pass says 18A. Select your row & seat position.",
            options = listOf("Row 18 - Window A", "Row 12 - Aisle B", "Row 24 - Middle C", "Row 18 - Aisle D"),
            correctAnswer = "Row 18 - Window A",
            vocabulary = listOf(
                "Posto" to "Seat",
                "Fila" to "Row",
                "Finestrino" to "Window",
                "Corridoio" to "Aisle"
            )
        ),
        speakingChallenge = SpeakingChallenge(
            phrase = "Un caffè per favore",
            translation = "A coffee please",
            phoneticHint = "Say \"per favore\" politely.",
            imageRes = R.drawable.coffee
        ),
        summary = MissionSummary(
            title = "Mission Accomplished",
            subtitle = "You can now handle your first airport morning in Italian.",
            wordsCount = 12,
            phrasesCount = 3,
            situationsCount = 4,
            skills = listOf(
                "Pack your travel essentials",
                "Understand basic airport signs",
                "Understand an airport announcement",
                "Find your seat",
                "Order coffee"
            ),
            tip = "In Italy, coffee is usually enjoyed standing at the bar!"
        )
    )

    private fun createHindiAirportMission() = MissionData(
        id = "mission_airport_01",
        missionNumber = "Mission 01",
        levelId = "level_1",
        languageCode = "hi",
        title = "Arrival in New Delhi",
        subtitle = "Your first morning in India.",
        goalDescription = "Find your gate, locate your seat, and order your first chai or coffee.",
        arrivalCode = "DEL",
        rewardTitle = "Masala Chai (मसाला चाय)",
        destination = "India",
        heroImageRes = R.drawable.sittingarea,
        heroAssetKey = "sittingarea",
        order = 1,
        published = true,
        airportDetails = AirportMissionDetails(
            gateNumber = "A24",
            sceneAudioText = "दिल्ली जाने वाली उड़ान गेट A24 से प्रस्थान करेगी।",
            prompt = "Listen carefully. Which gate was announced for the flight?",
            gateOptions = listOf(
                AirportDialogueOption("d0", "गेट A24 (Gate A24)", "Gate A24", "ticket", isCorrect = true),
                AirportDialogueOption("d1", "गेट B12 (Gate B12)", "Gate B12", "ticket", isCorrect = false),
                AirportDialogueOption("d2", "गेट C18 (Gate C18)", "Gate C18", "ticket", isCorrect = false),
                AirportDialogueOption("d3", "गेट D05 (Gate D05)", "Gate D05", "ticket", isCorrect = false),
            ),
            gateStaffDialogue = "कृपया अपना बोर्डिंग पास और पासपोर्ट दिखाएं।",
            culturalTip = "In Indian airports, announcements are made in Hindi and English."
        ),
        packingItems = listOf(
            PackingItem("1", "पासपोर्ट (Passport)", "Passport", R.drawable.passport, isRequired = true),
            PackingItem("2", "हेडफोन (Headphones)", "Headphones", R.drawable.headphones, isRequired = true),
            PackingItem("3", "धूप का चश्मा (Sunglasses)", "Sunglasses", R.drawable.glasses, isRequired = true),
            PackingItem("4", "पानी की बोतल (Water Bottle)", "Water Bottle", R.drawable.bottles, isRequired = false),
            PackingItem("5", "पत्रिका (Magazine)", "Magazine", R.drawable.book1, isRequired = false),
        ),
        places = listOf(
            PlaceItem("p1", "हवाई अड्डा (Airport)", "Airport"),
            PlaceItem("p2", "रेलवे स्टेशन (Railway Station)", "Railway Station"),
            PlaceItem("p3", "बस स्टॉप (Bus Stop)", "Bus Stop"),
            PlaceItem("p4", "प्रस्थान (Departures)", "Departures"),
            PlaceItem("p5", "सामान (Baggage Claim)", "Baggage Claim"),
        ),
        announcement = ListeningQuestion(
            audioText = "दिल्ली जाने वाली उड़ान गेट A24 से प्रस्थान करेगी।",
            prompt = "Listen carefully. Which gate was announced for the flight?",
            options = listOf("गेट A24 (Gate A24)", "गेट B12 (Gate B12)", "गेट C18 (Gate C18)", "गेट D05 (Gate D05)"),
            correctAnswer = "गेट A24 (Gate A24)"
        ),
        seatChallenge = SeatChallenge(
            boardingPassSeat = "18A",
            prompt = "Your boarding pass says 18A. Select your row & seat position.",
            options = listOf("Row 18 - Window A", "Row 12 - Aisle B", "Row 24 - Middle C", "Row 18 - Aisle D"),
            correctAnswer = "Row 18 - Window A",
            vocabulary = listOf(
                "सीट (Seat)" to "Seat",
                "पंक्ति (Row)" to "Row",
                "खिड़की (Window)" to "Window",
                "गलियारा (Aisle)" to "Aisle"
            )
        ),
        speakingChallenge = SpeakingChallenge(
            phrase = "एक चाय दीजिए",
            translation = "One tea please",
            phoneticHint = "Ek chai dijie",
            imageRes = R.drawable.coffee
        ),
        summary = MissionSummary(
            title = "Mission Accomplished",
            subtitle = "You can now handle your first airport morning in Hindi.",
            wordsCount = 12,
            phrasesCount = 3,
            situationsCount = 4,
            skills = listOf(
                "Pack your travel essentials",
                "Understand basic airport signs",
                "Understand an airport announcement",
                "Find your seat",
                "Order tea/coffee"
            ),
            tip = "Saying \"Namaste\" with folded hands is a warm greeting in India."
        )
    )

    private fun createVietnameseAirportMission() = MissionData(
        id = "mission_airport_01",
        missionNumber = "Mission 01",
        levelId = "level_1",
        languageCode = "vi",
        title = "Arrival in Hanoi",
        subtitle = "Your first morning in Vietnam.",
        goalDescription = "Find your gate, locate your seat, and order your first beverage.",
        arrivalCode = "HAN",
        rewardTitle = "Cà phê sữa đá (Iced Milk Coffee)",
        destination = "Vietnam",
        heroImageRes = R.drawable.sittingarea,
        heroAssetKey = "sittingarea",
        order = 1,
        published = true,
        airportDetails = AirportMissionDetails(
            gateNumber = "A24",
            sceneAudioText = "Chuyến bay đến Hà Nội khởi hành từ Cổng A24.",
            prompt = "Listen carefully. Which gate was announced for the flight?",
            gateOptions = listOf(
                AirportDialogueOption("d0", "Cổng A24", "Gate A24", "ticket", isCorrect = true),
                AirportDialogueOption("d1", "Cổng B12", "Gate B12", "ticket", isCorrect = false),
                AirportDialogueOption("d2", "Cổng C18", "Gate C18", "ticket", isCorrect = false),
                AirportDialogueOption("d3", "Cổng D05", "Gate D05", "ticket", isCorrect = false),
            ),
            gateStaffDialogue = "Xin vui lòng xuất trình thẻ lên máy bay và hộ chiếu.",
            culturalTip = "In Vietnamese airports, departure gates are known as 'Cổng'."
        ),
        packingItems = listOf(
            PackingItem("1", "Hộ chiếu (Hộ chiếu)", "Passport", R.drawable.passport, isRequired = true),
            PackingItem("2", "Tai nghe (Tai nghe)", "Headphones", R.drawable.headphones, isRequired = true),
            PackingItem("3", "Kính râm (Kính râm)", "Sunglasses", R.drawable.glasses, isRequired = true),
            PackingItem("4", "Bình nước (Bình nước)", "Water Bottle", R.drawable.bottles, isRequired = false),
            PackingItem("5", "Tạp chí (Tạp chí)", "Magazine", R.drawable.book1, isRequired = false),
        ),
        places = listOf(
            PlaceItem("p1", "Sân bay (Sân bay)", "Airport"),
            PlaceItem("p2", "Nhà ga (Nhà ga)", "Railway Station"),
            PlaceItem("p3", "Trạm xe buýt (Trạm xe buýt)", "Bus Stop"),
            PlaceItem("p4", "Cửa khởi hành (Cửa khởi hành)", "Departures"),
            PlaceItem("p5", "Nơi nhận hành lý (Nơi nhận hành lý)", "Baggage Claim"),
        ),
        announcement = ListeningQuestion(
            audioText = "Chuyến bay đến Hà Nội khởi hành từ Cổng A24.",
            prompt = "Listen carefully. Which gate was announced for the flight?",
            options = listOf("Cổng A24 (Gate A24)", "Cổng B12 (Gate B12)", "Cổng C18 (Gate C18)", "Cổng D05 (Gate D05)"),
            correctAnswer = "Cổng A24 (Gate A24)"
        ),
        seatChallenge = SeatChallenge(
            boardingPassSeat = "18A",
            prompt = "Your boarding pass says 18A. Select your row & seat position.",
            options = listOf("Row 18 - Window A", "Row 12 - Aisle B", "Row 24 - Middle C", "Row 18 - Aisle D"),
            correctAnswer = "Row 18 - Window A",
            vocabulary = listOf(
                "Chỗ ngồi (Ghế)" to "Seat",
                "Hàng ghế" to "Row",
                "Cạnh cửa sổ" to "Window",
                "Lối đi" to "Aisle"
            )
        ),
        speakingChallenge = SpeakingChallenge(
            phrase = "Cho tôi một ly cà phê sữa đá",
            translation = "Please give me an iced milk coffee",
            phoneticHint = "Cho toi mot ly ca phe sua da",
            imageRes = R.drawable.coffee
        ),
        summary = MissionSummary(
            title = "Mission Accomplished",
            subtitle = "You can now handle your first airport morning in Vietnamese.",
            wordsCount = 12,
            phrasesCount = 3,
            situationsCount = 4,
            skills = listOf(
                "Pack your travel essentials",
                "Understand basic airport signs",
                "Understand an airport announcement",
                "Find your seat",
                "Order Cà phê sữa đá"
            ),
            tip = "A warm \"Xin chào\" is the friendliest way to greet locals in Vietnam!"
        )
    )

    private fun createSpanishHotelMission() = MissionData(
        id = "mission_hotel_02",
        missionNumber = "Mission 2",
        levelId = "level_2",
        languageCode = "es",
        title = "Hotel Check-In",
        subtitle = "Le Petit Marais",
        goalDescription = "Approach the front desk, check in with your reservation, verify documents, and request your room key.",
        arrivalCode = "HTL",
        rewardTitle = "Habitación 204",
        destination = "Hotel Le Petit Marais",
        heroImageRes = R.drawable.hotel,
        heroAssetKey = "hotel",
        order = 2,
        missionType = MissionType.HOTEL,
        hotelDetails = HotelMissionDetails(
            hotelName = "Le Petit Marais",
            roomNumber = "204",
            sceneAudioText = "Buenos días, bienvenido al hotel Le Petit Marais. ¿Tiene una reserva?",
            greetingOptions = listOf(
                HotelGreetingOption("g1", "Tengo una reserva", "I have a reservation", "key"),
                HotelGreetingOption("g2", "A nombre de...", "Under the name of...", "id"),
                HotelGreetingOption("g3", "¿Cuál es la clave del Wi-Fi?", "What is the Wi-Fi password?", "wifi")
            ),
            culturalTip = "In European hotels, it is customary to greet the receptionist with \"Buenos días\" or \"Buenas tardes\" before stating your reservation name.",
            conciergeDialogue = "Por favor, sus documentos de registro y pasaporte.",
            pronunciationTip = "Try emphasizing 'llave' (ya-veh)."
        ),
        places = listOf(
            PlaceItem("hp1", "La Llave", "Room Key", R.drawable.keys, "keys"),
            PlaceItem("hp2", "La Habitación", "Room", R.drawable.hotel, "hotel"),
            PlaceItem("hp3", "La Reserva", "Reservation", R.drawable.passport, "passport"),
            PlaceItem("hp4", "El Desayuno", "Breakfast", R.drawable.coffee, "coffee"),
            PlaceItem("hp5", "La Recepción", "Front Desk", R.drawable.hotel, "hotel")
        ),
        packingItems = listOf(
            PackingItem("h1", "El Pasaporte", "Passport", R.drawable.passport, assetKey = "passport", isRequired = true),
            PackingItem("h2", "La Llave", "Room Key", R.drawable.keys, assetKey = "keys", isRequired = true),
            PackingItem("h3", "El Equipaje", "Luggage", R.drawable.bags, assetKey = "bags", isRequired = false),
            PackingItem("h4", "La Botella", "Water Bottle", R.drawable.bottles, assetKey = "bottles", isRequired = false)
        ),
        speakingChallenge = SpeakingChallenge(
            phrase = "La llave, por favor",
            translation = "The key, please",
            phoneticHint = "lah YAH-beh, por fah-VOR",
            imageRes = R.drawable.keys,
            assetKey = "keys"
        ),
        summary = MissionSummary(
            title = "Check-in Complete",
            subtitle = "You successfully checked into your hotel in Spanish!",
            wordsCount = 14,
            phrasesCount = 4,
            situationsCount = 3,
            skills = listOf(
                "Greet the receptionist politely",
                "Confirm your hotel reservation",
                "Present your travel verification items",
                "Request your room key in Spanish"
            ),
            tip = "Remember to say \"Muchas gracias\" when receiving your room key at reception."
        )
    )

    private fun createJapaneseHotelMission() = MissionData(
        id = "mission_hotel_02",
        missionNumber = "Mission 2",
        levelId = "level_2",
        languageCode = "ja",
        title = "Hotel Check-In",
        subtitle = "Ryokan Sakura (旅館さくら)",
        goalDescription = "Approach the front desk, check in with your reservation, verify documents, and request your room key.",
        arrivalCode = "TYO",
        rewardTitle = "204号室 (Heya 204)",
        destination = "Ryokan Sakura",
        heroImageRes = R.drawable.hotel,
        heroAssetKey = "hotel",
        order = 2,
        missionType = MissionType.HOTEL,
        hotelDetails = HotelMissionDetails(
            hotelName = "Ryokan Sakura",
            roomNumber = "204",
            sceneAudioText = "いらっしゃいませ。ご予約のお名前をお願いします。",
            greetingOptions = listOf(
                HotelGreetingOption("g1", "予約があります (Yoyaku ga arimasu)", "I have a reservation", "key"),
                HotelGreetingOption("g2", "〜の名前です (Name no namae desu)", "Under the name of...", "id"),
                HotelGreetingOption("g3", "Wi-Fiのパスワードは何ですか？ (Wi-Fi no pasuwādo wa nan desu ka?)", "What is the Wi-Fi password?", "wifi")
            ),
            culturalTip = "In Japan, hand over your passport and payment with both hands as a sign of respect.",
            conciergeDialogue = "チェックインのお手続きをいたします。パスポートをお願いします。",
            pronunciationTip = "Pronounce 'Kagi' with a soft 'g': kah-gee."
        ),
        places = listOf(
            PlaceItem("hp1", "鍵 (Kagi)", "Room Key", R.drawable.keys, "keys"),
            PlaceItem("hp2", "部屋 (Heya)", "Room", R.drawable.hotel, "hotel"),
            PlaceItem("hp3", "予約 (Yoyaku)", "Reservation", R.drawable.passport, "passport"),
            PlaceItem("hp4", "朝食 (Chōshoku)", "Breakfast", R.drawable.coffee, "coffee"),
            PlaceItem("hp5", "フロント (Furonto)", "Front Desk", R.drawable.hotel, "hotel")
        ),
        packingItems = listOf(
            PackingItem("h1", "パスポート (Pasupōto)", "Passport", R.drawable.passport, assetKey = "passport", isRequired = true),
            PackingItem("h2", "鍵 (Kagi)", "Room Key", R.drawable.keys, assetKey = "keys", isRequired = true),
            PackingItem("h3", "荷物 (Nimotsu)", "Luggage", R.drawable.bags, assetKey = "bags", isRequired = false),
            PackingItem("h4", "水筒 (Suitō)", "Water Bottle", R.drawable.bottles, assetKey = "bottles", isRequired = false)
        ),
        speakingChallenge = SpeakingChallenge(
            phrase = "鍵をお願いします (Kagi o onegaishimasu)",
            translation = "The key, please",
            phoneticHint = "kah-gee oh oh-neh-gah-ee-she-mah-soo",
            imageRes = R.drawable.keys,
            assetKey = "keys"
        ),
        summary = MissionSummary(
            title = "Check-in Complete",
            subtitle = "You successfully checked into your stay in Japanese!",
            wordsCount = 14,
            phrasesCount = 4,
            situationsCount = 3,
            skills = listOf(
                "Greet the front desk politely",
                "Confirm your Japanese stay reservation",
                "Hand over passport and verification items",
                "Request your room key politely"
            ),
            tip = "Say \"Arigatō gozaimasu\" with a slight bow when given your room key."
        )
    )

    private fun createFrenchHotelMission() = MissionData(
        id = "mission_hotel_02",
        missionNumber = "Mission 2",
        levelId = "level_2",
        languageCode = "fr",
        title = "Hotel Check-In",
        subtitle = "Hôtel Le Marais",
        goalDescription = "Approach the front desk, check in with your reservation, verify documents, and request your room key.",
        arrivalCode = "PAR",
        rewardTitle = "Chambre 204",
        destination = "Hôtel Le Marais",
        heroImageRes = R.drawable.hotel,
        heroAssetKey = "hotel",
        order = 2,
        missionType = MissionType.HOTEL,
        hotelDetails = HotelMissionDetails(
            hotelName = "Hôtel Le Marais",
            roomNumber = "204",
            sceneAudioText = "Bonjour, bienvenue à l'Hôtel Le Marais. Vous avez une réservation ?",
            greetingOptions = listOf(
                HotelGreetingOption("g1", "J'ai une réservation", "I have a reservation", "key"),
                HotelGreetingOption("g2", "Au nom de...", "Under the name of...", "id"),
                HotelGreetingOption("g3", "Quel est le mot de passe Wi-Fi ?", "What is the Wi-Fi password?", "wifi")
            ),
            culturalTip = "Always start any interaction in France with a polite \"Bonjour\" before stating your purpose.",
            conciergeDialogue = "S'il vous plaît, vos papiers d'identité et votre passeport.",
            pronunciationTip = "Emphasize 'clé': klay."
        ),
        packingItems = listOf(
            PackingItem("h1", "Le Passeport", "Passport", R.drawable.passport, assetKey = "passport", isRequired = true),
            PackingItem("h2", "La Clé", "Room Key", R.drawable.keys, assetKey = "keys", isRequired = true),
            PackingItem("h3", "Les Bagages", "Luggage", R.drawable.bags, assetKey = "bags", isRequired = false),
            PackingItem("h4", "La Bouteille", "Water Bottle", R.drawable.bottles, assetKey = "bottles", isRequired = false)
        ),
        speakingChallenge = SpeakingChallenge(
            phrase = "La clé, s'il vous plaît",
            translation = "The key, please",
            phoneticHint = "lah klay, seel voo play",
            imageRes = R.drawable.keys,
            assetKey = "keys"
        ),
        summary = MissionSummary(
            title = "Check-in Complete",
            subtitle = "You successfully checked into your hotel in French!",
            wordsCount = 14,
            phrasesCount = 4,
            situationsCount = 3,
            skills = listOf(
                "Greet the concierge with Bonjour",
                "Confirm your booking",
                "Present verification documents",
                "Ask for the room key"
            ),
            tip = "Always conclude with \"Merci beaucoup, bonne journée!\""
        )
    )

    private fun createGermanHotelMission() = MissionData(
        id = "mission_hotel_02",
        missionNumber = "Mission 2",
        levelId = "level_2",
        languageCode = "de",
        title = "Hotel Check-In",
        subtitle = "Hotel Berlin Mitte",
        goalDescription = "Approach the front desk, check in with your reservation, verify documents, and request your room key.",
        arrivalCode = "BER",
        rewardTitle = "Zimmer 204",
        destination = "Hotel Berlin Mitte",
        heroImageRes = R.drawable.hotel,
        heroAssetKey = "hotel",
        order = 2,
        missionType = MissionType.HOTEL,
        hotelDetails = HotelMissionDetails(
            hotelName = "Hotel Berlin Mitte",
            roomNumber = "204",
            sceneAudioText = "Guten Tag, herzlich willkommen. Haben Sie eine Reservierung?",
            greetingOptions = listOf(
                HotelGreetingOption("g1", "Ich habe eine Reservierung", "I have a reservation", "key"),
                HotelGreetingOption("g2", "Auf den Namen...", "Under the name of...", "id"),
                HotelGreetingOption("g3", "Wie ist das WLAN-Passwort?", "What is the Wi-Fi password?", "wifi")
            ),
            culturalTip = "A firm handshake and greeting with \"Guten Tag\" is common practice in German-speaking countries.",
            conciergeDialogue = "Bitte zeigen Sie mir Ihren Reisepass zur Registrierung.",
            pronunciationTip = "Pronounce 'Schlüssel': shloo-sel."
        ),
        packingItems = listOf(
            PackingItem("h1", "Der Reisepass", "Passport", R.drawable.passport, assetKey = "passport", isRequired = true),
            PackingItem("h2", "Der Schlüssel", "Room Key", R.drawable.keys, assetKey = "keys", isRequired = true),
            PackingItem("h3", "Das Gepäck", "Luggage", R.drawable.bags, assetKey = "bags", isRequired = false),
            PackingItem("h4", "Die Wasserflasche", "Water Bottle", R.drawable.bottles, assetKey = "bottles", isRequired = false)
        ),
        speakingChallenge = SpeakingChallenge(
            phrase = "Den Schlüssel, bitte",
            translation = "The key, please",
            phoneticHint = "dayn SHLOO-sel, BIH-tuh",
            imageRes = R.drawable.keys,
            assetKey = "keys"
        ),
        summary = MissionSummary(
            title = "Check-in Complete",
            subtitle = "You successfully checked into your hotel in German!",
            wordsCount = 14,
            phrasesCount = 4,
            situationsCount = 3,
            skills = listOf(
                "Greet front desk in German",
                "State your booking details",
                "Provide passport and registration items",
                "Request room key"
            ),
            tip = "Say \"Vielen Dank\" to thank the receptionist."
        )
    )

    private fun createPortugueseHotelMission() = MissionData(
        id = "mission_hotel_02",
        missionNumber = "Mission 2",
        levelId = "level_2",
        languageCode = "pt",
        title = "Hotel Check-In",
        subtitle = "Hotel Rossio",
        goalDescription = "Approach the front desk, check in with your reservation, verify documents, and request your room key.",
        arrivalCode = "LIS",
        rewardTitle = "Quarto 204",
        destination = "Hotel Rossio Lisboa",
        heroImageRes = R.drawable.hotel,
        heroAssetKey = "hotel",
        order = 2,
        missionType = MissionType.HOTEL,
        hotelDetails = HotelMissionDetails(
            hotelName = "Hotel Rossio",
            roomNumber = "204",
            sceneAudioText = "Olá, bem-vindo ao Hotel Rossio. Tem uma reserva?",
            greetingOptions = listOf(
                HotelGreetingOption("g1", "Eu tenho uma reserva", "I have a reservation", "key"),
                HotelGreetingOption("g2", "Em nome de...", "Under the name of...", "id"),
                HotelGreetingOption("g3", "Qual é a senha do Wi-Fi?", "What is the Wi-Fi password?", "wifi")
            ),
            culturalTip = "In Portugal, a polite \"Bom dia\" or \"Boa tarde\" is warmly received by hotel staff.",
            conciergeDialogue = "Por favor, o seu documento de identificação e passaporte.",
            pronunciationTip = "Emphasize 'chave': shah-veh."
        ),
        packingItems = listOf(
            PackingItem("h1", "O Passaporte", "Passport", R.drawable.passport, assetKey = "passport", isRequired = true),
            PackingItem("h2", "A Chave", "Room Key", R.drawable.keys, assetKey = "keys", isRequired = true),
            PackingItem("h3", "A Bagagem", "Luggage", R.drawable.bags, assetKey = "bags", isRequired = false),
            PackingItem("h4", "A Garrafa", "Water Bottle", R.drawable.bottles, assetKey = "bottles", isRequired = false)
        ),
        speakingChallenge = SpeakingChallenge(
            phrase = "A chave, por favor",
            translation = "The key, please",
            phoneticHint = "ah SHAH-veh, poor fah-VOR",
            imageRes = R.drawable.keys,
            assetKey = "keys"
        ),
        summary = MissionSummary(
            title = "Check-in Complete",
            subtitle = "You successfully checked into your hotel in Portuguese!",
            wordsCount = 14,
            phrasesCount = 4,
            situationsCount = 3,
            skills = listOf(
                "Greet front desk in Portuguese",
                "Confirm hotel reservation",
                "Verify travel documentation",
                "Ask for room key"
            ),
            tip = "Say \"Obrigado\" (or \"Obrigada\") upon receiving your key."
        )
    )

    private fun createItalianHotelMission() = MissionData(
        id = "mission_hotel_02",
        missionNumber = "Mission 2",
        levelId = "level_2",
        languageCode = "it",
        title = "Hotel Check-In",
        subtitle = "Albergo Roma",
        goalDescription = "Approach the front desk, check in with your reservation, verify documents, and request your room key.",
        arrivalCode = "ROM",
        rewardTitle = "Camera 204",
        destination = "Albergo Roma",
        heroImageRes = R.drawable.hotel,
        heroAssetKey = "hotel",
        order = 2,
        missionType = MissionType.HOTEL,
        hotelDetails = HotelMissionDetails(
            hotelName = "Albergo Roma",
            roomNumber = "204",
            sceneAudioText = "Buongiorno, benvenuto all'Albergo Roma. Ha una prenotazione?",
            greetingOptions = listOf(
                HotelGreetingOption("g1", "Ho una prenotazione", "I have a reservation", "key"),
                HotelGreetingOption("g2", "A nome di...", "Under the name of...", "id"),
                HotelGreetingOption("g3", "Qual è la password del Wi-Fi?", "What is the Wi-Fi password?", "wifi")
            ),
            culturalTip = "In Italy, tourist tax ('tassa di soggiorno') is often paid in person at check-in.",
            conciergeDialogue = "Per favore, i suoi documenti e il passaporto.",
            pronunciationTip = "Emphasize 'chiave': kee-ah-veh."
        ),
        packingItems = listOf(
            PackingItem("h1", "Il Passaporto", "Passport", R.drawable.passport, assetKey = "passport", isRequired = true),
            PackingItem("h2", "La Chiave", "Room Key", R.drawable.keys, assetKey = "keys", isRequired = true),
            PackingItem("h3", "Il Bagaglio", "Luggage", R.drawable.bags, assetKey = "bags", isRequired = false),
            PackingItem("h4", "La Bottiglia", "Water Bottle", R.drawable.bottles, assetKey = "bottles", isRequired = false)
        ),
        speakingChallenge = SpeakingChallenge(
            phrase = "La chiave, per favore",
            translation = "The key, please",
            phoneticHint = "lah kee-AH-veh, pehr fah-VOH-reh",
            imageRes = R.drawable.keys,
            assetKey = "keys"
        ),
        summary = MissionSummary(
            title = "Check-in Complete",
            subtitle = "You successfully checked into your hotel in Italian!",
            wordsCount = 14,
            phrasesCount = 4,
            situationsCount = 3,
            skills = listOf(
                "Greet front desk with Buongiorno",
                "Confirm Italian stay booking",
                "Hand over passport and items",
                "Request room key"
            ),
            tip = "Say \"Molte grazie\" to show appreciation to your host."
        )
    )

    private fun createHindiHotelMission() = MissionData(
        id = "mission_hotel_02",
        missionNumber = "Mission 2",
        levelId = "level_2",
        languageCode = "hi",
        title = "Hotel Check-In",
        subtitle = "हवेली पैलेस (Haveli Palace)",
        goalDescription = "Approach the front desk, check in with your reservation, verify documents, and request your room key.",
        arrivalCode = "DEL",
        rewardTitle = "कमरा 204 (Kamra 204)",
        destination = "Haveli Palace Hotel",
        heroImageRes = R.drawable.hotel,
        heroAssetKey = "hotel",
        order = 2,
        missionType = MissionType.HOTEL,
        hotelDetails = HotelMissionDetails(
            hotelName = "Haveli Palace",
            roomNumber = "204",
            sceneAudioText = "नमस्ते, होटल में आपका स्वागत है। क्या आपकी बुकिंग है?",
            greetingOptions = listOf(
                HotelGreetingOption("g1", "मेरी बुकिंग है (Meri booking hai)", "I have a reservation", "key"),
                HotelGreetingOption("g2", "इस नाम से है... (Is naam se hai...)", "Under the name of...", "id"),
                HotelGreetingOption("g3", "वाई-फाई पासवर्ड क्या है? (Wi-Fi password kya hai?)", "What is the Wi-Fi password?", "wifi")
            ),
            culturalTip = "In India, guests are treated as honored divine visitors ('Atithi Devo Bhava').",
            conciergeDialogue = "कृपया अपना पहचान पत्र और पासपोर्ट दिखाइए।",
            pronunciationTip = "Emphasize 'Chaabi' (chaa-bee)."
        ),
        packingItems = listOf(
            PackingItem("h1", "पासपोर्ट (Passport)", "Passport", R.drawable.passport, assetKey = "passport", isRequired = true),
            PackingItem("h2", "कमरे की चाबी (Room Key)", "Room Key", R.drawable.keys, assetKey = "keys", isRequired = true),
            PackingItem("h3", "सामान (Luggage)", "Luggage", R.drawable.bags, assetKey = "bags", isRequired = false),
            PackingItem("h4", "पानी की बोतल (Water Bottle)", "Water Bottle", R.drawable.bottles, assetKey = "bottles", isRequired = false)
        ),
        speakingChallenge = SpeakingChallenge(
            phrase = "कमरे की चाबी दीजिए (Kamre ki chaabi dijiye)",
            translation = "The room key, please",
            phoneticHint = "kam-ray kee chaa-bee dee-jee-yay",
            imageRes = R.drawable.keys,
            assetKey = "keys"
        ),
        summary = MissionSummary(
            title = "Check-in Complete",
            subtitle = "You successfully checked into your stay in Hindi!",
            wordsCount = 14,
            phrasesCount = 4,
            situationsCount = 3,
            skills = listOf(
                "Greet front desk in Hindi",
                "Confirm hotel booking details",
                "Present verification documents",
                "Request room key politely"
            ),
            tip = "Say \"Dhanyavaad\" (धन्यवाद) with a smile when receiving your key."
        )
    )

    private fun createSpanishPharmacyMission() = MissionData(
        id = "mission_pharmacy_03",
        missionNumber = "Mission 3",
        levelId = "level_3",
        languageCode = "es",
        title = "Mission 3: La Farmacia",
        subtitle = "Farmacia San Jerónimo",
        goalDescription = "Explain your symptoms to the pharmacist, select the correct headache relief medication, and ask for dosage instructions.",
        arrivalCode = "MED",
        rewardTitle = "Paracetamol 500mg",
        destination = "Farmacia San Jerónimo",
        heroImageRes = R.drawable.pharmacy,
        heroAssetKey = "pharmacy",
        order = 3,
        missionType = MissionType.PHARMACY,
        pharmacyDetails = PharmacyMissionDetails(
            pharmacyName = "Farmacia San Jerónimo",
            counterTitle = "En el Mostrador",
            sceneAudioText = "Buenos días, bienvenido a la Farmacia San Jerónimo. ¿En qué le puedo ayudar hoy?",
            symptomOptions = listOf(
                PharmacySymptomOption("p1", "Tengo dolor de cabeza...", "I have a headache...", "kit"),
                PharmacySymptomOption("p2", "¿Tiene algo para el dolor?", "Do you have something for pain?", "bottle"),
                PharmacySymptomOption("p3", "¿Cuántas veces al día?", "How many times a day?", "clock")
            ),
            pharmaceuticalTip = "In Spain, pharmacists can recommend effective over-the-counter medication (like Paracetamol or Ibuprofeno) directly without a doctor's prescription for mild headaches.",
            requestedMedicineName = "Paracetamol (Para el dolor)",
            pharmacistFeedback = "The pharmacist confirms this is suitable for headache and pain relief.",
            pronunciationTip = "Roll the \"r\" gently in \"para\" and emphasize the soft \"d\" in \"dolor\"."
        ),
        places = listOf(
            PlaceItem("mp1", "La Farmacia", "Pharmacy", R.drawable.pharmacy, "pharmacy"),
            PlaceItem("mp2", "La Medicina", "Medicine", R.drawable.meds, "meds"),
            PlaceItem("mp3", "El Dolor de Cabeza", "Headache", R.drawable.capsule, "capsule"),
            PlaceItem("mp4", "La Receta", "Prescription", R.drawable.passport, "passport"),
            PlaceItem("mp5", "El Analgésico", "Painkiller", R.drawable.meds, "meds")
        ),
        packingItems = listOf(
            PackingItem("m1", "El Paracetamol", "Pain Relief Tablets", R.drawable.meds, assetKey = "meds", isRequired = true),
            PackingItem("m2", "Las Pastillas", "Blister Pack", R.drawable.capsule, assetKey = "capsule", isRequired = true),
            PackingItem("m3", "El Agua", "Water Bottle", R.drawable.bottles, assetKey = "bottles", isRequired = false),
            PackingItem("m4", "Los Limones", "Fresh Lemons", R.drawable.lemons, assetKey = "lemons", isRequired = false)
        ),
        speakingChallenge = SpeakingChallenge(
            phrase = "Pastillas para el dolor",
            translation = "Pain relief pills",
            phoneticHint = "pas-TEE-lyas PAH-rah el doh-LOR",
            imageRes = R.drawable.meds,
            assetKey = "meds"
        ),
        summary = MissionSummary(
            title = "Medicine Purchased",
            subtitle = "You successfully navigated the pharmacy in Spanish!",
            wordsCount = 15,
            phrasesCount = 4,
            situationsCount = 3,
            skills = listOf(
                "Explain headache symptoms clearly",
                "Ask for pain relief medication",
                "Verify over-the-counter tablets",
                "Pronounce medication requests in Spanish"
            ),
            tip = "Remember to ask \"¿Con o sin comida?\" to know if medicine should be taken with meals."
        )
    )

    private fun createJapanesePharmacyMission() = MissionData(
        id = "mission_pharmacy_03",
        missionNumber = "Mission 3",
        levelId = "level_3",
        languageCode = "ja",
        title = "Mission 3: ドラッグストア (Yakkyoku)",
        subtitle = "Matsumoto Pharmacy (マツモトキヨシ)",
        goalDescription = "Explain headache symptoms to the pharmacist, choose the right tablets, and ask how often to take them.",
        arrivalCode = "MED",
        rewardTitle = "頭痛薬 (Zutsūyaku)",
        destination = "Shinjuku Drugstore",
        heroImageRes = R.drawable.pharmacy,
        heroAssetKey = "pharmacy",
        order = 3,
        missionType = MissionType.PHARMACY,
        pharmacyDetails = PharmacyMissionDetails(
            pharmacyName = "Matsumoto Pharmacy (マツモトキヨシ)",
            counterTitle = "カウンターで (At the Counter)",
            sceneAudioText = "いらっしゃいませ。どのような症状でしょうか？",
            symptomOptions = listOf(
                PharmacySymptomOption("p1", "頭が痛いです (Atama ga itai desu)", "I have a headache...", "kit"),
                PharmacySymptomOption("p2", "痛み止めはありますか？ (Itamidome wa arimasu ka?)", "Do you have something for pain?", "bottle"),
                PharmacySymptomOption("p3", "1日に何回飲みますか？ (Ichi-nichi ni nankai nomimasu ka?)", "How many times a day?", "clock")
            ),
            pharmaceuticalTip = "In Japan, drugstores carry a wide array of over-the-counter medicines (EVE, Loxonin, Bufferin) clearly categorized by symptom.",
            requestedMedicineName = "頭痛薬 (Zutsūyaku - Pain Relief)",
            pharmacistFeedback = "The pharmacist confirms this medicine provides fast headache relief.",
            pronunciationTip = "Pronounce 'Itamidome' clearly: ee-tah-mee-doh-meh."
        ),
        places = listOf(
            PlaceItem("mp1", "薬局 (Yakkyoku)", "Pharmacy", R.drawable.pharmacy, "pharmacy"),
            PlaceItem("mp2", "薬 (Kusuri)", "Medicine", R.drawable.meds, "meds"),
            PlaceItem("mp3", "頭痛 (Zutsū)", "Headache", R.drawable.capsule, "capsule"),
            PlaceItem("mp4", "処方箋 (Shohōsen)", "Prescription", R.drawable.passport, "passport"),
            PlaceItem("mp5", "痛み止め (Itamidome)", "Painkiller", R.drawable.meds, "meds")
        ),
        packingItems = listOf(
            PackingItem("m1", "頭痛薬 (Zutsūyaku)", "Pain Relief Tablets", R.drawable.meds, assetKey = "meds", isRequired = true),
            PackingItem("m2", "カプセル (Kapuseru)", "Capsules", R.drawable.capsule, assetKey = "capsule", isRequired = true),
            PackingItem("m3", "お水 (Omizu)", "Water Bottle", R.drawable.bottles, assetKey = "bottles", isRequired = false),
            PackingItem("m4", "レモン (Remon)", "Fresh Lemons", R.drawable.lemons, assetKey = "lemons", isRequired = false)
        ),
        speakingChallenge = SpeakingChallenge(
            phrase = "痛み止めをお願いします (Itamidome o onegaishimasu)",
            translation = "Pain relief medicine, please",
            phoneticHint = "ee-tah-mee-doh-meh oh oh-neh-gah-ee-she-mah-soo",
            imageRes = R.drawable.meds,
            assetKey = "meds"
        ),
        summary = MissionSummary(
            title = "Medicine Purchased",
            subtitle = "You successfully bought medicine in Japanese!",
            wordsCount = 15,
            phrasesCount = 4,
            situationsCount = 3,
            skills = listOf(
                "Describe symptoms like headache",
                "Request pain relief medicine politely",
                "Identify capsules and blister packs",
                "Ask for dosage frequency"
            ),
            tip = "Pharmacists in Japan will often ask if you feel drowsy: \"Nemuke wa arimasu ka?\""
        )
    )

    private fun createFrenchPharmacyMission() = MissionData(
        id = "mission_pharmacy_03",
        missionNumber = "Mission 3",
        levelId = "level_3",
        languageCode = "fr",
        title = "Mission 3: La Pharmacie",
        subtitle = "Pharmacie Saint-Germain",
        goalDescription = "Explain symptoms to the pharmacist, select headache medication, and ask for dosage instructions.",
        arrivalCode = "MED",
        rewardTitle = "Paracétamol 500mg",
        destination = "Pharmacie Saint-Germain Paris",
        heroImageRes = R.drawable.pharmacy,
        heroAssetKey = "pharmacy",
        order = 3,
        missionType = MissionType.PHARMACY,
        pharmacyDetails = PharmacyMissionDetails(
            pharmacyName = "Pharmacie Saint-Germain",
            counterTitle = "Au Comptoir",
            sceneAudioText = "Bonjour, que puis-je faire pour vous aujourd'hui ?",
            symptomOptions = listOf(
                PharmacySymptomOption("p1", "J'ai mal à la tête...", "I have a headache...", "kit"),
                PharmacySymptomOption("p2", "Avez-vous quelque chose contre la douleur ?", "Do you have something for pain?", "bottle"),
                PharmacySymptomOption("p3", "Combien de fois par jour ?", "How many times a day?", "clock")
            ),
            pharmaceuticalTip = "French pharmacies are recognizable by a green neon cross. Highly qualified pharmacists advise on everyday ailments directly.",
            requestedMedicineName = "Paracétamol (Contre la douleur)",
            pharmacistFeedback = "Le pharmacien confirme que ce médicament convient pour les maux de tête.",
            pronunciationTip = "Pronounce 'douleur': doo-leur with a soft r."
        ),
        packingItems = listOf(
            PackingItem("m1", "Le Paracétamol", "Pain Relief Tablets", R.drawable.meds, assetKey = "meds", isRequired = true),
            PackingItem("m2", "Les Gélules", "Capsules / Blister Pack", R.drawable.capsule, assetKey = "capsule", isRequired = true),
            PackingItem("m3", "L'Eau", "Water Bottle", R.drawable.bottles, assetKey = "bottles", isRequired = false),
            PackingItem("m4", "Les Citrons", "Fresh Lemons", R.drawable.lemons, assetKey = "lemons", isRequired = false)
        ),
        speakingChallenge = SpeakingChallenge(
            phrase = "Des comprimés pour la douleur",
            translation = "Pills for the pain",
            phoneticHint = "day com-pree-may poor lah doo-LEUR",
            imageRes = R.drawable.meds,
            assetKey = "meds"
        ),
        summary = MissionSummary(
            title = "Medicine Purchased",
            subtitle = "You successfully navigated a French pharmacy!",
            wordsCount = 15,
            phrasesCount = 4,
            situationsCount = 3,
            skills = listOf(
                "Explain maux de tête (headache)",
                "Ask for pain relief medicine",
                "Verify over-the-counter tablets",
                "Inquire about dosage frequency"
            ),
            tip = "Say \"Merci pour votre conseil!\" to thank the pharmacist."
        )
    )

    private fun createGermanPharmacyMission() = MissionData(
        id = "mission_pharmacy_03",
        missionNumber = "Mission 3",
        levelId = "level_3",
        languageCode = "de",
        title = "Mission 3: Die Apotheke",
        subtitle = "Adler Apotheke",
        goalDescription = "Explain symptoms to the pharmacist, select headache medication, and ask for dosage instructions.",
        arrivalCode = "MED",
        rewardTitle = "Paracetamol 500mg",
        destination = "Apotheke Berlin",
        heroImageRes = R.drawable.pharmacy,
        heroAssetKey = "pharmacy",
        order = 3,
        missionType = MissionType.PHARMACY,
        pharmacyDetails = PharmacyMissionDetails(
            pharmacyName = "Adler Apotheke",
            counterTitle = "Am Schalter",
            sceneAudioText = "Guten Tag, wie kann ich Ihnen heute helfen?",
            symptomOptions = listOf(
                PharmacySymptomOption("p1", "Ich habe Kopfschmerzen...", "I have a headache...", "kit"),
                PharmacySymptomOption("p2", "Haben Sie etwas gegen Schmerzen?", "Do you have something for pain?", "bottle"),
                PharmacySymptomOption("p3", "Wie oft am Tag?", "How many times a day?", "clock")
            ),
            pharmaceuticalTip = "Look for the red gothic letter 'A' in Germany. Pharmacies offer expert consultation for mild illnesses.",
            requestedMedicineName = "Paracetamol (Gegen Schmerzen)",
            pharmacistFeedback = "Der Apotheker bestätigt, dass dieses Mittel bei Kopfschmerzen hilft.",
            pronunciationTip = "Emphasize 'Schmerztabletten': shmerts-tah-blet-ten."
        ),
        packingItems = listOf(
            PackingItem("m1", "Das Paracetamol", "Pain Relief Tablets", R.drawable.meds, assetKey = "meds", isRequired = true),
            PackingItem("m2", "Die Tabletten", "Blister Pack", R.drawable.capsule, assetKey = "capsule", isRequired = true),
            PackingItem("m3", "Das Wasser", "Water Bottle", R.drawable.bottles, assetKey = "bottles", isRequired = false),
            PackingItem("m4", "Die Zitronen", "Fresh Lemons", R.drawable.lemons, assetKey = "lemons", isRequired = false)
        ),
        speakingChallenge = SpeakingChallenge(
            phrase = "Tabletten gegen die Schmerzen",
            translation = "Tablets for the pain",
            phoneticHint = "tah-BLET-ten GAY-gen dee SHMER-tsen",
            imageRes = R.drawable.meds,
            assetKey = "meds"
        ),
        summary = MissionSummary(
            title = "Medicine Purchased",
            subtitle = "You successfully navigated a German pharmacy!",
            wordsCount = 15,
            phrasesCount = 4,
            situationsCount = 3,
            skills = listOf(
                "Describe headache symptoms in German",
                "Ask for pain relief medicine",
                "Verify over-the-counter tablets",
                "Ask about daily intake dosage"
            ),
            tip = "Always check the dosage instructions on the package insert (Packungsbeilage)."
        )
    )

    private fun createPortuguesePharmacyMission() = MissionData(
        id = "mission_pharmacy_03",
        missionNumber = "Mission 3",
        levelId = "level_3",
        languageCode = "pt",
        title = "Mission 3: A Farmácia",
        subtitle = "Farmácia Central",
        goalDescription = "Explain symptoms to the pharmacist, select headache medication, and ask for dosage instructions.",
        arrivalCode = "MED",
        rewardTitle = "Paracetamol 500mg",
        destination = "Farmácia Central Lisboa",
        heroImageRes = R.drawable.pharmacy,
        heroAssetKey = "pharmacy",
        order = 3,
        missionType = MissionType.PHARMACY,
        pharmacyDetails = PharmacyMissionDetails(
            pharmacyName = "Farmácia Central",
            counterTitle = "Ao Balcão",
            sceneAudioText = "Olá, bom dia! Como posso ajudar hoje?",
            symptomOptions = listOf(
                PharmacySymptomOption("p1", "Tenho dor de cabeça...", "I have a headache...", "kit"),
                PharmacySymptomOption("p2", "Tem algo para a dor?", "Do you have something for pain?", "bottle"),
                PharmacySymptomOption("p3", "Quantas vezes ao dia?", "How many times a day?", "clock")
            ),
            pharmaceuticalTip = "In Portugal, green cross pharmacies provide immediate healthcare assistance for mild headaches and fevers.",
            requestedMedicineName = "Paracetamol (Para a dor)",
            pharmacistFeedback = "O farmacêutico confirma que este medicamento alivia a dor de cabeça.",
            pronunciationTip = "Emphasize 'comprimidos': kom-pree-MEE-doos."
        ),
        packingItems = listOf(
            PackingItem("m1", "O Paracetamol", "Pain Relief Tablets", R.drawable.meds, assetKey = "meds", isRequired = true),
            PackingItem("m2", "Os Comprimidos", "Blister Pack", R.drawable.capsule, assetKey = "capsule", isRequired = true),
            PackingItem("m3", "A Água", "Water Bottle", R.drawable.bottles, assetKey = "bottles", isRequired = false),
            PackingItem("m4", "Os Limões", "Fresh Lemons", R.drawable.lemons, assetKey = "lemons", isRequired = false)
        ),
        speakingChallenge = SpeakingChallenge(
            phrase = "Comprimidos para a dor",
            translation = "Pills for the pain",
            phoneticHint = "kom-pree-MEE-doos PAH-rah ah DOR",
            imageRes = R.drawable.meds,
            assetKey = "meds"
        ),
        summary = MissionSummary(
            title = "Medicine Purchased",
            subtitle = "You successfully navigated a pharmacy in Portuguese!",
            wordsCount = 15,
            phrasesCount = 4,
            situationsCount = 3,
            skills = listOf(
                "Describe headache symptoms clearly",
                "Ask for pain relief medicine",
                "Verify over-the-counter tablets",
                "Ask how many times a day to take medicine"
            ),
            tip = "Say \"Muito obrigado pela ajuda!\" to thank the pharmacist."
        )
    )

    private fun createItalianPharmacyMission() = MissionData(
        id = "mission_pharmacy_03",
        missionNumber = "Mission 3",
        levelId = "level_3",
        languageCode = "it",
        title = "Mission 3: La Farmacia",
        subtitle = "Farmacia del Corso",
        goalDescription = "Explain symptoms to the pharmacist, select headache medication, and ask for dosage instructions.",
        arrivalCode = "MED",
        rewardTitle = "Paracetamolo 500mg",
        destination = "Farmacia Roma",
        heroImageRes = R.drawable.pharmacy,
        heroAssetKey = "pharmacy",
        order = 3,
        missionType = MissionType.PHARMACY,
        pharmacyDetails = PharmacyMissionDetails(
            pharmacyName = "Farmacia del Corso",
            counterTitle = "Al Banco",
            sceneAudioText = "Buongiorno, come posso esserle utile oggi?",
            symptomOptions = listOf(
                PharmacySymptomOption("p1", "Ho mal di testa...", "I have a headache...", "kit"),
                PharmacySymptomOption("p2", "Ha qualcosa per il dolore?", "Do you have something for pain?", "bottle"),
                PharmacySymptomOption("p3", "Quante volte al giorno?", "How many times a day?", "clock")
            ),
            pharmaceuticalTip = "Italian pharmacies marked with a green cross (croce verde) give expert guidance on over-the-counter remedies.",
            requestedMedicineName = "Paracetamolo (Per il dolore)",
            pharmacistFeedback = "Il farmacista conferma che è adatto per il mal di testa.",
            pronunciationTip = "Roll the 'r' gently in 'dolore': doh-LOH-reh."
        ),
        packingItems = listOf(
            PackingItem("m1", "Il Paracetamolo", "Pain Relief Tablets", R.drawable.meds, assetKey = "meds", isRequired = true),
            PackingItem("m2", "Le Compresse", "Blister Pack", R.drawable.capsule, assetKey = "capsule", isRequired = true),
            PackingItem("m3", "L'Acqua", "Water Bottle", R.drawable.bottles, assetKey = "bottles", isRequired = false),
            PackingItem("m4", "I Limoni", "Fresh Lemons", R.drawable.lemons, assetKey = "lemons", isRequired = false)
        ),
        speakingChallenge = SpeakingChallenge(
            phrase = "Pasticche per il dolore",
            translation = "Pills for the pain",
            phoneticHint = "pas-TEEK-keh pehr eel doh-LOH-reh",
            imageRes = R.drawable.meds,
            assetKey = "meds"
        ),
        summary = MissionSummary(
            title = "Medicine Purchased",
            subtitle = "You successfully navigated an Italian pharmacy!",
            wordsCount = 15,
            phrasesCount = 4,
            situationsCount = 3,
            skills = listOf(
                "Describe mal di testa (headache)",
                "Ask for pain relief medicine",
                "Verify over-the-counter tablets",
                "Ask about daily dosage"
            ),
            tip = "Say \"Grazie mille, arrivederci!\" when leaving the pharmacy."
        )
    )

    private fun createHindiPharmacyMission() = MissionData(
        id = "mission_pharmacy_03",
        missionNumber = "Mission 3",
        levelId = "level_3",
        languageCode = "hi",
        title = "Mission 3: मेडिकल स्टोर (Pharmacy)",
        subtitle = "अपोलो फार्मेसी (Apollo Pharmacy)",
        goalDescription = "Explain symptoms to the pharmacist, select headache medication, and ask for dosage instructions.",
        arrivalCode = "MED",
        rewardTitle = "Paracetamol (पैरासिटामोल)",
        destination = "Apollo Pharmacy Delhi",
        heroImageRes = R.drawable.pharmacy,
        heroAssetKey = "pharmacy",
        order = 3,
        missionType = MissionType.PHARMACY,
        pharmacyDetails = PharmacyMissionDetails(
            pharmacyName = "अपोलो फार्मेसी",
            counterTitle = "काउंटर पर",
            sceneAudioText = "नमस्ते, आपको किस दवा की आवश्यकता है?",
            symptomOptions = listOf(
                PharmacySymptomOption("p1", "मेरे सिर में दर्द है... (Mere sir mein dard hai...)", "I have a headache...", "kit"),
                PharmacySymptomOption("p2", "क्या दर्द की कोई दवा है? (Dard ki dava hai?)", "Do you have something for pain?", "bottle"),
                PharmacySymptomOption("p3", "दिन में कितनी बार लेनी है? (Din mein kitni baar leni hai?)", "How many times a day?", "clock")
            ),
            pharmaceuticalTip = "In India, local medical stores offer Paracetamol and Ibuprofen easily over the counter for headaches.",
            requestedMedicineName = "Paracetamol (दर्द की दवा)",
            pharmacistFeedback = "दुकानदार ने पुष्टि की कि यह सिरदर्द के लिए उपयुक्त है।",
            pronunciationTip = "Say 'Dard ki dava' clearly: dard kee dah-wah."
        ),
        packingItems = listOf(
            PackingItem("m1", "पैरासिटामोल (Paracetamol)", "Pain Relief Tablets", R.drawable.meds, assetKey = "meds", isRequired = true),
            PackingItem("m2", "दवा की गोली (Pills)", "Blister Pack", R.drawable.capsule, assetKey = "capsule", isRequired = true),
            PackingItem("m3", "पानी की बोतल (Water Bottle)", "Water Bottle", R.drawable.bottles, assetKey = "bottles", isRequired = false),
            PackingItem("m4", "नींबू (Lemons)", "Fresh Lemons", R.drawable.lemons, assetKey = "lemons", isRequired = false)
        ),
        speakingChallenge = SpeakingChallenge(
            phrase = "सिर दर्द की गोली दीजिए (Sir dard ki goli dijiye)",
            translation = "Headache pills, please",
            phoneticHint = "sir dard kee go-lee dee-jee-yay",
            imageRes = R.drawable.meds,
            assetKey = "meds"
        ),
        summary = MissionSummary(
            title = "Medicine Purchased",
            subtitle = "You successfully bought medicine in Hindi!",
            wordsCount = 15,
            phrasesCount = 4,
            situationsCount = 3,
            skills = listOf(
                "Explain headache symptoms in Hindi",
                "Ask for pain relief tablets",
                "Identify medicine packages",
                "Ask how many times a day to take"
            ),
            tip = "Always remember to ask if medicine is to be taken after food: \"Khane ke baad?\""
        )
    )
}
