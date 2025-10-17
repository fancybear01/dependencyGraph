package main.kotlin.cli

import main.kotlin.loader.ApkIndexParser
import main.kotlin.loader.TestGraphParser
import main.kotlin.loader.DependencyGraphBuilder
import main.kotlin.logic.CycleDetector
import main.kotlin.logic.TreePrinter
import main.kotlin.logic.DependencyResolver
import main.kotlin.logic.LoadOrderCalculator
import main.kotlin.logic.GraphvizGenerator
import main.kotlin.model.Config
import main.kotlin.model.Mode
import main.kotlin.model.ParseResult
import main.kotlin.util.parseArguments
import main.kotlin.util.printUsage

fun main(args: Array<String>) {
    when (val res = parseArguments(args)) {
        is ParseResult.Error -> {
            println(res.message)
            println()
            printUsage()
            return
        }
        is ParseResult.ShowHelp -> {
            printUsage()
            return
        }
        is ParseResult.Success -> runWithConfig(res.config)
    }
}

private fun runWithConfig(config: Config) {
    config.printConfig()

    try {
        val allPackages = when (config.mode) {
            Mode.REAL -> {
                println("Loading packages from Alpine Linux repository...")
                ApkIndexParser.fetchAndParse(config.urlAddress)
            }
            Mode.TEST -> {
                println("Loading packages from test repository...")
                TestGraphParser.parse(config.path!!)
            }
        }

        if (allPackages.isEmpty()) {
            println("No packages found in repository")
            return
        }

        // Проверяем существование пакета
        if (!allPackages.containsKey(config.packageName)) {
            println("Error: Package '${config.packageName}' not found in repository")
            println("Available packages: ${allPackages.keys.take(10).joinToString(", ")}...")
            return
        }

        // Этап 2: Выводим прямые зависимости
        val directDeps = DependencyGraphBuilder.getDirectDependencies(config.packageName, allPackages)
        println("\n=== Direct dependencies of '${config.packageName}' ===")
        if (directDeps.isEmpty()) {
            println("  (no dependencies)")
        } else {
            directDeps.forEach { dep ->
                println("  - $dep")
            }
        }
        println()

        // Этап 3: Строим полный граф зависимостей (BFS)
        val graph = DependencyGraphBuilder.buildGraph(
            rootPackage = config.packageName,
            allPackages = allPackages,
            filterSubstring = config.substring
        )

        if (graph.isEmpty()) {
            println("Dependency graph is empty")
            return
        }

        // Этап 3: Находим циклы
        val cycles = CycleDetector.findCycles(graph)

        // Этап 4: Вычисляем порядок загрузки (если включен соответствующий режим)
        if (config.showLoadOrder) {
            println("\n=== Package Load Order (Stage 4) ===")
            val loadOrderResult = LoadOrderCalculator.calculateLoadOrder(graph)

            if (loadOrderResult.hasCycles) {
                println("⚠ Warning: Graph contains cycles. Load order may be incomplete.")
                println("Attempting alternative calculation...")
                val alternativeOrder = LoadOrderCalculator.calculateLoadOrderWithCycles(graph)
                println("\nLoad order (with cycle handling):")
                alternativeOrder.forEachIndexed { index, pkg ->
                    println("  ${index + 1}. $pkg")
                }
            } else {
                println("Load order (packages should be installed in this order):")
                loadOrderResult.order.forEachIndexed { index, pkg ->
                    println("  ${index + 1}. $pkg")
                }
            }

            println("\nExplanation:")
            println("  - Packages at the beginning have no dependencies")
            println("  - Each package can only be loaded after all its dependencies")
            println("  - This order is computed using topological sort (Kahn's algorithm)")

            if (config.mode == Mode.REAL) {
                println("\n💡 Note: Real package managers (like apk) may use different")
                println("   installation order due to:")
                println("   - Virtual packages and provides/conflicts")
                println("   - Installation hooks and triggers")
                println("   - Optimization strategies (parallel installation)")
                println("   - Version constraints and upgrades")
            }
        }

        // Этап 5: Визуализация Graphviz
        if (config.generateGraphviz) {
            println("\n=== Graphviz Visualization (Stage 5) ===")

            // Генерируем DOT файл
            val dotFile = GraphvizGenerator.generateDotFile(
                graph = graph,
                rootPackage = config.packageName,
                cycles = cycles,
                outputPath = "dependency_graph_${config.packageName}.dot"
            )
            println("DOT file generated: $dotFile")

            // Выводим DOT содержимое на экран
            println("\n--- Graphviz DOT representation ---")
            val dotContent = GraphvizGenerator.generateDotContent(graph, config.packageName, cycles)
            println(dotContent)
            println("--- End of DOT representation ---\n")

            // Пытаемся сгенерировать PNG изображение
            val imagePath = "output/dependency_graph_${config.packageName}.png"
            val imageGenerated = GraphvizGenerator.tryGenerateImage(dotFile, imagePath)

            // Открываем изображение, если указано
            if (imageGenerated && config.openImage) {
                GraphvizGenerator.tryOpenImage(imagePath)
            }

            println()
        }

        // Вывод результатов
        println("\n=== Dependency Graph ===")
        if (config.isASCII) {
            // ASCII дерево (Этап 5 - требование 3)
            println("ASCII Tree Representation:")
            val resolver = DependencyResolver(allPackages)
            val tree = resolver.buildTree(config.packageName)
            val printer = TreePrinter(ascii = true, filter = config.substring)
            println(printer.print(tree))
        } else {
            // Простой текстовый вывод
            printSimpleGraph(graph, config.packageName)
        }

        // Вывод циклов
        println("\n=== Cycle Detection ===")
        if (cycles.isEmpty()) {
            println("No cycles detected ^_^")
        } else {
            println("Found ${cycles.size} cycle(s):")
            cycles.forEachIndexed { idx, cycle ->
                println("  Cycle #${idx + 1}: ${cycle.joinToString(" -> ")}")
            }
        }

        // Статистика
        println("\n=== Statistics ===")
        println("Total packages in graph: ${graph.size}")
        println("Total dependencies: ${graph.values.sumOf { it.size }}")
        if (config.substring != null) {
            println("Filter applied: packages containing '${config.substring}' excluded")
        }

    } catch (e: Exception) {
        println("Error: ${e.message}")
        e.printStackTrace()
    }
}

private fun printSimpleGraph(graph: Map<String, Set<String>>, rootPackage: String) {
    val sorted = graph.toSortedMap()

    // Выводим корневой пакет первым
    if (graph.containsKey(rootPackage)) {
        printPackageDeps(rootPackage, graph[rootPackage]!!)
    }

    // Затем остальные
    sorted.forEach { (pkg, deps) ->
        if (pkg != rootPackage) {
            printPackageDeps(pkg, deps)
        }
    }
}

private fun printPackageDeps(pkg: String, deps: Set<String>) {
    if (deps.isEmpty()) {
        println("$pkg -> (no dependencies)")
    } else {
        println("$pkg -> ${deps.sorted().joinToString(", ")}")
    }
}