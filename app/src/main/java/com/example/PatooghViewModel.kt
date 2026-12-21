package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.core.AiCardResult
import com.example.core.GeminiCardGenerator
import com.example.core.SoundEngine
import com.example.data.AVAILABLE_AVATARS
import com.example.data.AppSettings
import com.example.data.DeckManager
import com.example.data.AgeGroup
import com.example.data.EsmFamilBank
import com.example.data.Familiarity
import com.example.data.GameId
import com.example.data.ChistanItem
import com.example.data.TwentyQItem
import com.example.data.TraditionalGamesBank
import com.example.data.MatchRecord
import com.example.data.HaftSangCard
import com.example.data.HaftSangBank
import com.example.data.HafezBank
import com.example.data.HafezCouplet
import com.example.data.LocalStorage
import com.example.data.LocationItem
import com.example.data.LocationsBank
import com.example.data.NaqqalComments
import com.example.data.NaqqaliBank
import com.example.data.PenaltiesBank
import com.example.data.PenaltyItem
import com.example.data.PartyContent
import com.example.data.PartyProfile
import com.example.data.Player
import com.example.data.ProverbsBank
import com.example.data.TaarofBank
import com.example.data.TaarofScenario
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject

sealed interface AppScreen {
    data object Home : AppScreen
    data object Players : AppScreen
    data object NightReport : AppScreen
    data object PartyHost : AppScreen
    data class PenaltyWheel(val suggestedLoserId: String? = null) : AppScreen
    data class Rules(val gameId: GameId) : AppScreen
    data class Playing(val gameId: GameId) : AppScreen
}

sealed interface GeminiStatus {
    data object Idle : GeminiStatus
    data object Loading : GeminiStatus
    data class Success(val message: String) : GeminiStatus
    data class Error(val message: String) : GeminiStatus
}

data class PatooghUiState(
    val screen: AppScreen = AppScreen.Home,
    val players: List<Player> = emptyList(),
    val settings: AppSettings = AppSettings(),
    val naqqalLine: String = NaqqalComments.pickHomeGreeting(),
    val geminiStatus: GeminiStatus = GeminiStatus.Idle,
    val freshCardCount: Int = 0,
    val freshTaarofCount: Int = 0,
    val freshPantomimeCount: Int = 0,
    val freshHaftSangCount: Int = 0,
    val freshTwentyQCount: Int = 0,
    val hafezAiStatus: GeminiStatus = GeminiStatus.Idle,
    val freshCrazyCategories: List<String>? = null,
    val freshCrazyCount: Int = 0,
    val matchHistory: List<MatchRecord> = emptyList(),
)

private const val NAVIGATION_STACK_KEY = "patoogh_navigation_stack"

internal class AppNavigationStack(initialScreens: List<AppScreen> = listOf(AppScreen.Home)) {
    private val entries = (initialScreens.ifEmpty { listOf(AppScreen.Home) }).toMutableList()

    val current: AppScreen
        get() = entries.last()

    fun push(screen: AppScreen) {
        if (entries.lastOrNull() != screen) entries += screen
    }

    fun pop(): AppScreen {
        if (entries.size > 1) entries.removeAt(entries.lastIndex)
        return current
    }

    fun snapshot(): List<AppScreen> = entries.toList()
}

internal fun encodeAppNavigationStack(screens: List<AppScreen>): String =
    JSONArray().apply {
        screens.forEach { screen ->
            val item = when (screen) {
                is AppScreen.Home -> JSONObject().put("type", "home")
                is AppScreen.Players -> JSONObject().put("type", "players")
                is AppScreen.NightReport -> JSONObject().put("type", "night_report")
                is AppScreen.PartyHost -> JSONObject().put("type", "party_host")
                is AppScreen.PenaltyWheel -> JSONObject()
                    .put("type", "penalty_wheel")
                    .put("suggestedLoserId", screen.suggestedLoserId)
                is AppScreen.Rules -> JSONObject()
                    .put("type", "rules")
                    .put("gameId", screen.gameId.name)
                is AppScreen.Playing -> JSONObject()
                    .put("type", "playing")
                    .put("gameId", screen.gameId.name)
            }
            put(item)
        }
    }.toString()

internal fun decodeAppNavigationStack(encoded: String?): List<AppScreen> {
    if (encoded.isNullOrBlank()) return listOf(AppScreen.Home)
    val decoded = runCatching {
        val json = JSONArray(encoded)
        buildList {
            for (index in 0 until json.length()) {
                val item = json.optJSONObject(index) ?: continue
                val screen = when (item.optString("type")) {
                    "home" -> AppScreen.Home
                    "players" -> AppScreen.Players
                    "night_report" -> AppScreen.NightReport
                    "party_host" -> AppScreen.PartyHost
                    "penalty_wheel" -> AppScreen.PenaltyWheel(
                        item.optString("suggestedLoserId").takeIf { it.isNotBlank() }
                    )
                    "rules" -> runCatching {
                        AppScreen.Rules(GameId.valueOf(item.optString("gameId")))
                    }.getOrNull()
                    "playing" -> runCatching {
                        AppScreen.Playing(GameId.valueOf(item.optString("gameId")))
                    }.getOrNull()
                    else -> null
                }
                if (screen != null) add(screen)
            }
        }
    }.getOrDefault(emptyList())

    return when {
        decoded.isEmpty() -> listOf(AppScreen.Home)
        decoded.first() == AppScreen.Home -> decoded
        else -> listOf(AppScreen.Home) + decoded
    }
}

class PatooghViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {
    private val navigation = AppNavigationStack(
        decodeAppNavigationStack(savedStateHandle.get<String>(NAVIGATION_STACK_KEY))
    )
    private val storage = LocalStorage(application)
    val sound = SoundEngine(application)
    private val gemini = GeminiCardGenerator()

    // Session-scoped no-repeat decks
    val locationsDeck = DeckManager(LocationsBank.items + storage.loadGeneratedLocations())
    val taarofDeck = DeckManager(TaarofBank.items + storage.loadGeneratedTaarofCards())
    val proverbsDeck = DeckManager(ProverbsBank.items + storage.loadGeneratedProverbs())
    val naqqaliWordsDeck = DeckManager(NaqqaliBank.words)
    val naqqaliOpeningsDeck = DeckManager(NaqqaliBank.openingLines)
    val hafezDeck = DeckManager(HafezBank.items)
    val penaltiesDeck = DeckManager(PenaltiesBank.items)
    val lettersDeck = DeckManager(EsmFamilBank.letters)
    val haftSangDeck = DeckManager(HaftSangBank.items)
    val haftSangTwistsDeck = DeckManager(HaftSangBank.twists)
    val twentyQDeck = DeckManager(TraditionalGamesBank.twentyQItems)
    val chistanDeck = DeckManager(TraditionalGamesBank.chistanItems)

    private val _uiState = MutableStateFlow(
        PatooghUiState(
            screen = navigation.current,
            players = storage.loadPlayers(),
            settings = storage.loadSettings(),
            matchHistory = storage.loadMatchHistory(),
        )
    )
    val uiState: StateFlow<PatooghUiState> = _uiState.asStateFlow()

    init {
        val s = _uiState.value.settings
        sound.soundEnabled = s.soundEnabled
        sound.vibrationEnabled = s.vibrationEnabled
    }

    fun navigateTo(screen: AppScreen) {
        navigation.push(screen)
        savedStateHandle[NAVIGATION_STACK_KEY] = encodeAppNavigationStack(navigation.snapshot())
        sound.playTombak()
        val target = navigation.current
        val line = when (target) {
            is AppScreen.Home -> NaqqalComments.pickHomeGreeting()
            is AppScreen.PenaltyWheel -> NaqqalComments.pickPenaltyLine()
            is AppScreen.Playing -> NaqqalComments.pickRoundStart()
            else -> _uiState.value.naqqalLine
        }
        _uiState.update {
            it.copy(
                screen = target,
                naqqalLine = line,
                geminiStatus = GeminiStatus.Idle
            )
        }
    }

    fun navigateBack() {
        if (navigation.current is AppScreen.Home) return
        val previous = navigation.pop()
        savedStateHandle[NAVIGATION_STACK_KEY] = encodeAppNavigationStack(navigation.snapshot())
        sound.playTick()
        _uiState.update {
            it.copy(
                screen = previous,
                geminiStatus = GeminiStatus.Idle,
            )
        }
    }

    fun setNaqqalLine(line: String) {
        _uiState.update { it.copy(naqqalLine = line) }
    }

    fun toggleTheme() {
        sound.playTick()
        _uiState.update { state ->
            val modes = AppThemeMode.entries
            val next = modes[(modes.indexOf(state.settings.themeMode) + 1) % modes.size]
            val newSettings = state.settings.copy(themeMode = next)
            storage.saveSettings(newSettings)
            val line = when (next) {
                AppThemeMode.YALDA -> "هندوانه قاچ شد و انارها دونه! یلداتون مبارک!"
                AppThemeMode.PARTY -> "چراغ‌ها کم، هیجان جمع زیاد!"
                AppThemeMode.GHAHVEKHANEH -> "برگشتیم به قهوه‌خانه‌ی شبانه؛ استکان چای‌ها رو بچینید!"
            }
            state.copy(settings = newSettings, naqqalLine = line)
        }
    }

    fun toggleAnimations() {
        _uiState.update { state ->
            val settings = state.settings.copy(animationsEnabled = !state.settings.animationsEnabled)
            storage.saveSettings(settings)
            state.copy(settings = settings)
        }
    }

    fun adjustTextScale(delta: Float) {
        _uiState.update { state ->
            val scale = (state.settings.textScale + delta).coerceIn(0.9f, 1.25f)
            val settings = state.settings.copy(textScale = scale)
            storage.saveSettings(settings)
            state.copy(settings = settings)
        }
    }

    fun createPartyPlan(
        ageGroup: AgeGroup,
        familiarity: Familiarity,
        availableMinutes: Int,
    ): List<GameId> = PartyContent.createPartyPlan(
        PartyProfile(
            playerCount = _uiState.value.players.size,
            ageGroup = ageGroup,
            familiarity = familiarity,
            availableMinutes = availableMinutes,
        )
    )

    fun toggleSound() {
        _uiState.update { state ->
            val enabled = !state.settings.soundEnabled
            sound.soundEnabled = enabled
            val newSettings = state.settings.copy(soundEnabled = enabled)
            storage.saveSettings(newSettings)
            if (enabled) sound.playTick()
            state.copy(settings = newSettings)
        }
    }

    fun toggleVibration() {
        _uiState.update { state ->
            val enabled = !state.settings.vibrationEnabled
            sound.vibrationEnabled = enabled
            val newSettings = state.settings.copy(vibrationEnabled = enabled)
            storage.saveSettings(newSettings)
            if (enabled) sound.vibrateLight()
            state.copy(settings = newSettings)
        }
    }

    fun addPlayer(name: String, avatar: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        _uiState.update { state ->
            if (state.players.size >= 12) return@update state
            val updated = state.players + Player(
                id = UUID.randomUUID().toString(),
                name = trimmed,
                avatar = avatar.ifBlank { AVAILABLE_AVATARS[state.players.size % AVAILABLE_AVATARS.size] },
                score = 0,
            )
            storage.savePlayers(updated)
            sound.playTombak()
            state.copy(players = updated)
        }
    }

    fun removePlayer(playerId: String) {
        _uiState.update { state ->
            if (state.players.size <= 2) return@update state
            val updated = state.players.filterNot { it.id == playerId }
            storage.savePlayers(updated)
            sound.playTick()
            state.copy(players = updated)
        }
    }

    fun updatePlayerAvatar(playerId: String, avatar: String) {
        _uiState.update { state ->
            val updated = state.players.map {
                if (it.id == playerId) it.copy(avatar = avatar) else it
            }
            storage.savePlayers(updated)
            sound.playTick()
            state.copy(players = updated)
        }
    }

    fun addScore(playerId: String, delta: Int) {
        _uiState.update { state ->
            val updated = state.players.map {
                if (it.id == playerId) it.copy(score = (it.score + delta).coerceAtLeast(0)) else it
            }
            storage.savePlayers(updated)
            state.copy(players = updated)
        }
    }

    fun addScores(deltas: Map<String, Int>) {
        if (deltas.isEmpty()) return
        _uiState.update { state ->
            val updated = state.players.map { p ->
                val d = deltas[p.id] ?: 0
                if (d == 0) p else p.copy(score = (p.score + d).coerceAtLeast(0))
            }
            storage.savePlayers(updated)
            state.copy(players = updated)
        }
    }

    fun resetAllScores() {
        sound.playTick()
        _uiState.update { state ->
            val updated = state.players.map { it.copy(score = 0) }
            storage.savePlayers(updated)
            state.copy(players = updated, naqqalLine = "صفحه امتیازها پاک شد! رقابت از صفر شروع شد!")
        }
    }

    fun clearGeminiStatus() {
        _uiState.update { it.copy(geminiStatus = GeminiStatus.Idle) }
    }

    fun generateFreshCardFor(gameId: GameId) {
        if (_uiState.value.geminiStatus is GeminiStatus.Loading) return
        viewModelScope.launch {
            _uiState.update { it.copy(geminiStatus = GeminiStatus.Loading) }
            when (gameId) {
                GameId.TAAROF_BATTLE -> {
                    when (val res = gemini.generateTaarofScenario()) {
                        is AiCardResult.Success -> {
                            taarofDeck.addFreshCard(
                                TaarofScenario(res.data.title, res.data.scenario, res.data.opener),
                                toFront = true
                            )
                            storage.saveGeneratedTaarofCards(taarofDeck.allItems().filterNot { it in TaarofBank.items })
                            sound.playWin()
                            _uiState.update {
                                it.copy(
                                    geminiStatus = GeminiStatus.Success("کارت تازه «${res.data.title}» به ابتدای دسته اضافه شد!"),
                                    freshCardCount = it.freshCardCount + 1,
                                    freshTaarofCount = it.freshTaarofCount + 1,
                                )
                            }
                        }
                        is AiCardResult.Error -> {
                            _uiState.update { it.copy(geminiStatus = GeminiStatus.Error(res.messageFa)) }
                        }
                    }
                }
                GameId.PANTOMIME -> {
                    when (val res = gemini.generateProverb(proverbsDeck.allItems())) {
                        is AiCardResult.Success -> {
                            proverbsDeck.addFreshCard(res.data, toFront = true)
                            storage.saveGeneratedProverbs(proverbsDeck.allItems().filterNot { it in ProverbsBank.items })
                            sound.playWin()
                            _uiState.update {
                                it.copy(
                                    geminiStatus = GeminiStatus.Success("ضرب‌المثل تازه «${res.data}» اضافه شد!"),
                                    freshCardCount = it.freshCardCount + 1,
                                    freshPantomimeCount = it.freshPantomimeCount + 1,
                                )
                            }
                        }
                        is AiCardResult.Error -> {
                            _uiState.update { it.copy(geminiStatus = GeminiStatus.Error(res.messageFa)) }
                        }
                    }
                }
                GameId.UNINVITED_GUEST -> {
                    when (val res = gemini.generateLocation()) {
                        is AiCardResult.Success -> {
                            locationsDeck.addFreshCard(
                                LocationItem(res.data.name, res.data.hints),
                                toFront = true
                            )
                            storage.saveGeneratedLocations(locationsDeck.allItems().filterNot { it in LocationsBank.items })
                            sound.playWin()
                            _uiState.update {
                                it.copy(
                                    geminiStatus = GeminiStatus.Success("مکان تازه «${res.data.name}» اضافه شد!"),
                                    freshCardCount = it.freshCardCount + 1,
                                )
                            }
                        }
                        is AiCardResult.Error -> {
                            _uiState.update { it.copy(geminiStatus = GeminiStatus.Error(res.messageFa)) }
                        }
                    }
                }
                GameId.HAFT_SANG -> {
                    when (val res = gemini.generateHaftSangCard()) {
                        is AiCardResult.Success -> {
                            haftSangDeck.addFreshCard(
                                HaftSangCard(
                                    phrase = res.data.phrase,
                                    category = res.data.category,
                                    difficulty = res.data.difficulty.coerceIn(1, 3),
                                    tabooWords = res.data.tabooWords,
                                ),
                                toFront = true,
                            )
                            sound.playWin()
                            _uiState.update {
                                it.copy(
                                    geminiStatus = GeminiStatus.Success("کارت هفت‌سنگ تازه «${res.data.phrase}» اضافه شد!"),
                                    freshHaftSangCount = it.freshHaftSangCount + 1,
                                )
                            }
                        }
                        is AiCardResult.Error -> {
                            _uiState.update { it.copy(geminiStatus = GeminiStatus.Error(res.messageFa)) }
                        }
                    }
                }
                GameId.TWENTY_QUESTIONS -> {
                    when (val res = gemini.generateTwentyQItem()) {
                        is AiCardResult.Success -> {
                            twentyQDeck.addFreshCard(
                                TwentyQItem(
                                    answer = res.data.answer,
                                    category = res.data.category,
                                    hints = res.data.hints,
                                ),
                                toFront = true,
                            )
                            sound.playWin()
                            _uiState.update {
                                it.copy(
                                    geminiStatus = GeminiStatus.Success("کارت بیست‌سؤالی تازه اضافه شد! (مخفی نگهش داشتیم تا لو نره 😉)"),
                                    freshTwentyQCount = it.freshTwentyQCount + 1,
                                )
                            }
                        }
                        is AiCardResult.Error -> {
                            _uiState.update { it.copy(geminiStatus = GeminiStatus.Error(res.messageFa)) }
                        }
                    }
                }
                else -> {
                    _uiState.update { it.copy(geminiStatus = GeminiStatus.Idle) }
                }
            }
        }
    }

    fun clearHafezAiStatus() {
        _uiState.update { it.copy(hafezAiStatus = GeminiStatus.Idle) }
    }

    fun generateHafezInterpretation(couplet: HafezCouplet) {
        if (_uiState.value.hafezAiStatus is GeminiStatus.Loading) return
        viewModelScope.launch {
            _uiState.update { it.copy(hafezAiStatus = GeminiStatus.Loading) }
            when (val res = gemini.generateHafezInterpretation(couplet.firstLine, couplet.secondLine)) {
                is AiCardResult.Success -> {
                    sound.playWin()
                    _uiState.update { it.copy(hafezAiStatus = GeminiStatus.Success(res.data)) }
                }
                is AiCardResult.Error -> {
                    _uiState.update { it.copy(hafezAiStatus = GeminiStatus.Error(res.messageFa)) }
                }
            }
        }
    }

    fun generateFreshCrazyCategories() {
        if (_uiState.value.geminiStatus is GeminiStatus.Loading) return
        viewModelScope.launch {
            _uiState.update { it.copy(geminiStatus = GeminiStatus.Loading) }
            when (val res = gemini.generateCrazyCategories()) {
                is AiCardResult.Success -> {
                    sound.playWin()
                    _uiState.update {
                        it.copy(
                            geminiStatus = GeminiStatus.Success("۳ دسته‌ی دیوانه‌ی تازه با Gemini ساخته شد!"),
                            freshCrazyCategories = res.data,
                            freshCrazyCount = it.freshCrazyCount + 1,
                        )
                    }
                }
                is AiCardResult.Error -> {
                    _uiState.update { it.copy(geminiStatus = GeminiStatus.Error(res.messageFa)) }
                }
            }
        }
    }

    fun recordMatch(gameTitle: String, winnerLabel: String, scoreSummary: String) {
        val rec = MatchRecord(
            id = UUID.randomUUID().toString(),
            gameTitle = gameTitle,
            winnerLabel = winnerLabel,
            scoreSummary = scoreSummary,
            timestampMs = System.currentTimeMillis(),
        )
        _uiState.update { state ->
            val updated = (listOf(rec) + state.matchHistory).take(20)
            storage.saveMatchHistory(updated)
            state.copy(matchHistory = updated)
        }
    }

    fun clearMatchHistory() {
        sound.playTick()
        storage.saveMatchHistory(emptyList())
        _uiState.update { it.copy(matchHistory = emptyList()) }
    }

    fun getAllPenalties(): List<PenaltyItem> = PenaltiesBank.items
    fun drawPenaltyWheelBatch(): List<PenaltyItem> = penaltiesDeck.drawMultiple(12)
    fun getRandomLocation(): LocationItem = locationsDeck.draw()
    fun getRandomTaarof(): TaarofScenario = taarofDeck.draw()
    fun getRandomProverb(): String = proverbsDeck.draw()
    fun getThreeNaqqaliWords(): List<String> = naqqaliWordsDeck.drawMultiple(3)
    fun getNaqqaliOpening(): String = naqqaliOpeningsDeck.draw()
    fun getRandomHafez(): HafezCouplet = hafezDeck.draw()
    fun getRandomLetter(): String = lettersDeck.draw()

    fun getRandomHaftSangCard(): HaftSangCard = haftSangDeck.draw()
    fun getRandomHaftSangTwist(): String = haftSangTwistsDeck.draw()
    fun getRandomTwentyQ(): TwentyQItem = twentyQDeck.draw()
    fun getRandomChistan(): ChistanItem = chistanDeck.draw()
    override fun onCleared() {
        sound.release()
        super.onCleared()
    }
}
