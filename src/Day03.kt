fun main() {
    fun part1(input: List<String>): Int {
        val trees = mutableSetOf<Coordinates>()
        for((row, line) in input.withIndex()) {
            for((col, c) in line.withIndex()) {
                if (c == '#') {
                    trees.add(Coordinates(row, col))
                }
            }
        }

        var squareCount = 0

        val rows = trees.map { it.row }.distinct().sorted()
        for(row in rows) {
            val treesInRow = trees.filter { it.row == row }.sortedBy { it.col }
            for(i in 0..<(treesInRow.size-1)) {
                for(j in (i+1)..<(treesInRow.size)) {
                    // Distance between potential top corners
                    val width = treesInRow[j].col - treesInRow[i].col
                    // Test if bottom corners exist at same distance
                    val height = Coordinates(width, 0)
                    if (trees.contains(treesInRow[j].add(height)) && trees.contains(treesInRow[i].add(height))) {
                        squareCount += 1
                    }
                }
            }
        }

        return squareCount
    }

    fun part2(input: List<String>): Int {
        val trees = mutableSetOf<Coordinates>()
        for((row, line) in input.withIndex()) {
            for((col, c) in line.withIndex()) {
                if (c == '#') {
                    trees.add(Coordinates(row, col))
                }
            }
        }

        var squareCount = 0
        for(tree in trees) {
            val candidates = trees.filter{ it.row >= tree.row && it.col > tree.col }
            for(candidate in candidates) {
                val width = candidate.subtract(tree)
                val height = Coordinates(width.col, -width.row)
                if (trees.contains(tree.add(height)) && trees.contains(candidate.add(height))) {
                    squareCount += 1
                }
            }
        }

        return squareCount
    }

    // Part 1 examples
    checkEquals(2, part1(listOf(
        "#...#..",
        ".......",
        "..#...#",
        ".......",
        "#...#..",
        ".......",
        "..#...#"
    )))
    checkEquals(5, part1(listOf(
        "#.#.#",
        ".....",
        "#.#.#",
        ".....",
        "#.#.#"
    )))
    checkEquals(30, part1(listOf(
        "#####",
        "#####",
        "#####",
        "#####",
        "#####"
    )))

    val input = readInput("Day03")
    println(part1(input))

    // Part 2 examples
    checkEquals(6, part2(listOf(
        "#..#..#",
        ".......",
        ".......",
        "#..#..#",
        ".......",
        ".......",
        "#..#..#"
    )))
    checkEquals(5, part2(listOf(
        "#.###",
        ".##.#",
        "##.##",
        ".#.#.",
        ".##.#"
    )))
    checkEquals(196, part2(listOf(
        "#######",
        "#######",
        "#######",
        "#######",
        "#######",
        "#######",
        "#######"
    )))

    println(part2(input))
}
