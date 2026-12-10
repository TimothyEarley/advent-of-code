package de.earley.adventofcode2026.day10

import de.earley.adventofcode.BaseSolution
import de.earley.adventofcode.Direction
import de.earley.adventofcode.Grid
import de.earley.adventofcode.Point
import de.earley.adventofcode.generalAStar
import de.earley.adventofcode.generalAStarNode
import de.earley.adventofcode.manhattanDistanceTo
import de.earley.adventofcode.neighbours
import de.earley.adventofcode.split
import de.earley.adventofcode.toGrid

fun main() = Day10.start()

object Day10 : BaseSolution<List<Grid<Day10.State>>, Long, Long>() {

	override fun parseInput(input: Sequence<String>): List<Grid<State>> = input.toList()
		.split(String::isBlank)
		.map { map ->
			map.toGrid { when (it) {
				'.' -> State.Path
				'#' -> State.Crystal
				'@' -> State.Robot
				'S' -> State.Shelter
				else -> error("")
			} }
		}

	enum class State {
		Path, Crystal, Robot, Shelter
	}

	data class Robot(
		val position: Point,
		val active: Boolean
	)

	override fun partOne(data: List<Grid<State>>): Long = data.map { map ->

		val start = map.pointValues().filter { it.value == State.Robot }.map { Robot(it.point, true) }.toList()
		val shelters = map.pointValues().filter { it.value == State.Shelter }.map { it.point }.toSet()

		generalAStarNode(
			from = start,
			goal = { shelters.containsAll(it.map(Robot::position)) },
			heuristic = { it.sumOf { robot -> if (!robot.active) 0 else shelters.minOf { shelter -> singlePathLength(map, robot.position, shelter) } } },
			neighbours = {
				val possibleInstructions : List<List<Direction?>> = this.map { robot ->
					if (!robot.active || map[robot.position] == State.Shelter) listOf(null)
					else Direction.entries.filter { dir ->
						val content = map[robot.position + dir.point]
						content == State.Path || content == State.Robot || content == State.Shelter
					}
				}

				val possibleCombinations = possibleInstructions.combinations()

				possibleCombinations
					.asSequence()
					.mapNotNull { instructions ->
						val newPositions = this.mapIndexed { index, robot ->
							robot.position + (instructions[index]?.point ?: Point(0, 0))
						}

						if (newPositions.size != newPositions.toSet().size) {
							null
						} else {
							newPositions.mapIndexed { index, point ->
								Robot(point, instructions[index] != null)
							} to instructions.count { it != null }
						}
					}
			}
		).first().also {
			println("${it.cost}: ${it.toPath()}")
		}.cost
	}.fold(1L, Long::times)

	private fun <T> List<List<T>>.combinations(): List<List<T>> {
		if (isEmpty()) return listOf(emptyList())
		val heads = first()
		val tails = drop(1)
		return heads.flatMap { head ->
			tails.combinations().map { listOf(head) + it }
		}
	}

	private fun singlePathLength(map: Grid<State>, from: Point, to: Point): Int = generalAStar(
		from = from,
		goal = { it == to },
		heuristic = { it.manhattanDistanceTo(to) },
		neighbours = {
			neighbours()
				.filter {
					map[it] in listOf(State.Path, State.Shelter, State.Robot)
				}
				.map {
					it to 1
				}
		}
	) ?: Int.MAX_VALUE

	override fun partTwo(data: List<Grid<State>>): Long = data.map { map ->

		val start = map.pointValues().filter { it.value == State.Robot }.map { it.point }.toList()
		val shelters = map.pointValues().filter { it.value == State.Shelter }.map { it.point }.toSet()

		generalAStarNode(
			from = start,
			goal = { shelters.containsAll(it) },
			heuristic = { it.maxOf { robot -> shelters.minOf { shelter -> singlePathLength(map, robot, shelter) } } },
			neighbours = {
				Direction.entries
					.asSequence()
					.mapNotNull { instruction ->
						val newPositions = this.map { robot ->
							val next = robot + instruction.point
							if (map[next] in listOf(State.Path, State.Robot, State.Shelter)) next else robot
						}

						if (newPositions.size != newPositions.toSet().size) {
							null
						} else {
							newPositions to 1
						}
					}
			}
		).first().also {
			println("${it.cost}: ${it.toPath()}")
		}.cost
	}.fold(1L, Long::times)

}
