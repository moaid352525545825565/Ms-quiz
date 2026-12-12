package com.example.data

import android.content.Context
import com.example.model.ActiveQuestion
import com.example.model.AppLang
import com.example.model.AskPlayerAnswer
import com.example.model.CategoryId
import com.example.model.LeaderboardEntry
import com.example.model.PlayerScoreRow
import com.example.model.RawQuestion
import com.example.model.RoundSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

data class RemoteRoomSnapshot(
    val code: String,
    val hostId: String,
    val hostName: String,
    val category: CategoryId,
    val phase: String,
    val maxPlayers: Int,
    val autoStartOnJoin: Boolean,
    val settings: RoundSettings,
    val questionIndex: Int,
    val totalQuestions: Int,
    val questionStartTime: Long,
    val currentQuestion: ActiveQuestion?,
    val fastPlayerId: String?,
    val askNumber: Int,
    val askQuestion: String,
    val askLevel: Int,
    val askOpen: Boolean,
    val members: Map<String, RemoteMember>
)

data class RemoteMember(
    val id: String,
    val name: String,
    val isHost: Boolean,
    val score: Int,
    val lastSeen: Long,
    val isOffline: Boolean,
    val answerIndex: Int?,
    val answerText: String?,
    val isCorrect: Boolean,
    val hasAnswered: Boolean,
    val gained: Int,
    val speedBonus: Int,
    val missCount: Int,
    val wasKicked: Boolean,
    val askAnswer: String?,
    val askAnsweredAt: Long,
    val askJudgment: Boolean?
)

class FirebaseQuizRepository(private val context: Context) {

    companion object {
        private const val BASE_URL = "https://ms-quiz-data-base-default-rtdb.firebaseio.com"
        private const val PREFS_NAME = "ms_quiz_prefs"
        private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()
    }

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .writeTimeout(8, TimeUnit.SECONDS)
        .build()

    fun getSavedName(): String = prefs.getString("player_name", "") ?: ""
    fun saveName(name: String) {
        prefs.edit().putString("player_name", name).apply()
    }

    fun getSavedLang(): AppLang =
        if (prefs.getString("lang", "ar") == "en") AppLang.EN else AppLang.AR

    fun saveLang(lang: AppLang) {
        prefs.edit().putString("lang", lang.code).apply()
    }

    fun saudiDayKey(): String {
        val tz = TimeZone.getTimeZone("GMT+3")
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = tz
        return sdf.format(Date())
    }

    fun countdownToSaudiMidnightText(lang: AppLang): String {
        val nowMs = System.currentTimeMillis() + 3L * 3600_000L
        val rem = 86_400_000L - (nowMs % 86_400_000L)
        val hh = (rem / 3_600_000L).toInt()
        val mm = ((rem / 60_000L) % 60).toInt()
        val ss = ((rem / 1000L) % 60).toInt()
        val clock = "%02d:%02d:%02d".format(Locale.US, hh, mm, ss)
        return if (lang == AppLang.EN) {
            "Resets in $clock (midnight, Saudi time)"
        } else {
            "يتجدد بعد $clock (12 منتصف الليل بتوقيت السعودية)"
        }
    }

    private fun encodeKey(name: String): String =
        URLEncoder.encode(name, "UTF-8")
            .replace("+", "%20")
            .replace(".", "%2E")

    private fun httpGet(url: String): String? {
        val req = Request.Builder().url(url).get().build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return null
            return resp.body?.string()
        }
    }

    private fun httpPut(url: String, json: String): Boolean {
        val req = Request.Builder().url(url).put(json.toRequestBody(JSON_MEDIA)).build()
        client.newCall(req).execute().use { resp ->
            return resp.isSuccessful
        }
    }

    private fun httpPost(url: String, json: String): Boolean {
        val req = Request.Builder().url(url).post(json.toRequestBody(JSON_MEDIA)).build()
        client.newCall(req).execute().use { resp ->
            return resp.isSuccessful
        }
    }

    private fun httpPatch(url: String, json: String): Boolean {
        val req = Request.Builder().url(url).patch(json.toRequestBody(JSON_MEDIA)).build()
        client.newCall(req).execute().use { resp ->
            return resp.isSuccessful
        }
    }

    private fun httpDelete(url: String): Boolean {
        val req = Request.Builder().url(url).delete().build()
        client.newCall(req).execute().use { resp ->
            return resp.isSuccessful
        }
    }

    // ===== TOP 10 Leaderboard =====

    suspend fun getTop10(category: CategoryId): Result<List<LeaderboardEntry>> = withContext(Dispatchers.IO) {
        val day = saudiDayKey()
        try {
            val url = "$BASE_URL/lb/$day/${category.key}.json?orderBy=%22s%22&limitToLast=10"
            val body = httpGet(url) ?: return@withContext Result.success(getLocalTop10(day, category))
            if (body == "null" || body.isBlank()) {
                return@withContext Result.success(emptyList())
            }
            val obj = JSONObject(body)
            val list = mutableListOf<LeaderboardEntry>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val item = obj.optJSONObject(k) ?: continue
                val n = item.optString("n", "")
                val s = item.optInt("s", 0)
                val t = item.optLong("t", 0L)
                if (n.isNotBlank()) list.add(LeaderboardEntry(n, s, t))
            }
            val sorted = list.sortedWith(compareByDescending<LeaderboardEntry> { it.score }.thenBy { it.timestamp }).take(10)
            Result.success(sorted)
        } catch (e: Exception) {
            val local = getLocalTop10(day, category)
            if (local.isNotEmpty()) Result.success(local) else Result.failure(e)
        }
    }

    suspend fun submitTop10Score(category: CategoryId, name: String, score: Int) = withContext(Dispatchers.IO) {
        if (score <= 0 || name.isBlank()) return@withContext
        val day = saudiDayKey()
        saveLocalTop10(day, category, name, score)
        try {
            val url = "$BASE_URL/lb/$day/${category.key}/${encodeKey(name)}.json"
            val existingBody = httpGet(url)
            val existingScore = if (!existingBody.isNullOrBlank() && existingBody != "null") {
                JSONObject(existingBody).optInt("s", -1)
            } else -1
            if (existingScore < score) {
                val payload = JSONObject()
                    .put("n", name)
                    .put("s", score)
                    .put("t", System.currentTimeMillis())
                httpPut(url, payload.toString())
            }
        } catch (_: Exception) {
        }
    }

    private fun getLocalTop10(day: String, category: CategoryId): List<LeaderboardEntry> {
        val raw = prefs.getString("lb_${day}_${category.key}", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                LeaderboardEntry(o.optString("n"), o.optInt("s"), o.optLong("t"))
            }.sortedWith(compareByDescending<LeaderboardEntry> { it.score }.thenBy { it.timestamp }).take(10)
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveLocalTop10(day: String, category: CategoryId, name: String, score: Int) {
        val current = getLocalTop10(day, category).toMutableList()
        val idx = current.indexOfFirst { it.name == name }
        val now = System.currentTimeMillis()
        if (idx < 0) current.add(LeaderboardEntry(name, score, now))
        else if (current[idx].score < score) current[idx] = LeaderboardEntry(name, score, now)
        val sorted = current.sortedWith(compareByDescending<LeaderboardEntry> { it.score }.thenBy { it.timestamp }).take(10)
        val arr = JSONArray()
        sorted.forEach {
            arr.put(JSONObject().put("n", it.name).put("s", it.score).put("t", it.timestamp))
        }
        prefs.edit().putString("lb_${day}_${category.key}", arr.toString()).apply()
    }

    // ===== Player Questions (UQ) =====

    suspend fun fetchUserQuestions(): List<RawQuestion> = withContext(Dispatchers.IO) {
        try {
            val body = httpGet("$BASE_URL/uq.json?orderBy=%22\$key%22&limitToLast=500")
            if (body.isNullOrBlank() || body == "null") return@withContext emptyList()
            val obj = JSONObject(body)
            val list = mutableListOf<RawQuestion>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val item = obj.optJSONObject(keys.next()) ?: continue
                val qText = item.optString("q", "").take(200)
                val correct = item.optString("c", "").take(60)
                val wArr = item.optJSONArray("w") ?: continue
                val wrongs = (0 until wArr.length()).mapNotNull { i ->
                    wArr.optString(i, "").takeIf { it.isNotBlank() }?.take(60)
                }.take(4)
                val lv = item.optInt("l", 1).coerceIn(1, 4)
                val by = item.optString("by", "").take(14)
                if (qText.isNotBlank() && correct.isNotBlank() && wrongs.size >= 2 &&
                    (listOf(correct) + wrongs).toSet().size == wrongs.size + 1
                ) {
                    list.add(
                        RawQuestion(
                            textAr = qText,
                            level = lv,
                            correctAr = correct,
                            wrongsAr = wrongs,
                            author = by.ifBlank { null },
                            isUserQuestion = true
                        )
                    )
                }
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun getUsedDailyQuestions(playerName: String): Int = withContext(Dispatchers.IO) {
        val day = saudiDayKey()
        val local = prefs.getInt("uq_used_$day", 0)
        try {
            val body = httpGet("$BASE_URL/uqc/$day/${encodeKey(playerName)}.json")
            val remote = body?.trim()?.toIntOrNull() ?: 0
            maxOf(local, remote)
        } catch (_: Exception) {
            local
        }
    }

    suspend fun submitUserQuestion(
        question: String,
        correct: String,
        wrongs: List<String>,
        level: Int,
        author: String
    ): Result<Int> = withContext(Dispatchers.IO) {
        val day = saudiDayKey()
        val used = getUsedDailyQuestions(author)
        if (used >= 5) {
            return@withContext Result.failure(IllegalStateException("LIMIT_REACHED"))
        }
        try {
            val rec = JSONObject()
                .put("q", question.take(200))
                .put("c", correct.take(60))
                .put("w", JSONArray(wrongs.map { it.take(60) }))
                .put("l", level.coerceIn(1, 4))
                .put("by", author.take(14))
                .put("t", System.currentTimeMillis())
            val okPost = httpPost("$BASE_URL/uq.json", rec.toString())
            if (!okPost) return@withContext Result.failure(RuntimeException("NETWORK"))
            val newUsed = used + 1
            httpPut("$BASE_URL/uqc/$day/${encodeKey(author)}.json", newUsed.toString())
            prefs.edit().putInt("uq_used_$day", newUsed).apply()
            Result.success(newUsed)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ===== Online Multiplayer Rooms via Firebase RTDB =====

    suspend fun createRoom(
        code: String,
        hostId: String,
        hostName: String,
        category: CategoryId,
        maxPlayers: Int,
        autoStart: Boolean,
        settings: RoundSettings
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val now = System.currentTimeMillis()
            val memberObj = JSONObject()
                .put("n", hostName)
                .put("h", true)
                .put("s", 0)
                .put("ls", now)
                .put("off", false)
                .put("has", false)
                .put("ok", false)
                .put("g", 0)
                .put("bn", 0)
                .put("m", 0)
                .put("k", false)

            val root = JSONObject()
                .put("code", code)
                .put("hostId", hostId)
                .put("hostName", hostName)
                .put("cat", category.key)
                .put("phase", "LOBBY")
                .put("max", maxPlayers)
                .put("auto", autoStart)
                .put("createdAt", now)
                .put("settings", settingsToJson(settings))
                .put("qi", -1)
                .put("tot", settings.questionCount)
                .put("qt", 0L)
                .put("askN", 0)
                .put("askQ", "")
                .put("askL", 1)
                .put("askOpen", false)
                .put("members", JSONObject().put(hostId, memberObj))

            httpPut("$BASE_URL/rooms/$code.json", root.toString())
        } catch (_: Exception) {
            false
        }
    }

    suspend fun findOrCreateRandomMatchRoom(
        category: CategoryId,
        playerId: String,
        playerName: String,
        settings: RoundSettings
    ): Pair<String, Boolean>? = withContext(Dispatchers.IO) {
        try {
            val matchUrl = "$BASE_URL/matchmaking/${category.key}.json"
            val existing = httpGet(matchUrl)
            val now = System.currentTimeMillis()
            if (!existing.isNullOrBlank() && existing != "null") {
                val obj = JSONObject(existing)
                val code = obj.optString("code", "")
                val ts = obj.optLong("t", 0L)
                if (code.length == 4 && now - ts < 45_000L) {
                    val room = fetchRoom(code)
                    if (room != null && room.phase == "LOBBY" && room.members.size < 2) {
                        val joined = joinRoom(code, playerId, playerName)
                        if (joined == "OK") {
                            httpDelete(matchUrl)
                            return@withContext code to false // false = guest
                        }
                    }
                }
            }
            val code = generateCode()
            val created = createRoom(code, playerId, playerName, category, maxPlayers = 2, autoStart = true, settings = settings)
            if (created) {
                httpPut(matchUrl, JSONObject().put("code", code).put("t", now).toString())
                code to true // true = host
            } else null
        } catch (_: Exception) {
            null
        }
    }

    suspend fun joinRoom(code: String, guestId: String, guestName: String): String = withContext(Dispatchers.IO) {
        try {
            val room = fetchRoom(code) ?: return@withContext "NOT_FOUND"
            if (room.phase == "CLOSED") return@withContext "CLOSED"
            if (room.phase != "LOBBY") return@withContext "STARTED"
            if (room.members.size >= room.maxPlayers) return@withContext "FULL"

            val memberObj = JSONObject()
                .put("n", guestName.take(14))
                .put("h", false)
                .put("s", 0)
                .put("ls", System.currentTimeMillis())
                .put("off", false)
                .put("has", false)
                .put("ok", false)
                .put("g", 0)
                .put("bn", 0)
                .put("m", 0)
                .put("k", false)

            val ok = httpPut("$BASE_URL/rooms/$code/members/$guestId.json", memberObj.toString())
            if (ok) "OK" else "ERROR"
        } catch (_: Exception) {
            "ERROR"
        }
    }

    suspend fun fetchRoom(code: String): RemoteRoomSnapshot? = withContext(Dispatchers.IO) {
        try {
            val body = httpGet("$BASE_URL/rooms/$code.json")
            if (body.isNullOrBlank() || body == "null") return@withContext null
            val obj = JSONObject(body)
            val settingsObj = obj.optJSONObject("settings") ?: JSONObject()
            val settings = RoundSettings(
                questionCount = settingsObj.optInt("n", 10),
                timeSeconds = settingsObj.optInt("t", 20),
                isTypingMode = settingsObj.optBoolean("ty", false),
                maxAttempts = settingsObj.optInt("at", 2),
                goatCount = settingsObj.optInt("gt", -1)
            )
            val qObj = obj.optJSONObject("cq")
            val currentQ = qObj?.let { jsonToQuestion(it) }

            val membersMap = linkedMapOf<String, RemoteMember>()
            val mObj = obj.optJSONObject("members")
            if (mObj != null) {
                val keys = mObj.keys()
                while (keys.hasNext()) {
                    val id = keys.next()
                    val m = mObj.optJSONObject(id) ?: continue
                    membersMap[id] = RemoteMember(
                        id = id,
                        name = m.optString("n", ""),
                        isHost = m.optBoolean("h", false),
                        score = m.optInt("s", 0),
                        lastSeen = m.optLong("ls", 0L),
                        isOffline = m.optBoolean("off", false),
                        answerIndex = if (m.has("ai") && !m.isNull("ai")) m.optInt("ai") else null,
                        answerText = if (m.has("atx") && !m.isNull("atx")) m.optString("atx") else null,
                        isCorrect = m.optBoolean("ok", false),
                        hasAnswered = m.optBoolean("has", false),
                        gained = m.optInt("g", 0),
                        speedBonus = m.optInt("bn", 0),
                        missCount = m.optInt("m", 0),
                        wasKicked = m.optBoolean("k", false),
                        askAnswer = if (m.has("aa") && !m.isNull("aa")) m.optString("aa") else null,
                        askAnsweredAt = m.optLong("aat", 0L),
                        askJudgment = if (m.has("aj") && !m.isNull("aj")) m.optBoolean("aj") else null
                    )
                }
            }

            RemoteRoomSnapshot(
                code = obj.optString("code", code),
                hostId = obj.optString("hostId", ""),
                hostName = obj.optString("hostName", ""),
                category = CategoryId.fromKey(obj.optString("cat", "gen")),
                phase = obj.optString("phase", "LOBBY"),
                maxPlayers = obj.optInt("max", 8),
                autoStartOnJoin = obj.optBoolean("auto", false),
                settings = settings,
                questionIndex = obj.optInt("qi", -1),
                totalQuestions = obj.optInt("tot", 10),
                questionStartTime = obj.optLong("qt", 0L),
                currentQuestion = currentQ,
                fastPlayerId = if (obj.has("fast") && !obj.isNull("fast")) obj.optString("fast") else null,
                askNumber = obj.optInt("askN", 0),
                askQuestion = obj.optString("askQ", ""),
                askLevel = obj.optInt("askL", 1),
                askOpen = obj.optBoolean("askOpen", false),
                members = membersMap
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun patchRoom(code: String, patch: JSONObject): Boolean = withContext(Dispatchers.IO) {
        try {
            httpPatch("$BASE_URL/rooms/$code.json", patch.toString())
        } catch (_: Exception) {
            false
        }
    }

    suspend fun patchMember(code: String, memberId: String, patch: JSONObject): Boolean = withContext(Dispatchers.IO) {
        try {
            httpPatch("$BASE_URL/rooms/$code/members/$memberId.json", patch.toString())
        } catch (_: Exception) {
            false
        }
    }

    suspend fun removeMember(code: String, memberId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            httpDelete("$BASE_URL/rooms/$code/members/$memberId.json")
        } catch (_: Exception) {
            false
        }
    }

    suspend fun closeRoom(code: String) = withContext(Dispatchers.IO) {
        try {
            httpPatch("$BASE_URL/rooms/$code.json", JSONObject().put("phase", "CLOSED").toString())
        } catch (_: Exception) {
        }
    }

    fun generateCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return (1..4).map { chars.random() }.joinToString("")
    }

    fun settingsToJson(s: RoundSettings): JSONObject =
        JSONObject()
            .put("n", s.questionCount)
            .put("t", s.timeSeconds)
            .put("ty", s.isTypingMode)
            .put("at", s.maxAttempts)
            .put("gt", s.goatCount)

    fun questionToJson(q: ActiveQuestion): JSONObject {
        val tiersArr = JSONArray()
        q.openTiers.forEach { tier -> tiersArr.put(JSONArray(tier)) }
        return JSONObject()
            .put("text", q.text)
            .put("level", q.level)
            .put("options", JSONArray(q.options))
            .put("correctIndex", q.correctIndex)
            .put("correctText", q.correctText)
            .put("openTiers", tiersArr)
            .put("strictMode", q.strictMode)
            .put("author", q.author ?: "")
    }

    private fun jsonToQuestion(o: JSONObject): ActiveQuestion {
        val optsArr = o.optJSONArray("options") ?: JSONArray()
        val opts = (0 until optsArr.length()).map { optsArr.optString(it) }
        val tiersArr = o.optJSONArray("openTiers") ?: JSONArray()
        val tiers = (0 until tiersArr.length()).map { i ->
            val sub = tiersArr.optJSONArray(i) ?: JSONArray()
            (0 until sub.length()).map { j -> sub.optString(j) }
        }
        val author = o.optString("author", "").ifBlank { null }
        return ActiveQuestion(
            text = o.optString("text", ""),
            level = o.optInt("level", 1),
            options = opts,
            correctIndex = o.optInt("correctIndex", -1),
            correctText = o.optString("correctText", ""),
            openTiers = tiers,
            strictMode = o.optInt("strictMode", 0),
            author = author
        )
    }
}
