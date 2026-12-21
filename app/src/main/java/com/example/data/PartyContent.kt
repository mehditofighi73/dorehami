package com.example.data

data class PartyProfile(
    val playerCount: Int,
    val ageGroup: AgeGroup,
    val familiarity: Familiarity,
    val availableMinutes: Int,
) {
    init {
        require(playerCount in 0..12) { "Party size must be between 0 and 12 players." }
        require(availableMinutes >= 0) { "Available time cannot be negative." }
    }
}

enum class AgeGroup { FAMILY, TEENS, ADULTS }
enum class Familiarity { NEW_GROUP, FRIENDS, CLOSE_FAMILY }

data class SoundPattern(
    val id: String,
    val title: String,
    val beepCount: Int,
    val longBeep: Boolean = false,
) : java.io.Serializable {
    init {
        require(id.isNotBlank())
        require(title.isNotBlank())
        require(beepCount in 1..4)
        require(!longBeep || beepCount == 1)
    }
}

object PartyContent {
    val memoryCards = GameContentPack(
        id = "memory-classic",
        title = "نشانه‌های دورهمی",
        version = 1,
        items = listOf("🫖", "🍉", "🌹", "🧿", "🐟", "🥖", "🎭", "🍋"),
    )

    val soundPatterns = GameContentPack(
        id = "synthetic-beeps",
        title = "الگوهای بوق ساخته‌شده",
        version = 1,
        items = listOf(
            SoundPattern("single", "تک‌بوق", beepCount = 1),
            SoundPattern("double", "دوبوق", beepCount = 2),
            SoundPattern("triple", "سه‌بوق", beepCount = 3),
            SoundPattern("long", "بوق کشیده", beepCount = 1, longBeep = true),
        ),
    )

    fun dailyChallengeIndex(dateKey: Int, itemCount: Int): Int {
        require(itemCount > 0)
        return Math.floorMod(dateKey, itemCount)
    }

    fun createPartyPlan(profile: PartyProfile): List<GameId> {
        if (profile.playerCount < 2 || profile.availableMinutes <= 0) return emptyList()

        val candidates = GameId.entries
            .filter { !it.isAppendix && it.minPlayers <= profile.playerCount }
            .shuffled()
            .sortedBy { game ->
                when {
                    profile.ageGroup == AgeGroup.FAMILY && game == GameId.TAAROF_BATTLE -> -1
                    profile.familiarity == Familiarity.NEW_GROUP && game == GameId.ESM_FAMIL -> 0
                    profile.familiarity == Familiarity.FRIENDS && game == GameId.PANTOMIME -> 0
                    profile.familiarity == Familiarity.CLOSE_FAMILY && game == GameId.NAQQALI -> 0
                    else -> 1
                }
            }

        val plan = mutableListOf<GameId>()
        var minutes = 0
        candidates.forEach { game ->
            if (plan.size < 5 && minutes + game.durationMinutes <= profile.availableMinutes) {
                plan += game
                minutes += game.durationMinutes
            }
        }
        return plan
    }
}
