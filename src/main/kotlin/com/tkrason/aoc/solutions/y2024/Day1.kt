package com.tkrason.aoc.solutions.y2024

import com.tkrason.aoc.AocDays
import com.tkrason.aoc.Solution
import com.tkrason.aoc.util.getLogger
import org.slf4j.Logger
import kotlin.math.absoluteValue

class Day1 : Solution {
	override val day: AocDays = AocDays.Y2024_DAY_1
	override val logger: Logger = getLogger()

	override fun solvePart1(input: String) {
		val numbers = input
			.lines()
			.map {
				val split = it.split("   ")
				split[0].toLong() to split[1].toLong()
			}

		val firstColumn = numbers.map { (first, _) -> first }.sorted()
		val secondColumn = numbers.map { (_, second) -> second }.sorted()

		val result = firstColumn.zip(secondColumn) { first, second ->
			(first - second).absoluteValue
		}
			.sum()

		logger.info(result.toString())
	}

	override fun solvePart2(input: String) {
		val numbers = input
			.lines()
			.map {
				val split = it.split("   ")
				split[0].toLong() to split[1].toLong()
			}

		val firstColumn = numbers.map { (first, _) -> first }.sorted()
		val secondColumn = numbers.map { (_, second) -> second }.sorted()

		val numberToCount = secondColumn
			.groupBy { it }
			.mapValues { (_, values) -> values.size }

		val result = firstColumn.map { number ->
			val multiplier = numberToCount[number] ?: 0
			number * multiplier
		}
			.sum()

		logger.info(result.toString())
	}
}