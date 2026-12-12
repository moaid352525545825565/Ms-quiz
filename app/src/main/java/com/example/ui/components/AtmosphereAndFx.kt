package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppText
import com.example.model.AppLang
import com.example.model.CategoryId
import com.example.model.LeaderboardEntry
import com.example.model.PlayerScoreRow
import com.example.model.QuizLevel
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.Level1Cyan
import com.example.ui.theme.Level2Green
import com.example.ui.theme.Level3Orange
import com.example.ui.theme.Level4Red
import com.example.ui.theme.NeutralGray
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.WrongRed
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun CategoryBackground(category: CategoryId?, modifier: Modifier = Modifier) {
    val bgModifier = modifier
        .fillMaxSize()
        .drawBehind {
            val w = size.width
            val h = size.height
            when (category) {
                CategoryId.GEN -> drawRect(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF3A2A8A), Color(0xFF06030F)),
                        center = Offset(w / 2f, 0f),
                        radius = h * 0.8f
                    )
                )
                CategoryId.GEO -> drawRect(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF07506B), Color(0xFF020F1A), Color(0xFF05210F))
                    )
                )
                CategoryId.ISLAM -> drawRect(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF0B5A38), Color(0xFF010A06)),
                        center = Offset(w / 2f, 0f),
                        radius = h * 0.8f
                    )
                )
                CategoryId.FOOT -> {
                    val stripeWidth = 70.dp.toPx()
                    var x = 0f
                    var toggle = false
                    while (x < w) {
                        drawRect(
                            color = if (toggle) Color(0xFF073A18) else Color(0xFF052B12),
                            topLeft = Offset(x, 0f),
                            size = Size(stripeWidth + 1f, h)
                        )
                        x += stripeWidth
                        toggle = !toggle
                    }
                }
                CategoryId.GAME -> drawRect(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF4A1D96), Color(0xFF05000F)),
                        center = Offset(w / 2f, 0f),
                        radius = h * 0.78f
                    )
                )
                CategoryId.MATH -> {
                    drawRect(Color(0xFF00090B))
                    val step = 34.dp.toPx()
                    val gridColor = Color(0xFF0D3B40)
                    var gx = 0f
                    while (gx < w) {
                        drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1.dp.toPx())
                        gx += step
                    }
                    var gy = 0f
                    while (gy < h) {
                        drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1.dp.toPx())
                        gy += step
                    }
                }
                CategoryId.NAHW -> drawRect(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF7A1F10), Color(0xFF120302)),
                        center = Offset(w / 2f, 0f),
                        radius = h * 0.78f
                    )
                )
                CategoryId.IMLA -> {
                    drawRect(Color(0xFF02090C))
                    val step = 34.dp.toPx()
                    var gy = 0f
                    while (gy < h) {
                        drawLine(Color(0xFF0D2F3A), Offset(0f, gy), Offset(w, gy), strokeWidth = 1.dp.toPx())
                        gy += step
                    }
                }
                CategoryId.ASK -> drawRect(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF3B2A7A), Color(0xFF07040F)),
                        center = Offset(w / 2f, 0f),
                        radius = h * 0.78f
                    )
                )
                CategoryId.UQ -> drawRect(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF0B6E74), Color(0xFF02100F)),
                        center = Offset(w / 2f, 0f),
                        radius = h * 0.78f
                    )
                )
                CategoryId.MIX -> drawRect(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF5A4A00), Color(0xFF000000)),
                        center = Offset(w / 2f, 0f),
                        radius = h * 0.75f
                    )
                )
                null -> drawRect(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF3A3000), Color(0xFF000000)),
                        center = Offset(w / 2f, 0f),
                        radius = h * 0.75f
                    )
                )
            }
        }

    val emojis = remember(category) {
        when (category) {
            CategoryId.GEN -> listOf("💡", "🧠", "❓", "🔬", "📚")
            CategoryId.GEO -> listOf("🌍", "🗺️", "🧭", "🏔️", "✈️")
            CategoryId.ISLAM -> listOf("🕌", "☪️", "📖", "🌙", "✨")
            CategoryId.FOOT -> listOf("⚽", "🏆", "🥅", "👟", "🎽")
            CategoryId.GAME -> listOf("🎮", "👾", "🕹️", "🏆", "⚔️")
            CategoryId.MATH -> listOf("➕", "➗", "✖️", "📐", "π")
            CategoryId.NAHW -> listOf("أ", "ب", "ت", "📚", "✍️")
            CategoryId.IMLA -> listOf("ض", "ظ", "ة", "✏️", "📝")
            CategoryId.ASK -> listOf("🎤", "❓", "💬", "📝", "🤔")
            CategoryId.UQ -> listOf("🧑‍🤝‍🧑", "✍️", "❓", "💡", "🎯")
            CategoryId.MIX -> listOf("🎲", "⭐", "🎯", "🎮", "🔥")
            null -> listOf("❓", "⭐", "🎮", "💡", "🏆")
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "bg_float")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing)),
        label = "bg_phase"
    )

    val seeds = remember(category) {
        List(10) { i ->
            Triple(
                (i * 0.11f + 0.04f) % 0.92f,
                (i * 0.17f) % 1f,
                (20 + (i % 4) * 7).sp
            )
        }
    }

    Box(modifier = bgModifier) {
        seeds.forEachIndexed { idx, (xFrac, offsetPhase, fontSize) ->
            val progress = (phase + offsetPhase) % 1f
            val yFrac = 1.05f - progress * 1.15f
            Text(
                text = emojis[idx % emojis.size],
                fontSize = fontSize,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset {
                        IntOffset(
                            x = (xFrac * 960).roundToInt(),
                            y = (yFrac * 1900).roundToInt()
                        )
                    }
                    .alpha(0.16f)
            )
        }
    }
}

@Composable
fun MsQuizLogo(size: Dp = 136.dp, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "logo_bob")
    val dy by transition.animateFloat(
        initialValue = 0f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_dy"
    )
    Image(
        painter = painterResource(id = R.drawable.ms_quiz_logo),
        contentDescription = "M&S Quiz Logo",
        modifier = modifier
            .size(size)
            .offset(y = dy.dp)
            .shadow(18.dp, RoundedCornerShape(28.dp), ambientColor = GoldPrimary, spotColor = GoldPrimary)
            .clip(RoundedCornerShape(28.dp))
    )
}

@Composable
fun GoldPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = GoldPrimary,
            contentColor = Color.Black,
            disabledContainerColor = GoldDark.copy(alpha = 0.4f),
            disabledContentColor = Color.Black.copy(alpha = 0.5f)
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun GoldOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, GoldPrimary.copy(alpha = 0.5f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = ObsidianSurface.copy(alpha = 0.85f),
            contentColor = Color.White
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun LevelBadge(level: Int, lang: AppLang, modifier: Modifier = Modifier) {
    val bgColor = when (level) {
        1 -> GoldPrimary
        2 -> Level2Green
        3 -> Level3Orange
        4 -> Level4Red
        else -> Level1Cyan
    }
    val fgColor = if (level == 4) Color.White else Color.Black
    val text = if (level in 1..4) {
        val ql = QuizLevel.fromValue(level)
        "${ql.label(lang)} · ${ql.points}"
    } else {
        AppText.s(lang, "سؤال مفتوح: 25 ← 100", "Open question: 25 → 100")
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
    ) {
        Text(
            text = text,
            color = fgColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun LanguageSwitcherPill(
    currentLang: AppLang,
    onSelect: (AppLang) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
    ) {
        listOf(AppLang.AR to "AR", AppLang.EN to "EN").forEach { (lang, label) ->
            val active = currentLang == lang
            Surface(
                color = if (active) GoldPrimary else ObsidianSurface.copy(alpha = 0.9f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, GoldPrimary.copy(alpha = 0.65f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onSelect(lang) }
                    .testTag("lang_${lang.code}")
            ) {
                Text(
                    text = label,
                    color = if (active) Color.Black else Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun ScoreBoardList(
    rows: List<PlayerScoreRow>,
    showRoundStatus: Boolean,
    lang: AppLang
) {
    val maxScore = (rows.maxOfOrNull { it.score } ?: 1).coerceAtLeast(1)
    val medals = listOf("🥇", "🥈", "🥉")
    val rowPalette = listOf(
        Color(0xFF5CE1E6),
        Color(0xFFFFD60A),
        Color(0xFFFF6B9D),
        Color(0xFF7DFF8A),
        Color(0xFFC77DFF),
        Color(0xFFFFA133)
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        rows.forEachIndexed { idx, row ->
            val accent = rowPalette[idx % rowPalette.size]
            val fillRatio = (row.score.toFloat() / maxScore.toFloat()).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (row.isOffline) 0.55f else 1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianCard)
                    .border(1.5.dp, accent.copy(alpha = 0.75f), RoundedCornerShape(14.dp))
                    .drawBehind {
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(accent.copy(alpha = 0.28f), Color.Transparent)
                            ),
                            size = Size(size.width * fillRatio, size.height)
                        )
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = medals.getOrElse(idx) { "${idx + 1}" },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(32.dp)
                    )
                    Text(
                        text = row.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    if (showRoundStatus) {
                        val (bg, txt) = when {
                            row.isCorrect -> {
                                val bonus = if (row.speedBonus > 0) " ⚡+${row.speedBonus}" else ""
                                CorrectGreen to "✅ +${row.gained}$bonus"
                            }
                            row.hasAnswered -> WrongRed to AppText.s(lang, "❌ غلط", "❌ Wrong")
                            row.isOffline -> NeutralGray to AppText.s(lang, "⚪ غير متصل", "⚪ Offline")
                            row.wasKicked -> WrongRed to AppText.s(lang, "🚫 طُرد", "🚫 Kicked")
                            else -> NeutralGray to AppText.s(lang, "⏱ ما جاوب ${row.missCount}/3", "⏱ No answer ${row.missCount}/3")
                        }
                        Surface(
                            color = bg,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.padding(horizontal = 6.dp)
                        ) {
                            Text(
                                text = txt,
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = "${row.score}",
                        color = accent,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
fun Top10LeaderboardCard(
    lang: AppLang,
    selectedCategory: CategoryId,
    countdownText: String,
    entries: List<LeaderboardEntry>,
    isLoading: Boolean,
    isError: Boolean,
    myName: String,
    showTabs: Boolean,
    onSelectTab: (CategoryId) -> Unit
) {
    val tabCats = remember(lang) {
        CategoryId.visibleFor(lang).filter { it != CategoryId.ASK }
    }
    val medals = listOf("🥇", "🥈", "🥉")
    val maxScore = (entries.maxOfOrNull { it.score } ?: 1).coerceAtLeast(1)

    Surface(
        color = Color.Black.copy(alpha = 0.72f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.5.dp, GoldPrimary.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(14.dp)
        ) {
            val title = if (showTabs) {
                AppText.s(lang, "🏆 TOP 10 اليوم", "🏆 TOP 10 Today")
            } else {
                AppText.s(lang, "🏆 TOP 10 اليوم — ${selectedCategory.title(lang)}", "🏆 TOP 10 Today — ${selectedCategory.title(lang)}")
            }
            Text(
                text = title,
                color = GoldPrimary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )
            Text(
                text = countdownText,
                color = Color.LightGray,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center
            )

            if (showTabs) {
                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    tabCats.forEach { cat ->
                        val active = cat == selectedCategory
                        Surface(
                            color = if (active) GoldPrimary else ObsidianCard,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onSelectTab(cat) }
                        ) {
                            Text(
                                text = cat.shortTitle(lang),
                                color = if (active) Color.Black else Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            when {
                isLoading -> CircularProgressIndicator(color = GoldPrimary, modifier = Modifier.size(28.dp))
                isError -> Text(
                    text = AppText.s(lang, "تعذّر تحميل الترتيب", "Couldn't load the leaderboard"),
                    color = Color.LightGray
                )
                entries.isEmpty() -> Text(
                    text = AppText.s(lang, "ما فيه أحد لسا — كن الأول! 🥇", "Nobody yet — be the first! 🥇"),
                    color = Color.LightGray,
                    textAlign = TextAlign.Center
                )
                else -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        entries.forEachIndexed { idx, entry ->
                            val accent = when (idx) {
                                0 -> GoldPrimary
                                1 -> Level1Cyan
                                2 -> Level3Orange
                                else -> Color(0xFF9E8CFF)
                            }
                            val isMe = entry.name == myName
                            val ratio = (entry.score.toFloat() / maxScore.toFloat()).coerceIn(0f, 1f)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ObsidianCard)
                                    .border(
                                        width = if (isMe) 2.dp else 1.dp,
                                        color = if (isMe) GoldPrimary else accent.copy(alpha = 0.55f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .drawBehind {
                                        drawRect(
                                            brush = Brush.horizontalGradient(
                                                colors = listOf(accent.copy(alpha = 0.25f), Color.Transparent)
                                            ),
                                            size = Size(size.width * ratio, size.height)
                                        )
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = medals.getOrElse(idx) { "${idx + 1}" },
                                    fontSize = 16.sp,
                                    modifier = Modifier.width(28.dp)
                                )
                                Text(
                                    text = entry.name,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${entry.score}",
                                    color = accent,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConfettiAndPopOverlay(
    level: Int,
    points: Int,
    triggerKey: Long,
    modifier: Modifier = Modifier
) {
    if (level <= 0 || triggerKey <= 0L) return

    val progress = remember(triggerKey) { Animatable(0f) }
    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(1600, easing = FastOutSlowInEasing))
    }

    if (progress.value >= 0.99f) return

    val color = when (level) {
        1 -> Level2Green
        2 -> Level1Cyan
        3 -> Level3Orange
        else -> GoldPrimary
    }

    val particles = remember(triggerKey) {
        val count = when (level) {
            1 -> 0
            2 -> 14
            3 -> 36
            else -> 120
        }
        val maxDist = if (level == 4) 460f else 280f
        List(count) {
            val angle = Random.nextDouble(0.0, 6.283)
            val dist = 90f + Random.nextFloat() * maxDist
            val hue = Random.nextFloat() * 360f
            Triple(
                Offset((cos(angle) * dist).toFloat(), (sin(angle) * dist).toFloat() + 140f),
                Color.hsl(hue, 0.9f, 0.6f),
                Random.nextFloat() * 720f
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (level >= 2) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(color.copy(alpha = (1f - progress.value) * 0.45f), Color.Transparent)
                        )
                    )
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.42f
            particles.forEach { (delta, pColor, rot) ->
                val px = cx + delta.x * progress.value
                val py = cy + delta.y * progress.value
                rotate(rot * progress.value, pivot = Offset(px, py)) {
                    drawRect(
                        color = pColor.copy(alpha = (1f - progress.value).coerceIn(0f, 1f)),
                        topLeft = Offset(px - 5.dp.toPx(), py - 7.dp.toPx()),
                        size = Size(10.dp.toPx(), 14.dp.toPx())
                    )
                }
            }
        }

        val yOffset = (-20f - progress.value * 130f).dp
        val popSize = when (level) {
            1 -> 26.sp
            2 -> 34.sp
            3 -> 44.sp
            else -> 54.sp
        }
        Text(
            text = "+$points" + if (level == 4) " 🐐🔥" else "",
            color = color,
            fontSize = popSize,
            fontWeight = FontWeight.Black,
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = yOffset)
                .alpha((1f - progress.value).coerceIn(0f, 1f))
        )
    }
}

@Composable
fun AppFooter(lang: AppLang, onOpenChangelog: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 18.dp, bottom = 10.dp)
    ) {
        Text(
            text = AppText.s(lang, "صنع بواسطة مؤيد القرني❤️", "Made by Moayad Al-Qarni ❤️"),
            color = GoldPrimary,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "V:1.33",
                color = Color.White.copy(alpha = 0.7f),
                style = MaterialTheme.typography.labelSmall
            )
            Surface(
                color = GoldPrimary,
                shape = CircleShape,
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onOpenChangelog)
                    .testTag("changelog_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("?", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun ChangelogDialog(lang: AppLang, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF111115),
        titleContentColor = GoldPrimary,
        textContentColor = Color.White,
        title = {
            Text(
                text = AppText.s(lang, "🆕 ما الجديد", "🆕 What's new"),
                fontWeight = FontWeight.Black
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                AppText.CHANGELOG.forEach { item ->
                    Text(
                        text = "V:${item.version}",
                        color = GoldPrimary,
                        fontWeight = FontWeight.Black
                    )
                    val notes = if (lang == AppLang.EN) item.notesEn else item.notesAr
                    notes.forEach { note ->
                        Text(
                            text = "• $note",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(AppText.s(lang, "إغلاق", "Close"), color = GoldPrimary, fontWeight = FontWeight.Bold)
            }
        }
    )
}
