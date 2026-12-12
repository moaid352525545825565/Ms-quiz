package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppText
import com.example.model.AppLang
import com.example.model.CategoryId
import com.example.model.QuizLevel
import com.example.ui.components.GoldOutlineButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LevelBadge
import com.example.ui.components.MsQuizLogo
import com.example.ui.components.ScoreBoardList
import com.example.ui.components.Top10LeaderboardCard
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.Level1Cyan
import com.example.ui.theme.Level4Red
import com.example.ui.theme.NeutralGray
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.WrongRed
import com.example.viewmodel.QuizUiState
import com.example.viewmodel.RoomEngine
import kotlin.math.sin

@Composable
fun RoomLobbyScreen(
    ui: QuizUiState,
    onUpdateSettings: (CategoryId?, Int?, Int?, Boolean?, Int?, Int?) -> Unit,
    onKickPlayer: (String) -> Unit,
    onStartGame: () -> Unit,
    onLeave: () -> Unit
) {
    val context = LocalContext.current
    val lang = ui.lang
    val cat = ui.selectedCategory ?: CategoryId.GEN
    val code = ui.roomCode.orEmpty()

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = AppText.s(lang, "الغرفة", "Room"),
            style = MaterialTheme.typography.headlineMedium,
            color = GoldPrimary,
            fontWeight = FontWeight.Black
        )
        if (!ui.isRandom1v1 && code.isNotBlank()) {
            Text(
                text = AppText.s(lang, "الكود:", "Code:") + " $code",
                fontSize = 28.sp,
                letterSpacing = 4.sp,
                color = GoldPrimary,
                fontWeight = FontWeight.Black
            )
            Text(
                text = AppText.s(lang, "اعطه أصحابك (حد أقصى 8 لاعبين)", "Give it to your friends (max 8 players)"),
                color = Color.LightGray,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(8.dp))
            GoldOutlineButton(
                text = AppText.s(lang, "🔗 مشاركة كود الغرفة", "🔗 Share room code"),
                onClick = {
                    val shareText = AppText.s(
                        lang,
                        "تعال العب معي M&S Quiz! ادخل الغرفة بالكود: $code",
                        "Come play M&S Quiz with me! Join the room with code: $code"
                    )
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(intent, "M&S Quiz"))
                }
            )
        } else {
            Text(
                text = AppText.s(lang, "بانتظار الخصم...", "Waiting for an opponent..."),
                color = Color.LightGray
            )
        }

        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            ui.roomMembers.forEach { member ->
                Surface(
                    color = ObsidianCard,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (member.isOffline) 0.55f else 1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = member.name + if (member.isHost) " 👑" else "",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        if (member.isOffline) {
                            Text(
                                text = AppText.s(lang, "⚪ غير متصل", "⚪ Offline"),
                                color = Color.LightGray,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                        }
                        if (ui.isHost && !ui.isRandom1v1 && !member.isHost) {
                            Button(
                                onClick = { onKickPlayer(member.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = WrongRed),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(AppText.s(lang, "🚫 طرد", "🚫 Kick"), fontSize = 12.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        if (ui.isHost && !ui.isRandom1v1) {
            Spacer(Modifier.height(14.dp))
            RoomSettingsEditor(
                lang = lang,
                category = cat,
                settings = ui.settings,
                onUpdate = onUpdateSettings
            )
            Spacer(Modifier.height(12.dp))
            GoldPrimaryButton(
                text = AppText.s(lang, "ابدأ اللعبة", "Start game"),
                onClick = onStartGame,
                testTag = "start_room_game_button"
            )
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = RoomEngine.buildRoomSummary(cat, ui.settings, lang),
            color = Color.LightGray,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onLeave, modifier = Modifier.testTag("leave_lobby_button")) {
            Text(AppText.s(lang, "🚪 خروج", "🚪 Exit"), color = GoldPrimary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun RoomSettingsEditor(
    lang: AppLang,
    category: CategoryId,
    settings: com.example.model.RoundSettings,
    onUpdate: (CategoryId?, Int?, Int?, Boolean?, Int?, Int?) -> Unit
) {
    val cats = remember(lang) { CategoryId.visibleFor(lang) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        SettingDropdown(
            label = AppText.s(lang, "المجال", "Category"),
            currentText = category.title(lang),
            items = cats.map { it to it.title(lang) },
            onSelect = { onUpdate(it, null, null, null, null, null) }
        )
        if (category == CategoryId.ASK) {
            Text(
                text = AppText.s(
                    lang,
                    "🎤 أنت تكتب الأسئلة والكل يجاوب كتابة، وأنت تحكم على الإجابات",
                    "🎤 You write the questions, everyone answers by typing, and you judge the answers"
                ),
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            SettingDropdown(
                label = AppText.s(lang, "عدد الأسئلة", "Number of questions"),
                currentText = "${settings.questionCount}",
                items = listOf(5, 10, 15, 20).map { it to "$it" },
                onSelect = { onUpdate(null, it, null, null, null, null) }
            )
            val goatOptions = listOf(
                -1 to AppText.s(lang, "تلقائي (1-2)", "Auto (1-2)"),
                0 to AppText.s(lang, "بدون", "None"),
                1 to "1", 2 to "2", 3 to "3", 4 to "4", 5 to "5", 7 to "7", 10 to "10"
            )
            SettingDropdown(
                label = AppText.s(lang, "أسئلة G.O.A.T في الجولة", "G.O.A.T questions per round"),
                currentText = goatOptions.firstOrNull { it.first == settings.goatCount }?.second ?: "Auto",
                items = goatOptions,
                onSelect = { onUpdate(null, null, null, null, null, it) }
            )
            SettingDropdown(
                label = AppText.s(lang, "مدة السؤال (ثانية)", "Question time (seconds)"),
                currentText = "${settings.timeSeconds}",
                items = listOf(10, 20, 30, 45).map { it to "$it" },
                onSelect = { onUpdate(null, null, it, null, null, null) }
            )
            SettingDropdown(
                label = AppText.s(lang, "نوع الإجابة", "Answer type"),
                currentText = if (settings.isTypingMode) AppText.s(lang, "كتابة", "Typing") else AppText.s(lang, "اختيارات", "Choices"),
                items = listOf(
                    false to AppText.s(lang, "اختيارات", "Choices"),
                    true to AppText.s(lang, "كتابة", "Typing")
                ),
                onSelect = { onUpdate(null, null, null, it, null, null) }
            )
            if (settings.isTypingMode) {
                SettingDropdown(
                    label = AppText.s(lang, "عدد المحاولات", "Attempts"),
                    currentText = "${settings.maxAttempts}",
                    items = listOf(1, 2, 3, 4).map { it to "$it" },
                    onSelect = { onUpdate(null, null, null, null, it, null) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> SettingDropdown(
    label: String,
    currentText: String,
    items: List<Pair<T, String>>,
    onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = label, color = Color.White, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier.weight(1.1f)
        ) {
            OutlinedTextField(
                value = currentText,
                onValueChange = {},
                readOnly = true,
                singleLine = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ObsidianCard,
                    unfocusedContainerColor = ObsidianCard,
                    focusedTextColor = GoldPrimary,
                    unfocusedTextColor = GoldPrimary,
                    focusedBorderColor = GoldPrimary,
                    unfocusedBorderColor = GoldPrimary.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(ObsidianCard)
            ) {
                items.forEach { (value, title) ->
                    DropdownMenuItem(
                        text = { Text(title, color = Color.White) },
                        onClick = {
                            onSelect(value)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun PlayingScreen(
    ui: QuizUiState,
    onPickOption: (Int) -> Unit,
    onSubmitTyping: (String) -> Unit
) {
    val q = ui.currentQuestion ?: return
    val lang = ui.lang
    var typedInput by remember(ui.questionIndex) { mutableStateOf("") }

    // Screen shake for Level 4 G.O.A.T celebration
    val shakeAnim = remember(ui.fxTriggerKey) { Animatable(0f) }
    LaunchedEffect(ui.fxTriggerKey, ui.lastGainedLevel) {
        if (ui.lastGainedLevel == 4 && ui.fxTriggerKey > 0L) {
            shakeAnim.snapTo(0f)
            shakeAnim.animateTo(1f, animationSpec = tween(900))
        }
    }
    val shakeX = if (ui.lastGainedLevel == 4 && shakeAnim.value > 0f && shakeAnim.value < 0.99f) {
        (sin(shakeAnim.value * 40f) * 10f).dp
    } else 0.dp

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .offset(x = shakeX)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "${ui.questionIndex}/${ui.totalQuestions}",
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp
            )
            Surface(
                color = if (ui.timeRemaining <= 5) Level4Red else GoldPrimary,
                shape = CircleShape,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${ui.timeRemaining}",
                        color = if (ui.timeRemaining <= 5) Color.White else Color.Black,
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp
                    )
                }
            }
            LevelBadge(level = q.level, lang = lang)
        }

        Spacer(Modifier.height(18.dp))
        Text(
            text = q.text,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        if (!q.author.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(text = "✍️ ${q.author}", color = Color.LightGray, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(16.dp))

        if (ui.settings.isTypingMode || q.isOpenEnded) {
            OutlinedTextField(
                value = typedInput,
                onValueChange = { typedInput = it },
                enabled = !ui.hasLockedAnswer && !ui.isRevealPhase,
                placeholder = { Text(AppText.s(lang, "اكتب إجابتك", "Type your answer"), color = Color.Gray) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSubmitTyping(typedInput) }),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    disabledContainerColor = Color.White.copy(alpha = 0.7f),
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    disabledTextColor = Color.DarkGray,
                    focusedBorderColor = GoldPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("typing_answer_input")
            )
            Spacer(Modifier.height(10.dp))
            GoldPrimaryButton(
                text = AppText.s(lang, "إرسال", "Submit"),
                onClick = { onSubmitTyping(typedInput) },
                enabled = !ui.hasLockedAnswer && !ui.isRevealPhase && typedInput.isNotBlank(),
                testTag = "submit_typing_button"
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                q.options.forEachIndexed { idx, opt ->
                    val isChosen = ui.chosenOptionIndex == idx
                    val isCorrectOption = q.correctIndex == idx
                    val bgColor = when {
                        ui.isRevealPhase && isCorrectOption -> CorrectGreen
                        ui.isRevealPhase && isChosen && !isCorrectOption -> WrongRed
                        !ui.isRevealPhase && ui.hasLockedAnswer && isChosen && ui.lastGainedLevel > 0 -> CorrectGreen
                        !ui.isRevealPhase && ui.hasLockedAnswer && isChosen && ui.lastGainedLevel == 0 -> WrongRed
                        else -> Color(0xFF141414)
                    }
                    val borderColor = if (isChosen && !ui.isRevealPhase) Color.White else GoldPrimary

                    Surface(
                        color = bgColor,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(2.dp, borderColor),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !ui.hasLockedAnswer && !ui.isRevealPhase) { onPickOption(idx) }
                            .testTag("option_$idx")
                    ) {
                        Text(
                            text = opt,
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 15.dp)
                        )
                    }
                }
            }
        }

        if (!ui.answerFeedback.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = ui.answerFeedback,
                color = if (ui.lastGainedLevel > 0) CorrectGreen else WrongRed,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
        }

        if (ui.isRevealPhase) {
            if (ui.settings.isTypingMode || q.isOpenEnded) {
                Spacer(Modifier.height(10.dp))
                val prefix = if (q.isOpenEnded) {
                    AppText.s(lang, "أمثلة على إجابات صحيحة: ", "Examples of correct answers: ")
                } else {
                    AppText.s(lang, "الإجابة الصحيحة: ", "Correct answer: ")
                }
                Text(
                    text = prefix + q.correctText,
                    color = GoldPrimary,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(12.dp))
            ScoreBoardList(rows = ui.scoreBoard, showRoundStatus = true, lang = lang)
            Spacer(Modifier.height(12.dp))
            NextQuestionProgressBar(key = ui.questionIndex)
        }
    }
}

@Composable
private fun NextQuestionProgressBar(key: Int) {
    val barProgress = remember(key) { Animatable(1f) }
    LaunchedEffect(key) {
        barProgress.snapTo(1f)
        barProgress.animateTo(0f, animationSpec = tween(3000, easing = LinearEasing))
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color.White.copy(alpha = 0.1f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(barProgress.value)
                .height(6.dp)
                .background(Brush.horizontalGradient(listOf(GoldBright, GoldAmber)))
        )
    }
}

@Composable
fun FinalResultsScreen(
    ui: QuizUiState,
    onReplay: () -> Unit,
    onBackToLobby: () -> Unit,
    onExit: () -> Unit
) {
    val lang = ui.lang
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        MsQuizLogo(size = 110.dp)
        Spacer(Modifier.height(10.dp))
        Text(
            text = AppText.s(lang, "🏆 النتيجة النهائية", "🏆 Final results"),
            style = MaterialTheme.typography.headlineMedium,
            color = GoldPrimary,
            fontWeight = FontWeight.Black
        )
        Spacer(Modifier.height(12.dp))
        ScoreBoardList(rows = ui.scoreBoard, showRoundStatus = false, lang = lang)
        Spacer(Modifier.height(16.dp))

        if (ui.isHost) {
            GoldPrimaryButton(
                text = AppText.s(lang, "إعادة اللعبة بنفس الإعدادات", "Replay with the same settings"),
                onClick = onReplay,
                testTag = "replay_button"
            )
            if (ui.roomCode != null) {
                Spacer(Modifier.height(8.dp))
                GoldOutlineButton(
                    text = AppText.s(lang, "الرجوع للوبي (تغيير الإعدادات)", "Back to lobby (change settings)"),
                    onClick = onBackToLobby
                )
            }
        } else {
            Text(
                text = AppText.s(lang, "بانتظار المضيف لإعادة اللعبة...", "Waiting for the host to restart..."),
                color = Color.LightGray,
                textAlign = TextAlign.Center
            )
        }

        if (ui.isSoloMode) {
            Spacer(Modifier.height(16.dp))
            Top10LeaderboardCard(
                lang = lang,
                selectedCategory = ui.selectedCategory ?: CategoryId.GEN,
                countdownText = ui.countdownText,
                entries = ui.lbEntries,
                isLoading = ui.lbLoading,
                isError = ui.lbError,
                myName = ui.playerName,
                showTabs = false,
                onSelectTab = {}
            )
        }

        Spacer(Modifier.height(10.dp))
        TextButton(onClick = onExit, modifier = Modifier.testTag("results_exit_button")) {
            Text(AppText.s(lang, "خروج", "Exit"), color = GoldPrimary, fontWeight = FontWeight.Bold)
        }
    }
}

// ===== "You Ask, They Answer" (ASK Mode) Screens =====

@Composable
fun AskHostComposeScreen(
    ui: QuizUiState,
    onSelectLevel: (Int) -> Unit,
    onSendQuestion: (String) -> Unit,
    onEndGame: () -> Unit
) {
    val lang = ui.lang
    var qText by remember(ui.askNumber) { mutableStateOf("") }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = AppText.s(lang, "🎤 سؤالك رقم ${ui.askNumber}", "🎤 Your question #${ui.askNumber}"),
            style = MaterialTheme.typography.headlineMedium,
            color = GoldPrimary,
            fontWeight = FontWeight.Black
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = qText,
            onValueChange = { if (it.length <= 300) qText = it },
            placeholder = { Text(AppText.s(lang, "اكتب سؤالك هنا", "Write your question here"), color = Color.Gray) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedBorderColor = GoldPrimary
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        Text(text = AppText.s(lang, "مستوى السؤال", "Question level"), color = Color.LightGray)
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            QuizLevel.entries.forEach { ql ->
                val selected = ui.askSelectedLevel == ql.value
                Surface(
                    color = if (selected) Color(0xFF2A2400) else ObsidianCard,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(if (selected) 2.5.dp else 1.dp, GoldPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectLevel(ql.value) }
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)) {
                        Text(ql.label(lang), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        Text("${ql.points}", color = GoldPrimary, fontWeight = FontWeight.Black, fontSize = 14.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        GoldPrimaryButton(
            text = AppText.s(lang, "📤 إرسال السؤال", "📤 Send question"),
            onClick = { onSendQuestion(qText) },
            enabled = qText.trim().isNotEmpty()
        )
        Spacer(Modifier.height(12.dp))
        ScoreBoardList(rows = ui.scoreBoard, showRoundStatus = false, lang = lang)
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onEndGame) {
            Text(AppText.s(lang, "🏁 إنهاء اللعبة", "🏁 End game"), color = GoldPrimary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AskHostJudgeScreen(
    ui: QuizUiState,
    onJudge: (String, Boolean) -> Unit,
    onReveal: () -> Unit
) {
    val lang = ui.lang
    val answeredCount = ui.askPlayerRows.count { it.answer.isNotBlank() }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("#${ui.askNumber}", color = Color.White, fontWeight = FontWeight.Black)
            LevelBadge(level = ui.askSelectedLevel, lang = lang)
        }
        Spacer(Modifier.height(10.dp))
        Text(ui.askQuestionText, style = MaterialTheme.typography.titleLarge, color = Color.White, textAlign = TextAlign.Center)
        Text(
            text = AppText.s(lang, "الإجابات ($answeredCount/${ui.askPlayerRows.size})", "Answers ($answeredCount/${ui.askPlayerRows.size})"),
            color = Color.LightGray
        )
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            ui.askPlayerRows.forEach { row ->
                Surface(
                    color = ObsidianCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().alpha(if (row.isOffline) 0.55f else 1f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(10.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(row.name, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(
                                text = row.answer.ifBlank { AppText.s(lang, "— لم يجب —", "— Not answered —") },
                                color = Color.LightGray,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        if (row.answer.isNotBlank()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Button(
                                    onClick = { onJudge(row.playerId, true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = if (row.judgment == true) CorrectGreen else Color(0xFF444444)),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) { Text("✅") }
                                Button(
                                    onClick = { onJudge(row.playerId, false) },
                                    colors = ButtonDefaults.buttonColors(containerColor = if (row.judgment == false) WrongRed else Color(0xFF444444)),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) { Text("❌") }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        GoldPrimaryButton(
            text = AppText.s(lang, "👁 كشف النتيجة", "👁 Reveal results"),
            onClick = onReveal
        )
    }
}

@Composable
fun AskGuestWaitScreen(ui: QuizUiState) {
    val lang = ui.lang
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text("⏳ ${ui.askNumber}", style = MaterialTheme.typography.displayLarge, color = GoldPrimary, fontWeight = FontWeight.Black)
        Text(
            text = AppText.s(lang, "المضيف يكتب السؤال التالي...", "The host is writing the next question..."),
            color = Color.LightGray,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(14.dp))
        ScoreBoardList(rows = ui.scoreBoard, showRoundStatus = false, lang = lang)
    }
}

@Composable
fun AskGuestAnswerScreen(
    ui: QuizUiState,
    onSubmitAnswer: (String) -> Unit
) {
    val lang = ui.lang
    var answer by remember(ui.askNumber) { mutableStateOf("") }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("#${ui.askNumber}", color = Color.White, fontWeight = FontWeight.Black)
            LevelBadge(level = ui.askSelectedLevel, lang = lang)
        }
        Spacer(Modifier.height(12.dp))
        Text(ui.askQuestionText, style = MaterialTheme.typography.titleLarge, color = Color.White, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = answer,
            onValueChange = { if (it.length <= 200) answer = it },
            placeholder = { Text(AppText.s(lang, "اكتب إجابتك", "Type your answer"), color = Color.Gray) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedBorderColor = GoldPrimary
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        GoldPrimaryButton(
            text = AppText.s(lang, "إرسال", "Submit"),
            onClick = { onSubmitAnswer(answer) },
            enabled = answer.trim().isNotEmpty()
        )
        if (ui.askGuestSubmitted) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = AppText.s(
                    lang,
                    "✅ تم إرسال إجابتك (تقدر تعدلها قبل ما المضيف يكشف)",
                    "✅ Your answer was sent (you can edit it until the host reveals)"
                ),
                color = CorrectGreen,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun AskRevealScreen(
    ui: QuizUiState,
    onNextQuestion: () -> Unit,
    onEndGame: () -> Unit
) {
    val lang = ui.lang
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("#${ui.askNumber}", color = Color.White, fontWeight = FontWeight.Black)
            LevelBadge(level = ui.askSelectedLevel, lang = lang)
        }
        Spacer(Modifier.height(10.dp))
        Text(ui.askQuestionText, style = MaterialTheme.typography.titleLarge, color = Color.White, textAlign = TextAlign.Center)
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            ui.askPlayerRows.forEach { row ->
                val hasAns = row.answer.isNotBlank()
                val ok = row.judgment == true && hasAns
                val badgeBg = when {
                    ok -> CorrectGreen
                    hasAns -> WrongRed
                    else -> NeutralGray
                }
                val badgeTxt = when {
                    ok -> "✅ +${row.gained}" + if (row.speedBonus > 0) " ⚡+${row.speedBonus}" else ""
                    hasAns -> AppText.s(lang, "❌ غلط", "❌ Wrong")
                    else -> AppText.s(lang, "⏱ ما جاوب", "⏱ No answer")
                }
                Surface(
                    color = ObsidianCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(10.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(row.name, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(row.answer.ifBlank { "—" }, color = Color.LightGray, style = MaterialTheme.typography.bodyMedium)
                        }
                        Surface(color = badgeBg, shape = RoundedCornerShape(16.dp)) {
                            Text(badgeTxt, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        ScoreBoardList(rows = ui.scoreBoard, showRoundStatus = false, lang = lang)
        Spacer(Modifier.height(12.dp))
        if (ui.isHost) {
            GoldPrimaryButton(text = AppText.s(lang, "➡ السؤال التالي", "➡ Next question"), onClick = onNextQuestion)
            Spacer(Modifier.height(6.dp))
            TextButton(onClick = onEndGame) {
                Text(AppText.s(lang, "🏁 إنهاء اللعبة", "🏁 End game"), color = GoldPrimary, fontWeight = FontWeight.Bold)
            }
        } else {
            Text(AppText.s(lang, "بانتظار المضيف...", "Waiting for the host..."), color = Color.LightGray)
        }
    }
}
