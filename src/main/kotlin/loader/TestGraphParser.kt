package main.kotlin.loader

import main.kotlin.model.PackageInfo
import java.nio.file.Files
import java.nio.file.Paths

/**
 * Парсер тестового репозитория
 * Формат: пакеты называются большими латинскими буквами
 * Каждая строка: PACKAGE: DEP1 DEP2 DEP3
 * или: PACKAGE -> DEP1, DEP2, DEP3
 */
object TestGraphParser {

    fun parse(filePath: String): Map<String, PackageInfo> {
        val path = Paths.get(filePath)
        if (!Files.exists(path)) {
            throw IllegalArgumentException("Test repository file not found: $filePath")
        }

        println("Loading test repository from: $filePath")
        val packages = mutableMapOf<String, PackageInfo>()

        Files.readAllLines(path).forEach { line ->
            val trimmed = line.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#")) return@forEach

            // Поддержка форматов:
            // A: B C D
            // A -> B, C, D
            // A B C
            val packageName: String
            val deps: List<String>

            when {
                ':' in trimmed -> {
                    val parts = trimmed.split(':', limit = 2)
                    packageName = parts[0].trim()
                    deps = if (parts.size > 1) {
                        parts[1].split(Regex("[,\\s]+"))
                            .map { it.trim() }
                            .filter { it.isNotEmpty() }
                    } else {
                        emptyList()
                    }
                }
                "->" in trimmed -> {
                    val parts = trimmed.split("->", limit = 2)
                    packageName = parts[0].trim()
                    deps = if (parts.size > 1) {
                        parts[1].split(Regex("[,\\s]+"))
                            .map { it.trim() }
                            .filter { it.isNotEmpty() }
                    } else {
                        emptyList()
                    }
                }
                else -> {
                    val parts = trimmed.split(Regex("\\s+"))
                    packageName = parts[0]
                    deps = parts.drop(1).filter { it.isNotEmpty() }
                }
            }

            if (packageName.isNotEmpty()) {
                packages[packageName] = PackageInfo(
                    name = packageName,
                    version = mutableSetOf("1.0"),
                    deps = deps
                )

                // Добавляем зависимости как пустые пакеты, если их еще нет
                deps.forEach { dep ->
                    if (!packages.containsKey(dep)) {
                        packages[dep] = PackageInfo(
                            name = dep,
                            version = mutableSetOf("1.0"),
                            deps = emptyList()
                        )
                    }
                }
            }
        }

        println("Loaded ${packages.size} packages from test repository")
        return packages
    }
}

