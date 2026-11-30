package ai.macao.app.home.games

import ai.macao.app.R

/**
 * Data model for an object in Macao AI Games.
 */
data class GameObject(
    val id: String,
    val drawableRes: Int,
    val translations: Map<String, ObjectTranslation>
) {
    fun getTranslation(languageCode: String): ObjectTranslation {
        val lang = languageCode.lowercase().split("-")[0]
        return translations[lang] ?: translations["en"] ?: ObjectTranslation(
            nativeScript = id.replaceFirstChar { it.uppercase() },
            romanization = id.replaceFirstChar { it.uppercase() },
            meaning = id.replaceFirstChar { it.uppercase() }
        )
    }
}

data class ObjectTranslation(
    val nativeScript: String,
    val romanization: String,
    val meaning: String
)

data class GameQuestion(
    val target: GameObject,
    val options: List<GameObject>,
    val questionNumber: Int,
    val totalQuestions: Int
)

/**
 * Repository containing curated everyday objects and multilingual translations.
 */
object MacaoGameRepository {

    val OBJECTS = listOf(
        GameObject(
            id = "rice_food",
            drawableRes = R.drawable.food,
            translations = mapOf(
                "ja" to ObjectTranslation("ごはん", "Gohan", "Rice / Meal"),
                "es" to ObjectTranslation("Comida", "Comida", "Food / Meal"),
                "it" to ObjectTranslation("Cibo", "Cibo", "Food / Meal"),
                "fr" to ObjectTranslation("Repas", "Repas", "Meal / Food"),
                "de" to ObjectTranslation("Essen", "Essen", "Food / Meal"),
                "th" to ObjectTranslation("ข้าว", "Khao", "Rice / Food"),
                "vi" to ObjectTranslation("Cơm", "Com", "Rice / Meal"),
                "hi" to ObjectTranslation("खाना", "Khana", "Food / Meal"),
                "pt" to ObjectTranslation("Comida", "Comida", "Food / Meal"),
                "en" to ObjectTranslation("Meal", "Meal", "Rice / Meal")
            )
        ),
        GameObject(
            id = "apple",
            drawableRes = R.drawable.apples,
            translations = mapOf(
                "ja" to ObjectTranslation("りんご", "Ringo", "Apple"),
                "es" to ObjectTranslation("Manzana", "Manzana", "Apple"),
                "it" to ObjectTranslation("Mela", "Mela", "Apple"),
                "fr" to ObjectTranslation("Pomme", "Pomme", "Apple"),
                "de" to ObjectTranslation("Apfel", "Apfel", "Apple"),
                "th" to ObjectTranslation("แอปเปิ้ล", "Appel", "Apple"),
                "vi" to ObjectTranslation("Quả táo", "Qua tao", "Apple"),
                "hi" to ObjectTranslation("सेब", "Seb", "Apple"),
                "pt" to ObjectTranslation("Maçã", "Maca", "Apple"),
                "en" to ObjectTranslation("Apple", "Apple", "Apple")
            )
        ),
        GameObject(
            id = "coffee",
            drawableRes = R.drawable.coffee,
            translations = mapOf(
                "ja" to ObjectTranslation("コーヒー", "Kōhī", "Coffee"),
                "es" to ObjectTranslation("Café", "Cafe", "Coffee"),
                "it" to ObjectTranslation("Caffè", "Caffe", "Coffee"),
                "fr" to ObjectTranslation("Café", "Cafe", "Coffee"),
                "de" to ObjectTranslation("Kaffee", "Kaffee", "Coffee"),
                "th" to ObjectTranslation("กาแฟ", "Kaa-fae", "Coffee"),
                "vi" to ObjectTranslation("Cà phê", "Ca phe", "Coffee"),
                "hi" to ObjectTranslation("कॉफ़ी", "Coffee", "Coffee"),
                "pt" to ObjectTranslation("Café", "Cafe", "Coffee"),
                "en" to ObjectTranslation("Coffee", "Coffee", "Coffee")
            )
        ),
        GameObject(
            id = "car",
            drawableRes = R.drawable.cars,
            translations = mapOf(
                "ja" to ObjectTranslation("くるま", "Kuruma", "Car"),
                "es" to ObjectTranslation("Coche", "Coche", "Car"),
                "it" to ObjectTranslation("Macchina", "Macchina", "Car"),
                "fr" to ObjectTranslation("Voiture", "Voiture", "Car"),
                "de" to ObjectTranslation("Auto", "Auto", "Car"),
                "th" to ObjectTranslation("รถยนต์", "Rot-yon", "Car"),
                "vi" to ObjectTranslation("Xe hơi", "Xe hoi", "Car"),
                "hi" to ObjectTranslation("गाड़ी", "Gaadi", "Car"),
                "pt" to ObjectTranslation("Carro", "Carro", "Car"),
                "en" to ObjectTranslation("Car", "Car", "Car")
            )
        ),
        GameObject(
            id = "book",
            drawableRes = R.drawable.book1,
            translations = mapOf(
                "ja" to ObjectTranslation("ほん", "Hon", "Book"),
                "es" to ObjectTranslation("Libro", "Libro", "Book"),
                "it" to ObjectTranslation("Libro", "Libro", "Book"),
                "fr" to ObjectTranslation("Livre", "Livre", "Book"),
                "de" to ObjectTranslation("Buch", "Buch", "Book"),
                "th" to ObjectTranslation("หนังสือ", "Nangsue", "Book"),
                "vi" to ObjectTranslation("Cuốn sách", "Cuon sach", "Book"),
                "hi" to ObjectTranslation("किताब", "Kitaab", "Book"),
                "pt" to ObjectTranslation("Livro", "Livro", "Book"),
                "en" to ObjectTranslation("Book", "Book", "Book")
            )
        ),
        GameObject(
            id = "bottle",
            drawableRes = R.drawable.bottles,
            translations = mapOf(
                "ja" to ObjectTranslation("みず", "Mizu", "Water / Bottle"),
                "es" to ObjectTranslation("Botella", "Botella", "Bottle / Water"),
                "it" to ObjectTranslation("Bottiglia", "Bottiglia", "Bottle / Water"),
                "fr" to ObjectTranslation("Bouteille", "Bouteille", "Bottle / Water"),
                "de" to ObjectTranslation("Flasche", "Flasche", "Bottle / Water"),
                "th" to ObjectTranslation("ขวดน้ำ", "Khuat nam", "Water bottle"),
                "vi" to ObjectTranslation("Bình nước", "Binh nuoc", "Water bottle"),
                "hi" to ObjectTranslation("बोतल", "Botal", "Bottle / Water"),
                "pt" to ObjectTranslation("Garrafa", "Garrafa", "Bottle / Water"),
                "en" to ObjectTranslation("Bottle", "Bottle", "Water Bottle")
            )
        ),
        GameObject(
            id = "bag",
            drawableRes = R.drawable.bags,
            translations = mapOf(
                "ja" to ObjectTranslation("かばん", "Kaban", "Bag / Backpack"),
                "es" to ObjectTranslation("Bolsa", "Bolsa", "Bag / Backpack"),
                "it" to ObjectTranslation("Borsa", "Borsa", "Bag"),
                "fr" to ObjectTranslation("Sac", "Sac", "Bag"),
                "de" to ObjectTranslation("Tasche", "Tasche", "Bag"),
                "th" to ObjectTranslation("กระเป๋า", "Krapao", "Bag"),
                "vi" to ObjectTranslation("Cái túi", "Cai tui", "Bag"),
                "hi" to ObjectTranslation("थैला", "Thaila", "Bag"),
                "pt" to ObjectTranslation("Bolsa", "Bolsa", "Bag"),
                "en" to ObjectTranslation("Bag", "Bag", "Bag / Backpack")
            )
        ),
        GameObject(
            id = "glasses",
            drawableRes = R.drawable.glasses,
            translations = mapOf(
                "ja" to ObjectTranslation("めがね", "Megane", "Glasses"),
                "es" to ObjectTranslation("Gafas", "Gafas", "Glasses"),
                "it" to ObjectTranslation("Occhiali", "Occhiali", "Glasses"),
                "fr" to ObjectTranslation("Lunettes", "Lunettes", "Glasses"),
                "de" to ObjectTranslation("Brille", "Brille", "Glasses"),
                "th" to ObjectTranslation("แว่นตา", "Waen-taa", "Glasses"),
                "vi" to ObjectTranslation("Kính mắt", "Kinh mat", "Glasses"),
                "hi" to ObjectTranslation("चश्मा", "Chashma", "Glasses"),
                "pt" to ObjectTranslation("Óculos", "Oculos", "Glasses"),
                "en" to ObjectTranslation("Glasses", "Glasses", "Glasses")
            )
        ),
        GameObject(
            id = "headphones",
            drawableRes = R.drawable.headphones,
            translations = mapOf(
                "ja" to ObjectTranslation("ヘッドホン", "Heddohen", "Headphones"),
                "es" to ObjectTranslation("Auriculares", "Auriculares", "Headphones"),
                "it" to ObjectTranslation("Cuffie", "Cuffie", "Headphones"),
                "fr" to ObjectTranslation("Casque", "Casque", "Headphones"),
                "de" to ObjectTranslation("Kopfhörer", "Kopfhoerer", "Headphones"),
                "th" to ObjectTranslation("หูฟัง", "Hoo-fang", "Headphones"),
                "vi" to ObjectTranslation("Tai nghe", "Tai nghe", "Headphones"),
                "hi" to ObjectTranslation("हेडफ़ोन", "Headphones", "Headphones"),
                "pt" to ObjectTranslation("Fones", "Fones", "Headphones"),
                "en" to ObjectTranslation("Headphones", "Headphones", "Headphones")
            )
        ),
        GameObject(
            id = "keys",
            drawableRes = R.drawable.keys,
            translations = mapOf(
                "ja" to ObjectTranslation("かぎ", "Kagi", "Keys"),
                "es" to ObjectTranslation("Llaves", "Llaves", "Keys"),
                "it" to ObjectTranslation("Chiavi", "Chiavi", "Keys"),
                "fr" to ObjectTranslation("Clés", "Cles", "Keys"),
                "de" to ObjectTranslation("Schlüssel", "Schluessel", "Keys"),
                "th" to ObjectTranslation("กุญแจ", "Kunchae", "Keys"),
                "vi" to ObjectTranslation("Chìa khóa", "Chia khoa", "Keys"),
                "hi" to ObjectTranslation("चाबियाँ", "Chaabiyan", "Keys"),
                "pt" to ObjectTranslation("Chaves", "Chaves", "Keys"),
                "en" to ObjectTranslation("Keys", "Keys", "Keys")
            )
        ),
        GameObject(
            id = "orange",
            drawableRes = R.drawable.oranges,
            translations = mapOf(
                "ja" to ObjectTranslation("オレンジ", "Orenji", "Orange"),
                "es" to ObjectTranslation("Naranja", "Naranja", "Orange"),
                "it" to ObjectTranslation("Arancia", "Arancia", "Orange"),
                "fr" to ObjectTranslation("Orange", "Orange", "Orange"),
                "de" to ObjectTranslation("Orange", "Orange", "Orange"),
                "th" to ObjectTranslation("ส้ม", "Som", "Orange"),
                "vi" to ObjectTranslation("Quả cam", "Qua cam", "Orange"),
                "hi" to ObjectTranslation("संतरा", "Santara", "Orange"),
                "pt" to ObjectTranslation("Laranja", "Laranja", "Orange"),
                "en" to ObjectTranslation("Orange", "Orange", "Orange")
            )
        ),
        GameObject(
            id = "lemon",
            drawableRes = R.drawable.lemons,
            translations = mapOf(
                "ja" to ObjectTranslation("レモン", "Remon", "Lemon"),
                "es" to ObjectTranslation("Limón", "Limon", "Lemon"),
                "it" to ObjectTranslation("Limone", "Limone", "Lemon"),
                "fr" to ObjectTranslation("Citron", "Citron", "Lemon"),
                "de" to ObjectTranslation("Zitrone", "Zitrone", "Lemon"),
                "th" to ObjectTranslation("มะนาว", "Manao", "Lemon"),
                "vi" to ObjectTranslation("Quả chanh", "Qua chanh", "Lemon"),
                "hi" to ObjectTranslation("नींबू", "Neembu", "Lemon"),
                "pt" to ObjectTranslation("Limão", "Limao", "Lemon"),
                "en" to ObjectTranslation("Lemon", "Lemon", "Lemon")
            )
        ),
        GameObject(
            id = "medicine",
            drawableRes = R.drawable.meds,
            translations = mapOf(
                "ja" to ObjectTranslation("くすり", "Kusuri", "Medicine"),
                "es" to ObjectTranslation("Medicina", "Medicina", "Medicine"),
                "it" to ObjectTranslation("Medicina", "Medicina", "Medicine"),
                "fr" to ObjectTranslation("Médicament", "Medicament", "Medicine"),
                "de" to ObjectTranslation("Medikament", "Medikament", "Medicine"),
                "th" to ObjectTranslation("ยา", "Yaa", "Medicine"),
                "vi" to ObjectTranslation("Thuốc", "Thuoc", "Medicine"),
                "hi" to ObjectTranslation("दवा", "Dawa", "Medicine"),
                "pt" to ObjectTranslation("Remédio", "Remedio", "Medicine"),
                "en" to ObjectTranslation("Medicine", "Medicine", "Medicine")
            )
        ),
        GameObject(
            id = "passport",
            drawableRes = R.drawable.passport,
            translations = mapOf(
                "ja" to ObjectTranslation("パスポート", "Pasupōto", "Passport"),
                "es" to ObjectTranslation("Pasaporte", "Pasaporte", "Passport"),
                "it" to ObjectTranslation("Passaporto", "Passaporto", "Passport"),
                "fr" to ObjectTranslation("Passeport", "Passeport", "Passport"),
                "de" to ObjectTranslation("Reisepass", "Reisepass", "Passport"),
                "th" to ObjectTranslation("หนังสือเดินทาง", "Nangsue dern-thaang", "Passport"),
                "vi" to ObjectTranslation("Hộ chiếu", "Ho chieu", "Passport"),
                "hi" to ObjectTranslation("पासपोर्ट", "Passport", "Passport"),
                "pt" to ObjectTranslation("Passaporte", "Passaporte", "Passport"),
                "en" to ObjectTranslation("Passport", "Passport", "Passport")
            )
        )
    )

    /**
     * Generates a 5-question game session with 4 randomized options per question.
     */
    fun generateGameSession(count: Int = 5): List<GameQuestion> {
        val targets = OBJECTS.shuffled().take(count)
        return targets.mapIndexed { index, target ->
            val distractors = OBJECTS.filter { it.id != target.id }.shuffled().take(3)
            val options = (distractors + target).shuffled()
            GameQuestion(
                target = target,
                options = options,
                questionNumber = index + 1,
                totalQuestions = targets.size
            )
        }
    }
}
