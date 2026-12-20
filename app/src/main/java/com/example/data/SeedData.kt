package com.example.data

object SeedData {
    private val now = System.currentTimeMillis()
    private const val HOUR = 3_600_000L
    private const val DAY = 24 * HOUR

    val defaultProfile = WriterProfileEntity(
        id = 1,
        displayName = "Areeba Siddiqui",
        penName = "سحر",
        bio = "Bilingual storyteller weaving midnight ghazals in Urdu and intimate short fiction in English.",
        preferredLanguage = "BOTH",
        specialty = "Poet & Storyteller"
    )

    val prompts: List<PromptEntity> = listOf(
        PromptEntity(
            id = 1L,
            titleEn = "Letters Left at Dusk",
            titleUr = "شام کے نام ادھورے خط",
            descriptionEn = "Write a poem, ghazal, or short story centered around a message written just as the sky turns amber — one that may or may not ever be delivered.",
            descriptionUr = "شام ڈھلنے کے لمحے لکھے گئے کسی ایسے خط، پیغام یا شعر کو موضوع بنائیں جو شاید کبھی منزل تک نہ پہنچ سکا ہو۔",
            genreId = Genre.GHAZAL.id,
            languageCode = WriteLanguage.URDU.code,
            targetGuide = "5 couplets or 350 words",
            isFeatured = true,
            deadlineLabel = "Featured Arena"
        ),
        PromptEntity(
            id = 2L,
            titleEn = "The Last Train from Old City",
            titleUr = "پرانے شہر کی آخری گاڑی",
            descriptionEn = "Two strangers share a quiet bench before midnight departure. Capture their unspoken worlds in prose or dialogue.",
            descriptionUr = "رات گئے آخری گاڑی کے انتظار میں دو اجنبی ایک ہی بینچ پر بیٹھے ہیں۔ ان کی خاموشی اور کہانی کو افسانے یا مکالمے میں ڈھالیں۔",
            genreId = Genre.SHORT_STORY.id,
            languageCode = WriteLanguage.ENGLISH.code,
            targetGuide = "200–600 words",
            isFeatured = false,
            deadlineLabel = "Open Challenge"
        ),
        PromptEntity(
            id = 3L,
            titleEn = "Rain on Tin Roofs",
            titleUr = "بارش اور کچے آنگن کی خوشبو",
            descriptionEn = "Invoke nostalgia, monsoon tea, childhood courtyards, and the quiet solace of rain in any poetic form.",
            descriptionUr = "پہلی بارش، مٹی کی خوشبو اور پرانی یادوں کو کسی خوبصورت نظم یا خاکے میں قید کریں۔",
            genreId = Genre.NAZM.id,
            languageCode = WriteLanguage.URDU.code,
            targetGuide = "Free verse or 4 stanzas",
            isFeatured = false,
            deadlineLabel = "Mushaira Theme"
        ),
        PromptEntity(
            id = 4L,
            titleEn = "Unlearning Silence",
            titleUr = "خاموشی کی زبان",
            descriptionEn = "A reflective essay or micro-fiction about the exact moment you found your voice on the page.",
            descriptionUr = "اس لمحے پر مضمون یا مختصر تحریر لکھیں جب قلم نے آپ کی خاموشی کو آواز دی۔",
            genreId = Genre.ESSAY.id,
            languageCode = WriteLanguage.ENGLISH.code,
            targetGuide = "300–500 words",
            isFeatured = false,
            deadlineLabel = "Editorial Pick"
        )
    )

    val pieces: List<WritingPieceEntity> = listOf(
        WritingPieceEntity(
            id = 1L,
            title = "شام کے آنگن میں چراغ",
            body = "ہم نے کاغذ پہ تری یاد کے سائے رکھے\nشام ڈھلتے ہی اندھیروں میں چراغے رکھے\n\nگفتگو تھی نہ کوئی وعدۂ فردا باقی\nپھر بھی پلکوں پہ اسی نام کے موتی رکھے\n\nشہرِ خاموش میں آواز کہاں ٹھہرے گی\nہم نے دل میں کئی ٹوٹے ہوئے نغمے رکھے\n\nکوئی پوچھے تو کہیں صرف ہوا گزری ہے\nاپنے دامن میں سمٹتے ہوئے شعلے رکھے\n\nوقت کے ریت پہ لکھا تھا جسے کل ہم نے\nآج اس حرف کو آنکھوں میں بسا کے رکھے",
            authorName = "Hamza Tariq",
            authorPenName = "صادق",
            languageCode = WriteLanguage.URDU.code,
            genreId = Genre.GHAZAL.id,
            moodTag = "شام • یادیں",
            promptId = 1L,
            isBookmarked = true,
            applauseCount = 148,
            commentsCount = 2,
            readTimeMinutes = 2,
            createdAt = now - 2 * HOUR,
            updatedAt = now - 2 * HOUR
        ),
        WritingPieceEntity(
            id = 2L,
            title = "The Brass Kettle on Platform Four",
            body = "Every winter, when fog swallowed the arches of the old railway station, Raza opened his wooden cart exactly ten minutes before the Lahore night train exhaled its first whistle.\n\nHe did not sell tea merely to keep passengers warm. He sold small pauses in hurried lives. Cardamom rose with the steam, softening the edges of farewells between brothers, softening the silence of students leaving home with trunks heavier than their courage.\n\nThat evening, a woman in a muted green shawl asked for two cups and placed one on the empty seat beside her. \"In case someone remembers they still owe me an apology,\" she murmured, watching the golden lamp glow across the tracks.\n\nRaza smiled, wiped the rim of his brass kettle, and poured the second cup a little fuller than usual. Some letters never fit inside envelopes; they wait instead inside the warmth of a quiet table.",
            authorName = "Zainab Malik",
            authorPenName = "Zeen",
            languageCode = WriteLanguage.ENGLISH.code,
            genreId = Genre.SHORT_STORY.id,
            moodTag = "Nostalgia",
            promptId = 2L,
            isBookmarked = false,
            applauseCount = 96,
            commentsCount = 1,
            readTimeMinutes = 2,
            createdAt = now - 5 * HOUR,
            updatedAt = now - 5 * HOUR
        ),
        WritingPieceEntity(
            id = 3L,
            title = "خالی کرسی اور ادھوری چائے",
            body = "ابا کی پرانی لکڑی کی کرسی آج بھی برآمدے کے اسی کونے میں رکھی تھی جہاں دوپہر کی دھوپ دیوار سے پھسل کر اترتی تھی۔ سال گزر گئے، گھر کے پردے بدل گئے، صحن میں نئے گملے رکھ دیے گئے، مگر اس کرسی پر بیٹھنے کی ہمت کسی کو نہ ہوئی۔\n\nشام کی بارش جب ٹین کے چھجے پر بوندوں کا ساز بجانے لگی تو میں نے بے خیالی میں دو کپ چائے بنا لی۔ میز پر رکھ کر جب مڑ کر دیکھا تو دل کی دہلیز پر ایک عجیب سی خاموشی کھڑی تھی۔\n\nپھر میں نے ایک کپ اس کرسی کے ساتھ رکھ دیا اور خود پرانے رجسٹر کے صفحے پلٹنے لگا۔ شاید کچھ رشتے وقت کی قید سے آزاد ہوتے ہیں — وہ آوازوں میں نہیں، گھروں کی خاموش روشنی میں زندہ رہتے ہیں۔",
            authorName = "Nadia Qureshi",
            authorPenName = "ندا",
            languageCode = WriteLanguage.URDU.code,
            genreId = Genre.AFSANA.id,
            moodTag = "یادیں • بارش",
            promptId = 3L,
            isBookmarked = true,
            applauseCount = 212,
            commentsCount = 1,
            readTimeMinutes = 2,
            createdAt = now - 9 * HOUR,
            updatedAt = now - 9 * HOUR
        ),
        WritingPieceEntity(
            id = 4L,
            title = "Cartography of Quiet Hours",
            body = "Between 4:30 and 5:45 in the morning, the city forgets to perform.\n\nNo neon signs shout for urgency. No traffic argues over borrowed seconds. It is the only hour when ink behaves like honesty — spilling slowly without worrying who is reading over your shoulder.\n\nWriters often chase grand plots, thunderous metaphors, and distant cities. Yet the sentences readers fold carefully inside their pockets are usually born in tiny, unhurried rooms: a half-lit kitchen, a bus window streaked with rain, a terrace smelling of jasmine and damp stone.\n\nWrite from the quiet hours first. The loud world can wait until sunrise.",
            authorName = "Daniel Farooq",
            authorPenName = "D.F.",
            languageCode = WriteLanguage.ENGLISH.code,
            genreId = Genre.ESSAY.id,
            moodTag = "Craft",
            promptId = 4L,
            applauseCount = 74,
            commentsCount = 0,
            readTimeMinutes = 1,
            createdAt = now - 1 * DAY,
            updatedAt = now - 1 * DAY
        ),
        WritingPieceEntity(
            id = 5L,
            title = "بارش کا پہلا وعدہ",
            body = "بادلوں نے شہر کی پیشانی پہ دستک دی\nسوکھے پتوں نے ہوا کے گیت دہرائے\n\nاک پرانا خط کھلا میز کے کونے پہ تھا\nپہلی بوندیں گر گئیں تو لفظ مسکرائے\n\nچائے کی بھاپ میں گھلتی رہی شامِ خنک\nہم نے خاموشی سے اپنے خواب سلجھائے",
            authorName = "Bilal Ahmed",
            authorPenName = "خواب",
            languageCode = WriteLanguage.URDU.code,
            genreId = Genre.NAZM.id,
            moodTag = "موسمِ برسات",
            promptId = 3L,
            applauseCount = 121,
            commentsCount = 0,
            readTimeMinutes = 1,
            createdAt = now - 1 * DAY - 6 * HOUR,
            updatedAt = now - 1 * DAY - 6 * HOUR
        ),
        WritingPieceEntity(
            id = 6L,
            title = "The Lantern Maker's Daughter",
            body = "He measured grief in broken panes of amber glass, cutting away the jagged corners until candlelight could pass through without hurting anyone's eyes.",
            authorName = "Sana Mir",
            authorPenName = "Sana",
            languageCode = WriteLanguage.ENGLISH.code,
            genreId = Genre.MICRO_FICTION.id,
            moodTag = "Hope",
            applauseCount = 183,
            commentsCount = 1,
            readTimeMinutes = 1,
            createdAt = now - 2 * DAY,
            updatedAt = now - 2 * DAY
        ),
        WritingPieceEntity(
            id = 7L,
            title = "مکالمہ: دو کتاب فروش",
            body = "پہلا کتاب فروش: یہ پرانے ناول اب کوئی نہیں خریدتا، لوگ اسکرینوں میں گم ہیں۔\n\nدوسرا کتاب فروش: خریدتا ہے، بس اس کے پاس آنے کا بہانہ دیر سے ملتا ہے۔ دیکھو، کل ایک لڑکا یہی بوسیدہ کتاب تین بار پلٹ کر گیا تھا۔\n\nپہلا کتاب فروش: تو پھر قیمت کم کر دو۔\n\nدوسرا کتاب فروش: قیمت نہیں، صبر بڑھانا پڑتا ہے۔ اچھی کتاب ہمیشہ اپنے قاری کا انتظار خود کرتی ہے۔",
            authorName = "Usman Raza",
            authorPenName = "رفعت",
            languageCode = WriteLanguage.URDU.code,
            genreId = Genre.SCRIPT.id,
            moodTag = "ادب • مکالمہ",
            applauseCount = 89,
            commentsCount = 0,
            readTimeMinutes = 1,
            createdAt = now - 2 * DAY - 8 * HOUR,
            updatedAt = now - 2 * DAY - 8 * HOUR
        ),
        WritingPieceEntity(
            id = 8L,
            title = "Postcards from Hunza in October",
            body = "October arrives in the valley not as a quiet transition, but as a painted declaration. Poplars turn luminous amber along stone walls, while glacier rivers keep their turquoise calm.\n\nAt an unnamed wooden teashop above the terrace fields, a retired teacher sketched the mountain ridge on the back of a receipt. \"Every ridge remembers a different season,\" he said, \"just like every traveler carries home a different silence.\"",
            authorName = "Ayesha Rehman",
            authorPenName = "Wanderer",
            languageCode = WriteLanguage.ENGLISH.code,
            genreId = Genre.TRAVELOGUE.id,
            moodTag = "Mountains",
            applauseCount = 109,
            commentsCount = 0,
            readTimeMinutes = 1,
            createdAt = now - 3 * DAY,
            updatedAt = now - 3 * DAY
        ),
        WritingPieceEntity(
            id = 9L,
            title = "لفظوں کی طاقت",
            body = "لفظ صرف کاغذ پر لکیریں نہیں ہوتے — کبھی یہ کسی ٹوٹے ہوئے دل کی مرہم بن جاتے ہیں، اور کبھی صدیوں کے اندھیروں میں ایک چھوٹا سا چراغ۔",
            authorName = "Mariam Khalid",
            authorPenName = "نور",
            languageCode = WriteLanguage.URDU.code,
            genreId = Genre.QUOTES.id,
            moodTag = "حکمت",
            applauseCount = 264,
            commentsCount = 0,
            readTimeMinutes = 1,
            createdAt = now - 4 * DAY,
            updatedAt = now - 4 * DAY
        ),
        WritingPieceEntity(
            id = 10L,
            title = "Two Languages, One Heartbeat",
            body = "People often ask whether I think in Urdu or in English when I sit down to write. The honest answer is neither — I think in images first: the warmth of clay cups, the hush before thunder, the stubbornness of winter light.\n\nOnly later do the words arrive. Some memories refuse to fit neatly inside one alphabet, so Urdu lends them longing while English lends them stillness. Together, they feel like coming home through two doors of the same house.",
            authorName = "Areeba Siddiqui",
            authorPenName = "سحر",
            languageCode = WriteLanguage.ENGLISH.code,
            genreId = Genre.ARTICLE.id,
            moodTag = "Bilingual",
            isUserCreated = true,
            promptId = 4L,
            applauseCount = 67,
            commentsCount = 0,
            readTimeMinutes = 1,
            createdAt = now - 12 * HOUR,
            updatedAt = now - 12 * HOUR
        ),
        WritingPieceEntity(
            id = 11L,
            title = "آدھی رات کی نظم (مسودہ)",
            body = "ستارے جب کھڑکی کے شیشے پہ اتر آئیں\nتو دل کی پرانی کتاب کا اک صفحہ کھول لینا…\n\n(اگلا بند ابھی لکھنا ہے)",
            authorName = "Areeba Siddiqui",
            authorPenName = "سحر",
            languageCode = WriteLanguage.URDU.code,
            genreId = Genre.POETRY.id,
            moodTag = "رات",
            isDraft = true,
            isUserCreated = true,
            applauseCount = 0,
            commentsCount = 0,
            readTimeMinutes = 1,
            createdAt = now - 3 * HOUR,
            updatedAt = now - 3 * HOUR
        )
    )

    val comments: List<CommentEntity> = listOf(
        CommentEntity(
            id = 1L,
            pieceId = 1L,
            authorName = "Sana Mir",
            authorPenName = "Sana",
            content = "واہ! مقطع نے دل چھو لیا۔ نہایت خوبصورت ردیف اور روانی۔",
            isUrdu = true,
            createdAt = now - HOUR
        ),
        CommentEntity(
            id = 2L,
            pieceId = 1L,
            authorName = "Daniel Farooq",
            authorPenName = "D.F.",
            content = "The imagery of dusk lamps lingering on paper is unforgettable.",
            isUrdu = false,
            createdAt = now - 30 * 60_000L
        ),
        CommentEntity(
            id = 3L,
            pieceId = 2L,
            authorName = "Ayesha Rehman",
            authorPenName = "Wanderer",
            content = "That closing line about letters waiting inside a warm table stayed with me.",
            isUrdu = false,
            createdAt = now - 3 * HOUR
        ),
        CommentEntity(
            id = 4L,
            pieceId = 3L,
            authorName = "Bilal Ahmed",
            authorPenName = "خواب",
            content = "کمال کا افسانہ ہے، ہر جملے میں گھر کی مہک محسوس ہوئی۔",
            isUrdu = true,
            createdAt = now - 6 * HOUR
        ),
        CommentEntity(
            id = 5L,
            pieceId = 6L,
            authorName = "Zainab Malik",
            authorPenName = "Zeen",
            content = "So much light packed into a single sentence. Brilliant micro-fiction.",
            isUrdu = false,
            createdAt = now - DAY
        )
    )
}
