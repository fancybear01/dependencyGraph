package main.kotlin.cli

import main.kotlin.loader.RepoLoader
import main.kotlin.loader.TestGraphLoader
import main.kotlin.logic.DependencyResolver
import main.kotlin.logic.TreePrinter
import picocli.CommandLine
import picocli.CommandLine.Command
import picocli.CommandLine.Option
import kotlin.system.exitProcess

@Command(
    name = "app",
    mixinStandardHelpOptions = true,
    description = ["Утилита анализа репозитория пакетов"]
)
class App : Runnable {

    @Option(names = ["-p", "--package"], required = true, description = ["Имя пакета"])
    lateinit var packageName: String

    @Option(names = ["-r", "--repo"], required = true, description = ["URL (mode=real) или путь к файлу графа (mode=test)"])
    lateinit var repo: String

    @Option(names = ["-m", "--mode"], defaultValue = "real", description = ["Режим работы: real|test"])
    lateinit var mode: String

    @Option(names = ["-a", "--ascii"], description = ["Вывод ASCII-дерева"])
    var ascii: Boolean = false

    @Option(names = ["-f", "--filter"], description = ["Подстрока для фильтрации вывода"])
    var filter: String? = null

    override fun run() {
        val loader: RepoLoader = when (mode.lowercase()) {
            "test" -> TestGraphLoader(repo)
            "real" -> error("Режим real пока не реализован")
            else -> error("Unknown mode: $mode")
        }

        val packages = loader.load()
        val tree = DependencyResolver(packages).buildTree(packageName)
        val out = TreePrinter(ascii = ascii, filter = filter).print(tree)
        print(out)
    }
}

fun main(args: Array<String>) {
    val exit = CommandLine(App()).execute(*args)
    exitProcess(exit)
}