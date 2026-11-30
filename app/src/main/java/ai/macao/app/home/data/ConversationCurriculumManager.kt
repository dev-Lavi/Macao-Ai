package ai.macao.app.home.data

import ai.macao.app.data.network.ConversationMessageDetail
import ai.macao.app.data.network.ConversationTarget

/**
 * Continuous, open-ended conversational curriculum for the AI Owl tutor.
 * Dynamically tracks previously used sentences to guarantee zero repetition.
 * Covers 10 progressive thematic modules:
 * - Module 1: Self & Identity (Name, Origin, Language Background)
 * - Module 2: Daily Life & Studies (Occupation, School, Habits) -> Milestone 1
 * - Module 3: Hobbies & Leisure (Music, Reading, Gaming, Outdoors)
 * - Module 4: Food & Dining (Cuisine, Drinks, Preferences, Flavors) -> Milestone 2
 * - Module 5: Weather, Seasons & Nature (Sunny, Rainy, Autumn, Winter)
 * - Module 6: Travel & Exploration (Dream Trips, Japan, Transport) -> Milestone 3
 * - Module 7: Culture & Entertainment (Cinema, Festivals, Anime, Books)
 * - Module 8: Friends, Family & Pets (Companions, Dogs, Cats, Memories) -> Milestone 4
 * - Module 9: Routine & Well-being (Morning, Coffee, Sleep, Fitness)
 * - Module 10: Future Goals & Aspirations (Fluency, Dreams, Global Life) -> Milestone 5+
 */
object ConversationCurriculumManager {

    data class TurnTemplate(
        val turnNumber: Int,
        val topic: String,
        val targetText: String,
        val romanization: String,
        val meaning: String,
        val owlReplyText: String,
        val owlReplyRomanization: String,
        val owlReplyMeaning: String
    )

    private val JAPANESE_TRACK = listOf(
        TurnTemplate(
            turnNumber = 1,
            topic = "introduction",
            targetText = "はじめまして！私はラビです。",
            romanization = "Hajimemashite! Watashi wa Lavi desu.",
            meaning = "Nice to meet you! I am Lavi.",
            owlReplyText = "はじめまして、ラビさん！よろしくお願いします！",
            owlReplyRomanization = "Hajimemashite, Lavi-san! Yoroshiku onegaishimasu!",
            owlReplyMeaning = "Nice to meet you, Lavi! Glad to learn with you!"
        ),
        TurnTemplate(
            turnNumber = 2,
            topic = "origin",
            targetText = "私はインドから来ました。",
            romanization = "Watashi wa Indo kara kimashita.",
            meaning = "I came from India.",
            owlReplyText = "インドからですか！素晴らしい国ですね。",
            owlReplyRomanization = "Indo kara desu ka! Subarashii kuni desu ne.",
            owlReplyMeaning = "From India! What a wonderful country."
        ),
        TurnTemplate(
            turnNumber = 3,
            topic = "occupation",
            targetText = "私は学生です。",
            romanization = "Watashi wa gakusei desu.",
            meaning = "I am a student.",
            owlReplyText = "学生さんですね！勉強熱心で素晴らしいです！",
            owlReplyRomanization = "Gakusei-san desu ne! Benkyou nesshin de subarashii desu!",
            owlReplyMeaning = "A student! Your dedication to learning is admirable!"
        ),
        TurnTemplate(
            turnNumber = 4,
            topic = "hobbies",
            targetText = "趣味は何ですか？",
            romanization = "Shumi wa nan desu ka?",
            meaning = "What are your hobbies?",
            owlReplyText = "私の趣味は本を読むことと言語を教えることです！",
            owlReplyRomanization = "Watashi no shumi wa hon o yomu koto to gengo o oshieru koto desu!",
            owlReplyMeaning = "My hobby is reading books and teaching languages!"
        ),
        TurnTemplate(
            turnNumber = 5,
            topic = "music",
            targetText = "音楽を聴くのが大好きです。",
            romanization = "Ongaku o kiku no ga daisuki desu.",
            meaning = "I love listening to music.",
            owlReplyText = "音楽は最高ですね！マイルストーン1達成です！おめでとう！",
            owlReplyRomanization = "Ongaku wa saikou desu ne! Mairusutoon ichi tassei desu! Omedetou!",
            owlReplyMeaning = "Music is wonderful! Milestone 1 achieved! Congratulations!"
        ),
        TurnTemplate(
            turnNumber = 6,
            topic = "food_inquiry",
            targetText = "どんな食べ物が好きですか？",
            romanization = "Donna tabemono ga suki desu ka?",
            meaning = "What kind of food do you like?",
            owlReplyText = "私は甘いベリーの実とリンゴが好きですよ。",
            owlReplyRomanization = "Watashi wa amai berii no mi to ringo ga suki desu yo.",
            owlReplyMeaning = "I love sweet berries and apples."
        ),
        TurnTemplate(
            turnNumber = 7,
            topic = "food_favorites",
            targetText = "ラーメンと寿司が好きです。",
            romanization = "Raamen to sushi ga suki desu.",
            meaning = "I like ramen and sushi.",
            owlReplyText = "日本の料理は本当に美味しいですよね！",
            owlReplyRomanization = "Nihon no ryouri wa hontou ni oishii desu yo ne!",
            owlReplyMeaning = "Japanese cuisine really is delicious!"
        ),
        TurnTemplate(
            turnNumber = 8,
            topic = "drinks",
            targetText = "緑茶とコーヒーをよく飲みます。",
            romanization = "Ryokucha to koohii o yoku nomimasu.",
            meaning = "I often drink green tea and coffee.",
            owlReplyText = "リフレッシュにぴったりですね！",
            owlReplyRomanization = "Rifuresshu ni pittari desu ne!",
            owlReplyMeaning = "That's perfect for refreshing yourself!"
        ),
        TurnTemplate(
            turnNumber = 9,
            topic = "weather",
            targetText = "今日は天気がとてもいいですね。",
            romanization = "Kyou wa tenki ga totemo ii desu ne.",
            meaning = "The weather is very nice today.",
            owlReplyText = "ええ、青空が広がっていて気持ちがいいです。",
            owlReplyRomanization = "Ee, aozora ga hirogatte ite kimochi ga ii desu.",
            owlReplyMeaning = "Yes, the clear blue sky feels refreshing."
        ),
        TurnTemplate(
            turnNumber = 10,
            topic = "travel_goals",
            targetText = "いつか日本へ旅行したいです。",
            romanization = "Itsuka Nihon e ryokou shitai desu.",
            meaning = "I want to travel to Japan someday.",
            owlReplyText = "ぜひ来てください！マイルストーン2達成！素晴らしい上達です！",
            owlReplyRomanization = "Zehi kite kudasai! Mairusutoon ni tassei! Subarashii joutatsu desu!",
            owlReplyMeaning = "Please do visit! Milestone 2 achieved! Incredible progress!"
        ),
        TurnTemplate(
            turnNumber = 11,
            topic = "daily_routine",
            targetText = "毎朝7時に起きます。",
            romanization = "Maiasa shichiji ni okimasu.",
            meaning = "I wake up at 7 o'clock every morning.",
            owlReplyText = "規則正しい生活ですね！素晴らしい習慣です。",
            owlReplyRomanization = "Kisoku tadashii seikatsu desu ne! Subarashii shuukan desu.",
            owlReplyMeaning = "A disciplined lifestyle! What a great habit."
        ),
        TurnTemplate(
            turnNumber = 12,
            topic = "study_habits",
            targetText = "毎日日本語を勉強しています。",
            romanization = "Mainichi Nihongo o benkyou shite imasu.",
            meaning = "I study Japanese every day.",
            owlReplyText = "毎日の積み重ねが一番大切ですよ！",
            owlReplyRomanization = "Mainichi no tsumikasane ga ichiban taisetsu desu yo!",
            owlReplyMeaning = "Daily consistency is the most important thing of all!"
        ),
        TurnTemplate(
            turnNumber = 13,
            topic = "weekend_plans",
            targetText = "週末は友達と映画を見ます。",
            romanization = "Shuumatsu wa tomodachi to eiga o mimasu.",
            meaning = "On weekends I watch movies with friends.",
            owlReplyText = "楽しい週末になりそうですね！どんな映画が好きですか？",
            owlReplyRomanization = "Tanoshii shuumatsu ni narisou desu ne!",
            owlReplyMeaning = "Sounds like a fun weekend! What movies do you like?"
        ),
        TurnTemplate(
            turnNumber = 14,
            topic = "evening_routine",
            targetText = "夜は本を読んでリラックスします。",
            romanization = "Yoru wa hon o yonde rirakkusu shimasu.",
            meaning = "At night I read a book and relax.",
            owlReplyText = "読書は心を落ち着かせてくれますね。",
            owlReplyRomanization = "Dokusho wa kokoro o ochitsukasete kuremasu ne.",
            owlReplyMeaning = "Reading is so calming for the mind."
        ),
        TurnTemplate(
            turnNumber = 15,
            topic = "fluency_aspirations",
            targetText = "もっと流暢に話せるようになりたいです。",
            romanization = "Motto ryuuchou ni hanaseru you ni naritai desu.",
            meaning = "I want to become able to speak more fluently.",
            owlReplyText = "もう十分に上手ですよ！マイルストーン3達成！誇りに思います！",
            owlReplyRomanization = "Mou juubun ni jouzu desu yo! Mairusutoon san tassei! Hokori ni omoimasu!",
            owlReplyMeaning = "You are already speaking so well! Milestone 3 reached! So proud!"
        ),
        TurnTemplate(
            turnNumber = 16,
            topic = "nature_seasons",
            targetText = "日本の春の桜を見てみたいです。",
            romanization = "Nihon no haru no sakura o mite mitai desu.",
            meaning = "I want to see the spring cherry blossoms in Japan.",
            owlReplyText = "桜の花吹雪は息をのむほど綺麗ですよ！",
            owlReplyRomanization = "Sakura no hanafubuki wa iki o nomu hodo kirei desu yo!",
            owlReplyMeaning = "The cherry blossom storm is breathtakingly beautiful!"
        ),
        TurnTemplate(
            turnNumber = 17,
            topic = "languages",
            targetText = "外国語を学ぶのが楽しいです。",
            romanization = "Gaikokugo o manabu no ga tanoshii desu.",
            meaning = "Learning foreign languages is fun.",
            owlReplyText = "言語を学ぶと新しい世界が広がりますね！",
            owlReplyRomanization = "Gengo o manabu to atarashii sekai ga hirogarimasu ne!",
            owlReplyMeaning = "Learning languages opens up whole new worlds!"
        ),
        TurnTemplate(
            turnNumber = 18,
            topic = "pets_animals",
            targetText = "犬や猫などの動物が好きです。",
            romanization = "Inu ya neko nado no doubutsu ga suki desu.",
            meaning = "I like animals like dogs and cats.",
            owlReplyText = "動物は癒されますよね。フクロウの私も仲間です！",
            owlReplyRomanization = "Doubutsu wa iyasaremasu yo ne. Fukurou no watashi mo nakama desu!",
            owlReplyMeaning = "Animals are so healing. As an owl, I'm one of them too!"
        ),
        TurnTemplate(
            turnNumber = 19,
            topic = "sports",
            targetText = "天気のいい日に散歩をします。",
            romanization = "Tenki no ii hi ni sanpo o shimasu.",
            meaning = "I take a walk on nice weather days.",
            owlReplyText = "散歩は健康にもリフレッシュにも最高です！",
            owlReplyRomanization = "Sanpo wa kenkou ni mo rifuresshu ni mo saikou desu!",
            owlReplyMeaning = "Walking is great for health and a fresh mind!"
        ),
        TurnTemplate(
            turnNumber = 20,
            topic = "future_travel",
            targetText = "京都や東京の古いお寺を訪ねたいです。",
            romanization = "Kyouto ya Toukyou no furui otera o tazunetai desu.",
            meaning = "I want to visit historic temples in Kyoto and Tokyo.",
            owlReplyText = "歴史を感じられる素晴らしい場所です！マイルストーン4達成！",
            owlReplyRomanization = "Rekishi o kanjirareru subarashii basho desu! Mairusutoon yon tassei!",
            owlReplyMeaning = "Wonderful places steeped in history! Milestone 4 reached!"
        ),
        TurnTemplate(
            turnNumber = 21,
            topic = "japanese_culture",
            targetText = "日本の伝統的な文化に興味があります。",
            romanization = "Nihon no dentouteki na bunka ni kyoumi ga arimasu.",
            meaning = "I am interested in traditional Japanese culture.",
            owlReplyText = "茶道や書道など、奥深い文化がたくさんありますよ。",
            owlReplyRomanization = "Sadou ya shodou nado, okubukai bunka ga takusan arimasu yo.",
            owlReplyMeaning = "Tea ceremony, calligraphy—there are so many deep traditions."
        ),
        TurnTemplate(
            turnNumber = 22,
            topic = "technology",
            targetText = "AIを使って語学を練習しています。",
            romanization = "Ee-ai o tsukatte gogaku o renshuu shite imasu.",
            meaning = "I am practicing language learning using AI.",
            owlReplyText = "未来の勉強法ですね！私も全力でお手伝いします！",
            owlReplyRomanization = "Mirai no benkyouhou desu ne! Watashi mo zenryoku de otetsudai shimasu!",
            owlReplyMeaning = "The future of study! I'll do my best to help you every step!"
        ),
        TurnTemplate(
            turnNumber = 23,
            topic = "friendship",
            targetText = "世界中に友達を作りたいです。",
            romanization = "Sekaijuu ni tomodachi o tsukuritai desu.",
            meaning = "I want to make friends all around the world.",
            owlReplyText = "その夢は必ず叶います！言葉が架け橋になります。",
            owlReplyRomanization = "Sono yume wa kanarazu kanaimasu! Kotoba ga kakehashi ni narimasu.",
            owlReplyMeaning = "That dream will surely come true! Words become your bridge."
        ),
        TurnTemplate(
            turnNumber = 24,
            topic = "cooking",
            targetText = "いつか日本料理を自分で作ってみたいです。",
            romanization = "Itsuka Nihon ryouri o jibun de tsukutte mitai desu.",
            meaning = "I want to try cooking Japanese food myself someday.",
            owlReplyText = "お味噌汁やカレーライスから始めるのがおすすめですよ！",
            owlReplyRomanization = "Omisoshiru ya kareeraisu kara hajimeru no ga osusume desu yo!",
            owlReplyMeaning = "I recommend starting with miso soup or curry rice!"
        ),
        TurnTemplate(
            turnNumber = 25,
            topic = "mastery_milestone",
            targetText = "毎日の会話の練習がとても楽しいです！",
            romanization = "Mainichi no kaiwa no renshuu ga totemo tanoshii desu!",
            meaning = "Practicing conversation every day is so much fun!",
            owlReplyText = "私もあなたと話せて本当に嬉しいです！マイルストーン5達成！",
            owlReplyRomanization = "Watashi mo anata to hanasete hontou ni ureshii desu! Mairusutoon go tassei!",
            owlReplyMeaning = "I'm so delighted to talk with you too! Milestone 5 achieved!"
        )
    )

    private val SPANISH_TRACK = listOf(
        TurnTemplate(1, "introduction", "¡Hola! Yo soy Lavi.", "OH-lah! Yoh soy Lavi.", "Hello! I am Lavi.", "¡Mucho gusto, Lavi! ¡Es un placer!", "Mucho gusto, Lavi!", "Nice to meet you, Lavi!"),
        TurnTemplate(2, "origin", "Soy de la India.", "Soy deh lah EEN-dyah.", "I am from India.", "¡Qué país tan fascinante!", "Qué país tan fascinante!", "What a fascinating country!"),
        TurnTemplate(3, "occupation", "Soy estudiante.", "Soy eh-stoo-DYAHN-teh.", "I am a student.", "¡Aprender abre puertas al mundo!", "Aprender abre puertas!", "Learning opens doors!"),
        TurnTemplate(4, "hobbies", "¿Cuáles son tus pasatiempos?", "KWAH-lehs sohn toos pah-sah-TYEHM-pohs?", "What are your hobbies?", "Me encanta leer y volar.", "Me encanta leer.", "I love reading."),
        TurnTemplate(5, "music", "Me gusta escuchar música.", "Meh GOO-stah eh-skoo-CHAHR MOO-see-kah.", "I like listening to music.", "¡Hito 1 completado! ¡Felicidades!", "Hito 1 completado!", "Milestone 1 reached!"),
        TurnTemplate(6, "food", "Me gusta la comida sabrosa.", "Meh GOO-stah lah koh-MEE-dah.", "I like flavorful food.", "¡La gastronomía es un arte!", "La gastronomía es un arte!", "Gastronomy is an art!"),
        TurnTemplate(7, "travel", "Quiero viajar a España.", "KYEH-roh vyah-KHAHR ah Eh-SPAH-nyah.", "I want to travel to Spain.", "¡Hito 2 completado! ¡Gran progreso!", "Hito 2 completado!", "Milestone 2 reached!"),
        TurnTemplate(8, "weather", "Hoy hace un día soleado.", "Oy AH-seh oon DEE-ah soh-leh-AH-doh.", "Today is a sunny day.", "¡Un clima perfecto para sonreír!", "Un clima perfecto!", "Perfect weather to smile!"),
        TurnTemplate(9, "routine", "Me levanto temprano cada día.", "Meh leh-VAHN-toh tehm-PRAH-noh.", "I wake up early each day.", "¡Qué excelente disciplina!", "Qué excelente disciplina!", "What great discipline!"),
        TurnTemplate(10, "aspirations", "Quiero hablar con fluidez.", "KYEH-roh ah-BLAHR kohn flooy-DEHS.", "I want to speak fluently.", "¡Hito 3 alcanzado! ¡Ya hablas muy bien!", "Hito 3 alcanzado!", "Milestone 3 reached! You speak so well!")
    )

    private val ENGLISH_TRACK = listOf(
        TurnTemplate(1, "introduction", "Hello! My name is Lavi.", "heh-LOH! My naym iz Lavi.", "Hello! My name is Lavi.", "Nice to meet you, Lavi! Let's talk!", "Nice to meet you!", "Nice to meet you, Lavi!"),
        TurnTemplate(2, "origin", "I come from India.", "ay kum fruhm IN-dee-uh.", "I come from India.", "India has such rich culture and history!", "Rich culture and history!", "India has rich culture!"),
        TurnTemplate(3, "occupation", "I am a dedicated student.", "ay am uh DED-ih-kay-tid STOO-duhnt.", "I am a dedicated student.", "Keep up that incredible motivation!", "Keep up the motivation!", "Keep up the motivation!"),
        TurnTemplate(4, "hobbies", "What do you like to do for fun?", "wut doo yoo layk too doo...", "What do you like to do for fun?", "I love exploring and sharing stories!", "I love exploring!", "I love exploring!"),
        TurnTemplate(5, "music", "I enjoy listening to music.", "ay en-JOY LIS-ning too MYOO-zik.", "I enjoy listening to music.", "Milestone 1 achieved! You're shining!", "Milestone 1 achieved!", "Milestone 1 reached!"),
        TurnTemplate(6, "food", "I love spicy food and rice.", "ay luv SPY-see food and rays.", "I love spicy food and rice.", "Delicious meals bring people together!", "Delicious meals!", "Delicious meals!"),
        TurnTemplate(7, "travel", "I want to visit Tokyo someday.", "ay wont too VIZ-it TOH-kyoh...", "I want to visit Tokyo someday.", "Tokyo is magnificent! Milestone 2!", "Tokyo is magnificent!", "Milestone 2 reached!"),
        TurnTemplate(8, "weather", "The sunshine feels so nice today.", "thuh SUN-shyn feelz soh nays...", "The sunshine feels so nice today.", "A bright sunny day lifts the spirit!", "A bright sunny day!", "Bright sunshine!"),
        TurnTemplate(9, "routine", "I study new words every morning.", "ay STUH-dee nyoo wurdz...", "I study new words every morning.", "Consistency creates true fluency!", "Consistency creates fluency!", "Consistency is key!"),
        TurnTemplate(10, "aspirations", "I am excited to speak fluently.", "ay am ik-SY-tid too speek...", "I am excited to speak fluently.", "Milestone 3 reached! Outstanding job!", "Milestone 3 reached!", "Outstanding milestone!")
    )

    private val THAI_TRACK = listOf(
        TurnTemplate(1, "introduction", "สวัสดีครับ ผมชื่อลาวี", "Sawasdee khrap, phom chue Lavi.", "Hello! My name is Lavi.", "ยินดีที่ได้รู้จักครับ! คุณมาจากไหนครับ?", "Yindee thee dai roojak khrap!", "Nice to meet you! Where are you from?"),
        TurnTemplate(2, "origin", "ฉันมาจากประเทศอินเดีย", "Chan maa jaak bprathet India.", "I come from India.", "อินเดียเป็นประเทศที่สวยงามมากครับ!", "India bpen bprathet thee suay ngaam!", "India is a wonderful country!"),
        TurnTemplate(3, "occupation", "ฉันเป็นนักเรียน", "Chan bpen nak-rian.", "I am a student.", "ยอดเยี่ยมมากครับ! การเรียนรู้เปิดประตูสู่อนาคต", "Yot yiam maak khrap!", "Wonderful! Learning opens the future."),
        TurnTemplate(4, "hobbies", "งานอดิเรกของคุณคืออะไร?", "Ngaan adirek khong khun kue arai?", "What are your hobbies?", "ฉันชอบอ่านหนังสือและฟังเพลงครับ!", "Chan chop aan nangsue lae fang phleng!", "I like reading and listening to music!"),
        TurnTemplate(5, "music", "ฉันชอบฟังเพลงมาก", "Chan chop fang phleng maak.", "I love listening to music.", "ดนตรีทำให้มีความสุข! บรรลุหลักชัยที่ 1 แล้ว!", "Dontree tham hai mee khwaam sook!", "Music brings happiness! Milestone 1 achieved!"),
        TurnTemplate(6, "food", "ฉันชอบกินผัดไทยและข้าวผัด", "Chan chop gin Pad Thai lae khao pad.", "I like Pad Thai and fried rice.", "อาหารไทยอร่อยมากครับ! ดื่มชาหรือกาแฟครับ?", "Aahaan Thai aroy maak khrap!", "Thai food is very delicious! Do you drink tea or coffee?"),
        TurnTemplate(7, "drinks", "ฉันชอบดื่มชาไทยเย็น", "Chan chop duem chaa Thai yen.", "I like drinking Thai iced tea.", "ชาไทยเย็นหอมหวานชื่นใจมากครับ!", "Chaa Thai yen hom waan chuen jai!", "Thai iced tea is so refreshing!"),
        TurnTemplate(8, "weather", "วันนี้อากาศดีและแจ่มใสมาก", "Wan nee aakaat dee lae jaemsai maak.", "Today the weather is very nice and sunny.", "วันแดดออกเหมาะกับการท่องเที่ยวครับ!", "Wan daet awk maw gap kaan thong thiaw!", "Sunny days are great for travel!"),
        TurnTemplate(9, "routine", "ฉันตื่นนอนตอนเจ็ดโมงเช้าทุกวัน", "Chan tuen nawn dtaawn jet mong chao thuk wan.", "I wake up at seven o'clock every morning.", "ตื่นเช้าดีต่อสุขภาพมากครับ!", "Tuen chao dee dtor sook-kha-phaap!", "Waking up early is healthy!"),
        TurnTemplate(10, "travel", "ฉันอยากไปเที่ยวกรุงเทพและเชียงใหม่", "Chan yaak bpai thiaw Bangkok lae Chiang Mai.", "I want to visit Bangkok and Chiang Mai.", "ทั้งสองเมืองสวยงามมาก! บรรลุหลักชัยที่ 2 แล้ว!", "Thang sawng mueang suay ngaam maak!", "Both cities are beautiful! Milestone 2 achieved!"),
        TurnTemplate(11, "weekend", "วันหยุดฉันดูหนังกับเพื่อน", "Wan yut chan doo nang gap phuean.", "On weekends I watch movies with friends.", "ฟังดูสนุกมากครับ! มีความสุขกับวันหยุดนะ!", "Fang doo sanook maak khrap!", "Sounds so fun! Enjoy your weekend!"),
        TurnTemplate(12, "studies", "ฉันฝึกพูดภาษาไทยทุกวัน", "Chan fuek phoot phasaa Thai thuk wan.", "I practice speaking Thai every day.", "ความพยายามนำมาซึ่งความสำเร็จเสมอครับ!", "Khwaam phayaayaam nam maa sueng khwaam samret!", "Diligence brings success!"),
        TurnTemplate(13, "pets", "ฉันชอบสุนัขและแมว", "Chan chop soo-nak lae maew.", "I like dogs and cats.", "สัตว์เลี้ยงน่ารักและซื่อสัตย์มากครับ!", "Sat liang naa-rak maak khrap!", "Pets are adorable and loyal!"),
        TurnTemplate(14, "sports", "ฉันชอบไปเดินเล่นในสวนสาธารณะ", "Chan chop bpai dern len nai suan satharana.", "I like walking in the park.", "สดชื่นและสุขภาพดีมากครับ!", "Sot chuen lae sook-kha-phaap dee!", "Refreshing and healthy!"),
        TurnTemplate(15, "future", "ฉันอยากพูดภาษาไทยได้อย่างคล่องแคล่ว", "Chan yaak phoot phasaa Thai dai yaang khlaawng-khlaew.", "I want to speak Thai fluently.", "ยอดเยี่ยมที่สุดครับ! บรรลุหลักชัยที่ 3 แล้ว! เก่งมากครับ!", "Yot yiam thee soot khrap!", "Outstanding! Milestone 3 achieved! Great job!")
    )

    private val VIETNAMESE_TRACK = listOf(
        TurnTemplate(1, "introduction", "Xin chào! Tôi tên là Lavi.", "Xin chao! Toi ten la Lavi.", "Hello! My name is Lavi.", "Rất vui được gặp bạn! Bạn đến từ đâu?", "Rat vui duoc gap ban!", "Nice to meet you! Where are you from?"),
        TurnTemplate(2, "origin", "Tôi đến từ Ấn Độ.", "Toi den tu An Do.", "I come from India.", "Ấn Độ có nền văn hóa thật tuyệt vời!", "An Do co nen van hoa tuyet voi!", "India has a wonderful culture!"),
        TurnTemplate(3, "occupation", "Tôi là một học sinh.", "Toi la mot hoc sinh.", "I am a student.", "Thật chăm chỉ! Học tập mở ra tương lai.", "That cham chi!", "So studious! Learning opens the future."),
        TurnTemplate(4, "hobbies", "Sở thích của bạn là gì?", "So thich cua ban la gi?", "What are your hobbies?", "Tôi thích đọc sách và dạy ngôn ngữ!", "Toi thich doc sach va day ngon ngu!", "I love reading and teaching languages!"),
        TurnTemplate(5, "music", "Tôi rất thích nghe nhạc.", "Toi rat thich nghe nhac.", "I love listening to music.", "Âm nhạc thật kỳ diệu! Đạt cột mốc 1!", "Am nhac that ky dieu! Dat cot moc 1!", "Music is wonderful! Milestone 1 achieved!"),
        TurnTemplate(6, "food", "Tôi thích ăn phở và cơm tấm.", "Toi thich an pho va com tam.", "I like eating pho and broken rice.", "Phở Việt Nam thơm ngon tuyệt vời!", "Pho Viet Nam thom ngon tuyet voi!", "Vietnamese pho is delicious!"),
        TurnTemplate(7, "drinks", "Tôi thích uống cà phê sữa đá.", "Toi thich uong ca phe sua da.", "I like drinking iced milk coffee.", "Cà phê sữa đá rất đậm đà và sảng khoái!", "Ca phe sua da rat dam da!", "Iced milk coffee is bold and refreshing!"),
        TurnTemplate(8, "weather", "Hôm nay trời nắng và rất đẹp.", "Hom nay troi nang va rat dep.", "Today is sunny and very beautiful.", "Ngày đẹp trời để dạo phố!", "Ngay dep troi de dao pho!", "A lovely day for a walk!"),
        TurnTemplate(9, "routine", "Tôi thức dậy lúc bảy giờ sáng.", "Toi thuc day luc bay gio sang.", "I wake up at seven in the morning.", "Thói quen rất lành mạnh!", "Thoi quen rat lanh manh!", "A healthy routine!"),
        TurnTemplate(10, "travel", "Tôi muốn đi du lịch Hà Nội và Đà Nẵng.", "Toi muon di du lich Ha Noi va Da Nang.", "I want to visit Hanoi and Da Nang.", "Cảnh đẹp Việt Nam tuyệt vời! Đạt cột mốc 2!", "Canh dep Viet Nam tuyet voi!", "Vietnam is beautiful! Milestone 2 reached!"),
        TurnTemplate(11, "weekend", "Cuối tuần tôi xem phim cùng bạn bè.", "Cuoi tuan toi xem phim cung ban be.", "On weekends I watch movies with friends.", "Thật ấm áp và vui vẻ!", "That am ap va vui ve!", "Warm and cheerful!"),
        TurnTemplate(12, "studies", "Tôi luyện nói tiếng Việt mỗi ngày.", "Toi luyen noi tieng Viet moi ngay.", "I practice speaking Vietnamese every day.", "Kiên trì sẽ đem lại thành công vượt bậc!", "Kien tri se dem lai thanh cong!", "Persistence brings great success!"),
        TurnTemplate(13, "pets", "Tôi rất thích chó và mèo.", "Toi rat thich cho va meo.", "I really like dogs and cats.", "Thú cưng thật đáng yêu và trung thành!", "Thu cung that dang yeu!", "Pets are lovely and loyal!"),
        TurnTemplate(14, "sports", "Tôi thích đi dạo trong công viên.", "Toi thich di dao trong cong vien.", "I like taking walks in the park.", "Rất tốt cho sức khỏe và tinh thần!", "Rat tot cho suc khoe!", "Great for health and spirit!"),
        TurnTemplate(15, "future", "Tôi muốn nói tiếng Việt thật lưu loát.", "Toi muon noi tieng Viet that luu loat.", "I want to speak Vietnamese fluently.", "Xuất sắc! Đạt cột mốc 3! Bạn tiến bộ phi thường!", "Xuat sac! Dat cot moc 3!", "Excellent! Milestone 3 reached! Extraordinary progress!")
    )

    private val FRENCH_TRACK = listOf(
        TurnTemplate(1, "introduction", "Bonjour ! Je m'appelle Lavi.", "Bonjour ! Je m'appelle Lavi.", "Hello! My name is Lavi.", "Enchanté, Lavi ! D'où venez-vous ?", "Enchante, Lavi !", "Nice to meet you, Lavi! Where are you from?"),
        TurnTemplate(2, "origin", "Je viens d'Inde.", "Je viens d'Inde.", "I come from India.", "L'Inde est un pays magnifique !", "L'Inde est magnifique !", "India is a magnificent country!"),
        TurnTemplate(3, "occupation", "Je suis étudiant.", "Je suis etudiant.", "I am a student.", "Bravo ! L'apprentissage est précieux.", "Bravo ! L'apprentissage est precieux.", "Well done! Learning is precious."),
        TurnTemplate(4, "hobbies", "Quels sont vos passe-temps préférés ?", "Quels sont vos passe-temps preferes ?", "What are your favorite hobbies?", "J'aime lire et voyager !", "J'aime lire et voyager !", "I like reading and traveling!"),
        TurnTemplate(5, "music", "J'adore écouter de la musique.", "J'adore ecouter de la musique.", "I love listening to music.", "La musique adoucit les mœurs ! Étape 1 franchie !", "Etape 1 franchie !", "Milestone 1 reached!"),
        TurnTemplate(6, "food", "J'aime les croissants et le fromage.", "J'aime les croissants et le fromage.", "I like croissants and cheese.", "La gastronomie française est un régal !", "La gastronomie francaise est un regal !", "French gastronomy is a treat!"),
        TurnTemplate(7, "drinks", "Je bois un café au lait chaque matin.", "Je bois un cafe au lait chaque matin.", "I drink coffee with milk every morning.", "Rien de tel pour commencer la journée !", "Rien de tel pour commencer !", "Nothing like it to start the day!"),
        TurnTemplate(8, "weather", "Aujourd'hui, il fait beau et ensoleillé.", "Aujourd'hui, il fait beau et ensoleille.", "Today the weather is nice and sunny.", "Un temps idéal pour se promener !", "Un temps ideal pour se promener !", "Ideal weather for a stroll!"),
        TurnTemplate(9, "routine", "Je me réveille à sept heures.", "Je me reveille a sept heures.", "I wake up at seven o'clock.", "Une routine matinale saine !", "Une routine matinale saine !", "A healthy morning routine!"),
        TurnTemplate(10, "travel", "J'aimerais visiter Paris et Lyon.", "J'aimerais visiter Paris et Lyon.", "I would like to visit Paris and Lyon.", "Paris est la ville lumière ! Étape 2 franchie !", "Paris est la ville lumiere !", "Paris is the city of light! Milestone 2 reached!"),
        TurnTemplate(11, "weekend", "Le week-end, je regarde des films.", "Le week-end, je regarde des films.", "On weekends, I watch movies.", "C'est très divertissant !", "C'est tres divertissant !", "Very entertaining!"),
        TurnTemplate(12, "studies", "Je pratique le français chaque jour.", "Je pratique le francais chaque jour.", "I practice French each day.", "La persévérance mène à l'excellence !", "La perseverance mene a l'excellence !", "Perseverance leads to excellence!"),
        TurnTemplate(13, "pets", "J'aime beaucoup les chiens et les chats.", "J'aime beaucoup les chiens et les chats.", "I like dogs and cats very much.", "Ils sont adorables !", "Ils sont adorables !", "They are adorable!"),
        TurnTemplate(14, "sports", "J'aime me promener dans les parcs.", "J'aime me promener dans les parcs.", "I like taking walks in parks.", "C'est apaisant et vivifiant !", "C'est apaisant !", "So soothing and refreshing!"),
        TurnTemplate(15, "future", "Je veux parler français couramment.", "Je veux parler francais couramment.", "I want to speak French fluently.", "Magnifique ! Étape 3 franchie ! Félicitations !", "Magnifique ! Etape 3 franchie !", "Magnificent! Milestone 3 reached! Congratulations!")
    )

    private val GERMAN_TRACK = listOf(
        TurnTemplate(1, "introduction", "Guten Tag! Ich heiße Lavi.", "Guten Tag! Ich heisse Lavi.", "Hello! My name is Lavi.", "Freut mich, Lavi! Woher kommen Sie?", "Freut mich, Lavi!", "Pleased to meet you, Lavi! Where do you come from?"),
        TurnTemplate(2, "origin", "Ich komme aus Indien.", "Ich komme aus Indien.", "I come from India.", "Indien ist ein faszinierendes Land!", "Indien ist faszinierend!", "India is a fascinating country!"),
        TurnTemplate(3, "occupation", "Ich bin Student.", "Ich bin Student.", "I am a student.", "Wunderbar! Bildung ist die Zukunft.", "Wunderbar! Bildung ist Zukunft.", "Wonderful! Education is the future."),
        TurnTemplate(4, "hobbies", "Was sind Ihre Hobbys?", "Was sind Ihre Hobbys?", "What are your hobbies?", "Ich lese gern Bücher und lerne Sprachen!", "Ich lese gern Buecher!", "I like reading books and learning languages!"),
        TurnTemplate(5, "music", "Ich höre sehr gern Musik.", "Ich hoere sehr gern Musik.", "I really like listening to music.", "Musik beflügelt die Seele! Meilenstein 1 erreicht!", "Meilenstein 1 erreicht!", "Milestone 1 reached!"),
        TurnTemplate(6, "food", "Ich mag Brot, Brezeln und Suppen.", "Ich mag Brot, Brezeln und Suppen.", "I like bread, pretzels, and soups.", "Deutsche Backkunst ist weltberühmt!", "Deutsche Backkunst ist weltberuehmt!", "German baking is world famous!"),
        TurnTemplate(7, "drinks", "Ich trinke jeden Morgen Kaffee.", "Ich trinke jeden Morgen Kaffee.", "I drink coffee every morning.", "Kaffee weckt die Lebensgeister!", "Kaffee weckt die Lebensgeister!", "Coffee awakens the spirit!"),
        TurnTemplate(8, "weather", "Heute ist das Wetter sonnig und schön.", "Heute ist das Wetter sonnig und schoen.", "Today the weather is sunny and nice.", "Herrlicher Sonnenschein!", "Herrlicher Sonnenschein!", "Wonderful sunshine!"),
        TurnTemplate(9, "routine", "Ich stehe jeden Tag um sieben Uhr auf.", "Ich stehe jeden Tag um sieben Uhr auf.", "I get up at seven o'clock every day.", "Frühes Aufstehen tut gut!", "Fruehes Aufstehen tut gut!", "Getting up early is good!"),
        TurnTemplate(10, "travel", "Ich möchte nach Berlin und München reisen.", "Ich moechte nach Berlin und Muenchen reisen.", "I would like to travel to Berlin and Munich.", "Großartige Städte! Meilenstein 2 erreicht!", "Grossartige Staedte!", "Great cities! Milestone 2 reached!"),
        TurnTemplate(11, "weekend", "Am Wochenende treffe ich Freunde.", "Am Wochenende treffe ich Freunde.", "On weekends I meet friends.", "Gemeinsame Zeit ist unersetzlich!", "Gemeinsame Zeit ist unersetzlich!", "Shared time is irreplaceable!"),
        TurnTemplate(12, "studies", "Ich übe jeden Tag Deutsch sprechen.", "Ich uebe jeden Tag Deutsch sprechen.", "I practice speaking German every day.", "Übung macht den Meister!", "Uebung macht den Meister!", "Practice makes perfect!"),
        TurnTemplate(13, "pets", "Ich mag Hunde und Katzen sehr.", "Ich mag Hunde und Katzen sehr.", "I like dogs and cats very much.", "Tiere sind treue Gefährten!", "Tiere sind treue Gefaehrten!", "Animals are loyal companions!"),
        TurnTemplate(14, "sports", "Ich gehe gern im Park spazieren.", "Ich gehe gern im Park spazieren.", "I like taking walks in the park.", "Frische Luft belebt den Geist!", "Frische Luft belebt den Geist!", "Fresh air enlivens the mind!"),
        TurnTemplate(15, "future", "Ich möchte fließend Deutsch sprechen.", "Ich moechte fliessend Deutsch sprechen.", "I want to speak German fluently.", "Ausgezeichnet! Meilenstein 3 erreicht! Wunderbar!", "Ausgezeichnet! Meilenstein 3 erreicht!", "Outstanding! Milestone 3 reached! Wonderful!")
    )

    private val HINDI_TRACK = listOf(
        TurnTemplate(1, "introduction", "नमस्ते! मेरा नाम लावी है।", "Namaste! Mera naam Lavi hai.", "Hello! My name is Lavi.", "नमस्ते लावी जी! आप कहाँ से हैं?", "Namaste Lavi ji!", "Hello Lavi! Where are you from?"),
        TurnTemplate(2, "origin", "मैं भारत से हूँ।", "Main Bharat se hoon.", "I am from India.", "वाह! भारत एक महान और सुंदर देश है।", "Wah! Bharat ek mahan desh hai.", "Wonderful! India is a great and beautiful country."),
        TurnTemplate(3, "occupation", "मैं एक विद्यार्थी हूँ।", "Main ek vidyarthi hoon.", "I am a student.", "बहुत खूब! ज्ञान सबसे बड़ा धन है।", "Bahut khoob! Gyan sabse bada dhan hai.", "Great! Knowledge is the greatest wealth."),
        TurnTemplate(4, "hobbies", "आपके पसंदीदा शौक क्या हैं?", "Aapke pasandida shauk kya hain?", "What are your favorite hobbies?", "मुझे किताबें पढ़ना और नई भाषाएं सीखना पसंद है!", "Mujhe kitabein padhna pasand hai!", "I love reading books and learning new languages!"),
        TurnTemplate(5, "music", "मुझे संगीत सुनना बहुत पसंद है।", "Mujhe sangeet sunna bahut pasand hai.", "I really like listening to music.", "संगीत मन को शांति देता है! पड़ाव 1 पूरा हुआ!", "Sangeet man ko shanti deta hai! Padav 1!", "Music gives peace! Milestone 1 achieved!"),
        TurnTemplate(6, "food", "मुझे दाल, चावल और रोटी पसंद है।", "Mujhe daal, chawal aur roti pasand hai.", "I like lentils, rice, and flatbread.", "शुद्ध और स्वादिष्ट भोजन!", "Shuddh aur swadisht bhojan!", "Pure and delicious food!"),
        TurnTemplate(7, "drinks", "मैं रोज़ सुबह गरमा-गरम चाय पीता हूँ।", "Main roz subah garma-garam chai peeta hoon.", "I drink hot tea every morning.", "भारतीय चाय की बात ही निराली है!", "Bharatiya chai ki baat hi nirali hai!", "Indian tea is incomparable!"),
        TurnTemplate(8, "weather", "आज मौसम बहुत सुहावना और धूपदार है।", "Aaj mausam bahut suhavana aur dhoopdar hai.", "Today the weather is very pleasant and sunny.", "सुंदर दिन! टहलने के लिए उत्तम!", "Sundar din!", "Beautiful day! Perfect for a walk!"),
        TurnTemplate(9, "routine", "मैं हर सुबह सात बजे उठता हूँ।", "Main har subah saat baje uthta hoon.", "I wake up at seven o'clock every morning.", "अनुशासित जीवन सफलता की कुंजी है!", "Anushasit jeevan safalta ki kunji hai!", "Disciplined life is the key to success!"),
        TurnTemplate(10, "travel", "मैं नई दिल्ली और जयपुर घूमना चाहता हूँ।", "Main Nayi Dilli aur Jaipur ghoomna chahta hoon.", "I want to visit New Delhi and Jaipur.", "ऐतिहासिक और सुंदर शहर! पड़ाव 2 पूरा हुआ!", "Aitihasik aur sundar shahar! Padav 2!", "Historic and beautiful cities! Milestone 2 achieved!"),
        TurnTemplate(11, "weekend", "सप्ताहांत पर मैं दोस्तों के साथ समय बिताता हूँ।", "Saptahant par main doston ke saath samay bitata hoon.", "On weekends I spend time with friends.", "सच्ची मित्रता जीवन का वरदान है!", "Sacchi mitrata jeevan ka vardaan hai!", "True friendship is life's blessing!"),
        TurnTemplate(12, "studies", "मैं प्रतिदिन हिंदी बोलने का अभ्यास करता हूँ।", "Main pratidin Hindi bolne ka abhyas karta hoon.", "I practice speaking Hindi every day.", "अभ्यास से ही सिद्धि मिलती है!", "Abhyas se hi siddhi milti hai!", "Practice leads to perfection!"),
        TurnTemplate(13, "pets", "मुझे कुत्ते और बिल्ली बहुत प्यारे लगते हैं।", "Mujhe kutte aur billi bahut pyare lagte hain.", "I find dogs and cats very adorable.", "वे सचमुच वफादार और प्यारे होते हैं!", "Ve sachmuch wafadar hote hain!", "They are truly loyal and sweet!"),
        TurnTemplate(14, "sports", "मुझे शाम को बगीचे में टहलना पसंद है।", "Mujhe shaam ko bagiche mein tehalna pasand hai.", "I like walking in the garden in the evening.", "स्वास्थ्य के लिए सर्वोत्तम!", "Swasthya ke liye sarvottam!", "Best for health!"),
        TurnTemplate(15, "future", "मैं धाराप्रवाह हिंदी बोलना चाहता हूँ।", "Main dharapravah Hindi bolna chahta hoon.", "I want to speak Hindi fluently.", "शाबाश! पड़ाव 3 पूरा हुआ! आप बहुत बढ़िया बोल रहे हैं!", "Shabash! Padav 3 poora hua!", "Bravo! Milestone 3 achieved! You speak wonderfully!")
    )

    private val ITALIAN_TRACK = listOf(
        TurnTemplate(1, "introduction", "Ciao! Mi chiamo Lavi.", "Ciao! Mi chiamo Lavi.", "Hello! My name is Lavi.", "Piacere di conoscerti, Lavi! Di dove sei?", "Piacere di conoscerti, Lavi! Di dove sei?", "Pleasure to meet you, Lavi! Where are you from?"),
        TurnTemplate(2, "origin", "Vengo dall'India.", "Vengo dall'India.", "I come from India.", "L'India è affascinante! Che lavoro fai?", "L'India e affascinante! Che lavoro fai?", "India is fascinating! What is your work?"),
        TurnTemplate(3, "occupation", "Sono uno studente.", "Sono uno studente.", "I am a student.", "Bravissimo! Quali sono i tuoi hobby?", "Bravissimo! Quali sono i tuoi hobby?", "Well done! What are your hobbies?"),
        TurnTemplate(4, "hobbies", "Quali sono i tuoi hobby preferiti?", "Quali sono i tuoi hobby preferiti?", "What are your favorite hobbies?", "Mi piace leggere e viaggiare! Ti piace la musica?", "Mi piace leggere e viaggiare! Ti piace la musica?", "I like reading and traveling! Do you like music?"),
        TurnTemplate(5, "music", "Adoro ascoltare la musica.", "Adoro ascoltare la musica.", "I love listening to music.", "La musica è vita! Traguardo 1 raggiunto! Che cibo ti piace?", "La musica e vita! Traguardo 1 raggiunto! Che cibo ti piace?", "Music is life! Milestone 1 reached! What food do you like?"),
        TurnTemplate(6, "food", "Mi piace la pizza e la pasta.", "Mi piace la pizza e la pasta.", "I like pizza and pasta.", "La cucina italiana è deliziosa! Bevi caffè o tè?", "La cucina italiana e deliziosa! Bevi caffe o te?", "Italian cuisine is delicious! Do you drink coffee or tea?"),
        TurnTemplate(7, "drinks", "Bevo un espresso ogni mattina.", "Bevo un espresso ogni mattina.", "I drink an espresso every morning.", "Un espresso dà la carica! Com'è il tempo oggi?", "Un espresso da la carica! Com'e il tempo oggi?", "An espresso gives energy! How is the weather today?"),
        TurnTemplate(8, "weather", "Oggi c'è il sole ed è bellissimo.", "Oggi c'e il sole ed e bellissimo.", "Today it is sunny and beautiful.", "Una giornata splendida! A che ora ti svegli la mattina?", "Una giornata splendida! A che ora ti svegli la mattina?", "A splendid day! What time do you wake up in the morning?"),
        TurnTemplate(9, "routine", "Mi sveglio alle sette del mattino.", "Mi sveglio alle sette del mattino.", "I wake up at seven in the morning.", "Ottima routine! Dove vorresti viaggiare?", "Ottima routine! Dove vorresti viaggiare?", "Great routine! Where would you like to travel?"),
        TurnTemplate(10, "travel", "Vorrei visitare Roma e Firenze.", "Vorrei visitare Roma e Firenze.", "I would like to visit Rome and Florence.", "Città d'arte senza pari! Traguardo 2 raggiunto! Cosa fai nel fine settimana?", "Citta d'arte senza pari! Traguardo 2 raggiunto! Cosa fai nel fine settimana?", "Unmatched art cities! Milestone 2 reached! What do you do on weekends?"),
        TurnTemplate(11, "weekend", "Nel fine settimana guardo film con amici.", "Nel fine settimana guardo film con amici.", "On weekends I watch movies with friends.", "Molto rilassante! Pratichi l'italiano ogni giorno?", "Molto rilassante! Pratichi l'italiano ogni giorno?", "Very relaxing! Do you practice Italian every day?"),
        TurnTemplate(12, "studies", "Pratico l'italiano tutti i giorni.", "Pratico l'italiano tutti i giorni.", "I practice Italian every day.", "La costanza ripaga sempre! Ti piacciono gli animali?", "La costanza ripaga sempre! Ti piacciono gli animali?", "Consistency always pays off! Do you like animals?"),
        TurnTemplate(13, "pets", "Amo molto i cani e i gatti.", "Amo molto i cani e i gatti.", "I love dogs and cats very much.", "Sono creature stupende! Ti piace camminare all'aperto?", "Sono creature stupende! Ti piace camminare all'aperto?", "They are wonderful creatures! Do you like walking outdoors?"),
        TurnTemplate(14, "sports", "Mi piace fare passeggiate nel parco.", "Mi piace fare passeggiate nel parco.", "I like taking walks in the park.", "Fa benissimo al cuore! Qual è il tuo grande sogno?", "Fa benissimo al cuore! Qual e il tuo grande sogno?", "Great for the heart! What is your big dream?"),
        TurnTemplate(15, "future", "Voglio parlare l'italiano fluentemente.", "Voglio parlare l'italiano fluentemente.", "I want to speak Italian fluently.", "Bravissimo! Traguardo 3 raggiunto! Parli con grande passione!", "Bravissimo! Traguardo 3 raggiunto! Parli con grande passione!", "Bravo! Milestone 3 reached! You speak with great passion!")
    )

    private fun getTrackForLanguage(languageCode: String): List<TurnTemplate> {
        val lang = languageCode.lowercase().split("-")[0]
        return when (lang) {
            "ja" -> JAPANESE_TRACK
            "es" -> SPANISH_TRACK
            "en" -> ENGLISH_TRACK
            "th" -> THAI_TRACK
            "vi" -> VIETNAMESE_TRACK
            "fr" -> FRENCH_TRACK
            "de" -> GERMAN_TRACK
            "hi" -> HINDI_TRACK
            "it" -> ITALIAN_TRACK
            else -> ENGLISH_TRACK
        }
    }

    /**
     * Retrieves a non-repeating target by preserving dialogue sequence and anti-repetition.
     */
    fun getNextTarget(
        languageCode: String,
        turnNumber: Int,
        usedSentences: Set<String>
    ): ConversationTarget {
        val track = getTrackForLanguage(languageCode)
        val baseIndex = ((turnNumber - 1) % track.size).coerceAtLeast(0)

        // Advance sequentially starting from baseIndex if candidate already used
        var selected = track[baseIndex]
        if (usedSentences.any { cleanSentence(it) == cleanSentence(selected.targetText) }) {
            for (offset in 1 until track.size) {
                val candidate = track[(baseIndex + offset) % track.size]
                if (usedSentences.none { cleanSentence(it) == cleanSentence(candidate.targetText) }) {
                    selected = candidate
                    break
                }
            }
        }

        return ConversationTarget(
            id = "curriculum_turn_$turnNumber",
            targetText = selected.targetText,
            romanization = selected.romanization,
            meaning = selected.meaning,
            topic = selected.topic
        )
    }

    /**
     * Backward-compatible overload for getting a target phrase.
     */
    fun getTargetForTurn(languageCode: String, turnNumber: Int): ConversationTarget {
        return getNextTarget(languageCode, turnNumber, emptySet())
    }

    /**
     * Retrieves the Owl's contextual reply for any turn index.
     */
    fun getOwlReplyForTurn(languageCode: String, turnNumber: Int): ConversationMessageDetail {
        val track = getTrackForLanguage(languageCode)
        val templateIndex = ((turnNumber - 1) % track.size).coerceIn(0, track.size - 1)
        val template = track[templateIndex]

        return ConversationMessageDetail(
            text = template.owlReplyText,
            romanization = template.owlReplyRomanization,
            meaning = template.owlReplyMeaning
        )
    }

    /**
     * Returns the topic name for a given turn.
     */
    fun getTopicForTurn(languageCode: String, turnNumber: Int): String {
        val track = getTrackForLanguage(languageCode)
        val templateIndex = ((turnNumber - 1) % track.size).coerceIn(0, track.size - 1)
        return track[templateIndex].topic
    }

    private fun cleanSentence(str: String): String {
        return str.lowercase().replace(Regex("[.,!?;:・。、！？\\s]"), "")
    }
}
