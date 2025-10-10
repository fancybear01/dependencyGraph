package main.kotlin.loader

import main.kotlin.model.PackageInfo
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path

class TestGraphLoader(
    private val path: String
) : RepoLoader {
    override fun load(): Map<String, PackageInfo> {
        val lines = Files.readAllLines(Path.of(path), StandardCharsets.UTF_8)
        val depsMap = mutableMapOf<String, MutableList<String>>()

        for (line in lines) {
            if (line.isEmpty()) continue
            val parts = line.split(":")
            val name = parts[0].trim()
            val deps = if (parts.size > 1) {
                parts[1].split(Regex("[,\\s]+")).filter { it.isNotBlank() }
            } else emptyList()

            depsMap.computeIfAbsent(name) { mutableListOf() }.addAll(deps)
            deps.forEach { d -> depsMap.computeIfAbsent(d) { mutableListOf() } }
        }
        return depsMap.mapValues { (k, v) -> PackageInfo(k, deps = v.distinct()) }
    }
}