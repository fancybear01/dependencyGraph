package main.kotlin

import java.lang.Error

sealed class ParseResult {
    data class Success(val config: Config) : ParseResult()
    data class Errors(val errors: List<Error>) : ParseResult()
    data object ShowHelp : ParseResult()
}