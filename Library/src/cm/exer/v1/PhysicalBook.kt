package cm.exer.v1
class PhysicalBook(
    title: String,
    author: String,
    publicationYear: Int,
    availableCopies: Int,
    val weight: Int,
    val hasHardcover: Boolean
) : Book(title, author, publicationYear, availableCopies) {

    override fun getStorageInfo(): String {
        return "Physical book: $weight grams, Hardcover: $hasHardcover"
    }

    override fun toString(): String {
        return super.toString() + ", Storage: ${getStorageInfo()}"
    }
}