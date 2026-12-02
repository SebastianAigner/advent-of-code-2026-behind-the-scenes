import day02.input
import java.io.File

val input = File("day02.input/day01.txt").readLines().map { it.toInt() }

fun main() {
    input.groupingBy { it }
        .eachCount()
        .toList()
        .sortedByDescending { it.second }
        .take(3)
        .map { it.first }
        .fold(1) { acc, i -> acc * i.toInt() }
        .also(::println)
}
