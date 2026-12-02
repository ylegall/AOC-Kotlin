package aoc2026

import java.io.File

fun main() {

     val input = File("input.txt").readText()

    val waypoints = "roygbv".mapIndexed { index, ch -> ch to index }.toMap()

    fun distance(a: Char, b: Char): Int {
        val index1 = waypoints[a]!!
        val index2 = waypoints[b]!!
        val delta = index2 - index1
        return if (delta <= 0) 6 + delta else delta
    }

    fun part1(input: String): Int {
        return ("r$input").asSequence().windowed(2).sumOf { pair ->
            distance(pair[0], pair[1])
        }
    }

    fun part2(input: String): Int {
        val order = "rvbgyo".mapIndexed { index, ch -> ch to index }.toMap()
        val sortedInput = input.map { ch -> ch to order[ch]!! }.sortedBy { it.second }
            .map { it.first }
            .joinToString("")

        return ("r$sortedInput").asSequence().windowed(2).sumOf { pair ->
            distance(pair[0], pair[1])
        }
    }

    println(part1(input))
    println(part2(input))
}