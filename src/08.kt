
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.sqrt

private data class Context(val seed: String, val start: Long, val length: Long)

private fun generateCharSequence(chars: List<Char>, start: Long, stop: Long): List<Char> {
    val letters = chars.toMutableList()
    val newLen = stop - start
    var i = start
    while (letters.size < newLen) {
        val remaining = min(newLen - letters.size, i)
        for (j in i downTo i - remaining)
            letters.add(letters[(i + j).toInt()])
        ++i
    }
    return letters
}


private fun generateCharSequence(seed: String, length: Long): List<Char> {
    return generateCharSequence(seed.toCharArray().toList(), 0, length)
}


private fun equationComp(idx: Long, length: Int): Long {
    // n ^ 2 + n + 2 * len - 2 * idx = 0
    val a: Long = 1
    val b: Long = 1
    val c: Long = 2 * length - 2 * idx
    val discriminant = (b * b - 4 * c).toDouble()
    val x = (-b + sqrt(discriminant)) / (2 * a)
    return floor(x).toLong()
}


private fun recursiveFind(seed: String, minIdx: Long, maxIdx: Long): List<Char> {
    assert(minIdx in 0..maxIdx)

    if (minIdx < seed.length) {
        val list = generateCharSequence(seed, maxIdx + 1)
        return list.subList(minIdx.toInt(), maxIdx.toInt() + 1)
    }

    return (minIdx..maxIdx).flatMap { idx ->
        val row = equationComp(idx, seed.length)
        val rowStart = seed.length + row * (row + 1) / 2
        val internalPos = idx - rowStart

        val sourceIdx = 2 * row - internalPos
        recursiveFind(seed, sourceIdx, sourceIdx)
    }
}

private fun part1(ctx: Context): String {
    val minIdx = ctx.start - 1
    val maxIdx = minIdx + ctx.length - 1
    return recursiveFind(ctx.seed, minIdx, maxIdx).joinToString("")
}

private fun part2(ctx: Context): String {
    val minIdx = 100000000000000L + ctx.start - 1
    val maxIdx = minIdx + ctx.length - 1
    return recursiveFind(ctx.seed, minIdx, maxIdx).joinToString("")
}


private fun readInput(input: List<String>): Context {
    assert(input.size == 3)
    val seedL = input[0].split("Seed: ")
    assert(seedL.size == 2 && seedL[0].isEmpty())
    val startL = input[1].split("Password start: ")
    assert(startL.size == 2 && startL[0].isEmpty())
    val lengthL = input[2].split("Password length: ")
    assert(lengthL.size == 2 && lengthL[0].isEmpty())

    return Context(seedL[1], startL[1].toLong(), lengthL[1].toLong())

}

fun main() {
    val inputList = generateSequence(::readlnOrNull).toList()
    val ctx = readInput(inputList)

    println(part1(ctx))
    println(part2(ctx))

}