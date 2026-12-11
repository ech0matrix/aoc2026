import kotlin.math.abs

fun main() {
    fun part1(input: List<String>): Long {
        var acc = 2026L

        for (line in input) {
            // acc = acc + 48 if acc < 460
            // acc = 1538 - acc
            val parts = line.split(' ')
            if (parts.size > 5) {
                val compare = parts[8].toLong()
                if (parts[7] == "<") {
                    if (!(acc < compare)) {
                        continue
                    }
                } else if (parts[7] == ">") {
                    if (!(acc > compare)) {
                        continue
                    }
                } else {
                    throw IllegalArgumentException("Unexpected comparison: ${parts[7]}")
                }
            }
            if (parts[3] == "+") {
                acc = acc + parts[4].toLong()
            } else if (parts[3] == "-") {
                acc = parts[2].toLong() - acc
            } else {
                throw IllegalArgumentException("Unexpected operator: ${parts[3]}")
            }
        }

        return acc
    }

    fun findBounds(input: List<String>): InclusiveRange<Long> {
        var limit = 2026L
        for (line in input) {
            val parts = line.split(' ')
            if (parts[3] == "+") {
                limit += abs(parts[4].toLong())
            } else if (parts[3] == "-") {
                limit += abs(parts[2].toLong())
            } else {
                throw IllegalArgumentException("Unexpected operator: ${parts[3]}")
            }
        }
        return InclusiveRange(-limit, limit)
    }

    data class Range(
        val bounds: InclusiveRange<Long>,
        val representationCount: Long
    )

    fun insert(ranges: MutableMap<Range, Boolean>, range: Range, isActive: Boolean) {
        val k = ranges.keys.firstOrNull { it.bounds == range.bounds }
        if (k == null) {
            ranges[range] = isActive
        } else {
            ranges.remove(k)
            ranges[Range(k.bounds, k.representationCount + range.representationCount)] = isActive
        }
    }

    fun part2(input: List<String>): Long {
        val bounds = findBounds(input)
        var ranges = mutableMapOf<Range, Boolean>()
        ranges[Range(bounds,1)] = true

        for (line in input) {
            val parts = line.split(' ')
            if (parts.size > 5) {
                val compare = parts[8].toLong()
                if (parts[7] == "<") {
                    for(range in ranges.keys.toList()) {
                        if (range.bounds.y < compare) {
                            // Fully met condition
                            ranges[range] = true
                        } else if (range.bounds.x >= compare) {
                            // Fully unmet condition
                            ranges[range] = false
                        } else {
                            // Partially met. Split.
                            ranges.remove(range)

                            val met = InclusiveRange(range.bounds.x, compare-1)
                            val unmet = InclusiveRange(compare, range.bounds.y)
                            insert(ranges, Range(met, range.representationCount), true)
                            insert(ranges, Range(unmet, range.representationCount), false)
                        }
                    }
                } else if (parts[7] == ">") {
                    for(range in ranges.keys.toList()) {
                        if (range.bounds.x > compare) {
                            // Fully met condition
                            ranges[range] = true
                        } else if (range.bounds.y <= compare) {
                            // Fully unmet condition
                            ranges[range] = false
                        } else {
                            // Partially met. Split.
                            ranges.remove(range)

                            val unmet = InclusiveRange(range.bounds.x, compare)
                            val met = InclusiveRange(compare+1, range.bounds.y)
                            insert(ranges, Range(met, range.representationCount), true)
                            insert(ranges, Range(unmet, range.representationCount), false)
                        }
                    }
                } else {
                    throw IllegalArgumentException("Unexpected comparison: ${parts[7]}")
                }
            }
            if (parts[3] == "+") {
                ranges = ranges.mapKeys { (range, isActive) ->
                    if (isActive) {
                        Range(
                            InclusiveRange(
                                range.bounds.x + parts[4].toLong(),
                                range.bounds.y + parts[4].toLong()
                            ),
                            range.representationCount
                        )
                    } else {
                        range
                    }
                }.toMutableMap()
            } else if (parts[3] == "-") {
                ranges = ranges.mapKeys { (range, isActive) ->
                    if (isActive) {
                        val ends = listOf(
                            parts[2].toLong() - range.bounds.x,
                            parts[2].toLong() - range.bounds.y,
                        )
                        Range(
                            InclusiveRange(ends.min(), ends.max()),
                            range.representationCount
                        )
                    } else {
                        range
                    }
                }.toMutableMap()
            } else {
                throw IllegalArgumentException("Unexpected operator: ${parts[3]}")
            }

            // Look for ranges to combine
            var runCheck = true
            while(runCheck) {
                runCheck = false

                val keys = ranges.keys.toList()
                for(a in 0..<keys.size) {
                    for (b in (a+1)..<keys.size) {
                        val rangeA = keys[a]
                        val rangeB = keys[b]
                        if (rangeA.bounds.isAdjacent(rangeB.bounds, Long::plus) && rangeA.representationCount == rangeB.representationCount) {
                            runCheck = true
                            ranges.remove(rangeA)
                            ranges.remove(rangeB)
                            insert(ranges, Range(rangeA.bounds.merge(rangeB.bounds, Long::plus), rangeA.representationCount), true)
                            break
                        }
                        if (rangeA.bounds == rangeB.bounds) {
                            runCheck = true
                            ranges.remove(rangeA)
                            ranges.remove(rangeB)
                            insert(ranges, Range(rangeA.bounds, rangeA.representationCount + rangeB.representationCount), true)
                            break
                        }
                        if (rangeA.bounds.overlaps(rangeB.bounds)) {
                            runCheck = true
                            ranges.remove(rangeA)
                            ranges.remove(rangeB)

                            val intersect = rangeA.bounds.intersect(rangeB.bounds)
                            insert(ranges, Range(intersect, rangeA.representationCount + rangeB.representationCount), true)

                            val leftoversA = rangeA.bounds.remove(intersect, Long::plus)
                            for(leftover in leftoversA) {
                                insert(ranges, Range(leftover, rangeA.representationCount), true)
                            }
                            val leftoversB = rangeB.bounds.remove(intersect, Long::plus)
                            for(leftover in leftoversB) {
                                insert(ranges, Range(leftover, rangeB.representationCount), true)
                            }

                            break
                        }
                    }
                    if (runCheck) {
                        break
                    }
                }
            }

            // Reactivate all ranges for next instruction
            ranges.replaceAll{ _, _ -> true }
        }

        return ranges.keys.filter { it.bounds.contains(2026L) }.sumOf { it.representationCount }
    }

    val testInput = readInput("Day11_test")
    checkEquals(3545L, part1(testInput))

    val input = readInput("Day11")
    println(part1(input))


    checkEquals(40L, part2(testInput))
    println(part2(input))
}
