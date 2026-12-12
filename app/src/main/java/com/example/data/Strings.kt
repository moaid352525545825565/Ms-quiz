package com.example.data

import com.example.model.AppLang
import com.example.model.ChangelogItem

object AppText {
    fun s(lang: AppLang, ar: String, en: String): String = if (lang == AppLang.EN) en else ar

    val CHANGELOG = listOf(
        ChangelogItem(
            version = "1.33",
            notesAr = listOf("مجال «أسئلة اللاعبين»: اكتب سؤالك (5 يوميًا) وتنحفظ الأسئلة ويلعبها كل اللاعبين"),
            notesEn = listOf("New \"Player Questions\" category: write your own question (5 per day) and it is saved for every player")
        ),
        ChangelogItem(
            version = "1.32",
            notesAr = listOf("زر ؟ بجانب رقم النسخة يعرض ما الجديد"),
            notesEn = listOf("A ? button next to the version number shows what's new")
        ),
        ChangelogItem(
            version = "1.31",
            notesAr = listOf(
                "مجال «اسأل أنت وهم يجاوبون» للغرفة: المضيف يكتب السؤال ويحكم على الإجابات",
                "مجالا النحو والإملاء (عربي فقط)",
                "رقم النسخة يزيد مع كل تعديل"
            ),
            notesEn = listOf(
                "New \"You Ask, They Answer\" room mode: the host writes the question and judges the answers",
                "Arabic grammar and spelling categories (Arabic only)",
                "The version number now increases with every update"
            )
        ),
        ChangelogItem(
            version = "1.30",
            notesAr = listOf(
                "اللغة الإنجليزية: كل القوائم والأسئلة مع زرّي AR/EN",
                "إخفاء مجال الدين الإسلامي بالإنجليزي",
                "إضافة رقم النسخة تحت الحقوق"
            ),
            notesEn = listOf(
                "English language: all menus and questions, with AR/EN buttons",
                "Islamic category hidden in English",
                "Version number added under the credits"
            )
        ),
        ChangelogItem(
            version = "≤1.29",
            notesAr = listOf(
                "TOP 10 اليوم للّعب الفردي",
                "بونص السرعة ⚡",
                "اللعب ضد الذكاء الاصطناعي",
                "غير متصل، والطرد، وزر الخروج في الغرفة",
                "مجالا القيمينق والرياضيات"
            ),
            notesEn = listOf(
                "Today's TOP 10 for solo play",
                "Speed bonus ⚡",
                "Play against the AI",
                "Offline status, kicking players, and an exit button in rooms",
                "Gaming and Math categories"
            )
        )
    )
}
