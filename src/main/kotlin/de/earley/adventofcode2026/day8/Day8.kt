package de.earley.adventofcode2026.day8

import de.earley.adventofcode.BaseSolution
import kotlin.math.floor
import kotlin.math.sqrt

fun main() = Day8.start()

object Day8 : BaseSolution<Day8.Input, String, String>() {

	override fun parseInput(input: Sequence<String>): Input = input.toList().let { [seed, start, length] ->
		Input(
			seed = seed.substringAfter("Seed: "),
			start = start.substringAfter("Password start: ").toLong() - 1,
			length = length.substringAfter("Password length: ").toInt()
		)
	}

	data class Input(
		val seed: String,
		val start: Long,
		val length: Int
	)

	override fun partOne(data: Input): String = (0..<data.length).joinToString(separator = "") {
		getAt(data.start + it, data.seed).toString()
	}

	override fun partTwo(data: Input): String = partOne(data.copy(start = data.start + 100000000000000L))

	private fun getAt(index: Long, seed: String): Char {
		if (index < seed.length.toLong()) {
			return seed[index.toInt()]
		}

		// sssss12233344455555666666777777788888888999999999AAAAAAAAAABBBBBBBBBBB
		//          °                                                ^


		// a(n) = binomial(n+1,2) = n*(n+1)/2
		// find n such that a(n) + seed > index
		// so:
		// n * (n + 1) / 2 + seed > index
		// n^2 + n + 2seed > 2index
		// n^2 + n + 2(seed - index) > 0
		// n > -1/2 + sqrt(1/4 - 2*(seed - index))

		val above = -0.5 + sqrt(0.25 - 2 * (seed.length - index))

		val fromIteration = floor(above).toLong() + 1
		val previousIteration = fromIteration - 1
		val indexInIteration = index - seed.length - previousIteration * (previousIteration + 1) / 2

		val previousIndex = (fromIteration - 1 - indexInIteration) + previousIteration

		return getAt(previousIndex, seed)
	}

}
