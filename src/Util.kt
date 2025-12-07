inline fun <T> Sequence<T>.splitWhen(crossinline splitOnElement: (T) -> Boolean): Sequence<Sequence<T>> =
    sequence {
        // create an iterator to save the states across the sequences
        val iter = this@splitWhen.iterator()
        // when the iterator has not been fully iterated, create a new sequence to continue iterating it
        while (iter.hasNext()) {
            yield(
                sequence {
                    // continue iterating the iter instead of starting from beginning
                    while (iter.hasNext()) {
                        val value = iter.next()
                        if (!splitOnElement(value)) {
                            yield(value)
                        } else { // should split here, we end the sequence, and the outer while will create a new sequence
                            break
                        }
                    }
                },
            )
        }
    }

fun Iterable<String>.splitEmptyLines() = asSequence().splitWhen { it.isEmpty() }

fun Sequence<String>.splitEmptyLines() = splitWhen { it.isEmpty() }

/**
 * Transpose the list.
 *
 * For example, from:
 *
 * ```
 * [ { 1, 2, 3 },
 *   { 4, 5, 6 },
 *   { 7, 8, 9 } ]
 * ```
 *
 * into:
 *
 * ```
 * [ { 1, 4, 7 },
 *   { 2, 5, 8 },
 *   { 3, 6, 9 } ]
 * ```
 */
inline fun <reified T, L : Iterable<T>> Iterable<L>.transpose(): List<List<T?>> {
    // measure
    val self = this.map { it.toList() }.toList()
    val width = self.maxOf { it.count() }
    val height = self.count()
    // construct
    return List(width) { y ->
        List(height) { x ->
            self.getOrNull(x)?.getOrNull(y)
        }
    }
}

/**
 * Ensure that all inner lists has a same element count.
 */
fun <T> List<List<T?>>.ensureMatrix(): List<List<T>> {
    val width = maxOf { it.size }
    forEachIndexed { index, row ->
        check(row.size == width) { "Row $index has insufficient elements ${row.size}, expected $width" }
    }

    @Suppress("UNCHECKED_CAST")
    return this as List<List<T>>
}

fun Iterable<Int>.sumToLong(): Long = fold(0L) { sum, element -> sum + element }

fun Iterable<Int>.mulToLong(): Long = fold(1L) { sum, element -> sum * element }

@JvmName("longSumToLong")
fun Iterable<Long>.sumToLong(): Long = fold(0L) { sum, element -> sum + element }

@JvmName("longMulToLong")
fun Iterable<Long>.mulToLong(): Long = fold(1L) { sum, element -> sum * element }

inline fun <K, V, KR> List<Pair<K, V>>.mapKeys(crossinline transform: (K, V) -> KR): List<Pair<KR, V>> =
    map { (key, value) -> transform(key, value) to value }

inline fun <K, V, VR> List<Pair<K, V>>.mapValues(crossinline transform: (K, V) -> VR): List<Pair<K, VR>> =
    map { (key, value) -> key to transform(key, value) }

fun <A, R> ((A) -> R).memoize(): ((A) -> R) {
    val cache = mutableMapOf<A, R>()
    return { a -> cache.getOrPut(a) { this(a) } }
}

fun <A1, A2, R> ((A1, A2) -> R).memoize(): ((A1, A2) -> R) {
    val cache = mutableMapOf<A1, (A2) -> R>()
    return { a1, a2 -> cache.getOrPut(a1) { { a2: A2 -> this(a1, a2) }.memoize() }(a2) }
}

fun <A1, A2, A3, R> ((A1, A2, A3) -> R).memoize(): ((A1, A2, A3) -> R) {
    val cache = mutableMapOf<A1, (A2, A3) -> R>()
    return { a1, a2, a3 -> cache.getOrPut(a1) { { a2: A2, a3: A3 -> this(a1, a2, a3) }.memoize() }(a2, a3) }
}
