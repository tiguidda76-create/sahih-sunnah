package com.example.data

import com.example.model.BookChapter
import com.example.model.ChapterIconKey
import com.example.model.HadithTreasure

object KunuzBookCatalog {

    const val LIVE_WEB_BOOK_URL = "https://sahih-kunuz-as-sunnah.vercel.app/"

    val chapters: List<BookChapter> = listOf(
        BookChapter(
            id = "ch_dhikr",
            number = 1,
            titleEn = "Remembrance of Allah",
            titleAr = "بَابُ ذِكْرِ اللهِ",
            subtitle = "Morning & evening adhkar, tasbih after prayers, market supplication, and waking at night",
            iconKey = ChapterIconKey.DHIKR
        ),
        BookChapter(
            id = "ch_salawat",
            number = 2,
            titleEn = "Blessings Upon the Prophet ﷺ",
            titleAr = "بَابُ فَضْلِ الصَّلَاةِ عَلَى النَّبِيِّ ﷺ",
            subtitle = "Multiplied mercy, elevated ranks, Friday devotion, and closeness to the Messenger ﷺ",
            iconKey = ChapterIconKey.SALAWAT
        ),
        BookChapter(
            id = "ch_paradise_houses",
            number = 3,
            titleEn = "How to Build Houses in Paradise",
            titleAr = "كَيْفَ تَبْنِي بُيُوتًا فِي الْجَنَّةِ؟",
            subtitle = "Sunnah prayers, Surah al-Ikhlas, leaving arguments, noble character, and gratitude in trial",
            iconKey = ChapterIconKey.PARADISE
        ),
        BookChapter(
            id = "ch_lifespan_nuh",
            number = 4,
            titleEn = "Extending Your Lifespan Like Nuh",
            titleAr = "كَيْفَ تَجْعَلُ عُمْرَكَ كَنُوحٍ عَلَيْهِ السَّلَامُ؟",
            subtitle = "Treasured deeds that multiply a brief life into centuries of enduring reward",
            iconKey = ChapterIconKey.LIFESPAN
        ),
        BookChapter(
            id = "ch_allah_blessings",
            number = 5,
            titleEn = "When Allah Sends Blessings on His Servants",
            titleAr = "مَتَى يُصَلِّي اللهُ عَلَى عِبَادِهِ؟",
            subtitle = "The first row in prayer, visiting the sick, teaching goodness, and pre-dawn meals",
            iconKey = ChapterIconKey.BLESSINGS
        ),
        BookChapter(
            id = "ch_creation_devotion",
            number = 6,
            titleEn = "Devotion of Creation to the Lord",
            titleAr = "عُبُودِيَّةُ الْكَائِنَاتِ لِرَبِّ الْعَالَمِينَ",
            subtitle = "How trees, stones, birds, and the heavens glorify Allah and pray for seekers of knowledge",
            iconKey = ChapterIconKey.CREATION
        ),
        BookChapter(
            id = "ch_easing_hardship",
            number = 7,
            titleEn = "Easing the Burden of Those in Hardship",
            titleAr = "بَابُ إِنْظَارِ الْمُعْسِرِ وَالتَّيْسِيرِ عَلَيْهِ",
            subtitle = "Mercy toward debtors, relieving distress, quiet charity, and shade on the Day of Resurrection",
            iconKey = ChapterIconKey.MERCY
        ),
        BookChapter(
            id = "ch_take_heed",
            number = 8,
            titleEn = "Take Heed & Guard the Heart",
            titleAr = "بَابُ انْتَبِهْ! — الرَّقَائِقُ وَالْآدَابُ",
            subtitle = "Guarding the tongue, sincerity of intention, repentance, and protecting one's deeds",
            iconKey = ChapterIconKey.HEART
        )
    )

    private val firstHalfHadiths: List<HadithTreasure> = listOf(
        // Chapter 1: Remembrance of Allah
        HadithTreasure(
            id = "h_001",
            chapterId = "ch_dhikr",
            numberInBook = 1,
            titleEn = "Two Words Heavy on the Scale",
            titleAr = "كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ",
            arabicText = "كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي الْمِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ.",
            englishText = "There are two expressions which are very easy for the tongue to say, heavy on the scale of deeds, and most beloved to the Most Merciful: 'SubhanAllahi wa bi-hamdihi, SubhanAllahil-'Azim' (Glory be to Allah and praise be to Him; Glory be to Allah, the Supreme).",
            narrator = "Abu Hurayrah (may Allah be pleased with him)",
            source = "Sahih al-Bukhari 6406 & Sahih Muslim 2694",
            grade = "Agreed Upon (Sahih)",
            treasureReflection = "A quiet anchor for any pause in your day—while walking, waiting, or transitioning between tasks—requiring no effort yet weighing heavily with Allah.",
            dhikrTargetCount = 33,
            dhikrPhraseAr = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
            dhikrPhraseTranslit = "SubhanAllahi wa bi-hamdihi, SubhanAllahil-'Azim"
        ),
        HadithTreasure(
            id = "h_002",
            chapterId = "ch_dhikr",
            numberInBook = 2,
            titleEn = "A Hundred Glorifications Forgive Sins Like Sea Foam",
            titleAr = "مِائَةُ تَسْبِيحَةٍ تَحُطُّ الْخَطَايَا",
            arabicText = "مَنْ قَالَ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، فِي يَوْمٍ مِائَةَ مَرَّةٍ، حُطَّتْ خَطَايَاهُ وَإِنْ كَانَتْ مِثْلَ زَبَدِ الْبَحْرِ.",
            englishText = "Whoever says: 'SubhanAllahi wa bi-hamdihi' (Glory be to Allah and praise be to Him) one hundred times during the day, his sins are wiped away even if they are like the foam of the sea.",
            narrator = "Abu Hurayrah (may Allah be pleased with him)",
            source = "Sahih al-Bukhari 6405 & Sahih Muslim 2691",
            grade = "Agreed Upon (Sahih)",
            treasureReflection = "Taking just two minutes in the morning and evening to recite this hundredfold cleanses the heart from daily slips and restores spiritual clarity.",
            dhikrTargetCount = 100,
            dhikrPhraseAr = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            dhikrPhraseTranslit = "SubhanAllahi wa bi-hamdihi"
        ),
        HadithTreasure(
            id = "h_003",
            chapterId = "ch_dhikr",
            numberInBook = 3,
            titleEn = "A Treasure from the Treasures of Paradise",
            titleAr = "كَنْزٌ مِنْ كُنُوزِ الْجَنَّةِ",
            arabicText = "يَا عَبْدَ اللَّهِ بْنَ قَيْسٍ، أَلَا أَدُلُّكَ عَلَى كَنْزٍ مِنْ كُنُوزِ الْجَنَّةِ؟ فَقُلْتُ: بَلَى يَا رَسُولَ اللَّهِ، قَالَ: قُلْ لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ.",
            englishText = "O 'Abdullah ibn Qays, shall I not guide you to a treasure from the treasures of Paradise? I said: Yes, O Messenger of Allah. He said: Say 'La hawla wa la quwwata illa billah' (There is no might nor power except through Allah).",
            narrator = "Abu Musa al-Ash'ari (may Allah be pleased with him)",
            source = "Sahih al-Bukhari 4205 & Sahih Muslim 2704",
            grade = "Agreed Upon (Sahih)",
            treasureReflection = "This phrase is a declaration of complete reliance on Allah—relieving anxiety when facing tasks that feel beyond your strength.",
            dhikrTargetCount = 33,
            dhikrPhraseAr = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            dhikrPhraseTranslit = "La hawla wa la quwwata illa billah"
        ),
        HadithTreasure(
            id = "h_004",
            chapterId = "ch_dhikr",
            numberInBook = 4,
            titleEn = "The Supplication Upon Entering the Market",
            titleAr = "دُعَاءُ دُخُولِ السُّوقِ",
            arabicText = "مَنْ دَخَلَ السُّوقَ فَقَالَ: لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ يُحْيِي وَيُمِيتُ وَهُوَ حَيٌّ لَا يَمُوتُ، بِيَدِهِ الْخَيْرُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ؛ كَتَبَ اللَّهُ لَهُ أَلْفَ أَلْفِ حَسَنَةٍ، وَمَحَا عَنْهُ أَلْفَ أَلْفِ سَيِّئَةٍ، وَرَفَعَ لَهُ أَلْفَ أَلْفِ دَرَجَةٍ.",
            englishText = "Whoever enters the market and says: 'None has the right to be worshipped except Allah alone, without partner; to Him belongs all sovereignty and praise; He gives life and causes death, and He is Ever-Living and never dies; in His hand is all good, and He is over all things Competent'—Allah records for him a million good deeds, erases a million misdeeds, and raises him a million degrees.",
            narrator = "'Umar ibn al-Khattab (may Allah be pleased with him)",
            source = "Jami' al-Tirmidhi 3428 & Sunan Ibn Majah 2235",
            grade = "Hasan (Al-Albani)",
            treasureReflection = "Markets and shops are places of distraction and heedlessness; remembering Allah there turns an ordinary errand into an extraordinary act of worship."
        ),

        // Chapter 2: Blessings Upon the Prophet
        HadithTreasure(
            id = "h_005",
            chapterId = "ch_salawat",
            numberInBook = 5,
            titleEn = "One Blessing Answered with Ten from Allah",
            titleAr = "مَنْ صَلَّى عَلَيَّ وَاحِدَةً صَلَّى اللهُ عَلَيْهِ عَشْرًا",
            arabicText = "مَنْ صَلَّى عَلَيَّ صَلَاةً وَاحِدَةً صَلَّى اللَّهُ عَلَيْهِ عَشْرَ صَلَوَاتٍ، وَحُطَّتْ عَنْهُ عَشْرُ خَطِيئَاتٍ، وَرُفِعَتْ لَهُ عَشْرُ دَرَجَاتٍ.",
            englishText = "Whoever sends blessings upon me once, Allah will send blessings upon him tenfold, erase ten sins from him, and raise him ten degrees in status.",
            narrator = "Anas ibn Malik (may Allah be pleased with him)",
            source = "Sunan an-Nasa'i 1297 & Sahih Muslim 408",
            grade = "Sahih",
            treasureReflection = "Sending salawat draws the mercy of Allah directly onto your life, softening hardships and illuminating the heart with love for the Prophet ﷺ.",
            dhikrTargetCount = 10,
            dhikrPhraseAr = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ",
            dhikrPhraseTranslit = "Allahumma salli wa sallim 'ala nabiyyina Muhammad"
        ),
        HadithTreasure(
            id = "h_006",
            chapterId = "ch_salawat",
            numberInBook = 6,
            titleEn = "Relief from Worry and Forgiveness of Sins",
            titleAr = "تُكْفَى هَمُّكَ وَيُغْفَرُ لَكَ ذَنْبُكَ",
            arabicText = "قَالَ أُبَيُّ بْنُ كَعْبٍ: يَا رَسُولَ اللَّهِ، أَجْعَلُ لَكَ صَلَاتِي كُلَّهَا؟ قَالَ: إِذًا تُكْفَى هَمَّكَ، وَيُغْفَرَ لَكَ ذَنْبُكَ.",
            englishText = "Ubayy ibn Ka'b asked: 'O Messenger of Allah, should I devote all of my supplication time to sending blessings upon you?' He replied: 'Then your worries will be sufficed, and your sins will be forgiven.'",
            narrator = "Ubayy ibn Ka'b (may Allah be pleased with him)",
            source = "Jami' al-Tirmidhi 2457",
            grade = "Hasan Sahih (Al-Albani)",
            treasureReflection = "When burdened by anxieties you cannot even put into words, fill your moments with salawat—Allah Himself takes care of your concerns."
        ),
        HadithTreasure(
            id = "h_007",
            chapterId = "ch_salawat",
            numberInBook = 7,
            titleEn = "The Nearest of People on the Day of Resurrection",
            titleAr = "أَوْلَى النَّاسِ بِي يَوْمَ الْقِيَامَةِ",
            arabicText = "إِنَّ أَوْلَى النَّاسِ بِي يَوْمَ الْقِيَامَةِ أَكْثَرُهُمْ عَلَيَّ صَلَاةً.",
            englishText = "Indeed, the person closest to me on the Day of Resurrection will be the one who sent the most blessings upon me.",
            narrator = "'Abdullah ibn Mas'ud (may Allah be pleased with him)",
            source = "Jami' al-Tirmidhi 484",
            grade = "Hasan (Al-Albani)",
            treasureReflection = "Every abundant expression of salawat is an investment in eternal companionship with the Messenger of Allah ﷺ."
        ),
        HadithTreasure(
            id = "h_008",
            chapterId = "ch_salawat",
            numberInBook = 8,
            titleEn = "Sending Abundant Blessings on Friday",
            titleAr = "أَكْثِرُوا عَلَيَّ مِنَ الصَّلَاةِ يَوْمَ الْجُمُعَةِ",
            arabicText = "إِنَّ مِنْ أَفْضَلِ أَيَّامِكُمْ يَوْمَ الْجُمُعَةِ، فَأَكْثِرُوا عَلَيَّ مِنَ الصَّلَاةِ فِيهِ، فَإِنَّ صَلَاتَكُمْ مَعْرُوضَةٌ عَلَيَّ.",
            englishText = "Among the most virtuous of your days is Friday, so send abundant blessings upon me on that day, for your blessings are presented to me.",
            narrator = "Aws ibn Aws (may Allah be pleased with him)",
            source = "Sunan Abi Dawud 1047 & Sunan an-Nasa'i 1374",
            grade = "Sahih (Al-Albani)",
            treasureReflection = "Make Thursday evening and Friday a weekly festival of salawat, letting your greeting reach the Prophet ﷺ by name."
        ),

        // Chapter 3: How to Build Houses in Paradise
        HadithTreasure(
            id = "h_009",
            chapterId = "ch_paradise_houses",
            numberInBook = 9,
            titleEn = "Twelve Voluntary Rak'ahs Each Day",
            titleAr = "اثْنَتَا عَشْرَةَ رَكْعَةً فِي يَوْمٍ وَلَيْلَةٍ",
            arabicText = "مَا مِنْ عَبْدٍ مُسْلِمٍ يُصَلِّي لِلَّهِ كُلَّ يَوْمٍ ثِنْتَيْ عَشْرَةَ رَكْعَةً تَطَوُّعًا غَيْرَ فَرِيضَةٍ، إِلَّا بَنَى اللَّهُ لَهُ بَيْتًا فِي الْجَنَّةِ.",
            englishText = "There is no Muslim servant who prays twelve voluntary rak'ahs to Allah every day, apart from the obligatory prayers, except that Allah builds for him a house in Paradise.",
            narrator = "Umm Habibah (may Allah be pleased with her)",
            source = "Sahih Muslim 728",
            grade = "Sahih",
            treasureReflection = "The Sunnah Rawatib—two before Fajr, four before and two after Dhuhr, two after Maghrib, and two after 'Isha—quietly construct a home in Paradise every single day."
        ),
        HadithTreasure(
            id = "h_010",
            chapterId = "ch_paradise_houses",
            numberInBook = 10,
            titleEn = "Reciting Surah al-Ikhlas Ten Times",
            titleAr = "قِرَاءَةُ قُلْ هُوَ اللهُ أَحَدٌ عَشْرَ مَرَّاتٍ",
            arabicText = "مَنْ قَرَأَ ﴿قُلْ هُوَ اللَّهُ أَحَدٌ﴾ حَتَّى يَخْتِمَهَا عَشْرَ مَرَّاتٍ بَنَى اللَّهُ لَهُ قَصْرًا فِي الْجَنَّةِ.",
            englishText = "Whoever recites 'Qul Huwa Allahu Ahad' (Surah al-Ikhlas) until completing it ten times, Allah will build for him a palace in Paradise.",
            narrator = "Mu'adh ibn Anas al-Juhani (may Allah be pleased with him)",
            source = "Musnad Ahmad 15610 & Sahih al-Jami' 6472",
            grade = "Hasan (Al-Albani)",
            treasureReflection = "Less than one minute of heartfelt recitation of pure Tawhid earns a palace built by the Lord of the Worlds.",
            dhikrTargetCount = 10,
            dhikrPhraseAr = "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝ وَلَمْ يَكُنْ لَهُ كُفُوًا أَحَدٌ",
            dhikrPhraseTranslit = "Surah al-Ikhlas (complete recitation)"
        ),
        HadithTreasure(
            id = "h_011",
            chapterId = "ch_paradise_houses",
            numberInBook = 11,
            titleEn = "Three Guaranteed Houses in Paradise",
            titleAr = "أَنَا زَعِيمٌ بِبَيْتٍ فِي رَبَضِ الْجَنَّةِ وَوَسَطِهَا وَأَعْلَاهَا",
            arabicText = "أَنَا زَعِيمٌ بِبَيْتٍ فِي رَبَضِ الْجَنَّةِ لِمَنْ تَرَكَ الْمِرَاءَ وَإِنْ كَانَ مُحِقًّا، وَبِبَيْتٍ فِي وَسَطِ الْجَنَّةِ لِمَنْ تَرَكَ الْكَذِبَ وَإِنْ كَانَ مَازِحًا، وَبِبَيْتٍ فِي أَعْلَى الْجَنَّةِ لِمَنْ حَسَّنَ خُلُقَهُ.",
            englishText = "I guarantee a house on the outskirts of Paradise for the one who gives up arguing even when he is right; a house in the middle of Paradise for the one who gives up lying even when joking; and a house in the highest part of Paradise for the one who perfects his character.",
            narrator = "Abu Umamah al-Bahili (may Allah be pleased with him)",
            source = "Sunan Abi Dawud 4800",
            grade = "Hasan (Al-Albani)",
            treasureReflection = "Winning an argument often costs peace of heart, while walking away with grace and cultivating noble character raises you to the loftiest heights of Paradise."
        ),
        HadithTreasure(
            id = "h_012",
            chapterId = "ch_paradise_houses",
            numberInBook = 12,
            titleEn = "Building a Mosque for the Sake of Allah",
            titleAr = "مَنْ بَنَى مَسْجِدًا يَبْتَغِي بِهِ وَجْهَ اللهِ",
            arabicText = "مَنْ بَنَى مَسْجِدًا لِلَّهِ كَمَفْحَصِ قَطَاةٍ أَوْ أَصْغَرَ، بَنَى اللَّهُ لَهُ بَيْتًا فِي الْجَنَّةِ.",
            englishText = "Whoever builds a mosque for Allah—even the size of a sand-grouse's nest or smaller—Allah will build for him a house in Paradise.",
            narrator = "Jabir ibn 'Abdillah (may Allah be pleased with him)",
            source = "Sunan Ibn Majah 738 & Sahih al-Bukhari 450",
            grade = "Sahih",
            treasureReflection = "Even contributing a modest share toward constructing or maintaining a house of worship qualifies for this magnificent promise."
        ),

        // Chapter 4: Extending Your Lifespan Like Nuh
        HadithTreasure(
            id = "h_013",
            chapterId = "ch_lifespan_nuh",
            numberInBook = 13,
            titleEn = "Three Deeds That Never Cease After Death",
            titleAr = "إِذَا مَاتَ الْإِنْسَانُ انْقَطَعَ عَمَلُهُ إِلَّا مِنْ ثَلَاثٍ",
            arabicText = "إِذَا مَاتَ الْإِنْسَانُ انْقَطَعَ عَمَلُهُ إِلَّا مِنْ ثَلَاثَةٍ: إِلَّا مِنْ صَدَقَةٍ جَارِيَةٍ، أَوْ عِلْمٍ يُنْتَفَعُ بِهِ، أَوْ وَلَدٍ صَالِحٍ يَدْعُو لَهُ.",
            englishText = "When a person dies, all their deeds come to an end except three: ongoing charity (sadaqah jariyah), beneficial knowledge that continues to benefit others, or a righteous child who prays for them.",
            narrator = "Abu Hurayrah (may Allah be pleased with him)",
            source = "Sahih Muslim 1631",
            grade = "Sahih",
            treasureReflection = "Through ongoing charity, shared knowledge, and nurturing righteous souls, your record of good deeds continues growing for generations."
        ),
        HadithTreasure(
            id = "h_014",
            chapterId = "ch_lifespan_nuh",
            numberInBook = 14,
            titleEn = "Words Weighing More Than Hours of Remembrance",
            titleAr = "أَرْبَعُ كَلِمَاتٍ وَزَنَتْ ذِكْرَ الضُّحَى كُلِّهِ",
            arabicText = "لَقَدْ قُلْتُ بَعْدَكِ أَرْبَعَ كَلِمَاتٍ ثَلَاثَ مَرَّاتٍ، لَوْ وُزِنَتْ بِمَا قُلْتِ مُنْذُ الْيَوْمِ لَوَزَنَتْهُنَّ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، عَدَدَ خَلْقِهِ، وَرِضَا نَفْسِهِ، وَزِنَةَ عَرْشِهِ، وَمِدَادَ كَلِمَاتِهِ.",
            englishText = "I have recited four phrases three times after leaving you; if they were weighed against all that you have said since morning, they would outweigh it: 'Glory be to Allah and praise be to Him, by the multitude of His creation, by His own pleasure, by the weight of His Throne, and by the ink of His words.'",
            narrator = "Juwayriyah bint al-Harith (may Allah be pleased with her)",
            source = "Sahih Muslim 2726",
            grade = "Sahih",
            treasureReflection = "One of the finest keys to multiplying a short life: comprehensive remembrance that praises Allah by the scale of His entire creation.",
            dhikrTargetCount = 3,
            dhikrPhraseAr = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ عَدَدَ خَلْقِهِ وَرِضَا نَفْسِهِ وَزِنَةَ عَرْشِهِ وَمِدَادَ كَلِمَاتِهِ",
            dhikrPhraseTranslit = "SubhanAllahi wa bi-hamdihi 'adada khalqihi wa rida nafsihi wa zinata 'arshihi wa midada kalimatih"
        ),
        HadithTreasure(
            id = "h_015",
            chapterId = "ch_lifespan_nuh",
            numberInBook = 15,
            titleEn = "Sitting After Fajr Until Sunrise Then Praying Two Rak'ahs",
            titleAr = "الْجُلُوسُ بَعْدَ الْفَجْرِ حَتَّى تَطْلُعَ الشَّمْسُ",
            arabicText = "مَنْ صَلَّى الْغَدَاةَ فِي جَمَاعَةٍ ثُمَّ قَعَدَ يَذْكُرُ اللَّهَ حَتَّى تَطْلُعَ الشَّمْسُ، ثُمَّ صَلَّى رَكْعَتَيْنِ، كَانَتْ لَهُ كَأَجْرِ حَجَّةٍ وَعُمْرَةٍ، تَامَّةٍ تَامَّةٍ تَامَّةٍ.",
            englishText = "Whoever prays Fajr in congregation, then sits remembering Allah until the sun rises, then prays two rak'ahs, will have a reward like that of a Hajj and an 'Umrah—complete, complete, complete.",
            narrator = "Anas ibn Malik (may Allah be pleased with him)",
            source = "Jami' al-Tirmidhi 586",
            grade = "Hasan (Al-Albani)",
            treasureReflection = "Dedicating the tranquil hour after dawn to remembrance and Quran unlocks rewards equivalent to lifelong journeys of devotion."
        ),
        HadithTreasure(
            id = "h_016",
            chapterId = "ch_lifespan_nuh",
            numberInBook = 16,
            titleEn = "Guiding Others to Goodness",
            titleAr = "الدَّالُّ عَلَى الْخَيْرِ كَفَاعِلِهِ",
            arabicText = "مَنْ دَلَّ عَلَى خَيْرٍ فَلَهُ مِثْلُ أَجْرِ فَاعِلِهِ.",
            englishText = "Whoever guides someone to goodness will have a reward equal to the one who does it.",
            narrator = "Abu Mas'ud al-Ansari (may Allah be pleased with him)",
            source = "Sahih Muslim 1893",
            grade = "Sahih",
            treasureReflection = "Share a beneficial hadith, introduce a friend to a Sunnah, or connect someone to charity—every time they act upon it, your scale grows without diminishing theirs."
        )
    )

    val hadiths: List<HadithTreasure> = firstHalfHadiths + KunuzBookPartTwo.secondHalfHadiths

    fun hadithsForChapter(chapterId: String): List<HadithTreasure> =
        hadiths.filter { it.chapterId == chapterId }

    fun chapterById(chapterId: String): BookChapter? =
        chapters.firstOrNull { it.id == chapterId }

    fun hadithById(hadithId: String): HadithTreasure? =
        hadiths.firstOrNull { it.id == hadithId }

    fun normalizeArabic(text: String): String {
        val diacriticsRegex = Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED]")
        return text
            .replace(diacriticsRegex, "")
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ى', 'ي')
            .replace('ة', 'ه')
            .lowercase()
    }
}
