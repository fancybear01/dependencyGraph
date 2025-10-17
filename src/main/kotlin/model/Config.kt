package main.kotlin.model


data class Config(
    val packageName: String,
    val urlAddress: String = "",
    val path: String? = null,
    val mode: Mode,
    val isASCII: Boolean,
    val substring: String? = null,
    val showLoadOrder: Boolean = false,
    val generateGraphviz: Boolean = false,
    val openImage: Boolean = false
) {
    fun printConfig() {
        println("=== Configuration ===")
        println("Package name: $packageName")
        println("Repository URL: ${if (urlAddress.isNotBlank()) urlAddress else "(not set)"}")
        println("Test repository path: ${path ?: "(not set)"}")
        println("Mode: $mode")
        println("ASCII tree output: $isASCII")
        println("Filter substring: ${substring ?: "(not set)"}")
        println("Show load order: $showLoadOrder")
        println("Generate Graphviz: $generateGraphviz")
        println("Open image: $openImage")
        println("=====================\n")
    }
}