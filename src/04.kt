
private fun getRecreateInstructionsLen(instruction: String): Int {
    outer@ for (size in 1..<instruction.length) {
        val possibilities = Array(size, init = { _ -> '?'})
        for (idx in instruction.indices) {
            if (instruction[idx] != '?') {
                if (possibilities[idx % size] != '?') {
                    if (instruction[idx] != possibilities[idx % size])
                        continue@outer
                } else {
                    possibilities[idx % size] = instruction[idx]
                }
            }
        }
        return size
    }
    return instruction.length
}

private fun part1(inputList: List<String>): Int {
    return inputList.sumOf { getRecreateInstructionsLen(it) }
}

private fun part2(inputList: List<String>): Int {
    return part1(listOf(inputList.joinToString(separator = "")))
}

fun main() {
    val inputList = generateSequence(::readlnOrNull).toList()
    println(part1(inputList))
    println(part2(inputList))
}