package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.QuizSoundEffects
import com.example.data.AppText
import com.example.data.FirebaseQuizRepository
import com.example.data.QuestionBank
import com.example.data.RemoteRoomSnapshot
import com.example.model.ActiveQuestion
import com.example.model.AiDifficulty
import com.example.model.AppLang
import com.example.model.AppScreen
import com.example.model.AskPlayerAnswer
import com.example.model.CategoryId
import com.example.model.LeaderboardEntry
import com.example.model.PlayerScoreRow
import com.example.model.RawQuestion
import com.example.model.RoomMember
import com.example.model.RoundSettings
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.UUID
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.random.Random

data class QuizUiState(
    val screen: AppScreen = AppScreen.NameEntry,
    val lang: AppLang = AppLang.AR,
    val playerName: String = "",
    val selectedCategory: CategoryId? = null,
    val isSoloMode: Boolean = false,
    val aiDifficulty: AiDifficulty? = null,
    val isHost: Boolean = true,
    val roomCode: String? = null,
    val isRandom1v1: Boolean = false,
    val roomMembers: List<RoomMember> = emptyList(),
    val settings: RoundSettings = RoundSettings(),
    val isLoading: Boolean = false,
    val loadingMessage: String = "",
    val errorMessage: String? = null,
    val showChangelog: Boolean = false,
    val showLeaveConfirm: Boolean = false,
    val pendingLangSwitch: AppLang? = null,
    val countdownText: String = "",
    val lbCategory: CategoryId = CategoryId.GEN,
    val lbEntries: List<LeaderboardEntry> = emptyList(),
    val lbLoading: Boolean = false,
    val lbError: Boolean = false,
    val uqUsedToday: Int = 0,
    val uqFeedback: String? = null,
    val uqSavedSuccess: Boolean = false,
    val questionIndex: Int = 0,
    val totalQuestions: Int = 10,
    val currentQuestion: ActiveQuestion? = null,
    val timeRemaining: Int = 20,
    val totalDuration: Int = 20,
    val hasLockedAnswer: Boolean = false,
    val chosenOptionIndex: Int = -1,
    val typingAttemptsLeft: Int = 2,
    val answerFeedback: String? = null,
    val lastGainedLevel: Int = 0,
    val lastGainedPoints: Int = 0,
    val lastSpeedBonus: Int = 0,
    val fxTriggerKey: Long = 0L,
    val isRevealPhase: Boolean = false,
    val scoreBoard: List<PlayerScoreRow> = emptyList(),
    val hostOfflineBannerSeconds: Int? = null,
    val askNumber: Int = 0,
    val askQuestionText: String = "",
    val askSelectedLevel: Int = 1,
    val askPlayerRows: List<AskPlayerAnswer> = emptyList(),
    val askGuestSubmitted: Boolean = false
)

class QuizViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = FirebaseQuizRepository(application)
    private val sfx = QuizSoundEffects(application)

    private val _ui = MutableStateFlow(
        QuizUiState(
            lang = repo.getSavedLang(),
            playerName = repo.getSavedName(),
            countdownText = repo.countdownToSaudiMidnightText(repo.getSavedLang())
        )
    )
    val ui: StateFlow<QuizUiState> = _ui.asStateFlow()

    private val myPlayerId = "p_" + UUID.randomUUID().toString().take(8)
    private var localPlayers = linkedMapOf<String, LocalPlayer>()
    private var roundQuestions: List<ActiveQuestion> = emptyList()
    private var currentQIndex = -1
    private var questionStartMs = 0L
    private var fastPlayerId: String? = null
    private var isRoundRevealed = false
    private var userQuestionsCache: List<RawQuestion> = emptyList()

    private var timerJob: Job? = null
    private var aiJob: Job? = null
    private var revealJob: Job? = null
    private var roomSyncJob: Job? = null
    private var heartbeatJob: Job? = null
    private var lastHandledRoomPhaseKey = ""

    private data class LocalPlayer(
        val id: String,
        val name: String,
        var score: Int = 0,
        var hasAnswered: Boolean = false,
        var isCorrect: Boolean = false,
        var gained: Int = 0,
        var speedBonus: Int = 0,
        var attemptsUsed: Int = 0,
        var missCount: Int = 0
    )

    init {
        viewModelScope.launch {
            while (isActive) {
                val txt = repo.countdownToSaudiMidnightText(_ui.value.lang)
                _ui.update { it.copy(countdownText = txt) }
                delay(1000L)
            }
        }
    }

    // ===== Language & Changelog =====

    fun requestLanguageSwitch(target: AppLang) {
        val state = _ui.value
        if (target == state.lang) return
        val inActiveSession = state.screen in listOf(
            AppScreen.RoomLobby,
            AppScreen.Playing,
            AppScreen.AskHostCompose,
            AppScreen.AskHostJudge,
            AppScreen.AskGuestWait,
            AppScreen.AskGuestAnswer,
            AppScreen.AskReveal
        )
        if (inActiveSession) {
            _ui.update { it.copy(pendingLangSwitch = target) }
        } else {
            applyLanguage(target)
        }
    }

    fun confirmLanguageSwitch() {
        val target = _ui.value.pendingLangSwitch ?: return
        _ui.update { it.copy(pendingLangSwitch = null) }
        cleanupSession()
        applyLanguage(target)
        if (_ui.value.playerName.isNotBlank()) {
            _ui.update { it.copy(screen = AppScreen.CategorySelect, selectedCategory = null) }
            loadLeaderboard(_ui.value.lbCategory)
        } else {
            _ui.update { it.copy(screen = AppScreen.NameEntry) }
        }
    }

    fun dismissLanguageSwitch() {
        _ui.update { it.copy(pendingLangSwitch = null) }
    }

    private fun applyLanguage(lang: AppLang) {
        repo.saveLang(lang)
        val curLb = _ui.value.lbCategory
        val nextLb = if (lang == AppLang.EN && curLb.hiddenInEnglish) CategoryId.GEN else curLb
        _ui.update {
            it.copy(
                lang = lang,
                lbCategory = nextLb,
                countdownText = repo.countdownToSaudiMidnightText(lang)
            )
        }
        if (_ui.value.screen == AppScreen.CategorySelect) {
            loadLeaderboard(nextLb)
        }
    }

    fun toggleChangelog(show: Boolean) {
        _ui.update { it.copy(showChangelog = show) }
    }

    fun clearError() {
        _ui.update { it.copy(errorMessage = null) }
    }

    // ===== Navigation & Setup =====

    fun submitName(nameInput: String) {
        val trimmed = nameInput.trim().take(14)
        if (trimmed.isEmpty()) return
        repo.saveName(trimmed)
        _ui.update {
            it.copy(
                playerName = trimmed,
                screen = AppScreen.CategorySelect,
                selectedCategory = null
            )
        }
        loadLeaderboard(_ui.value.lbCategory)
    }

    fun selectCategory(category: CategoryId) {
        _ui.update {
            it.copy(
                selectedCategory = category,
                screen = AppScreen.ModeSelect,
                errorMessage = null
            )
        }
    }

    fun openSoloLobby() {
        val cat = _ui.value.selectedCategory ?: return
        _ui.update { it.copy(screen = AppScreen.SoloLobby, isSoloMode = true) }
        loadLeaderboard(cat)
    }

    fun openAiDifficultySelect() {
        _ui.update { it.copy(screen = AppScreen.AiDifficultySelect) }
    }

    fun openJoinRoom() {
        _ui.update { it.copy(screen = AppScreen.JoinRoom, errorMessage = null) }
    }

    fun openWriteQuestion() {
        _ui.update {
            it.copy(
                screen = AppScreen.WriteQuestion,
                uqFeedback = null,
                uqSavedSuccess = false
            )
        }
        viewModelScope.launch {
            val used = repo.getUsedDailyQuestions(_ui.value.playerName)
            _ui.update { it.copy(uqUsedToday = used) }
        }
    }

    fun navigateBack() {
        val s = _ui.value
        when (s.screen) {
            AppScreen.CategorySelect -> _ui.update { it.copy(screen = AppScreen.NameEntry) }
            AppScreen.ModeSelect -> _ui.update { it.copy(screen = AppScreen.CategorySelect, selectedCategory = null) }
            AppScreen.SoloLobby, AppScreen.AiDifficultySelect, AppScreen.JoinRoom, AppScreen.WriteQuestion ->
                _ui.update { it.copy(screen = AppScreen.ModeSelect, errorMessage = null) }
            AppScreen.RoomLobby -> requestLeaveRoom()
            AppScreen.FinalResults -> exitToCategories()
            AppScreen.Playing, AppScreen.AskHostCompose, AppScreen.AskHostJudge,
            AppScreen.AskGuestWait, AppScreen.AskGuestAnswer, AppScreen.AskReveal -> {
                if (s.roomCode != null) requestLeaveRoom() else exitToCategories()
            }
            AppScreen.NameEntry -> Unit
        }
    }

    fun exitToCategories() {
        cleanupSession()
        _ui.update {
            it.copy(
                screen = AppScreen.CategorySelect,
                selectedCategory = null,
                errorMessage = null
            )
        }
        loadLeaderboard(_ui.value.lbCategory)
    }

    // ===== Leaderboard =====

    fun loadLeaderboard(category: CategoryId) {
        _ui.update { it.copy(lbCategory = category, lbLoading = true, lbError = false) }
        viewModelScope.launch {
            val res = repo.getTop10(category)
            res.fold(
                onSuccess = { list ->
                    _ui.update { it.copy(lbEntries = list, lbLoading = false, lbError = false) }
                },
                onFailure = {
                    _ui.update { it.copy(lbEntries = emptyList(), lbLoading = false, lbError = true) }
                }
            )
        }
    }

    // ===== Player Questions (UQ) =====

    fun submitPlayerQuestion(qText: String, correct: String, w1: String, w2: String, w3: String, level: Int) {
        val lang = _ui.value.lang
        val q = qText.trim().take(200)
        val c = correct.trim().take(60)
        val wrongs = listOf(w1, w2, w3).map { it.trim().take(60) }.filter { it.isNotEmpty() }

        if (q.isEmpty() || c.isEmpty() || wrongs.size < 2) {
            _ui.update {
                it.copy(
                    uqSavedSuccess = false,
                    uqFeedback = AppText.s(
                        lang,
                        "اكتب السؤال والإجابة الصحيحة وإجابتين خاطئتين على الأقل",
                        "Write the question, the correct answer, and at least two wrong answers"
                    )
                )
            }
            return
        }
        if ((listOf(c) + wrongs).toSet().size < wrongs.size + 1) {
            _ui.update {
                it.copy(
                    uqSavedSuccess = false,
                    uqFeedback = AppText.s(lang, "الإجابات لازم تكون مختلفة", "The answers must be different")
                )
            }
            return
        }

        _ui.update { it.copy(uqFeedback = "...", uqSavedSuccess = false) }
        viewModelScope.launch {
            val res = repo.submitUserQuestion(q, c, wrongs, level, _ui.value.playerName)
            res.fold(
                onSuccess = { used ->
                    _ui.update {
                        it.copy(
                            uqUsedToday = used,
                            uqSavedSuccess = true,
                            uqFeedback = null
                        )
                    }
                },
                onFailure = { err ->
                    val msg = if (err.message == "LIMIT_REACHED") {
                        AppText.s(
                            lang,
                            "وصلت الحد اليومي (5 أسئلة). يتجدد 12 منتصف الليل بتوقيت السعودية",
                            "You reached the daily limit (5 questions). Resets at midnight, Saudi time"
                        )
                    } else {
                        AppText.s(lang, "تعذّر الحفظ، جرّب مرة ثانية", "Couldn't save, try again")
                    }
                    _ui.update { it.copy(uqSavedSuccess = false, uqFeedback = msg) }
                }
            )
        }
    }

    // ===== Local Solo & AI Games =====

    fun startSoloGame() {
        cleanupSession()
        localPlayers.clear()
        localPlayers[myPlayerId] = LocalPlayer(myPlayerId, _ui.value.playerName)
        _ui.update {
            it.copy(
                isHost = true,
                isSoloMode = true,
                aiDifficulty = null,
                roomCode = null,
                isRandom1v1 = false,
                settings = RoundSettings()
            )
        }
        beginLocalRound()
    }

    fun startAiGame(difficulty: AiDifficulty) {
        cleanupSession()
        val lang = _ui.value.lang
        localPlayers.clear()
        localPlayers[myPlayerId] = LocalPlayer(myPlayerId, _ui.value.playerName)
        val botName = "🤖 AI · ${difficulty.label(lang)}"
        localPlayers["bot"] = LocalPlayer("bot", botName)
        _ui.update {
            it.copy(
                isHost = true,
                isSoloMode = false,
                aiDifficulty = difficulty,
                roomCode = null,
                isRandom1v1 = false,
                settings = RoundSettings()
            )
        }
        beginLocalRound()
    }

    private fun beginLocalRound() {
        val cat = _ui.value.selectedCategory ?: CategoryId.GEN
        val lang = _ui.value.lang
        val settings = _ui.value.settings

        viewModelScope.launch {
            if (cat == CategoryId.UQ) {
                _ui.update { it.copy(isLoading = true, loadingMessage = AppText.s(lang, "جاري تحميل الأسئلة...", "Loading questions...")) }
                userQuestionsCache = repo.fetchUserQuestions()
                _ui.update { it.copy(isLoading = false) }
                if (userQuestionsCache.size < 3) {
                    _ui.update {
                        it.copy(
                            errorMessage = AppText.s(
                                lang,
                                "ما فيه أسئلة كافية لسا في مجال أسئلة اللاعبين — اكتب أسئلتك!",
                                "Not enough player questions yet — write some!"
                            )
                        )
                    }
                    return@launch
                }
            }
            val pool = QuestionBank.getPoolForCategory(cat, lang, userQuestionsCache)
            roundQuestions = QuestionBank.pickQuestions(pool, settings.questionCount, settings.isTypingMode, settings.goatCount, lang)
            localPlayers.values.forEach { it.score = 0; it.missCount = 0 }
            currentQIndex = -1
            nextLocalQuestion()
        }
    }

    private fun nextLocalQuestion() {
        timerJob?.cancel()
        aiJob?.cancel()
        revealJob?.cancel()

        currentQIndex++
        if (currentQIndex >= roundQuestions.size) {
            val board = localPlayers.values.map {
                PlayerScoreRow(it.id, it.name, it.score)
            }.sortedByDescending { it.score }

            _ui.update {
                it.copy(
                    screen = AppScreen.FinalResults,
                    scoreBoard = board,
                    isRevealPhase = false
                )
            }
            if (_ui.value.isSoloMode) {
                val cat = _ui.value.selectedCategory ?: CategoryId.GEN
                val myScore = localPlayers[myPlayerId]?.score ?: 0
                if (myScore > 0) {
                    viewModelScope.launch {
                        repo.submitTop10Score(cat, _ui.value.playerName, myScore)
                        loadLeaderboard(cat)
                    }
                } else {
                    loadLeaderboard(cat)
                }
            }
            return
        }

        isRoundRevealed = false
        fastPlayerId = null
        localPlayers.values.forEach {
            it.hasAnswered = false
            it.isCorrect = false
            it.gained = 0
            it.speedBonus = 0
            it.attemptsUsed = 0
        }

        val q = roundQuestions[currentQIndex]
        val duration = _ui.value.settings.timeSeconds
        questionStartMs = System.currentTimeMillis()

        _ui.update {
            it.copy(
                screen = AppScreen.Playing,
                questionIndex = currentQIndex + 1,
                totalQuestions = roundQuestions.size,
                currentQuestion = q,
                timeRemaining = duration,
                totalDuration = duration,
                hasLockedAnswer = false,
                chosenOptionIndex = -1,
                typingAttemptsLeft = it.settings.maxAttempts,
                answerFeedback = null,
                lastGainedLevel = 0,
                lastGainedPoints = 0,
                lastSpeedBonus = 0,
                isRevealPhase = false
            )
        }

        timerJob = viewModelScope.launch {
            var rem = duration
            while (rem > 0 && isActive) {
                delay(1000L)
                rem--
                _ui.update { it.copy(timeRemaining = max(rem, 0)) }
            }
            if (isActive) revealLocalQuestion()
        }

        _ui.value.aiDifficulty?.let { diff ->
            val delayMs = computeBotDelayMs(diff.index, duration)
            aiJob = viewModelScope.launch {
                delay(delayMs)
                performBotMove(diff.index, q)
            }
        }
    }

    private fun computeBotDelayMs(diffIdx: Int, durationSec: Int): Long {
        val factor = listOf(0.55, 0.40, 0.25)[diffIdx] * (0.5 + Random.nextDouble())
        val bounded = min(0.85, factor) * durationSec * 1000.0
        return max(1500.0, bounded).toLong()
    }

    private fun performBotMove(diffIdx: Int, q: ActiveQuestion) {
        val bot = localPlayers["bot"] ?: return
        if (bot.hasAnswered || isRoundRevealed) return
        val aiProbs = listOf(
            listOf(0.85, 0.60, 0.35, 0.15),
            listOf(0.95, 0.80, 0.60, 0.35),
            listOf(0.99, 0.92, 0.80, 0.60)
        )
        val lv = if (q.isOpenEnded) {
            val exp = listOf(2.2, 1.4, 0.9)[diffIdx]
            1 + (Random.nextDouble().pow(exp) * 4).toInt().coerceIn(0, 3)
        } else {
            val p = aiProbs[diffIdx][(q.level - 1).coerceIn(0, 3)]
            if (Random.nextDouble() < p) q.level else 0
        }
        val pts = RoomEngine.pointsForLevel(lv)
        var bonus = 0
        if (lv > 0 && fastPlayerId == null) {
            fastPlayerId = "bot"
            bonus = 10
        }
        bot.hasAnswered = true
        bot.isCorrect = lv > 0
        bot.gained = pts
        bot.speedBonus = bonus
        bot.score += pts + bonus
        if (localPlayers.values.all { it.hasAnswered }) {
            revealLocalQuestion()
        }
    }

    private fun revealLocalQuestion() {
        if (isRoundRevealed) return
        isRoundRevealed = true
        timerJob?.cancel()
        aiJob?.cancel()

        val board = localPlayers.values.map { p ->
            PlayerScoreRow(
                id = p.id,
                name = p.name,
                score = p.score,
                gained = p.gained,
                speedBonus = p.speedBonus,
                isCorrect = p.isCorrect,
                hasAnswered = p.hasAnswered,
                missCount = p.missCount
            )
        }.sortedByDescending { it.score }

        _ui.update {
            it.copy(
                isRevealPhase = true,
                hasLockedAnswer = true,
                scoreBoard = board
            )
        }

        revealJob = viewModelScope.launch {
            delay(3000L)
            nextLocalQuestion()
        }
    }

    // ===== Answering (Both Local & Multiplayer) =====

    fun pickOption(index: Int) {
        val state = _ui.value
        val q = state.currentQuestion ?: return
        if (state.hasLockedAnswer || state.isRevealPhase) return

        if (state.roomCode == null) {
            val me = localPlayers[myPlayerId] ?: return
            val lv = RoomEngine.evaluateChoiceAnswer(q, index)
            val pts = RoomEngine.pointsForLevel(lv)
            val bonus = if (lv > 0) computeLocalSpeedBonus(myPlayerId) else 0
            me.hasAnswered = true
            me.isCorrect = lv > 0
            me.gained = pts
            me.speedBonus = bonus
            me.score += pts + bonus

            triggerAnswerFeedback(lv, pts, bonus, index)
            if (localPlayers.values.all { it.hasAnswered }) {
                revealLocalQuestion()
            }
        } else {
            val lv = RoomEngine.evaluateChoiceAnswer(q, index)
            val pts = RoomEngine.pointsForLevel(lv)
            _ui.update { it.copy(hasLockedAnswer = true, chosenOptionIndex = index) }
            viewModelScope.launch {
                if (state.isHost) {
                    val snap = repo.fetchRoom(state.roomCode)
                    val myMember = snap?.members?.get(myPlayerId)
                    var bonus = 0
                    if (lv > 0 && snap?.fastPlayerId == null) {
                        bonus = 10
                        repo.patchRoom(state.roomCode, JSONObject().put("fast", myPlayerId))
                    }
                    val curScore = myMember?.score ?: 0
                    repo.patchMember(
                        state.roomCode, myPlayerId,
                        JSONObject()
                            .put("ai", index)
                            .put("has", true)
                            .put("ok", lv > 0)
                            .put("g", pts)
                            .put("bn", bonus)
                            .put("s", curScore + pts + bonus)
                    )
                    triggerAnswerFeedback(lv, pts, bonus, index)
                } else {
                    repo.patchMember(state.roomCode, myPlayerId, JSONObject().put("ai", index))
                    // Guest receives fast bonus confirmation via room snapshot, play immediate feedback
                    triggerAnswerFeedback(lv, pts, 0, index)
                }
            }
        }
    }

    fun submitTypedAnswer(rawInput: String) {
        val attempt = rawInput.trim()
        val state = _ui.value
        val q = state.currentQuestion ?: return
        if (attempt.isEmpty() || state.hasLockedAnswer || state.isRevealPhase) return

        val lv = RoomEngine.evaluateTypingAnswer(q, attempt)
        val lang = state.lang

        if (lv == 0 && state.typingAttemptsLeft > 1) {
            val rem = state.typingAttemptsLeft - 1
            val fb = if (lang == AppLang.EN) "❌ Wrong! Tries left: $rem" else "❌ غلط! باقي $rem محاولة"
            _ui.update { it.copy(typingAttemptsLeft = rem, answerFeedback = fb) }
            return
        }

        val pts = RoomEngine.pointsForLevel(lv)
        if (state.roomCode == null) {
            val me = localPlayers[myPlayerId] ?: return
            val bonus = if (lv > 0) computeLocalSpeedBonus(myPlayerId) else 0
            me.hasAnswered = true
            me.isCorrect = lv > 0
            me.gained = pts
            me.speedBonus = bonus
            me.score += pts + bonus

            triggerAnswerFeedback(lv, pts, bonus, -1)
            if (localPlayers.values.all { it.hasAnswered }) {
                revealLocalQuestion()
            }
        } else {
            _ui.update { it.copy(hasLockedAnswer = true) }
            viewModelScope.launch {
                if (state.isHost) {
                    val snap = repo.fetchRoom(state.roomCode)
                    val myMember = snap?.members?.get(myPlayerId)
                    var bonus = 0
                    if (lv > 0 && snap?.fastPlayerId == null) {
                        bonus = 10
                        repo.patchRoom(state.roomCode, JSONObject().put("fast", myPlayerId))
                    }
                    val curScore = myMember?.score ?: 0
                    repo.patchMember(
                        state.roomCode, myPlayerId,
                        JSONObject()
                            .put("atx", attempt)
                            .put("has", true)
                            .put("ok", lv > 0)
                            .put("g", pts)
                            .put("bn", bonus)
                            .put("s", curScore + pts + bonus)
                    )
                    triggerAnswerFeedback(lv, pts, bonus, -1)
                } else {
                    repo.patchMember(state.roomCode, myPlayerId, JSONObject().put("atx", attempt))
                    triggerAnswerFeedback(lv, pts, 0, -1)
                }
            }
        }
    }

    private fun computeLocalSpeedBonus(playerId: String): Int {
        if (localPlayers.size < 2) {
            val elapsed = System.currentTimeMillis() - questionStartMs
            if (elapsed > (_ui.value.settings.timeSeconds * 1000L) / 3L) return 0
        } else if (fastPlayerId != null) {
            return 0
        }
        fastPlayerId = playerId
        return 10
    }

    private fun triggerAnswerFeedback(lv: Int, pts: Int, bonus: Int, chosenIdx: Int) {
        val lang = _ui.value.lang
        val msg = if (lv > 0) {
            val base = if (lang == AppLang.EN) "✅ Correct! +$pts" else "✅ صح! +$pts"
            val bonusTxt = if (bonus > 0) {
                if (lang == AppLang.EN) " ⚡ Speed bonus +$bonus" else " ⚡ بونص السرعة +$bonus"
            } else ""
            base + bonusTxt
        } else {
            if (lang == AppLang.EN) "❌ Wrong answer" else "❌ إجابة غلط"
        }

        if (lv > 0) {
            sfx.playLevelSuccess(lv)
            if (bonus > 0) sfx.playSpeedBonusChime()
        }

        _ui.update {
            it.copy(
                hasLockedAnswer = true,
                chosenOptionIndex = chosenIdx,
                answerFeedback = msg,
                lastGainedLevel = lv,
                lastGainedPoints = pts,
                lastSpeedBonus = bonus,
                fxTriggerKey = if (lv > 0) it.fxTriggerKey + 1L else it.fxTriggerKey
            )
        }
    }

    fun replaySameSettings() {
        val state = _ui.value
        if (state.roomCode == null) {
            beginLocalRound()
        } else if (state.isHost) {
            startMultiplayerGame()
        }
    }

    fun backToRoomLobby() {
        val state = _ui.value
        val code = state.roomCode ?: return
        if (!state.isHost) return
        viewModelScope.launch {
            val snap = repo.fetchRoom(code)
            snap?.members?.keys?.forEach { id ->
                repo.patchMember(
                    code, id,
                    JSONObject()
                        .put("s", 0)
                        .put("m", 0)
                        .put("has", false)
                        .put("ok", false)
                        .put("g", 0)
                        .put("bn", 0)
                )
            }
            repo.patchRoom(code, JSONObject().put("phase", "LOBBY").put("qi", -1))
        }
    }

    // ===== Online Multiplayer Rooms (Friends, 1V1, Ask Mode) =====

    fun createFriendsRoom() {
        cleanupSession()
        val cat = _ui.value.selectedCategory ?: CategoryId.GEN
        val lang = _ui.value.lang
        val code = repo.generateCode()
        val settings = RoundSettings()
        _ui.update {
            it.copy(
                isLoading = true,
                loadingMessage = AppText.s(lang, "جاري التجهيز...", "Setting up..."),
                isHost = true,
                isSoloMode = false,
                isRandom1v1 = false,
                settings = settings
            )
        }
        viewModelScope.launch {
            val ok = repo.createRoom(code, myPlayerId, _ui.value.playerName, cat, maxPlayers = 8, autoStart = false, settings = settings)
            if (ok) {
                _ui.update {
                    it.copy(
                        isLoading = false,
                        roomCode = code,
                        screen = AppScreen.RoomLobby,
                        roomMembers = listOf(RoomMember(myPlayerId, it.playerName, true))
                    )
                }
                startRoomPolling(code)
            } else {
                _ui.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = AppText.s(lang, "صار خطأ بالاتصال", "Connection error")
                    )
                }
            }
        }
    }

    fun startRandom1v1() {
        cleanupSession()
        val cat = _ui.value.selectedCategory ?: CategoryId.GEN
        val lang = _ui.value.lang
        val settings = RoundSettings()
        _ui.update {
            it.copy(
                isLoading = true,
                loadingMessage = AppText.s(lang, "جاري الاتصال...", "Connecting..."),
                isSoloMode = false,
                isRandom1v1 = true,
                settings = settings
            )
        }
        viewModelScope.launch {
            val res = repo.findOrCreateRandomMatchRoom(cat, myPlayerId, _ui.value.playerName, settings)
            if (res == null) {
                _ui.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = AppText.s(lang, "تعذّر الاتصال بالسيرفر", "Could not reach the server")
                    )
                }
            } else {
                val (code, asHost) = res
                _ui.update {
                    it.copy(
                        isLoading = false,
                        isHost = asHost,
                        roomCode = code,
                        screen = AppScreen.RoomLobby
                    )
                }
                startRoomPolling(code)
            }
        }
    }

    fun joinRoomByCode(rawCode: String) {
        cleanupSession()
        val code = rawCode.trim().uppercase()
        val lang = _ui.value.lang
        if (code.length < 4) return
        _ui.update {
            it.copy(
                isLoading = true,
                loadingMessage = AppText.s(lang, "جاري الاتصال...", "Connecting..."),
                isHost = false,
                isSoloMode = false,
                isRandom1v1 = false
            )
        }
        viewModelScope.launch {
            when (repo.joinRoom(code, myPlayerId, _ui.value.playerName)) {
                "OK" -> {
                    _ui.update { it.copy(isLoading = false, roomCode = code, screen = AppScreen.RoomLobby) }
                    startRoomPolling(code)
                }
                "STARTED" -> _ui.update {
                    it.copy(isLoading = false, errorMessage = AppText.s(lang, "اللعبة بدأت بالفعل", "The game has already started"))
                }
                "FULL" -> _ui.update {
                    it.copy(isLoading = false, errorMessage = AppText.s(lang, "الغرفة ممتلئة", "The room is full"))
                }
                else -> _ui.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = AppText.s(
                            lang,
                            "ما لقينا الغرفة، تأكد من الكود أو إن المضيف فاتح الصفحة",
                            "Room not found. Check the code and make sure the host has the page open"
                        )
                    )
                }
            }
        }
    }

    fun updateRoomSettings(
        category: CategoryId? = null,
        questionCount: Int? = null,
        timeSeconds: Int? = null,
        isTypingMode: Boolean? = null,
        maxAttempts: Int? = null,
        goatCount: Int? = null
    ) {
        val state = _ui.value
        val code = state.roomCode ?: return
        if (!state.isHost) return
        val nextCat = category ?: state.selectedCategory ?: CategoryId.GEN
        val nextSettings = state.settings.copy(
            questionCount = questionCount ?: state.settings.questionCount,
            timeSeconds = timeSeconds ?: state.settings.timeSeconds,
            isTypingMode = isTypingMode ?: state.settings.isTypingMode,
            maxAttempts = maxAttempts ?: state.settings.maxAttempts,
            goatCount = goatCount ?: state.settings.goatCount
        )
        _ui.update { it.copy(selectedCategory = nextCat, settings = nextSettings) }
        viewModelScope.launch {
            repo.patchRoom(
                code,
                JSONObject()
                    .put("cat", nextCat.key)
                    .put("settings", repo.settingsToJson(nextSettings))
            )
        }
    }

    fun kickPlayer(memberId: String) {
        val state = _ui.value
        val code = state.roomCode ?: return
        if (!state.isHost || memberId == myPlayerId) return
        viewModelScope.launch {
            repo.patchMember(code, memberId, JSONObject().put("k", true))
            delay(400L)
            repo.removeMember(code, memberId)
        }
    }

    fun requestLeaveRoom() {
        val state = _ui.value
        if (state.isHost && state.roomCode != null) {
            _ui.update { it.copy(showLeaveConfirm = true) }
        } else {
            confirmLeaveRoom()
        }
    }

    fun dismissLeaveConfirm() {
        _ui.update { it.copy(showLeaveConfirm = false) }
    }

    fun confirmLeaveRoom() {
        val code = _ui.value.roomCode
        val wasHost = _ui.value.isHost
        _ui.update { it.copy(showLeaveConfirm = false) }
        cleanupSession()
        if (code != null) {
            viewModelScope.launch {
                if (wasHost) repo.closeRoom(code) else repo.removeMember(code, myPlayerId)
            }
        }
        _ui.update { it.copy(screen = AppScreen.CategorySelect, selectedCategory = null) }
        loadLeaderboard(_ui.value.lbCategory)
    }

    fun startMultiplayerGame() {
        val state = _ui.value
        val code = state.roomCode ?: return
        if (!state.isHost) return
        val cat = state.selectedCategory ?: CategoryId.GEN
        val lang = state.lang

        if (cat == CategoryId.ASK) {
            if (state.roomMembers.size < 2) {
                _ui.update {
                    it.copy(errorMessage = AppText.s(lang, "لازم يدخل لاعب واحد على الأقل", "At least one player must join"))
                }
                return
            }
            viewModelScope.launch {
                val snap = repo.fetchRoom(code)
                snap?.members?.keys?.forEach { id ->
                    repo.patchMember(code, id, JSONObject().put("s", 0).put("m", 0).put("aa", JSONObject.NULL).put("aj", JSONObject.NULL))
                }
                repo.patchRoom(
                    code,
                    JSONObject()
                        .put("phase", "ASK_WAIT")
                        .put("askN", 1)
                        .put("askQ", "")
                        .put("askL", 1)
                        .put("askOpen", false)
                )
            }
            return
        }

        viewModelScope.launch {
            if (cat == CategoryId.UQ) {
                userQuestionsCache = repo.fetchUserQuestions()
                if (userQuestionsCache.size < 3) {
                    _ui.update {
                        it.copy(
                            errorMessage = AppText.s(
                                lang,
                                "ما فيه أسئلة كافية لسا في مجال أسئلة اللاعبين — اكتب أسئلتك!",
                                "Not enough player questions yet — write some!"
                            )
                        )
                    }
                    return@launch
                }
            }
            val pool = QuestionBank.getPoolForCategory(cat, lang, userQuestionsCache)
            roundQuestions = QuestionBank.pickQuestions(pool, state.settings.questionCount, state.settings.isTypingMode, state.settings.goatCount, lang)
            val snap = repo.fetchRoom(code)
            snap?.members?.keys?.forEach { id ->
                repo.patchMember(code, id, JSONObject().put("s", 0).put("m", 0))
            }
            currentQIndex = -1
            pushNextMultiplayerQuestion(code)
        }
    }

    private suspend fun pushNextMultiplayerQuestion(code: String) {
        timerJob?.cancel()
        revealJob?.cancel()
        currentQIndex++
        if (currentQIndex >= roundQuestions.size) {
            repo.patchRoom(code, JSONObject().put("phase", "ENDED"))
            return
        }
        val snap = repo.fetchRoom(code)
        snap?.members?.keys?.forEach { id ->
            repo.patchMember(
                code, id,
                JSONObject()
                    .put("ai", JSONObject.NULL)
                    .put("atx", JSONObject.NULL)
                    .put("has", false)
                    .put("ok", false)
                    .put("g", 0)
                    .put("bn", 0)
            )
        }
        val q = roundQuestions[currentQIndex]
        val now = System.currentTimeMillis()
        isRoundRevealed = false
        repo.patchRoom(
            code,
            JSONObject()
                .put("phase", "PLAYING")
                .put("qi", currentQIndex)
                .put("tot", roundQuestions.size)
                .put("qt", now)
                .put("fast", JSONObject.NULL)
                .put("cq", repo.questionToJson(q))
        )

        val duration = _ui.value.settings.timeSeconds
        timerJob = viewModelScope.launch {
            delay(duration * 1000L)
            hostRevealMultiplayerQuestion(code)
        }
    }

    private suspend fun hostRevealMultiplayerQuestion(code: String) {
        if (isRoundRevealed) return
        isRoundRevealed = true
        timerJob?.cancel()
        val snap = repo.fetchRoom(code) ?: return
        for ((id, m) in snap.members) {
            if (!m.isHost && !m.isOffline) {
                val nextMiss = if (!m.hasAnswered) m.missCount + 1 else 0
                repo.patchMember(code, id, JSONObject().put("m", nextMiss))
            }
        }
        repo.patchRoom(code, JSONObject().put("phase", "REVEAL"))
        val updated = repo.fetchRoom(code)
        updated?.members?.values?.forEach { m ->
            if (!m.isHost && m.missCount >= 3) {
                repo.patchMember(code, m.id, JSONObject().put("k", true))
            }
        }
        revealJob = viewModelScope.launch {
            delay(3000L)
            updated?.members?.values?.forEach { m ->
                if (!m.isHost && m.missCount >= 3) {
                    repo.removeMember(code, m.id)
                }
            }
            pushNextMultiplayerQuestion(code)
        }
    }

    // ===== "You Ask, They Answer" (ASK) Host/Guest Actions =====

    fun setAskLevel(level: Int) {
        _ui.update { it.copy(askSelectedLevel = level.coerceIn(1, 4)) }
    }

    fun askHostSendQuestion(text: String) {
        val code = _ui.value.roomCode ?: return
        val q = text.trim().take(300)
        if (q.isEmpty()) return
        viewModelScope.launch {
            val snap = repo.fetchRoom(code)
            snap?.members?.keys?.forEach { id ->
                if (id != myPlayerId) {
                    repo.patchMember(
                        code, id,
                        JSONObject()
                            .put("aa", JSONObject.NULL)
                            .put("aat", 0L)
                            .put("aj", JSONObject.NULL)
                            .put("g", 0)
                            .put("bn", 0)
                    )
                }
            }
            repo.patchRoom(
                code,
                JSONObject()
                    .put("phase", "ASK_QUESTION")
                    .put("askQ", q)
                    .put("askL", _ui.value.askSelectedLevel)
                    .put("askOpen", true)
            )
        }
    }

    fun askHostJudge(playerId: String, accepted: Boolean) {
        val code = _ui.value.roomCode ?: return
        viewModelScope.launch {
            repo.patchMember(code, playerId, JSONObject().put("aj", accepted))
        }
    }

    fun askHostReveal() {
        val code = _ui.value.roomCode ?: return
        viewModelScope.launch {
            val snap = repo.fetchRoom(code) ?: return@launch
            if (!snap.askOpen) return@launch
            val pts = RoomEngine.pointsForLevel(snap.askLevel)
            val guests = snap.members.values.filter { !it.isHost }
            val firstCorrect = guests
                .filter { it.askJudgment == true && !it.askAnswer.isNullOrBlank() }
                .minByOrNull { it.askAnsweredAt }

            for (m in guests) {
                val ok = m.askJudgment == true && !m.askAnswer.isNullOrBlank()
                if (ok) {
                    val bonus = if (guests.size >= 2 && m.id == firstCorrect?.id) 10 else 0
                    repo.patchMember(
                        code, m.id,
                        JSONObject()
                            .put("g", pts)
                            .put("bn", bonus)
                            .put("s", m.score + pts + bonus)
                    )
                }
            }
            repo.patchRoom(
                code,
                JSONObject()
                    .put("askOpen", false)
                    .put("phase", "ASK_REVEAL")
            )
        }
    }

    fun askHostNextQuestion() {
        val code = _ui.value.roomCode ?: return
        viewModelScope.launch {
            val snap = repo.fetchRoom(code) ?: return@launch
            repo.patchRoom(
                code,
                JSONObject()
                    .put("phase", "ASK_WAIT")
                    .put("askN", snap.askNumber + 1)
                    .put("askQ", "")
                    .put("askOpen", false)
            )
        }
    }

    fun askHostEndGame() {
        val code = _ui.value.roomCode ?: return
        viewModelScope.launch {
            repo.patchRoom(code, JSONObject().put("phase", "ENDED"))
        }
    }

    fun askGuestSubmitAnswer(answer: String) {
        val code = _ui.value.roomCode ?: return
        val trimmed = answer.trim().take(200)
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            repo.patchMember(
                code, myPlayerId,
                JSONObject()
                    .put("aa", trimmed)
                    .put("aat", System.currentTimeMillis())
                    .put("aj", JSONObject.NULL)
            )
            _ui.update { it.copy(askGuestSubmitted = true) }
        }
    }

    // ===== Room Sync Loop =====

    private fun startRoomPolling(code: String) {
        roomSyncJob?.cancel()
        heartbeatJob?.cancel()
        lastHandledRoomPhaseKey = ""

        heartbeatJob = viewModelScope.launch {
            while (isActive) {
                repo.patchMember(code, myPlayerId, JSONObject().put("ls", System.currentTimeMillis()).put("off", false))
                delay(4000L)
            }
        }

        roomSyncJob = viewModelScope.launch {
            while (isActive) {
                val snap = repo.fetchRoom(code)
                if (snap == null || snap.phase == "CLOSED") {
                    val lang = _ui.value.lang
                    cleanupSession()
                    _ui.update {
                        it.copy(
                            screen = AppScreen.CategorySelect,
                            selectedCategory = null,
                            errorMessage = AppText.s(lang, "المضيف أغلق الغرفة", "The host closed the room")
                        )
                    }
                    break
                }

                val me = snap.members[myPlayerId]
                if (!_ui.value.isHost && (me == null || me.wasKicked)) {
                    val lang = _ui.value.lang
                    val msg = if (me != null && me.missCount >= 3) {
                        AppText.s(lang, "تم طردك من الغرفة لأنك ما جاوبت 3 أسئلة متتالية", "You were removed for missing 3 questions")
                    } else {
                        AppText.s(lang, "طردك المضيف من الغرفة", "The host removed you from the room")
                    }
                    cleanupSession()
                    _ui.update {
                        it.copy(screen = AppScreen.CategorySelect, selectedCategory = null, errorMessage = msg)
                    }
                    break
                }

                handleRoomSnapshot(snap)
                delay(700L)
            }
        }
    }

    private suspend fun handleRoomSnapshot(snap: RemoteRoomSnapshot) {
        val state = _ui.value
        val hostMember = snap.members[snap.hostId]
        val hostOfflineSec = if (!state.isHost && hostMember != null && (System.currentTimeMillis() - hostMember.lastSeen > 18_000L)) {
            val elapsed = ((System.currentTimeMillis() - hostMember.lastSeen) / 1000L).toInt()
            max(0, 60 - elapsed)
        } else null

        if (hostOfflineSec != null && hostOfflineSec == 0 && !state.isHost) {
            val lang = state.lang
            cleanupSession()
            _ui.update {
                it.copy(
                    screen = AppScreen.CategorySelect,
                    selectedCategory = null,
                    errorMessage = AppText.s(lang, "المضيف غير متصل منذ دقيقة وتم إخراجك من الغرفة", "The host was offline for a minute")
                )
            }
            return
        }

        if (state.isHost && snap.autoStartOnJoin && snap.phase == "LOBBY" && snap.members.size >= 2) {
            startMultiplayerGame()
            return
        }

        if (state.isHost && snap.phase == "PLAYING" && snap.currentQuestion != null) {
            val allDone = RoomEngine.hostEvaluateIncomingGuestAnswers(repo, snap, snap.currentQuestion)
            if (allDone) {
                hostRevealMultiplayerQuestion(snap.code)
                return
            }
        }

        val phaseKey = "${snap.phase}:${snap.questionIndex}:${snap.askNumber}"
        val isNewPhase = phaseKey != lastHandledRoomPhaseKey
        if (isNewPhase) lastHandledRoomPhaseKey = phaseKey

        when (snap.phase) {
            "LOBBY" -> {
                _ui.update {
                    it.copy(
                        screen = AppScreen.RoomLobby,
                        selectedCategory = snap.category,
                        settings = snap.settings,
                        roomMembers = RoomEngine.toRoomMembers(snap.members),
                        hostOfflineBannerSeconds = hostOfflineSec
                    )
                }
            }
            "PLAYING" -> {
                val q = snap.currentQuestion
                val elapsedSec = ((System.currentTimeMillis() - snap.questionStartTime) / 1000L).toInt().coerceAtLeast(0)
                val rem = (snap.settings.timeSeconds - elapsedSec).coerceIn(0, snap.settings.timeSeconds)
                val myMem = snap.members[myPlayerId]
                _ui.update {
                    it.copy(
                        screen = AppScreen.Playing,
                        selectedCategory = snap.category,
                        settings = snap.settings,
                        questionIndex = snap.questionIndex + 1,
                        totalQuestions = snap.totalQuestions,
                        currentQuestion = q,
                        timeRemaining = rem,
                        totalDuration = snap.settings.timeSeconds,
                        isRevealPhase = false,
                        hasLockedAnswer = if (isNewPhase) false else (it.hasLockedAnswer || (myMem?.hasAnswered == true)),
                        chosenOptionIndex = if (isNewPhase) -1 else it.chosenOptionIndex,
                        typingAttemptsLeft = if (isNewPhase) snap.settings.maxAttempts else it.typingAttemptsLeft,
                        answerFeedback = if (isNewPhase) null else it.answerFeedback,
                        lastGainedLevel = if (isNewPhase) 0 else it.lastGainedLevel,
                        hostOfflineBannerSeconds = hostOfflineSec
                    )
                }
            }
            "REVEAL" -> {
                _ui.update {
                    it.copy(
                        screen = AppScreen.Playing,
                        isRevealPhase = true,
                        hasLockedAnswer = true,
                        timeRemaining = 0,
                        scoreBoard = RoomEngine.toScoreRows(snap.members),
                        hostOfflineBannerSeconds = hostOfflineSec
                    )
                }
            }
            "ENDED" -> {
                val board = if (snap.category == CategoryId.ASK) {
                    RoomEngine.toAskBoard(snap.members, snap.hostId)
                } else {
                    RoomEngine.toScoreRows(snap.members)
                }
                _ui.update {
                    it.copy(
                        screen = AppScreen.FinalResults,
                        scoreBoard = board,
                        isRevealPhase = false,
                        hostOfflineBannerSeconds = null
                    )
                }
            }
            "ASK_WAIT" -> {
                _ui.update {
                    it.copy(
                        screen = if (it.isHost) AppScreen.AskHostCompose else AppScreen.AskGuestWait,
                        askNumber = snap.askNumber,
                        askQuestionText = "",
                        askGuestSubmitted = false,
                        scoreBoard = RoomEngine.toAskBoard(snap.members, snap.hostId),
                        hostOfflineBannerSeconds = hostOfflineSec
                    )
                }
            }
            "ASK_QUESTION" -> {
                _ui.update {
                    it.copy(
                        screen = if (it.isHost) AppScreen.AskHostJudge else AppScreen.AskGuestAnswer,
                        askNumber = snap.askNumber,
                        askQuestionText = snap.askQuestion,
                        askSelectedLevel = snap.askLevel,
                        askPlayerRows = RoomEngine.toAskAnswers(snap.members, snap.hostId),
                        askGuestSubmitted = if (isNewPhase) false else it.askGuestSubmitted,
                        hostOfflineBannerSeconds = hostOfflineSec
                    )
                }
            }
            "ASK_REVEAL" -> {
                val rows = RoomEngine.toAskAnswers(snap.members, snap.hostId)
                if (isNewPhase && !state.isHost) {
                    val myRow = rows.firstOrNull { it.playerId == myPlayerId }
                    if (myRow != null && myRow.judgment == true) {
                        sfx.playLevelSuccess(snap.askLevel)
                        _ui.update {
                            it.copy(
                                lastGainedLevel = snap.askLevel,
                                lastGainedPoints = myRow.gained,
                                lastSpeedBonus = myRow.speedBonus,
                                fxTriggerKey = it.fxTriggerKey + 1L
                            )
                        }
                    }
                }
                _ui.update {
                    it.copy(
                        screen = AppScreen.AskReveal,
                        askNumber = snap.askNumber,
                        askQuestionText = snap.askQuestion,
                        askSelectedLevel = snap.askLevel,
                        askPlayerRows = rows,
                        scoreBoard = RoomEngine.toAskBoard(snap.members, snap.hostId),
                        hostOfflineBannerSeconds = hostOfflineSec
                    )
                }
            }
        }
    }

    private fun cleanupSession() {
        timerJob?.cancel()
        aiJob?.cancel()
        revealJob?.cancel()
        roomSyncJob?.cancel()
        heartbeatJob?.cancel()
        lastHandledRoomPhaseKey = ""
        _ui.update {
            it.copy(
                roomCode = null,
                hostOfflineBannerSeconds = null,
                isRevealPhase = false,
                lastGainedLevel = 0
            )
        }
    }

    override fun onCleared() {
        cleanupSession()
        super.onCleared()
    }
}
