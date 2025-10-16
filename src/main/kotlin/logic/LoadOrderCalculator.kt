package main.kotlin.logic

import java.util.*

/**
 * Вычисление порядка загрузки пакетов с использованием топологической сортировки (алгоритм Кана)
 */
object LoadOrderCalculator {

    /**
     * Возвращает порядок загрузки пакетов (топологическая сортировка)
     * Пакеты без зависимостей загружаются первыми
     */
    fun calculateLoadOrder(graph: Map<String, Set<String>>): LoadOrderResult {
        if (graph.isEmpty()) {
            return LoadOrderResult(emptyList(), false)
        }

        // Проверяем наличие циклов
        val cycles = CycleDetector.findCycles(graph)
        val hasCycles = cycles.isNotEmpty()

        // Считаем количество зависимостей для каждого пакета
        val inDegree = mutableMapOf<String, Int>()

        // Инициализация - все пакеты в графе
        for (pkg in graph.keys) {
            inDegree.putIfAbsent(pkg, 0)
        }

        // Для каждой зависимости увеличиваем счетчик
        for ((pkg, deps) in graph) {
            // У pkg количество зависимостей = deps.size
            inDegree[pkg] = deps.size

            // Убеждаемся, что все зависимости тоже в карте
            for (dep in deps) {
                inDegree.putIfAbsent(dep, 0)
            }
        }

        // Алгоритм Кана для топологической сортировки
        val queue: Queue<String> = LinkedList()
        val result = mutableListOf<String>()

        // Находим все пакеты без зависимостей (степень входа = 0)
        for ((pkg, degree) in inDegree) {
            if (degree == 0) {
                queue.offer(pkg)
            }
        }

        while (queue.isNotEmpty()) {
            val current = queue.poll()
            result.add(current)

            // Для всех пакетов, которые зависят от current, уменьшаем степень
            for ((pkg, deps) in graph) {
                if (current in deps) {
                    inDegree[pkg] = (inDegree[pkg] ?: 0) - 1
                    if (inDegree[pkg] == 0) {
                        queue.offer(pkg)
                    }
                }
            }
        }

        // Если не все пакеты обработаны, значит есть циклы
        val allProcessed = result.size == inDegree.size

        return LoadOrderResult(result, hasCycles || !allProcessed)
    }

    /**
     * Альтернативный подход: DFS-based топологическая сортировка
     * Используется если алгоритм Кана не дал полного результата из-за циклов
     */
    fun calculateLoadOrderWithCycles(graph: Map<String, Set<String>>): List<String> {
        val visited = mutableSetOf<String>()
        val stack = mutableListOf<String>()
        val currentPath = mutableSetOf<String>()

        fun dfs(node: String) {
            if (currentPath.contains(node)) {
                // Обнаружен цикл, пропускаем
                return
            }
            if (visited.contains(node)) {
                return
            }

            visited.add(node)
            currentPath.add(node)

            // Посещаем зависимости (они должны быть загружены раньше)
            for (dep in graph[node].orEmpty()) {
                dfs(dep)
            }

            currentPath.remove(node)
            stack.add(node) // Добавляем в конец после обработки зависимостей
        }

        // Запускаем DFS для всех непосещенных узлов
        for (node in graph.keys) {
            if (!visited.contains(node)) {
                dfs(node)
            }
        }

        return stack
    }
}

/**
 * Результат расчета порядка загрузки
 */
data class LoadOrderResult(
    val order: List<String>,
    val hasCycles: Boolean
)
