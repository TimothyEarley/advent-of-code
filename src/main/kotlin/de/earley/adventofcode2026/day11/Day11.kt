package de.earley.adventofcode2026.day11

import de.earley.adventofcode.BaseSolution
import de.earley.adventofcode.mapToList

fun main() = Day11.start()

object Day11 : BaseSolution<List<Day11.Instruction>, Long, Long>() {

	override fun parseInput(input: Sequence<String>): List<Instruction> = input.mapToList {
		val rhs = it.substringAfter("acc = ")
		val condition = if (rhs.contains("if")) {
			if (rhs.contains("<")) {
				LessThan(rhs.substringAfter("< ").toLong())
			} else {
				GreaterThan(rhs.substringAfter("> ").toLong())
			}
		} else null
		if (rhs.startsWith("acc")) {
			Add(rhs.substringAfter("acc + ").substringBefore(" ").toLong(), condition)
		} else {
			Subtract(rhs.substringBefore(" - acc").toLong(), condition)
		}
	}

	sealed interface Instruction
	data class Add(val value: Long, val condition: Condition?) : Instruction
	data class Subtract(val value: Long, val condition: Condition?) : Instruction

	sealed interface Condition
	data class LessThan(val value: Long) : Condition
	data class GreaterThan(val value: Long) : Condition

	fun Condition?.matches(value: Long) = if (this == null) true else when (this) {
		is GreaterThan -> value > this.value
		is LessThan -> value < this.value
	}

	override fun partOne(data: List<Instruction>): Long = data.fold(2026) { acc, instruction ->
		when (instruction) {
			is Add -> if (instruction.condition.matches(acc)) acc + instruction.value else acc
			is Subtract -> if (instruction.condition.matches(acc)) instruction.value - acc else acc
		}
	}

	override fun partTwo(data: List<Instruction>): Long = data.reversed().fold(listOf(2026L .. 2026L)) { accs, instruction ->
		when (instruction) {
			is Add -> accs.flatMap<LongRange, LongRange> { accRange ->
				// acc = prevAcc + X if cond
				val prevAccStart = accRange.first - instruction.value
				val prevAccEnd = accRange.last - instruction.value

				if (instruction.condition == null) {
					listOf(prevAccStart .. prevAccEnd)
				} else {
					val condition = instruction.condition
					val conditionPrev = conditionRange(condition, prevAccStart, prevAccEnd)
					val conditionCurrent = conditionRangeInvert(condition, accRange.first, accRange.last)

					conditionPrev + conditionCurrent
				}
			}

			is Subtract ->
				accs.flatMap { accRange ->
					// acc = X - prevAcc if cond
					val prevAccStart = instruction.value - accRange.last
					val prevAccEnd = instruction.value - accRange.first

					if (instruction.condition == null) {
						listOf(prevAccStart .. prevAccEnd)
					} else {
						val condition = instruction.condition
						val conditionPrev = conditionRange(condition, prevAccStart, prevAccEnd)
						val conditionCurrent = conditionRangeInvert(condition, accRange.first, accRange.last)

						conditionPrev + conditionCurrent
					}
				}
		}.merge()
	}.sumOf { it.last - it.first + 1 }

	private fun conditionRange(
		condition: Condition,
		prevAccStart: Long,
		prevAccEnd: Long
	): List<LongRange> = when (condition) {
		is LessThan -> when {
			condition.value < prevAccStart -> emptyList()
			condition.value > prevAccEnd -> listOf(prevAccStart..prevAccEnd)
			else -> listOf(prevAccStart..< condition.value)
		}

		is GreaterThan -> when {
			condition.value < prevAccStart -> listOf(prevAccStart..prevAccEnd)
			condition.value > prevAccEnd -> emptyList()
			else -> listOf(condition.value + 1..prevAccEnd)
		}
	}

	private fun conditionRangeInvert(
		condition: Condition,
		start: Long,
		end: Long
	): List<LongRange> = when (condition) {
		is LessThan -> when {
			condition.value < start -> listOf(start..end)
			condition.value > end -> emptyList()
			else -> listOf(condition.value .. end)
		}
		is GreaterThan -> when {
			condition.value < start -> emptyList()
			condition.value > end -> listOf(start .. end)
			else -> listOf(start .. condition.value)
		}
	}

}

private fun List<LongRange>.merge(): List<LongRange> {
	val sorted = sortedBy { it.first }

	val merged = mutableListOf<LongRange>()
	var currentStart = sorted.first().first
	var currentEnd = sorted.first().last
	val tail = sorted.drop(1)

	for (range in tail) {
		if (range.first <= currentEnd + 1) {
			currentEnd = range.last
		} else {
			merged.add(currentStart..currentEnd)
			currentStart = range.first
			currentEnd = range.last
		}
	}
	merged.add(currentStart..currentEnd)

	return merged
}
