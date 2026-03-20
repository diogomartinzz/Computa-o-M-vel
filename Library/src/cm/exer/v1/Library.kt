package cm.exer.v1

class Library(val name: String) {
    private val books = mutableListOf<Book>()

    // Adicionar um livro à biblioteca
    fun addBook(book: Book) {
        books.add(book)
        println("Book '${book.title}' by ${book.author} has been added to the library.")
        // Incrementa o contador de livros totais
        Companion.incrementBookCount()
    }

    // Empréstimo de um livro
    fun borrowBook(title: String) {
        val book = books.find { it.title == title }
        if (book != null && book.availableCopies > 0) {
            book.availableCopies--
            println("Successfully borrowed '$title'. Copies remaining: ${book.availableCopies}")
        } else {
            println("Sorry, '$title' is unavailable.")
        }
    }

    // Retornar um livro
    fun returnBook(title: String) {
        val book = books.find { it.title == title }
        if (book != null) {
            book.availableCopies++
            println("Book '$title' returned successfully. Copies available: ${book.availableCopies}")
        }
    }

    // Exibir todos os livros
    fun showBooks() {
        println("--- Library Catalog ---")
        books.forEach { println(it) }
    }

    // Buscar livros por autor
    fun searchByAuthor(author: String) {
        println("--- Search by Author ---")
        books.filter { it.author == author }.forEach { println(it) }
    }

    // Companion object para controle de livros
    companion object {
        private var totalBooksCreated = 0

        // Método para incrementar o contador de livros
        fun incrementBookCount() {
            totalBooksCreated++
        }

        // Método para obter o total de livros
        fun getTotalBooksCreated(): Int {
            return totalBooksCreated
        }
    }
}