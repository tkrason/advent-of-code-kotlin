package com.tkrason.aoc.util.extensions

fun <T : Any, R : Any> List<T>.chunkedByCondition(
	chunkCondition: (T) -> Boolean,
	valueTransform: (T) -> R,
): List<List<R>> {
	if (this.isEmpty()) return emptyList()

	val result = mutableListOf<List<R>>()

	var accumulator = mutableListOf<R>()
	val iterator = this.iterator()
	while (iterator.hasNext()) {
		val item = iterator.next()
		val shouldMakeChunk = chunkCondition(item)
		if (shouldMakeChunk) {
			result.add(accumulator)
			accumulator = mutableListOf()
		} else {
			accumulator.add(valueTransform(item))
		}
	}

	if (accumulator.isNotEmpty()) {
		result.add(accumulator)
	}

	return result
}

fun <T, R> Iterable<T>.mapToSet(transform: (T) -> R): Set<R> {
	if (this is Collection) {
		return when (size) {
			0 -> emptySet()
			1 -> setOf(transform(if (this is List) this[0] else iterator().next()))
			else -> mapTo(LinkedHashSet(size), transform)
		}
	}

	return mapTo(LinkedHashSet(), transform)
}