package aoc2026

import java.io.File

fun main() {

    data class Input(
        val seed: String,
        val start: Int,
        val length: Int
    )

    fun parseInput(): Input {
        return File("input.txt").readLines().let { lines ->
            Input(
                lines[0].substringAfter(' ').trim(),
                lines[1].substringAfterLast(' ').trim().toInt(),
                lines[2].substringAfterLast(' ').trim().toInt(),
            )
        }
    }

    fun extendSeed(input: Input): String {
        var n = 1
        val data = input.seed.toMutableList()
        while (data.size < (input.start + input.length)) {
            val start = n - 1
            val newData = data.slice(IntRange(start, start + n - 1)).reversed()
            data.addAll(newData)
            n++
        }
        return data.slice(input.start-1 until (input.start-1 + input.length)).joinToString("")
    }

    val input = parseInput()

    fun part1() {
        println(extendSeed(input))
    }

    fun triangle(n: Long): Long {
        return n * (n + 1) / 2L
    }

    val triangleCache = mutableMapOf<Long, Long>()

    fun stepAtIndex(n: Long): Long {
        return triangleCache.getOrPut(n) {
            if (n < input.seed.length) return 0
            val target = n - input.seed.length + 1
            var step = 1L
            while (step > 0) {
                if (triangle(step) >= target) return step
                step++
            }
            error("max steps exceeded")
        }
    }

    fun LongRange.fastIndexOf(n: Long): Long {
        return if (n in this) n - this.first else error("index $n not in range $this")
    }

    fun charAtIndex(n: Long): Char {
        return if (n < input.seed.length) {
            input.seed[n.toInt()]
        } else {
            val step = stepAtIndex(n)
            val totalLength = input.seed.length + triangle(step)
            val currentStart = totalLength - step
            val currentRange = LongRange(currentStart, currentStart + step - 1)
            val sourceStart = step - 1
            val offset = currentRange.fastIndexOf(n)
            val reversedOffset = step - offset - 1
            val nextIndex = sourceStart + reversedOffset
            charAtIndex(nextIndex)
        }
    }

    fun part2() {
        val result = (0 until input.length).map { i ->
            charAtIndex(input.start + 100000000000000L + i.toLong() - 1)
        }.joinToString("")
        println(result)
    }

    part1()
    part2()
}