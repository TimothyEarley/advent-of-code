package de.earley.adventofcode2026.day3

import de.earley.adventofcode.BaseSolution
import de.earley.adventofcode.Grid
import de.earley.adventofcode.Point
import de.earley.adventofcode.toGrid

fun main() = Day3.start()

object Day3 : BaseSolution<Grid<Boolean>, Long, Long>() {

	override fun parseInput(input: Sequence<String>): Grid<Boolean> = input.toGrid { it == '#' }

	override fun partOne(data: Grid<Boolean>): Long = data.indices
		.filter { data[it] == true }
		.sumOf { topLeft ->
			(1..< data.width - topLeft.x).count { x ->
				otherCorners(topLeft, x, 0).all { data[it] == true }
			}.toLong()
		}

	override fun partTwo(data: Grid<Boolean>): Long = data.indices
		.filter { data[it] == true }
		.sumOf { topLeft ->
			(1..< data.width - topLeft.x).sumOf { x ->
				(0..< data.height - topLeft.y).count { y ->
					otherCorners(topLeft, x, y).all { data[it] == true }
				}.toLong()
			}
		}

	private fun otherCorners(p: Point, width: Int, height: Int): List<Point> = listOf(
		Point(p.x + width, p.y + height), // top right
		Point(p.x - height, p.y + width), // bottom left
		Point(p.x - height + width, p.y + width + height) // bottom right
	)

}
