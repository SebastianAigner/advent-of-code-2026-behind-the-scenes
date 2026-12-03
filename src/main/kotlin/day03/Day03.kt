package day03

import java.io.File
import kotlin.math.absoluteValue
import kotlin.math.sqrt

val input = File("input/day03.txt").readLines()
data class Vec2(val x: Int, val y: Int) {
    operator fun plus(other: Vec2): Vec2 {
        return Vec2(x + other.x, y + other.y)
    }
    operator fun minus(other: Vec2): Vec2 {
        return Vec2(x - other.x, y - other.y)
    }
    fun dot(other: Vec2): Int {
        return this.x * other.x + this.y * other.y
    }
    fun length(): Double {
        return sqrt((this.x * this.x + this.y * this.y).toDouble())
    }

    override fun toString(): String {
        return "[$x,$y]"
    }
}
data class Square(val origin: Vec2, val width: Int, val height: Int)

fun mainX() {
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

data class CornerSquare(val corners: Set<Vec2>) {
    override fun toString(): String {
        return "SQ($corners)"
    }
}
data class RightTriangle(val corners: Set<Vec2>)

fun main() {
    println(input)
    val map = mutableMapOf<Vec2, Boolean>()

    for((row, rowContent) in input.withIndex()) {
        for((col, colContent) in rowContent.withIndex()) {
            map[Vec2(col, row)] = colContent == '#'
        }
    }
    val filled = map.filter { it.value }.map { it.key }
    var sum = 0
    val triangles = mutableSetOf<RightTriangle>()
    val squares = mutableSetOf<CornerSquare>()
    println("beginning descent...")
    println(filled)
    for(origin in filled) {
        for(one in filled - origin) {
            for(two in buildList {
                addAll(filled)
                remove(origin)
                remove(one)
            }) {
                val originToOne = one - origin
                val originToTwo = two - origin
                if((originToOne.length() - originToTwo.length()).absoluteValue < 0.002) {
                    // they have equal lengths
                    // probably this is already enough, given that things are axis aligned?
                    // anyway, we check for the dot product regardless.
                    if(originToOne.dot(originToTwo) == 0) {
                        // right angle. jackpot
                        triangles.add(RightTriangle(setOf(origin, one, two)))
                        val three = one + originToTwo
                        if(three in filled) {
                            squares.add(CornerSquare(setOf(origin, one, two, three)))
                        }
                    }
                }
            }
        }
    }
    println(triangles.size)
    println(sum)
    println(squares.size)
    println(squares.filter { it.corners.size == 4 }.size)
//    println(squares)
}