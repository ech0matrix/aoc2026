import Coordinates.Companion.NORTH
import Coordinates.Companion.SOUTH
import Coordinates.Companion.EAST
import Coordinates.Companion.WEST
import java.util.PriorityQueue

enum class Edge {
    TOP, BOTTOM, LEFT, RIGHT;

    fun opposite(): Edge {
        return when(this) {
            TOP -> BOTTOM
            BOTTOM -> TOP
            LEFT -> RIGHT
            RIGHT -> LEFT
        }
    }
}

// Should only be two edges, but in any order
typealias EdgeConnection = Set<Edge>

typealias TraversalCost = Long

fun main() {
    class Room(
        input: List<String>
    ) {
        val name: Char = input[0][6]
        val recursive: Map<Coordinates, Char>
        val mundane: Set<Coordinates>
        val size: Coordinates

        init {
            val recursiveBuilder = mutableMapOf<Coordinates, Char>()
            val mundaneBuilder = mutableSetOf<Coordinates>()

            val splitIndex = input.drop(2).indexOf("") + 2
            for((row, line) in input.subList(2, splitIndex).withIndex()) {
                for(col in 0..<line.length) {
                    recursiveBuilder[Coordinates(row,col)] = line[col]
                }
            }
            recursive = recursiveBuilder.toMap()

            size = Coordinates(
                recursive.keys.maxOf { it.row } + 1,
                recursive.keys.maxOf { it.col } + 1,
            )

            for((row, line) in input.subList(splitIndex+1, splitIndex+1+size.row).withIndex()) {
                for(col in 0..<line.length) {
                    if (line[col] == '.') {
                        mundaneBuilder.add(Coordinates(row,col))
                    }
                }
            }
            mundane = mundaneBuilder.toSet()
        }
    }

    fun parseRooms(input: List<String>): List<Room> {
        val roomBuilder = mutableListOf<String>()
        val roomList = mutableListOf<Room>()
        roomBuilder += input[0]
        for(line in input.drop(1)) {
            if (line.contains("Room")) {
                roomList.add(Room(roomBuilder.toList()))
                roomBuilder.clear()
            }
            roomBuilder += line
        }
        roomList.add(Room(roomBuilder.toList()))

        return roomList.toList()
    }

    fun solveMundane(start: Coordinates, end: Coordinates, map: Set<Coordinates>): Long? {
        val visited = mutableSetOf<Coordinates>()
        val q = PriorityQueue<Pair<Coordinates, Long>>(compareBy { it.second + it.first.manhattanDistance(end) })
        q.offer(Pair(start, 0L))
        visited.add(start)
        while(q.isNotEmpty()) {
            val (current, steps) = q.poll()
            if (current == end) {
                return steps
            }

            val options = listOf(
                current.add(NORTH),
                current.add(SOUTH),
                current.add(WEST),
                current.add(EAST)
            ).filter { !visited.contains(it) && map.contains(it) }
            for(option in options) {
                visited.add(option)
                q.offer(Pair(option, steps + 1))
            }
        }
        // No path
        return null
    }

    class Paths(
        private val map: Map<EdgeConnection, TraversalCost>
    ) : Map<EdgeConnection, TraversalCost> by map

    fun findAllMundanePaths(room: Room): Paths? {
        val paths = mutableMapOf<EdgeConnection, TraversalCost>()
        val edgePositions = listOf(
            Pair(Edge.TOP, Coordinates(0, room.size.col/2)),
            Pair(Edge.BOTTOM, Coordinates(room.size.row-1, room.size.col/2)),
            Pair(Edge.LEFT, Coordinates(room.size.row/2, 0)),
            Pair(Edge.RIGHT, Coordinates(room.size.row/2, room.size.col-1))
        )
        for(i in 0..<edgePositions.size) {
            val enterFrom = edgePositions[i]
            for(j in (i+1)..<edgePositions.size) {
                val exitTo = edgePositions[j]

                val steps = solveMundane(enterFrom.second, exitTo.second, room.mundane)
                if (steps != null) {
                    paths[setOf(enterFrom.first, exitTo.first)] = steps
                }
            }
        }
        return if (paths.isNotEmpty()) {
            Paths(paths.toMap())
        } else {
            null
        }
    }

    data class PathId(
        val room: Char,
        val layer: Int
    )

    data class Position(
        val location: Coordinates,
        val orientation: Edge
    )

    fun solveRecursive(start: Position, end: Position, map: Map<Coordinates, Paths>): Long? {
        val minCost = map.values.minOf { it.values.min() }
        val startHeading = Position(start.location, start.orientation.opposite())
        val visited = mutableMapOf<Position, Long>()
        val q = PriorityQueue<Triple<Position, Long, Boolean>>(compareBy { it.second + it.first.location.manhattanDistance(end.location)*(minCost+1) })
        q.offer(Triple(startHeading, 0L, false))
        visited[startHeading] = 0L
        while(q.isNotEmpty()) {
            val (current, steps, hasExited) = q.poll()
            if (current.location == end.location && hasExited) {
                return steps
            }
            val facing = current.orientation
            if (current.location == end.location) {
                // Attempt to exit to the right
                val cost = map[end.location]!![setOf(facing.opposite(), end.orientation)]
                if (cost != null) {
                    q.offer(Triple(current, steps + cost, true))
                }
            }

            val options = listOf(
                Position(current.location.add(NORTH), Edge.TOP),
                Position(current.location.add(SOUTH), Edge.BOTTOM),
                Position(current.location.add(WEST), Edge.LEFT),
                Position(current.location.add(EAST), Edge.RIGHT)
            )
            for (option in options) {
                if (!map.contains(option.location)) {
                    continue
                }
                if (map[current.location]!![setOf(facing.opposite(), option.orientation)] == null) {
                    continue
                }

                val cost = steps + 1 + map[current.location]!![setOf(facing.opposite(), option.orientation)]!!
                if (!visited.contains(option) || visited[option]!! > cost) {
                    visited[option] = cost
                    q.offer(Triple(option, cost, false))
                }
            }
        }
        // No path
        return null
    }

    fun findAllRecursivePaths(room: Room, costMap: Map<Char, Paths>): Paths? {
        val paths = mutableMapOf<EdgeConnection, TraversalCost>()
        val edgePositions = listOf(
            Position(Coordinates(0, room.size.col/2), Edge.TOP),
            Position(Coordinates(room.size.row-1, room.size.col/2), Edge.BOTTOM),
            Position(Coordinates(room.size.row/2, 0), Edge.LEFT),
            Position(Coordinates(room.size.row/2, room.size.col-1), Edge.RIGHT)
        )
        for(i in 0..<edgePositions.size) {
            val enterFrom = edgePositions[i]
            for(j in (i+1)..<edgePositions.size) {
                val exitTo = edgePositions[j]

                val map = room.recursive.mapNotNull { (pos, id) -> costMap[id]?.let { pos to it } }.toMap()
                val steps = solveRecursive(enterFrom, exitTo, map)
                if (steps != null) {
                    paths[setOf(enterFrom.orientation, exitTo.orientation)] = steps
                }
            }
        }
        return if (paths.isNotEmpty()) {
            Paths(paths.toMap())
        } else {
            null
        }
    }

    fun part1(input: List<String>): Long {
        val rooms = parseRooms(input).associateBy { it.name }
        val paths = mutableMapOf<PathId, Paths>()
        for(layer in 0..9) {
            for ((name, room) in rooms) {
                val p = if (layer == 0) {
                    findAllMundanePaths(room)
                } else {
                    val costMap = paths.filter { (k, _) -> k.layer == layer-1 }.mapKeys { (id, _) -> id.room }
                    if (costMap.isNotEmpty()) {
                        findAllRecursivePaths(room, costMap)
                    } else {
                        null
                    }
                }
                if (p != null) {
                    paths[PathId(name, layer)] = p
                }
            }
        }

        return paths[PathId('T', 9)]!![setOf(Edge.LEFT, Edge.RIGHT)]!!
    }

    val testInput = readInput("Day12_test")
    checkEquals(19472200L, part1(testInput))

    val input = readInput("Day12")
    println(timeIt{part1(input)})
}
