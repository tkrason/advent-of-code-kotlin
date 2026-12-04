package com.tkrason.aoc.solutions.y2026

import com.tkrason.aoc.AocDays
import com.tkrason.aoc.Solution
import com.tkrason.aoc.util.getLogger
import org.slf4j.Logger

class Day4 : Solution {
	override val day: AocDays = AocDays.Y2026_DAY_4
	override val logger: Logger = getLogger()

	private val WILDCARD = '?'

	private fun determineSize(label: String): Int {
		val smallestSize = generateSequence(seed = 1) { labelSize ->
			if (labelSize == label.length) return@generateSequence null

			// we will return null, terminate the sequence if this labelSize will print correctly
			// this return for example [??,??,?] for input ????? and label size 2
			val regions = label.windowed(size = labelSize, step = labelSize, partialWindows = true)
			val label = regions[0]

			val regionsToTest = regions.drop(1) // we don't have to test the first label
			assert(regionsToTest.isNotEmpty()) // sanity check

			// start the label test, keeping wildcards for as long as possible
			// as soon as wildcard will have to commit to a letter, we will start passing down that
			// example -> label a?? testing against ab? will get converted to ab?
			regionsToTest.fold(label) { label, testAgainstLabel ->
				// if the test against label is shorter, we test only that short region
				val coercedLabel = label.take(testAgainstLabel.length)

				// testing "abc" vs "a?c" for example produces
				// [(a,a), (b,?), (c,c)]
				val pairs = coercedLabel.zip(testAgainstLabel) { labelChar, toTestChar ->
					labelChar to toTestChar
				}

				val matches = pairs.all { (labelChar, toTestChar) ->
					if (toTestChar == WILDCARD) return@all true
					if (labelChar == WILDCARD) return@all true
					labelChar == toTestChar
				}

				if(!matches) {
					// logger.warn("Label of size $labelSize can't be because: [$coercedLabel vs $testAgainstLabel]")
					return@generateSequence labelSize + 1
				}

				val newLabel = label.zip(testAgainstLabel) { a, b ->
					if(a == WILDCARD) return@zip b
					if(b == WILDCARD) return@zip a
					assert(a == b) // sanity
					return@zip a
				}
					.joinToString("")

				// logger.info("[$coercedLabel vs $testAgainstLabel] -> result match: $matches producing label: $newLabel")
				newLabel
			}

			// if label test passed, we are done
			return@generateSequence null
		}
			.last()

		return smallestSize
	}

	override fun solvePart1(input: String) {
		val sum = input
			.lines()
			.sumOf { label -> determineSize(label = label) }

		logger.info(sum.toString())
	}

	override fun solvePart2(input: String) {
		val longLabel = input.replace("\n", "")

		// Printer goes brrrrrrr
		val size = determineSize(label = longLabel)

		logger.info(size.toString())
	}
}