package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppText
import com.example.model.AppLang
import com.example.model.AppScreen
import com.example.ui.components.AppFooter
import com.example.ui.components.CategoryBackground
import com.example.ui.components.ChangelogDialog
import com.example.ui.components.ConfettiAndPopOverlay
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LanguageSwitcherPill
import com.example.ui.components.MsQuizLogo
import com.example.ui.screens.AiDifficultyScreen
import com.example.ui.screens.AskGuestAnswerScreen
import com.example.ui.screens.AskGuestWaitScreen
import com.example.ui.screens.AskHostComposeScreen
import com.example.ui.screens.AskHostJudgeScreen
import com.example.ui.screens.AskRevealScreen
import com.example.ui.screens.CategorySelectScreen
import com.example.ui.screens.FinalResultsScreen
import com.example.ui.screens.JoinRoomScreen
import com.example.ui.screens.ModeSelectScreen
import com.example.ui.screens.NameEntryScreen
import com.example.ui.screens.PlayingScreen
import com.example.ui.screens.RoomLobbyScreen
import com.example.ui.screens.SoloLobbyScreen
import com.example.ui.screens.WriteQuestionScreen
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MsQuizTheme
import com.example.viewmodel.QuizViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            MsQuizTheme {
                MsQuizApp()
            }
        }
    }
}

@Composable
fun MsQuizApp(vm: QuizViewModel = viewModel()) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    val layoutDir = if (ui.lang == AppLang.EN) LayoutDirection.Ltr else LayoutDirection.Rtl

    BackHandler(enabled = ui.screen != AppScreen.NameEntry) {
        vm.navigateBack()
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        Box(modifier = Modifier.fillMaxSize()) {
            CategoryBackground(category = ui.selectedCategory)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .navigationBarsPadding()
            ) {
                if (ui.hostOfflineBannerSeconds != null) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF555555))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = AppText.s(
                                ui.lang,
                                "⚪ المضيف غير متصل — جاري إعادة الاتصال... سيتم إخراجك بعد ${ui.hostOfflineBannerSeconds} ث",
                                "⚪ Host is offline — Reconnecting... You will be removed in ${ui.hostOfflineBannerSeconds}s"
                            ),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    LanguageSwitcherPill(
                        currentLang = ui.lang,
                        onSelect = { vm.requestLanguageSwitch(it) },
                        modifier = Modifier.align(Alignment.CenterEnd)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 540.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    when {
                        ui.isLoading -> {
                            Spacer(Modifier.height(40.dp))
                            MsQuizLogo(size = 136.dp)
                            Spacer(Modifier.height(16.dp))
                            CircularProgressIndicator(color = GoldPrimary)
                            Spacer(Modifier.height(12.dp))
                            Text(ui.loadingMessage, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        }
                        ui.errorMessage != null -> {
                            Spacer(Modifier.height(40.dp))
                            Text(
                                text = ui.errorMessage.orEmpty(),
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(16.dp))
                            GoldPrimaryButton(
                                text = AppText.s(ui.lang, "رجوع", "Back"),
                                onClick = { vm.clearError() }
                            )
                        }
                        else -> when (ui.screen) {
                            AppScreen.NameEntry -> NameEntryScreen(ui = ui, onSubmitName = vm::submitName)
                            AppScreen.CategorySelect -> CategorySelectScreen(
                                ui = ui,
                                onSelectCategory = vm::selectCategory,
                                onSelectLeaderboardTab = vm::loadLeaderboard
                            )
                            AppScreen.ModeSelect -> ModeSelectScreen(
                                ui = ui,
                                onWriteQuestion = vm::openWriteQuestion,
                                onSolo = vm::openSoloLobby,
                                onRandom1v1 = vm::startRandom1v1,
                                onFriendsRoom = vm::createFriendsRoom,
                                onAi = vm::openAiDifficultySelect,
                                onJoinRoom = vm::openJoinRoom,
                                onBack = vm::navigateBack
                            )
                            AppScreen.SoloLobby -> SoloLobbyScreen(
                                ui = ui,
                                onStartSolo = vm::startSoloGame,
                                onBack = vm::navigateBack
                            )
                            AppScreen.AiDifficultySelect -> AiDifficultyScreen(
                                ui = ui,
                                onSelectDifficulty = vm::startAiGame,
                                onBack = vm::navigateBack
                            )
                            AppScreen.JoinRoom -> JoinRoomScreen(
                                ui = ui,
                                onJoin = vm::joinRoomByCode,
                                onBack = vm::navigateBack
                            )
                            AppScreen.WriteQuestion -> WriteQuestionScreen(
                                ui = ui,
                                onSubmit = vm::submitPlayerQuestion,
                                onBack = vm::navigateBack
                            )
                            AppScreen.RoomLobby -> RoomLobbyScreen(
                                ui = ui,
                                onUpdateSettings = vm::updateRoomSettings,
                                onKickPlayer = vm::kickPlayer,
                                onStartGame = vm::startMultiplayerGame,
                                onLeave = vm::requestLeaveRoom
                            )
                            AppScreen.Playing -> PlayingScreen(
                                ui = ui,
                                onPickOption = vm::pickOption,
                                onSubmitTyping = vm::submitTypedAnswer
                            )
                            AppScreen.AskHostCompose -> AskHostComposeScreen(
                                ui = ui,
                                onSelectLevel = vm::setAskLevel,
                                onSendQuestion = vm::askHostSendQuestion,
                                onEndGame = vm::askHostEndGame
                            )
                            AppScreen.AskHostJudge -> AskHostJudgeScreen(
                                ui = ui,
                                onJudge = vm::askHostJudge,
                                onReveal = vm::askHostReveal
                            )
                            AppScreen.AskGuestWait -> AskGuestWaitScreen(ui = ui)
                            AppScreen.AskGuestAnswer -> AskGuestAnswerScreen(
                                ui = ui,
                                onSubmitAnswer = vm::askGuestSubmitAnswer
                            )
                            AppScreen.AskReveal -> AskRevealScreen(
                                ui = ui,
                                onNextQuestion = vm::askHostNextQuestion,
                                onEndGame = vm::askHostEndGame
                            )
                            AppScreen.FinalResults -> FinalResultsScreen(
                                ui = ui,
                                onReplay = vm::replaySameSettings,
                                onBackToLobby = vm::backToRoomLobby,
                                onExit = vm::exitToCategories
                            )
                        }
                    }

                    AppFooter(
                        lang = ui.lang,
                        onOpenChangelog = { vm.toggleChangelog(true) }
                    )
                }
            }

            ConfettiAndPopOverlay(
                level = ui.lastGainedLevel,
                points = ui.lastGainedPoints,
                triggerKey = ui.fxTriggerKey
            )

            if (ui.showChangelog) {
                ChangelogDialog(lang = ui.lang, onDismiss = { vm.toggleChangelog(false) })
            }

            if (ui.showLeaveConfirm) {
                AlertDialog(
                    onDismissRequest = vm::dismissLeaveConfirm,
                    containerColor = Color(0xFF141418),
                    titleContentColor = GoldPrimary,
                    textContentColor = Color.White,
                    title = { Text(AppText.s(ui.lang, "إغلاق الغرفة", "Close Room"), fontWeight = FontWeight.Black) },
                    text = {
                        Text(
                            AppText.s(
                                ui.lang,
                                "تبي تغلق الغرفة؟ بيطلع كل اللاعبين",
                                "Close the room? All players will be removed"
                            )
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = vm::confirmLeaveRoom) {
                            Text(AppText.s(ui.lang, "نعم، خروج", "Yes, leave"), color = GoldPrimary, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = vm::dismissLeaveConfirm) {
                            Text(AppText.s(ui.lang, "إلغاء", "Cancel"), color = Color.LightGray)
                        }
                    }
                )
            }

            if (ui.pendingLangSwitch != null) {
                AlertDialog(
                    onDismissRequest = vm::dismissLanguageSwitch,
                    containerColor = Color(0xFF141418),
                    titleContentColor = GoldPrimary,
                    textContentColor = Color.White,
                    title = { Text(AppText.s(ui.lang, "تغيير اللغة", "Change Language"), fontWeight = FontWeight.Black) },
                    text = {
                        Text(
                            AppText.s(
                                ui.lang,
                                "تغيير اللغة بيخرجك من اللعبة الحالية. تكمل؟",
                                "Changing the language will leave the current game. Continue?"
                            )
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = vm::confirmLanguageSwitch) {
                            Text(AppText.s(ui.lang, "نعم", "Continue"), color = GoldPrimary, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = vm::dismissLanguageSwitch) {
                            Text(AppText.s(ui.lang, "إلغاء", "Cancel"), color = Color.LightGray)
                        }
                    }
                )
            }
        }
    }
}
