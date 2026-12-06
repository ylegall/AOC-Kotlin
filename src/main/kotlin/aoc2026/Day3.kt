package aoc2026

import util.Point
import java.io.File


fun main() {

    fun parseInput(): List<String> {
        return File("input.txt").readLines()
    }

    // check from bottom right for square
    fun findSquares(trees: List<Set<Point>>, r: Int, c: Int): Int {
        if (trees.isEmpty()) return 0
        var count = 0
        val rowSet = trees[r]
        for (bottomLeft in rowSet) {
            val sideLength = c - bottomLeft.x
            val topRow = r - sideLength
            if (topRow < 0) continue
            if ((Point(bottomLeft.x, topRow) in trees[topRow]) && (Point(c, topRow) in trees[topRow])) {
                count++
            }
        }
        return count
    }

    fun part1() {
        val input = parseInput()
        val trees = mutableListOf<MutableSet<Point>>()
        var count = 0
        for (r in input.indices) {
            val rowSet = mutableSetOf<Point>()
            trees.add(rowSet)
            for (c in input[0].indices) {
                if (input[r][c] == '#') {
                    count += findSquares(trees, r, c)
                    rowSet.add(Point(c, r))
                }
            }
        }
        println(count)
    }

    fun findRotatedSquares(p1: Point, trees: Set<Point>): Long {
        var sum = 0L
        for (p2 in trees) {
            val dx = p1.x - p2.x
            val dy = p1.y - p2.y
            val p3 = Point(p2.x + dy, p2.y - dx)
            if (p3 !in trees) continue
            val p4 = Point(p3.x + dx, p3.y + dy)
            if (p4 !in trees) continue
            sum++
        }
        return sum
    }

    fun part2() {
        val input = parseInput()
        val trees = mutableSetOf<Point>()
        var total = 0L
        for (r in input.indices) {
            for (c in input[r].indices) {
                if (input[r][c] == '#') {
                    val point = Point(c, r)
                    total += findRotatedSquares(point, trees)
                    trees.add(point)
                }
            }
        }
        println(total)
    }

    part1()
    part2()
}