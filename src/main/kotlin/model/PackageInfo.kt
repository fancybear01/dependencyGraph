package main.kotlin.model

data class PackageInfo(
    val name: String,
    val version: String? = null,
    val deps: List<String> = emptyList()
)
