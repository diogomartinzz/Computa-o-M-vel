package cm.exer.v1

open class Book(
    val title: String,
    val author: String,
    val publicationYear: Int,
    availableCopies: Int
) {
    var availableCopies: Int = availableCopies
        set(value) {
            if (value < 0) {
                println("Warning: Book is now out of stock!")
            } else {
                field = value
            }
        }

    val publicationEra: String
        get() = when {
            publicationYear < 1980 -> "Classic"
            publicationYear in 1980..2010 -> "Modern"
            else -> "Contemporary"
        }

    init {
        println("Book created: $title by $author")
    }

    open fun getStorageInfo(): String {
        return "Generic book storage information."
    }

    override fun toString(): String {
        return "Title: $title, Author: $author, Era: $publicationEra, Available Copies: $availableCopies"
    }
}