package aoc2026

import util.Point
import java.io.File

fun main() {

    fun parseInput(): MutableMap<Int, MutableSet<Int>> {
        return File("input.txt").readLines().associate { line ->
            val idString = line.takeWhile { it != '-' }
            val id = idString.toInt()
            val neighbors = line.drop(idString.length + 1).split(",").map { it.toInt() }
            id to neighbors.toMutableSet()
        }.toMutableMap()
    }

    fun expandConnections(nodes: MutableMap<Int, MutableSet<Int>>) {
        val ids = nodes.keys.toList() // defensive copy
        for (id in ids) {
            val neighbors = nodes[id] ?: emptySet()
            for (id2 in neighbors) {
                val neighbors2 = nodes.getOrPut(id2) { mutableSetOf() }
                neighbors2.add(id)
            }
        }
    }

    fun findCornerNodes(nodes: Map<Int, Set<Int>>): List<Int> {
        return nodes.entries.filter { it.value.size == 2 }.map { it.key }
    }

    fun shortestPath(src: Int, dst: Int, nodes: Map<Int, Set<Int>>): List<Int> {
        val q = ArrayDeque<Pair<Int, List<Int>>>()
        val seen = mutableSetOf<Int>()
        q.add(src to listOf(src))
        while (q.isNotEmpty()) {
            val (id, path) = q.removeFirst()
            if (id == dst) {
                return path
            }
            if (id in seen) continue
            seen.add(id)
            val neighbors = nodes[id]?.filter { it !in seen } ?: emptyList()
            neighbors.forEach { nextId ->
                val newPath = path + nextId
                q.addLast(nextId to newPath)
            }
        }
        return emptyList()
    }

    fun part1() {
        val nodes = parseInput()
        expandConnections(nodes)
        val corners = findCornerNodes(nodes)

        val path1 = shortestPath(corners[0], corners[1], nodes)
        val path2 = shortestPath(corners[0], corners[2], nodes)
        val (edge1, edge2) = if (path1.size < path2.size) {
            val path3 = shortestPath(corners[2], corners[3], nodes)
            path1 to path3
        } else {
            val path3 = shortestPath(corners[1], corners[3], nodes)
            path2 to path3
        }
        val mid1 = edge1[edge1.size/2]
        val mid2 = edge2[edge2.size/2]

        val finalPath = shortestPath(mid1, mid2, nodes)
        val center = finalPath[finalPath.size/2]

        println(center)
    }

    fun rotate(v: Point, quarters: Int): Point {
        return when (quarters % 4) {
            0 -> v
            1 -> Point(v.y, -v.x)
            2 -> Point(-v.x, -v.y)
            3 -> Point(-v.y, v.x)
            else -> throw Exception("bad rotation")
        }
    }

    fun part2() {
        val knownCoords = mapOf(
            1 to Point(47, 30),
            2 to Point(29, 59),
            3 to Point(56, 35)
        )
        val knownIds = knownCoords.keys

        val nodes = parseInput()
        expandConnections(nodes)
        val corners = findCornerNodes(nodes)

        val edges = listOf(
            shortestPath(corners[0], corners[1], nodes),
            shortestPath(corners[0], corners[2], nodes),
            shortestPath(corners[0], corners[3], nodes),
        ).sortedBy { it.size }

        val edgeLength = edges[0].size
        val center = Point(edgeLength/2, edgeLength/2)

        val coords = mutableMapOf<Int, Point>()
        for (i in edges[0].indices) {
            coords[edges[0][i]] = Point(i, 0)
        }

        // assign initial coordinates
        var lastEdge = edges[0]
        for (i in 1 until edgeLength) {
            val newStart = nodes[lastEdge.first()]?.first { it !in coords }!!
            val newStop = nodes[lastEdge.last()]?.first { it !in coords }!!
            val nextEdge = shortestPath(newStart, newStop, nodes)
            for (j in 0 until nextEdge.size) {
                coords[nextEdge[j]] = Point(j, i)
            }
            lastEdge = nextEdge
        }

        val expectedDeltas = listOf(
            knownCoords[3]!! - knownCoords[2]!!,
            knownCoords[3]!! - knownCoords[1]!!,
            knownCoords[2]!! - knownCoords[1]!!,
        )

        for (flipX in listOf(false, true)) {
            for (r in 0 until 3) {
                val newCoords = knownIds.associateWith {
                    (rotate(coords[it]!! - center, r) + center).let { c ->
                        if (flipX) Point(c.y, c.x) else c
                    }
                }

                val deltas = listOf(
                    newCoords[3]!! - newCoords[2]!!,
                    newCoords[3]!! - newCoords[1]!!,
                    newCoords[2]!! - newCoords[1]!!,
                )
                if (deltas == expectedDeltas) {
                    // offset
                    val offset = newCoords[1]!! - knownCoords[1]!!
                    val target = coords[2026]!!.let {
                        rotate(it - center, r) + center
                    }.let {
                        if (flipX) Point(it.y, it.x) else it
                    }
                    println(target - offset)
                    return
                }
            }
        }
        println("not found!")
    }

    part1()
    part2()
}