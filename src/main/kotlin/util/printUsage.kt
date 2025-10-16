package main.kotlin.util

fun printUsage() {
    println(
        """
        Dependency Graph Visualizer for Alpine Linux APK packages
        
        Usage:
          java -jar app.jar --package <name> --url <repo-url> [options]
          java -jar app.jar --package <name> --path <file> --mode test [options]
        
        Required Options:
          -p, --package <name>    Name of the package to analyze
          
        Mode-specific Options:
          For REAL mode (default):
            -u, --url <url>       URL of Alpine Linux repository
                                  Example: https://dl-cdn.alpinelinux.org/alpine/v3.20/main
          
          For TEST mode:
            --path <file>         Path to test repository file
            -m, --mode test       Enable test mode
        
        Optional:
          -a, --ascii [true|false]      Output dependencies as ASCII tree (default: false)
          -f, --filter <substring>      Filter packages by substring (exclude from analysis)
          -l, --load-order [true|false] Show package load order (topological sort)
          -h, --help                    Show this help message
        
        Examples:
          Real mode with Alpine Linux:
            java -jar app.jar -p busybox -u https://dl-cdn.alpinelinux.org/alpine/v3.20/main --ascii
          
          Test mode with test file:
            java -jar app.jar -p A --path test_graph.txt -m test --ascii
            java -jar app.jar -p B --path test_graph.txt -m test -f X
          
          Show load order:
            java -jar app.jar -p A --path test_graph.txt -m test --load-order
        """.trimIndent()
    )
}