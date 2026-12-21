package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AppThemeMode

val AVAILABLE_AVATARS = listOf("🧿", "🍉", "🫖", "🐟", "🥖", "🚗", "🌹", "🍋")

data class Player(
    val id: String,
    val name: String,
    val avatar: String,
    val score: Int = 0,
)

/** Chooses a starter from the current roster, or null when no players are registered. */
fun selectRandomStarter(players: List<Player>): Player? = players.randomOrNull()

/** A generated card may replace the visible card only if the game is waiting for its next card. */
fun shouldReplaceCurrentCardAfterGeneration(
    generatedCardCount: Int,
    lastSeenCardCount: Int,
    isWaitingForNextCard: Boolean,
): Boolean = generatedCardCount > lastSeenCardCount && isWaitingForNextCard

/** Splits a team-level reward across its members without losing or creating points. */
fun distributeTeamPoints(team: List<Player>, totalPoints: Int): Map<String, Int> {
    val members = team.distinctBy { it.id }
    if (members.isEmpty() || totalPoints <= 0) return emptyMap()
    val basePoints = totalPoints / members.size
    val remainder = totalPoints % members.size
    return members.mapIndexedNotNull { index, player ->
        val points = basePoints + if (index < remainder) 1 else 0
        if (points > 0) player.id to points else null
    }.toMap()
}

enum class GameId(
    val title: String,
    val subtitle: String,
    val emoji: String,
    val minPlayers: Int,
    val ruleLines: List<String>,
    val accentHex: Long,
    val isAppendix: Boolean = false,
    val durationMinutes: Int = 8,
) {
    UNINVITED_GUEST(
        title = "مهمون ناخونده",
        subtitle = "کی لو می‌ره؟",
        emoji = "🕵️",
        minPlayers = 3,
        ruleLines = listOf(
            "گوشی را دست‌به‌دست کنید؛ هرکس دکمه را نگه دارد تا مکان مشترک را ببیند (جز یک مهمون ناخونده!).",
            "۵ دقیقه سؤال‌های غیرمستقیم بپرسید تا ناخونده لو برود، بدون اینکه اسم مکان را لو بدهید.",
            "در پایان رأی بدهید؛ اگر ناخونده گیر بیفتد، یک شانس برای حدس زدن مکان دارد!"
        ),
        accentHex = 0xFF14B8A6,
    ),
    TAAROF_BATTLE(
        title = "نبرد تعارف",
        subtitle = "قابله‌تان نیست!",
        emoji = "🫖",
        minPlayers = 2,
        ruleLines = listOf(
            "دو نفر روبه‌روی هم می‌نشینند و روی یک سناریوی ایرانی تعارف را شروع می‌کنند.",
            "مکث بیشتر از ۴ ثانیه، تکرار جمله، یا «قبول کردن» یعنی باختِ فوری!",
            "جمع با «تعارف‌سنج» انیمیشنی داوری می‌کند و برنده امتیاز می‌گیرد."
        ),
        accentHex = 0xFFF5B041,
    ),
    MOSHAREH(
        title = "مشاعره‌ی نبردی",
        subtitle = "بیت بزن ببر!",
        emoji = "📜",
        minPlayers = 2,
        ruleLines = listOf(
            "دو تیم با ۳ جان روبه‌روی هم می‌نشینند و هر نوبت ۲۰ ثانیه برای خواندن بیت فرصت دارند.",
            "حرف آخر بیتِ قبلی را با یک لمس از شبکه‌ی حروف فارسی انتخاب کنید تا حرف شروع تیم بعد شود.",
            "با دکمه‌ی «اعتراض»، جمع رأی می‌دهد که بیت واقعی بوده یا من‌درآوردی!"
        ),
        accentHex = 0xFF38BDF8,
    ),
    ESM_FAMIL(
        title = "اسم‌وفامیلِ انفجاری",
        subtitle = "سوت کتری و استپ!",
        emoji = "💥",
        minPlayers = 2,
        ruleLines = listOf(
            "یک حرف تصادفی و ۶ دسته‌ی عجیب و غریب (نصفش دیوانه!) روی صفحه می‌آید.",
            "روی کاغذ یا در ذهن بنویسید؛ تایمر آخرش سوت کتری می‌زند یا سریع‌ترین نفر «استپ!» می‌زند.",
            "جمع امتیاز می‌دهد: ۱۰ امتیاز برای جواب یکتا و ۵ امتیاز برای جواب تکراری!"
        ),
        accentHex = 0xFFEC4899,
    ),
    PANTOMIME(
        title = "پانتومیم ضرب‌المثلی",
        subtitle = "بی‌صدا اجرا کن!",
        emoji = "🎭",
        minPlayers = 2,
        ruleLines = listOf(
            "دو تیم تشکیل بدهید؛ یک نفر فقط با اشاره و بدون حرف زدن ضرب‌المثل را اجرا می‌کند.",
            "هر نوبت ۶۰ ثانیه فرصت دارید و حداکثر ۲ بار می‌توانید کارت را رد کنید.",
            "برای هر ضرب‌المثل درست امتیاز بگیرید و قهرمان شب را معلوم کنید!"
        ),
        accentHex = 0xFFA855F7,
    ),
    NAQQALI(
        title = "نقالیِ دیوانه",
        subtitle = "حماسه‌ی امشب!",
        emoji = "🔥",
        minPlayers = 2,
        ruleLines = listOf(
            "هر نفر ۳ کلمه‌ی تصادفی و بامزه می‌گیرد و در ۲۰ ثانیه ادامه‌ی داستان را به سبک نقالی می‌گوید.",
            "جمع به هر اجرای حماسی از ۱ تا ۵ امتیاز می‌دهد و جمله ذخیره می‌شود.",
            "در پایان «حماسه‌ی امشب» کامل نمایش داده می‌شود و می‌توانید کپی کنید!"
        ),
        accentHex = 0xFFF97316,
    ),
    MEMORY_MATCH(
        title = "چالش حافظه",
        subtitle = "کارت‌های جفت رو پیدا کن!",
        emoji = "🧠",
        minPlayers = 2,
        ruleLines = listOf(
            "نوبتی دو کارت را برگردانید و جای تصویرها را به خاطر بسپارید.",
            "اگر دو کارت یکسان باشند، جفت را نگه دارید و یک امتیاز بگیرید.",
            "وقتی همهٔ جفت‌ها پیدا شدند، بازیکنی که جفت‌های بیشتری دارد برنده است.",
        ),
        accentHex = 0xFF38BDF8,
        durationMinutes = 5,
    ),
    SOUND_GUESS(
        title = "حدس الگوی بوق",
        subtitle = "گوش کن و الگو رو پیدا کن!",
        emoji = "🔊",
        minPlayers = 2,
        ruleLines = listOf(
            "هر بازیکن نوبتی دکمهٔ پخش را می‌زند و به الگوی بوق‌های ساخته‌شده گوش می‌کند.",
            "از میان گزینه‌ها، الگوی شنیده‌شده را انتخاب کنید.",
            "هر پاسخ درست یک امتیاز دارد؛ پس از نوبت همه، امتیازها را مقایسه کنید.",
        ),
        accentHex = 0xFF14B8A6,
        durationMinutes = 4,
    ),
    HAFT_SANG(
        title = "هفت‌سنگِ پیشرفته",
        subtitle = "پانتومیم + تابو + امتیاز گروهی",
        emoji = "🪨",
        minPlayers = 2,
        ruleLines = listOf(
            "بازیکن‌ها به ۲ تیم تقسیم می‌شوند؛ هر سنگ یک کارت پیشرفته (پانتومیم، تابو یا یک‌کلمه‌ای) با چالش حرکتی دارد.",
            "با هر حدس درست یک سنگ می‌افتد و امتیازِ همان سنگ (۱ تا ۳) ثبت می‌شود؛ افتادنِ کلِ ۷ سنگ = ۵ امتیاز بونوس!",
            "در پایان هر نوبت می‌توانید داوری را اصلاح کنید و امتیازها را مستقیم برای اعضای تیم ثبت نمایید!"
        ),
        accentHex = 0xFF22D3EE,
    ),
    GOL_YA_POOCH(
        title = "گل یا پوچِ تیمی",
        subtitle = "بلوف و چشم‌خوانی!",
        emoji = "🤲",
        minPlayers = 2,
        ruleLines = listOf(
            "دو تیم تشکیل می‌شوند؛ میزبان مخفیانه «گل» را در یکی از مشت‌ها پنهان می‌کند (با گزینه‌ی شاه‌گل ۲ امتیازی!).",
            "تیم مقابل می‌تواند با «پوچ‌گیری» دست‌های خالی را باز کند یا با «گل اینجاست!» شانسش را بزند.",
            "در پایان مسابقه امتیازهای تیمی را مستقیم برای همه‌ی اعضای هر تیم در جدول اصلی ثبت کنید!"
        ),
        accentHex = 0xFF10B981,
    ),
    SHAH_DOZD_VAZIR(
        title = "شاه، دزد، وزیر",
        subtitle = "کاغذقرعه‌ی کلاسیک",
        emoji = "👑",
        minPlayers = 3,
        ruleLines = listOf(
            "هر بازیکن با نگه‌داشتن کارت، نقش مخفی‌اش (شاه، وزیر، دزد، جلاد، عسس یا رعیت) را می‌بیند.",
            "شاه و وزیر معرفی می‌شوند؛ وزیر باید از بین بقیه‌ی جمع و با پرسیدن سؤال، «دزد» را تشخیص دهد.",
            "اگر درست بگوید شاه حکمِ خنده‌دار را برای دزد صادر می‌کند؛ اگر اشتباه کند، خودش جریمه می‌شود!"
        ),
        accentHex = 0xFFF59E0B,
    ),
    TWENTY_QUESTIONS(
        title = "بیست‌سؤالی و چیستان",
        subtitle = "معمای اصیل ایرانی",
        emoji = "🏺",
        minPlayers = 2,
        ruleLines = listOf(
            "در حالت بیست‌سؤالی، یک نفر جواب مخفی را می‌بیند و به سؤال‌ها فقط «آره / نه / نصفه‌نیمه» جواب می‌دهد.",
            "هر ۵ سؤال یک سرنخ جدید باز می‌شود؛ هرچه زودتر حدس بزنید امتیاز بیشتری می‌گیرید!",
            "در حالت چیستان، معماهای منظوم ایرانی را حدس بزنید و امتیاز را به برنده‌ی اول بدهید."
        ),
        accentHex = 0xFF06B6D4,
    ),
    UNINVITED_GUEST(
        title = "مهمون ناخونده",
        subtitle = "کی لو می‌ره؟",
        emoji = "🕵️",
        minPlayers = 3,
        ruleLines = listOf(
            "گوشی را دست‌به‌دست کنید؛ هرکس دکمه را نگه دارد تا مکان مشترک را ببیند (جز یک مهمون ناخونده!).",
            "۵ دقیقه سؤال‌های غیرمستقیم بپرسید تا ناخونده لو برود، بدون اینکه اسم مکان را لو بدهید.",
            "در پایان رأی بدهید؛ اگر ناخونده گیر بیفتد، یک شانس برای حدس زدن مکان دارد!"
        ),
        accentHex = 0xFF14B8A6,
    ),
    TAAROF_BATTLE(
        title = "نبرد تعارف",
        subtitle = "قابله‌تان نیست!",
        emoji = "🫖",
        minPlayers = 2,
        ruleLines = listOf(
            "دو نفر روبه‌روی هم می‌نشینند و روی یک سناریوی ایرانی تعارف را شروع می‌کنند.",
            "مکث بیشتر از ۴ ثانیه، تکرار جمله، یا «قبول کردن» یعنی باختِ فوری!",
            "جمع با «تعارف‌سنج» انیمیشنی داوری می‌کند و برنده امتیاز می‌گیرد."
        ),
        accentHex = 0xFFF5B041,
    ),
    MOSHAREH(
        title = "مشاعره‌ی نبردی",
        subtitle = "بیت بزن ببر!",
        emoji = "📜",
        minPlayers = 2,
        ruleLines = listOf(
            "دو تیم با ۳ جان روبه‌روی هم می‌نشینند و هر نوبت ۲۰ ثانیه برای خواندن بیت فرصت دارند.",
            "حرف آخر بیتِ قبلی را با یک لمس از شبکه‌ی حروف فارسی انتخاب کنید تا حرف شروع تیم بعد شود.",
            "با دکمه‌ی «اعتراض»، جمع رأی می‌دهد که بیت واقعی بوده یا من‌درآوردی!"
        ),
        accentHex = 0xFF38BDF8,
    ),
    ESM_FAMIL(
        title = "اسم‌وفامیلِ انفجاری",
        subtitle = "سوت کتری و استپ!",
        emoji = "💥",
        minPlayers = 2,
        ruleLines = listOf(
            "یک حرف تصادفی و ۶ دسته‌ی عجیب و غریب (نصفش دیوانه!) روی صفحه می‌آید.",
            "روی کاغذ یا در ذهن بنویسید؛ تایمر آخرش سوت کتری می‌زند یا سریع‌ترین نفر «استپ!» می‌زند.",
            "جمع امتیاز می‌دهد: ۱۰ امتیاز برای جواب یکتا و ۵ امتیاز برای جواب تکراری!"
        ),
        accentHex = 0xFFEC4899,
    ),
    PANTOMIME(
        title = "پانتومیم ضرب‌المثلی",
        subtitle = "بی‌صدا اجرا کن!",
        emoji = "🎭",
        minPlayers = 2,
        ruleLines = listOf(
            "دو تیم تشکیل بدهید؛ یک نفر فقط با اشاره و بدون حرف زدن ضرب‌المثل را اجرا می‌کند.",
            "هر نوبت ۶۰ ثانیه فرصت دارید و حداکثر ۲ بار می‌توانید کارت را رد کنید.",
            "برای هر ضرب‌المثل درست امتیاز بگیرید و قهرمان شب را معلوم کنید!"
        ),
        accentHex = 0xFFA855F7,
    ),
    NAQQALI(
        title = "نقالیِ دیوانه",
        subtitle = "حماسه‌ی امشب!",
        emoji = "🔥",
        minPlayers = 2,
        ruleLines = listOf(
            "هر نفر ۳ کلمه‌ی تصادفی و بامزه می‌گیرد و در ۲۰ ثانیه ادامه‌ی داستان را به سبک نقالی می‌گوید.",
            "جمع به هر اجرای حماسی از ۱ تا ۵ امتیاز می‌دهد و جمله ذخیره می‌شود.",
            "در پایان «حماسه‌ی امشب» کامل نمایش داده می‌شود و می‌توانید کپی کنید!"
        ),
        accentHex = 0xFFF97316,
    ),
    HAFEZ_FAL(
        title = "فال حافظ",
        subtitle = "ضمیمه‌ی شب‌نشینی",
        emoji = "🌹",
        minPlayers = 2,
        ruleLines = listOf(
            "نیت کنید و یک بیت اصیل و مطمئن از دیوان حافظ برای خودتان باز کنید.",
            "بقیه‌ی جمع هرکدام یک «تعبیر خنده‌دار و خودمونی» از بیت می‌دهند.",
            "صاحب فال بهترین تعبیر را انتخاب می‌کند و به تعبیرگر جایزه می‌رسد!"
        ),
        accentHex = 0xFFE63946,
        isAppendix = true,
    );

    val accentColor: Color get() = Color(accentHex)
}

data class HaftSangCard(
    val phrase: String,
    val category: String,
    val difficulty: Int, // 1 = ساده (+1), 2 = متوسط (+2), 3 = سخت (+3)
    val tabooWords: List<String>,
)

data class MatchRecord(
    val id: String,
    val gameTitle: String,
    val winnerLabel: String,
    val scoreSummary: String,
    val timestampMs: Long,
)

data class LocationItem(
    val name: String,
    val hints: List<String>,
)

data class TaarofScenario(
    val title: String,
    val scenario: String,
    val opener: String,
)

data class HafezCouplet(
    val firstLine: String,
    val secondLine: String,
    val themeHint: String,
)

data class PenaltyItem(
    val type: String, // "جرئت" or "حقیقت"
    val text: String,
)

data class AppSettings(
    val themeMode: AppThemeMode = AppThemeMode.GHAHVEKHANEH,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val animationsEnabled: Boolean = true,
    val textScale: Float = 1f,
)

data class GameContentPack<T>(
    val id: String,
    val title: String,
    val version: Int,
    val items: List<T>,
) {
    init {
        require(id.isNotBlank())
        require(title.isNotBlank())
        require(version > 0)
        require(items.isNotEmpty())
    }
}

/**
 * Helper to deal items randomly without repeating until the full deck is exhausted.
 */
class DeckManager<T>(initialItems: List<T>) {
    private val masterItems = initialItems.distinct().toMutableList()
    private val remaining = masterItems.shuffled().toMutableList()

    init {
        require(initialItems.isNotEmpty()) { "A deck must contain at least one item." }
    }

    fun draw(): T {
        if (remaining.isEmpty()) {
            remaining.addAll(masterItems.shuffled())
        }
        return remaining.removeAt(0)
    }

    /**
     * Draws a unique batch. If the current cycle runs out mid-batch, a new cycle
     * is shuffled without cards already selected for this same turn.
     */
    fun drawMultiple(count: Int): List<T> {
        if (count <= 0) return emptyList()
        val drawCount = minOf(count, masterItems.size)
        val result = mutableListOf<T>()
        while (result.size < drawCount) {
            if (remaining.isEmpty()) {
                // Exclude cards already drawn in this batch when crossing a deck boundary.
                remaining.addAll(masterItems.filterNot { it in result }.shuffled())
            }
            val next = remaining.removeAt(0)
            if (next !in result) result.add(next)
        }
        return result
    }

    fun addFreshCard(item: T, toFront: Boolean = true) {
        if (item in masterItems) return
        masterItems.add(item)
        if (toFront) remaining.add(0, item) else remaining.add(item)
    }

    fun allItems(): List<T> = masterItems.toList()
}
