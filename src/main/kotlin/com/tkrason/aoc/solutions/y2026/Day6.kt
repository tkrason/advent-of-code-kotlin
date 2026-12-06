package com.tkrason.aoc.solutions.y2026

import com.tkrason.aoc.AocDays
import com.tkrason.aoc.Solution
import com.tkrason.aoc.util.getLogger
import org.slf4j.Logger

class Day6 : Solution {
	override val day: AocDays = AocDays.Y2026_DAY_6

	override val logger: Logger = getLogger()

	override fun solvePart1(input: String) {
		val inputPoints = input
			.lines()
			.map { line ->
				val (from, toMany) = line.split("-")
				val pointsTo = toMany.split(",").map { it.toLong() }

				from.toLong() to pointsTo
			}
			.toMap()

		val pointToNextPoints = buildMap<Long, Set<Long>> {
			inputPoints.entries.forEach { (from, toPoints) ->
				val fromContains = getOrDefault(from, emptySet())
				put(from, fromContains + toPoints)

				toPoints.forEach { to ->
					val toContains = getOrDefault(to, emptySet())
					put(to, toContains + from)
				}
			}
		}

		val corners = pointToNextPoints
			.filter { (_, connectedTo) -> connectedTo.size == 2 }
			.keys

		val visitedPointsSequence = generateSequence(seed = corners to mutableSetOf<Long>()) { (points, seenPoints) ->
			seenPoints.addAll(points)

			val nextPoints = points
				.flatMap { point -> pointToNextPoints.getValue(point).toSet() }
				.filter { it !in seenPoints }
				.toSet()

			if (nextPoints.isEmpty()) return@generateSequence null

			nextPoints to seenPoints
		}

		val (points, _) = visitedPointsSequence.last()

		logger.info(points.toString())
	}

	override fun solvePart2(input: String) {
		val inputPoints = input
			.lines()
			.map { line ->
				val (from, toMany) = line.split("-")
				val pointsTo = toMany.split(",").map { it.toLong() }

				from.toLong() to pointsTo
			}
			.toMap()

		val pointToNextPoints = buildMap<Long, Set<Long>> {
			inputPoints.entries.forEach { (from, toPoints) ->
				val fromContains = getOrDefault(from, emptySet())
				put(from, fromContains + toPoints)

				toPoints.forEach { to ->
					val toContains = getOrDefault(to, emptySet())
					put(to, toContains + from)
				}
			}
		}

		// from the AoC site, predefined centers
		val c1 = (47L to 30L)
		val c2 = (29L to 59L)
		val c3 = (56L to 35L)

		val pointIdToPosition: Pair<Long, Pair<Long, Long>?> = Pair(0L, null)
		val definitePointsSequence = generateSequence(seed = pointIdToPosition) { (lastPointId, _) ->
			val lookingForPointId = lastPointId + 1

			// first points are defined, so we can just return their position immediately
			if (lookingForPointId == 1L) return@generateSequence lookingForPointId to c1
			if (lookingForPointId == 2L) return@generateSequence lookingForPointId to c2
			if (lookingForPointId == 3L) return@generateSequence lookingForPointId to c3

			// special case for when the point is not defined, skip
			pointToNextPoints[lookingForPointId] ?: return@generateSequence lookingForPointId to null

			// all other points have to be checked, if the point can be trilaterated by
			// having three circles intersect on exactly one point
			// first, we have to compute radius to this new point from each known circle
			val r1 = pointToNextPoints.distanceTo(startAtPointId = 1, pointId = lookingForPointId)
			val r2 = pointToNextPoints.distanceTo(startAtPointId = 2, pointId = lookingForPointId)
			val r3 = pointToNextPoints.distanceTo(startAtPointId = 3, pointId = lookingForPointId)

			val p1 = findAllPointsOfCircle(centerAt = c1, radius = r1)
			val p2 = findAllPointsOfCircle(centerAt = c2, radius = r2)
			val p3 = findAllPointsOfCircle(centerAt = c3, radius = r3)

			val intersectionPoints = (p1 intersect p2) intersect p3
			// if there is not exactly one point of intersection, we can't tell and have to continue looking
			if (intersectionPoints.size != 1) return@generateSequence lookingForPointId to null
			val point = intersectionPoints.single()

			lookingForPointId to point
		}
			.drop(1) // drop the zero

		val positionIterator = definitePointsSequence
			.filter { (_, position) -> position != null } // filter all points that can't be trilaterated
			.iterator()

		val positionToPossiblePoints = positionIterator.next() to emptySet<Pair<Long, Long>>()

		val trilaterationSequence = generateSequence(seed = positionToPossiblePoints) { (pointIdToPosition, possiblePoints) ->
			// we trilaterated it to single point and can stop then
			if (possiblePoints.size == 1) return@generateSequence null

			val (pointId, position) = pointIdToPosition
			requireNotNull(position) // sanity check, should never be null

			val radius = pointToNextPoints.distanceTo(startAtPointId = pointId, pointId = 2026)
			val points = findAllPointsOfCircle(centerAt = position, radius = radius)

			// workaround for the first round, where we have nothing to intersect with
			// so we just say that the target point is anywhere on the circle
			// everything after must be on intersection
			val newPossiblePoints = if (possiblePoints.isEmpty()) points else possiblePoints intersect points

			positionIterator.next() to newPossiblePoints
		}

		val (_, possiblePoints) = trilaterationSequence.last()

		logger.info(possiblePoints.single().toString())
	}

	private fun Map<Long, Set<Long>>.distanceTo(startAtPointId: Long, pointId: Long): Long {

		val visitedPointsSequence = generateSequence(
			seed = Triple(
				setOf(startAtPointId),
				mutableSetOf<Long>(),
				1L
			)
		) { (points, seenPoints, distance) ->
			seenPoints.addAll(points)

			val nextPoints = points
				.flatMap { point -> this.getValue(point) }
				.filter { it !in seenPoints }
				.toSet()

			if (pointId in nextPoints) return@generateSequence null
			if (nextPoints.isEmpty()) return@generateSequence null

			Triple(nextPoints, seenPoints, distance + 1)
		}

		val (_, _, distance) = visitedPointsSequence.last()

		return distance
	}

	// point is defined as (y,x)
	private fun findAllPointsOfCircle(centerAt: Pair<Long, Long>, radius: Long): Set<Pair<Long, Long>> {
		val (y, x) = centerAt

		val (topY, _) = y - radius to x
		val (bottomY, _) = y + radius to x

		return (0..radius).flatMap { step ->
			listOf(
				// from top point, descending to both sides
				topY + step to x + step,
				topY + step to x - step,
				// from bottom point, ascending to both sides
				bottomY - step to x + step,
				bottomY - step to x - step
			)
		}
			.toSet()
	}

}