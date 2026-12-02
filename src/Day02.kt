fun main() {
    fun part1(input: String): Int {
        val waypoints = "roygbv".mapIndexed { i, c -> c to i }.toMap()

        var pos = 'r'
        var steps = 0
        for(c in input) {
            val current = waypoints[pos]!!
            val next = waypoints[c]!!
            var step = next - current
            if (step <= 0) {
                step += waypoints.size
            }
            steps += step
            pos = c
        }

        return steps
    }

    fun part2(input: String): Int {
        val maxOrder = "oygbvr".mapIndexed { i, c -> c to i }.toMap()

        return part1(input.toList().sortedByDescending { maxOrder[it]!! }.joinToString(""))
    }

    checkEquals(11, part1("roygbv"))
    checkEquals(30, part1("vbgyor"))
    checkEquals(35, part1("vvvvvv"))

    checkEquals(32, part2("rybryb"))
    checkEquals(33, part2("vrvbvg"))
    checkEquals(55, part2("groovyyoyo"))
    checkEquals(103, part2("roygbvroygbvroygbv"))

    val input = readInput("Day02")[0]
    println(part1(input))
    println(part2(input))
}
