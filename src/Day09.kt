import Coordinates.Companion.NORTH
import Coordinates.Companion.SOUTH
import Coordinates.Companion.EAST
import Coordinates.Companion.WEST

fun main() {
    fun possibilities(trace: Coordinates, traces: Map<Coordinates, Char>): List<Char> {
        val above = traces[trace.add(NORTH)]!!
        val below = traces[trace.add(SOUTH)]!!
        val left = traces[trace.add(WEST)]!!
        val right = traces[trace.add(EAST)]!!

        val isAboveObstructed = above == '#' || above == '-' || above == 'L' || above == 'J'
        val isBelowObstructed = below == '#' || below == '-' || below == 'F' || below == '7'
        val isLeftObstructed = left == '#' || left == '|' || left == '7' || left == 'J'
        val isRightObstructed = right == '#' || right == '|' || right == 'F' || right == 'L'
        val obstructedCount = listOf(isAboveObstructed,isBelowObstructed,isLeftObstructed,isRightObstructed).count { it }
        if (obstructedCount > 2) {
            return listOf()
        }

        if (isAboveObstructed && isLeftObstructed) {
            return listOf('F')
        } else if (isAboveObstructed && isRightObstructed) {
            return listOf('7')
        } else if (isBelowObstructed && isRightObstructed) {
            return listOf('J')
        } else if (isBelowObstructed && isLeftObstructed) {
            return listOf('L')
        } else if (isAboveObstructed && isBelowObstructed) {
            return listOf('-')
        } else if (isLeftObstructed && isRightObstructed) {
            return listOf('|')
        } else {
            val isAboveConnected = above == '|' || above == 'F' || above == '7'
            val isBelowConnected = below == '|' || below == 'J' || below == 'L'
            val isLeftConnected = left == '-' || left == 'F' || left == 'L'
            val isRightConnected = right == '-' || right == 'J' || right == '7'
            val connectedCount = listOf(isAboveConnected,isBelowConnected,isLeftConnected,isRightConnected).count { it }
            if (connectedCount > 2) {
                return listOf()
            }

            if (isAboveConnected && isBelowConnected) {
                return listOf('|')
            } else if (isLeftConnected && isRightConnected) {
                return listOf('-')
            } else if (isAboveConnected && isLeftConnected) {
                return listOf('J')
            } else if (isAboveConnected && isRightConnected) {
                return listOf('L')
            } else if (isBelowConnected && isLeftConnected) {
                return listOf('7')
            } else if (isBelowConnected && isRightConnected) {
                return listOf('F')
            } else {
                if (isAboveObstructed) {
                    return if (isLeftConnected) {
                        listOf('-', '7')
                    } else if (isRightConnected) {
                        listOf('-', 'F')
                    } else if (isBelowConnected) {
                        listOf('7', 'F')
                    } else {
                        listOf('-', 'F', '7')
                    }
                } else if (isBelowObstructed) {
                    return if (isLeftConnected) {
                        listOf('-', 'J')
                    } else if (isRightConnected) {
                        listOf('-', 'L')
                    } else if (isAboveConnected) {
                        listOf('J', 'L')
                    } else {
                        listOf('-', 'J', 'L')
                    }
                } else if (isLeftObstructed) {
                    return if (isAboveConnected) {
                        listOf('|', 'L')
                    } else if (isBelowConnected) {
                        listOf('|', 'F')
                    } else if (isRightConnected) {
                        listOf('F', 'L')
                    } else {
                        listOf('|', 'L', 'F')
                    }
                } else if (isRightObstructed) {
                    return if (isAboveConnected) {
                        listOf('|', 'J')
                    } else if (isBelowConnected) {
                        listOf('|', '7')
                    } else if (isLeftConnected) {
                        listOf('J', '7')
                    } else {
                        listOf('|', 'J', '7')
                    }
                } else if (isAboveConnected) {
                    return listOf('|', 'J', 'L')
                } else if (isBelowConnected) {
                    return listOf('|', 'F', '7')
                } else if (isLeftConnected) {
                    return listOf('-', '7', 'J')
                } else if (isRightConnected) {
                    return listOf('-', 'F', 'L')
                } else {
                    return listOf('|', '-', 'F', '7', 'L', 'J')
                }
            }
        }
    }


    fun parse(input: List<String>): Pair<MutableMap<Coordinates, Char>, Coordinates> {
        // Parse
        val traces = input.flatMapIndexed { row, line ->
            line.mapIndexed { col, c ->
                Pair(Coordinates(row, col), c)
            }
        }.toMap().toMutableMap()

        // Add obstruction border
        val maxRow = traces.keys.maxOf { it.row }
        val maxCol = traces.keys.maxOf { it.col }
        for(col in 0..maxCol) {
            traces[Coordinates(-1, col)] = '#'
            traces[Coordinates(maxRow+1, col)] = '#'
        }
        for(row in 0..maxRow) {
            traces[Coordinates(row, -1)] = '#'
            traces[Coordinates(row, maxCol + 1)] = '#'
        }

        // Iterate
        var isChanged = true
        while(isChanged) {
            isChanged = false

            val damaged = traces.filterValues{ it == '.' }.keys
            for(trace in damaged) {
                val options = possibilities(trace, traces)
                if (options.size == 1) {
                    traces[trace] = options.first()
                    isChanged = true
                }
            }
        }

        return Pair(traces, Coordinates(maxRow, maxCol))
    }

    fun printTime(traces: Map<Coordinates, Char>, max: Coordinates): Long {
        var printTime = 0L
        for(row in 0..max.row) {
            for(col in 0..max.col) {
                val trace = traces[Coordinates(row,col)]!!
                if (trace != '.' && trace != '#') {
                    val positionFactor = 1L + row + (col*1000L)
                    val baseTime = when(trace) {
                        '|' -> 2L
                        '-' -> 3L
                        'F' -> 5L
                        '7' -> 7L
                        'L' -> 11L
                        'J' -> 13L
                        else -> throw IllegalStateException()
                    }
                    printTime += baseTime * positionFactor
                }
            }
        }

        return printTime
    }

    fun part1(input: List<String>): Long {
        val (traces, max) = parse(input)

        return printTime(traces, max)
    }

    fun doesConnect(trace: Pair<Coordinates, Char>, traces: Map<Coordinates, Char>): Boolean {
        val above = traces[trace.first.add(NORTH)]!!
        val below = traces[trace.first.add(SOUTH)]!!
        val left = traces[trace.first.add(WEST)]!!
        val right = traces[trace.first.add(EAST)]!!

        return when (trace.second) {
            '|' -> above != '.' && below != '.'
            '-' -> left != '.' && right != '.'
            'F' -> below != '.' && right != '.'
            '7' -> below != '.' && left != '.'
            'L' -> above != '.' && right != '.'
            'J' -> above != '.' && left != '.'
            else -> throw IllegalStateException()
        }
    }

    // Returns null if a loop is created
    fun walk(current: Coordinates, last: Coordinates, start: Coordinates, traces: MutableMap<Coordinates, Char>): Pair<Coordinates, Coordinates>? {
        var curPos = current
        var lastPos = last
        while (curPos != start && traces[curPos]!! != '.') {
            val abovePos = curPos.add(NORTH)
            val belowPos = curPos.add(SOUTH)
            val leftPos = curPos.add(WEST)
            val rightPos = curPos.add(EAST)

            val next = if (traces[curPos]!! == '|') {
                listOf(abovePos, belowPos).first { it != lastPos }
            } else if (traces[curPos]!! == '-') {
                listOf(leftPos, rightPos).first { it != lastPos }
            } else if (traces[curPos]!! == 'F') {
                listOf(rightPos, belowPos).first { it != lastPos }
            } else if (traces[curPos]!! == '7') {
                listOf(belowPos, leftPos).first { it != lastPos }
            } else if (traces[curPos]!! == 'L') {
                listOf(abovePos, rightPos).first { it != lastPos }
            } else if (traces[curPos]!! == 'J') {
                listOf(abovePos, leftPos).first { it != lastPos }
            } else {
                throw IllegalStateException()
            }

            lastPos = curPos
            curPos = next
        }

        if (curPos == start) {
            return null
        }

        return Pair(curPos, lastPos)
    }

    fun solve(current: Coordinates, last: Coordinates, stepsNeeded: Int, traces: MutableMap<Coordinates, Char>): Boolean {
        if (stepsNeeded == 0) {
            return true
        }

        val state = walk(current, last, last, traces) ?: return false
        val (next, prev) = state
        val options = possibilities(next, traces)
        if (stepsNeeded == 1 && options.size == 1) {
            traces[next] = options.first()
            return true
        }

        for (option in options) {
            traces[next] = option
            val isSolved = solve(next, prev, stepsNeeded - 1, traces)
            if (isSolved) {
                return true
            }

            // Not solved. Unwind.
            traces[next] = '.'
        }

        return false
    }

    fun furtherIterate(traces: MutableMap<Coordinates, Char>) {
        var isChanged = true
        while(isChanged) {
            isChanged = false

            val damaged = traces.filterValues{ it == '.' }.keys
            for(trace in damaged) {
                val abovePos = trace.add(NORTH)
                val belowPos = trace.add(SOUTH)
                val leftPos = trace.add(WEST)
                val rightPos = trace.add(EAST)
                val options = possibilities(trace, traces).filter { option ->
                    traces[trace] = option // Temporarily to check next steps if they get locked into a loop

                    val positionsToCheck = when(option) {
                        '|' -> listOf(abovePos, belowPos)
                        '-' -> listOf(leftPos, rightPos)
                        'J' -> listOf(leftPos, abovePos)
                        'F' -> listOf(rightPos, belowPos)
                        '7' -> listOf(leftPos, belowPos)
                        'L' -> listOf(abovePos, rightPos)
                        else -> throw IllegalStateException()
                    }.filter { neighbor -> traces[neighbor]!! == '.' }

                    positionsToCheck.forEach { next ->
                        val nextOptions = possibilities(next, traces)
                        if (nextOptions.isEmpty()) {
                            traces[trace] = '.' // Unwind the temporary check
                            return@filter false
                        }
                        if (nextOptions.size == 1) {
                            // Try it, and test if walk returns a loop
                            traces[next] = nextOptions.first()
                            val isLoop = walk(next, trace, trace, traces) == null
                            traces[next] = '.' // Unwind

                            if(isLoop) {
                                traces[trace] = '.' // Unwind the temporary check
                                return@filter false
                            }
                        }
                    }

                    traces[trace] = '.' // Unwind the temporary check
                    return@filter true
                }
                if (options.size == 1) {
                    traces[trace] = options.first()
                    isChanged = true
                }
            }
        }
    }

    fun printTraces(traces: MutableMap<Coordinates, Char>, max: Coordinates) {
        for(row in 0..max.row) {
            for(col in 0..max.col) {
                print(traces[Coordinates(row,col)]!!)
            }
            println()
        }
    }

    fun part2(input: List<String>): Long {
        val (traces, max) = parse(input)
        println("StepsNeeded: ${traces.values.count { it == '.' }}")
        //printTraces(traces, max)
        furtherIterate(traces)
        val stepsNeeded = traces.values.count { it == '.' }
        println("NewStepsNeeded: $stepsNeeded")
        //printTraces(traces, max)

        // Taking advantage of a property of both the sample and real input when printed.
        val proposedStart = Coordinates(0,0)
        val proposedLastDirection = Coordinates(1,0)
        if (traces[proposedStart]!! != 'F' || (traces[proposedLastDirection]!! != 'L' && traces[proposedLastDirection]!! != '|')) {
            throw IllegalArgumentException()
        }

        val isSolved = solve(proposedStart, proposedLastDirection, stepsNeeded, traces)
        if (!isSolved) {
            printTraces(traces,max)
            checkEquals(true, isSolved)
        }

        return printTime(traces, max)
    }

    val testInput = readInput("Day09_test")
    checkEquals(290521L, part1(testInput))
    val testInput2 = readInput("Day09_test2")
    checkEquals(1853455L, part1(testInput2))

    val input = readInput("Day09")
    println(part1(input))

    checkEquals(662985L, timeIt{part2(testInput)})
    checkEquals(2663193L, timeIt{part2(testInput2)})
    println(timeIt{part2(input)})
}
