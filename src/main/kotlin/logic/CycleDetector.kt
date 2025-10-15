package main.kotlin.logic

object CycleDetector {
    fun findCycles(graph: Map<String, Set<String>>): List<List<String>> {
        val visited = mutableSetOf<String>()
        val stack = ArrayDeque<String>()
        val onStack = mutableSetOf<String>()
        val result = mutableSetOf<List<String>>()

        fun dfs(v: String) {
            visited.add(v)
            stack.addLast(v)
            onStack.add(v)
            for (w in graph[v].orEmpty()) {
                if (!visited.contains(w)) {
                    dfs(w)
                } else if (onStack.contains(w)) {
                    val cycle = stack.dropWhile { it != w } + w
                    val norm = normalizeCycle(cycle)
                    result.add(norm)
                }
            }
            onStack.remove(v)
            stack.removeLast()
        }

        graph.keys.forEach { if (!visited.contains(it)) dfs(it) }
        return result.toList()
    }

    private fun normalizeCycle(cycle: List<String>): List<String> {
        if (cycle.size < 2) return cycle
        val base = cycle.dropLast(1)
        val minIdx = base.indices.minByOrNull { base[it] } ?: 0
        val rotated = base.drop(minIdx) + base.take(minIdx)
        return rotated + rotated.first()
    }
}
