package com.example.androidlab.curriculum

/** A bounded teaching language, intentionally not a Kotlin compiler or eval/reflection bridge. */
object LogicSandbox {
    data class Execution(val steps: List<String>, val values: List<Int>)
    fun execute(input: String, program: String): Execution {
        require(input.length <= 2000 && program.length <= 1000) { "输入最多 2000 字，管道最多 1000 字。" }
        var values = if (input.isBlank()) emptyList() else input.split(',').also {
            require(it.size <= 100) { "最多 100 个整数。" }
        }.map { it.trim().toIntOrNull() ?: error("请输入逗号分隔的整数。") }
        val trace = mutableListOf("输入 = $values")
        val operations = program.split('|').map(String::trim)
        require(operations.size <= 12) { "最多 12 个操作。" }
        operations.forEach { operation ->
            val tokens = operation.split(Regex("\\s+"))
            values = when (tokens.first()) {
                "filter" -> {
                    require(tokens.size == 3) { "例如 filter >= 60" }
                    val n = tokens[2].toInt()
                    values.filter { when (tokens[1]) {
                        ">=" -> it >= n; ">" -> it > n; "<=" -> it <= n; "<" -> it < n
                        "==" -> it == n; "!=" -> it != n; else -> error("支持 >= > <= < == !=")
                    } }
                }
                "map" -> {
                    require(tokens.size == 3) { "例如 map * 2" }
                    val n = tokens[2].toInt()
                    values.map { when (tokens[1]) {
                        "*" -> Math.multiplyExact(it, n); "+" -> Math.addExact(it, n)
                        "-" -> Math.subtractExact(it, n); else -> error("map 支持 * + -")
                    } }
                }
                "distinct" -> { require(tokens.size == 1); values.distinct() }
                "sorted" -> { require(tokens.size == 1); values.sorted() }
                "reversed" -> { require(tokens.size == 1); values.reversed() }
                "take" -> { require(tokens.size == 2); values.take(tokens[1].toInt().also { require(it in 0..100) }) }
                "sum" -> { require(tokens.size == 1); listOf(values.fold(0, Math::addExact)) }
                else -> error("支持 filter、map、distinct、sorted、reversed、take、sum。")
            }
            trace += "$operation → $values"
        }
        return Execution(trace, values)
    }
    fun verify(program: String, spec: String): List<Pair<String, Boolean>> {
        val cases = listOf("59,60,90", "", "60,60,-1", "100,0,61")
        return cases.map { input -> input.ifEmpty { "空集合" } to runCatching {
            val expected = when (spec) {
                "passed" -> input.split(',').mapNotNull { it.toIntOrNull() }.filter { it >= 60 }.map { it * 2 }
                "unique" -> input.split(',').mapNotNull { it.toIntOrNull() }.distinct().sorted()
                else -> error("未知规格：$spec")
            }
            execute(input, program).values == expected
        }.getOrDefault(false) }
    }
}
