package de.earley.adventofcode2026.day6

import de.earley.adventofcode.BaseSolution
import de.earley.adventofcode.Point
import de.earley.adventofcode.grid
import de.earley.adventofcode.mapToList
import de.earley.adventofcode.toMutableGrid
import kotlin.math.sqrt

fun main() = Day6(
	Point(47,30),
	Point(29,59),
	Point(56,35),
	2026

).start()

class Day6(
	val lightOne : Point,
	val lightTwo : Point,
	val lightThree : Point,
	val target: Int
) : BaseSolution<List<Day6.Light>, Long, Point>() {

	override fun parseInput(input: Sequence<String>): List<Light> = input.mapToList {
		it.split("-", limit = 2).let { (id, connected) -> Light(id.toInt(), connected.split(',').map(String::toInt)) }
	}

	data class Light(val id: Int, val connectedTo: List<Int>)

	override fun partOne(data: List<Light>): Long {

		val totalData = totalData(data).toMutableMap()

		while (totalData.keys.size > 1) {
			// find all with less than four connections
			val edge = totalData.keys.filter {
				totalData.get(it)!!.size < 4
			}

			totalData.keys.removeAll(edge)
			totalData.replaceAll { _, connections ->
				connections.filter { it !in edge }
			}
		}

		return totalData.keys.single().toLong()
	}

	private fun totalData(data: List<Light>): Map<Int, List<Int>> {
		val ids = (data.map { it.id } + data.flatMap { it.connectedTo }).toSet()

		return ids.associateWith { id ->
			(data.find { it.id == id }?.connectedTo ?: emptyList()) + data.filter { id in it.connectedTo }.map { it.id }
		}
	}

	override fun partTwo(data: List<Light>): Point {
		val totalData = totalData(data)

		val firstCorner = totalData.asSequence().first { it.value.size == 2 }
		val firstRight = firstCorner.value.first()

		val size = sqrt(totalData.size.toDouble()).toInt()
		val grid = grid<Int?>(size, size) { null }.toMutableGrid()
		grid[0, 0] = firstCorner.key
		grid[1, 0] = firstRight

		// fill the top square
		val firstDown = firstCorner.value.find { it != firstRight }!!
		grid[0, 1] = firstDown
		grid[1, 1] = totalData[firstDown]!!.intersect(totalData[firstRight]!!.toSet()).find { it != firstCorner.key }

		// fill in each backwards "L". Very special solution.

		var currentPoint = Point(0, 2)
		var dir = Point(1, 0)
		while (true) {
			if (currentPoint.x == 0 && currentPoint.y >= size) {
				// the end
				break
			} else if (currentPoint.x == 0) {
				// left edge

				val idAbove = grid.get(currentPoint.x, currentPoint.y - 1)!!
				val idTwoAbove = grid.get(currentPoint.x, currentPoint.y - 2)
				val idTopRight = grid.get(currentPoint.x + 1, currentPoint.y - 1)!!
				val leftOver = totalData.get(idAbove)!!.find { it != idTwoAbove && it != idTopRight }!!

				grid[currentPoint] = leftOver
				dir = Point(1, 0)
				currentPoint += dir
			} else if (currentPoint.y == 0) {
				// top edge
				val idLeft = grid.get(currentPoint.x - 1, currentPoint.y)!!
				val idTwoLeft = grid.get(currentPoint.x - 2, currentPoint.y)
				val idBottomLeft = grid.get(currentPoint.x - 1, currentPoint.y + 1)!!
				val leftOver = totalData.get(idLeft)!!.find { it != idTwoLeft && it != idBottomLeft }!!

				grid[currentPoint] = leftOver
				dir = Point(0, 1)
				currentPoint += dir
			} else if (grid[currentPoint.x - 1, currentPoint.y] != null && grid[currentPoint.x, currentPoint.y - 1] != null) {
				// we have above and to the left

				val above = grid[currentPoint.x, currentPoint.y - 1]!!
				val left = grid[currentPoint.x - 1, currentPoint.y]!!
				val diag = grid[currentPoint.x - 1, currentPoint.y - 1]!!

				val here = (totalData[above]!!.intersect(totalData[left]!!.toSet()).find { it != diag })!!
				grid[currentPoint] = here

				currentPoint += dir
			} else if (grid[currentPoint.x - 1, currentPoint.y] != null) {
				// reached corner for later
				currentPoint = Point(currentPoint.x, 0)
				dir = Point(0, 1)
			} else {
				// end of "L"
				currentPoint = Point(0, currentPoint.y)
				dir = Point(1, 0)
			}
		}


		val actualOne = grid.pointValues().find { it.value == 1 }!!.point
		val actualTwo = grid.pointValues().find { it.value == 2 }!!.point
		val actualThree = grid.pointValues().find { it.value == 3 }!!.point
		val targetPoint = grid.pointValues().find { it.value == target }!!.point


		val diffOne = actualTwo - actualOne
		val diffTwo = actualThree - actualOne
		val diffTargetOne = targetPoint - actualOne

		val diffActualOne = lightTwo - lightOne
		val diffActualTwo = lightThree - lightOne

		// Solve diffTargetOne = alpha * diffOne + beta * diffTwo
		val det = diffOne.x * diffTwo.y - diffOne.y * diffTwo.x
		val alpha = diffTargetOne.x * diffTwo.y - diffTargetOne.y * diffTwo.x
		val beta = diffOne.x * diffTargetOne.y - diffOne.y * diffTargetOne.x

		val finalX = lightOne.x + (alpha * diffActualOne.x + beta * diffActualTwo.x) / det
		val finalY = lightOne.y + (alpha * diffActualOne.y + beta * diffActualTwo.y) / det

		return Point(finalX, finalY)
	}
}
