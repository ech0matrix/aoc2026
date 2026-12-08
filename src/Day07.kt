import com.google.ortools.Loader
import com.google.ortools.linearsolver.MPSolver
import kotlin.math.roundToInt

abstract class Location(val id: String)

class AbsoluteLocation(id: String, val position: Coordinates) : Location(id)

class RelativeLocation(id: String, val distance: Coordinates, val fromId: String) : Location(id)

class BetweenLocation(id: String, val pointA: String, val pointB: String) : Location(id)

fun main() {
    Loader.loadNativeLibraries()

    fun parse(input: List<String>): List<Location> {
        return input.map { line ->
            when {
                line.contains("is at") -> {
                    val tokens = line.split(' ')
                    val (x,y) = tokens.last().split(',').map { it.toInt() }
                    AbsoluteLocation(tokens.first(), Coordinates(x,y))
                }
                line.contains("from") -> {
                    val tokens = line.split(' ')
                    val (x,y) = tokens[2].split(',').map { it.toInt() }
                    RelativeLocation(tokens.first(), Coordinates(x,y), tokens.last())
                }
                line.contains("between") -> {
                    val tokens = line.split(' ')
                    BetweenLocation(tokens.first(), tokens[3], tokens.last())
                }
                else -> throw IllegalArgumentException()
            }
        }
    }

    fun part1(input: List<String>, findId: String): String {
        var instructions = parse(input)

        val locations = mutableMapOf<String, Coordinates>()
        for(instruction in instructions) {
            if(instruction is AbsoluteLocation) {
                locations[instruction.id] = instruction.position
            }
        }
        instructions = instructions.filter { it !is AbsoluteLocation }

        while(!locations.contains(findId)) {
            val (workable, remaining) = instructions.partition {
                (it is RelativeLocation && locations.contains(it.fromId)) ||
                        (it is BetweenLocation && locations.contains(it.pointA) && locations.contains(it.pointB))
            }
            instructions = remaining

            for(instruction in workable) {
                if (instruction is RelativeLocation) {
                    val location = locations[instruction.fromId]!!.add(instruction.distance)
                    locations[instruction.id] = location
                } else if (instruction is BetweenLocation) {
                    val posA = locations[instruction.pointA]!!
                    val posB = locations[instruction.pointB]!!
                    val difference = posB.subtract(posA)
                    val midpoint = Coordinates(difference.row/2, difference.col/2).add(posA)
                    locations[instruction.id] = midpoint
                } else {
                    throw IllegalStateException()
                }
            }
        }

        val found = locations[findId]!!
        return "${found.row},${found.col}"
    }

    fun part2(input: List<String>, findId: String): String {
        val instructions = parse(input)
        // "CBC" for ints, but need "GLOP" because some midpoints can be between integers
        val solver = MPSolver.createSolver("GLOP")

        val variables = mutableSetOf<String>()
        for(instruction in instructions) {
            variables.add(instruction.id)
            if (instruction is RelativeLocation) {
                variables.add(instruction.fromId)
            } else if (instruction is BetweenLocation) {
                variables.add(instruction.pointA)
                variables.add(instruction.pointB)
            }
        }

        val variableMap = variables.associateWith { variable ->
            // Create all the variables we need.
            // We don't know their bounds, so use full negative to positive infinity.
            // Since we're dealing with X and Y coordinates, we actually need two variables for each location.
            // Since some midpoints can be between integers, we use makeNumVar() instead of makeIntVar().
            Pair(
                solver.makeNumVar(-MPSolver.infinity(), MPSolver.infinity(), "x_${variable}"),
                solver.makeNumVar(-MPSolver.infinity(), MPSolver.infinity(), "y_${variable}")
            )
        }

        instructions.forEachIndexed { i, instruction ->
            // Create equation for each X and Y.
            if (instruction is AbsoluteLocation) {
                // Variable equals exact value
                val constraintX = solver.makeConstraint(
                    instruction.position.row.toDouble(),
                    instruction.position.row.toDouble(),
                    "x_instruction_$i"
                )
                constraintX.setCoefficient(variableMap[instruction.id]!!.first, 1.0)

                val constraintY = solver.makeConstraint(
                    instruction.position.col.toDouble(),
                    instruction.position.col.toDouble(),
                    "y_instruction_$i"
                )
                constraintY.setCoefficient(variableMap[instruction.id]!!.second, 1.0)
            } else if (instruction is RelativeLocation) {
                // Subtracting the locations equals the value (the relative distance)
                val constraintX = solver.makeConstraint(
                    instruction.distance.row.toDouble(),
                    instruction.distance.row.toDouble(),
                    "x_instruction_$i"
                )
                constraintX.setCoefficient(variableMap[instruction.id]!!.first, 1.0)
                constraintX.setCoefficient(variableMap[instruction.fromId]!!.first, -1.0)

                val constraintY = solver.makeConstraint(
                    instruction.distance.col.toDouble(),
                    instruction.distance.col.toDouble(),
                    "y_instruction_$i"
                )
                constraintY.setCoefficient(variableMap[instruction.id]!!.second, 1.0)
                constraintY.setCoefficient(variableMap[instruction.fromId]!!.second, -1.0)
            } else if (instruction is BetweenLocation) {
                // Doing some algebra, I got, for C is between A and B:
                // A + B - 2C = 0
                val constraintX = solver.makeConstraint(
                    0.0,
                    0.0,
                    "x_instruction_$i"
                )
                constraintX.setCoefficient(variableMap[instruction.id]!!.first, -2.0)
                constraintX.setCoefficient(variableMap[instruction.pointA]!!.first, 1.0)
                constraintX.setCoefficient(variableMap[instruction.pointB]!!.first, 1.0)

                val constraintY = solver.makeConstraint(
                    0.0,
                    0.0,
                    "y_instruction_$i"
                )
                constraintY.setCoefficient(variableMap[instruction.id]!!.second, -2.0)
                constraintY.setCoefficient(variableMap[instruction.pointA]!!.second, 1.0)
                constraintY.setCoefficient(variableMap[instruction.pointB]!!.second, 1.0)
            } else {
                throw IllegalStateException()
            }
        }

        // No objective needed (unlike 2025 Day 10).
        // An objective is useful for minimization/optimization.
        // For this problem, we want any solution that solves for the variable we want.
        // (We assume every solution will be the same, that AoC will craft the input so that there's only 1 answer.)

        // Solve, and verify success
        val resultStatus = solver.solve()
        if (resultStatus != MPSolver.ResultStatus.OPTIMAL) {
            throw IllegalStateException("Expected solution to be found. Result: $resultStatus")
        }

        // Get x,y values for the solution.
        // Round instead of truncate since we're dealing with floating point.
        val x = variableMap[findId]!!.first.solutionValue().roundToInt()
        val y = variableMap[findId]!!.second.solutionValue().roundToInt()
        return "$x,$y"
    }

    val testInput = readInput("Day07_test")
    checkEquals("10185,13797", part1(testInput, "SHOVEL"))
    checkEquals("10185,13797", part2(testInput, "SHOVEL"))

    val input = readInput("Day07")
    println(part1(input, "SHOVEL"))
    println(part2(input, "SHOVEL"))
    println(part2(input, "X"))
}
