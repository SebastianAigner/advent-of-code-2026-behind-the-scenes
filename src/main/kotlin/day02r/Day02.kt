package day02r

import java.io.File

val input = File("input/day02.txt").readText()


object Map {
    val pattern = "roygbv"
    fun getCharacterAtCoordinate(idx: Int): Char {
        return pattern[idx % pattern.length]
    }

    fun indexOfCharacter(c: Char, startIndex: Int): Int {
        var offset = 0
        do {
            if (getCharacterAtCoordinate(startIndex + offset) == c) return startIndex + offset
            offset++
        } while (true)
    }

    fun indexOfCharacterFast(c: Char, startIndex: Int): Int {
        val targetIndex = pattern.indexOf(c)
        val currIndex = startIndex % pattern.length
        val difference = when {
            currIndex < targetIndex -> {
                targetIndex - currIndex
            }

            currIndex == targetIndex -> {
                // won't actually be hit
                0
            }

            else -> {
                // our current index is larger than our target index.
                val costToWrapAround = pattern.length - currIndex
                costToWrapAround + targetIndex
            }
        }
        return startIndex + difference
    }

    val doubledPattern = pattern + pattern

    fun indexOfCharacterFastAndSimple(c: Char, startIndex: Int): Int {
        val targetIndex = doubledPattern.indexOf(c, startIndex % pattern.length)
        val currIndex = startIndex % pattern.length
        val difference = targetIndex - currIndex
        return startIndex + difference
    }
}

fun part1() {
    println(input)
    var pos = 0
    var sum = 0
    for (nextChar in input) {
        val newIndex = Map.indexOfCharacter(nextChar, pos + 1)
        val distToNewIndex = newIndex - pos
        sum += distToNewIndex
        pos = newIndex
    }
    println(sum)
}

fun part2alt() {
    val validMoves = input.groupingBy { it }.eachCount().toMutableMap()
    println(validMoves)
    var pos = 0
    var sum = 0
    while (validMoves.any { it.value > 0 }) {
        val maximumPossibleDistanceChar = validMoves.maxBy {
            if (it.value <= 0) return@maxBy 0
            Map.indexOfCharacter(it.key, pos + 1)
        }
        val newIndex = Map.indexOfCharacter(maximumPossibleDistanceChar.key, pos + 1)
        validMoves[maximumPossibleDistanceChar.key] = maximumPossibleDistanceChar.value - 1
        val distToNewIndex = newIndex - pos
        sum += distToNewIndex
        pos = newIndex
    }
    println(sum)
}


fun part2() {
    val validMoves = input.toMutableList()
    var pos = 0
    var sum = 0
    while (validMoves.isNotEmpty()) {
        val maximumPossibleDistanceChar = validMoves.maxBy { Map.indexOfCharacter(it, pos + 1) }
        println("best char is $maximumPossibleDistanceChar")
        val newIndex = Map.indexOfCharacter(maximumPossibleDistanceChar, pos + 1)
        validMoves.remove(maximumPossibleDistanceChar)
        val distToNewIndex = newIndex - pos
        sum += distToNewIndex
        pos = newIndex
    }
    println(sum)
}

fun main() {
    val rawValidMoves = input.groupingBy { it }.eachCount().toList()
    println(rawValidMoves)
    // with n moves from a -> a, they each have length of Map.pattern.length
    // then we have one move from a -> X, which has length of
    //    if(Map.pattern.indexOf(X) > Map.pattern.indexOf(a)) indexOf(X) - indexOf(a)
    //    else: wrapAroundCost = Map.pattern.length - Map.pattern.indexOf(a); wrapAroundCost + indexOf(X)
    // then we continue with moves from X -> X until exhausted, Map.pattern.length each
    // until we have all of them exhausted
    var sum = 0
    // the order in which we continue walking through the other valid moves is determined by their respective max
    // distance to whatever our first character was.
    val validMoves = rawValidMoves.sortedBy {
        (Map.pattern + Map.pattern.first()).reversed().indexOf(it.first)
    }
    // we have the first jump, which is from index zero (for our pattern, always an r) to our first letter.
    // (which, at max, may be jumping to the same latter we started on, i.e. yet another r.)
    sum += (Map.pattern + Map.pattern.first()).indexOfLast { it == validMoves.first().first }

    for (idx in validMoves.indices) {
        val (charType, charCount) = validMoves[idx]
        // let's say we have 17 a's. that means we have 16 a->a style transitions.
        val thisCharToThisChar = Map.pattern.length * (charCount - 1)
        sum += thisCharToThisChar
        // then, we might be done.
        if (idx == validMoves.lastIndex) {
            break
        }
        // here, we transition to a new char type.
        val xChar = validMoves[idx + 1].first
        val xIdx = Map.pattern.indexOf(xChar)
        val aIdx = Map.pattern.indexOf(charType)
        val aToX = if (xIdx > aIdx) {
            xIdx - aIdx
        } else {
            val wrapAroundCost = Map.pattern.length - aIdx
            wrapAroundCost + xIdx
        }
        sum += aToX
        // we have successfully wrapped. we loop until we're through with everything.
    }
    println(sum)
}