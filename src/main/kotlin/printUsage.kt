package main.kotlin

fun printUsage() {
    println(
        """
        Dependencies: a minimal prototype 
        Using:
          java -jar app.jar --package <name> --repo <url|path> [--mode real|test] [--ascii] [--filter <substr>] [--help]
        
        Options:
          --package, -p Is the name of the analyzed package 
          --repo, -r Repository URL \(mode=real\) or the path to the test repository file \(mode=test\) 
          --mode, -m Operating mode: real\(default\) or test
          --ascii, -a Dependency output mode as ASCII tree \(flag\)
          --filter, -f Substring for packet filtering
          --help, -h Show this help
        
        Examples:
          java -jar app.jar --package busybox --repo https://dl-cdn.alpinelinux.org/alpine/v3.20/main --mode=real --ascii
          java -jar app.jar -p A -r C:\repo\test_graph.txt -m test -f X
        """.trimIndent()
    )
}