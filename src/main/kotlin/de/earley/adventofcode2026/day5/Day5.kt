package de.earley.adventofcode2026.day5

import de.earley.adventofcode.BaseSolution

fun main() = Day5.start()

object Day5 : BaseSolution<List<Day5.Instruction>, Long, Long>() {

	override fun parseInput(input: Sequence<String>): List<Instruction> = input.toList()
		.first().split(' ').filterNot { it.isBlank() }.map { ins ->
			val inside = ins.drop(1).dropLast(1)
			when {
				inside.startsWith("*") -> Mul(inside.drop(1).toInt())
				inside.startsWith("/") -> Div(inside.drop(1).toInt())
				inside.contains("->") -> Replace(
					inside.substringBefore("->").toInt().digitToChar(),
					inside.substringAfter("->").toInt().digitToChar()
				)

				inside == "oct" -> Oct
				inside == "bksp" -> Delete
				else -> Append(inside.toLong())
			}
		}

	sealed interface Instruction {
		fun click(state: Long): Long
	}

	data class Append(val value: Long) : Instruction {
		override fun toString(): String = "[$value]"
		override fun click(state: Long): Long =
			if (state == 0L) value else "$state${value}".toLong()
	}

	data class Mul(val value: Int) : Instruction {
		override fun toString(): String = "[*$value]"
		override fun click(state: Long): Long = state * value
	}

	data class Div(val value: Int) : Instruction {
		override fun toString(): String = "[/$value]"
		override fun click(state: Long): Long = state / value
	}

	data class Replace(val replace: Char, val with: Char) : Instruction {
		override fun toString(): String = "[$replace->$with]"
		override fun click(state: Long): Long = state.toString().replace(replace, with).toLong()
	}

	data object Oct : Instruction {
		override fun toString(): String = "[oct]"
		override fun click(state: Long): Long = state.toString(8).toLong()
	}

	data object Delete : Instruction {
		override fun toString(): String = "[bksp]"
		override fun click(state: Long): Long = when (state.toString().length) {
			0, 1 -> 0L
			else -> state.toString().dropLast(1).toLong()
		}
	}

	override fun partOne(data: List<Instruction>): Long =
		(0 .. 3).flatMap { choose(data, it) }.mapTo(mutableSetOf()) { instructions ->
			instructions.fold(0L) { state, instruction ->
				instruction.click(state)
			}
		}.sum()

	private fun choose(data: List<Instruction>, count: Int): Sequence<List<Instruction>> {
		if (count == 0) return sequenceOf(emptyList())

		return data.asSequence().flatMap { first ->
			choose(data, count - 1).map { rest ->
				rest + first
			}
		}
	}

	override fun partTwo(data: List<Instruction>): Long {
		val open = mutableSetOf(0L)
		val reached = mutableSetOf<Long>()

		while (open.isNotEmpty()) {
			val next = open.first()
			open.remove(next)
			reached.add(next)

			data.forEach { instruction ->
				val result = instruction.click(next)
				if (result <= 9999) {
					if (!reached.contains(result)) {
						open.add(result)
					}
				}
			}
		}

		return reached.sum()
	}
}
