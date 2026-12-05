package com.tkrason.aoc.solutions.y2024

import com.tkrason.aoc.AocDays
import com.tkrason.aoc.Solution
import com.tkrason.aoc.util.getLogger
import org.slf4j.Logger

class Day2 : Solution {
	override val day: AocDays = AocDays.Y2024_DAY_2
	override val logger: Logger = getLogger()

	private fun List<Long>.areSafe(): Boolean {
		val first = this[0]
		val second = this[1]

		// must either decrease, or increase
		if (first == second) return false

		val isIncreasing = first < second

		val pairs = this.zipWithNext()

		return pairs.all { (first, second) ->
			val safeRange = when (isIncreasing) {
				true -> first + 1..first + 3
				false -> first - 3..first - 1
			}

			second in safeRange
		}
	}

	override fun solvePart1(input: String) {
		val levels = input
			.lines()
			.map { input -> input.split(" ").map { it.toLong() } }

		val safeCount = levels.count { levels -> levels.areSafe() }

		logger.info("$safeCount")
	}

	override fun solvePart2(input: String) {
		val levels = input
			.lines()
			.map { input -> input.split(" ").map { it.toLong() } }

		val safeCount = levels.count { levels ->
			val isSafe = levels.areSafe()
			if (isSafe) return@count true

			// not the nicest but works :D
			(0..levels.size - 1).any { dampeningIndex ->
				levels
					.mapIndexedNotNull { index, n -> if (index == dampeningIndex) return@mapIndexedNotNull null else n }
					.areSafe()
			}
		}

		logger.info("$safeCount")
	}
}