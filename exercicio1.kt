fun main() {
    val a = IntArray(50) { (it + 1) * (it + 1) }
    val b = (1..50).map { it * it }
    val c = Array(50) { (it + 1) * (it + 1) }

    println("a)")
    println(a.joinToString())

    println("b)")
    println(b.joinToString())

    println("c)")
    println(c.joinToString())
}