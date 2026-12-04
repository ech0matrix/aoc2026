fun main() {
    fun patterns(input: String): Set<String> {
        if (!input.contains('?')) {
            return setOf(input)
        }

        val r = patterns(input.replaceFirst('?', 'r'))
        val o = patterns(input.replaceFirst('?', 'o'))
        val y = patterns(input.replaceFirst('?', 'y'))
        val g = patterns(input.replaceFirst('?', 'g'))
        val b = patterns(input.replaceFirst('?', 'b'))
        val v = patterns(input.replaceFirst('?', 'v'))
        return r + o + y + g + b + v
    }

    fun patternEquals(instructions: String, chunk: String): Boolean {
        assert(instructions.length >= chunk.length) { "Unexpected length" }
        for(i in 0..<chunk.length) {
            if (chunk[i] != '?' && chunk[i] != instructions[i]) {
                return false
            }
        }
        return true
    }

    fun instructionCount(barcode: String): Int {
        val numColors = barcode.toList().filter { it !=  '?' }.distinct().size
        if (numColors == 0 || numColors == 1) {
            return 1
        }
        if (numColors == 2) {
            val colors = barcode.toList().filter { it !=  '?' }.distinct()
            val colorPositions = barcode.withIndex().filter { it.value != '?' }
            val colorOnePositions = colorPositions.filter { it.value == colors[0] }.map { it.index % 2 == 0 }.distinct()
            val colorTwoPositions = colorPositions.filter { it.value == colors[1] }.map { it.index % 2 == 0 }.distinct()
            if (colorOnePositions.distinct().size == 1
                && colorTwoPositions.distinct().size == 1
                && colorOnePositions[0] != colorTwoPositions[0]) {
                return 2
            }
        }

        val firstColorIndex = barcode.indexOfFirst { it != '?' }
        val lastColorIndex = barcode.indexOfLast { it != '?' }
        val trimmed = barcode.substring(firstColorIndex, lastColorIndex + 1)

        var count = 3
        while(count < trimmed.length) {
            val chunks = trimmed.chunked(count)
            val patterns = if (!chunks[0].contains('?')) {
                setOf(chunks[0])
            } else {
                patterns(chunks[0])
            }
            for (pattern in patterns) {
                if (chunks.all { patternEquals(pattern, it) }) {
                    return count
                }
            }

            count += 1
        }
        return trimmed.length
    }

    fun part1(input: List<String>): Int {
        return input.sumOf { instructionCount(it) }
    }

    fun samePatterns(chars: List<Char>): Boolean {
        val numColors = chars.filter { it !=  '?' }.distinct().size
        return (numColors == 0 || numColors == 1)
    }

    fun part2(input: List<String>): Int {
        val fullInput = input.joinToString("")
        val firstColorIndex = fullInput.indexOfFirst { it != '?' }
        val lastColorIndex = fullInput.indexOfLast { it != '?' }
        val trimmed = fullInput.substring(firstColorIndex, lastColorIndex + 1)

        var count = 10
        while (count < trimmed.length) {
            val groupedByPositions = trimmed.withIndex().groupBy { it.index % count }.values.map { group -> group.map { it.value }}
            if (groupedByPositions.all { samePatterns(it) }) {
                return count
            }

            count += 1
        }
        return trimmed.length
    }

    val testInput = readInput("Day04_test")
    checkEquals(16, part1(testInput))

    val input = readInput("Day04")
    println(part1(input))

    val testInput2 = readInput("Day04_test2")
    checkEquals(16, part2(testInput2))

    println(part2(input))
}
