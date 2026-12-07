package de.earley.adventofcode2026.day7

import com.microsoft.z3.Context
import com.microsoft.z3.Status
import de.earley.adventofcode.BaseSolution
import de.earley.adventofcode.Point
import de.earley.adventofcode.div
import de.earley.adventofcode.eq
import de.earley.adventofcode.get
import de.earley.adventofcode.plus
import de.earley.adventofcode.real

fun main() = Day7.start()

object Day7 : BaseSolution<Map<String, List<Day7.Instruction>>, Point, Point>() {

	override fun parseInput(input: Sequence<String>): Map<String, List<Instruction>> =
		input.groupBy({ it.substringBefore(" is ") }) {
			val instruction = it.substringAfter(" is ")

			when {
				instruction.contains("at") -> At(Point.parse(instruction.substringAfter("at ")))
				instruction.contains("between") -> Between(
					instruction.substringAfter("between ").substringBefore(" and"), instruction.substringAfter(" and ")
				)

				instruction.contains("from") -> From(
					instruction.substringAfter("from "),
					Point.parse(instruction.substringBefore("from "))
				)

				else -> error("Invalid Instruction: $instruction")
			}
		}

	sealed interface Instruction
	data class At(val location: Point) : Instruction
	data class From(val reference: String, val offset: Point) : Instruction
	data class Between(val a: String, val b: String) : Instruction

	override fun partOne(data: Map<String, List<Instruction>>): Point = location("SHOVEL", data, emptyList())!!

	val cache: MutableMap<String, Point> = mutableMapOf()
	private fun location(of: String, data: Map<String, List<Instruction>>, path: List<String>): Point? {
		if (cache.containsKey(of)) cache.getValue(of)

		if (path.contains(of)) {
			return null
		}
		val newPath = path + of

		val instructions = data[of] ?: return null

		for (instruction in instructions) {
			val result = when (instruction) {
				is At -> instruction.location
				is Between -> location(instruction.a, data, newPath)?.let { a ->
					location(instruction.b, data, newPath)?.let { b ->
						(a + b) / 2
					}
				}

				is From -> location(instruction.reference, data, newPath)?.let { ref ->
					ref + instruction.offset
				}
			}
			if (result != null) {
				cache.putIfAbsent(of, result)
				return result
			}
		}
		println("Could not find $of")
		return null
	}

	private val String.x: String get() = this + "_x"
	private val String.y: String get() = this + "_y"

	@Suppress("SameParameterValue")
	private fun z3(of: String, data: Map<String, List<Instruction>>): Point? {
		with (Context()) {
			val solver = mkSolver()
			val targetX = mkRealConst(of.x)
			val targetY = mkRealConst(of.y)

			data.forEach { (key, value) ->
				val keyExprX = mkRealConst(key.x)
				val keyExprY = mkRealConst(key.y)
				value.forEach { instruction ->
					when (instruction) {
						is At -> {
							solver.add(keyExprX eq instruction.location.x.toLong().real)
							solver.add(keyExprY eq instruction.location.y.toLong().real)
						}
						is Between -> {
							solver.add(keyExprX eq (mkRealConst(instruction.a.x) + mkRealConst(instruction.b.x)) / 2L.real)
							solver.add(keyExprY eq (mkRealConst(instruction.a.y) + mkRealConst(instruction.b.y)) / 2L.real)
						}
						is From -> {
							solver.add(keyExprX eq (mkRealConst(instruction.reference.x)) + instruction.offset.x.toLong().real)
							solver.add(keyExprY eq (mkRealConst(instruction.reference.y)) + instruction.offset.y.toLong().real)
						}
					}
				}
			}
			return when (solver.check()) {
				Status.UNSATISFIABLE -> error("UNSAT")
				Status.UNKNOWN -> error("UNKNOWN")
				Status.SATISFIABLE -> {
					Point(solver.model[targetX].toInt(), solver.model[targetY].toInt())
				}
			}
		}
	}

	override fun partTwo(data: Map<String, List<Instruction>>): Point = z3("X", data)!!

}
