package com.example.data

import com.example.model.ActiveQuestion
import com.example.model.AppLang
import com.example.model.CategoryId
import com.example.model.RawQuestion
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

object QuestionBank {

    private fun q(
        ar: String,
        en: String?,
        lv: Int,
        cAr: String,
        cEn: String?,
        wAr: List<String>,
        wEn: List<String>?
    ) = RawQuestion(
        textAr = ar,
        textEn = en,
        level = lv,
        correctAr = cAr,
        correctEn = cEn,
        wrongsAr = wAr,
        wrongsEn = wEn
    )

    private fun openQ(
        ar: String,
        en: String?,
        tiersAr: List<List<String>>,
        tiersEn: List<List<String>>?
    ) = RawQuestion(
        textAr = ar,
        textEn = en,
        level = 0,
        isOpenEnded = true,
        openTiersAr = tiersAr,
        openTiersEn = tiersEn
    )

    val genQuestions: List<RawQuestion> = listOf(
        q("كم عدد أيام الأسبوع؟", "How many days are in a week?", 1, "7", "7", listOf("5", "6"), listOf("5", "6")),
        q("ما أكبر كوكب في المجموعة الشمسية؟", "What is the largest planet in the solar system?", 1, "المشتري", "Jupiter", listOf("زحل", "الأرض"), listOf("Saturn", "Earth")),
        q("ما الغاز الذي نتنفسه ليبقينا أحياء؟", "Which gas do we breathe to stay alive?", 1, "الأكسجين", "Oxygen", listOf("النيتروجين", "الهيليوم"), listOf("Nitrogen", "Helium")),
        q("كم عدد الألوان الأساسية في قوس قزح؟", "How many main colors are in a rainbow?", 1, "7", "7", listOf("6", "8"), listOf("6", "8")),
        q("ما الكوكب الأحمر؟", "Which planet is called the Red Planet?", 1, "المريخ", "Mars", listOf("الزهرة", "عطارد"), listOf("Venus", "Mercury")),

        q("من مخترع المصباح الكهربائي؟", "Who invented the light bulb?", 2, "توماس إديسون", "Thomas Edison", listOf("نيكولا تسلا", "غراهام بيل"), listOf("Nikola Tesla", "Graham Bell")),
        q("في أي سنة بدأت الحرب العالمية الثانية؟", "In which year did World War II begin?", 2, "1939", "1939", listOf("1914", "1945"), listOf("1914", "1945")),
        q("ما أسرع حيوان بري؟", "What is the fastest land animal?", 2, "الفهد", "Cheetah", listOf("الأسد", "الحصان"), listOf("Lion", "Horse")),
        q("ما لغة البرمجة التي ابتكرها جيدو فان روسم؟", "Which programming language was created by Guido van Rossum?", 2, "بايثون", "Python", listOf("جافا", "روبي"), listOf("Java", "Ruby")),
        q("كم عدد القلوب عند الأخطبوط؟", "How many hearts does an octopus have?", 2, "3", "3", listOf("1", "2"), listOf("1", "2")),
        q("ما أكبر عضو في جسم الإنسان؟", "What is the largest organ in the human body?", 2, "الجلد", "Skin", listOf("الكبد", "الرئة"), listOf("Liver", "Lung")),

        q("ما العنصر الكيميائي ورمزه Au؟", "Which chemical element has the symbol Au?", 3, "الذهب", "Gold", listOf("الفضة", "الألمنيوم", "النحاس"), listOf("Silver", "Aluminum", "Copper")),
        q("كم عدد عظام جسم الإنسان البالغ؟", "How many bones are in the adult human body?", 3, "206", "206", listOf("180", "250", "300"), listOf("180", "250", "300")),
        q("ما أصغر عظمة في جسم الإنسان؟", "What is the smallest bone in the human body?", 3, "الركاب", "Stapes", listOf("السندان", "المطرقة"), listOf("Incus", "Malleus")),
        q("من رسم لوحة العشاء الأخير؟", "Who painted The Last Supper?", 3, "ليوناردو دافنشي", "Leonardo da Vinci", listOf("مايكل أنجلو", "رافائيل"), listOf("Michelangelo", "Raphael")),
        q("ما اسم أول إنسان وصل إلى الفضاء؟", "Who was the first human in space?", 3, "يوري غاغارين", "Yuri Gagarin", listOf("نيل أرمسترونغ", "ألان شيبرد"), listOf("Neil Armstrong", "Alan Shepard")),
        q("من العالم الذي وضع نظرية عدم الاكتمال؟", "Which scientist formulated the incompleteness theorems?", 3, "كورت غودل", "Kurt Gödel", listOf("ألان تورينغ", "ديفيد هيلبرت", "برتراند راسل"), listOf("Alan Turing", "David Hilbert", "Bertrand Russell")),
        q("ما أصغر قمري المريخ؟", "Which is the smaller of Mars's two moons?", 3, "ديموس", "Deimos", listOf("فوبوس", "إيو"), listOf("Phobos", "Io")),
        q("ما عاصمة إمبراطورية الأزتك؟", "What was the capital of the Aztec Empire?", 3, "تينوختيتلان", "Tenochtitlan", listOf("كوسكو", "تيوتيهواكان"), listOf("Cusco", "Teotihuacan")),
        q("من أول من نال نوبل في مجالين علميين مختلفين؟", "Who was the first person to win Nobel Prizes in two different sciences?", 3, "ماري كوري", "Marie Curie", listOf("لينوس بولينغ", "ألبرت أينشتاين"), listOf("Linus Pauling", "Albert Einstein")),

        q("ما الرقم الذري للتنغستن؟", "What is the atomic number of tungsten?", 4, "74", "74", listOf("72", "76", "78"), listOf("72", "76", "78")),
        q("في أي سنة نُشر كتاب «أصل الأنواع»؟", "In which year was 'On the Origin of Species' published?", 4, "1859", "1859", listOf("1871", "1844", "1865"), listOf("1871", "1844", "1865")),
        q("ما الكوكب القزم الذي زارته مركبة «داون» عام 2015؟", "Which dwarf planet did the Dawn spacecraft visit in 2015?", 4, "سيريس", "Ceres", listOf("فيستا", "بلوتو", "إيريس"), listOf("Vesta", "Pluto", "Eris")),
        q("من أول امرأة تنال جائزة تورينغ؟", "Who was the first woman to win the Turing Award?", 4, "فرانسيس ألين", "Frances Allen", listOf("غريس هوبر", "باربرا ليسكوف", "آدا لوفلايس"), listOf("Grace Hopper", "Barbara Liskov", "Ada Lovelace")),
        q("في أي عام اكتشف ج. ج. طومسون الإلكترون؟", "In which year did J.J. Thomson discover the electron?", 4, "1897", "1897", listOf("1905", "1911", "1887"), listOf("1905", "1911", "1887")),
        q("من رفض ميدالية فيلدز في الرياضيات عام 2006؟", "Who declined the Fields Medal in 2006?", 4, "غريغوري بيرلمان", "Grigori Perelman", listOf("تيرينس تاو", "أندرو وايلز", "غريغوري مارغوليس"), listOf("Terence Tao", "Andrew Wiles", "Grigory Margulis")),
        q("من مهندس الهرم المدرّج في سقارة؟", "Who was the architect of the Step Pyramid at Saqqara?", 4, "إيمحتب", "Imhotep", listOf("حم إيونو", "سنموت"), listOf("Hemiunu", "Senenmut")),
        q("كم يبلغ قطر الأرض عند خط الاستواء بالكيلومتر؟", "What is Earth's equatorial diameter in kilometers?", 4, "12756", "12756", listOf("12742", "12650", "12870"), listOf("12742", "12650", "12870")),
        q("من أول من وصف الدورة الدموية الصغرى (الرئوية)؟", "Who first described the pulmonary circulation?", 4, "ابن النفيس", "Ibn al-Nafis", listOf("ابن سينا", "الرازي", "ويليام هارفي"), listOf("Avicenna", "Al-Razi", "William Harvey")),

        openQ(
            "اذكر عالمًا مشهورًا",
            "Name a famous scientist",
            listOf(
                listOf("أينشتاين", "نيوتن", "داروين", "تسلا", "إديسون"),
                listOf("غاليليو", "باستور", "كوري", "هوكينغ", "بور", "فاراداي", "مندل"),
                listOf("بلانك", "شرودنغر", "هايزنبرغ", "كيبلر", "مندلييف", "فاينمان", "راذرفورد", "فيرمي"),
                listOf("كافنديش", "نويثر", "رامانوجان", "غودل")
            ),
            listOf(
                listOf("Einstein", "Newton", "Darwin", "Tesla", "Edison"),
                listOf("Galileo", "Pasteur", "Curie", "Hawking", "Bohr", "Faraday", "Mendel"),
                listOf("Planck", "Schrodinger", "Heisenberg", "Kepler", "Mendeleev", "Feynman", "Rutherford", "Fermi"),
                listOf("Cavendish", "Noether", "Ramanujan", "Godel")
            )
        )
    )

    val geoQuestions: List<RawQuestion> = listOf(
        q("ما عاصمة السعودية؟", "What is the capital of Saudi Arabia?", 1, "الرياض", "Riyadh", listOf("جدة", "مكة"), listOf("Jeddah", "Mecca")),
        q("ما عاصمة الإمارات؟", "What is the capital of the UAE?", 1, "أبوظبي", "Abu Dhabi", listOf("دبي", "الشارقة"), listOf("Dubai", "Sharjah")),
        q("ما أكبر قارة بالمساحة؟", "Which is the largest continent by area?", 1, "آسيا", "Asia", listOf("أفريقيا", "أوروبا"), listOf("Africa", "Europe")),
        q("ما أكبر دولة بالمساحة؟", "Which is the largest country by area?", 1, "روسيا", "Russia", listOf("كندا", "الصين"), listOf("Canada", "China")),
        q("ما أكبر محيط في العالم؟", "What is the largest ocean?", 1, "الهادئ", "Pacific", listOf("الأطلسي", "الهندي"), listOf("Atlantic", "Indian")),
        q("في أي قارة تقع مصر؟", "On which continent is Egypt?", 1, "أفريقيا", "Africa", listOf("آسيا", "أوروبا"), listOf("Asia", "Europe")),

        q("ما عاصمة أستراليا؟", "What is the capital of Australia?", 2, "كانبيرا", "Canberra", listOf("سيدني", "ملبورن"), listOf("Sydney", "Melbourne")),
        q("ما عاصمة اليابان؟", "What is the capital of Japan?", 2, "طوكيو", "Tokyo", listOf("كيوتو", "أوساكا"), listOf("Kyoto", "Osaka")),
        q("ما أطول سلسلة جبال في العالم؟", "What is the longest mountain range in the world?", 2, "الأنديز", "The Andes", listOf("الهيمالايا", "الروكي"), listOf("The Himalayas", "The Rockies")),
        q("ما عاصمة تركيا؟", "What is the capital of Turkey?", 2, "أنقرة", "Ankara", listOf("إسطنبول", "إزمير"), listOf("Istanbul", "Izmir")),

        q("ما عاصمة كازاخستان؟", "What is the capital of Kazakhstan?", 3, "أستانا", "Astana", listOf("ألماتي", "بيشكك", "طشقند"), listOf("Almaty", "Bishkek", "Tashkent")),
        q("أي دولة تضم أكبر عدد من الجزر؟", "Which country has the most islands?", 3, "السويد", "Sweden", listOf("إندونيسيا", "اليابان", "الفلبين"), listOf("Indonesia", "Japan", "Philippines")),
        q("ما أعمق بحيرة في العالم؟", "What is the deepest lake in the world?", 3, "بايكال", "Baikal", listOf("فيكتوريا", "تنجانيقا"), listOf("Victoria", "Tanganyika")),
        q("ما عاصمة بوتان؟", "What is the capital of Bhutan?", 3, "تيمفو", "Thimphu", listOf("كاتماندو", "دكا", "كولومبو"), listOf("Kathmandu", "Dhaka", "Colombo")),
        q("ما أصغر دولة في العالم مساحة؟", "What is the smallest country in the world by area?", 3, "الفاتيكان", "Vatican City", listOf("موناكو", "سان مارينو"), listOf("Monaco", "San Marino")),
        q("ما أعلى شلال في العالم؟", "What is the tallest waterfall in the world?", 3, "شلال أنجل", "Angel Falls", listOf("نياغارا", "فيكتوريا"), listOf("Niagara Falls", "Victoria Falls")),
        q("ما عاصمة كيريباتي؟", "What is the capital of Kiribati?", 3, "جنوب تاراوا", "South Tarawa", listOf("ماجورو", "فونافوتي", "فايتوبو"), listOf("Majuro", "Funafuti", "Vaitupu")),
        q("أي دولة لديها أكبر عدد من المناطق الزمنية شاملة أقاليمها؟", "Which country has the most time zones, including its territories?", 3, "فرنسا", "France", listOf("روسيا", "الولايات المتحدة"), listOf("Russia", "United States")),

        q("ما عاصمة ملاوي؟", "What is the capital of Malawi?", 4, "ليلونغوي", "Lilongwe", listOf("بلانتير", "لوساكا", "هراري"), listOf("Blantyre", "Lusaka", "Harare")),
        q("ما البحر الذي لا تحده أي يابسة؟", "Which sea has no land boundaries?", 4, "سارغاسو", "Sargasso Sea", listOf("الصين الجنوبي", "العرب"), listOf("South China Sea", "Arabian Sea")),
        q("ما العاصمة السياسية لبوروندي؟", "What is the political capital of Burundi?", 4, "جيتيغا", "Gitega", listOf("بوجومبورا", "كيغالي", "كامبالا"), listOf("Bujumbura", "Kigali", "Kampala")),
        q("ما أعلى قمة في أوقيانوسيا؟", "What is the highest peak in Oceania?", 4, "بونتشاك جايا", "Puncak Jaya", listOf("كوسيوسكو", "ماونت كوك", "ويلهلم"), listOf("Kosciuszko", "Mount Cook", "Wilhelm")),
        q("ما العاصمة التشريعية لسريلانكا؟", "What is the legislative capital of Sri Lanka?", 4, "سري جاياواردنابورا كوتي", "Sri Jayawardenepura Kotte", listOf("كولومبو", "كاندي", "غالي"), listOf("Colombo", "Kandy", "Galle")),
        q("أي دولة ليس لها عاصمة رسمية؟", "Which country has no official capital?", 4, "ناورو", "Nauru", listOf("بالاو", "توفالو", "ليختنشتاين"), listOf("Palau", "Tuvalu", "Liechtenstein")),
        q("ما أعمق نقطة في المحيط الأطلسي؟", "What is the deepest point in the Atlantic Ocean?", 4, "خندق بورتوريكو", "Puerto Rico Trench", listOf("خندق رومانش", "خندق تونغا", "خندق جنوب ساندويتش"), listOf("Romanche Trench", "Tonga Trench", "South Sandwich Trench")),
        q("ما الدولة الوحيدة التي تقع في الأنصاف الأربعة للكرة الأرضية؟", "Which is the only country located in all four hemispheres?", 4, "كيريباتي", "Kiribati", listOf("إندونيسيا", "الإكوادور", "كينيا"), listOf("Indonesia", "Ecuador", "Kenya")),
        q("ما العاصمة الدستورية لبوليفيا؟", "What is the constitutional capital of Bolivia?", 4, "سوكري", "Sucre", listOf("لاباز", "كوتشابامبا", "سانتا كروز"), listOf("La Paz", "Cochabamba", "Santa Cruz")),

        openQ(
            "اذكر دولة عربية",
            "Name an Arab country",
            listOf(
                listOf("السعودية", "مصر", "الإمارات", "قطر", "الكويت"),
                listOf("الأردن", "العراق", "سوريا", "لبنان", "المغرب", "تونس", "عمان", "البحرين"),
                listOf("الجزائر", "ليبيا", "اليمن", "السودان", "فلسطين"),
                listOf("موريتانيا", "الصومال", "جيبوتي", "جزر القمر")
            ),
            listOf(
                listOf("Saudi Arabia", "Egypt", "UAE", "United Arab Emirates", "Qatar", "Kuwait"),
                listOf("Jordan", "Iraq", "Syria", "Lebanon", "Morocco", "Tunisia", "Oman", "Bahrain"),
                listOf("Algeria", "Libya", "Yemen", "Sudan", "Palestine"),
                listOf("Mauritania", "Somalia", "Djibouti", "Comoros")
            )
        )
    )

    val islamQuestions: List<RawQuestion> = listOf(
        q("كم عدد أركان الإسلام؟", null, 1, "5", null, listOf("4", "6"), null),
        q("ما أول سورة في المصحف؟", null, 1, "الفاتحة", null, listOf("البقرة", "الإخلاص"), null),
        q("من هو أول الخلفاء الراشدين؟", null, 1, "أبو بكر الصديق", null, listOf("عمر بن الخطاب", "علي بن أبي طالب"), null),
        q("كم عدد الصلوات المفروضة في اليوم؟", null, 1, "5", null, listOf("3", "6"), null),
        q("في أي شهر يصوم المسلمون؟", null, 1, "رمضان", null, listOf("شعبان", "رجب"), null),

        q("ما أطول سورة في القرآن؟", null, 2, "البقرة", null, listOf("آل عمران", "النساء"), null),
        q("كم عدد سور القرآن الكريم؟", null, 2, "114", null, listOf("110", "120"), null),
        q("من هو النبي الملقب بالخليل؟", null, 2, "إبراهيم", null, listOf("موسى", "عيسى"), null),
        q("ما اسم أم النبي محمد ﷺ؟", null, 2, "آمنة بنت وهب", null, listOf("خديجة بنت خويلد", "حليمة السعدية"), null),
        q("كم عدد أجزاء القرآن الكريم؟", null, 2, "30", null, listOf("20", "40"), null),
        q("ما أول مسجد بُني في الإسلام؟", null, 2, "مسجد قباء", null, listOf("المسجد النبوي", "المسجد الأقصى"), null),

        q("في أي غزوة كُسرت رباعية النبي ﷺ؟", null, 3, "أحد", null, listOf("بدر", "الخندق", "حنين"), null),
        q("ما السورة التي لا تبدأ بالبسملة؟", null, 3, "التوبة", null, listOf("الأنفال", "يونس"), null),
        q("كم عدد الأنبياء المذكورين بالاسم في القرآن؟", null, 3, "25", null, listOf("20", "30", "24"), null),
        q("من الصحابي الملقب بسيف الله المسلول؟", null, 3, "خالد بن الوليد", null, listOf("حمزة بن عبد المطلب", "الزبير بن العوام"), null),
        q("ما السورة التي سُميت قلب القرآن؟", null, 3, "يس", null, listOf("الرحمن", "الكهف"), null),
        q("من الصحابي الوحيد المذكور اسمه صراحةً في القرآن؟", null, 3, "زيد بن حارثة", null, listOf("أبو بكر", "عمر بن الخطاب", "بلال"), null),
        q("ما السورة التي وردت فيها البسملة مرتين؟", null, 3, "النمل", null, listOf("التوبة", "الفاتحة"), null),
        q("كم عدد آيات سورة البقرة؟", null, 3, "286", null, listOf("200", "287", "285"), null),

        q("كم مرة ذُكر اسم محمد ﷺ صراحةً في القرآن؟", null, 4, "4", null, listOf("5", "3", "2"), null),
        q("ما اسم والد النبي إبراهيم عليه السلام في القرآن؟", null, 4, "آزر", null, listOf("تارخ", "عمران"), null),
        q("كم عدد السور التي تبدأ بالحروف المقطعة في القرآن؟", null, 4, "29", null, listOf("27", "28", "30"), null),
        q("ما السورة التي تبدأ بـ «حم عسق»؟", null, 4, "الشورى", null, listOf("فصلت", "الزخرف", "غافر"), null),
        q("في أي سورة ذُكر اسم «أحمد» صراحةً؟", null, 4, "الصف", null, listOf("محمد", "الفتح", "آل عمران"), null),
        q("من الصحابي الملقب بأمين هذه الأمة؟", null, 4, "أبو عبيدة بن الجراح", null, listOf("خالد بن الوليد", "عبدالرحمن بن عوف", "سعد بن أبي وقاص"), null),
        q("في أي سنة هجرية وقعت غزوة الخندق؟", null, 4, "5", null, listOf("4", "6", "3"), null),
        q("كم عدد الأحزاب في المصحف؟", null, 4, "60", null, listOf("30", "40", "120"), null),
        q("ما السورة التي تُلقّب بعروس القرآن؟", null, 4, "الرحمن", null, listOf("يس", "الواقعة", "الملك"), null),

        openQ(
            "اذكر نبيًا ذُكر في القرآن",
            null,
            listOf(
                listOf("محمد", "موسى", "عيسى", "إبراهيم", "نوح", "آدم", "يوسف"),
                listOf("يعقوب", "إسحاق", "إسماعيل", "داود", "سليمان", "يونس", "هود", "صالح", "لوط"),
                listOf("أيوب", "زكريا", "يحيى", "شعيب", "إدريس"),
                listOf("إلياس", "اليسع", "ذو الكفل")
            ),
            null
        )
    )

    val gameQuestions: List<RawQuestion> = listOf(
        q("ما اسم لعبة البناء الشهيرة ذات المكعبات؟", "What is the famous block-building game called?", 1, "ماين كرافت", "Minecraft", listOf("روبلوكس", "فورتنايت"), listOf("Roblox", "Fortnite")),
        q("ما اسم أخو ماريو؟", "What is Mario's brother's name?", 1, "لويجي", "Luigi", listOf("بوزر", "واريو"), listOf("Bowser", "Wario")),
        q("أي شركة صنعت بلايستيشن؟", "Which company made the PlayStation?", 1, "سوني", "Sony", listOf("مايكروسوفت", "نينتندو"), listOf("Microsoft", "Nintendo")),
        q("أي شركة صنعت إكس بوكس؟", "Which company made the Xbox?", 1, "مايكروسوفت", "Microsoft", listOf("سوني", "سيغا"), listOf("Sony", "Sega")),
        q("ما اسم القنفذ الأزرق السريع؟", "What is the fast blue hedgehog called?", 1, "سونيك", "Sonic", listOf("شادو", "نكلز"), listOf("Shadow", "Knuckles")),
        q("أي لعبة فيها الكريبر؟", "Which game has the Creeper?", 1, "ماين كرافت", "Minecraft", listOf("فورتنايت", "تيرايريا"), listOf("Fortnite", "Terraria")),
        q("ما اسم بطل سلسلة زيلدا؟", "Who is the hero of The Legend of Zelda series?", 1, "لينك", "Link", listOf("زيلدا", "غانون"), listOf("Zelda", "Ganon")),
        q("ما اسم البوكيمون الأصفر الشهير؟", "What is the famous yellow Pokémon called?", 1, "بيكاتشو", "Pikachu", listOf("تشارماندر", "سكويرتل"), listOf("Charmander", "Squirtle")),

        q("أي شركة طورت لعبة زيلدا؟", "Which company developed The Legend of Zelda?", 2, "نينتندو", "Nintendo", listOf("سيغا", "كابكوم"), listOf("Sega", "Capcom")),
        q("ما اسم بطل سلسلة هالو؟", "Who is the main character of the Halo series?", 2, "ماستر شيف", "Master Chief", listOf("ماركوس فينكس", "دوم جاي"), listOf("Marcus Fenix", "Doom Guy")),
        q("أي لعبة تضم مدينة ليبرتي سيتي وسان أندرياس؟", "Which game features Liberty City and San Andreas?", 2, "جي تي أيه", "GTA", listOf("ووتش دوغز", "ساينتس رو"), listOf("Watch Dogs", "Saints Row")),
        q("كم لاعبًا في الفريق الواحد بلعبة فالورانت؟", "How many players are on one team in Valorant?", 2, "5", "5", listOf("4", "6"), listOf("4", "6")),
        q("ما اسم المدينة في لعبة سايبربانك 2077؟", "What is the city in Cyberpunk 2077 called?", 2, "نايت سيتي", "Night City", listOf("لوس سانتوس", "نيو يورك"), listOf("Los Santos", "New York")),
        q("أي لعبة بطلها كراتوس؟", "Which game stars Kratos?", 2, "غود أوف وور", "God of War", listOf("ديابلو", "دووم"), listOf("Diablo", "Doom")),
        q("من طوّر لعبة ذا لاست أوف أس؟", "Who developed The Last of Us?", 2, "نوتي دوغ", "Naughty Dog", listOf("روكستار", "فالف"), listOf("Rockstar", "Valve")),

        q("في أي سنة صدرت النسخة الكاملة من ماين كرافت؟", "In which year was the full version of Minecraft released?", 3, "2011", "2011", listOf("2009", "2013"), listOf("2009", "2013")),
        q("ما اسم المدينة الغارقة في بايوشوك؟", "What is the sunken city in BioShock?", 3, "رابتشر", "Rapture", listOf("كولومبيا", "سيتي 17"), listOf("Columbia", "City 17")),
        q("من بطل لعبة هاف لايف؟", "Who is the protagonist of Half-Life?", 3, "غوردون فريمان", "Gordon Freeman", listOf("آيزاك كلارك", "جون مارستن"), listOf("Isaac Clarke", "John Marston")),
        q("من طوّر لعبة ذا ويتشر 3؟", "Who developed The Witcher 3?", 3, "سي دي بروجيكت ريد", "CD Projekt Red", listOf("بيثيسدا", "بايوور"), listOf("Bethesda", "BioWare")),
        q("كم لاعبًا في المباراة الواحدة بببجي الأصلية؟", "How many players are in a match of the original PUBG?", 3, "100", "100", listOf("50", "150"), listOf("50", "150")),
        q("على أي محرك تعمل فورتنايت؟", "Which engine does Fortnite run on?", 3, "أنريل إنجن", "Unreal Engine", listOf("يونيتي", "كراي إنجن"), listOf("Unity", "CryEngine")),
        q("من فاز بلعبة العام 2023 في ذا غيم أووردز؟", "Which game won Game of the Year 2023 at The Game Awards?", 3, "بالدرز غيت 3", "Baldur's Gate 3", listOf("زيلدا تيرز أوف ذا كينغدوم", "ألان ويك 2"), listOf("Zelda: Tears of the Kingdom", "Alan Wake 2")),
        q("من بطل لعبة ذا ويتشر؟", "Who is the protagonist of The Witcher?", 3, "جيرالت", "Geralt", listOf("كيرا", "فيسيميير"), listOf("Ciri", "Vesemir")),
        q("من مبرمج لعبة تتريس الأصلية؟", "Who programmed the original Tetris?", 3, "أليكسي باجيتنوف", "Alexey Pajitnov", listOf("هيديو كوجيما", "ساتورو إيواتا"), listOf("Hideo Kojima", "Satoru Iwata")),
        q("في أي لعبة توجد النار الأولى ولوثريك؟", "In which game do the First Flame and Lothric appear?", 3, "دارك سولز", "Dark Souls", listOf("إلدن رينغ", "بلودبورن", "سيكيرو"), listOf("Elden Ring", "Bloodborne", "Sekiro")),
        q("من المبرمج الرئيسي للعبة دوم الأصلية؟", "Who was the lead programmer of the original Doom?", 3, "جون كارماك", "John Carmack", listOf("جون روميرو", "سيد ماير"), listOf("John Romero", "Sid Meier")),
        q("من طوّر لعبة سيكيرو؟", "Who developed Sekiro?", 3, "فروم سوفتوير", "FromSoftware", listOf("كابكوم", "ريمدي"), listOf("Capcom", "Remedy")),

        q("في أي سنة صدرت لعبة بونغ من أتاري؟", "In which year was Atari's Pong released?", 4, "1972", "1972", listOf("1975", "1968", "1980"), listOf("1975", "1968", "1980")),
        q("في أي سنة صدر أول بلايستيشن في اليابان؟", "In which year did the first PlayStation launch in Japan?", 4, "1994", "1994", listOf("1995", "1993", "1996"), listOf("1995", "1993", "1996")),
        q("كم عدد البوكيمونات في الجيل الأول؟", "How many Pokémon are in Generation 1?", 4, "151", "151", listOf("150", "149", "152"), listOf("150", "149", "152")),
        q("في أي عام صدرت لعبة سبيس إنفيدرز؟", "In which year was Space Invaders released?", 4, "1978", "1978", listOf("1972", "1980", "1982"), listOf("1972", "1980", "1982")),
        q("من مصمم لعبة باك مان؟", "Who designed Pac-Man?", 4, "تورو إيواتاني", "Toru Iwatani", listOf("شيغيرو ميازاكي", "نولان بوشنل"), listOf("Shigeru Miyamoto", "Nolan Bushnell")),
        q("من طوّر لعبة ستالكر: ظل تشيرنوبل؟", "Who developed S.T.A.L.K.E.R.: Shadow of Chernobyl?", 4, "جي إس سي غيم وورلد", "GSC Game World", listOf("فور إيه غيمز", "سي دي بروجيكت", "كرايتك"), listOf("4A Games", "CD Projekt", "Crytek")),
        q("في أي عام صدرت لعبة هاف لايف 2؟", "In which year was Half-Life 2 released?", 4, "2004", "2004", listOf("2003", "2005", "2006"), listOf("2003", "2005", "2006")),
        q("على أي محرك بُنيت لعبة دووم الأصلية؟", "Which engine was the original Doom built on?", 4, "id Tech 1", "id Tech 1", listOf("أنريل", "سورس", "كراي إنجن"), listOf("Unreal", "Source", "CryEngine")),
        q("في أي عام تأسست شركة فالف؟", "In which year was Valve founded?", 4, "1996", "1996", listOf("1998", "1994", "2000"), listOf("1998", "1994", "2000")),
        q("من بطل لعبة ديسكو إليسيوم؟", "Who is the protagonist of Disco Elysium?", 4, "هاري دو بوا", "Harry Du Bois", listOf("كيم كيتسوراغي", "جيرالت"), listOf("Kim Kitsuragi", "Geralt")),
        q("في أي عام صدرت لعبة زيلدا الأولى؟", "In which year was the first Zelda game released?", 4, "1986", "1986", listOf("1985", "1987", "1984"), listOf("1985", "1987", "1984")),

        openQ(
            "اذكر لعبة فيديو شهيرة",
            "Name a popular video game",
            listOf(
                listOf("ماين كرافت", "فورتنايت", "ببجي", "فيفا", "جي تي أيه", "كول أوف ديوتي", "روبلوكس", "ماريو"),
                listOf("ذا ويتشر", "زيلدا", "فالورانت", "أوفر ووتش", "روكيت ليغ", "أبكس ليجندز", "ليج أوف ليجندز", "سوبر سمش"),
                listOf("دارك سولز", "إلدن رينغ", "سيكيرو", "هولو نايت", "سيلست", "ستاردو فالي", "ديابلو", "هيدز"),
                listOf("ديسكو إليسيوم", "نير أوتوماتا", "أوكامي", "كونترول", "أوتر وايلدز")
            ),
            listOf(
                listOf("Minecraft", "Fortnite", "PUBG", "FIFA", "GTA", "Call of Duty", "Roblox", "Mario"),
                listOf("The Witcher", "Zelda", "Valorant", "Overwatch", "Rocket League", "Apex Legends", "League of Legends", "Super Smash Bros"),
                listOf("Dark Souls", "Elden Ring", "Sekiro", "Hollow Knight", "Celeste", "Stardew Valley", "Diablo", "Hades"),
                listOf("Disco Elysium", "NieR Automata", "Okami", "Control", "Outer Wilds")
            )
        )
    )

    val staticMathQuestions: List<RawQuestion> = listOf(
        q("كم عدد أوجه المكعب؟", "How many faces does a cube have?", 1, "6", "6", listOf("8", "12"), listOf("8", "12")),
        q("كم عدد أضلاع المسدس؟", "How many sides does a hexagon have?", 1, "6", "6", listOf("5", "8"), listOf("5", "8")),
        q("ما أصغر عدد أولي؟", "What is the smallest prime number?", 2, "2", "2", listOf("1", "3"), listOf("1", "3")),
        q("كم مجموع زوايا المثلث؟", "What is the sum of a triangle's angles?", 2, "180", "180", listOf("360", "90"), listOf("360", "90")),
        q("ما قيمة π تقريبًا؟", "What is the approximate value of π?", 2, "3.14", "3.14", listOf("2.71", "1.61"), listOf("2.71", "1.61")),
        q("ما قيمة 5! (مضروب 5)؟", "What is 5! (5 factorial)?", 3, "120", "120", listOf("60", "24", "720"), listOf("60", "24", "720")),
        q("ما قيمة الجذر التربيعي لـ 2 تقريبًا؟", "What is the approximate square root of 2?", 3, "1.414", "1.414", listOf("1.732", "1.618"), listOf("1.732", "1.618")),
        q("ما قيمة العدد e تقريبًا؟", "What is the approximate value of e?", 3, "2.718", "2.718", listOf("3.141", "1.618"), listOf("3.141", "1.618")),
        q("كم عدد الأعداد الأولية أقل من 100؟", "How many prime numbers are below 100?", 3, "25", "25", listOf("20", "26", "30"), listOf("20", "26", "30")),
        q("ما مجموع الأعداد من 1 إلى 100؟", "What is the sum of the numbers from 1 to 100?", 3, "5050", "5050", listOf("5000", "5100", "4950"), listOf("5000", "5100", "4950")),
        q("ما قيمة i² حيث i الوحدة التخيلية؟", "What is i², where i is the imaginary unit?", 3, "-1", "-1", listOf("1", "i", "0"), listOf("1", "i", "0")),
        q("ما مشتقة sin(x)؟", "What is the derivative of sin(x)?", 4, "cos(x)", "cos(x)", listOf("-sin(x)", "tan(x)"), listOf("-sin(x)", "tan(x)")),
        q("ما قيمة 0! (مضروب الصفر)؟", "What is 0! (zero factorial)?", 4, "1", "1", listOf("0", "غير معرّف"), listOf("0", "Undefined")),
        q("ما قيمة ζ(2) (دالة زيتا لريمان عند 2)؟", "What is ζ(2) (the Riemann zeta function at 2)?", 4, "π²/6", "π²/6", listOf("π/6", "π²/3", "π²/12"), listOf("π/6", "π²/3", "π²/12")),
        q("ما قيمة تكامل e^(−x²) من −∞ إلى +∞؟", "What is the integral of e^(−x²) from −∞ to +∞?", 4, "√π", "√π", listOf("π", "2π", "√(2π)"), listOf("π", "2π", "√(2π)")),
        q("كم عدد الأعداد الأولية الأقل من 1000؟", "How many prime numbers are below 1000?", 4, "168", "168", listOf("143", "169", "160"), listOf("143", "169", "160")),
        q("ما العدد التام (الكامل) الذي يلي 28؟", "What is the next perfect number after 28?", 4, "496", "496", listOf("120", "336", "512"), listOf("120", "336", "512")),
        q("ما مجموع مكعبات الأعداد من 1 إلى 10؟", "What is the sum of the cubes of the numbers from 1 to 10?", 4, "3025", "3025", listOf("3000", "3125", "2025"), listOf("3000", "3125", "2025")),
        q("ما أصغر عدد موجب يقبل القسمة على كل الأعداد من 1 إلى 10؟", "What is the smallest positive number divisible by every number from 1 to 10?", 4, "2520", "2520", listOf("1260", "5040", "3600"), listOf("1260", "5040", "3600")),
        q("كم عدد أقطار المضلع المنتظم ذي 20 ضلعًا؟", "How many diagonals does a regular 20-sided polygon have?", 4, "170", "170", listOf("180", "190", "160"), listOf("180", "190", "160")),
        q("ما قيمة 2^20؟", "What is 2^20?", 4, "1048576", "1048576", listOf("1000000", "1058576", "1024000"), listOf("1000000", "1058576", "1024000")),
        q("ما قيمة e^(iπ) + 1؟", "What is e^(iπ) + 1?", 4, "0", "0", listOf("1", "-1", "i"), listOf("1", "-1", "i")),
        q("ما أول عدد على صورة 2^p − 1 (p أولي) وهو غير أولي؟", "What is the first number of the form 2^p − 1 (p prime) that is not prime?", 4, "2047", "2047", listOf("127", "8191", "511"), listOf("127", "8191", "511"))
    )

    private fun rn(n: Int): Int = 1 + Random.nextInt(n)

    private fun wrapExpr(expr: String, lang: AppLang): String {
        return if (lang == AppLang.EN) {
            "What is \u2066$expr\u2069?"
        } else {
            "كم ناتج \u2066$expr\u2069؟"
        }
    }

    fun generateMathQuestion(level: Int, lang: AppLang): RawQuestion {
        val text: String
        val ans: Int
        when (level) {
            1 -> {
                val x = rn(20)
                val y = rn(20)
                when (rn(3)) {
                    1 -> {
                        text = wrapExpr("$x + $y", lang)
                        ans = x + y
                    }
                    2 -> {
                        text = wrapExpr("${max(x, y)} − ${min(x, y)}", lang)
                        ans = abs(x - y)
                    }
                    else -> {
                        val u = rn(5)
                        val v = rn(5)
                        text = wrapExpr("$u × $v", lang)
                        ans = u * v
                    }
                }
            }
            2 -> {
                val x = 10 + rn(80)
                val y = 10 + rn(80)
                when (rn(3)) {
                    1 -> {
                        text = wrapExpr("$x + $y", lang)
                        ans = x + y
                    }
                    2 -> {
                        text = wrapExpr("${max(x, y)} − ${min(x, y)}", lang)
                        ans = abs(x - y)
                    }
                    else -> {
                        val u = rn(11) + 1
                        val v = rn(11) + 1
                        text = wrapExpr("$u × $v", lang)
                        ans = u * v
                    }
                }
            }
            3 -> {
                when (rn(4)) {
                    1 -> {
                        val x = 10 + rn(15)
                        val y = 2 + rn(8)
                        text = wrapExpr("$x × $y", lang)
                        ans = x * y
                    }
                    2 -> {
                        val b = rn(20) * 20
                        val c = listOf(10, 20, 25, 50)[rn(4) - 1]
                        text = if (lang == AppLang.EN) "What is $c% of $b?" else "كم يساوي $c% من $b؟"
                        ans = c * b / 100
                    }
                    3 -> {
                        val x = 11 + rn(14)
                        text = wrapExpr("${x}²", lang)
                        ans = x * x
                    }
                    else -> {
                        val y = 6 + rn(10)
                        val x = 12 + rn(20)
                        text = wrapExpr("${x * y} ÷ $y", lang)
                        ans = x
                    }
                }
            }
            else -> {
                when (rn(3)) {
                    1 -> {
                        val x = 31 + rn(68)
                        val y = 21 + rn(78)
                        text = wrapExpr("$x × $y", lang)
                        ans = x * y
                    }
                    2 -> {
                        val x = 4 + rn(12)
                        text = wrapExpr("${x}³", lang)
                        ans = x * x * x
                    }
                    else -> {
                        val x = 31 + rn(68)
                        text = wrapExpr("√${x * x}", lang)
                        ans = x
                    }
                }
            }
        }

        val wrongs = LinkedHashSet<Int>()
        listOf(1, -1, 2, -2, 10, -10, 5, -5, rn(9) * 10).forEach { delta ->
            val v = ans + delta
            if (v >= 0 && v != ans) wrongs.add(v)
        }
        val selectedWrongs = wrongs.shuffled().take(3).map { it.toString() }
        return RawQuestion(
            textAr = text,
            textEn = text,
            level = level,
            correctAr = ans.toString(),
            correctEn = ans.toString(),
            wrongsAr = selectedWrongs,
            wrongsEn = selectedWrongs,
            isGenerated = true
        )
    }

    fun getPoolForCategory(
        category: CategoryId,
        lang: AppLang,
        userQuestions: List<RawQuestion>
    ): List<RawQuestion> {
        val base = when (category) {
            CategoryId.GEN -> genQuestions
            CategoryId.GEO -> geoQuestions
            CategoryId.ISLAM -> islamQuestions
            CategoryId.FOOT -> QuestionBankFootball.questions
            CategoryId.GAME -> gameQuestions
            CategoryId.MATH -> staticMathQuestions + List(80) { i -> generateMathQuestion(1 + (i % 4), lang) }
            CategoryId.NAHW -> QuestionBankArabic.nahwQuestions
            CategoryId.IMLA -> QuestionBankArabic.imlaQuestions
            CategoryId.UQ -> userQuestions
            CategoryId.MIX -> buildList {
                addAll(genQuestions)
                addAll(geoQuestions)
                if (lang != AppLang.EN) addAll(islamQuestions)
                addAll(QuestionBankFootball.questions)
                addAll(gameQuestions)
                addAll(staticMathQuestions)
                addAll(List(40) { i -> generateMathQuestion(1 + (i % 4), lang) })
            }
            CategoryId.ASK -> emptyList()
        }
        return base.filter { q ->
            if (lang != AppLang.EN || q.isGenerated || q.isUserQuestion) true
            else q.textEn != null
        }
    }

    fun pickQuestions(
        pool: List<RawQuestion>,
        count: Int,
        isTypingMode: Boolean,
        goatCountSetting: Int,
        lang: AppLang
    ): List<ActiveQuestion> {
        val filtered = pool.filter { isTypingMode || !it.isOpenEnded }.shuffled()
        val goat = filtered.filter { it.level == 4 }
        val pro = filtered.filter { it.level == 3 }
        val lower = filtered.filter { it.level != 4 && it.level != 3 }

        val isAuto = goatCountSetting < 0
        val randRange: (Int, Int) -> Int = { a, b ->
            val low = min(a, b)
            val high = max(a, b)
            low + Random.nextInt(high - low + 1)
        }
        val roundMinOne: (Double) -> Int = { x -> max(1, x.roundToInt()) }

        val numGoat = min(
            goat.size,
            if (isAuto) randRange(roundMinOne(count * 0.1), roundMinOne(count * 0.2))
            else min(goatCountSetting, count)
        )
        val numPro = min(
            pro.size,
            min(randRange(roundMinOne(count * 0.2), roundMinOne(count * 0.3)), count - numGoat)
        )

        val out = mutableListOf<RawQuestion>()
        out.addAll(goat.take(numGoat))
        out.addAll(pro.take(numPro))
        out.addAll(lower.take((count - out.size).coerceAtLeast(0)))
        if (out.size < count) {
            out.addAll(pro.drop(numPro).take(count - out.size))
        }
        if (isAuto && out.size < count) {
            out.addAll(goat.drop(numGoat).take(count - out.size))
        }

        return out.shuffled().take(count).map { raw ->
            toActiveQuestion(raw, lang)
        }
    }

    private fun toActiveQuestion(raw: RawQuestion, lang: AppLang): ActiveQuestion {
        val useEn = lang == AppLang.EN && !raw.isGenerated && !raw.isUserQuestion
        val text = if (useEn) (raw.textEn ?: raw.textAr) else raw.textAr
        if (raw.isOpenEnded) {
            val tiers = if (useEn) (raw.openTiersEn ?: raw.openTiersAr) else raw.openTiersAr
            return ActiveQuestion(
                text = text,
                level = 0,
                options = emptyList(),
                correctIndex = -1,
                correctText = tiers.joinToString(" · ") { it.firstOrNull().orEmpty() },
                openTiers = tiers,
                strictMode = raw.strictMode,
                author = raw.author
            )
        }
        val correct = if (useEn) (raw.correctEn ?: raw.correctAr) else raw.correctAr
        val wrongs = if (useEn) (raw.wrongsEn ?: raw.wrongsAr) else raw.wrongsAr
        val options = (listOf(correct) + wrongs).shuffled()
        return ActiveQuestion(
            text = text,
            level = raw.level,
            options = options,
            correctIndex = options.indexOf(correct),
            correctText = correct,
            strictMode = raw.strictMode,
            author = raw.author
        )
    }
}
