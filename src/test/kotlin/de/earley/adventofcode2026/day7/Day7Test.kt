package de.earley.adventofcode2026.day7

import de.earley.adventofcode.Point
import de.earley.adventofcode.testDay
import io.kotest.core.spec.style.WordSpec

class Day7Test : WordSpec({
	include(testDay(Day7, Point(10185, 13797), Point(10605,13706)))
})
