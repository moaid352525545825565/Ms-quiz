package com.example.model

import androidx.compose.ui.graphics.Color

enum class AppLang(val code: String) {
    AR("ar"),
    EN("en")
}

enum class CategoryId(
    val key: String,
    val titleAr: String,
    val titleEn: String,
    val shortAr: String,
    val shortEn: String,
    val emoji: String,
    val color1: Color,
    val color2: Color,
    val hiddenInEnglish: Boolean = false
) {
    GEN("gen", "أسئلة معلومات عامة", "General Knowledge", "عامة", "General", "💡", Color(0xFF6A4CFF), Color(0xFF3A2BB0)),
    GEO("geo", "أسئلة جغرافيا", "Geography", "جغرافيا", "Geography", "🌍", Color(0xFF0FA3B1), Color(0xFF145A8A)),
    ISLAM("islam", "أسئلة في الدين الإسلامي", "Islamic Knowledge", "إسلامي", "Islamic", "🕌", Color(0xFF1E9E63), Color(0xFF0B5D3B), hiddenInEnglish = true),
    FOOT("foot", "كرة القدم", "Football", "كرة قدم", "Football", "⚽", Color(0xFF2FB344), Color(0xFF1B7F3B)),
    GAME("game", "القيمينق", "Gaming", "قيمينق", "Gaming", "🎮", Color(0xFF7B2CBF), Color(0xFF4361EE)),
    MATH("math", "الرياضيات", "Math", "رياضيات", "Math", "🧮", Color(0xFF0FA3B1), Color(0xFF06A77D)),
    NAHW("nahw", "النحو", "Arabic Grammar", "نحو", "Grammar", "📚", Color(0xFFE76F51), Color(0xFF9D0208), hiddenInEnglish = true),
    IMLA("imla", "الإملاء", "Arabic Spelling", "إملاء", "Spelling", "✏️", Color(0xFF2A9D8F), Color(0xFF264653), hiddenInEnglish = true),
    ASK("ask", "اسأل أنت وهم يجاوبون", "You Ask, They Answer", "اسأل", "Ask", "🎤", Color(0xFF7B2CBF), Color(0xFF4361EE)),
    UQ("uq", "أسئلة اللاعبين", "Player Questions", "اللاعبين", "Players", "🧑‍🤝‍🧑", Color(0xFF06A77D), Color(0xFF118AB2), hiddenInEnglish = true),
    MIX("mix", "جميع المجالات (ميكس)", "All Topics (Mix)", "ميكس", "Mix", "🎲", Color(0xFFFF4D6D), Color(0xFFF77F00));

    fun title(lang: AppLang): String = if (lang == AppLang.EN) titleEn else titleAr
    fun shortTitle(lang: AppLang): String = if (lang == AppLang.EN) shortEn else shortAr

    companion object {
        fun fromKey(key: String): CategoryId = entries.firstOrNull { it.key == key } ?: GEN
        fun visibleFor(lang: AppLang): List<CategoryId> =
            entries.filter { !(lang == AppLang.EN && it.hiddenInEnglish) }
    }
}

enum class QuizLevel(val value: Int, val points: Int, val labelAr: String, val labelEn: String) {
    COMMON(1, 25, "مكرر", "Common"),
    NOT_BAD(2, 50, "مُش بطال!", "Not Bad!"),
    PRO(3, 75, "دافور!", "Pro!"),
    GOAT(4, 100, "G.O.A.T", "G.O.A.T");

    fun label(lang: AppLang): String = if (lang == AppLang.EN) labelEn else labelAr

    companion object {
        fun fromValue(v: Int): QuizLevel = entries.firstOrNull { it.value == v } ?: COMMON
    }
}

enum class AiDifficulty(val index: Int, val labelAr: String, val labelEn: String, val descAr: String, val descEn: String, val emoji: String) {
    EASY(0, "سهل", "Easy", "يغلط كثير ويجاوب ببطء", "Makes many mistakes and answers slowly", "😊"),
    MEDIUM(1, "متوسط", "Medium", "تحدٍّ متوازن", "A balanced challenge", "😎"),
    HARD(2, "صعب", "Hard", "سريع ودقيق", "Fast and accurate", "🔥");

    fun label(lang: AppLang): String = if (lang == AppLang.EN) labelEn else labelAr
    fun desc(lang: AppLang): String = if (lang == AppLang.EN) descEn else descAr
}

data class RawQuestion(
    val textAr: String,
    val textEn: String? = null,
    val level: Int, // 1..4, or 0 for open-ended ('o')
    val correctAr: String = "",
    val correctEn: String? = null,
    val wrongsAr: List<String> = emptyList(),
    val wrongsEn: List<String>? = null,
    val isOpenEnded: Boolean = false,
    val openTiersAr: List<List<String>> = emptyList(),
    val openTiersEn: List<List<String>>? = null,
    val strictMode: Int = 0, // 0=normal, 1=imla, 2=nahw
    val author: String? = null,
    val isGenerated: Boolean = false,
    val isUserQuestion: Boolean = false
)

data class ActiveQuestion(
    val text: String,
    val level: Int, // 0 = open-ended, 1..4 = leveled
    val options: List<String>,
    val correctIndex: Int,
    val correctText: String,
    val openTiers: List<List<String>> = emptyList(),
    val strictMode: Int = 0,
    val author: String? = null
) {
    val isOpenEnded: Boolean get() = level == 0
}

data class RoundSettings(
    val questionCount: Int = 10,
    val timeSeconds: Int = 20,
    val isTypingMode: Boolean = false,
    val maxAttempts: Int = 2,
    val goatCount: Int = -1 // -1 = Auto (1-2)
)

data class LeaderboardEntry(
    val name: String,
    val score: Int,
    val timestamp: Long
)

data class PlayerScoreRow(
    val id: String,
    val name: String,
    val score: Int,
    val gained: Int = 0,
    val speedBonus: Int = 0,
    val isCorrect: Boolean = false,
    val hasAnswered: Boolean = false,
    val isOffline: Boolean = false,
    val missCount: Int = 0,
    val wasKicked: Boolean = false
)

data class AskPlayerAnswer(
    val playerId: String,
    val name: String,
    val answer: String,
    val answeredAt: Long,
    val judgment: Boolean? = null,
    val gained: Int = 0,
    val speedBonus: Int = 0,
    val isOffline: Boolean = false
)

data class RoomMember(
    val id: String,
    val name: String,
    val isHost: Boolean,
    val isOffline: Boolean = false
)

data class ChangelogItem(
    val version: String,
    val notesAr: List<String>,
    val notesEn: List<String>
)

sealed class AppScreen {
    data object NameEntry : AppScreen()
    data object CategorySelect : AppScreen()
    data object ModeSelect : AppScreen()
    data object SoloLobby : AppScreen()
    data object AiDifficultySelect : AppScreen()
    data object JoinRoom : AppScreen()
    data object WriteQuestion : AppScreen()
    data object RoomLobby : AppScreen()
    data object Playing : AppScreen()
    data object AskHostCompose : AppScreen()
    data object AskHostJudge : AppScreen()
    data object AskGuestWait : AppScreen()
    data object AskGuestAnswer : AppScreen()
    data object AskReveal : AppScreen()
    data object FinalResults : AppScreen()
}
