package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.configureAppCheck
import com.example.data.GameId
import com.example.ui.components.EslimiBackground
import com.example.ui.components.PatooghTopBar
import com.example.ui.components.RulesGateScreen
import com.example.ui.games.EsmFamilGame
import com.example.ui.screens.NightReportScreen
import com.example.ui.games.TwentyQuestionsGame
import com.example.ui.games.ShahDozdVazirGame
import com.example.ui.games.HaftSangGame
import com.example.ui.games.GolYaPoochGame
import com.example.ui.games.HafezFalGame
import com.example.ui.games.MosharehGame
import com.example.ui.games.NaqqaliGame
import com.example.ui.games.PantomimeGame
import com.example.ui.games.MemoryMatchGame
import com.example.ui.games.SoundGuessGame
import com.example.ui.games.TaarofBattleGame
import com.example.ui.games.UninvitedGuestGame
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PenaltyWheelScreen
import com.example.ui.screens.PlayersScreen
import com.example.ui.screens.PartyHostScreen
import com.example.ui.theme.PatooghTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or ViewModels.
        configureAppCheck(this, intent)

        // Keep screen awake during pass-the-phone party games (Wake Lock equivalent).
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
        )

        setContent {
            val vm: PatooghViewModel = viewModel()
            PatooghApp(vm)
        }
    }
}

@Composable
private fun PatooghApp(vm: PatooghViewModel) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val saveableStateHolder = rememberSaveableStateHolder()

    BackHandler(enabled = state.screen !is AppScreen.Home) {
        vm.navigateBack()
    }

    PatooghTheme(mode = state.settings.themeMode, textScale = state.settings.textScale) {
        EslimiBackground {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            ) {
                AnimatedContent(
                    targetState = state.screen,
                    transitionSpec = {
                        if (state.settings.animationsEnabled) {
                            fadeIn() togetherWith fadeOut()
                        } else {
                            EnterTransition.None togetherWith ExitTransition.None
                        }
                    },
                    label = "screen_transition",
                ) { screen ->
                    saveableStateHolder.SaveableStateProvider(key = screen.toString()) {
                    when (screen) {
                        is AppScreen.Home -> HomeScreen(
                            players = state.players,
                            themeMode = state.settings.themeMode,
                            soundEnabled = state.settings.soundEnabled,
                            vibrationEnabled = state.settings.vibrationEnabled,
                            naqqalLine = state.naqqalLine,
                            sound = vm.sound,
                            onToggleTheme = vm::toggleTheme,
                            onToggleSound = vm::toggleSound,
                            onToggleVibration = vm::toggleVibration,
                            onOpenPlayers = { vm.navigateTo(AppScreen.Players) },
                            onOpenPartyHost = { vm.navigateTo(AppScreen.PartyHost) },
                            onOpenNightReport = { vm.navigateTo(AppScreen.NightReport) },
                            onOpenPenaltyWheel = { vm.navigateTo(AppScreen.PenaltyWheel()) },
                            onSelectGame = { game -> vm.navigateTo(AppScreen.Rules(game)) },
                        )

                        is AppScreen.Players -> PlayersScreen(
                            players = state.players,
                            themeMode = state.settings.themeMode,
                            soundEnabled = state.settings.soundEnabled,
                            onBack = vm::navigateBack,
                            onToggleTheme = vm::toggleTheme,
                            onToggleSound = vm::toggleSound,
                            onAddPlayer = vm::addPlayer,
                            onRemovePlayer = vm::removePlayer,
                            onChangeAvatar = vm::updatePlayerAvatar,
                            onAdjustScore = vm::addScore,
                            onAddScores = vm::addScores,
                            onResetScores = vm::resetAllScores,
                        )

                        is AppScreen.PartyHost -> PartyHostScreen(
                            players = state.players,
                            themeMode = state.settings.themeMode,
                            soundEnabled = state.settings.soundEnabled,
                            animationsEnabled = state.settings.animationsEnabled,
                            textScale = state.settings.textScale,
                            onBack = vm::navigateBack,
                            onToggleTheme = vm::toggleTheme,
                            onToggleSound = vm::toggleSound,
                            onToggleAnimations = vm::toggleAnimations,
                            onAdjustTextScale = vm::adjustTextScale,
                            createPartyPlan = vm::createPartyPlan,
                            onSelectGame = { game -> vm.navigateTo(AppScreen.Rules(game)) },
                        )

                        is AppScreen.NightReport -> NightReportScreen(
                            players = state.players,
                            matchHistory = state.matchHistory,
                            freshCardCount = state.freshCardCount + state.freshCrazyCount + state.freshHaftSangCount + state.freshTwentyQCount,
                            sound = vm.sound,
                            themeMode = state.settings.themeMode,
                            soundEnabled = state.settings.soundEnabled,
                            onBack = vm::navigateBack,
                            onToggleTheme = vm::toggleTheme,
                            onToggleSound = vm::toggleSound,
                            onClearHistory = vm::clearMatchHistory,
                            onOpenPenaltyWheel = { loserId -> vm.navigateTo(AppScreen.PenaltyWheel(loserId)) },
                        )

                        is AppScreen.PenaltyWheel -> PenaltyWheelScreen(
                            players = state.players,
                            suggestedLoserId = screen.suggestedLoserId,
                            onDrawPenalties = vm::drawPenaltyWheelBatch,
                            sound = vm.sound,
                            themeMode = state.settings.themeMode,
                            soundEnabled = state.settings.soundEnabled,
                            naqqalLine = state.naqqalLine,
                            onBack = vm::navigateBack,
                            onToggleTheme = vm::toggleTheme,
                            onToggleSound = vm::toggleSound,
                            onAwardBravePoint = { id -> vm.addScore(id, 3) },
                        )

                        is AppScreen.Rules -> {
                            BackHandler { vm.navigateBack() }
                            val supportsGemini = screen.gameId == GameId.TAAROF_BATTLE ||
                                screen.gameId == GameId.PANTOMIME ||
                                screen.gameId == GameId.UNINVITED_GUEST ||
                                screen.gameId == GameId.ESM_FAMIL ||
                                screen.gameId == GameId.HAFT_SANG ||
                                screen.gameId == GameId.TWENTY_QUESTIONS
                            Column(modifier = Modifier.fillMaxSize()) {
                                PatooghTopBar(
                                    title = screen.gameId.title,
                                    themeMode = state.settings.themeMode,
                                    soundEnabled = state.settings.soundEnabled,
                                    onBack = vm::navigateBack,
                                    onToggleTheme = vm::toggleTheme,
                                    onToggleSound = vm::toggleSound,
                                )
                                RulesGateScreen(
                                    gameId = screen.gameId,
                                    playerCount = state.players.size,
                                    geminiStatus = state.geminiStatus,
                                    onGenerateFreshCard = when {
                                        screen.gameId == GameId.ESM_FAMIL -> vm::generateFreshCrazyCategories
                                        supportsGemini -> ({ vm.generateFreshCardFor(screen.gameId) })
                                        else -> null
                                    },
                                    onStart = {
                                        // A fresh start must not resurrect a previous round saved
                                        // under the same destination key. Back navigation still
                                        // retains the state until the player explicitly starts again.
                                        saveableStateHolder.removeState(AppScreen.Playing(screen.gameId).toString())
                                        vm.navigateTo(AppScreen.Playing(screen.gameId))
                                    },
                                    onOpenPlayers = { vm.navigateTo(AppScreen.Players) },
                                )
                            }
                        }

                        is AppScreen.Playing -> when (screen.gameId) {
                            GameId.GOL_YA_POOCH -> GolYaPoochGame(
                                players = state.players,
                                sound = vm.sound,
                                themeMode = state.settings.themeMode,
                                soundEnabled = state.settings.soundEnabled,
                                onBack = vm::navigateBack,
                                onToggleTheme = vm::toggleTheme,
                                onToggleSound = vm::toggleSound,
                                onAddScores = vm::addScores,
                                onRecordMatch = vm::recordMatch,
                                onOpenPenaltyWheel = { loserId -> vm.navigateTo(AppScreen.PenaltyWheel(loserId)) },
                            )

                            GameId.SHAH_DOZD_VAZIR -> ShahDozdVazirGame(
                                players = state.players,
                                sound = vm.sound,
                                themeMode = state.settings.themeMode,
                                soundEnabled = state.settings.soundEnabled,
                                onBack = vm::navigateBack,
                                onToggleTheme = vm::toggleTheme,
                                onToggleSound = vm::toggleSound,
                                onAddScores = vm::addScores,
                                onRecordMatch = vm::recordMatch,
                                onOpenPenaltyWheel = { loserId -> vm.navigateTo(AppScreen.PenaltyWheel(loserId)) },
                            )

                            GameId.TWENTY_QUESTIONS -> TwentyQuestionsGame(
                                players = state.players,
                                drawTwentyQ = vm::getRandomTwentyQ,
                                drawChistan = vm::getRandomChistan,
                                geminiStatus = state.geminiStatus,
                                freshCardCount = state.freshTwentyQCount,
                                onGenerateFreshCard = { vm.generateFreshCardFor(GameId.TWENTY_QUESTIONS) },
                                sound = vm.sound,
                                themeMode = state.settings.themeMode,
                                soundEnabled = state.settings.soundEnabled,
                                onBack = vm::navigateBack,
                                onToggleTheme = vm::toggleTheme,
                                onToggleSound = vm::toggleSound,
                                onAddScore = vm::addScore,
                                onRecordMatch = vm::recordMatch,
                            )

                            GameId.HAFT_SANG -> HaftSangGame(
                                players = state.players,
                                drawCard = vm::getRandomHaftSangCard,
                                drawTwist = vm::getRandomHaftSangTwist,
                                geminiStatus = state.geminiStatus,
                                freshCardCount = state.freshHaftSangCount,
                                onGenerateFreshCard = { vm.generateFreshCardFor(GameId.HAFT_SANG) },
                                sound = vm.sound,
                                themeMode = state.settings.themeMode,
                                soundEnabled = state.settings.soundEnabled,
                                onBack = vm::navigateBack,
                                onToggleTheme = vm::toggleTheme,
                                onToggleSound = vm::toggleSound,
                                onAddScores = vm::addScores,
                                onRecordMatch = vm::recordMatch,
                                onOpenPenaltyWheel = { loserId -> vm.navigateTo(AppScreen.PenaltyWheel(loserId)) },
                            )

                            GameId.UNINVITED_GUEST -> UninvitedGuestGame(
                                players = state.players,
                                drawLocation = vm::getRandomLocation,
                                sound = vm.sound,
                                themeMode = state.settings.themeMode,
                                soundEnabled = state.settings.soundEnabled,
                                onBack = vm::navigateBack,
                                onToggleTheme = vm::toggleTheme,
                                onToggleSound = vm::toggleSound,
                                onAddScores = vm::addScores,
                                onOpenPenaltyWheel = { loserId -> vm.navigateTo(AppScreen.PenaltyWheel(loserId)) },
                            )

                            GameId.TAAROF_BATTLE -> TaarofBattleGame(
                                players = state.players,
                                drawScenario = vm::getRandomTaarof,
                                geminiStatus = state.geminiStatus,
                                freshCardCount = state.freshTaarofCount,
                                onGenerateFreshCard = { vm.generateFreshCardFor(GameId.TAAROF_BATTLE) },
                                sound = vm.sound,
                                themeMode = state.settings.themeMode,
                                soundEnabled = state.settings.soundEnabled,
                                onBack = vm::navigateBack,
                                onToggleTheme = vm::toggleTheme,
                                onToggleSound = vm::toggleSound,
                                onAddScore = vm::addScore,
                                onOpenPenaltyWheel = { loserId -> vm.navigateTo(AppScreen.PenaltyWheel(loserId)) },
                            )

                            GameId.MOSHAREH -> MosharehGame(
                                players = state.players,
                                sound = vm.sound,
                                themeMode = state.settings.themeMode,
                                soundEnabled = state.settings.soundEnabled,
                                onBack = vm::navigateBack,
                                onToggleTheme = vm::toggleTheme,
                                onToggleSound = vm::toggleSound,
                                onAddScores = vm::addScores,
                                onOpenPenaltyWheel = { vm.navigateTo(AppScreen.PenaltyWheel()) },
                            )

                            GameId.ESM_FAMIL -> EsmFamilGame(
                                players = state.players,
                                drawLetter = vm::getRandomLetter,
                                geminiStatus = state.geminiStatus,
                                freshCrazyCategories = state.freshCrazyCategories,
                                freshCrazyCount = state.freshCrazyCount,
                                onGenerateCrazyCategories = vm::generateFreshCrazyCategories,
                                sound = vm.sound,
                                themeMode = state.settings.themeMode,
                                soundEnabled = state.settings.soundEnabled,
                                onBack = vm::navigateBack,
                                onToggleTheme = vm::toggleTheme,
                                onToggleSound = vm::toggleSound,
                                onAddScores = vm::addScores,
                            )

                            GameId.PANTOMIME -> PantomimeGame(
                                players = state.players,
                                drawProverb = vm::getRandomProverb,
                                geminiStatus = state.geminiStatus,
                                freshCardCount = state.freshPantomimeCount,
                                onGenerateFreshCard = { vm.generateFreshCardFor(GameId.PANTOMIME) },
                                sound = vm.sound,
                                themeMode = state.settings.themeMode,
                                soundEnabled = state.settings.soundEnabled,
                                onBack = vm::navigateBack,
                                onToggleTheme = vm::toggleTheme,
                                onToggleSound = vm::toggleSound,
                                onAddScores = vm::addScores,
                                onOpenPenaltyWheel = { vm.navigateTo(AppScreen.PenaltyWheel()) },
                            )

                            GameId.NAQQALI -> NaqqaliGame(
                                players = state.players,
                                drawThreeWords = vm::getThreeNaqqaliWords,
                                drawOpening = vm::getNaqqaliOpening,
                                sound = vm.sound,
                                themeMode = state.settings.themeMode,
                                soundEnabled = state.settings.soundEnabled,
                                onBack = vm::navigateBack,
                                onToggleTheme = vm::toggleTheme,
                                onToggleSound = vm::toggleSound,
                                onAddScore = vm::addScore,
                            )

                            GameId.HAFEZ_FAL -> HafezFalGame(
                                players = state.players,
                                drawHafez = vm::getRandomHafez,
                                hafezAiStatus = state.hafezAiStatus,
                                onGenerateInterpretation = vm::generateHafezInterpretation,
                                onClearInterpretation = vm::clearHafezAiStatus,
                                sound = vm.sound,
                                themeMode = state.settings.themeMode,
                                soundEnabled = state.settings.soundEnabled,
                                onBack = vm::navigateBack,
                                onToggleTheme = vm::toggleTheme,
                                onToggleSound = vm::toggleSound,
                                onAddScore = vm::addScore,
                            )

                            GameId.MEMORY_MATCH -> MemoryMatchGame(
                                players = state.players,
                                sound = vm.sound,
                                themeMode = state.settings.themeMode,
                                soundEnabled = state.settings.soundEnabled,
                                onBack = vm::navigateBack,
                                onToggleTheme = vm::toggleTheme,
                                onToggleSound = vm::toggleSound,
                                onAddScore = vm::addScore,
                            )

                            GameId.SOUND_GUESS -> SoundGuessGame(
                                players = state.players,
                                sound = vm.sound,
                                themeMode = state.settings.themeMode,
                                soundEnabled = state.settings.soundEnabled,
                                onBack = vm::navigateBack,
                                onToggleTheme = vm::toggleTheme,
                                onToggleSound = vm::toggleSound,
                                onAddScore = vm::addScore,
                            )
                        }
                    }
                    }
                }
            }
        }
    }
}
