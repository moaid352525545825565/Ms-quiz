package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppText
import com.example.model.AiDifficulty
import com.example.model.AppLang
import com.example.model.CategoryId
import com.example.model.QuizLevel
import com.example.ui.components.GoldOutlineButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.MsQuizLogo
import com.example.ui.components.Top10LeaderboardCard
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.WrongRed
import com.example.viewmodel.QuizUiState

@Composable
private fun GoldInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    maxChars: Int = 200,
    imeAction: ImeAction = ImeAction.Done,
    onDone: () -> Unit = {},
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None
) {
    OutlinedTextField(
        value = value,
        onValueChange = { if (it.length <= maxChars) onValueChange(it) },
        placeholder = { Text(placeholder, color = Color.Gray) },
        singleLine = singleLine,
        keyboardOptions = KeyboardOptions(imeAction = imeAction, capitalization = capitalization),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black,
            focusedBorderColor = GoldPrimary,
            unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
            cursorColor = Color.Black
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun NameEntryScreen(
    ui: QuizUiState,
    onSubmitName: (String) -> Unit
) {
    var name by remember(ui.playerName) { mutableStateOf(ui.playerName) }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        MsQuizLogo(size = 154.dp)
        Spacer(Modifier.height(14.dp))
        Text(
            text = "M&S QUIZ",
            style = MaterialTheme.typography.displayLarge.copy(
                brush = Brush.horizontalGradient(listOf(GoldSoft, GoldPrimary, GoldAmber))
            ),
            fontWeight = FontWeight.Black
        )
        Text(
            text = AppText.s(ui.lang, "تحدّى أصحابك وأثبت مين الأقوى! 🔥", "Challenge your friends and prove who's the best! 🔥"),
            color = Color.White.copy(alpha = 0.85f),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        GoldInputField(
            value = name,
            onValueChange = { name = it },
            placeholder = AppText.s(ui.lang, "✍️ اكتب اسمك هنا", "✍️ Type your name here"),
            maxChars = 14,
            onDone = { onSubmitName(name) },
            modifier = Modifier.testTag("name_input")
        )
        Spacer(Modifier.height(12.dp))
        GoldPrimaryButton(
            text = AppText.s(ui.lang, "يلا نبدأ ←", "Let's go →"),
            onClick = { onSubmitName(name) },
            enabled = name.trim().isNotEmpty(),
            testTag = "start_button"
        )
    }
}

@Composable
fun CategorySelectScreen(
    ui: QuizUiState,
    onSelectCategory: (CategoryId) -> Unit,
    onSelectLeaderboardTab: (CategoryId) -> Unit
) {
    val categories = remember(ui.lang) { CategoryId.visibleFor(ui.lang) }
    val gridCategories = categories.filter { it != CategoryId.MIX }
    val mixCategory = categories.firstOrNull { it == CategoryId.MIX }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        MsQuizLogo(size = 112.dp)
        Spacer(Modifier.height(10.dp))
        Text(
            text = AppText.s(ui.lang, "أهلاً ${ui.playerName}! 👋", "Hello ${ui.playerName}! 👋"),
            style = MaterialTheme.typography.headlineMedium,
            color = GoldPrimary,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center
        )
        Text(
            text = AppText.s(ui.lang, "اختر المجال", "Choose a category"),
            color = Color.White.copy(alpha = 0.85f)
        )
        Spacer(Modifier.height(14.dp))

        val rows = gridCategories.chunked(2)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            rows.forEach { rowItems ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    rowItems.forEach { cat ->
                        CategoryTile(
                            category = cat,
                            lang = ui.lang,
                            onClick = { onSelectCategory(cat) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
            if (mixCategory != null) {
                CategoryTile(
                    category = mixCategory,
                    lang = ui.lang,
                    onClick = { onSelectCategory(mixCategory) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(Modifier.height(18.dp))
        Top10LeaderboardCard(
            lang = ui.lang,
            selectedCategory = ui.lbCategory,
            countdownText = ui.countdownText,
            entries = ui.lbEntries,
            isLoading = ui.lbLoading,
            isError = ui.lbError,
            myName = ui.playerName,
            showTabs = true,
            onSelectTab = onSelectLeaderboardTab
        )
    }
}

@Composable
private fun CategoryTile(
    category: CategoryId,
    lang: AppLang,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(2.dp, GoldPrimary),
        color = Color.Transparent,
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        category.color1.copy(alpha = 0.35f),
                        Color(0xFF0A0A0C)
                    )
                )
            )
            .clickable(onClick = onClick)
            .testTag("cat_${category.key}")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 16.dp)
        ) {
            Text(text = category.emoji, fontSize = 32.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                text = category.title(lang),
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ModeSelectScreen(
    ui: QuizUiState,
    onWriteQuestion: () -> Unit,
    onSolo: () -> Unit,
    onRandom1v1: () -> Unit,
    onFriendsRoom: () -> Unit,
    onAi: () -> Unit,
    onJoinRoom: () -> Unit,
    onBack: () -> Unit
) {
    val cat = ui.selectedCategory ?: CategoryId.GEN
    val lang = ui.lang

    data class ModeItem(
        val key: String,
        val emoji: String,
        val title: String,
        val subtitle: String,
        val accent: Color,
        val action: () -> Unit
    )

    val allModes = listOf(
        ModeItem("uq", "✍️", AppText.s(lang, "اكتب سؤالك", "Write your question"), AppText.s(lang, "حد أقصى 5 أسئلة يوميًا", "Max 5 questions per day"), Color(0xFFFF9E00), onWriteQuestion),
        ModeItem("solo", "🧍", AppText.s(lang, "وحدك", "Solo"), "Single Player", Color(0xFF6A4CFF), onSolo),
        ModeItem("rand", "⚔️", AppText.s(lang, "1V1 أونلاين", "1V1 Online"), AppText.s(lang, "ضد شخص عشوائي", "vs a random player"), Color(0xFFFF4D6D), onRandom1v1),
        ModeItem("room", "👥", AppText.s(lang, "غرفة أصدقاء", "Friends Room"), AppText.s(lang, "حتى 8 لاعبين عبر كود", "Up to 8 players via a code"), Color(0xFFFF9E00), onFriendsRoom),
        ModeItem("ai", "🤖", AppText.s(lang, "ضد الذكاء الاصطناعي", "vs Artificial Intelligence"), AppText.s(lang, "خصم كمبيوتر بثلاث مستويات", "Computer opponent in three levels"), Color(0xFFC77DFF), onAi),
        ModeItem("join", "🔑", AppText.s(lang, "انضم لغرفة", "Join a Room"), AppText.s(lang, "ادخل كود الغرفة", "Enter the room code"), Color(0xFF06A77D), onJoinRoom)
    )

    val visibleModes = when (cat) {
        CategoryId.ASK -> allModes.filter { it.key in listOf("room", "join") }
        CategoryId.UQ -> allModes.filter { it.key in listOf("uq", "solo", "room", "join") }
        else -> allModes.filter { it.key != "uq" }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "${cat.emoji} ${cat.title(lang)}",
            style = MaterialTheme.typography.headlineMedium,
            color = GoldPrimary,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center
        )
        Text(
            text = AppText.s(lang, "اختر وضع اللعب", "Choose a game mode"),
            color = Color.White.copy(alpha = 0.85f)
        )
        Spacer(Modifier.height(14.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            visibleModes.forEach { item ->
                ModeRowCard(
                    emoji = item.emoji,
                    title = item.title,
                    subtitle = item.subtitle,
                    accent = item.accent,
                    onClick = item.action,
                    testTag = "mode_${item.key}"
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        TextButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
            Text(AppText.s(lang, "رجوع", "Back"), color = GoldPrimary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ModeRowCard(
    emoji: String,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, GoldPrimary),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(accent.copy(alpha = 0.30f), Color(0xFF0A0A0D))
                )
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Text(text = emoji, fontSize = 28.sp)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                Text(text = subtitle, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun SoloLobbyScreen(
    ui: QuizUiState,
    onStartSolo: () -> Unit,
    onBack: () -> Unit
) {
    val cat = ui.selectedCategory ?: CategoryId.GEN
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "${cat.emoji} ${cat.title(ui.lang)}",
            style = MaterialTheme.typography.headlineMedium,
            color = GoldPrimary,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center
        )
        Text(
            text = AppText.s(ui.lang, "وضع Single Player", "Solo Mode"),
            color = Color.White.copy(alpha = 0.85f)
        )
        Spacer(Modifier.height(14.dp))
        GoldPrimaryButton(
            text = AppText.s(ui.lang, "▶ ابدأ اللعب", "▶ Start playing"),
            onClick = onStartSolo,
            testTag = "start_solo_button"
        )
        Spacer(Modifier.height(16.dp))
        Top10LeaderboardCard(
            lang = ui.lang,
            selectedCategory = cat,
            countdownText = ui.countdownText,
            entries = ui.lbEntries,
            isLoading = ui.lbLoading,
            isError = ui.lbError,
            myName = ui.playerName,
            showTabs = false,
            onSelectTab = {}
        )
        Spacer(Modifier.height(10.dp))
        TextButton(onClick = onBack) {
            Text(AppText.s(ui.lang, "رجوع", "Back"), color = GoldPrimary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AiDifficultyScreen(
    ui: QuizUiState,
    onSelectDifficulty: (AiDifficulty) -> Unit,
    onBack: () -> Unit
) {
    val accents = listOf(Color(0xFF2FB344), Color(0xFFFF9E00), Color(0xFFFF4D6D))
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = AppText.s(ui.lang, "🤖 ضد الذكاء الاصطناعي", "🤖 vs Artificial Intelligence"),
            style = MaterialTheme.typography.headlineMedium,
            color = GoldPrimary,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center
        )
        Text(
            text = AppText.s(ui.lang, "اختر مستوى الخصم", "Choose the opponent's level"),
            color = Color.White.copy(alpha = 0.85f)
        )
        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            AiDifficulty.entries.forEachIndexed { idx, diff ->
                ModeRowCard(
                    emoji = diff.emoji,
                    title = diff.label(ui.lang),
                    subtitle = diff.desc(ui.lang),
                    accent = accents[idx],
                    onClick = { onSelectDifficulty(diff) },
                    testTag = "ai_${diff.name.lowercase()}"
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        TextButton(onClick = onBack) {
            Text(AppText.s(ui.lang, "رجوع", "Back"), color = GoldPrimary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun JoinRoomScreen(
    ui: QuizUiState,
    onJoin: (String) -> Unit,
    onBack: () -> Unit
) {
    var code by remember { mutableStateOf("") }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = AppText.s(ui.lang, "كود الغرفة", "Room code"),
            style = MaterialTheme.typography.headlineMedium,
            color = GoldPrimary,
            fontWeight = FontWeight.Black
        )
        Spacer(Modifier.height(12.dp))
        GoldInputField(
            value = code,
            onValueChange = { code = it.uppercase() },
            placeholder = "XXXX",
            maxChars = 4,
            capitalization = KeyboardCapitalization.Characters,
            onDone = { onJoin(code) },
            modifier = Modifier.testTag("room_code_input")
        )
        Spacer(Modifier.height(12.dp))
        GoldPrimaryButton(
            text = AppText.s(ui.lang, "انضم", "Join"),
            onClick = { onJoin(code) },
            enabled = code.trim().length == 4,
            testTag = "join_room_button"
        )
        Spacer(Modifier.height(10.dp))
        TextButton(onClick = onBack) {
            Text(AppText.s(ui.lang, "رجوع", "Back"), color = GoldPrimary, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WriteQuestionScreen(
    ui: QuizUiState,
    onSubmit: (String, String, String, String, String, Int) -> Unit,
    onBack: () -> Unit
) {
    var qText by remember { mutableStateOf("") }
    var correct by remember { mutableStateOf("") }
    var w1 by remember { mutableStateOf("") }
    var w2 by remember { mutableStateOf("") }
    var w3 by remember { mutableStateOf("") }
    var level by remember { mutableIntStateOf(1) }
    var expanded by remember { mutableStateOf(false) }

    val remaining = (5 - ui.uqUsedToday).coerceAtLeast(0)

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = AppText.s(ui.lang, "✍️ اكتب سؤالك", "✍️ Write your question"),
            style = MaterialTheme.typography.headlineMedium,
            color = GoldPrimary,
            fontWeight = FontWeight.Black
        )
        Text(
            text = AppText.s(ui.lang, "متبقي لك اليوم: $remaining من 5", "Left for you today: $remaining of 5"),
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = ui.countdownText,
            color = Color.LightGray,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center
        )

        if (ui.uqSavedSuccess) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = AppText.s(ui.lang, "✅ انحفظ سؤالك وبيظهر لكل اللاعبين!", "Your question was saved and will appear for all players!"),
                color = CorrectGreen,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(12.dp))
        GoldInputField(
            value = qText,
            onValueChange = { qText = it },
            placeholder = AppText.s(ui.lang, "اكتب سؤالك هنا", "Write your question here"),
            singleLine = false,
            maxChars = 200
        )
        Spacer(Modifier.height(8.dp))
        GoldInputField(
            value = correct,
            onValueChange = { correct = it },
            placeholder = AppText.s(ui.lang, "✅ الإجابة الصحيحة", "✅ Correct answer"),
            maxChars = 60
        )
        Spacer(Modifier.height(8.dp))
        GoldInputField(
            value = w1,
            onValueChange = { w1 = it },
            placeholder = AppText.s(ui.lang, "❌ إجابة خاطئة 1", "❌ Wrong answer 1"),
            maxChars = 60
        )
        Spacer(Modifier.height(8.dp))
        GoldInputField(
            value = w2,
            onValueChange = { w2 = it },
            placeholder = AppText.s(ui.lang, "❌ إجابة خاطئة 2", "❌ Wrong answer 2"),
            maxChars = 60
        )
        Spacer(Modifier.height(8.dp))
        GoldInputField(
            value = w3,
            onValueChange = { w3 = it },
            placeholder = AppText.s(ui.lang, "❌ إجابة خاطئة 3 (اختياري)", "❌ Wrong answer 3 (optional)"),
            maxChars = 60
        )
        Spacer(Modifier.height(8.dp))

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            val selectedLv = QuizLevel.fromValue(level)
            OutlinedTextField(
                value = "${selectedLv.label(ui.lang)} · ${selectedLv.points}",
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ObsidianCard,
                    unfocusedContainerColor = ObsidianCard,
                    focusedTextColor = GoldPrimary,
                    unfocusedTextColor = GoldPrimary,
                    focusedBorderColor = GoldPrimary,
                    unfocusedBorderColor = GoldPrimary.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(ObsidianCard)
            ) {
                QuizLevel.entries.forEach { ql ->
                    DropdownMenuItem(
                        text = { Text("${ql.label(ui.lang)} · ${ql.points}", color = Color.White) },
                        onClick = {
                            level = ql.value
                            expanded = false
                        }
                    )
                }
            }
        }

        if (!ui.uqFeedback.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(text = ui.uqFeedback, color = WrongRed, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(12.dp))
        GoldPrimaryButton(
            text = AppText.s(ui.lang, "📤 احفظ السؤال", "📤 Save question"),
            onClick = {
                onSubmit(qText, correct, w1, w2, w3, level)
                if (qText.isNotBlank() && correct.isNotBlank() && w1.isNotBlank() && w2.isNotBlank()) {
                    qText = ""; correct = ""; w1 = ""; w2 = ""; w3 = ""
                }
            },
            testTag = "save_uq_button"
        )
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onBack) {
            Text(AppText.s(ui.lang, "رجوع", "Back"), color = GoldPrimary, fontWeight = FontWeight.Bold)
        }
    }
}
