package ai.macao.app.data

import java.util.Locale

/**
 * Master configuration for a supported learning language in MacaoAI.
 */
data class LanguageConfig(
    val code: String,
    val name: String,
    val nativeName: String,
    val flag: String,
    val asrLocale: String,
    val ttsLocale: Locale,
    val isRtl: Boolean = false,
    val arrivalCity: String,
    val airportCode: String,
    val signatureBeverage: String,
    val initialSentence: String,
    val initialRomanization: String,
    val initialMeaning: String
)

/**
 * Single source of truth for the 20 supported languages in MacaoAI.
 * Eliminates scattered when-expressions and centralizes ASR, TTS, and curriculum routing.
 */
object LanguageRegistry {

    val allLanguages: List<LanguageConfig> = listOf(
        LanguageConfig(
            code = "en",
            name = "English",
            nativeName = "English",
            flag = "🇺🇸",
            asrLocale = "en-US",
            ttsLocale = Locale.US,
            arrivalCity = "New York",
            airportCode = "JFK",
            signatureBeverage = "Filter Coffee with Doughnut",
            initialSentence = "I am Lavi.",
            initialRomanization = "I am Lavi.",
            initialMeaning = "I am Lavi."
        ),
        LanguageConfig(
            code = "es",
            name = "Spanish",
            nativeName = "Español",
            flag = "🇪🇸",
            asrLocale = "es-ES",
            ttsLocale = Locale.forLanguageTag("es-ES"),
            arrivalCity = "Madrid",
            airportCode = "MAD",
            signatureBeverage = "Café con leche",
            initialSentence = "Yo soy Lavi.",
            initialRomanization = "Yo soy Lavi.",
            initialMeaning = "I am Lavi."
        ),
        LanguageConfig(
            code = "ja",
            name = "Japanese",
            nativeName = "日本語",
            flag = "🇯🇵",
            asrLocale = "ja-JP",
            ttsLocale = Locale.JAPANESE,
            arrivalCity = "Tokyo",
            airportCode = "HND",
            signatureBeverage = "Matcha Latte (抹茶ラテ)",
            initialSentence = "私はラビです。",
            initialRomanization = "Watashi wa Lavi desu.",
            initialMeaning = "I am Lavi."
        ),
        LanguageConfig(
            code = "fr",
            name = "French",
            nativeName = "Français",
            flag = "🇫🇷",
            asrLocale = "fr-FR",
            ttsLocale = Locale.FRANCE,
            arrivalCity = "Paris",
            airportCode = "CDG",
            signatureBeverage = "Café au lait avec Croissant",
            initialSentence = "Je m'appelle Lavi.",
            initialRomanization = "Je m'appelle Lavi.",
            initialMeaning = "My name is Lavi."
        ),
        LanguageConfig(
            code = "de",
            name = "German",
            nativeName = "Deutsch",
            flag = "🇩🇪",
            asrLocale = "de-DE",
            ttsLocale = Locale.GERMANY,
            arrivalCity = "Frankfurt",
            airportCode = "FRA",
            signatureBeverage = "Apfelschorle & Brezel",
            initialSentence = "Ich bin Lavi.",
            initialRomanization = "Ich bin Lavi.",
            initialMeaning = "I am Lavi."
        ),
        LanguageConfig(
            code = "it",
            name = "Italian",
            nativeName = "Italiano",
            flag = "🇮🇹",
            asrLocale = "it-IT",
            ttsLocale = Locale.ITALIAN,
            arrivalCity = "Rome",
            airportCode = "FCO",
            signatureBeverage = "Espresso & Cornetto",
            initialSentence = "Sono Lavi.",
            initialRomanization = "Sono Lavi.",
            initialMeaning = "I am Lavi."
        ),
        LanguageConfig(
            code = "pt",
            name = "Portuguese",
            nativeName = "Português",
            flag = "🇧🇷",
            asrLocale = "pt-BR",
            ttsLocale = Locale.forLanguageTag("pt-BR"),
            arrivalCity = "Rio de Janeiro",
            airportCode = "GIG",
            signatureBeverage = "Água de Coco & Pão de Queijo",
            initialSentence = "Eu sou o Lavi.",
            initialRomanization = "Eu sou o Lavi.",
            initialMeaning = "I am Lavi."
        ),
        LanguageConfig(
            code = "hi",
            name = "Hindi",
            nativeName = "हिन्दी",
            flag = "🇮🇳",
            asrLocale = "hi-IN",
            ttsLocale = Locale.forLanguageTag("hi-IN"),
            arrivalCity = "New Delhi",
            airportCode = "DEL",
            signatureBeverage = "Masala Chai (मसाला चाय)",
            initialSentence = "मैं लावी हूँ।",
            initialRomanization = "Main Lavi hoon.",
            initialMeaning = "I am Lavi."
        ),
        LanguageConfig(
            code = "ko",
            name = "Korean",
            nativeName = "한국어",
            flag = "🇰🇷",
            asrLocale = "ko-KR",
            ttsLocale = Locale.KOREAN,
            arrivalCity = "Seoul",
            airportCode = "ICN",
            signatureBeverage = "Iced Americano (아이스 아메리카노)",
            initialSentence = "저는 라비입니다.",
            initialRomanization = "Jeoneun Lavi-imnida.",
            initialMeaning = "I am Lavi."
        ),
        LanguageConfig(
            code = "zh",
            name = "Chinese (Mandarin)",
            nativeName = "简体中文",
            flag = "🇨🇳",
            asrLocale = "zh-CN",
            ttsLocale = Locale.SIMPLIFIED_CHINESE,
            arrivalCity = "Beijing",
            airportCode = "PEK",
            signatureBeverage = "Jasmine Tea (茉莉花茶)",
            initialSentence = "我是拉维。",
            initialRomanization = "Wǒ shì Lāwéi.",
            initialMeaning = "I am Lavi."
        ),
        LanguageConfig(
            code = "ar",
            name = "Arabic",
            nativeName = "العربية",
            flag = "🇸🇦",
            asrLocale = "ar-SA",
            ttsLocale = Locale.forLanguageTag("ar-SA"),
            isRtl = true,
            arrivalCity = "Riyadh",
            airportCode = "RUH",
            signatureBeverage = "Arabic Coffee with Cardamom (قهوة عربية)",
            initialSentence = "أنا لافي.",
            initialRomanization = "Ana Lavi.",
            initialMeaning = "I am Lavi."
        ),
        LanguageConfig(
            code = "ru",
            name = "Russian",
            nativeName = "Русский",
            flag = "🇷🇺",
            asrLocale = "ru-RU",
            ttsLocale = Locale.forLanguageTag("ru-RU"),
            arrivalCity = "Moscow",
            airportCode = "SVO",
            signatureBeverage = "Black Tea with Lemon (Чай с лимоном)",
            initialSentence = "Я Лави.",
            initialRomanization = "Ya Lavi.",
            initialMeaning = "I am Lavi."
        ),
        LanguageConfig(
            code = "tr",
            name = "Turkish",
            nativeName = "Türkçe",
            flag = "🇹🇷",
            asrLocale = "tr-TR",
            ttsLocale = Locale.forLanguageTag("tr-TR"),
            arrivalCity = "Istanbul",
            airportCode = "IST",
            signatureBeverage = "Turkish Tea in Tulip Glass (Türk Çayı)",
            initialSentence = "Ben Lavi.",
            initialRomanization = "Ben Lavi.",
            initialMeaning = "I am Lavi."
        ),
        LanguageConfig(
            code = "nl",
            name = "Dutch",
            nativeName = "Nederlands",
            flag = "🇳🇱",
            asrLocale = "nl-NL",
            ttsLocale = Locale.forLanguageTag("nl-NL"),
            arrivalCity = "Amsterdam",
            airportCode = "AMS",
            signatureBeverage = "Koffie verkeerd & Stroopwafel",
            initialSentence = "Ik ben Lavi.",
            initialRomanization = "Ik ben Lavi.",
            initialMeaning = "I am Lavi."
        ),
        LanguageConfig(
            code = "vi",
            name = "Vietnamese",
            nativeName = "Tiếng Việt",
            flag = "🇻🇳",
            asrLocale = "vi-VN",
            ttsLocale = Locale.forLanguageTag("vi-VN"),
            arrivalCity = "Hanoi",
            airportCode = "HAN",
            signatureBeverage = "Iced Milk Coffee (Cà phê sữa đá)",
            initialSentence = "Tôi là Lavi.",
            initialRomanization = "Toi la Lavi.",
            initialMeaning = "I am Lavi."
        ),
        LanguageConfig(
            code = "id",
            name = "Indonesian",
            nativeName = "Bahasa Indonesia",
            flag = "🇮🇩",
            asrLocale = "id-ID",
            ttsLocale = Locale.forLanguageTag("id-ID"),
            arrivalCity = "Jakarta",
            airportCode = "CGK",
            signatureBeverage = "Es Teh Manis & Pisang Goreng",
            initialSentence = "Saya Lavi.",
            initialRomanization = "Saya Lavi.",
            initialMeaning = "I am Lavi."
        ),
        LanguageConfig(
            code = "pl",
            name = "Polish",
            nativeName = "Polski",
            flag = "🇵🇱",
            asrLocale = "pl-PL",
            ttsLocale = Locale.forLanguageTag("pl-PL"),
            arrivalCity = "Warsaw",
            airportCode = "WAW",
            signatureBeverage = "Herbata z miodem & Pączek",
            initialSentence = "Jestem Lavi.",
            initialRomanization = "Jestem Lavi.",
            initialMeaning = "I am Lavi."
        ),
        LanguageConfig(
            code = "sv",
            name = "Swedish",
            nativeName = "Svenska",
            flag = "🇸🇪",
            asrLocale = "sv-SE",
            ttsLocale = Locale.forLanguageTag("sv-SE"),
            arrivalCity = "Stockholm",
            airportCode = "ARN",
            signatureBeverage = "Kaffe & Kanelbulle (Fika)",
            initialSentence = "Jag är Lavi.",
            initialRomanization = "Jag aer Lavi.",
            initialMeaning = "I am Lavi."
        ),
        LanguageConfig(
            code = "el",
            name = "Greek",
            nativeName = "Ελληνικά",
            flag = "🇬🇷",
            asrLocale = "el-GR",
            ttsLocale = Locale.forLanguageTag("el-GR"),
            arrivalCity = "Athens",
            airportCode = "ATH",
            signatureBeverage = "Frappé Coffee (Φραπέ)",
            initialSentence = "Είμαι ο Λάβι.",
            initialRomanization = "Eimai o Lavi.",
            initialMeaning = "I am Lavi."
        ),
        LanguageConfig(
            code = "th",
            name = "Thai",
            nativeName = "ภาษาไทย",
            flag = "🇹🇭",
            asrLocale = "th-TH",
            ttsLocale = Locale.forLanguageTag("th-TH"),
            arrivalCity = "Bangkok",
            airportCode = "BKK",
            signatureBeverage = "Thai Iced Tea (ชาเย็น)",
            initialSentence = "ฉันคือลาวี",
            initialRomanization = "Chan kue Lavi.",
            initialMeaning = "I am Lavi."
        )
    )

    private val languageMap: Map<String, LanguageConfig> by lazy {
        allLanguages.associateBy { it.code.lowercase() }
    }

    /**
     * Resolves a language code (e.g. "ja", "ja-JP", "JAPANESE") to its LanguageConfig.
     */
    fun getByCode(code: String?): LanguageConfig {
        if (code.isNullOrBlank()) return languageMap["en"] ?: allLanguages.first()
        val normalized = code.trim().lowercase().replace("_", "-")
        val prefix = normalized.split("-").firstOrNull() ?: normalized

        return languageMap[prefix]
            ?: allLanguages.firstOrNull { it.name.equals(normalized, ignoreCase = true) }
            ?: languageMap["en"]
            ?: allLanguages.first()
    }

    /**
     * Returns the standardized BCP-47 locale tag for Android SpeechRecognizer.
     */
    fun getAsrLocale(code: String?): String {
        return getByCode(code).asrLocale
    }

    /**
     * Returns the Java Locale for Android TextToSpeech.
     */
    fun getTtsLocale(code: String?): Locale {
        return getByCode(code).ttsLocale
    }

    /**
     * Returns true if the language is written Right-to-Left (e.g. Arabic).
     */
    fun isRtl(code: String?): Boolean {
        return getByCode(code).isRtl
    }

    /**
     * Filters languages based on user search query.
     */
    fun search(query: String): List<LanguageConfig> {
        val q = query.trim().lowercase()
        if (q.isBlank()) return allLanguages
        return allLanguages.filter {
            it.name.lowercase().contains(q) ||
            it.nativeName.lowercase().contains(q) ||
            it.code.lowercase().contains(q)
        }
    }
}
