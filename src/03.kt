import kotlin.math.min

private fun part1(inputList: List<String>): Int {
    var total = 0

    for (y in inputList.indices) {
        for (x in inputList[0].indices) {
            if (inputList[y][x] != '#')
                continue
            val maxSquare = min(inputList.size - y, inputList[0].length - x)

            for (size in 1..<maxSquare) {
                if (inputList[y + size][x + size] != '#')
                    continue
                if (inputList[y][x + size] != '#')
                    continue
                if (inputList[y + size][x] != '#')
                    continue
                total += 1
            }

        }
    }
    return total
}

private fun isVertexOfSquare(inputList: List<String>, position: Pair<Int, Int>): Boolean {
    if (position.second >= inputList.size || position.second < 0)
        return false
    if (position.first >= inputList[0].length || position.first < 0)
        return false
    return inputList[position.second][position.first] == '#'
}

private fun part2FindSquares(inputList: List<String>, position: Pair<Int, Int>): Int {
    var total = 0
    for (y2 in position.second+1..<inputList.size) {
        for (x2 in position.first+1..<inputList[0].length) {
            if (inputList[y2][x2] != '#')
                continue
            val dx = x2 - position.first
            val dy = y2 - position.second

            val thirdVertex = Pair(x2 - dy, y2 + dx)
            val fourthVertex = Pair(position.first - dy, position.second + dx)
            if (isVertexOfSquare(inputList, thirdVertex) && isVertexOfSquare(inputList, fourthVertex))
                total += 1
        }
    }
    return total
}

private fun part2(inputList: List<String>): Int {
    var total = part1(inputList)

    for (y in inputList.indices) {
        for (x in inputList[0].indices) {
            val newPos = Pair(x, y)
            if (!isVertexOfSquare(inputList, newPos))
                continue

            total += part2FindSquares(inputList, newPos)
        }
    }
    return total
}




fun main() {
    val inputList = generateSequence(::readlnOrNull).toList()
    println(part1(inputList))
    println(part2(inputList))
}