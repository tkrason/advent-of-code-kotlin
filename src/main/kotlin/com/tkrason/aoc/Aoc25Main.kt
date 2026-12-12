package com.tkrason.aoc

import com.tkrason.aoc.solutions.y2025.Day1
import com.tkrason.aoc.solutions.y2025.Day10
import com.tkrason.aoc.solutions.y2025.Day2
import com.tkrason.aoc.solutions.y2025.Day3
import com.tkrason.aoc.solutions.y2025.Day4
import com.tkrason.aoc.solutions.y2025.Day5
import com.tkrason.aoc.solutions.y2025.Day6
import com.tkrason.aoc.solutions.y2025.Day7
import com.tkrason.aoc.solutions.y2025.Day8
import com.tkrason.aoc.solutions.y2025.Day9

fun main() {
	AocDays.Y2026_DAY_8.getSolution().solve(
		warmUpBeforeMeasure = 0,
		measureTimeRepeating = 1
	)
}

fun AocDays.getSolution() = when (this) {
	AocDays.Y2024_DAY_1 -> com.tkrason.aoc.solutions.y2024.Day1()
	AocDays.Y2024_DAY_2 -> com.tkrason.aoc.solutions.y2024.Day2()
	AocDays.Y2025_DAY_1 -> Day1()
	AocDays.Y2025_DAY_2 -> Day2()
	AocDays.Y2025_DAY_3 -> Day3()
	AocDays.Y2025_DAY_4 -> Day4()
	AocDays.Y2025_DAY_5 -> Day5()
	AocDays.Y2025_DAY_6 -> Day6()
	AocDays.Y2025_DAY_7 -> Day7()
	AocDays.Y2025_DAY_8 -> Day8()
	AocDays.Y2025_DAY_9 -> Day9()
	AocDays.Y2025_DAY_10 -> Day10()
	AocDays.Y2026_DAY_1 -> com.tkrason.aoc.solutions.y2026.Day1()
	AocDays.Y2026_DAY_2 -> com.tkrason.aoc.solutions.y2026.Day2()
	AocDays.Y2026_DAY_3 -> com.tkrason.aoc.solutions.y2026.Day3()
	AocDays.Y2026_DAY_4 -> com.tkrason.aoc.solutions.y2026.Day4()
	AocDays.Y2026_DAY_5 -> com.tkrason.aoc.solutions.y2026.Day5()
	AocDays.Y2026_DAY_6 -> com.tkrason.aoc.solutions.y2026.Day6()
	AocDays.Y2026_DAY_7 -> com.tkrason.aoc.solutions.y2026.Day7()
	AocDays.Y2026_DAY_8 -> com.tkrason.aoc.solutions.y2026.Day8()
}