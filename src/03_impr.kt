import kotlin.math.min

private fun part1(treesSet: Set<Pair<Int, Int>>, extremes: Pair<Pair<Int, Int>, Pair<Int, Int>>): Int {
    var total = 0
    val (_, maxes) = extremes
    val (maxX, maxY) = maxes

    for ((x, y) in treesSet) {
        val maxSquare = min(maxX, maxY)

        for (size in 1..<maxSquare) {
            if (Pair(x, y + size) in treesSet
                && Pair(x + size, y) in treesSet
                && Pair(x + size, y + size) in treesSet
            )
                total += 1
        }
    }
    return total
}

private fun part2FindSquares(trees: Set<Pair<Int, Int>>, position: Pair<Int, Int>): Int {
    var total = 0
    val (x1, y1) = position
    for ((x2, y2) in trees) {
        if (x2 <= x1 || y2 <= y1)
            continue
        val dx = x2 - x1
        val dy = y2 - y1

        val thirdVertex = Pair(x2 - dy, y2 + dx)
        val fourthVertex = Pair(x1 - dy, y1 + dx)
        if (thirdVertex in trees && fourthVertex in trees)
            total += 1
    }

    return total
}

private fun part2(trees: Set<Pair<Int, Int>>, extremes: Pair<Pair<Int, Int>, Pair<Int, Int>>): Int {
    val part1 = part1(trees, extremes)
    val part2 = trees.fold(initial = 0) { acc, tree -> acc + part2FindSquares(trees, tree) }
    return part1 + part2
}


private fun parseInput(inputList: List<String>): Set<Pair<Int, Int>> {
    return inputList.flatMapIndexed { col, string -> string.mapIndexedNotNull { row, ch -> if (ch == '#') row to col else null } }.toSet()
}

private fun findExtremes(trees: Set<Pair<Int, Int>>): Pair<Pair<Int, Int>, Pair<Int, Int>> {
    val mins = Pair(trees.minOf { it.first }, trees.minOf { it.second })
    val maxes = Pair(trees.maxOf { it.first }, trees.maxOf { it.second })

    return Pair(mins, maxes)
}



fun main() {
    val inputList = generateSequence(::readlnOrNull).toList()
    val trees = parseInput(inputList)
    val extremes = findExtremes(trees)
    println(part1(trees, extremes))
    println(part2(trees, extremes))
}