package de.earley.adventofcode2026.day6

import de.earley.adventofcode.Point
import de.earley.adventofcode.testDay
import io.kotest.core.spec.style.WordSpec

class Day6Test : WordSpec({
	include(testDay(Day6(
		Point(11,20),
		Point(10,22),
		Point(12,20),
		7
	), 6, Point(12,22)))
})
