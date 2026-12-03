package day03

import java.io.File

val input = File("input/day03.txt").readLines()
data class Vec2(val x: Int, val y: Int) {
    operator fun plus(other: Vec2): Vec2 {
        return Vec2(x + other.x, y + other.y)
    }
}
data class Square(val origin: Vec2, val width: Int, val height: Int)

fun main() {
    println(input)
    val map = mutableMapOf<Vec2, Boolean>()
    for((row, rowContent) in input.withIndex()) {
        for((col, colContent) in rowContent.withIndex()) {
            map[Vec2(col, row)] = colContent == '#'
        }
    }
    println(map)
    var sum = 0
    for(origin in map.filter { it.value }.map { it.key }) {
        for(potentialSize in 1..input.first().length) {
            val corners = listOf(origin, origin + Vec2(potentialSize, 0), origin + Vec2(0, potentialSize), origin + Vec2(potentialSize, potentialSize))
            if(corners.all { map[it] ?: false }) {
                // it's a square!
                sum++
            }
        }
    }
    println(sum)
}