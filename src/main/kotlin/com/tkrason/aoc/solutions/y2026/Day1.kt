package com.tkrason.aoc.solutions.y2026

import com.tkrason.aoc.AocDays
import com.tkrason.aoc.Solution
import com.tkrason.aoc.util.getLogger
import jdk.internal.org.jline.keymap.KeyMap.key
import org.slf4j.Logger

class Day1 : Solution {
	override val day: AocDays = AocDays.Y2026_DAY_1

	override val logger: Logger = getLogger()

	override fun solvePart1(input: String) {

		val result = input
			.lines()
			.groupBy { it }
			.mapValues { (_, values) -> values.size }
			.toList()
			.sortedByDescending { (_, occurrence) -> occurrence }
			.take(3)
			.map { (key, _) -> key }
			.fold(1) { acc, item -> acc * item.toInt() }

		logger.info(result.toString())
	}

	override fun solvePart2(input: String) {
		val result = input
			.lines()
			.groupBy { it }
			.mapValues { (_, values) -> values.size }
			.toList()
			.sortedByDescending { (_, occurrence) -> occurrence }
			.takeLast(3)
			.map { (key, _) -> key }
			.fold(1) { acc, item -> acc * item.toInt() }

		logger.info(result.toString())
	}
}