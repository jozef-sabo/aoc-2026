import kotlin.math.roundToInt

private typealias Graph = HashMap<Int, Vertex>

data class Coordinates(val x: Int, val y: Int)

private class Vertex(nodeId: Int) {
    val id = nodeId
    val neighbours: HashMap<Int, Vertex> = HashMap()
    var seen = 0
    var coordinates: Coordinates? = null
}

private fun processNode(graph: Graph, nodesDescription: String) {
    val nodes = nodesDescription.split("-")
    val inNode = nodes.first().toInt()
    val outNodes = nodes[1].split(",").map { it.toInt() }

    if (inNode !in graph) {
        graph[inNode] = Vertex(inNode)
    }

    val actNode = graph.getValue(inNode)
    for (outNode in outNodes) {
        if (outNode !in graph) {
            graph[outNode] = Vertex(outNode)
        }
        val actOutNode = graph.getValue(outNode)
        actNode.neighbours[outNode] = actOutNode
        actOutNode.neighbours[inNode] = actNode
    }
}

private fun inputToGraph(inputList: List<String>): Graph {
    val graph: Graph = HashMap()
    inputList.forEach { processNode(graph, it) }
    return graph
}

private fun createCoordinateSystem(graph: Graph) {
    val edgeNodes = graph.filter { entry -> entry.value.neighbours.size == 2 } // edge nodes
    assert(edgeNodes.size == 4)
    val bottomSide = ArrayList<Vertex>()

    val leftBottom = edgeNodes.values.random()
    var actual: Vertex = leftBottom

    var x = 0
    actual.coordinates = Coordinates(x, 0)
    actual.seen = 1
    bottomSide.add(actual)
    do {
        ++x
        actual =
            actual.neighbours.firstNotNullOf { (_, value) -> value.takeIf { value.seen == 0 && value.neighbours.size < 4 } }
        actual.coordinates = Coordinates(x, 0)
        actual.seen = 1
        bottomSide.add(actual)
    } while (actual.neighbours.size != 2)

    var rightBottom: Vertex? = bottomSide.last()

    var y = 0
    while (true) {
        ++y
        x = rightBottom?.coordinates!!.x
        rightBottom =
            rightBottom.neighbours.firstNotNullOfOrNull { (_, value) -> value.takeIf { it.coordinates == null } }
        if (rightBottom == null)
            break
        var actual: Vertex? = rightBottom
        while (actual != null) {
            actual.coordinates = Coordinates(x, y)
            --x
            actual =
                actual.neighbours.firstNotNullOfOrNull { (_, value) -> value.takeIf { it.coordinates == null && it.neighbours.filter { (_, value) -> value.coordinates?.y == y - 1 }.size == 1 } }
        }
    }
    graph.forEach { (_, vertex) -> vertex.seen = 0 }
}

private fun part1(graph: Graph): Int {
    val maxX = graph.maxOf { (_, value) -> value.coordinates?.x ?: 0 }
    val maxY = graph.maxOf { (_, value) -> value.coordinates?.y ?: 0 }

    return graph.firstNotNullOfOrNull { (_, value) -> value.takeIf { it.coordinates!!.x == maxX / 2 && it.coordinates!!.y == maxY / 2 } }!!.id
}


private fun affineProjection(p1: Coordinates, p2: Coordinates, p3: Coordinates, p1N: Coordinates, p2N: Coordinates, p3N: Coordinates, p: Coordinates): Coordinates {
    val denominator: Int = (p2.y - p3.y) * (p1.x - p3.x) + (p3.x - p2.x) * (p1.y - p3.y)
    val w1 = ((p2.y - p3.y) * (p.x - p3.x) + (p3.x - p2.x) * (p.y - p3.y)).toDouble() / denominator
    val w2 = ((p3.y - p1.y) * (p.x - p3.x) + (p1.x - p3.x) * (p.y - p3.y)).toDouble() / denominator
    val w3 = 1.0 - w1 - w2

    val newX = w1 * p1N.x + w2 * p2N.x + w3 * p3N.x
    val newY = w1 * p1N.y + w2 * p2N.y + w3 * p3N.y
    return Coordinates(newX.roundToInt(), newY.roundToInt())
}

private fun part2(graph: Graph): String {
    val p1 = graph.getValue(1).coordinates ?: Coordinates(0, 0)
    val p2 = graph.getValue(2).coordinates ?: Coordinates(0, 0)
    val p3 = graph.getValue(3).coordinates ?: Coordinates(0, 0)
//    val p1N = Coordinates(11, 20)
//    val p2N = Coordinates(10, 22)
//    val p3N = Coordinates(12, 20)
//    val newP = graph.getValue(7).coordinates ?: Coordinates(0, 0)
    val p1N = Coordinates(47, 30)
    val p2N = Coordinates(29, 59)
    val p3N = Coordinates(56, 35)
    val newP = graph.getValue(2026).coordinates ?: Coordinates(0, 0)

    val newCoords = affineProjection(p1, p2, p3, p1N, p2N, p3N, newP)

    return "${newCoords.x},${newCoords.y}"
}

fun main() {
    val inputList = generateSequence(::readlnOrNull).toList()
    val graph = inputToGraph(inputList)
    createCoordinateSystem(graph)
    println(part1(graph))
    println(part2(graph))
}
