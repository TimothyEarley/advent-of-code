package de.earley.adventofcode2026.day1

import de.earley.adventofcode.BaseSolution
import de.earley.adventofcode.mapToList

fun main() = Day1.start()

object Day1 : BaseSolution<List<Int>, Long, Long>() {

	override fun parseInput(input: Sequence<String>): List<Int> = input.mapToList { it.toInt() }

	override fun partOne(data: List<Int>): Long = data
		.groupingBy { it }
		.eachCount()
		.toList()
		.sortedByDescending { it.second }
		.take(3)
		.fold(1L) { acc, i -> acc * i.first }

	override fun partTwo(data: List<Int>): Long = data
		.groupingBy { it }
		.eachCount()
		.toList()
		.sortedBy { it.second }
		.take(3)
		.fold(1L) { acc, i -> acc * i.first }

}
