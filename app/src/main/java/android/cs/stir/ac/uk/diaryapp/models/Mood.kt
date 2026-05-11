package android.cs.stir.ac.uk.diaryapp.models

/**
 * Mood attached to a diary entry. Stored as the enum NAME in the DB.
 * Order intentionally goes negative → neutral → positive for UI sort.
 */
enum class Mood(val emoji: String, val label: String) {
    SAD("😢", "Sad"),
    ANXIOUS("😰", "Anxious"),
    NEUTRAL("😐", "Neutral"),
    CALM("😌", "Calm"),
    HAPPY("😊", "Happy"),
    EXCITED("🤩", "Excited");

    companion object {
        fun fromNameOrNull(name: String?): Mood? = name?.let { runCatching { valueOf(it) }.getOrNull() }
    }
}
