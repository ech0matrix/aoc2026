//[A]: When pressed, appends A to the displayed value.
//[*A]: When pressed, multiplies the displayed value by A.
//[/A]: When pressed, divides the displayed value by A, rounded down.
//[A->B]: When pressed, replaces all instances of A in the displayed value with B.
//[oct]: When pressed, replaces the displayed value with the digits of its octal representation.
//[bksp]: When pressed, removes the rightmost digit of the displayed value.

interface Button {
    fun press(current: Int): Int
}

class AppendButton(private val value: Int) : Button {
    override fun press(current: Int): Int {
        return current * 10 + value
    }
}

class MultiplyButton(private val value: Int) : Button {
    override fun press(current: Int): Int {
        return current * value
    }
}

class DivideButton(private val value: Int) : Button {
    override fun press(current: Int): Int {
        return current / value
    }
}

class ReplaceButton(private val oldValue: Char, private val newValue: Char) : Button {
    override fun press(current: Int): Int {
        return current.toString().replace(oldValue, newValue).toInt()
    }
}

class OctalButton() : Button {
    override fun press(current: Int): Int {
        return current.toString(8).toInt()
    }
}

class BackspaceButton() : Button {
    override fun press(current: Int): Int {
        return current / 10
    }
}

fun main() {
    fun parse(input: String): List<Button> {
        return input.split(' ').map { it.drop(1).dropLast(1) }.map { str ->
            when {
                str.length == 1 -> AppendButton(str.toInt())
                str.startsWith('*') -> MultiplyButton(str[1].digitToInt())
                str.startsWith('/') -> DivideButton(str[1].digitToInt())
                str.contains("->") -> ReplaceButton(str[0], str[3])
                str == "oct" -> OctalButton()
                str == "bksp" -> BackspaceButton()
                else -> throw IllegalArgumentException()
            }
        }
    }
    fun part1(input: List<String>): Int {
        checkEquals(1, input.size)
        val buttons = parse(input[0])

        val nums = mutableSetOf<Int>()
        nums.add(0)
        repeat(3) {
            val currentNums = nums.toSet()
            for(num in currentNums) {
                for(button in buttons) {
                    nums.add(button.press(num))
                }
            }
        }

        return nums.sum()
    }

    fun part2(input: List<String>): Long {
        checkEquals(1, input.size)
        val buttons = parse(input[0])

        var previousCount = 0
        val nums = mutableSetOf<Int>()
        nums.add(0)
        while(previousCount < nums.size) {
            previousCount = nums.size
            val currentNums = nums.toSet()
            for(num in currentNums) {
                for(button in buttons) {
                    val newVal = button.press(num)
                    if (newVal <= 9999) {
                        nums.add(newVal)
                    }
                }
            }
        }

        return nums.sumOf{ it.toLong() }
    }

    val testInput = readInput("Day05_test")
    checkEquals(4268, part1(testInput))
    checkEquals(35332647L, part2(testInput))

    val input = readInput("Day05")
    println(part1(input))
    println(part2(input))
}
