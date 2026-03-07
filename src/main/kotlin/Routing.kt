package com.example

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting(bookService: BookService) {
    install(StatusPages) {
        exception<Throwable> { call, cause ->
            call.respondText(text = "500: $cause" , status = HttpStatusCode.InternalServerError)
        }
    }
    routing {
        get("/health") {
            call.respond(HttpStatusCode.OK, mapOf("status" to "UP"))
        }

        route("/books") {
            post {
                val book = call.receive<Book>()
                val id = bookService.create(book)
                call.respond(HttpStatusCode.Created, mapOf("id" to id))
            }
            get {
                call.respond(HttpStatusCode.OK, bookService.readAll())
            }
            get ("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull() ?: return@get call.respond(HttpStatusCode.BadRequest)
                val book = bookService.read(id)
                if (book != null) call.respond(HttpStatusCode.OK, book)
                else call.respond(HttpStatusCode.NotFound)
            }

            put("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull() ?: return@put call.respond(HttpStatusCode.BadRequest)
                val book = call.receive<Book>()
                bookService.update(id, book)
                call.respond(HttpStatusCode.OK)
            }

            delete("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull() ?: return@delete call.respond(HttpStatusCode.BadRequest)
                bookService.delete(id)
                call.respond(HttpStatusCode.NoContent)
            }
        }
    }
}
