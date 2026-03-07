package com.example

import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import org.jetbrains.exposed.sql.transactions.transaction

@Serializable
data class Book (
    val id: Int? = null,
    val title: String,
    val author: String,
    val publishedYear: Int
)

class BookService(database: Database) {
    object Books : Table() {
        val id = integer("id").autoIncrement()
        val title = varchar("title", 255)
        val author = varchar("author", 255)
        val publishedYear = integer("published_year")

        override val primaryKey = PrimaryKey(id)
    }

    init {
        transaction(database) {
            SchemaUtils.create(Books)
        }
    }

    suspend fun create(book: Book): Int = dbQuery {
        Books.insert {
            it[title] = book.title
            it[author] = book.author
            it[publishedYear] = book.publishedYear
        }[Books.id]
    }

    suspend fun read(id: Int): Book? = dbQuery {
        Books.selectAll()
            .where { Books.id eq id }
            .map { Book(it[Books.id], it[Books.title], it[Books.author], it[Books.publishedYear]) }
            .singleOrNull()
    }

    suspend fun readAll(): List<Book> = dbQuery {
        Books.selectAll()
            .map { Book(it[Books.id], it[Books.title], it[Books.author], it[Books.publishedYear]) }
    }

    suspend fun update(id: Int, book: Book) {
        dbQuery {
            Books.update({ Books.id eq id}) {
                it[title] = book.title
                it[author] = book.author
                it[publishedYear] = book.publishedYear
            }
        }
    }

    suspend fun delete(id: Int) {
        dbQuery {
            Books.deleteWhere { Books.id eq id }
        }
    }

    private suspend fun <T> dbQuery(block: suspend () -> T): T = newSuspendedTransaction(Dispatchers.IO) { block() }
}