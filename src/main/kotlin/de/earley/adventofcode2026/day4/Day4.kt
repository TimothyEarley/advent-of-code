package de.earley.adventofcode2026.day4

import de.earley.adventofcode.BaseSolution
import de.earley.adventofcode.mapToList

fun main() = Day4.start()

object Day4 : BaseSolution<List<List<Day4.BarcodeEntry?>>, Long, Long>() {

	override fun parseInput(input: Sequence<String>): List<List<BarcodeEntry?>> = input.mapToList { line ->
		line.map {
			when (it) {
				'r' -> BarcodeEntry.R
				'o' -> BarcodeEntry.O
				'y' -> BarcodeEntry.Y
				'g' -> BarcodeEntry.G
				'b' -> BarcodeEntry.B
				'v' -> BarcodeEntry.V
				'?' -> null
				else -> error("Unrecognized input: $it")
			}
		}
	}

	enum class BarcodeEntry {
		R, O, Y, G, B, V
	}

	override fun partOne(data: List<List<BarcodeEntry?>>): Long = data.sumOf { barcode ->
		(1..barcode.size).firstNotNullOf { prefixSize ->
			val prefix = barcode.take(prefixSize)
			val match = replaceAllUnknown(prefix, barcode, 0, prefixSize).any { prefixBarcode ->
				barcode.indices.all { i ->
					barcode[i] == null || barcode[i] == prefixBarcode[i.rem(prefixSize)]
				}
			}
			if (match) prefixSize.toLong() else null
		}
	}

	private fun replaceAllUnknown(prefix: List<BarcodeEntry?>, expected: List<BarcodeEntry?>, index : Int, prefixSize : Int): Sequence<List<BarcodeEntry>> {
		if (prefix.isEmpty()) return sequenceOf(listOf())
		val optionsToPickFrom : List<BarcodeEntry> = when (val first  = prefix.first()) {
			null -> {
				// step through the indices that this instruction would print and gather the set of things it need to print
				val mustMatch = mutableSetOf<BarcodeEntry>()
				var i = index + prefixSize
				while (i < expected.size) {
					expected[i]?.let(mustMatch::add)
					i += prefixSize
				}

				when (mustMatch.size) {
					0 -> BarcodeEntry.entries.toList() // no constraint, so all possible
					1 -> listOf(mustMatch.first()) // exact match
					else -> return sequenceOf() // no possible option for this ?: bail out
				}
			}
			else -> listOf(first)
		}

		return replaceAllUnknown(prefix.drop(1), expected, index + 1, prefixSize).flatMap { tail ->
			optionsToPickFrom.map {
				listOf(it) + tail
			}
		}
	}

	override fun partTwo(data: List<List<BarcodeEntry?>>): Long = partOne(listOf(data.flatten()))

}
