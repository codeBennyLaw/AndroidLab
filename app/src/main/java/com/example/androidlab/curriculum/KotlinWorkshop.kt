package com.example.androidlab.curriculum

/** Small executable contracts also used as the language lessons' complete source context. */
object KotlinWorkshop {
    fun passedScores(input: String, limit: Int = 60): List<Int> {
        // 1. Input syntax and business filtering are different responsibilities.
        val tokens = input.split(',')
        val parsed = tokens.mapNotNull { token ->
            token.trim().toIntOrNull()
        }
        // 2. Preserve elements meeting the boundary, including equality.
        val passed = parsed.filter { score -> score >= limit }
        // 3. Transform only the surviving elements.
        val doubled = passed.map { score -> Math.multiplyExact(score, 2) }
        // parsed and passed are still separate values; neither was modified.
        return doubled
    }

    fun normalizedName(raw: String?): String {
        // null means absent; an empty String is still a present object.
        val trimmed = raw?.trim()
        // takeIf lets the business rule turn an invalid object into absence.
        val valid = trimmed?.takeIf { it.isNotEmpty() }
        // Elvis selects its right operand only when the left operand is null.
        val display = valid ?: "同学"
        check(display.isNotBlank())
        return display
    }

    fun uniqueSorted(input: List<Int>): List<Int> {
        val snapshot = input.toList()
        val unique = snapshot.distinct()
        val ordered = unique.sorted()
        // Collection operations return new values and preserve input identity.
        check(input == snapshot)
        return ordered
    }

    sealed interface LoadState {
        data object Loading : LoadState
        data class Content(val values: List<Int>) : LoadState
        data class Failure(val reason: String) : LoadState
    }

    fun describe(state: LoadState): String = when (state) {
        LoadState.Loading -> "正在加载"
        is LoadState.Content -> "${state.values.size} 项"
        is LoadState.Failure -> "失败：${state.reason}"
    }

    fun <T> firstMatch(input: List<T>, predicate: (T) -> Boolean): T? {
        // The type parameter preserves the element type at the call site.
        for (element in input) {
            // The predicate decides membership; it does not mutate the source.
            if (predicate(element)) return element
        }
        // A missing match is part of the contract, not an exceptional crash.
        return null
    }
}
