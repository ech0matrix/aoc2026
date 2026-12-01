fun main() {
    fun part1(input: List<String>): Long {
        assert(input.all { it.toInt() < 1000L })

        val counts = LongArray(1000)
        input.map { it.toInt() }
            .forEach { num -> counts[num] = counts[num] + 1 }

        val sorted = counts.withIndex().sortedByDescending { it.value }.map { it.index }

        return sorted.take(3).map { it.toLong() }.reduce(Long::times)
    }

    fun part2(input: List<String>): Long {
        assert(input.all { it.toInt() < 1000L })

        val counts = LongArray(1000)
        input.map { it.toInt() }
            .forEach { num -> counts[num] = counts[num] + 1 }

        val sorted = counts.withIndex().filter{ it.value > 0 }.sortedBy { it.value }.map { it.index }

        return sorted.take(3).map { it.toLong() }.reduce(Long::times)
    }

    val testInput = readInput("Day01_test")
    checkEquals(186276L, part1(testInput))
    checkEquals(193050, part2(testInput))

    val input = readInput("Day01")
    println(part1(input))
    println(part2(input))
}
