import com.microsoft.z3.*

sealed class Expression {
    data class From(val coords: Coordinates, val name: String) : Expression()
    data class Between(val pointA: String, val pointB: String) : Expression()
    data class Coordinates(val x: Double, val y: Double): Expression() {
        operator fun unaryMinus() = Coordinates(-x, -y)
    }
    data class TwiceLong(val from: String, val and: String) : Expression()
}


private fun convertCoords(string: String): Expression.Coordinates {
    val coords = string.split(",")
    assert(coords.size == 2)
    return Expression.Coordinates(coords[0].toDouble(), coords[1].toDouble())
}

private fun processTokenFirstPass(entry: String, tokens: MutableMap<String, MutableList<Expression>>) {
    val entries = entry.split(" ")
    val location = entries[0]
    assert(entries[1] == "is")

    when(entries[2]) {
        "between" -> {
            if (location !in tokens)
                tokens[location] = mutableListOf(Expression.Between(entries[3], entries[5]))
        }
        "at" -> {
            tokens[location] = mutableListOf(convertCoords(entries[3]))
        }
        else -> {
            assert(entries[3] == "from")
            if (location !in tokens)
                tokens[location] = mutableListOf(Expression.From(convertCoords(entries[2]), entries[4]))
        }
    }
}

private fun processTokenSecondPass(entry: String, tokens: MutableMap<String, MutableList<Expression>>) {
    val entries = entry.split(" ")
    val location = entries[0]
    assert(entries[1] == "is")

    when(entries[2]) {
        "at" -> 42
        "between" -> {
            tokens[entries[3]] = tokens.getOrDefault(entries[3], mutableListOf())
            tokens.getValue(entries[3]).add(Expression.TwiceLong(location, entries[5]))
            tokens[entries[5]] = tokens.getOrDefault(entries[5], mutableListOf())
            tokens.getValue(entries[5]).add(Expression.TwiceLong(location, entries[3]))
        }
        else -> {
            assert(entries[3] == "from")
            tokens[entries[4]] = tokens.getOrDefault(entries[4], mutableListOf())
            tokens.getValue(entries[4]).add(Expression.From(-convertCoords(entries[2]), location))
        }
    }
}

private fun tokenize(items: List<String>): MutableMap<String, MutableList<Expression>> {
    val out = HashMap<String, MutableList<Expression>>()
    items.forEach { processTokenFirstPass(it, out) }
    items.forEach { processTokenSecondPass(it, out) }

    return out
}

private fun revealRec(tokens: MutableMap<String, MutableList<Expression>>, name: String, used: MutableSet<String>): Boolean {
    if (name in used)
        return false
    var out = false
    used.add(name)

    val actList = tokens.getValue(name)
    global@ for (act in actList) {
        when (act) {
            is Expression.Coordinates ->{
                out = true
                break@global
            }
            is Expression.Between -> {
                if (tokens.getValue(act.pointA)[0] !is Expression.Coordinates)
                    revealRec(tokens, act.pointA, used)
                if (tokens.getValue(act.pointB)[0] !is Expression.Coordinates)
                    revealRec(tokens, act.pointB, used)

                val left = tokens.getValue(act.pointA)[0]
                val right = tokens.getValue(act.pointB)[0]

                if (left is Expression.Coordinates && right is Expression.Coordinates) {
                    tokens[name] = mutableListOf(Expression.Coordinates((left.x + right.x) / 2, (left.y + right.y) / 2))
                    out = true
                    break@global
                }
            }

            is Expression.From -> {
                if (tokens.getValue(act.name)[0] !is Expression.Coordinates)
                    revealRec(tokens, act.name, used)

                val right = tokens.getValue(act.name)[0]
                if (right is Expression.Coordinates) {
                    tokens[name] = mutableListOf(Expression.Coordinates(act.coords.x + right.x, act.coords.y + right.y))
                    out = true
                    break@global
                }
            }
            is Expression.TwiceLong -> {
                if (tokens.getValue(act.from)[0] !is Expression.Coordinates)
                    revealRec(tokens, act.from, used)
                if (tokens.getValue(act.and)[0] !is Expression.Coordinates)
                    revealRec(tokens, act.and, used)

                val from = tokens.getValue(act.from)[0]
                val and = tokens.getValue(act.and)[0]

                if (from is Expression.Coordinates && and is Expression.Coordinates) {
                    tokens[name] = mutableListOf(Expression.Coordinates((from.x - and.x) * 2, (from.y - and.y) * 2))
                    out = true
                    break@global
                }
            }
        }
    }
    used.remove(name)
    return out
}

private fun revealToken(tokens: MutableMap<String, MutableList<Expression>>, name: String): String {
    revealRec(tokens, name, HashSet())

    val token = tokens.getValue(name)[0]
    if (token !is Expression.Coordinates){
        assert(false)
        return ""
    }

    return "${token.x.toInt()},${token.y.toInt()}"
}

private fun part1(tokens: MutableMap<String, MutableList<Expression>>): String {
    return revealToken(tokens, "SHOVEL")
}

private fun part2(tokens: MutableMap<String, MutableList<Expression>>): String {
//    return revealToken(tokens, "X")
    Context().use { context ->
        val solver = context.mkSolver()
        val points = tokens.keys.associateWith { name ->
            context.mkRealConst("${name}_x") to context.mkRealConst("${name}_y")
        }

        for ((point, expressions) in tokens) {
            val (x, y) = points.getValue(point)
            for (expression in expressions) {
                when (expression) {
                    is Expression.Coordinates -> {
                        solver.add(
                            context.mkEq(x, context.mkReal(expression.x.toString())),
                            context.mkEq(y, context.mkReal(expression.y.toString())),
                        )
                    }
                    is Expression.From -> {
                        val (fromX, fromY) = points.getValue(expression.name)
                        solver.add(
                            context.mkEq(x, context.mkAdd(fromX, context.mkReal(expression.coords.x.toString()))),
                            context.mkEq(y, context.mkAdd(fromY, context.mkReal(expression.coords.y.toString()))),
                        )
                    }
                    is Expression.Between -> {
                        val (aX, aY) = points.getValue(expression.pointA)
                        val (bX, bY) = points.getValue(expression.pointB)
                        solver.add(
                            context.mkEq(context.mkMul(context.mkReal(2), x), context.mkAdd(aX, bX)),
                            context.mkEq(context.mkMul(context.mkReal(2), y), context.mkAdd(aY, bY)),
                        )
                    }
                    is Expression.TwiceLong -> {
                        val (fromX, fromY) = points.getValue(expression.from)
                        val (andX, andY) = points.getValue(expression.and)
                        solver.add(
                            context.mkEq(x, context.mkSub(context.mkMul(context.mkReal(2), fromX), andX)),
                            context.mkEq(y, context.mkSub(context.mkMul(context.mkReal(2), fromY), andY)),
                        )
                    }
                }
            }
        }

        check(solver.check() == Status.SATISFIABLE) { "Cannot determine X" }
        val model = solver.model
        val (x, y) = points.getValue("X")

        fun coordinateValue(expression: RealExpr): String {
            val value = model.eval(expression, false) as RatNum
            return if (value.denominator.toString() == "1") {
                value.numerator.toString()
            } else {
                value.toString()
            }
        }

        return "${coordinateValue(x)},${coordinateValue(y)}"
    }
}

fun main() {
    val inputList = generateSequence(::readlnOrNull).toList()
    val tokenizedInput = tokenize(inputList)
    println(part1(tokenizedInput))
    println(part2(tokenizedInput))
}
