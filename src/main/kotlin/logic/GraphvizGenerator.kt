package main.kotlin.logic

import java.io.File

/**
 * Генератор диаграмм Graphviz для визуализации графа зависимостей
 */
object GraphvizGenerator {

    private const val OUTPUT_DIR = "output"

    init {
        // Создаём папку для выходных файлов при первом использовании
        File(OUTPUT_DIR).mkdirs()
    }

    /**
     * Генерирует DOT-файл для Graphviz
     */
    fun generateDotFile(
        graph: Map<String, Set<String>>,
        rootPackage: String,
        cycles: List<List<String>>,
        outputPath: String = "dependency_graph.dot"
    ): String {
        // Сохраняем в папку output
        val fullPath = "$OUTPUT_DIR/$outputPath"
        val cycleEdges = findCycleEdges(cycles)

        val dotContent = buildString {
            appendLine("digraph DependencyGraph {")
            appendLine("    // Settings of the graph")
            appendLine("    rankdir=LR;")
            appendLine("    node [shape=box, style=rounded, fontname=\"Arial\"];")
            appendLine("    edge [fontname=\"Arial\", fontsize=10];")
            appendLine()
            appendLine("    // Legend")
            appendLine("    subgraph cluster_legend {")
            appendLine("        label=\"Legend\";")
            appendLine("        style=dashed;")
            appendLine("        legend_root [label=\"Root Package\", fillcolor=lightblue, style=\"rounded,filled\"];")
            appendLine("        legend_normal [label=\"Dependency\", fillcolor=lightgray, style=\"rounded,filled\"];")
            appendLine("        legend_cycle [label=\"In Cycle\", fillcolor=salmon, style=\"rounded,filled\"];")
            appendLine("        legend_root -> legend_normal [label=\"depends on\", style=solid];")
            appendLine("        legend_normal -> legend_cycle [label=\"cycle\", style=dashed, color=red];")
            appendLine("    }")
            appendLine()
            appendLine("    // Nodes")

            // Найдем все пакеты, участвующие в циклах
            val packagesInCycles = cycles.flatten().toSet()

            graph.keys.sorted().forEach { pkg ->
                val color = when {
                    pkg == rootPackage -> "lightblue"
                    pkg in packagesInCycles -> "salmon"
                    else -> "lightgray"
                }
                appendLine("    \"$pkg\" [fillcolor=$color, style=\"rounded,filled\"];")
            }

            appendLine()
            appendLine("    // Edges (dependency)")

            graph.toSortedMap().forEach { (pkg, deps) ->
                if (deps.isEmpty()) {
                    appendLine("    // \"$pkg\" -> (no dependencies)")
                } else {
                    deps.sorted().forEach { dep ->
                        val edge = pkg to dep
                        if (edge in cycleEdges) {
                            appendLine("    \"$pkg\" -> \"$dep\" [color=red, style=dashed, penwidth=2];")
                        } else {
                            appendLine("    \"$pkg\" -> \"$dep\";")
                        }
                    }
                }
            }

            appendLine("}")
        }

        File(fullPath).writeText(dotContent)
        return fullPath
    }

    /**
     * Генерирует DOT-содержимое для вывода на экран
     */
    fun generateDotContent(
        graph: Map<String, Set<String>>,
        rootPackage: String,
        cycles: List<List<String>>
    ): String {
        val cycleEdges = findCycleEdges(cycles)

        return buildString {
            appendLine("digraph DependencyGraph {")
            appendLine("    rankdir=LR;")
            appendLine("    node [shape=box, style=rounded];")
            appendLine()

            // Найдем все пакеты в циклах
            val packagesInCycles = cycles.flatten().toSet()

            // Узлы с цветами
            graph.keys.sorted().forEach { pkg ->
                val attrs = mutableListOf<String>()
                when {
                    pkg == rootPackage -> attrs.add("fillcolor=lightblue, style=\"rounded,filled\"")
                    pkg in packagesInCycles -> attrs.add("fillcolor=salmon, style=\"rounded,filled\"")
                    else -> attrs.add("style=rounded")
                }
                val attrStr = if (attrs.isNotEmpty()) " [${attrs.joinToString(", ")}]" else ""
                appendLine("    \"$pkg\"$attrStr;")
            }

            appendLine()

            // Рёбра
            graph.toSortedMap().forEach { (pkg, deps) ->
                deps.sorted().forEach { dep ->
                    val edge = pkg to dep
                    if (edge in cycleEdges) {
                        appendLine("    \"$pkg\" -> \"$dep\" [color=red, style=dashed];")
                    } else {
                        appendLine("    \"$pkg\" -> \"$dep\";")
                    }
                }
            }

            appendLine("}")
        }
    }

    /**
     * Находит все рёбра, участвующие в циклах
     */
    private fun findCycleEdges(cycles: List<List<String>>): Set<Pair<String, String>> {
        val edges = mutableSetOf<Pair<String, String>>()
        cycles.forEach { cycle ->
            for (i in cycle.indices) {
                val from = cycle[i]
                val to = cycle[(i + 1) % cycle.size]
                edges.add(from to to)
            }
        }
        return edges
    }

    /**
     * Пытается сгенерировать изображение с помощью Graphviz (если установлен)
     */
    fun tryGenerateImage(
        dotFilePath: String,
        outputImagePath: String = "dependency_graph.png",
        dotExecutable: String = "dot"
    ): Boolean {
        return try {
            val process = ProcessBuilder(dotExecutable, "-Tpng", dotFilePath, "-o", outputImagePath)
                .redirectErrorStream(true)
                .start()

            val exitCode = process.waitFor()

            if (exitCode == 0) {
                println("Graphviz image generated: $outputImagePath")
                true
            } else {
                val error = process.inputStream.bufferedReader().readText()
                println("Graphviz failed with exit code: $exitCode")
                if (error.isNotBlank()) println("Error: $error")
                false
            }
        } catch (e: Exception) {
            println("Graphviz not available: ${e.message}")
            println("Ensure Graphviz is installed and 'dot' is in PATH, or specify full path.")
            println("Install Graphviz: https://graphviz.org/download/")
            println("On Windows, add to PATH: C:\\Program Files\\Graphviz\\bin")
            false
        }
    }

    /**
     * Пытается открыть изображение в системном просмотрщике
     */
    fun tryOpenImage(imagePath: String): Boolean {
        return try {
            val os = System.getProperty("os.name").lowercase()
            val process = when {
                os.contains("win") -> ProcessBuilder("cmd", "/c", "start", imagePath)
                os.contains("mac") -> ProcessBuilder("open", imagePath)
                else -> ProcessBuilder("xdg-open", imagePath)
            }.start()

            println("✓ Opening image in default viewer...")
            true
        } catch (e: Exception) {
            println("✗ Could not open image: ${e.message}")
            false
        }
    }
}
