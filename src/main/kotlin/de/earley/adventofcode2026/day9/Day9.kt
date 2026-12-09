package de.earley.adventofcode2026.day9

import de.earley.adventofcode.BaseSolution
import de.earley.adventofcode.Direction
import de.earley.adventofcode.Grid
import de.earley.adventofcode.Point
import de.earley.adventofcode.neighbours
import de.earley.adventofcode.toGrid
import de.earley.adventofcode.toMutableGrid

fun main() = Day9.start()

object Day9 : BaseSolution<Grid<Day9.Shape>, Long, Long>() {

	override fun parseInput(input: Sequence<String>): Grid<Shape> = input.toGrid {
		when (it) {
			'#' -> Shape.Obstruction
			'.' -> Shape.Damaged
			'|' -> Shape.Vertical
			'-' -> Shape.Horizontal
			'F' -> Shape.RightDown
			'7' -> Shape.LeftDown
			'L' -> Shape.UpRight
			'J' -> Shape.UpLeft
			else -> error("Input is unexpected '$it'")
		}
	}

	data class Data(
		val grid: Grid<Shape>,
		val damaged: Set<Point>,
		val options: Map<Point, Options>
	)

	enum class Shape {
		Obstruction, Damaged,
		Vertical, Horizontal,
		RightDown, LeftDown,
		UpRight, UpLeft
	}

	private fun Shape.neighbours(): List<Direction> = when (this) {
		Shape.Obstruction -> emptyList()
		Shape.Damaged -> emptyList()
		Shape.Vertical -> listOf(Direction.Up, Direction.Down)
		Shape.Horizontal -> listOf(Direction.Left, Direction.Right)
		Shape.RightDown -> listOf(Direction.Right, Direction.Down)
		Shape.LeftDown -> listOf(Direction.Left, Direction.Down)
		Shape.UpRight -> listOf(Direction.Up, Direction.Right)
		Shape.UpLeft -> listOf(Direction.Up, Direction.Left)
	}

	enum class Connection(val possible: Boolean) {
		Can(true), Cannot(false), Must(true)
	}

	data class Options(
		val up: Connection,
		val down: Connection,
		val left: Connection,
		val right: Connection,
	) {
		fun countMust() =
			listOf(up, down, left, right).count { it == Connection.Must }

		fun countCan() =
			listOf(up, down, left, right).count { it == Connection.Can || it == Connection.Must }

		fun shape(): Shape =
			if (countMust() == 2) {
				when {
					up == Connection.Must && down == Connection.Must -> Shape.Vertical
					up == Connection.Must && right == Connection.Must -> Shape.UpRight
					up == Connection.Must && left == Connection.Must -> Shape.UpLeft
					right == Connection.Must && down == Connection.Must -> Shape.RightDown
					right == Connection.Must && left == Connection.Must -> Shape.Horizontal
					down == Connection.Must && left == Connection.Must -> Shape.LeftDown
					else -> error("No shape possible")
				}
			} else {
				when {
					up.possible && down.possible -> Shape.Vertical
					up.possible && right.possible -> Shape.UpRight
					up.possible && left.possible -> Shape.UpLeft
					right.possible && down.possible -> Shape.RightDown
					right.possible && left.possible -> Shape.Horizontal
					down.possible && left.possible -> Shape.LeftDown
					else -> error("No shape possible")
				}
			}

		fun impossible(): Boolean = countMust() > 2 || countCan() < 2
	}

	override fun partOne(data: Grid<Shape>): Long = inferPlacement(createData(data))!!.first.grid.printTime()

	private fun createData(grid: Grid<Shape>): Data {
		val damaged = grid.pointValues()
			.mapNotNull { if (it.value == Shape.Damaged) it.point else null }.toSet()
		val options = damaged.associateWith {
			createOptions(grid, it)
		}

		return Data(grid, damaged, options)
	}

	private fun inferPlacement(data: Data): Pair<Data, Set<Point>>? {
		val openDamaged = data.damaged.toMutableSet()
		val options = data.options.toMutableMap()
		val deducedGrid = data.grid.toMutableGrid()

		val touched = mutableSetOf<Point>()

		while (true) {
			val next = openDamaged.firstOrNull {
				options[it]?.countMust() == 2 || options[it]?.countCan() == 2
			}
			if (next == null) break

			openDamaged.remove(next)
			touched.add(next)
			deducedGrid[next] = options[next]!!.shape()


			next.neighbours(diagonal = false)
				.filter { deducedGrid[it] == Shape.Damaged }
				.forEach {
					val o = createOptions(deducedGrid, it)
					if (o.impossible()) {
						return null
					}
					options[it] = o
				}
		}
		return Data(deducedGrid, openDamaged, options) to touched
	}

	private fun Grid<Shape>.printTime(): Long = pointValues().sumOf {
		val base = when (it.value) {
			Shape.Obstruction -> 0
			Shape.Damaged -> 0
			Shape.Vertical -> 2
			Shape.Horizontal -> 3
			Shape.RightDown -> 5
			Shape.LeftDown -> 7
			Shape.UpRight -> 11
			Shape.UpLeft -> 13
		}.toLong()

		val factor = 1 + it.point.x * 1000 + it.point.y

		base * factor
	}

	private fun createOptions(
		data: Grid<Shape>,
		point: Point
	): Options = Options(
		up = canConnect(data, point, Direction.Up),
		down = canConnect(data, point, Direction.Down),
		left = canConnect(data, point, Direction.Left),
		right = canConnect(data, point, Direction.Right)
	)

	private fun canConnect(data: Grid<Shape>, point: Point, dir: Direction): Connection {
		val adjacent = point + dir.point
		return when (data[adjacent]) {
			Shape.Obstruction -> Connection.Cannot
			Shape.Damaged -> Connection.Can
			Shape.Vertical -> if (dir == Direction.Up || dir == Direction.Down) Connection.Must else Connection.Cannot
			Shape.Horizontal -> if (dir == Direction.Left || dir == Direction.Right) Connection.Must else Connection.Cannot
			Shape.RightDown -> if (dir == Direction.Left || dir == Direction.Up) Connection.Must else Connection.Cannot
			Shape.LeftDown -> if (dir == Direction.Right || dir == Direction.Up) Connection.Must else Connection.Cannot
			Shape.UpRight -> if (dir == Direction.Left || dir == Direction.Down) Connection.Must else Connection.Cannot
			Shape.UpLeft -> if (dir == Direction.Right || dir == Direction.Down) Connection.Must else Connection.Cannot
			null -> Connection.Cannot
		}
	}

	override fun partTwo(data: Grid<Shape>): Long {
		val totalPathLength = data.pointValues().count {
			it.value != Shape.Obstruction
		}

		val data = inferPlacement(createData(data))!!
		return tryFill(data.first, totalPathLength)!!.grid.printTime()
	}

	private fun tryFill(data: Data, totalPathLength: Int): Data? {

		val next = data.damaged.firstOrNull { data.options[it]?.countMust() == 1 }
			?: data.damaged.firstOrNull { data.options[it]?.countCan() == 3 }
			?: data.damaged.firstOrNull() ?: return data

		val options = createOptions(data.grid, next)
		val toTry = mutableListOf<Shape>()

		when (options.countMust()) {
			0 -> {
				if (options.up.possible && options.right.possible) toTry += Shape.UpRight
				if (options.up.possible && options.down.possible) toTry += Shape.Vertical
				if (options.up.possible && options.left.possible) toTry += Shape.UpLeft
				if (options.right.possible && options.down.possible) toTry += Shape.RightDown
				if (options.right.possible && options.left.possible) toTry += Shape.Horizontal
				if (options.down.possible && options.left.possible) toTry += Shape.LeftDown
			}

			1 -> when {
				options.up == Connection.Must -> {
					if (options.right.possible) toTry += Shape.UpRight
					if (options.down.possible) toTry += Shape.Vertical
					if (options.left.possible) toTry += Shape.UpLeft
				}

				options.right == Connection.Must -> {
					if (options.up.possible) toTry += Shape.UpRight
					if (options.down.possible) toTry += Shape.RightDown
					if (options.left.possible) toTry += Shape.Horizontal
				}

				options.down == Connection.Must -> {
					if (options.right.possible) toTry += Shape.RightDown
					if (options.up.possible) toTry += Shape.Vertical
					if (options.left.possible) toTry += Shape.LeftDown
				}

				options.left == Connection.Must -> {
					if (options.right.possible) toTry += Shape.Horizontal
					if (options.down.possible) toTry += Shape.LeftDown
					if (options.up.possible) toTry += Shape.UpLeft
				}
			}

			else -> {
				// we have an impossible situation to fill
				return null
			}
		}

		tryShapes@ for (shape in toTry) {
			val newGrid = data.grid.toMutableGrid()
			val newOpen = data.damaged - next
			newGrid[next] = shape
			val newOptions = data.options.toMutableMap()
			next.neighbours()
				.filter { it in newOpen }
				.forEach {
					val o = createOptions(newGrid, it)
					if (o.impossible()) {
						continue@tryShapes
					}
					newOptions[it] = o
				}
			val [inferredData, touched] = inferPlacement(Data(newGrid, newOpen, newOptions))
				?: continue@tryShapes
			(touched + next).forEach {
				val length = loopLength(inferredData.grid, it)
				if (length != null && length != totalPathLength) {
					continue@tryShapes
				}
			}
			val result = tryFill(inferredData, totalPathLength)
			if (result != null) return result
		}

		return null
	}

	private fun loopLength(grid: Grid<Shape>, from: Point): Int? {
		var prev: Point? = null
		var current = from
		var sum = 0
		while (current != from || sum == 0) {
			val next = grid[current]!!
				.neighbours()
				.map { current + it.point }
				.firstOrNull {
					it != prev
				}
			if (next == null) return null
			prev = current
			current = next
			sum++
		}
		return sum
	}

}
