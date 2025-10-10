package main.kotlin

data class Config(
    val packageName: String,
    val urlAddress: String,
    val mode: Mode,
    val isASCII: Boolean,
    val substring: String?
) {
    fun getProperties(): List<Pair<String, Any>> {
        return listOf(
            "packageName" to this.packageName,
            "urlAddress" to this.urlAddress,
            "mode" to this.mode,
            "isASCII" to this.isASCII,
            "substring" to (this.substring ?: "null")
        )
    }
}