package com.storyteller_f

import io.ktor.server.application.*
import io.ktor.server.netty.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.r2dbc.R2dbcDatabase
import org.jetbrains.exposed.v1.r2dbc.SchemaUtils
import org.jetbrains.exposed.v1.r2dbc.insert
import org.jetbrains.exposed.v1.r2dbc.select
import org.jetbrains.exposed.v1.r2dbc.transactions.suspendTransaction

object Cities : Table() {
    val id = integer("id").autoIncrement()
    val name = varchar("name", 50)

    override val primaryKey = PrimaryKey(id)
}

fun main(args: Array<String>) {
    val h2dbFromFile = R2dbcDatabase.connect("r2dbc:h2:file:///./myh2file")
    runBlocking {
        suspendTransaction(h2dbFromFile) {
            SchemaUtils.create(Cities)
            Cities.insert {
                it[name] = "h2"
            }
        }
    }
    EngineMain.main(args)
}

fun Application.module() {
    val db = R2dbcDatabase.connect("r2dbc:h2:file:///./myh2file")
    routing {
        get("/") {
            try {
                val text = suspendTransaction(db) {
                    Cities.select(Cities.id, Cities.name).where {
                        Cities.id eq 1
                    }.toList().map {
                        it[Cities.id] to it[Cities.name]
                    }
                }.joinToString(",")
                call.respondText(text)
            } catch (e: Exception) {
                call.respondText {
                    e.stackTraceToString()
                }
            }
        }
    }
}

