import Coordinates.Companion.NORTH
import Coordinates.Companion.SOUTH
import Coordinates.Companion.WEST
import Coordinates.Companion.EAST
import java.util.PriorityQueue

fun main() {
    fun solvePath(input: List<String>): Long {
        var start: Coordinates? = null
        var end: Coordinates? = null
        val path = mutableSetOf<Coordinates>()
        input.forEachIndexed { row, line ->
            line.forEachIndexed { col, c ->
                if (c != '#') {
                    path.add(Coordinates(row,col))
                    if (c == '@') {
                        start = Coordinates(row, col)
                    } else if (c == 'S') {
                        end = Coordinates(row, col)
                    }
                }
            }
        }
        if (start == null || end == null) {
            throw IllegalArgumentException()
        }

        val q = PriorityQueue<Pair<Coordinates, Set<Coordinates>>>(compareBy { it.second.size })
        q.offer(Pair(start, setOf()))
        while(q.isNotEmpty()) {
            val (current, visited) = q.poll()
            if (current == end) {
                return visited.size.toLong()
            }

            val options = listOf(
                current.add(NORTH),
                current.add(SOUTH),
                current.add(WEST),
                current.add(EAST)
            ).filter { path.contains(it) && !visited.contains(it) }
            for(option in options) {
                q.offer(Pair(option, visited + current))
            }
        }

        throw IllegalStateException()
    }

    fun solveRegion(input: List<String>): Long {
        val robots = input[1].indices.filter { input[1][it] == '@' }
        val shelters = input[input.size-2].indices.filter { input[input.size-2][it] == 'S' }
        val ranges = robots.zip(shelters).map { InclusiveRange(it.first-1, it.second+1) }

        return ranges.sumOf { range ->
            val zone = mutableListOf<String>()
            for(line in input) {
                var row = ""
                for(col in range.x..range.y) {
                    row += line[col]
                }
                zone.add(row)
            }
            solvePath(zone)
        }
    }

    fun part1(input: List<String>): Long {
        var regionInstructions = 1L
        var region = mutableListOf<String>()
        for(line in input) {
            if (line.isBlank()) {
                regionInstructions *= solveRegion(region)
                region = mutableListOf()
            } else {
                region.add(line)
            }
        }
        regionInstructions *= solveRegion(region)

        return regionInstructions
    }

    data class Robot(
        val current: Coordinates,
        val end: Coordinates
    ) {
        val distanceToEnd = current.manhattanDistance(end)
    }

    fun solveRegion2(input: List<String>): Long {
        println("   Solve Region 2 (steps in part 1 was ${solveRegion(input)})")
        val starts = mutableListOf<Coordinates>()
        val ends = mutableListOf<Coordinates>()
        val path = mutableSetOf<Coordinates>()
        input.forEachIndexed { row, line ->
            line.forEachIndexed { col, c ->
                if (c != '#') {
                    path.add(Coordinates(row,col))
                    if (c == '@') {
                        starts.add(Coordinates(row, col))
                    } else if (c == 'S') {
                        ends.add(Coordinates(row, col))
                    }
                }
            }
        }
        if (starts.isEmpty() || ends.isEmpty() || starts.size != ends.size) {
            throw IllegalArgumentException()
        }
        val robots = starts.zip(ends).map{ (start, end) ->
            Robot(start, end)
        }

        val q = PriorityQueue<Pair<List<Robot>, Long>>(compareBy { it.second + it.first.maxOf(Robot::distanceToEnd) })
        val visited = mutableMapOf<List<Robot>,Long>()
        visited[robots] = 0L
        q.offer(Pair(robots, 0L))
        while(q.isNotEmpty()) {
            val (robots, steps) = q.poll()
            if (robots.sumOf(Robot::distanceToEnd) == 0) {
                println("       solved in $steps")
                return steps
            }

            for (dir in listOf(NORTH, SOUTH, WEST, EAST)) {
                val moved = robots.map { robot ->
                    val next = robot.current.add(dir)
                    if (path.contains(next)) {
                        Robot(next, robot.end)
                    } else {
                        robot
                    }
                }
                val nextSteps = steps + 1L
                if (!visited.contains(moved) || visited[moved]!! > nextSteps) {
                    visited[moved] = nextSteps
                    q.offer(Pair(moved, nextSteps))
                }
            }
        }

        throw IllegalStateException()
    }

    fun part2(input: List<String>): Long {
        var regionInstructions = 1L
        var region = mutableListOf<String>()
        val regions = mutableListOf<List<String>>()
        for(line in input) {
            if (line.isBlank()) {
                regions.add(region.toList())
                region = mutableListOf()
            } else {
                region.add(line)
            }
        }
        regions.add(region.toList())

        for(region in regions) {
            regionInstructions *= solveRegion2(region)
        }

        return regionInstructions
    }

    val testInput = readInput("Day10_test")
    checkEquals(48384L, part1(testInput))

    val input = readInput("Day10")
    println(part1(input))

    println("Part 2 example")
    checkEquals(21L * 16L * 34L, timeIt{part2(testInput)})
    println("Part 2 real")
    println(timeIt{part2(input)})
}
