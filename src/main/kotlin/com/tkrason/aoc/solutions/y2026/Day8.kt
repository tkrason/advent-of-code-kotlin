package com.tkrason.aoc.solutions.y2026

import com.tkrason.aoc.AocDays
import com.tkrason.aoc.Solution
import com.tkrason.aoc.util.getLogger
import org.slf4j.Logger
import kotlin.math.ceil
import kotlin.math.sqrt

class Day8 : Solution {
	override val day: AocDays = AocDays.Y2026_DAY_8
	override val logger: Logger = getLogger()

	private fun parseInput(input: String): Triple<String, Long, Long> {
		val lines = input.lines()
		val seed = lines[0].replace("Seed: ", "").trim()
		val startAt = lines[1].replace("Password start: ", "").trim().toLong()
		val passwordLength = lines[2].replace("Password length: ", "").trim().toLong()

		return Triple(seed, startAt, passwordLength)
	}

	private fun getPassword(seed: String, startAt: Long, passwordLength: Long) : String {
		// generate sequence mapping each future letter to one of the seed letters
		// this works by mapping each region created on level n
		//      a  b  c  d  e |a|
		// n=1  6
		// n=2     8  7
		// n=3        11 10 9
		// ...
		// n            r_end (r_end + 1) ... (r_end + (seed.len - 1))
		// where: r_end = 5 + SUM n(i)
		// and where also n is the n-th item thus creating mapping
		// r_end -> n-th char
		val rangeToMappedRangeSeq = generateSequence(seed = 0L downTo 0L to 0L..0L) { (_, previousN) ->
			// in our example this is for example range (2..3) when computing range for n=3
			val previousFrom = previousN.first

			val n = previousFrom + 1
			val sum = (n * (n + 1)) / 2

			val rangeEndAt = seed.length + sum
			val rangeStartAt = rangeEndAt - previousFrom

			val rangeV2 = rangeEndAt downTo rangeStartAt
			val mappingToRange = n..n + previousFrom

			rangeV2 to mappingToRange
		}
			.drop(1) // drop first

		val rangeToMappedRange = rangeToMappedRangeSeq
			.takeWhile { (r, _) -> startAt > r.last }
			.toList()

		val passwordCharsAt = startAt until startAt + passwordLength
		val password = generateSequence(seed = passwordCharsAt.toList()) { passwordCharIndexes ->

			val allMappedToSeed = passwordCharIndexes.all { index -> index <= seed.length }
			if (allMappedToSeed) return@generateSequence null

			val downMapped = passwordCharIndexes.map {
				// Optimization 2: we need to find in O(1) which range the correct given final index
				// if r_end = seed.len + SUM n(i)
				// r_end = seed.len + SUM n(3)
				// r_end = seed.len + n(n+1)/2
				// 2*r_end = 2*seed.len + n(n+1)
				// 2*r_end - 2*seed.len = nˆ2 + n // to quadratic form with discriminant gives us
				// n = 1/2 * (sqrt(8*r_end - 8*seed.len + 1) - 1)
				val n = (sqrt(8 * it.toDouble() - 8 * seed.length + 1) - 1) / 2
				val indexAt = ceil(n) - 1

				if(it <= seed.length) return@map it

				// Optimization 3: by computing with offset range vs mappedRange
				// we could get rid of the whole rangeToMappedRange list which is the main memory bottleneck now
				val containing = rangeToMappedRange[indexAt.toInt()]
				containing.downMapCharAt(it)
			}
			downMapped
		}
			.last()
			.map { index -> seed[index.toInt() - 1] }
			.joinToString(separator = "")

		return password
	}

	override fun solvePart1(input: String) {
		val (seed, startAt, passwordLength) = parseInput(input = input)
		val password = getPassword(seed, startAt, passwordLength)

		require(password == "qrchgnvjnqjhgnqr")
		logger.info("Pass: $password")
	}

	override fun solvePart2(input: String) {
		val (seed, oldStartAt, passwordLength) = parseInput(input = input)
		val startAt = oldStartAt + 100_000_000_000_000
		val password = getPassword(seed, startAt, passwordLength)

		require(password == "hgqnvjrchhjqrchg")
		logger.info(password)
	}

	private fun Pair<LongProgression, LongRange>.downMapCharAt(i: Long): Long {
		val (range, mappedTo) = this

		val offset = range.first - i
		return mappedTo.first + offset
	}

}