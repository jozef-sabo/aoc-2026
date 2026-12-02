import kotlin.text.plus

val path: String = "roygbv";
val keys: Map<Char, Int> = path.split("").filter { it.isNotEmpty() }.mapIndexed { index, string -> (string[0] to index) }.toMap();

private fun distance(from: Char, to: Char): Int {
    val dist = keys.getOrDefault(to, keys.size) - keys.getOrDefault(from, keys.size);
    return (dist - 1).mod(keys.size) + 1;
}


private fun part1(inList: String): Int {
    val inList = path[0] + inList;
    var sum : Int = keys.getOrDefault(inList[0], 0);
    for (idx in 1..<inList.length) {
        sum += distance(inList[idx - 1], inList[idx]);
    }
    return sum;
}

private fun part2(inList: String): Int {
    val occurences: MutableMap<Char, Int> = inList.groupingBy { it }.eachCount().toMutableMap();

    val keys = occurences.size;
    var actual = path[0];
    var sum = 0;
    repeat(keys) {
        val new: Char = occurences.keys.maxBy { distance(actual, it) };
        sum += (occurences.getOrDefault(new, keys) - 1) * path.length + distance(actual, new);
        occurences.remove(new);
        actual = new;
    }

    return sum;
}

fun main() {
    val inList: String = readln();

    println(part1(inList))
    println(part2(inList))
}
