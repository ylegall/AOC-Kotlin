package aoc2026

import java.io.File

fun main() {
    fun parseInput(): List<String> {
        return File("input.txt").readLines()
    }

    fun minInstructions(barcode: String): Int {
        for (instructionLength in 1..barcode.length) {
            val isValid = (0 until instructionLength).all { offset ->
                var expectedChar: Char? = null
                var columnValid = true

                for (i in offset until barcode.length step instructionLength) {
                    val c = barcode[i]
                    if (c != '?') {
                        if (expectedChar == null) {
                            expectedChar = c
                        } else if (expectedChar != c) {
                            columnValid = false
                            break
                        }
                    }
                }
                columnValid
            }
            if (isValid) return instructionLength
        }
        return barcode.length
    }

    fun part1() {
        val codes = parseInput()
        println(codes.sumOf { minInstructions(it) })
    }

    fun part2() {
        val code = parseInput().joinToString("")
        println(minInstructions(code))
    }

    part1()
    part2()
}