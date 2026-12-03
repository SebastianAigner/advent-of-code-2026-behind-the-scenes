package day03r

import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.absoluteValue
import kotlin.math.sqrt
import kotlin.time.measureTime


data class Vec2(val x: Int, val y: Int) {
    operator fun plus(other: Vec2) = Vec2(x + other.x, y + other.y)

    operator fun minus(other: Vec2) = Vec2(x - other.x, y - other.y)

    fun dot(other: Vec2) = x * other.x + y * other.y

    fun length() = sqrt((x * x + y * y).toDouble())

    override fun toString() = "[$x,$y]"
}

val input = File("input/day03.txt").readLines()
val map = buildMap {
    for ((row, rowContent) in input.withIndex()) {
        for ((col, colContent) in rowContent.withIndex()) {
            put(Vec2(col, row), colContent == '#')
        }
    }
}

val trees = map.filterValues { it }.keys


suspend fun main() {
    println(measureTime { part1() })
    println(measureTime { part2() })
    println(measureTime { part2cr() })
}

fun part1() {
    val sum = trees.sumOf { origin ->
        (1..input.first().length).count { potentialSize ->
            val corners = listOf(
                origin,
                origin + Vec2(potentialSize, 0),
                origin + Vec2(0, potentialSize),
                origin + Vec2(potentialSize, potentialSize)
            )

            corners.all { map[it] == true }
        }
    }
    println(sum)
}

data class CornerSquare(val corners: Set<Vec2>) {
    override fun toString() = "SQ($corners)"
}

fun part2() {
    val squares = mutableSetOf<CornerSquare>()
    println("beginning descent...")
    for (origin in trees) {
        for (one in trees - origin) {
            for (two in trees - origin - one) {
                val originToOne = one - origin
                val originToTwo = two - origin
                if ((originToOne.length() - originToTwo.length()).absoluteValue < 0.002) {
                    // they have equal lengths
                    // but aren't necessarily right angled
                    // so we check for the dot product.
                    if (originToOne.dot(originToTwo) == 0) {
                        // right angle. jackpot
                        val three = one + originToTwo
                        if (three in trees) {
                            squares += CornerSquare(setOf(origin, one, two, three))
                        }
                    }
                }
            }
        }
    }
    println(squares.size)
}


suspend fun part2cr() {
    val squares = ConcurrentHashMap.newKeySet<CornerSquare>()
    println("beginning descent...")
    coroutineScope {
        for (origin in trees) {
            launch {
                for (one in trees - origin) {
                    for (two in trees - origin - one) {
                        val originToOne = one - origin
                        val originToTwo = two - origin
                        if ((originToOne.length() - originToTwo.length()).absoluteValue < 0.002) {
                            // they have equal lengths
                            // but aren't necessarily right angled
                            // so we check for the dot product.
                            if (originToOne.dot(originToTwo) == 0) {
                                // right angle. jackpot
                                val three = one + originToTwo
                                if (three in trees) {
                                    squares += CornerSquare(setOf(origin, one, two, three))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    println(squares.size)
}