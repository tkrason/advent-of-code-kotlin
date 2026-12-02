package com.tkrason.aoc.solutions.y2026

import com.tkrason.aoc.AocDays
import com.tkrason.aoc.Solution
import com.tkrason.aoc.util.getLogger
import org.slf4j.Logger

class Day2 : Solution {
	override val day: AocDays = AocDays.Y2026_DAY_2
	override val logger: Logger = getLogger()

	val order = "roygbv".toList()

	private fun String.distance() = windowed(2)
		.fold(0) { acc, move ->
			val from = move[0]
			val to = move[1]

			val distance = order.distanceToNext(startsAt = from, endsAt = to)

			acc + distance
		}

	private fun List<Char>.distanceToNext(startsAt: Char, endsAt: Char): Int {

		val startAt = order.indexOf(startsAt)
		val endAt = order.indexOf(endsAt)

		val move = when {
			startsAt == endsAt -> this.size
			startAt < endAt -> endAt - startAt
			else -> this.size - (startAt - endAt)
		}

		return move
	}

	override fun solvePart1(input: String) {
		val startsAt = 'r'  // starting at r
		val distance = (startsAt + input).distance()

		// logger.info(distance.toString())
		assert(distance == 3559)
	}

	override fun solvePart2(input: String) {
		val startsAt = 'r' // starting at r

		val groupToInGroupDistance = (startsAt + input)
			.groupBy { it }
			// [r,r,r] would have distances between of (r <-6-> r <-6-> r)
			// [v] alone would have distances between of (v) [no distance]
			.mapValues { (_, values) -> (values.size - 1) * order.size }

		val optimalNextMoves = "rvbgyo"
		val possibleMoves = groupToInGroupDistance.keys
		val optimalPossibleMoves = optimalNextMoves.filter { ch -> possibleMoves.contains(ch) }
		val inGroupMoveDistance = optimalNextMoves.map { groupToInGroupDistance[it] ?: 0 }.sum()

		val inBetweenGroupDistance = optimalPossibleMoves.distance()

		val totalDistance = inGroupMoveDistance + inBetweenGroupDistance

		// logger.info(totalDistance.toString())
		assert(totalDistance == 5833)
	}
}