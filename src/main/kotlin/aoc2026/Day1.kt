package aoc2026

import java.io.File

fun topK(lines: List<String>, ascending: Boolean): Long {
    return lines.map { it.toLong() }
        .groupingBy { it }.eachCount()
        .entries.sortedBy { if (ascending) it.value else -it.value }
        .map { it.key }
        .take(3)
        .reduce { acc, i -> acc * i }
}

fun part1(lines: List<String>): Long {
    return topK(lines, ascending = false)
}

fun part2(lines: List<String>): Long {
    return topK(lines, ascending = true)
}

fun main() {
    val lines = File("input.txt").readLines()
    println(part1(lines))
    println(part2(lines))
}

