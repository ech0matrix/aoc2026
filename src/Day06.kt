import java.util.PriorityQueue

fun main() {
    fun findPath(start: Int, end: Int, graph: Map<Int, Set<Int>>): List<Int> {
        val visited = mutableSetOf<Int>()
        val paths = PriorityQueue<List<Int>>(compareBy { it.size })
        paths.add(listOf(start))
        visited.add(start)

        while(paths.isNotEmpty()) {
            val current = paths.poll()
            if (current.last() == end) {
                return current
            }

            val connections = graph[current.last()]!!.filter { !visited.contains(it) }
            visited.addAll(connections)
            paths.addAll(connections.map { current + it })
        }
        throw IllegalStateException()
    }

    fun parse(input: List<String>): Map<Int, Set<Int>> {
        val lights: MutableMap<Int, MutableSet<Int>> = mutableMapOf()
        for (line in input) {
            val parts = line.split('-')
            val id = parts[0].toInt()
            val connections = parts[1].split(',').map { it.toInt() }
            if (!lights.contains(id)) {
                lights[id] = mutableSetOf()
            }
            lights[id]!!.addAll(connections)
            for(connection in connections) {
                if (!lights.contains(connection)) {
                    lights[connection] = mutableSetOf()
                }
                lights[connection]!!.add(id)
            }
        }
        return lights
    }

    data class Corners(val primaryCorner: Int, val sameEdgeCorner1: Int, val sameEdgeCorner2: Int, val oppositeCorner: Int)

    fun findCorners(lights: Map<Int, Set<Int>>): Corners {
        // Find corners
        val corners = lights.filterValues { it.size == 2 }.keys.toList()
        //println(corners)
        val primaryCorner = corners.first()
        val distanceToOtherCorners = corners.drop(1).associateWith { otherCorner ->
            findPath(primaryCorner, otherCorner, lights).size
        }
        val shortLength = distanceToOtherCorners.minOf { it.value }
        val sameEdgeCorners = distanceToOtherCorners.filterValues { it == shortLength }.keys.toList()
        val longLength = distanceToOtherCorners.maxOf { it.value }
        val oppositeCorner = distanceToOtherCorners.filterValues { it == longLength }.keys.first()
        //println("Length to corners $sameEdgeCorners is $shortLength")
        //println("Opposite corner $oppositeCorner is $longLength away")
        return Corners(primaryCorner, sameEdgeCorners[0], sameEdgeCorners[1], oppositeCorner)
    }

    fun part1(input: List<String>): Int {
        val lights = parse(input)
        val (primaryCorner, sameEdgeCorner1, sameEdgeCorner2, oppositeCorner) = findCorners(lights)

        // Find parallel paths
        val path1 = findPath(primaryCorner, sameEdgeCorner1, lights)
        val path2 = findPath(oppositeCorner, sameEdgeCorner2, lights)

        // Midpoint of each parallel path
        val mid1 = path1[path1.size/2]
        val mid2 = path2[path2.size/2]

        // Path across the middle of the grid
        val bisectPath = findPath(mid1, mid2, lights)

        return bisectPath[bisectPath.size/2]
    }

    fun buildGrid(lights: Map<Int, Set<Int>>, corners: Corners): Map<Int, Coordinates> {
        val (primaryCorner, sameEdgeCorner1, sameEdgeCorner2, oppositeCorner) = corners

        // Find parallel paths
        val path1 = findPath(primaryCorner, sameEdgeCorner1, lights)
        val path2 = findPath(sameEdgeCorner2, oppositeCorner, lights)

        // Assign coordinates to every light (starting with 0,0 at primaryCorner)
        val grid = mutableMapOf<Int, Coordinates>()
        for(col in 0..<path1.size) {
            val slice = findPath(path1[col], path2[col], lights)
            for(row in 0..<slice.size) {
                grid[slice[row]] = Coordinates(row, col)
            }
        }

        return grid.toMap()
    }

    fun translate(grid: Map<Int, Coordinates>, move: Coordinates): Map<Int, Coordinates> {
        return grid.mapValues { it.value.add(move) }
    }

    fun rotate(grid: Map<Int, Coordinates>): Map<Int, Coordinates> {
        return grid.mapValues { Coordinates(it.value.col, -it.value.row) }
    }

    fun reflect(grid: Map<Int, Coordinates>): Map<Int, Coordinates> {
        return grid.mapValues { Coordinates(-it.value.row, it.value.col) }
    }

    fun part2(input: List<String>, constraints: List<Pair<Int, Coordinates>>, returnLight: Int): Coordinates {
        val lights = parse(input)
        var grid = buildGrid(lights, findCorners(lights))

        repeat(2) {
            repeat(4) {
                val c = constraints[0]
                val m = c.second.subtract(grid[c.first]!!)
                grid = translate(grid, m)
                if (constraints.all { grid[it.first]!! == it.second }) {
                    return grid[returnLight]!!
                }

                grid = rotate(grid)
            }
            grid = reflect(grid)
        }

        throw IllegalStateException()
    }

    val testInput = readInput("Day06_test")
    checkEquals(6, part1(testInput))

    val input = readInput("Day06")
    println(part1(input))

    // If you were to instead place the light with ID 1 at 11,20,
    //                        place the light with ID 2 at 10,22,
    //                    and place the light with ID 3 at 12,20,
    // then the light with ID 7 would end up at coordinates 12,22.
    val testConstraints = listOf(
        Pair(1, Coordinates(11, 20)),
        Pair(2, Coordinates(10, 22)),
        Pair(3, Coordinates(12, 20))
    )
    checkEquals(Coordinates(12,22), part2(testInput, testConstraints, 7))

    // The light with ID 1 goes at coordinates 47,30.
    // The light with ID 2 goes at coordinates 29,59.
    // The light with ID 3 goes at coordinates 56,35.
    // what are the coordinates of the light with ID 2026?
    val constraints = listOf(
        Pair(1, Coordinates(47, 30)),
        Pair(2, Coordinates(29, 59)),
        Pair(3, Coordinates(56, 35))
    )
    val answer = part2(input, constraints, 2026)

    // Technically I flipped row,col in this program, and they represent x,y.
    // Still works as long as the grid's relative position is consistent.
    println("${answer.row},${answer.col}")
}
