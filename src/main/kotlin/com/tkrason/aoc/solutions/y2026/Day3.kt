package com.tkrason.aoc.solutions.y2026

import com.tkrason.aoc.AocDays
import com.tkrason.aoc.Solution
import com.tkrason.aoc.util.getLogger
import org.slf4j.Logger

class Day3 : Solution {
	override val day: AocDays = AocDays.Y2026_DAY_3
	override val logger: Logger = getLogger()

	val TREE = '#'
	val EMPTY = '.'

	override fun solvePart1(input: String) {
		val rows = input.lines()

		val lastRowIndex = rows.size - 1
		val lastColumnIndex = rows[0].length - 1

		val rowToTreeIndexes = rows.map { row ->
			row.mapIndexedNotNull { index, ch ->
				if (ch == EMPTY) return@mapIndexedNotNull null
				else index
			}
				.toSet()
		}

		val columnToTreeIndexes = (0..lastColumnIndex).map { columnIndex ->
			val treeIndexes = (0 until rows.size).mapNotNull { rowIndex ->
				if (rows[rowIndex][columnIndex] == EMPTY) return@mapNotNull null
				else rowIndex
			}

			columnIndex to treeIndexes
		}
			.toMap()

		val validSquares = rows.mapIndexed { rowIndex, row ->
			// no need to check last row, can't contain square
			if (rowIndex == lastRowIndex) return@mapIndexed 0

			val rowChars = row.toList()
			val indexOfTreeAtRow = rowToTreeIndexes[rowIndex]

			rowChars.mapIndexedNotNull inner@{ columnIndex, ch ->
				if (ch == EMPTY) return@inner null
				// no need to check last column, as it will never contain square
				if (columnIndex == lastColumnIndex) return@inner null

				val indexOfTreesToRight = indexOfTreeAtRow.filter { it > columnIndex }
				// nothing to the right, so no square possible
				if (indexOfTreesToRight.isEmpty()) return@inner null


				val indexOfTreesToBottom = columnToTreeIndexes[columnIndex]?.filter { it > rowIndex }
					?: return@inner null // no trees to the bottom means that there can't be a square too


				// We have now candidates for --> direction and bottom direction
				// their combination will yield all the possible sqares
				// each two candidates need the final check if at their intersection the point is present
				val validSquares = indexOfTreesToRight.flatMap { columnIndexB ->
					indexOfTreesToBottom.mapNotNull inner2@{ rowIndexB ->
						val downSize = columnIndexB - columnIndex
						val rightSize = rowIndexB - rowIndex

						// assert it's square and not rectangle
						if (downSize != rightSize) return@inner2 null

						rowIndexB to columnIndexB
					}
				}.count { (rowIndex, columnIndex) ->
					// if we have three points, it means that this == true --> the thing is square
					rows[rowIndex][columnIndex] == TREE
				}

				validSquares
			}
				.sum()
		}
			.sum()

		logger.info("Valid squares: $validSquares")
	}

	override fun solvePart2(input: String) {
		val rows = input.lines()

		val lastRowIndex = rows.size - 1

		// optimization opportunity here?
		val lengths = (1..lastRowIndex)
		val rotations = (0 until lastRowIndex)

		val moves = lengths.flatMap { l ->
			rotations.map { r -> l to r }
		}
			.filter { (l, r) -> l > r }

		val x = rows.mapIndexed { rowIndex, row ->
			row.mapIndexedNotNull { columnIndex, ch ->
				if (ch == EMPTY) return@mapIndexedNotNull null

				val startAt = rowIndex to columnIndex

				val count = moves.count { (l, r) ->
					rows.isSquare(startAt, l, r)
				}

				count.toLong()
			}
				.sum()
		}
			.sum()

		logger.info(x.toString())
	}

	private fun List<String>.isSquare(startAt: Pair<Int, Int>, l: Int, r: Int): Boolean {
		val m0 = startAt

		val m1 = m0.move(firstMove(l, r))
		if (!this.isTreeAt(m1)) return false

		val m2 = m1.move(secondMove(l, r))
		if (!this.isTreeAt(m2)) return false

		val m3 = m2.move(thirdMove(l, r))
		if (!this.isTreeAt(m3)) return false

		return true
	}

	private fun firstMove(l: Int, r: Int) = r to l - r
	private fun secondMove(l: Int, r: Int) = l - r to -r
	private fun thirdMove(l: Int, r: Int) = -r to -l + r

	private fun Pair<Int, Int>.move(pair: Pair<Int, Int>): Pair<Int, Int> {
		val res = this.first + pair.first to this.second + pair.second
		return res
	}

	private fun List<String>.isTreeAt(pair: Pair<Int, Int>): Boolean {
		return this.getOrNull(pair.first)?.getOrNull(pair.second) == TREE
	}
}