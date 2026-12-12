package com.tkrason.aoc

import com.tkrason.aoc.util.FileLoader
import org.slf4j.Logger
import kotlin.time.measureTime

enum class AocYear {
	Y2024,
	Y2025,
	Y2026,
}

enum class AocDays(val year: AocYear) {
	Y2024_DAY_1(year = AocYear.Y2024),
	Y2024_DAY_2(year = AocYear.Y2024),

	Y2025_DAY_1(year = AocYear.Y2025),
	Y2025_DAY_2(year = AocYear.Y2025),
	Y2025_DAY_3(year = AocYear.Y2025),
	Y2025_DAY_4(year = AocYear.Y2025),
	Y2025_DAY_5(year = AocYear.Y2025),
	Y2025_DAY_6(year = AocYear.Y2025),
	Y2025_DAY_7(year = AocYear.Y2025),
	Y2025_DAY_8(year = AocYear.Y2025),
	Y2025_DAY_9(year = AocYear.Y2025),
	Y2025_DAY_10(year = AocYear.Y2025),

	// 2026
	Y2026_DAY_1(year = AocYear.Y2026),
	Y2026_DAY_2(year = AocYear.Y2026),
	Y2026_DAY_3(year = AocYear.Y2026),
	Y2026_DAY_4(year = AocYear.Y2026),
	Y2026_DAY_5(year = AocYear.Y2026),
	Y2026_DAY_6(year = AocYear.Y2026),
	Y2026_DAY_7(year = AocYear.Y2026),
	Y2026_DAY_8(year = AocYear.Y2026),
	;

	// hacky :D
	override fun toString(): String {
		return this.name.replace(Regex("Y20[1-2][0-9]_"), "")
	}

}

interface Solution {
	val day: AocDays
	val logger: Logger
	fun solvePart1(input: String)
	fun solvePart2(input: String)

	fun solve(
		warmUpBeforeMeasure: Int = 0,
		measureTimeRepeating: Int = 1,
	) {
		val part1Input = getPart1Input()
		// warm up part 1
		repeat(warmUpBeforeMeasure) { solvePart1(part1Input) }

		val part1Duration = measureTime {
			repeat(measureTimeRepeating) { solvePart1(part1Input) }
		}

		val part2Input = getPart2Input()
		// warm up part 2
		repeat(warmUpBeforeMeasure) { solvePart2(part2Input) }
		val part2Duration = measureTime {
			repeat(measureTimeRepeating) { solvePart2(part2Input) }
		}

		logger.info("--- ${day.year} $day stats ---")
		logger.info("part 1 took: $part1Duration")
		logger.info("part 2 took: $part2Duration")
		logger.info("--- --- --- --- --")
	}

	fun getPart1Input() = FileLoader.loadFileAsText("/inputs/${day.year.name.lowercase()}/${day}_part1.txt")
	fun getPart2Input() = FileLoader.loadFileAsText("/inputs/${day.year.name.lowercase()}/${day}_part2.txt")
}