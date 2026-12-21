package com.example.ui.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed as gridItemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.SoundEngine
import com.example.core.toFa
import com.example.data.GameId
import com.example.data.PartyContent
import com.example.data.Player
import com.example.ui.components.PatooghTopBar
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.PatooghColors
import kotlinx.coroutines.delay

@Composable
fun MemoryMatchGame(
    players: List<Player>,
    sound: SoundEngine,
    themeMode: AppThemeMode,
    soundEnabled: Boolean,
    onBack: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleSound: () -> Unit,
    onAddScore: (String, Int) -> Unit,
) {
    BackHandler { onBack() }
    val palette = PatooghColors.current
    var cards by rememberSaveable { mutableStateOf(memoryDeck()) }
    var openCards by rememberSaveable { mutableStateOf(emptyList<Int>()) }
    var matchedCards by rememberSaveable { mutableStateOf(emptySet<Int>()) }
    var activePlayer by rememberSaveable { mutableIntStateOf(0) }
    var roundScores by rememberSaveable { mutableStateOf(players.associate { it.id to 0 }) }
    val hasEnded = matchedCards.size == cards.size

    LaunchedEffect(openCards) {
        if (openCards.size == 2 && cards[openCards[0]] != cards[openCards[1]]) {
            delay(700)
            openCards = emptyList()
            activePlayer = (activePlayer + 1) % players.size
        }
    }

    Column(Modifier.fillMaxSize()) {
        PatooghTopBar(
            title = GameId.MEMORY_MATCH.title,
            themeMode = themeMode,
            soundEnabled = soundEnabled,
            onBack = onBack,
            onToggleTheme = onToggleTheme,
            onToggleSound = onToggleSound,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (hasEnded) {
                    "همهٔ جفت‌ها پیدا شد!"
                } else {
                    "نوبت ${players[activePlayer].avatar} ${players[activePlayer].name} • ${(roundScores[players[activePlayer].id] ?: 0).toFa()} امتیاز این دور"
                },
                style = MaterialTheme.typography.titleLarge,
                color = palette.primaryLight,
                textAlign = TextAlign.Center,
            )
            if (!hasEnded) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    gridItemsIndexed(cards) { index, card ->
                        val revealed = index in openCards || index in matchedCards
                        Surface(
                            onClick = {
                                if (!revealed && openCards.size < 2) {
                                    val next = openCards + index
                                    openCards = next
                                    if (next.size == 2 && cards[next[0]] == cards[next[1]]) {
                                        matchedCards = matchedCards + next
                                        val playerId = players[activePlayer].id
                                        roundScores = roundScores + (playerId to ((roundScores[playerId] ?: 0) + 1))
                                        onAddScore(playerId, 1)
                                        sound.playWin()
                                        openCards = emptyList()
                                    }
                                }
                            },
                            modifier = Modifier.size(72.dp).testTag("memory_card_$index"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (revealed) palette.surfaceElevated else palette.surface,
                            border = BorderStroke(1.dp, GameId.MEMORY_MATCH.accentColor),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(if (revealed) card else "؟", fontSize = 28.sp, color = palette.textPrimary)
                            }
                        }
                    }
                }
            } else {
                val highestScore = roundScores.values.maxOrNull() ?: 0
                val winners = players.filter { (roundScores[it.id] ?: 0) == highestScore }
                Surface(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    shape = RoundedCornerShape(22.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, GameId.MEMORY_MATCH.accentColor.copy(alpha = 0.65f)),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("🏆", fontSize = 36.sp)
                        Text("نتیجهٔ چالش حافظه", style = MaterialTheme.typography.titleLarge, color = palette.primaryLight)
                        Text(
                            text = if (winners.size == 1) {
                                "قهرمان این دور: ${winners.first().avatar} ${winners.first().name}"
                            } else {
                                "این دور مساوی شد: ${winners.joinToString("، ") { "${it.avatar} ${it.name}" }}"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.secondaryLight,
                            textAlign = TextAlign.Center,
                        )
                        Text("جدول امتیاز این دور", color = palette.textSecondary)
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            itemsIndexed(players.sortedByDescending { roundScores[it.id] ?: 0 }) { index, player ->
                                Text(
                                    "${(index + 1).toFa()}. ${player.avatar} ${player.name} — ${(roundScores[player.id] ?: 0).toFa()} امتیاز",
                                    color = palette.textPrimary,
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                )
                            }
                        }
                    }
                }
                Button(
                    onClick = {
                        cards = memoryDeck()
                        openCards = emptyList()
                        matchedCards = emptySet()
                        activePlayer = 0
                        roundScores = players.associate { it.id to 0 }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GameId.MEMORY_MATCH.accentColor),
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) {
                    Text("یک دور دیگر")
                }
            }
        }
    }
}

@Composable
fun SoundGuessGame(
    players: List<Player>,
    sound: SoundEngine,
    themeMode: AppThemeMode,
    soundEnabled: Boolean,
    onBack: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleSound: () -> Unit,
    onAddScore: (String, Int) -> Unit,
) {
    BackHandler { onBack() }
    val palette = PatooghColors.current
    var round by rememberSaveable { mutableIntStateOf(1) }
    var activePlayer by rememberSaveable { mutableIntStateOf(0) }
    var target by rememberSaveable { mutableStateOf(PartyContent.soundPatterns.items.random()) }
    var options by rememberSaveable { mutableStateOf(PartyContent.soundPatterns.items.shuffled()) }
    var roundScores by rememberSaveable { mutableStateOf(players.associate { it.id to 0 }) }
    var answered by rememberSaveable { mutableStateOf(false) }
    var lastAnswerWasCorrect by rememberSaveable { mutableStateOf(false) }
    var hasPlayed by rememberSaveable { mutableStateOf(false) }
    val complete = round > players.size

    fun nextRound() {
        round++
        activePlayer = (activePlayer + 1) % players.size
        target = PartyContent.soundPatterns.items.random()
        options = PartyContent.soundPatterns.items.shuffled()
        answered = false
        hasPlayed = false
    }

    LaunchedEffect(round, soundEnabled, target.id) {
        hasPlayed = false
        if (soundEnabled && !complete) {
            delay(250L)
            sound.playQuizPattern(target)
            val beepDurationMs = if (target.longBeep) 620L else 160L
            val playbackDurationMs = target.beepCount * beepDurationMs + (target.beepCount - 1) * 140L
            delay(playbackDurationMs)
            hasPlayed = true
        }
    }

    Column(Modifier.fillMaxSize()) {
        PatooghTopBar(
            title = GameId.SOUND_GUESS.title,
            themeMode = themeMode,
            soundEnabled = soundEnabled,
            onBack = onBack,
            onToggleTheme = onToggleTheme,
            onToggleSound = onToggleSound,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 540.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = if (complete) "نوبت همه تموم شد!" else "نوبت ${round.toFa()} از ${players.size.toFa()} • ${players[activePlayer].name}",
                style = MaterialTheme.typography.titleLarge,
                color = palette.primaryLight,
                textAlign = TextAlign.Center,
            )
            if (!complete) {
                if (!soundEnabled) {
                    Text(
                        "این بازی شنیداری است؛ برای پخش الگو و ادامهٔ نوبت، صدا را روشن کن.",
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center,
                    )
                    OutlinedButton(
                        onClick = onToggleSound,
                        modifier = Modifier.fillMaxWidth().testTag("enable_sound_for_quiz"),
                    ) {
                        Text("روشن‌کردن صدا")
                    }
                } else {
                    Button(
                        onClick = {
                            sound.playQuizPattern(target)
                            hasPlayed = true
                        },
                        modifier = Modifier.fillMaxWidth().height(64.dp).testTag("play_sound_pattern"),
                    ) {
                        Text("▶  پخش دوبارهٔ صدا", fontWeight = FontWeight.Bold)
                    }
                    Text("کدام الگوی بوق را شنیدی؟", color = palette.textSecondary)
                    options.forEach { option ->
                        OutlinedButton(
                            onClick = {
                                if (!answered) {
                                    answered = true
                                    lastAnswerWasCorrect = option.id == target.id
                                    if (lastAnswerWasCorrect) {
                                        val playerId = players[activePlayer].id
                                        roundScores = roundScores + (playerId to ((roundScores[playerId] ?: 0) + 1))
                                        onAddScore(playerId, 1)
                                    }
                                    if (lastAnswerWasCorrect) sound.playWin() else sound.playBuzz()
                                }
                            },
                            enabled = hasPlayed && !answered,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                        ) {
                            Text(option.title)
                        }
                    }
                    if (answered) {
                        Text(
                            if (lastAnswerWasCorrect) "درست شنیدی! 👏" else "الگوی درست: ${target.title}",
                            color = if (lastAnswerWasCorrect) palette.success else palette.dangerLight,
                        )
                        Button(onClick = ::nextRound, modifier = Modifier.fillMaxWidth()) {
                            Text(if (round == players.size) "دیدن نتیجه" else "نفر بعدی")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    itemsIndexed(players.sortedByDescending { roundScores[it.id] ?: 0 }) { index, player ->
                        Text(
                            "${(index + 1).toFa()}. ${player.avatar} ${player.name} — ${(roundScores[player.id] ?: 0).toFa()} امتیاز این دور",
                            color = palette.textPrimary,
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        round = 1
                        activePlayer = 0
                        target = PartyContent.soundPatterns.items.random()
                        options = PartyContent.soundPatterns.items.shuffled()
                        answered = false
                        hasPlayed = false
                        roundScores = players.associate { it.id to 0 }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    androidx.compose.material3.Icon(Icons.Rounded.Replay, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("شروع دوباره")
                }
            }
        }
    }
}

private fun memoryDeck(): List<String> = PartyContent.memoryCards.items
    .flatMap { listOf(it, it) }
    .shuffled()
