package ru.vtb.study.postgres.kblog

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class KblogApplication

fun main(args: Array<String>) {
    runApplication<KblogApplication>(*args)
}
