
private fun prepareSortList(inList: List<Int>): List<Pair<Int, Int>> {
    val freq: HashMap<Int, Int> = HashMap<Int, Int>();

    for (item in inList) {
        freq[item] = freq.getOrDefault(item, 0) + 1;
    }

    var sortList: List<Pair<Int, Int>> = freq.map { (k, v) -> Pair(v, k) }.toList();

    sortList = sortList.sortedByDescending { it.first };

    return sortList;
}

private fun part1(inList: List<Int>): Int {
    val sortList = prepareSortList(inList).take(3);
    return sortList.fold(initial = 1) { acc, pair -> acc * pair.second };
}

private fun part2(inList: List<Int>): Int {
    val sortList = prepareSortList(inList).takeLast(3);
    return sortList.fold(initial = 1) { acc, pair -> acc * pair.second };
}


fun main() {

    val inList: List<Int> = generateSequence(::readlnOrNull).map { it.toInt() }.toList();
    println(part1(inList));
    println(part2(inList));
}