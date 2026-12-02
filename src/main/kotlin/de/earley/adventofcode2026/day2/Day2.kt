package de.earley.adventofcode2026.day2

import de.earley.adventofcode.BaseSolution

fun main() = Day2.start()

object Day2 : BaseSolution<List<Int>, Long, Long>() {

	override fun parseInput(input: Sequence<String>): List<Int> = input.toList().first().map {
		when (it) {
			'r' -> 0
			'o' -> 1
			'y' -> 2
			'g' -> 3
			'b' -> 4
			'v' -> 5
			else -> error("Not a valid instruction: $it")
		}
	}

	override fun partOne(data: List<Int>): Long = data.fold(0L) { acc, char ->
		acc + advanceBy(acc, char)
	}

	override fun partTwo(data: List<Int>): Long {
		val leftOver = Array(6) { 0 }
		data.forEach { leftOver[it]++ }

		var current = 0L
		repeat(data.size) {
			val [instruction, advance] = (0..5).map { i ->
				i to if (leftOver[i] > 0) advanceBy(current, i) else 0
			}.maxBy { it.second }
			leftOver[instruction]--
			current += advance
		}
		return current
	}

	private fun advanceBy(current: Long, target: Int): Int {
		val currentMod = current.mod(6)
		val adjustment = if (currentMod < target) 0 else 6
		return target - currentMod + adjustment
	}

}
