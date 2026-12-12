package com.example.viewmodel

import com.example.data.AnswerMatcher
import com.example.data.FirebaseQuizRepository
import com.example.data.RemoteMember
import com.example.data.RemoteRoomSnapshot
import com.example.model.ActiveQuestion
import com.example.model.AppLang
import com.example.model.AskPlayerAnswer
import com.example.model.CategoryId
import com.example.model.PlayerScoreRow
import com.example.model.QuizLevel
import com.example.model.RoomMember
import com.example.model.RoundSettings
import org.json.JSONObject

object RoomEngine {

    fun buildRoomSummary(category: CategoryId, settings: RoundSettings, lang: AppLang): String {
        val catTitle = category.title(lang)
        val qWord = if (lang == AppLang.EN) "questions" else "أسئلة"
        val secSuffix = if (lang == AppLang.EN) "${settings.timeSeconds}s" else "${settings.timeSeconds} ث"
        val modeStr = if (settings.isTypingMode) {
            if (lang == AppLang.EN) "Typing (${settings.maxAttempts} attempts)" else "كتابة (${settings.maxAttempts} محاولات)"
        } else {
            if (lang == AppLang.EN) "Choices" else "اختيارات"
        }
        val goatStr = if (settings.goatCount < 0) {
            if (lang == AppLang.EN) "Auto" else "تلقائي"
        } else {
            settings.goatCount.toString()
        }
        return "$catTitle · ${settings.questionCount} $qWord · $secSuffix · $modeStr · G.O.A.T: $goatStr"
    }

    fun toRoomMembers(members: Map<String, RemoteMember>): List<RoomMember> {
        return members.values
            .sortedByDescending { it.isHost }
            .map { RoomMember(id = it.id, name = it.name, isHost = it.isHost, isOffline = it.isOffline) }
    }

    fun toScoreRows(members: Map<String, RemoteMember>): List<PlayerScoreRow> {
        return members.values
            .map { m ->
                PlayerScoreRow(
                    id = m.id,
                    name = m.name,
                    score = m.score,
                    gained = m.gained,
                    speedBonus = m.speedBonus,
                    isCorrect = m.isCorrect,
                    hasAnswered = m.hasAnswered,
                    isOffline = m.isOffline,
                    missCount = m.missCount,
                    wasKicked = m.wasKicked || m.missCount >= 3
                )
            }
            .sortedByDescending { it.score }
    }

    fun toAskBoard(members: Map<String, RemoteMember>, hostId: String): List<PlayerScoreRow> {
        return members.values
            .filter { it.id != hostId }
            .map { m ->
                PlayerScoreRow(
                    id = m.id,
                    name = m.name,
                    score = m.score,
                    isOffline = m.isOffline
                )
            }
            .sortedByDescending { it.score }
    }

    fun toAskAnswers(members: Map<String, RemoteMember>, hostId: String): List<AskPlayerAnswer> {
        return members.values
            .filter { it.id != hostId }
            .map { m ->
                AskPlayerAnswer(
                    playerId = m.id,
                    name = m.name,
                    answer = m.askAnswer.orEmpty(),
                    answeredAt = m.askAnsweredAt,
                    judgment = m.askJudgment,
                    gained = m.gained,
                    speedBonus = m.speedBonus,
                    isOffline = m.isOffline
                )
            }
    }

    fun evaluateChoiceAnswer(q: ActiveQuestion, chosenIndex: Int): Int {
        return if (chosenIndex == q.correctIndex) q.level else 0
    }

    fun evaluateTypingAnswer(q: ActiveQuestion, attempt: String): Int {
        if (q.isOpenEnded) {
            return AnswerMatcher.openEndedTier(attempt, q.openTiers)
        }
        val matched = if (q.strictMode > 0) {
            AnswerMatcher.matchesStrict(attempt, q.correctText, q.strictMode)
        } else {
            AnswerMatcher.matchesNormal(attempt, q.correctText)
        }
        return if (matched) q.level else 0
    }

    fun pointsForLevel(level: Int): Int =
        if (level in 1..4) QuizLevel.fromValue(level).points else 0

    suspend fun hostEvaluateIncomingGuestAnswers(
        repo: FirebaseQuizRepository,
        snapshot: RemoteRoomSnapshot,
        q: ActiveQuestion
    ): Boolean {
        var fastId = snapshot.fastPlayerId
        var allDone = true
        val now = System.currentTimeMillis()
        for ((id, m) in snapshot.members) {
            if (!m.isHost && !m.isOffline && (now - m.lastSeen > 18_000L)) {
                repo.patchMember(snapshot.code, id, JSONObject().put("off", true))
            }
            if (!m.isHost && !m.isOffline && !m.hasAnswered) {
                val hasTyped = snapshot.settings.isTypingMode && !m.answerText.isNullOrBlank()
                val hasPicked = !snapshot.settings.isTypingMode && m.answerIndex != null
                if (hasTyped || hasPicked) {
                    val lv = if (hasTyped) {
                        evaluateTypingAnswer(q, m.answerText.orEmpty())
                    } else {
                        evaluateChoiceAnswer(q, m.answerIndex ?: -1)
                    }
                    if (snapshot.settings.isTypingMode && lv == 0 && (m.missCount + 1) < snapshot.settings.maxAttempts) {
                        // Allow retry in typing mode: store attempts in 'm' transiently or use separate field?
                        // Wait: for remote guests, typing retry is handled locally before locking if needed, OR host checks.
                        // Here guest only writes final answer or we evaluate immediately:
                    }
                    val pts = pointsForLevel(lv)
                    var bonus = 0
                    if (lv > 0 && fastId == null) {
                        fastId = id
                        bonus = 10
                        repo.patchRoom(snapshot.code, JSONObject().put("fast", id))
                    }
                    val patch = JSONObject()
                        .put("has", true)
                        .put("ok", lv > 0)
                        .put("g", pts)
                        .put("bn", bonus)
                        .put("s", m.score + pts + bonus)
                    repo.patchMember(snapshot.code, id, patch)
                } else {
                    allDone = false
                }
            } else if (!m.isOffline && !m.hasAnswered) {
                allDone = false
            }
        }
        return allDone
    }
}
