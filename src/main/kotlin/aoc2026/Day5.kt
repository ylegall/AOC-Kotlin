package aoc2026

import aoc2026.Day5.Op.*
import java.io.File

private object Day5 {

    sealed class Op {
        data class Append(val arg1: Long): Op()
        data class Mul(val arg1: Long): Op()
        data class Div(val arg1: Long): Op()
        data class Replace(val arg1: String, val arg2: String): Op()
        data object Oct: Op()
        data object Bksp : Op()
    }

}

fun main() {
    fun parseInput(): List<Day5.Op> {
        val tokens = File("input.txt").readText().split(" ")
        return tokens.map { token ->
            val s = token.drop(1).dropLast(1)
            when {
                s == "oct" -> Oct
                s == "bksp" -> Bksp
                s.startsWith("*") -> {
                    val arg = s.drop(1).toLong()
                    Mul(arg)
                }
                s.startsWith("/") -> {
                    val arg = s.drop(1).toLong()
                    Div(arg)
                }
                s.contains("->") -> {
                    val args = s.split("->")
                    Replace(args[0], args[1])
                }
                else -> {
                    Append(s.toLong())
                }
            }
        }
    }

    fun eval(number: Long, op: Day5.Op): Long {
        val newValue =  when (op) {
            is Append -> {
                number * 10L + op.arg1
            }
            Bksp -> {
                number  / 10L
            }
            is Div -> {
                number / op.arg1
            }
            is Mul -> {
                number * op.arg1
            }
            Oct -> {
                number.toString(8).toLong(10)
            }
            is Replace -> {
                number.toString().replace(op.arg1, op.arg2).toLong()
            }
        }
        return if (newValue > 9999) number else newValue
    }

    fun searchNumbers(limit: Boolean): Long {
        val ops = parseInput()
        val seen = mutableMapOf<Long, Int>()
        val q = ArrayDeque<Pair<Long, Int>>()
        q.add(0L to 0)
        while (q.isNotEmpty()) {
            val (value, opCount) = q.removeFirst()
            if (value in seen) continue
            seen[value] = opCount
            if (limit && opCount >= 3) continue
            for (op in ops) {
                val newValue = eval(value, op)
                val newCount = opCount + 1
                q.add(newValue to newCount)
            }
        }

        return seen.keys.sum()
    }

    fun part1() {
        println(searchNumbers(true))
    }

    fun part2() {
        println(searchNumbers(false))
    }

    part1()
    part2()
}