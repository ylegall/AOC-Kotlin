package aoc2026

import aoc2026.Day7.Between
import aoc2026.Day7.Location
import aoc2026.Day7.Offset
import aoc2026.Day7.SHOVEL
import io.ksmt.KContext
import io.ksmt.expr.KExpr
import io.ksmt.expr.rewrite.simplify.toRealValue
import io.ksmt.solver.KSolverStatus
import io.ksmt.solver.z3.KZ3Solver
import io.ksmt.sort.KIntSort
import io.ksmt.sort.KRealSort
import util.Point
import java.io.File
import java.math.BigInteger
import kotlin.time.Duration.Companion.seconds

private object Day7 {
    sealed class Op
    data class Location(val arg1: String, val coord: Point): Op()
    data class Offset(val arg1: String, val arg2: String, val delta: Point): Op()
    data class Between(val arg1: String, val arg2: String, val arg3: String): Op()

    const val SHOVEL = "SHOVEL"
}

fun main() {

    fun parseInput(): List<Day7.Op> {
        return File("input.txt").readLines().map { line ->
            val tokens = line.split(',', ' ')
            when {
                "is at" in line -> {
                    val coord = Point(tokens.takeLast(2).first().toInt(), tokens.last().toInt())
                    Location(tokens.first(), coord)
                }
                "from" in line -> {
                    Offset(tokens.first(), tokens.last(), Point(tokens[2].toInt(), tokens[3].toInt()))
                }
                "is between" in line -> {
                    Between(tokens.first(), tokens[3], tokens[5])
                }
                else -> throw Exception("invalid input")
            }
        }
    }

    val input = parseInput()
    val locationMap = input.associateBy {
        when (it) {
            is Between -> it.arg1
            is Location -> it.arg1
            is Offset -> it.arg1
        }
    }

    fun findLocationRecursive(
        op: Day7.Op,
        cache: MutableMap<Day7.Op, Point>
    ): Point {
        return cache.getOrPut(op) {
            when (op) {
                is Between -> {
                    val pos1 = findLocationRecursive(locationMap[op.arg2]!!, cache)
                    val pos2 = findLocationRecursive(locationMap[op.arg3]!!, cache)
                    val x = pos1.x + (pos2.x - pos1.x)/2
                    val y = pos1.y + (pos2.y - pos1.y)/2
                    Point(x, y)
                }
                is Location -> op.coord
                is Offset -> {
                    findLocationRecursive(locationMap[op.arg2]!!, cache) + op.delta
                }
            }
        }
    }

    fun part1() {
        val target = locationMap[SHOVEL]!!
        val targetCoords = findLocationRecursive(target, mutableMapOf())
        println("${targetCoords.x},${targetCoords.y}")
    }

    fun part2() {
        KContext().use { ctx ->
            with (ctx) {
                val vars = mutableMapOf<String, Pair<KExpr<KRealSort>, KExpr<KRealSort>>>()
                fun v(name: String) = vars.getOrPut(name) {
                    mkConst("${name}_x", realSort) to mkConst("${name}_y", realSort)
                }

                KZ3Solver(ctx).use { solver ->
                    for (op in input) {
                        when (op) {
                            is Between -> {
                                val (x, y) = v(op.arg1)
                                val (x2, y2) = v(op.arg2)
                                val (x3, y3) = v(op.arg3)
                                solver.assert(x eq (x2 + x3)/mkRealNum(2))
                                solver.assert(y eq (y2 + y3)/mkRealNum(2))
                            }
                            is Location -> {
                                val (x, y) = v(op.arg1)
                                solver.assert(x eq mkRealNum(op.coord.x))
                                solver.assert(y eq mkRealNum(op.coord.y))
                            }
                            is Offset -> {
                                val (x, y) = v(op.arg1)
                                val (x2, y2) = v(op.arg2)
                                solver.assert(x - x2 eq mkRealNum(op.delta.x))
                                solver.assert(y - y2 eq mkRealNum(op.delta.y))
                            }
                        }
                    }

                    val status = solver.check(timeout = 10.seconds)
                    check(status == KSolverStatus.SAT) { "failed to solve, status=$status" }

                    val model = solver.model()
                    val (xx, xy) = v("X")

                    val xValue = model.eval(xx, isComplete = true)
                    val yValue = model.eval(xy, isComplete = true)

                    // Uniqueness:
                    solver.assert((xx neq xValue) or (xy neq yValue))
                    val uniqueStatus = solver.check(timeout = 10.seconds)
                    check(uniqueStatus == KSolverStatus.UNSAT) { "X is not unique, status=$uniqueStatus" }

                    val foundX = xValue.toRealValue() ?: error("x was null")
                    val foundY = yValue.toRealValue() ?: error("y was null")
                    check(foundX.denominator == BigInteger.ONE && foundY.denominator == BigInteger.ONE) { "solution not an integer" }
                    println("${foundX.numerator},${foundY.numerator}")
                }
            }
        }

    }

    part1()
    part2()
}