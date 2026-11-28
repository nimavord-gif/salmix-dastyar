package ir.yar.assistant.matcher

import ir.yar.assistant.apps.LaunchableApp
import kotlin.math.max
import kotlin.math.min

data class AppMatch(
    val app: LaunchableApp,
    val score: Double
)

object FuzzyAppMatcher {

    /**
     * Finds the best matching apps for a spoken Persian query.
     * Returns matches sorted by descending confidence [0.0 .. 1.0].
     */
    fun findMatches(query: String, apps: List<LaunchableApp>, limit: Int = 3): List<AppMatch> {
        val normalizedQuery = PersianTextNormalizer.normalize(query)
        if (normalizedQuery.isEmpty()) return emptyList()

        val compactQuery = PersianTextNormalizer.compact(normalizedQuery)

        return apps.mapNotNull { app ->
            val bestScore = app.aliases.maxOfOrNull { alias ->
                scorePair(normalizedQuery, compactQuery, alias)
            } ?: 0.0

            if (bestScore >= 0.55) AppMatch(app, bestScore) else null
        }
            .sortedByDescending { it.score }
            .take(limit)
    }

    private fun scorePair(query: String, compactQuery: String, alias: String): Double {
        val compactAlias = PersianTextNormalizer.compact(alias)
        if (compactQuery == compactAlias) return 1.0
        if (compactAlias.contains(compactQuery) && compactQuery.length >= 3) return 0.92
        if (compactQuery.contains(compactAlias) && compactAlias.length >= 3) return 0.90

        val dist = levenshtein(compactQuery, compactAlias)
        val maxLen = max(compactQuery.length, compactAlias.length).coerceAtLeast(1)
        return 1.0 - (dist.toDouble() / maxLen.toDouble())
    }

    private fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length

        var prev = IntArray(b.length + 1) { it }
        var curr = IntArray(b.length + 1)

        for (i in 1..a.length) {
            curr[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                curr[j] = min(
                    min(curr[j - 1] + 1, prev[j] + 1),
                    prev[j - 1] + cost
                )
            }
            val tmp = prev
            prev = curr
            curr = tmp
        }
        return prev[b.length]
    }
}
