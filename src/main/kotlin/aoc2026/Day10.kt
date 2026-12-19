package aoc2026

import util.Direction
import util.Point
import util.findPoints
import util.get
import util.move
import util.product
import util.split
import java.io.File
import java.util.PriorityQueue

fun main() {

    data class Region(
        val robots: MutableSet<Point>,
        val shelters: MutableSet<Point>,
        val grid: List<String>
    )

    class Input(
        val regions: List<Region>
    )

    data class State(
        val pos: Point,
        val robot: Int,
        val steps: Int
    )

    fun parseInput(): Input {
        val regions =  File("input.txt").readLines().split { it.isEmpty() }
            .map { chunk ->
                val shelters = chunk.findPoints { it == 'S' }.toMutableSet()
                val robots = chunk.findPoints { it == '@' }.toMutableSet()
                val grid = chunk.filter { it.isNotBlank() }.map { it.replace('@', '.') }
                Region(robots, shelters, grid)
            }
        return Input(regions)
    }

    fun bfs(region: Region): Long {
        val shelteredRobots = mutableListOf<Int>()
        val minSteps = mutableListOf<Long>()
        val q = ArrayDeque<State>()
        val seen = mutableSetOf<Point>()
        q.addAll(region.robots.mapIndexed { id, pos -> State(pos, id, 0) })
        while (q.isNotEmpty()) {
            val (pos, id, steps) = q.removeFirst()
            if (id in shelteredRobots) continue
            if (pos in region.shelters) {
                shelteredRobots.add(id)
                minSteps.add(steps.toLong())
                if (shelteredRobots.size == region.shelters.size) break
            }
            if (pos in seen) continue
            seen.add(pos)

            val nextStates = pos.cardinalNeighbors().filter {
                it !in seen && region.grid[it] != '#'
            }.map {
                State(it, id, steps + 1)
            }

            q.addAll(nextStates)
        }
        return minSteps.sum()
    }

    val input = parseInput()

    fun part1() {
        val total = input.regions.map {
            bfs(it)
        }.product()
        println(total)
    }

    fun minDistFromShelter(region: Region): Map<Point, Int> {
        val minDist = mutableMapOf<Point, Int>()
        val q = ArrayDeque<State>()
        q.addAll(region.shelters.mapIndexed { id, pos -> State(pos, id, 0) })
        while (q.isNotEmpty()) {
            val (pos, id, steps) = q.removeFirst()
            if (pos in minDist) continue
            minDist[pos] = steps

            val nextStates = pos.cardinalNeighbors().filter {
                it !in minDist && region.grid[it] != '#'
            }.map {
                State(it, id, steps + 1)
            }

            q.addAll(nextStates)
        }
        return minDist
    }

    data class MultiState(
        val points: List<Point>,
        val steps: Int
    )

    fun minStepsBroadcastMode(
        region: Region
    ): Int {
        val minDists = minDistFromShelter(region)
        val seen = mutableSetOf<List<Point>>()

        fun costEstimate(state: MultiState): Int {
            return state.steps + state.points.maxOf { minDists[it]!! }
        }

        val initialState = MultiState(region.robots.toList(), 0)
        val q = PriorityQueue<MultiState>(compareBy { costEstimate(it) })
        q.add(initialState)
        while (q.isNotEmpty()) {
            val (points, steps) = q.remove()
            if (points.all { it in region.shelters }) {
                return steps
            }
            if (points in seen) continue
            seen.add(points)

            val neighbors = Direction.entries.mapNotNull { dir ->
                val newPoints = points.map { p ->
                    val newPos = p.move(dir)
                    val tile = region.grid[newPos]
                    if (tile == '#') p else newPos
                }
                if (newPoints in seen) null else MultiState(newPoints, steps + 1)
            }
            q.addAll(neighbors)
        }
        error("goal not found")
    }

    fun part2() {
        val total = input.regions.map {
            minStepsBroadcastMode(it)
        }.product()
        println(total)
    }

    part1()
    part2()
}