package main.kotlin.model

import main.kotlin.model.Config
import java.lang.Error

sealed class ParseResult {
    data class Success(val config: Config) : ParseResult()
    data class Error(val message: String) : ParseResult()
    data object ShowHelp : ParseResult()
}