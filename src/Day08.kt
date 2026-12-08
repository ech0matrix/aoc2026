fun main() {
    fun part1(input: List<String>): String {
        val seed = input[0].split(' ').last()
        val startIndex = input[1].split(' ').last().toInt() - 1
        val length = input[2].split(' ').last().toInt()
        val lengthNeeded = startIndex + length

        var word = seed
        var step = 1
        while(word.length < lengthNeeded) {
            val substr = word.substring(step - 1, step - 1 + step)
            word += substr.reversed()
            step += 1
        }

        return word.substring(startIndex, startIndex + length)
    }

    fun findChar(index: Long, seed: String, substrings: Map<InclusiveRange<Long>, InclusiveRange<Long>>): Char {
        if (index < seed.length.toLong()) {
            return seed[index.toInt()]
        }

        val substr = substrings.entries.firstOrNull{ it.key.contains(index) }
        if (substr == null) {
            throw NullPointerException("Expected index $index to be in mapped substrings!")
        }
        val offset = index - substr.key.x
        val newIndex = substr.value.y - offset
        return findChar(newIndex, seed, substrings)
    }

    fun part2(input: List<String>): String {
        val seed = input[0].split(' ').last()
        val startIndex = input[1].split(' ').last().toLong() - 1L + 100000000000000L
        val length = input[2].split(' ').last().toInt()
        val lengthNeeded = startIndex + length

        val substrings = mutableMapOf<InclusiveRange<Long>, InclusiveRange<Long>>()

        var totalLength = seed.length.toLong()
        var step = 1L
        while(totalLength < lengthNeeded) {
            val nextIndex = totalLength
            val nextLastIndex = totalLength + step - 1
            val newRange = InclusiveRange(nextIndex, nextLastIndex)

            val currentIndex = step - 1
            val currentLastIndex = currentIndex + currentIndex
            val mappedFrom = InclusiveRange(currentIndex, currentLastIndex)

            checkEquals(newRange.y - newRange.x, mappedFrom.y - mappedFrom.x)
            substrings[newRange] = mappedFrom

            totalLength += step
            step += 1L
        }

        var password = ""
        for(i in startIndex..<lengthNeeded) {
            password += findChar(i, seed, substrings)
        }

        return password
    }

    val testInput = readInput("Day08_test")
    checkEquals("dceacbed", part1(testInput))
    checkEquals("edebcaac", part2(testInput))

    val input = readInput("Day08")
    println(part1(input))
    println(part2(input))
}
