package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.getFunRankTitle
import com.example.core.toFa
import com.example.data.AgeGroup
import com.example.data.Familiarity
import com.example.data.GameId
import com.example.data.PartyContent
import com.example.data.Player
import com.example.ui.components.PatooghTopBar
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.PatooghColors
import java.util.Calendar

@Composable
fun PartyHostScreen(
    players: List<Player>,
    themeMode: AppThemeMode,
    soundEnabled: Boolean,
    animationsEnabled: Boolean,
    textScale: Float,
    onBack: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleAnimations: () -> Unit,
    onAdjustTextScale: (Float) -> Unit,
    createPartyPlan: (AgeGroup, Familiarity, Int) -> List<GameId>,
    onSelectGame: (GameId) -> Unit,
) {
    BackHandler { onBack() }
    val palette = PatooghColors.current
    val context = LocalContext.current
    var ageGroup by remember { mutableStateOf(AgeGroup.FAMILY) }
    var familiarity by remember { mutableStateOf(Familiarity.FRIENDS) }
    var availableMinutes by remember { mutableIntStateOf(30) }
    var plan by remember { mutableStateOf(emptyList<GameId>()) }
    var planRequested by remember { mutableStateOf(false) }
    val calendar = remember { Calendar.getInstance() }
    val dailyEligibleGames = GameId.entries.filter { !it.isAppendix && it.minPlayers <= players.size }
    val dailyGame = dailyEligibleGames.takeIf { it.isNotEmpty() }?.let { games ->
        val dateKey = calendar.get(Calendar.YEAR) * 1000 + calendar.get(Calendar.DAY_OF_YEAR)
        games[PartyContent.dailyChallengeIndex(dateKey, games.size)]
    }

    Column(Modifier.fillMaxSize()) {
        PatooghTopBar(
            title = "میزبان مهمانی",
            themeMode = themeMode,
            soundEnabled = soundEnabled,
            onBack = onBack,
            onToggleTheme = onToggleTheme,
            onToggleSound = onToggleSound,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                "با چند انتخاب، برنامهٔ بازی امشب رو بچین.",
                style = MaterialTheme.typography.titleLarge,
                color = palette.primaryLight,
            )
            Text(
                "بازیکن‌ها: ${players.size.toFa()} نفر",
                color = palette.textSecondary,
            )
            ChoiceGroup(
                title = "ترکیب جمع",
                choices = AgeGroup.entries.map {
                    it to when (it) {
                        AgeGroup.FAMILY -> "خانوادگی"
                        AgeGroup.TEENS -> "نوجوان‌ها"
                        AgeGroup.ADULTS -> "بزرگسال‌ها"
                    }
                },
                selected = ageGroup,
                onSelect = { ageGroup = it },
            )
            ChoiceGroup(
                title = "حال‌وهوای جمع",
                choices = Familiarity.entries.map {
                    it to when (it) {
                        Familiarity.NEW_GROUP -> "تازه‌آشنا"
                        Familiarity.FRIENDS -> "دوستان"
                        Familiarity.CLOSE_FAMILY -> "خودمونی"
                    }
                },
                selected = familiarity,
                onSelect = { familiarity = it },
            )
            ChoiceGroup(
                title = "زمان مهمانی",
                choices = listOf(15, 30, 45, 60).map { it to "${it.toFa()} دقیقه" },
                selected = availableMinutes,
                onSelect = { availableMinutes = it },
            )
            Button(
                onClick = {
                    plan = createPartyPlan(ageGroup, familiarity, availableMinutes)
                    planRequested = true
                },
                enabled = players.size >= 2,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("چیدن برنامهٔ بازی")
            }
            if (plan.isNotEmpty()) {
                Surface(
                    color = palette.surface,
                    shape = MaterialTheme.shapes.large,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("پیشنهاد پاتوق", style = MaterialTheme.typography.titleLarge, color = palette.primary)
                        plan.forEachIndexed { index, game ->
                            OutlinedButton(
                                onClick = { onSelectGame(game) },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("${(index + 1).toFa()}. ${game.emoji} ${game.title} • حدود ${game.durationMinutes.toFa()} دقیقه")
                            }
                        }
                    }
                }
            } else if (players.size < 2) {
                Text("برای چیدن برنامه، دست‌کم دو بازیکن لازم است.", color = palette.dangerLight)
            } else if (planRequested) {
                Text("برای این زمان، بازی مناسبی پیدا نشد؛ زمان بیشتری انتخاب کن.", color = palette.textSecondary)
            }
            dailyGame?.let { game ->
                Surface(color = palette.surfaceElevated, shape = MaterialTheme.shapes.large) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("چالش امروز", style = MaterialTheme.typography.titleLarge, color = palette.secondaryLight)
                        Text("${game.emoji} ${game.title} — امتیازها روی همین گوشی ثبت می‌شن.", color = palette.textPrimary)
                        OutlinedButton(onClick = { onSelectGame(game) }) { Text("شروع چالش") }
                    }
                }
            }
            if (players.isNotEmpty()) {
                Surface(color = palette.surface, shape = MaterialTheme.shapes.large) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("جمع‌بندی امتیازها", style = MaterialTheme.typography.titleLarge, color = palette.primary)
                        Text("جدول امتیاز بازیکن‌ها روی همین دستگاه:", color = palette.textSecondary)
                        players.sortedByDescending { it.score }.forEachIndexed { index, player ->
                            Text(
                                "${player.avatar} ${player.name}: ${player.score.toFa()} امتیاز — ${getFunRankTitle(player.score, index == 0, index)}",
                                color = palette.textPrimary,
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                val recap = players.sortedByDescending { it.score }.joinToString("\n") {
                                    "${it.avatar} ${it.name}: ${it.score.toFa()} امتیاز"
                                }
                                val share = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "خاطرهٔ امشب در پاتوق 🎉\n$recap")
                                }
                                context.startActivity(Intent.createChooser(share, "اشتراک گزارش مهمانی"))
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("اشتراک گزارش")
                        }
                        Text(
                            "گزارش فقط وقتی که خودت انتخاب کنی از این گوشی به اشتراک گذاشته می‌شه.",
                            color = palette.textSecondary,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("تنظیم تجربه", style = MaterialTheme.typography.titleMedium, color = palette.primaryLight)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(onClick = { onAdjustTextScale(-0.1f) }) { Text("− متن") }
                Text("اندازهٔ متن ${(textScale * 100).toInt().toFa()}٪", modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                OutlinedButton(onClick = { onAdjustTextScale(0.1f) }) { Text("+ متن") }
            }
            OutlinedButton(
                onClick = onToggleAnimations,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (animationsEnabled) "خاموش‌کردن گذارهای متحرک صفحه" else "روشن‌کردن گذارهای متحرک صفحه")
            }
        }
    }
}

@Composable
private fun <T> ChoiceGroup(
    title: String,
    choices: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
) {
    val palette = PatooghColors.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            choices.forEach { (value, label) ->
                FilterChip(
                    selected = selected == value,
                    onClick = { onSelect(value) },
                    label = { Text(label) },
                )
            }
        }
    }
}
