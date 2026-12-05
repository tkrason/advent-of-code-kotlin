package com.tkrason.aoc.solutions.y2026

import com.tkrason.aoc.AocDays
import com.tkrason.aoc.Solution
import com.tkrason.aoc.util.getLogger
import org.slf4j.Logger
import kotlin.collections.fold

class Day5 : Solution {
	override val day: AocDays = AocDays.Y2026_DAY_5
	override val logger: Logger = getLogger()

	interface Button {
		// returns new display state
		fun press(display: Long): Long
	}

	data class AppendButton(val number: Long) : Button {
		override fun press(display: Long): Long {
			if (display == 0L) return number
			return "$display$number".toLong()
		}
	}

	data class MultiplyButton(val multiplyBy: Long) : Button {
		override fun press(display: Long): Long {
			return display * multiplyBy
		}
	}

	data class DivideButton(val divideBy: Long) : Button {
		override fun press(display: Long): Long {
			return display / divideBy
		}
	}

	data class ReplaceButton(val from: String, val to: String) : Button {
		override fun press(display: Long): Long {
			return display.toString().replace(from, to).toLong()
		}
	}

	class OctButton : Button {
		override fun press(display: Long): Long {
			return display.toString(radix = 8).toLong()
		}
	}

	class BackspaceButton : Button {
		override fun press(display: Long): Long {
			val string = display.toString()
			return when (string.length) {
				1 -> 0
				else -> string.take(string.length - 1).toLong()
			}
		}
	}

	private fun parseButton(button: String): Button {
		val stripped = button.removePrefix("[").removeSuffix("]")
		return when {
			stripped == "bksp" -> BackspaceButton()
			stripped == "oct" -> OctButton()
			stripped.contains("->") -> {
				val splits = stripped.split("->")
				ReplaceButton(splits[0], splits[1])
			}

			stripped.contains("/") -> DivideButton(divideBy = stripped.removePrefix("/").toLong())
			stripped.contains("*") -> MultiplyButton(multiplyBy = stripped.removePrefix("*").toLong())
			else -> AppendButton(stripped.toLong())
		}
	}

	override fun solvePart1(input: String) {
		val buttons = input
			.split(" ")
			.map { parseButton(it) }

		val presses = buttons.flatMap { button ->
			buttons.flatMap { nextButton ->
				buttons.map { lastButton ->
					listOf(button, nextButton, lastButton)
				}
			}
		}

		val sum = presses.flatMap { buttons ->
			buttons.fold(listOf(0L)) { acc, button ->
				val displayState = acc.last()
				val newDisplayState = button.press(displayState)
				acc + newDisplayState
			}
		}
			.toSet()
			.sum()

		logger.info(sum.toString())
	}

	override fun solvePart2(input: String) {
		val buttons = input
			.split(" ")
			.map { parseButton(it) }

		val (newDisplays, seenDisplays) = generateSequence(setOf<Long>(0) to emptySet<Long>()) { (displaysToCheck, alreadySeenDisplays) ->
			// in a first iteration, as an example
			// we have to check 0, but everything that would land on 0 is going to circle back to we can add it
			// immediately to already seen
			val searchEndsDisplays = alreadySeenDisplays + displaysToCheck

			// each display that we are checking can produce new values
			val allNewNeverSeenDisplays = displaysToCheck.fold(mutableSetOf<Long>()) { acc, display ->

				// at this point, this display is definitely new, so we apply all buttons to it
				val neverBeforeSeenDisplays = buttons.mapNotNull { button ->
					val newDisplayState = button.press(display)

					// we have all new possible states, however some of them might not be valid!
					// non valid cases is > 5 digis and if we created something we have already seen
					// by returning list here, we lower the resulting size and gain a few ms too
					if(newDisplayState > 9999) return@mapNotNull null
					if(newDisplayState in searchEndsDisplays) return@mapNotNull null
					if(newDisplayState in acc) return@mapNotNull null

					newDisplayState
				}

				// don't copy the set here, 10x improvement in time
				acc.addAll(neverBeforeSeenDisplays)
				acc
			}

			// if we checked everything and there is no new display seen, it's end
			if(allNewNeverSeenDisplays.isEmpty()) return@generateSequence null

			allNewNeverSeenDisplays to searchEndsDisplays
		}
			.last()

		val sum = (newDisplays + seenDisplays)
			.sum()

		assert(sum == 41934935L)
		logger.info(sum.toString())
	}
}