package day02

import java.io.File

val input = File("input/day02.txt").readText()
val map = "roygbv".repeat(100000)
fun part1() {
    println(input)
    var pos = 0
    var sum = 0
    for (nextChar in input) {
        val newIndex = map.indexOf(nextChar, pos + 1)
        if (newIndex == -1) error("not found")
        val distToNewIndex = newIndex - pos
        sum += distToNewIndex
        pos = newIndex
    }
    println(sum)
}

fun main() {
    val validMoves = input.toMutableList()
    println(validMoves)
    var pos = 0
    var sum = 0
    while(validMoves.isNotEmpty()) {
        val maximumPossibleDistanceChar = validMoves.maxBy { map.indexOf(it, pos + 1) }
        println("from $pos, $maximumPossibleDistanceChar is best")
        val newIndex = map.indexOf(maximumPossibleDistanceChar, pos + 1)
        validMoves.remove(maximumPossibleDistanceChar)
        if (newIndex == -1) error("not found")
        val distToNewIndex = newIndex - pos
        sum += distToNewIndex
        pos = newIndex
    }
    println(sum)
}

