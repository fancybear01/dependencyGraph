package main.kotlin.model

data class PackageInfo(
    val name: String,
    val version: MutableSet<String> = mutableSetOf(),
    val deps: List<String> = emptyList()
)
