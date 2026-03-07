package com.example

import io.ktor.server.application.*
import org.jetbrains.exposed.sql.*

fun Application.configureDatabases(): BookService {
    val url = environment.config.property("postgres.url").getString()
    val user = environment.config.property("postgres.user").getString()
    val password = environment.config.property("postgres.password").getString()

    val database = Database.connect(url = url, user = user, password = password)
    return BookService(database)
}
