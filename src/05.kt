typealias ButtonHandler = (Int, Int, Int) -> Int
typealias ButtonActuator = (Int) -> Int

private val numNOP: ButtonHandler = { actual, _, _ -> actual }
private val numAppend: ButtonHandler = { actual, new, _ -> actual * 10 + new }
private val numMultiply: ButtonHandler = { actual, new, _ -> actual * new }
private val numDivide: ButtonHandler = { actual, new, _ -> actual / new }

private fun numReplace(actual: Int, old: Int, new: Int): Int {
    var actual = actual
    var result = actual
    var multiplier = 1

    if (actual == 0)
        return new

    while (actual > 0) {
        if (actual % 10 == old) {
            result -= old * multiplier
            result += new * multiplier
        }
        multiplier *= 10
        actual /= 10
    }
    return result
}
private val numReplace: ButtonHandler = { actual, old, new -> numReplace(actual, old, new) }

private fun numOctal(actual: Int): Int {
    var actual = actual
    var result = 0
    var multiplier = 1

    while (actual > 0) {
        result += multiplier * (actual % 8)
        multiplier *= 10
        actual /= 8
    }
    return result
}
private val numOctal: ButtonHandler = { actual, _, _ -> numOctal(actual) }
private val numBackspace: ButtonHandler = { actual, _, _ -> actual / 10 }

private fun iLog10(number: Int): Int {
    var number = number
    var total = 0

    do  {
        number /= 10
        ++total
    } while (number > 0)
    return total
}

private fun processButton(button: String): ButtonActuator {
    when (button[0]) {
        '*' -> return { x -> numMultiply(x, button.drop(1).toInt(), 0)}
        '/' -> return { x -> numDivide(x, button.drop(1).toInt(), 0)}
        'o' -> return { x -> numOctal(x, 0, 0)}
        'b' -> return { x -> numBackspace(x, 0, 0)}
        else -> {
            val parts = button.split("->")
            if (parts.size == 1)
                return { x -> numAppend(x, parts[0].toInt(), 0)}
            return { x -> numReplace(x, parts[0].toInt(), parts[1].toInt())}
        }
    }
}

private fun processInput(buttons: List<String>): ArrayList<ButtonActuator> {
    return ArrayList(buttons.map { processButton(it.trim('[', ']')) })
}

private fun combineRecPart1(buttons: List<ButtonActuator>, actual: Int, depth: Int, maxDepth: Int, seen: MutableSet<Int>) {
    if (depth == maxDepth) {
        if (actual !in seen) {
            seen.add(actual)
        }
        return
    }
    for (button in buttons) {
        combineRecPart1(buttons, button(actual), depth + 1, maxDepth, seen)
    }
}

private fun part1(buttons: ArrayList<ButtonActuator>): Int {
    val seen: MutableSet<Int> = HashSet()

    buttons.addLast({x->numNOP(x, 0, 0)})
    buttons.addLast({x->numNOP(x, 0, 0)})
    buttons.addLast({x->numNOP(x, 0, 0)})
    combineRecPart1(buttons, 0, 0, 3, seen)

    return seen.sum()
}

private fun combineRecPart2(buttons: List<ButtonActuator>, actual: Int, seen: MutableSet<Int>) {
    if (actual in seen || iLog10(actual) > 4) {
        return
    }
    seen.add(actual)

    for (button in buttons) {
        combineRecPart2(buttons, button(actual), seen)
    }
}

private fun part2(buttons: List<ButtonActuator>): Int {
    val seen: MutableSet<Int> = HashSet()
    combineRecPart2(buttons, 0, seen)
    return seen.sum()
}

fun main() {
    val buttons = readln().split(" ")
    val buttonsAct = processInput(buttons)
    println(part1(buttonsAct))
    println(part2(buttonsAct))
}