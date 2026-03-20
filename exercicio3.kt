fun main() {
    var altura = 100.0
    val lista = mutableListOf<Double>()

    while (altura >= 1 && lista.size < 15) {
        lista.add(altura)
        altura = altura * 0.6
    }

    for (i in lista) {
        print("%.2f ".format(i))
    }
}