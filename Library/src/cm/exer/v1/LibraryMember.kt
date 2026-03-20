package cm.exer.v1

data class LibraryMember(
    val name: String,
    val membershipId: String,
    val borrowedBooks: List<String>
)