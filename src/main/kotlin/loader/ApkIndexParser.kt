package main.kotlin.loader

import main.kotlin.model.PackageInfo
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URI
import java.util.zip.GZIPInputStream

object ApkIndexParser {
    private const val USER_AGENT = "DependencyGraphVisualizer/1.0"
    private const val TIMEOUT = 30000

    fun fetchAndParse(repoUrl: String): Map<String, PackageInfo> {
        // Убираем завершающий слэш
        val baseUrl = repoUrl.trimEnd('/')

        // Если URL уже содержит /x86_64, не добавляем его повторно
        val indexUrl = if (baseUrl.endsWith("/x86_64")) {
            "$baseUrl/APKINDEX.tar.gz"
        } else {
            "$baseUrl/x86_64/APKINDEX.tar.gz"
        }

        println("Fetching APKINDEX from: $indexUrl")

        val conn = URI.create(indexUrl).toURL().openConnection() as HttpURLConnection
        conn.requestMethod = "GET"
        conn.connectTimeout = TIMEOUT
        conn.readTimeout = TIMEOUT
        conn.setRequestProperty("User-Agent", USER_AGENT)

        val responseCode = conn.responseCode
        if (responseCode != 200) {
            throw Exception("Failed to fetch APKINDEX: HTTP $responseCode")
        }

        // Распаковываем gzip
        val gzipStream = GZIPInputStream(conn.inputStream)

        // Читаем tar архив и извлекаем файл APKINDEX
        val apkindexContent = extractApkIndexFromTar(gzipStream)

        return parseApkIndex(apkindexContent)
    }


    // Извлекает содержимое файла APKINDEX из tar архива
    private fun extractApkIndexFromTar(tarStream: InputStream): String {
        val buffer = ByteArray(512)

        while (true) {
            // Читаем заголовок tar (512 байт)
            val headerRead = tarStream.read(buffer)
            if (headerRead < 512) break

            // Имя файла находится в первых 100 байтах
            val fileName = String(buffer, 0, 100, Charsets.UTF_8).trim('\u0000', ' ')

            // Размер файла в байтах 124-135 (в восьмеричной системе)
            val sizeStr = String(buffer, 124, 12, Charsets.UTF_8).trim('\u0000', ' ')
            val fileSize = if (sizeStr.isNotEmpty()) sizeStr.toLongOrNull(8) ?: 0 else 0

            // Если это файл APKINDEX или APKINDEX.txt, читаем его содержимое
            if (fileName == "APKINDEX" || fileName.endsWith("/APKINDEX")) {
                val content = ByteArray(fileSize.toInt())
                var totalRead = 0
                while (totalRead < fileSize) {
                    val read = tarStream.read(content, totalRead, (fileSize - totalRead).toInt())
                    if (read == -1) break
                    totalRead += read
                }

                // Пропускаем выравнивание до 512 байт
                val padding = (512 - (fileSize % 512)) % 512
                tarStream.skip(padding)

                return String(content, Charsets.UTF_8)
            } else {
                // Пропускаем содержимое файла + выравнивание
                val blocksToSkip = (fileSize + 511) / 512
                tarStream.skip(blocksToSkip * 512)
            }
        }

        throw Exception("APKINDEX file not found in tar archive")
    }

    /**
     * Парсит содержимое APKINDEX
     * Формат: блоки пакетов, разделенные пустой строкой
     * Каждое поле: Ключ:Значение
     * P: имя пакета
     * V: версия
     * D: зависимости (через пробел)
     */
    private fun parseApkIndex(content: String): Map<String, PackageInfo> {
        val packages = mutableMapOf<String, PackageInfo>()
        var currentName: String? = null
        var currentVersion: String? = null
        var currentDeps: List<String> = emptyList()

        fun saveCurrentPackage() {
            if (currentName != null) {
                val existing = packages[currentName]
                if (existing != null) {
                    if (currentVersion != null) {
                        existing.version.add(currentVersion!!)
                    }
                } else {
                    packages[currentName!!] = PackageInfo(
                        name = currentName!!,
                        version = if (currentVersion != null) mutableSetOf(currentVersion!!) else mutableSetOf(),
                        deps = currentDeps
                    )
                }
            }
        }

        content.lines().forEach { line ->
            val trimmed = line.trim()

            if (trimmed.isEmpty()) {
                saveCurrentPackage()
                currentName = null
                currentVersion = null
                currentDeps = emptyList()
                return@forEach
            }

            if (!trimmed.contains(':')) return@forEach

            val key = trimmed.substringBefore(':')
            val value = trimmed.substringAfter(':').trim()

            when (key) {
                "P" -> currentName = value
                "V" -> currentVersion = value
                "D" -> currentDeps = parseDependencies(value)
            }
        }
        saveCurrentPackage() // Сохраняем последний пакет

        println("Loaded ${packages.size} packages from APKINDEX")
        return packages
    }

    /**
     * Парсит строку зависимостей
     * Формат: "dep1 dep2>=version dep3<version"
     * Убираем версионные ограничения, оставляем только имена пакетов
     */
    private fun parseDependencies(depString: String): List<String> {
        if (depString.isBlank()) return emptyList()

        return depString.split(Regex("\\s+"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { dep ->
                // Убираем версионные операторы и условия
                dep.split(Regex("[<>=!]"))[0].trim()
            }
            .filter { it.isNotEmpty() && !it.startsWith("so:") && !it.startsWith("pc:") && !it.startsWith("cmd:") }
            .distinct()
    }
}
