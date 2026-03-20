fun main() {
    println("1 - Soma")
    println("2 - Subtracao")
    println("3 - Multiplicacao")
    println("4 - Divisao")
    println("5 - AND")
    println("6 - OR")
    println("7 - NOT")
    println("8 - shl")
    println("9 - shr")
    print("Opcao: ")

    val op = readln().toInt()

    try {
        when (op) {
            1 -> {
                print("Numero 1: ")
                val a = readln().toDouble()
                print("Numero 2: ")
                val b = readln().toDouble()
                val r = a + b
                println("Decimal: $r")
            }

            2 -> {
                print("Numero 1: ")
                val a = readln().toDouble()
                print("Numero 2: ")
                val b = readln().toDouble()
                val r = a - b
                println("Decimal: $r")
            }

            3 -> {
                print("Numero 1: ")
                val a = readln().toDouble()
                print("Numero 2: ")
                val b = readln().toDouble()
                val r = a * b
                println("Decimal: $r")
            }

            4 -> {
                print("Numero 1: ")
                val a = readln().toDouble()
                print("Numero 2: ")
                val b = readln().toDouble()

                if (b == 0.0) {
                    println("Erro: divisao por zero")
                } else {
                    val r = a / b
                    println("Decimal: $r")
                }
            }

            5 -> {
                print("Valor 1 (true/false): ")
                val a = readln().toBoolean()
                print("Valor 2 (true/false): ")
                val b = readln().toBoolean()
                val r = a && b
                println("Booleano: $r")
            }

            6 -> {
                print("Valor 1 (true/false): ")
                val a = readln().toBoolean()
                print("Valor 2 (true/false): ")
                val b = readln().toBoolean()
                val r = a || b
                println("Booleano: $r")
            }

            7 -> {
                print("Valor (true/false): ")
                val a = readln().toBoolean()
                val r = !a
                println("Booleano: $r")
            }

            8 -> {
                print("Numero inteiro: ")
                val a = readln().toInt()
                print("Posicoes: ")
                val b = readln().toInt()
                val r = a shl b
                println("Decimal: $r")
                println("Hexadecimal: ${r.toString(16)}")
                println("Booleano: ${r != 0}")
            }

            9 -> {
                print("Numero inteiro: ")
                val a = readln().toInt()
                print("Posicoes: ")
                val b = readln().toInt()
                val r = a shr b
                println("Decimal: $r")
                println("Hexadecimal: ${r.toString(16)}")
                println("Booleano: ${r != 0}")
            }

            else -> {
                println("Opcao invalida")
            }
        }
    } catch (e: Exception) {
        println("Erro no input")
    }
}