package com.example.data

import com.example.model.RawQuestion

object QuestionBankFootball {
    private fun q(
        ar: String,
        en: String,
        lv: Int,
        cAr: String,
        cEn: String,
        wAr: List<String>,
        wEn: List<String>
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
        en: String,
        tiersAr: List<List<String>>,
        tiersEn: List<List<String>>
    ) = RawQuestion(
        textAr = ar,
        textEn = en,
        level = 0,
        isOpenEnded = true,
        openTiersAr = tiersAr,
        openTiersEn = tiersEn
    )

    val questions: List<RawQuestion> = listOf(
        // Level 1
        q("كم عدد لاعبي الفريق داخل الملعب؟", "How many players per team are on the pitch?", 1, "11", "11", listOf("10", "9"), listOf("10", "9")),
        q("من فاز بكأس العالم 2022؟", "Who won the 2022 World Cup?", 1, "الأرجنتين", "Argentina", listOf("فرنسا", "البرازيل"), listOf("France", "Brazil")),
        q("ما لون بطاقة الطرد؟", "What color is the card for a sending-off?", 1, "الحمراء", "Red", listOf("الصفراء", "الزرقاء"), listOf("Yellow", "Blue")),
        q("كم مدة المباراة الرسمية بالدقائق؟", "How long is an official match, in minutes?", 1, "90", "90", listOf("80", "100"), listOf("80", "100")),
        q("أي منتخب يلقب بالسيليساو؟", "Which national team is nicknamed 'A Seleção'?", 1, "البرازيل", "Brazil", listOf("الأرجنتين", "كولومبيا"), listOf("Argentina", "Colombia")),
        q("من يلقب بالفرعون المصري؟", "Who is nicknamed 'The Egyptian Pharaoh'?", 1, "محمد صلاح", "Mohamed Salah", listOf("محمد النني", "تريزيغيه"), listOf("Mohamed Elneny", "Trezeguet")),
        q("في أي دولة يقع نادي برشلونة؟", "In which country is FC Barcelona based?", 1, "إسبانيا", "Spain", listOf("إيطاليا", "البرتغال"), listOf("Italy", "Portugal")),
        q("كم شوطًا في المباراة العادية؟", "How many halves are in a regular match?", 1, "2", "2", listOf("3", "4"), listOf("3", "4")),
        q("ما لون قميص البرازيل الأساسي؟", "What color is Brazil's home kit?", 1, "الأصفر", "Yellow", listOf("الأخضر", "الأزرق"), listOf("Green", "Blue")),
        q("أي نادٍ يلعب في سانتياغو برنابيو؟", "Which club plays at the Santiago Bernabéu?", 1, "ريال مدريد", "Real Madrid", listOf("برشلونة", "أتلتيكو مدريد"), listOf("Barcelona", "Atletico Madrid")),
        q("من فاز بكأس العالم 2018؟", "Who won the 2018 World Cup?", 1, "فرنسا", "France", listOf("كرواتيا", "بلجيكا"), listOf("Croatia", "Belgium")),
        q("كم نقطة للفوز في الدوري؟", "How many points is a league win worth?", 1, "3", "3", listOf("2", "1"), listOf("2", "1")),
        q("أي لاعب يرتدي رقم 10 ويقود الأرجنتين؟", "Which player wears number 10 and captains Argentina?", 1, "ليونيل ميسي", "Lionel Messi", listOf("دي ماريا", "مارتينيز"), listOf("Di María", "Martínez")),
        q("أي نادٍ سعودي يلقب بالزعيم؟", "Which Saudi club is nicknamed 'The Leader'?", 1, "الهلال", "Al-Hilal", listOf("النصر", "الاتحاد"), listOf("Al-Nassr", "Al-Ittihad")),
        q("أي نادٍ سعودي يلقب بالعالمي؟", "Which Saudi club is nicknamed 'The Global One'?", 1, "النصر", "Al-Nassr", listOf("الهلال", "الأهلي"), listOf("Al-Hilal", "Al-Ahli")),
        q("من تستضيف كأس العالم 2026 مع كندا والمكسيك؟", "Who is co-hosting the 2026 World Cup with Canada and Mexico?", 1, "الولايات المتحدة", "United States", listOf("البرازيل", "إسبانيا"), listOf("Brazil", "Spain")),

        // Level 2
        q("أي نادٍ يلقب بالميرينغي؟", "Which club is nicknamed 'Los Merengues'?", 2, "ريال مدريد", "Real Madrid", listOf("برشلونة", "أتلتيكو مدريد"), listOf("Barcelona", "Atletico Madrid")),
        q("أي دولة استضافت كأس العالم 2010؟", "Which country hosted the 2010 World Cup?", 2, "جنوب أفريقيا", "South Africa", listOf("البرازيل", "ألمانيا"), listOf("Brazil", "Germany")),
        q("من أكثر لاعب تتويجًا بالكرة الذهبية؟", "Who has won the most Ballon d'Or awards?", 2, "ليونيل ميسي", "Lionel Messi", listOf("كريستيانو رونالدو", "ميشيل بلاتيني"), listOf("Cristiano Ronaldo", "Michel Platini")),
        q("أي دولة فازت بكأس العالم 2014؟", "Which country won the 2014 World Cup?", 2, "ألمانيا", "Germany", listOf("الأرجنتين", "هولندا"), listOf("Argentina", "Netherlands")),
        q("من هداف دوري أبطال أوروبا التاريخي؟", "Who is the all-time top scorer in the Champions League?", 2, "كريستيانو رونالدو", "Cristiano Ronaldo", listOf("ميسي", "راؤول"), listOf("Messi", "Raúl")),
        q("أي نادٍ يلقب بالسيدة العجوز؟", "Which club is nicknamed 'The Old Lady'?", 2, "يوفنتوس", "Juventus", listOf("ميلان", "روما"), listOf("AC Milan", "Roma")),
        q("من فاز بكأس العالم 2006؟", "Who won the 2006 World Cup?", 2, "إيطاليا", "Italy", listOf("فرنسا", "ألمانيا"), listOf("France", "Germany")),
        q("من فاز بكأس العالم 2002؟", "Who won the 2002 World Cup?", 2, "البرازيل", "Brazil", listOf("ألمانيا", "تركيا"), listOf("Germany", "Turkey")),
        q("من فاز بكأس أمم أوروبا 2016؟", "Who won Euro 2016?", 2, "البرتغال", "Portugal", listOf("فرنسا", "ألمانيا"), listOf("France", "Germany")),
        q("من فاز بكأس أمم أوروبا 2020؟", "Who won Euro 2020?", 2, "إيطاليا", "Italy", listOf("إنجلترا", "إسبانيا"), listOf("England", "Spain")),
        q("من مدرب الأرجنتين في مونديال 2022؟", "Who coached Argentina at the 2022 World Cup?", 2, "ليونيل سكالوني", "Lionel Scaloni", listOf("ماركو بيلسا", "دييغو سيميوني"), listOf("Marcelo Bielsa", "Diego Simeone")),
        q("من فاز بالكرة الذهبية 2018؟", "Who won the 2018 Ballon d'Or?", 2, "لوكا مودريتش", "Luka Modrić", listOf("مبابي", "غريزمان"), listOf("Mbappé", "Griezmann")),
        q("من فاز بالكرة الذهبية 2023؟", "Who won the 2023 Ballon d'Or?", 2, "ليونيل ميسي", "Lionel Messi", listOf("هالاند", "مبابي"), listOf("Haaland", "Mbappé")),
        q("أي نادٍ إنجليزي يلقب بالشياطين الحمر؟", "Which English club is nicknamed 'The Red Devils'?", 2, "مانشستر يونايتد", "Manchester United", listOf("ليفربول", "أرسنال"), listOf("Liverpool", "Arsenal")),
        q("أي نادٍ إيطالي يلقب بالروسونيري؟", "Which Italian club is nicknamed 'Rossoneri'?", 2, "ميلان", "AC Milan", listOf("إنتر", "روما"), listOf("Inter", "Roma")),
        q("أي منتخب عربي بلغ نصف نهائي مونديال 2022؟", "Which Arab team reached the 2022 World Cup semi-finals?", 2, "المغرب", "Morocco", listOf("السعودية", "تونس"), listOf("Saudi Arabia", "Tunisia")),
        q("من فاز بكأس العالم للأندية 2023؟", "Who won the 2023 Club World Cup?", 2, "مانشستر سيتي", "Manchester City", listOf("فلومينينسي", "الأهلي المصري"), listOf("Fluminense", "Al Ahly")),
        q("في أي مدينة ملعب ويمبلي؟", "In which city is Wembley Stadium?", 2, "لندن", "London", listOf("مانشستر", "ليفربول"), listOf("Manchester", "Liverpool")),
        q("من فاز بكأس أمم أفريقيا 2022؟", "Who won the 2022 Africa Cup of Nations?", 2, "السنغال", "Senegal", listOf("مصر", "الجزائر"), listOf("Egypt", "Algeria")),
        q("أي نادٍ الأكثر تتويجًا بدوري أبطال أوروبا؟", "Which club has won the most European Cups?", 2, "ريال مدريد", "Real Madrid", listOf("ميلان", "ليفربول"), listOf("AC Milan", "Liverpool")),
        q("أي نادٍ يلقب بالبلوغرانا؟", "Which club is nicknamed 'Blaugrana'?", 2, "برشلونة", "Barcelona", listOf("فالنسيا", "إشبيلية"), listOf("Valencia", "Sevilla")),
        q("من الهداف التاريخي لريال مدريد؟", "Who is Real Madrid's all-time top scorer?", 2, "كريستيانو رونالدو", "Cristiano Ronaldo", listOf("كريم بنزيما", "راؤول"), listOf("Karim Benzema", "Raúl")),
        q("من فاز بالحذاء الذهبي الإنجليزي وهو عربي؟", "Which Arab player won the Premier League Golden Boot?", 2, "محمد صلاح", "Mohamed Salah", listOf("رياض محرز", "ساديو ماني"), listOf("Riyad Mahrez", "Sadio Mané")),
        q("أي منتخب يلقب بالأسود غير المروضة؟", "Which national team is nicknamed 'The Indomitable Lions'?", 2, "الكاميرون", "Cameroon", listOf("السنغال", "نيجيريا"), listOf("Senegal", "Nigeria")),
        q("من فاز بكأس العالم 1998؟", "Who won the 1998 World Cup?", 2, "فرنسا", "France", listOf("البرازيل", "إيطاليا"), listOf("Brazil", "Italy")),
        q("من فاز بدوري الأبطال 2019؟", "Who won the 2019 Champions League?", 2, "ليفربول", "Liverpool", listOf("توتنهام", "برشلونة"), listOf("Tottenham", "Barcelona")),

        // Level 3
        q("كم مرة فازت البرازيل بكأس العالم؟", "How many times has Brazil won the World Cup?", 3, "5", "5", listOf("4", "6", "3"), listOf("4", "6", "3")),
        q("ما اسم ملعب نادي ليفربول؟", "What is Liverpool's stadium called?", 3, "أنفيلد", "Anfield", listOf("أولد ترافورد", "الاتحاد"), listOf("Old Trafford", "Etihad")),
        q("من هو الهداف التاريخي لكأس العالم؟", "Who is the all-time top scorer in World Cup history?", 3, "ميروسلاف كلوزه", "Miroslav Klose", listOf("رونالدو", "ميسي", "بيليه"), listOf("Ronaldo", "Messi", "Pelé")),
        q("من فاز بأول كأس عالم عام 1930؟", "Who won the first World Cup in 1930?", 3, "الأوروغواي", "Uruguay", listOf("الأرجنتين", "البرازيل", "إيطاليا"), listOf("Argentina", "Brazil", "Italy")),
        q("من فاز بكأس آسيا 2019؟", "Who won the 2019 Asian Cup?", 3, "قطر", "Qatar", listOf("اليابان", "السعودية"), listOf("Japan", "Saudi Arabia")),
        q("أي نادٍ فاز بدوري الأبطال 2005 بعد التأخر 3-0؟", "Which club won the 2005 Champions League after being 3-0 down?", 3, "ليفربول", "Liverpool", listOf("ميلان", "برشلونة"), listOf("AC Milan", "Barcelona")),
        q("من هداف كأس العالم 2022؟", "Who was the top scorer at the 2022 World Cup?", 3, "كيليان مبابي", "Kylian Mbappé", listOf("ميسي", "جيرو"), listOf("Messi", "Giroud")),
        q("من سجل هدف الفوز لإسبانيا في نهائي 2010؟", "Who scored Spain's winning goal in the 2010 final?", 3, "أندريس إنييستا", "Andrés Iniesta", listOf("تشافي", "فيرناندو توريس"), listOf("Xavi", "Fernando Torres")),
        q("في أي عام فازت الدنمارك بكأس أوروبا؟", "In which year did Denmark win the European Championship?", 3, "1992", "1992", listOf("1988", "1996", "2004"), listOf("1988", "1996", "2004")),
        q("من أصغر لاعب سجل هدفًا في كأس العالم؟", "Who is the youngest player to score at a World Cup?", 3, "بيليه", "Pelé", listOf("مبابي", "ميسي"), listOf("Mbappé", "Messi")),
        q("أي نادٍ فاز بأول نسخة من دوري أبطال أوروبا؟", "Which club won the first European Cup?", 3, "ريال مدريد", "Real Madrid", listOf("ميلان", "بنفيكا", "ستاد ريمس"), listOf("AC Milan", "Benfica", "Stade de Reims")),
        q("من فاز بكأس العالم 1994؟", "Who won the 1994 World Cup?", 3, "البرازيل", "Brazil", listOf("إيطاليا", "السويد"), listOf("Italy", "Sweden")),
        q("من فاز بكأس العالم 1986؟", "Who won the 1986 World Cup?", 3, "الأرجنتين", "Argentina", listOf("ألمانيا الغربية", "إنجلترا"), listOf("West Germany", "England")),
        q("من سجل هدف «يد الله»؟", "Who scored the 'Hand of God' goal?", 3, "دييغو مارادونا", "Diego Maradona", listOf("ميسي", "روماريو"), listOf("Messi", "Romário")),
        q("من فاز بالدوري الإنجليزي 2015-16 مفاجأة؟", "Which club surprisingly won the 2015-16 Premier League?", 3, "ليستر سيتي", "Leicester City", listOf("توتنهام", "وست هام"), listOf("Tottenham", "West Ham")),
        q("من مدرب مانشستر يونايتد 1986-2013؟", "Who managed Manchester United from 1986 to 2013?", 3, "أليكس فيرغسون", "Alex Ferguson", listOf("ماتيو بوسبي", "ديفيد مويز"), listOf("Matt Busby", "David Moyes")),
        q("من الهداف التاريخي للدوري الإنجليزي؟", "Who is the Premier League's all-time top scorer?", 3, "آلن شيرر", "Alan Shearer", listOf("واين روني", "هاري كين"), listOf("Wayne Rooney", "Harry Kane")),
        q("من فاز بكأس القارات 2017؟", "Who won the 2017 Confederations Cup?", 3, "ألمانيا", "Germany", listOf("تشيلي", "البرتغال"), listOf("Chile", "Portugal")),
        q("من فاز بدوري الأبطال 2012 في ميونخ؟", "Who won the 2012 Champions League in Munich?", 3, "تشيلسي", "Chelsea", listOf("ريال مدريد", "ليفربول"), listOf("Real Madrid", "Liverpool")),
        q("من شاركت كوريا الجنوبية بتنظيم مونديال 2002؟", "Which country co-hosted the 2002 World Cup with South Korea?", 3, "اليابان", "Japan", listOf("الصين", "أستراليا"), listOf("China", "Australia")),
        q("من هداف كأس العالم 2014؟", "Who was the top scorer at the 2014 World Cup?", 3, "خاميس رودريغيز", "James Rodríguez", listOf("ميسي", "مولر"), listOf("Messi", "Müller")),
        q("من فاز بكأس آسيا 2015؟", "Who won the 2015 Asian Cup?", 3, "أستراليا", "Australia", listOf("كوريا الجنوبية", "اليابان"), listOf("South Korea", "Japan")),
        q("من فاز بخليجي 25 في البصرة؟", "Who won the 25th Gulf Cup in Basra?", 3, "العراق", "Iraq", listOf("عُمان", "السعودية"), listOf("Oman", "Saudi Arabia")),
        q("من فاز بدوري أبطال آسيا 2019؟", "Who won the 2019 AFC Champions League?", 3, "الهلال", "Al-Hilal", listOf("النصر", "الاتحاد"), listOf("Al-Nassr", "Al-Ittihad")),
        q("من فاز بكأس العالم للأندية 2022؟", "Who won the 2022 Club World Cup?", 3, "ريال مدريد", "Real Madrid", listOf("الهلال", "فلامنغو"), listOf("Al-Hilal", "Flamengo")),
        q("من مدرب المغرب في مونديال 2022؟", "Who coached Morocco at the 2022 World Cup?", 3, "وليد الركراكي", "Walid Regragui", listOf("هيرفي رينارد", "حليلوزيتش"), listOf("Hervé Renard", "Vahid Halilhodžić")),
        q("كم هدفًا سجل ميسي في مونديال 2022؟", "How many goals did Messi score at the 2022 World Cup?", 3, "7", "7", listOf("5", "8", "6"), listOf("5", "8", "6")),
        q("من فاز بالدوري الإسباني 2020-21؟", "Who won La Liga in 2020-21?", 3, "أتلتيكو مدريد", "Atletico Madrid", listOf("ريال مدريد", "برشلونة"), listOf("Real Madrid", "Barcelona")),
        q("من أغلى لاعب في تاريخ الانتقالات؟", "Who is the most expensive player in transfer history?", 3, "نيمار", "Neymar", listOf("مبابي", "كوتينيو"), listOf("Mbappé", "Coutinho")),
        q("من حارس الأرجنتين في مونديال 2022؟", "Who was Argentina's goalkeeper at the 2022 World Cup?", 3, "إميليانو مارتينيز", "Emiliano Martínez", listOf("فرانكو أرماني", "رولي"), listOf("Franco Armani", "Rulli")),
        q("أي نادٍ فاز بالثلاثية موسم 1998-99؟", "Which club won the treble in 1998-99?", 3, "مانشستر يونايتد", "Manchester United", listOf("أرسنال", "ليفربول"), listOf("Arsenal", "Liverpool")),
        q("من الهداف التاريخي للدوري الإسباني؟", "Who is La Liga's all-time top scorer?", 3, "ليونيل ميسي", "Lionel Messi", listOf("كريستيانو رونالدو", "تيلمو زارا"), listOf("Cristiano Ronaldo", "Telmo Zarra")),
        q("أي دولة الأكثر تتويجًا بكأس أمم أفريقيا؟", "Which country has won the most Africa Cups of Nations?", 3, "مصر", "Egypt", listOf("الكاميرون", "غانا"), listOf("Cameroon", "Ghana")),
        q("من فاز بكأس العالم 1990؟", "Who won the 1990 World Cup?", 3, "ألمانيا الغربية", "West Germany", listOf("الأرجنتين", "إيطاليا"), listOf("Argentina", "Italy")),
        q("من سجل هدف الفوز لألمانيا في نهائي 2014؟", "Who scored Germany's winning goal in the 2014 final?", 3, "ماريو غوتسه", "Mario Götze", listOf("توماس مولر", "كلوزه", "شورله"), listOf("Thomas Müller", "Klose", "Schürrle")),
        q("من الحارس الوحيد الفائز بالكرة الذهبية؟", "Who is the only goalkeeper to win the Ballon d'Or?", 3, "ليف ياشين", "Lev Yashin", listOf("دي خيا", "مانويل نوير", "بوفون"), listOf("De Gea", "Manuel Neuer", "Buffon")),
        q("من سجل أسرع هدف في تاريخ المونديال؟", "Who scored the fastest goal in World Cup history?", 3, "هاكان شوكور", "Hakan Şükür", listOf("ديمبسي", "كيم"), listOf("Dempsey", "Kim")),
        q("من سجل 13 هدفًا في نسخة مونديال واحدة؟", "Who scored 13 goals in a single World Cup?", 3, "جوست فونتين", "Just Fontaine", listOf("غيرد مولر", "كلوزه", "رونالدو"), listOf("Gerd Müller", "Klose", "Ronaldo")),
        q("من أدار نهائي مونديال 2022؟", "Who refereed the 2022 World Cup final?", 3, "شيمون مارسينياك", "Szymon Marciniak", listOf("ميخائيل أوليفر", "أنتوني تايلور", "فيليكس برايش"), listOf("Michael Oliver", "Anthony Taylor", "Felix Brych")),
        q("من سجل آخر ركلة لإيطاليا في نهائي 2006؟", "Who scored Italy's last penalty in the 2006 final?", 3, "فابيو غروسو", "Fabio Grosso", listOf("توتي", "بيرلو", "دي روسي"), listOf("Totti", "Pirlo", "De Rossi")),
        q("في أي عام أُقيم أول مونديال للسيدات؟", "In which year was the first Women's World Cup held?", 3, "1991", "1991", listOf("1995", "1987", "1999"), listOf("1995", "1987", "1999")),
        q("من الهداف التاريخي لكأس أمم أفريقيا؟", "Who is the all-time top scorer in the Africa Cup of Nations?", 3, "صامويل إيتو", "Samuel Eto'o", listOf("حسام حسن", "دروغبا"), listOf("Hossam Hassan", "Drogba")),
        q("ما نتيجة نهائي 2022 قبل الترجيح؟", "What was the score of the 2022 final before the shootout?", 3, "3-3", "3-3", listOf("2-2", "4-4", "1-1"), listOf("2-2", "4-4", "1-1")),
        q("من أول من سجل هاتريك في نهائي مونديال؟", "Who was the first to score a hat-trick in a World Cup final?", 3, "جيف هيرست", "Geoff Hurst", listOf("بيليه", "مبابي"), listOf("Pelé", "Mbappé")),
        q("ما اسم ملعب دورتموند؟", "What is Dortmund's stadium called?", 3, "سيغنال إيدونا بارك", "Signal Iduna Park", listOf("أليانز أرينا", "أولمبياشتاديون"), listOf("Allianz Arena", "Olympiastadion")),
        q("من المدرب الأكثر فوزًا بدوري الأبطال؟", "Which manager has won the most Champions League titles?", 3, "كارلو أنشيلوتي", "Carlo Ancelotti", listOf("زيدان", "فيرغسون", "غوارديولا"), listOf("Zidane", "Ferguson", "Guardiola")),
        q("من فاز بالكرة الذهبية 2024؟", "Who won the 2024 Ballon d'Or?", 3, "رودري", "Rodri", listOf("فينيسيوس", "بيلينغهام"), listOf("Vinícius", "Bellingham")),
        q("من الهداف التاريخي دوليًا؟", "Who is the all-time top international scorer?", 3, "كريستيانو رونالدو", "Cristiano Ronaldo", listOf("علي دائي", "ميسي"), listOf("Ali Daei", "Messi")),

        // Level 4 (G.O.A.T)
        q("من سجل أسرع هاتريك في الدوري الإنجليزي؟", "Who scored the fastest hat-trick in Premier League history?", 4, "ساديو ماني", "Sadio Mané", listOf("أغويرو", "هنري"), listOf("Agüero", "Henry")),
        q("من فاز بكأس الاتحاد الأوروبي 2000 على أرسنال؟", "Who beat Arsenal in the 2000 UEFA Cup final?", 4, "غلطة سراي", "Galatasaray", listOf("فالنسيا", "بورتو"), listOf("Valencia", "Porto")),
        q("من أصغر لاعب شارك في الدوري الإنجليزي؟", "Who is the youngest player to play in the Premier League?", 4, "إيثان نوانيري", "Ethan Nwaneri", listOf("هارفي إليوت", "هاري ويلسون"), listOf("Harvey Elliott", "Harry Wilson")),
        q("من أكثر لاعب خوضًا لمباريات كأس العالم؟", "Who has played the most World Cup matches?", 4, "ليونيل ميسي", "Lionel Messi", listOf("لوثار ماتيوس", "باولو مالديني"), listOf("Lothar Matthäus", "Paolo Maldini")),
        q("من فاز بكأس العالم لاعبًا ثم مدربًا؟", "Who won the World Cup as a player and later as a coach?", 4, "ماريو زاغالو", "Mario Zagallo", listOf("يواخيم لوف", "كارلو أنشيلوتي"), listOf("Joachim Löw", "Carlo Ancelotti")),
        q("من أول أفريقي يفوز بالكرة الذهبية؟", "Who was the first African to win the Ballon d'Or?", 4, "جورج ويا", "George Weah", listOf("ساديو ماني", "صامويل إيتو", "دروغبا"), listOf("Sadio Mané", "Samuel Eto'o", "Drogba")),
        q("كم هدفًا سجل كلوزه في المونديال؟", "How many goals did Klose score at the World Cup?", 4, "16", "16", listOf("15", "14", "13"), listOf("15", "14", "13")),
        q("من بطل الدوري الإنجليزي الممتاز 1992-93؟", "Who won the Premier League in 1992-93?", 4, "مانشستر يونايتد", "Manchester United", listOf("بلاكبيرن", "أستون فيلا", "ليدز"), listOf("Blackburn", "Aston Villa", "Leeds")),
        q("من بطل كأس آسيا الأولى 1956؟", "Who won the first Asian Cup in 1956?", 4, "كوريا الجنوبية", "South Korea", listOf("إيران", "إسرائيل", "الهند"), listOf("Iran", "Israel", "India")),
        q("من هداف مونديال 2018؟", "Who was the top scorer at the 2018 World Cup?", 4, "هاري كين", "Harry Kane", listOf("مبابي", "لوكاكو"), listOf("Mbappé", "Lukaku")),
        q("من أول لاعب فاز بالكرة الذهبية؟", "Who was the first player to win the Ballon d'Or?", 4, "ستانلي ماثيوز", "Stanley Matthews", listOf("ألفريدو دي ستيفانو", "ريمون كوبا", "ديني لو"), listOf("Alfredo Di Stéfano", "Raymond Kopa", "Denis Law")),
        q("في أي عام فاز نوتنغهام فورست بأول كأس أوروبية؟", "In which year did Nottingham Forest win their first European Cup?", 4, "1979", "1979", listOf("1978", "1980", "1977"), listOf("1978", "1980", "1977")),
        q("من سجل هدف الفوز لليونان في نهائي يورو 2004؟", "Who scored Greece's winner in the Euro 2004 final?", 4, "أنجيلوس خاريستياس", "Angelos Charisteas", listOf("ثيودوروس زاغوراكيس", "ديميتريس ديامانتيديس"), listOf("Theodoros Zagorakis", "Dimitrios Diamantidis")),
        q("كم هدفًا سجل بيليه في نهائيات كأس العالم؟", "How many World Cup goals did Pelé score?", 4, "12", "12", listOf("14", "10", "13"), listOf("14", "10", "13")),
        q("من أدار نهائي مونديال 1966؟", "Who refereed the 1966 World Cup final?", 4, "غوتفريد دينست", "Gottfried Dienst", listOf("كين أستون", "آرثر إليس"), listOf("Ken Aston", "Arthur Ellis")),
        q("في أي عام تأسس الاتحاد الدولي لكرة القدم (فيفا)؟", "In which year was FIFA founded?", 4, "1904", "1904", listOf("1900", "1912", "1930"), listOf("1900", "1912", "1930")),
        q("من مدرب اليونان بطلة يورو 2004؟", "Who managed Greece to the Euro 2004 title?", 4, "أوتو ريهاغل", "Otto Rehhagel", listOf("فابيو كابيلو", "فيليبي سكولاري", "جوس هيدينك"), listOf("Fabio Capello", "Luiz Felipe Scolari", "Guus Hiddink")),
        q("في أي ملعب أُقيم نهائي مونديال 1930؟", "In which stadium was the 1930 World Cup final played?", 4, "سينتيناريو", "Estadio Centenario", listOf("ماراكانا", "ويمبلي", "أزتيكا"), listOf("Maracanã", "Wembley", "Azteca")),
        q("من سجل أول هدف في تاريخ كأس العالم؟", "Who scored the first goal in World Cup history?", 4, "لوسيان لوران", "Lucien Laurent", listOf("غييرمو ستابيلي", "بيدرو كيا"), listOf("Guillermo Stábile", "Pedro Cea")),
        q("من نال الحذاء الذهبي في مونديال 1982؟", "Who won the Golden Boot at the 1982 World Cup?", 4, "باولو روسي", "Paolo Rossi", listOf("زيكو", "كارل-هاينز رومينيغه"), listOf("Zico", "Karl-Heinz Rummenigge")),
        q("من سجل أسرع هدف في تاريخ دوري أبطال أوروبا (10 ثوانٍ)؟", "Who scored the fastest goal in Champions League history (10 seconds)?", 4, "روي ماكاي", "Roy Makaay", listOf("ليفاندوفسكي", "فرانك ريبيري", "ديدييه دروغبا"), listOf("Lewandowski", "Franck Ribéry", "Didier Drogba")),

        // Open-ended questions
        openQ(
            "اذكر لاعبًا كان في قائمة تشيلسي في 2023",
            "Name a player who was in Chelsea's squad in 2023",
            listOf(
                listOf("كانتي", "ستيرلينغ", "ماونت", "إنزو فرنانديز", "كوليبالي", "ثياغو سيلفا", "ميندي", "هافرتز"),
                listOf("فوفانا", "كوكوريلا", "جاكسون", "ريس جيمس", "تشيلويل", "أزبيليكويتا", "غالاغر", "مودريك", "فيليكس", "نكونكو"),
                listOf("بالمر", "بروجا", "كيبا", "بادياشيل", "أوباميانغ", "غوستو", "تشوكويميكا", "تشالوبا"),
                listOf("بيتينيلي", "لويس هول", "همفريز", "داترو فوفانا", "بيرغستروم", "جيلكريست")
            ),
            listOf(
                listOf("Kante", "Sterling", "Mount", "Enzo Fernandez", "Koulibaly", "Thiago Silva", "Mendy", "Havertz"),
                listOf("Fofana", "Cucurella", "Jackson", "Reece James", "Chilwell", "Azpilicueta", "Gallagher", "Mudryk", "Felix", "Nkunku"),
                listOf("Palmer", "Broja", "Kepa", "Badiashile", "Aubameyang", "Gusto", "Chukwuemeka", "Chalobah"),
                listOf("Bettinelli", "Lewis Hall", "Humphreys", "Datro Fofana", "Bergstrom", "Gilchrist")
            )
        ),
        openQ(
            "اذكر لاعبًا من قائمة الأرجنتين الفائزة بمونديال 2022",
            "Name a player from Argentina's 2022 World Cup-winning squad",
            listOf(
                listOf("ميسي", "دي ماريا", "إميليانو مارتينيز", "جوليان ألفاريز", "لاوتارو مارتينيز", "دي بول"),
                listOf("ماك أليستر", "إنزو فرنانديز", "ديبالا", "روميرو", "أوتامندي", "ليساندرو مارتينيز", "مولينا", "أكونيا", "باريديس"),
                listOf("تاغليافيكو", "مونتييل", "بيزيلا", "كوريا", "ألمادا", "نيكولاس غونزاليس", "باليسيوس", "فوييث", "أرماني"),
                listOf("روللي", "غيدو رودريغيز", "أليخاندرو غوميز")
            ),
            listOf(
                listOf("Messi", "Di Maria", "Emiliano Martinez", "Julian Alvarez", "Lautaro Martinez", "De Paul"),
                listOf("Mac Allister", "Enzo Fernandez", "Dybala", "Romero", "Otamendi", "Lisandro Martinez", "Molina", "Acuna", "Paredes"),
                listOf("Tagliafico", "Montiel", "Pezzella", "Correa", "Almada", "Nicolas Gonzalez", "Palacios", "Foyth", "Armani"),
                listOf("Rulli", "Guido Rodriguez", "Alejandro Gomez")
            )
        ),
        openQ(
            "اذكر لاعبًا عربيًا لعب في الدوري الإنجليزي الممتاز",
            "Name an Arab player who played in the Premier League",
            listOf(
                listOf("صلاح", "محرز"),
                listOf("النني", "زياش", "مرموش", "بوفال", "حجازي", "المحمدي"),
                listOf("تريزيغيه", "شاماخ", "عمرابط", "صبحي", "ميدو"),
                listOf("الخزري", "غالي")
            ),
            listOf(
                listOf("Salah", "Mahrez"),
                listOf("Elneny", "Ziyech", "Marmoush", "Boufal", "Hegazi", "Elmohamady"),
                listOf("Trezeguet", "Chamakh", "Amrabat", "Sobhi", "Mido"),
                listOf("Khazri", "Ghaly")
            )
        ),
        openQ(
            "اذكر نادٍ فاز بدوري أبطال أوروبا",
            "Name a club that has won the European Champions League",
            listOf(
                listOf("ريال مدريد", "برشلونة", "ليفربول", "بايرن ميونخ", "ميلان"),
                listOf("مانشستر يونايتد", "تشيلسي", "إنتر", "مانشستر سيتي", "يوفنتوس", "باريس سان جيرمان", "أياكس"),
                listOf("بورتو", "بنفيكا", "دورتموند", "مارسيليا", "أستون فيلا", "نوتنغهام فورست", "هامبورغ"),
                listOf("ستيوا بوخارست", "ريد ستار", "فينورد", "أيندهوفن", "سلتيك")
            ),
            listOf(
                listOf("Real Madrid", "Barcelona", "Liverpool", "Bayern Munich", "AC Milan"),
                listOf("Manchester United", "Chelsea", "Inter Milan", "Manchester City", "Juventus", "Paris Saint-Germain", "Ajax"),
                listOf("Porto", "Benfica", "Dortmund", "Marseille", "Aston Villa", "Nottingham Forest", "Hamburg"),
                listOf("Steaua Bucharest", "Red Star Belgrade", "Feyenoord", "PSV Eindhoven", "Celtic")
            )
        ),
        openQ(
            "اذكر لاعبًا سجل هدفًا في نهائي كأس العالم",
            "Name a player who scored in a World Cup final",
            listOf(
                listOf("مبابي", "ميسي", "زيدان", "بيليه", "رونالدو", "دي ماريا"),
                listOf("غوتسه", "إنييستا", "غريزمان", "بوغبا", "ماتيراتسي", "هيرست", "بريمه", "كيمبس"),
                listOf("بيتي", "بيريتشيتش", "مولر", "بريتنر", "تارديلي", "روسي", "ألتوبيلي", "فالدانو", "جيرزينيو", "كارلوس ألبرتو", "فافا", "زاغالو"),
                listOf("غيجيا", "شيافينو", "بوشكاش", "هلموت ران", "زيتو", "أمارلدو", "بيرتوني")
            ),
            listOf(
                listOf("Mbappé", "Messi", "Zidane", "Pelé", "Ronaldo", "Di María"),
                listOf("Götze", "Iniesta", "Griezmann", "Pogba", "Materazzi", "Hurst", "Brehme", "Kempes"),
                listOf("Petit", "Perisic", "Müller", "Breitner", "Tardelli", "Rossi", "Altobelli", "Valdano", "Jairzinho", "Carlos Alberto", "Vava", "Zagallo"),
                listOf("Ghiggia", "Schiaffino", "Puskas", "Helmut Rahn", "Zito", "Amarildo", "Bertoni")
            )
        ),
        openQ(
            "اذكر دولة فازت بكأس أمم أفريقيا",
            "Name a country that has won the Africa Cup of Nations",
            listOf(
                listOf("مصر", "الكاميرون", "غانا", "نيجيريا"),
                listOf("الجزائر", "كوت ديفوار", "السنغال", "تونس", "المغرب"),
                listOf("زامبيا", "جنوب أفريقيا"),
                listOf("السودان", "إثيوبيا", "الكونغو الديمقراطية", "الكونغو برازافيل")
            ),
            listOf(
                listOf("Egypt", "Cameroon", "Ghana", "Nigeria"),
                listOf("Algeria", "Ivory Coast", "Senegal", "Tunisia", "Morocco"),
                listOf("Zambia", "South Africa"),
                listOf("Sudan", "Ethiopia", "DR Congo", "Congo")
            )
        )
    )
}
