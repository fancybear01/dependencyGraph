package main.kotlin.loader

import main.kotlin.model.PackageInfo
import java.util.*

/**
 * Построение графа зависимостей с использованием BFS
 */
object DependencyGraphBuilder {


    //Строит граф зависимостей начиная с корневого пакета
    fun buildGraph(
        rootPackage: String,
        allPackages: Map<String, PackageInfo>,
        filterSubstring: String?
    ): Map<String, Set<String>> {

        val graph = mutableMapOf<String, MutableSet<String>>()
        val visited = mutableSetOf<String>()
        val queue: Queue<String> = LinkedList()

        // Проверяем, существует ли корневой пакет
        if (!allPackages.containsKey(rootPackage)) {
            println("Warning: Package '$rootPackage' not found in repository")
            return emptyMap()
        }

        // Функция проверки фильтра
        fun shouldExclude(pkgName: String): Boolean {
            return filterSubstring != null &&
                   filterSubstring.isNotBlank() &&
                   pkgName.contains(filterSubstring, ignoreCase = true)
        }

        // Инициализация BFS
        queue.offer(rootPackage)
        visited.add(rootPackage)

        println("\nBuilding dependency graph using BFS algorithm...")

        // BFS алгоритм
        while (queue.isNotEmpty()) {
            val current = queue.poll()

            // Пропускаем отфильтрованные пакеты
            if (shouldExclude(current)) {
                println("  Skipping filtered package: $current")
                continue
            }

            val packageInfo = allPackages[current]
            if (packageInfo == null) {
                graph[current] = mutableSetOf()
                continue
            }

            val deps = packageInfo.deps.filter { !shouldExclude(it) }
            graph[current] = deps.toMutableSet()

            // Добавляем зависимости в очередь
            for (dep in deps) {
                if (!visited.contains(dep)) {
                    visited.add(dep)
                    queue.offer(dep)
                }
            }
        }

        println("Graph built: ${graph.size} packages, ${visited.size} visited")
        return graph
    }

    /**
     * Находит все прямые зависимости пакета
     */
    fun getDirectDependencies(
        packageName: String,
        allPackages: Map<String, PackageInfo>
    ): List<String> {
        val pkg = allPackages[packageName] ?: return emptyList()
        return pkg.deps
    }
}

