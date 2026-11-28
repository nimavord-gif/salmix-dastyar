package ir.yar.assistant.matcher

/**
 * Normalizes Persian/Arabic text and strips common voice command filler words
 * so that spoken phrases like "برنامه واتساپ رو باز کن" reduce cleanly to "واتساپ".
 */
object PersianTextNormalizer {

    private val diacriticsRegex = Regex("[\u064B-\u065F\u0670\u06D6-\u06ED]")
    private val multiSpaceRegex = Regex("\\s+")

    private val fillerWords = setOf(
        "برنامه", "اپ", "اپلیکیشن", "نرم", "افزار", "نرمافزار",
        "رو", "را", "بیا", "بیار", "برام", "بزن", "برو", "تو", "توی", "توش",
        "باز", "کن", "بازکن", "میخوام", "میخواهم", "لطفا", "لطفاً", "یه", "یک"
    )

    fun normalize(raw: String): String {
        val unified = raw
            .lowercase()
            .replace('ي', 'ی')
            .replace('ى', 'ی')
            .replace('ك', 'ک')
            .replace('ة', 'ه')
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('\u200C', ' ') // ZWNJ to space
            .replace(diacriticsRegex, "")
            .replace(Regex("[^a-z0-9\\u0600-\\u06FF\\s]"), " ")
            .replace(multiSpaceRegex, " ")
            .trim()

        if (unified.isEmpty()) return ""

        val filtered = unified
            .split(" ")
            .filter { it.isNotBlank() && it !in fillerWords }
            .joinToString(" ")

        return filtered.ifBlank { unified }
    }

    /** Compact form without spaces for comparing "واتس اپ" vs "واتساپ". */
    fun compact(normalized: String): String = normalized.replace(" ", "")
}
