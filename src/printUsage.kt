fun printUsage() {
    println(
        """
        Зависимости: минимальный прототип 
        Использование:
          java -jar app.jar --package <name> --repo <url|path> [--mode real|test] [--ascii] [--filter <substr>] [--help]
        
        Опции:
          --package, -p    Имя анализируемого пакета 
          --repo, -r       URL репозитория \(mode=real\) или путь к файлу тестового репозитория \(mode=test\) 
          --mode, -m       Режим работы: real \(по умолчанию\) или test
          --ascii, -a      Режим вывода зависимостей как ASCII-дерева \(флаг\)
          --filter, -f     Подстрока для фильтрации пакетов
          --help, -h       Показать эту справку
        
        Примеры:
          java -jar app.jar --package busybox --repo https://dl-cdn.alpinelinux.org/alpine/v3.20/main --mode=real --ascii
          java -jar app.jar -p A -r C:\repo\test_graph.txt -m test -f X
        """.trimIndent()
    )
}