package com.tkrason.aoc.solutions.y2026

import com.tkrason.aoc.AocDays
import com.tkrason.aoc.Solution
import com.tkrason.aoc.util.getLogger
import org.slf4j.Logger

class Day8 : Solution {
	override val day: AocDays = AocDays.Y2026_DAY_8
	override val logger: Logger = getLogger()

	override fun solvePart1(input: String) {
		val lines = input.lines()
		val seed = lines[0].replace("Seed: ", "").trim()
		val startAt = lines[1].replace("Password start: ", "").trim().toLong()
		val passwordSize = lines[2].replace("Password length: ", "").trim().toLong()

		// 1, 2, 3, 4, 5
		// r_end = 5 + SUM n(i)

		val rangeSeq = generateSequence(seed = 0L..0L to 0L .. 0L) { (_, previousN) ->
			val n = previousN.first + 1
			val sum = (n * (n+1)) / 2

			val endAt = seed.length + sum
			val startAt = endAt - previousN.first
			val range = endAt .. startAt

			range to n .. n + previousN.first
		}
			.drop(1) // drop first

		val rangeToMappedRange = rangeSeq
			.takeWhile { (r, _) -> startAt > r.last }
			.toList()

		val downMapped = (startAt until startAt + passwordSize).map {
			val containing = rangeToMappedRange.first { (range, _) -> it in range.last .. range.first }
			containing.downMapCharAt(it)
		}

		val (expanded, _) = generateSequence(seed = seed to 1) { (input, step) ->
			if (input.length >= downMapped.first()) return@generateSequence null
			val startAtIndex = step - 1
			val endAtIndex = startAtIndex + step
			val toAdd = input.substring(startIndex = startAtIndex, endIndex = endAtIndex)
			val expandedSeed = "$input${toAdd.reversed()}"

			expandedSeed to step + 1
		}
			.last()

		val password = downMapped.map {
			expanded[it.toInt() - 1]
		}
			.joinToString("")

		require(password == "qrchgnvjnqjhgnqr") {
			logger.error("$password vs qrchgnvjnqjhgnqr")
		}
		logger.info("Pass: $password")
	}

	override fun solvePart2(input: String) {
		val lines = input.lines()
		val seed = lines[0].replace("Seed: ", "").trim()
		val startAt = lines[1].replace("Password start: ", "").trim().toLong() + 100_000_000_000_000
		val passwordSize = lines[2].replace("Password length: ", "").trim().toLong()

//		val startAtIndex = startAt - 1
//		val password = expanded.substring(
//			startIndex = startAtIndex.toInt(),
//			endIndex = startAtIndex.toInt() + passwordSize.toInt()
//		)

		// 1, 2, 3, 4, 5
		// r_end = 5 + SUM n(i)

		val rangeSeq = generateSequence(seed = 0L..0L to 0L .. 0L) { (_, previousN) ->
			val n = previousN.first + 1
			val sum = (n * (n+1)) / 2

			val endAt = seed.length + sum
			val startAt = endAt - previousN.first
			val range = endAt .. startAt

			range to n .. n + previousN.first
		}
			.drop(1) // drop first

		val rangeToMappedRange = rangeSeq
			.takeWhile { (r, _) -> startAt > r.last }
			.toList()

		val downMapped = (startAt until startAt + passwordSize).map {
			val containing = rangeToMappedRange.first { (range, _) -> it in range.last .. range.first }
			containing.downMapCharAt(it)
		}

		val (expanded, _) = generateSequence(seed = seed to 1) { (input, step) ->
			if (input.length >= downMapped.first()) return@generateSequence null
			val startAtIndex = step - 1
			val endAtIndex = startAtIndex + step
			val toAdd = input.substring(startIndex = startAtIndex, endIndex = endAtIndex)
			val expandedSeed = "$input${toAdd.reversed()}"

			expandedSeed to step + 1
		}
			.last()

		val password = downMapped.map {
			expanded[it.toInt() - 1]
		}
			.joinToString("")

		require(password == "hgqnvjrchhjqrchg")
		logger.info(password)
	}

	private fun Pair<LongRange, LongRange>.downMapCharAt(i: Long) : Long {
		val (range, mappedTo) = this

		// range -> (1300 .. 1250) in here
		require((range.last .. range.first).contains(i))

		val offset = range.first - i

		return mappedTo.first + offset
	}

}