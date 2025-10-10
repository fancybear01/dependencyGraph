package main.kotlin

fun main(args: Array<String>) {
    when (val parseResult = parseArguments(args)) {
        is ParseResult.ShowHelp -> {
            printUsage()
        }
        is ParseResult.Errors -> {
            parseResult.errors.forEach { error ->
                println("Error: ${error.message}")
            }
            println()
            printUsage()
        }
        is ParseResult.Success -> {
            parseResult.config.getProperties().forEach { (property, value) ->
                println("$property: $value")
            }
        }
    }
}