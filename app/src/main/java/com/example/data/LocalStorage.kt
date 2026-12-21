package com.example.data

import android.content.Context
import com.example.ui.theme.AppThemeMode
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private const val PREFS_NAME = "patoogh_local_storage"
private const val KEY_PLAYERS = "players_json"
private const val KEY_THEME = "theme_mode"
private const val KEY_SOUND = "sound_enabled"
private const val KEY_VIBRATION = "vibration_enabled"
private const val KEY_ANIMATIONS = "animations_enabled"
private const val KEY_TEXT_SCALE = "text_scale"
private const val KEY_GEMINI_TAAROF = "gemini_taarof_cards"
private const val KEY_GEMINI_PROVERBS = "gemini_proverb_cards"
private const val KEY_GEMINI_LOCATIONS = "gemini_location_cards"
private const val KEY_MATCH_HISTORY = "match_history_json"

class LocalStorage(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadPlayers(): List<Player> {
        val raw = prefs.getString(KEY_PLAYERS, null) ?: return defaultPlayers()
        return try {
            val arr = JSONArray(raw)
            val list = (0 until arr.length()).mapNotNull { i ->
                val obj = arr.getJSONObject(i)
                val id = obj.optString("id").ifBlank { UUID.randomUUID().toString() }
                val name = obj.optString("name").trim()
                val avatar = obj.optString("avatar").ifBlank { AVAILABLE_AVATARS[i % AVAILABLE_AVATARS.size] }
                val score = obj.optInt("score", 0)
                if (name.isEmpty()) null else Player(id = id, name = name, avatar = avatar, score = score)
            }
            if (list.isEmpty()) defaultPlayers() else list
        } catch (_: Exception) {
            defaultPlayers()
        }
    }

    fun savePlayers(players: List<Player>) {
        val arr = JSONArray()
        players.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("avatar", p.avatar)
                    put("score", p.score)
                }
            )
        }
        prefs.edit().putString(KEY_PLAYERS, arr.toString()).apply()
    }

    private fun readArray(key: String): JSONArray =
        runCatching { JSONArray(prefs.getString(key, "[]")) }.getOrDefault(JSONArray())

    fun loadGeneratedTaarofCards(): List<TaarofScenario> {
        val arr = readArray(KEY_GEMINI_TAAROF)
        return (0 until arr.length()).mapNotNull { index ->
            runCatching {
                arr.getJSONObject(index).let { obj ->
                    val title = obj.optString("title").trim()
                    val scenario = obj.optString("scenario").trim()
                    val opener = obj.optString("opener").trim()
                    if (title.isBlank() || scenario.isBlank() || opener.isBlank()) null
                    else TaarofScenario(title, scenario, opener)
                }
            }.getOrNull()
        }.distinct().takeLast(100)
    }

    fun saveGeneratedTaarofCards(cards: List<TaarofScenario>) {
        val arr = JSONArray()
        cards.distinct().takeLast(100).forEach { card ->
            arr.put(JSONObject().apply {
                put("title", card.title)
                put("scenario", card.scenario)
                put("opener", card.opener)
            })
        }
        prefs.edit().putString(KEY_GEMINI_TAAROF, arr.toString()).apply()
    }

    fun loadGeneratedProverbs(): List<String> {
        val arr = readArray(KEY_GEMINI_PROVERBS)
        return (0 until arr.length()).mapNotNull { index ->
            arr.optString(index).trim().takeIf { it.isNotBlank() }
        }.distinct().takeLast(100)
    }

    fun saveGeneratedProverbs(cards: List<String>) {
        val arr = JSONArray()
        cards.map { it.trim() }.filter(String::isNotBlank).distinct().takeLast(100)
            .forEach { arr.put(it) }
        prefs.edit().putString(KEY_GEMINI_PROVERBS, arr.toString()).apply()
    }

    fun loadGeneratedLocations(): List<LocationItem> {
        val arr = readArray(KEY_GEMINI_LOCATIONS)
        return (0 until arr.length()).mapNotNull { index ->
            runCatching {
                arr.getJSONObject(index).let { obj ->
                    val name = obj.optString("name").trim()
                    val rawHints = obj.optJSONArray("hints") ?: JSONArray()
                    val hints = (0 until rawHints.length()).mapNotNull { hintIndex ->
                        rawHints.optString(hintIndex).trim().takeIf { it.isNotBlank() }
                    }
                    if (name.isBlank() || hints.isEmpty()) null else LocationItem(name, hints)
                }
            }.getOrNull()
        }.distinct().takeLast(100)
    }

    fun saveGeneratedLocations(cards: List<LocationItem>) {
        val arr = JSONArray()
        cards.distinct().takeLast(100).forEach { card ->
            arr.put(JSONObject().apply {
                put("name", card.name)
                put("hints", JSONArray().apply { card.hints.forEach { put(it) } })
            })
        }
        prefs.edit().putString(KEY_GEMINI_LOCATIONS, arr.toString()).apply()
    }

    fun loadSettings(): AppSettings {
        val themeStr = prefs.getString(KEY_THEME, AppThemeMode.GHAHVEKHANEH.name)
        val theme = runCatching { AppThemeMode.valueOf(themeStr ?: "") }
            .getOrDefault(AppThemeMode.GHAHVEKHANEH)
        return AppSettings(
            themeMode = theme,
            soundEnabled = prefs.getBoolean(KEY_SOUND, true),
            vibrationEnabled = prefs.getBoolean(KEY_VIBRATION, true),
            animationsEnabled = prefs.getBoolean(KEY_ANIMATIONS, true),
            textScale = prefs.getFloat(KEY_TEXT_SCALE, 1f).coerceIn(0.9f, 1.25f),
        )
    }

    fun saveSettings(settings: AppSettings) {
        prefs.edit()
            .putString(KEY_THEME, settings.themeMode.name)
            .putBoolean(KEY_SOUND, settings.soundEnabled)
            .putBoolean(KEY_VIBRATION, settings.vibrationEnabled)
            .putBoolean(KEY_ANIMATIONS, settings.animationsEnabled)
            .putFloat(KEY_TEXT_SCALE, settings.textScale.coerceIn(0.9f, 1.25f))
            .apply()
    }

    fun loadMatchHistory(): List<MatchRecord> {
        val raw = prefs.getString(KEY_MATCH_HISTORY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.getJSONObject(i)
                val gameTitle = obj.optString("gameTitle").trim()
                if (gameTitle.isEmpty()) null
                else MatchRecord(
                    id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                    gameTitle = gameTitle,
                    winnerLabel = obj.optString("winnerLabel"),
                    scoreSummary = obj.optString("scoreSummary"),
                    timestampMs = obj.optLong("timestampMs", 0L),
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveMatchHistory(records: List<MatchRecord>) {
        val arr = JSONArray()
        records.take(20).forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("gameTitle", r.gameTitle)
                    put("winnerLabel", r.winnerLabel)
                    put("scoreSummary", r.scoreSummary)
                    put("timestampMs", r.timestampMs)
                }
            )
        }
        prefs.edit().putString(KEY_MATCH_HISTORY, arr.toString()).apply()
    }

    private fun defaultPlayers(): List<Player> = listOf(
        Player(id = UUID.randomUUID().toString(), name = "سارا", avatar = "🌹", score = 0),
        Player(id = UUID.randomUUID().toString(), name = "امیر", avatar = "🫖", score = 0),
        Player(id = UUID.randomUUID().toString(), name = "نیما", avatar = "🍉", score = 0),
        Player(id = UUID.randomUUID().toString(), name = "مینا", avatar = "🧿", score = 0),
    )
}
