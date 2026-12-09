package com.tkrason.aoc.solutions.y2026

import com.tkrason.aoc.AocDays
import com.tkrason.aoc.Solution
import com.tkrason.aoc.util.getLogger
import org.slf4j.Logger

class Day7 : Solution {
	override val day: AocDays = AocDays.Y2026_DAY_7
	override val logger: Logger = getLogger()

	interface Position {
		fun resolve(): Pair<Long, Long>
	}

	data class PrecisePosition(val name: String, val x: Long, val y: Long) : Position {
		override fun resolve(): Pair<Long, Long> {
			return x to y
		}
	}

	data class OffsetPosition(val name: String, val xOffset: Long, val yOffset: Long, val from: Position) : Position {
		val position by lazy {
			val (x, y) = from.resolve()
			x + xOffset to y + yOffset
		}

		override fun resolve(): Pair<Long, Long> {
			return position
		}
	}

	data class BetweenPosition(val pos: Position, val other: Position) : Position {
		val position by lazy {
			val (x1, y1) = pos.resolve()
			val (x2, y2) = other.resolve()

			((x1 + x2) / 2) to ((y1 + y2) / 2)
		}

		override fun resolve(): Pair<Long, Long> {
			return position
		}
	}

	private fun constructPosition(
		location: String,
		locationToDescription: Map<String, List<String>>,
		seenLocations: Set<String>,
	): Position {
		val lines = locationToDescription.getValue(location)

		val line = lines.single {
			it.split(" ").all { part -> part !in seenLocations }
		}

		logger.info("Resolving $location | $line")
		val newSeen = seenLocations + location
		return when {
			line.contains("is at") -> {
				val splits = line.split(" ")

				// A is at x,y
				val name = splits[0]
				val pos = splits[3]
				val (x, y) = pos.split(",").map { it.toLong() }

				PrecisePosition(name, x, y)
			}

			line.contains("is between") -> {
				val splits = line.split(" ")

				// A is between F and C
				val pos = splits[3]
				val other = splits[5]

				BetweenPosition(
					pos = constructPosition(pos, locationToDescription, newSeen),
					other = constructPosition(other, locationToDescription, newSeen),
				)
			}

			line.contains("from") -> {
				val splits = line.split(" ")

				// C is x,y from D
				val name = splits[0]
				val positionOffsets = splits[2]
				val (xOffset, yOffset) = positionOffsets.split(",").map { it.toLong() }
				val from = splits[4]

				OffsetPosition(
					name = name,
					xOffset = xOffset,
					yOffset = yOffset,
					from = constructPosition(
						location = from,
						locationToDescription = locationToDescription,
						seenLocations = newSeen,
					)
				)
			}

			else -> error("undefined")
		}
	}

	override fun solvePart1(input: String) {
		val locationToDescription = input
			.lines()
			.flatMap { line ->
				if (!line.contains("from")) return@flatMap listOf(line)

				// C is x,y from D
				// will get additional
				// D is -x,-y from C
				val splits = line.split(" ")

				val from = splits[0]
				val positionOffsets = splits[2]
				val (xOffset, yOffset) = positionOffsets.split(",").map { it.toLong() }
				val to = splits[4]

				return@flatMap listOf(
					line,
					"$to is ${-xOffset},${-yOffset} from $from"
				)
			}
			.groupBy {
				val splits = it.split(" ")

				splits[0]
			}

		val shovel = constructPosition(location = "SHOVEL", locationToDescription, seenLocations = emptySet())

		logger.info(shovel.resolve().toString())
	}

	override fun solvePart2(input: String) {

		val precisePoints: Map<String, Position> = input
			.lines()
			.filter { it.contains("is at") }
			.associate {
				// A is at 10606,13707
				val splits = it.split(" ")
				val name = splits[0]
				val pos = splits[3]
				val (x, y) = pos.split(",").map { it.toLong() }

				name to PrecisePosition(name, x, y)
			}

		val fromToLines = input
			.lines()
			.flatMap { line ->
				if (!line.contains("from")) return@flatMap emptyList()

				// C is x,y from D
				// will get additional
				// D is -x,-y from C
				val splits = line.split(" ")

				val from = splits[0]
				val positionOffsets = splits[2]
				val (xOffset, yOffset) = positionOffsets.split(",").map { it.toLong() }
				val to = splits[4]

				val reverseLine = "$to is ${-xOffset},${-yOffset} from $from"
				return@flatMap listOf(
					line,
					reverseLine
				)
			}
			.groupBy {
				val splits = it.split(" ")
				splits.last()
			}

		val (_, expanded) = generateSequence(seed = precisePoints to precisePoints.values.toSet()) { (known, all) ->

			val knownPositions = all.associateBy {
				when (it) {
					is PrecisePosition -> it.name
					is OffsetPosition -> it.name
					else -> error("undefined")
				}
			}
			val possibleExpansions = fromToLines.filter { (key, _) -> key in known.keys }
			// everything in a format of UNKNOWN is x,y from KNOWN


			val newlyDiscoveredPoints = possibleExpansions.flatMap { (known, lines) ->

				// this is already strictly defined and will result in definite position
				val knownPosition = knownPositions.getValue(known)

				lines.mapNotNull { line ->
					val splits = line.split(" ")

					val name = splits[0]
					if (knownPositions.containsKey(name)) return@mapNotNull null

					val positionOffsets = splits[2]
					val (xOffset, yOffset) = positionOffsets.split(",").map { it.toLong() }

					OffsetPosition(
						name = name,
						xOffset = xOffset,
						yOffset = yOffset,
						from = knownPosition
					)
				}
			}
			if (newlyDiscoveredPoints.isEmpty()) return@generateSequence null

			val newAll = all + newlyDiscoveredPoints

			newlyDiscoveredPoints.associateBy { it.name } to newAll
		}
			.last()

		val nameToExpandedListPosition = expanded.associateBy {
			when (it) {
				is PrecisePosition -> it.name
				is OffsetPosition -> it.name
				else -> error("undefined")
			}
		}

		logger.info(nameToExpandedListPosition.map {
			"${it.key} is at ${it.value.resolve()}"
		}.joinToString("\n"))
	}

	private fun String.pointsMentioned() = when {
		this.contains("is at") -> {
			val splits = this.split(" ")
			// A is at x,y
			val name = splits[0]

			listOf(name)
		}

		this.contains("is between") -> {
			val splits = this.split(" ")
			// A is between F and C
			val name = splits[0]
			val pos = splits[3]
			val other = splits[5]

			listOf(name, pos, other)
		}

		this.contains("from") -> {
			val splits = this.split(" ")
			// C is x,y from D
			val name = splits[0]
			val from = splits[4]

			listOf(name, from)
		}

		else -> error("undefined")
	}

}