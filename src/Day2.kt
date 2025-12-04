fun main() {
    val regex = Regex("^(\\d+)-(\\d+)$")
    val ranges =
        P1.split(",").map { rangeStr ->
            val matchResult = regex.find(rangeStr) ?: error("Invalid input: $rangeStr")
            val left = matchResult.groupValues[1].toLong()
            val right = matchResult.groupValues[2].toLong()
            left..right
        }
    var sum = 0L
    // get all numbers in the ranges and check
    ranges.asSequence().flatten().forEach { value ->
        val str = value.toString()
        if (checkRepeat(str)) {
            // println("Found $str")
            sum += value
        }
    }
    println("Sum of all: $sum")
}

private fun checkRepeat(
    str: String,
    patternLength: Int = 0,
): Boolean {
    if (patternLength == 0) {
        // check from length 1 to half of str
        return (1..str.length / 2).any { length -> checkRepeat(str, length) }
    }

    // must be able to split into n parts with same length
    if (str.length % patternLength != 0) return false // <-- this actually doesn't matter, but may be faster
    // split the strings into n parts with pattern length.
    val parts = str.chunked(patternLength)
    return parts.all { it == parts[0] }
}

private const val P0 =
    "11-22,95-115,998-1012,1188511880-1188511890,222220-222224,1698522-1698528,446443-446449,38593856-38593862,565653-565659,824824821-824824827,2121212118-2121212124"

private const val P1 =
    "199617-254904,7682367-7856444,17408-29412,963327-1033194,938910234-938964425,3207382-3304990,41-84,61624-105999,1767652-1918117,492-749,85-138,140-312,2134671254-2134761843,2-23,3173-5046,16114461-16235585,3333262094-3333392446,779370-814446,26-40,322284296-322362264,6841-12127,290497-323377,33360-53373,823429-900127,17753097-17904108,841813413-841862326,518858-577234,654979-674741,773-1229,2981707238-2981748769,383534-468118,587535-654644,1531-2363"
