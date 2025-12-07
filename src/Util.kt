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
