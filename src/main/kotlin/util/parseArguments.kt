package main.kotlin.util

import main.kotlin.model.Config
import main.kotlin.model.Mode
import main.kotlin.model.ParseResult

fun parseArguments(args: Array<String>): ParseResult {
    if (args.isEmpty()) return ParseResult.ShowHelp

    var index = 0
    val errors = mutableListOf<String>()

    var packageName: String? = null
    var urlAddress = ""
    var path: String? = null
    var mode: Mode = Mode.REAL
    var isASCII = false
    var substring: String? = null
    var showLoadOrder = false
    var generateGraphviz = false
    var openImage = false

    fun takeValueFor(opt: String): String? {
        if (index >= args.size) {
            errors.add("Missing value for $opt")
            return null
        }
        return args[index++]
    }

    while (index < args.size) {
        val arg = args[index++]
        when {
            arg == "-h" || arg == "--help" -> return ParseResult.ShowHelp

            arg == "-p" || arg == "--package" -> {
                takeValueFor(arg)?.let { packageName = it }
            }
            arg.startsWith("--package=") -> {
                val v = arg.substringAfter("=")
                if (v.isBlank()) errors.add("Missing value for --package") else packageName = v
            }

            arg == "-u" || arg == "--url" -> {
                takeValueFor(arg)?.let { urlAddress = it }
            }
            arg.startsWith("--url=") -> {
                val v = arg.substringAfter("=")
                if (v.isBlank()) errors.add("Missing value for --url") else urlAddress = v
            }

            arg == "--path" -> {
                takeValueFor(arg)?.let { path = it }
            }
            arg.startsWith("--path=") -> {
                val v = arg.substringAfter("=")
                if (v.isBlank()) errors.add("Missing value for --path") else path = v
            }

            arg == "-m" || arg == "--mode" -> {
                val v = takeValueFor(arg)?.lowercase()
                mode = when (v) {
                    "real" -> Mode.REAL
                    "test" -> Mode.TEST
                    null -> mode
                    else -> {
                        errors.add("Invalid mode: $v. Expected 'real' or 'test'")
                        Mode.REAL
                    }
                }
            }
            arg.startsWith("--mode=") -> {
                val v = arg.substringAfter("=").lowercase()
                mode = when (v) {
                    "real" -> Mode.REAL
                    "test" -> Mode.TEST
                    else -> {
                        errors.add("Invalid mode: $v. Expected 'real' or 'test'")
                        Mode.REAL
                    }
                }
            }

            arg == "-a" || arg == "--ascii" -> {
                if (index < args.size && !args[index].startsWith("-")) {
                    val v = args[index++]
                    when {
                        v.equals("true", true) -> isASCII = true
                        v.equals("false", true) -> isASCII = false
                        else -> {
                            errors.add("Invalid value for --ascii: '$v'. Expected true|false or flag without value")
                        }
                    }
                } else {
                    isASCII = true
                }
            }
            arg.startsWith("--ascii=") -> {
                val v = arg.substringAfter("=")
                when {
                    v.equals("true", true) -> isASCII = true
                    v.equals("false", true) -> isASCII = false
                    else -> errors.add("Invalid value for --ascii: '$v'. Expected true|false")
                }
            }

            arg == "-f" || arg == "--filter" -> {
                takeValueFor(arg)?.let { substring = it }
            }
            arg.startsWith("--filter=") -> {
                val v = arg.substringAfter("=")
                substring = v.ifBlank { null }
            }

            arg == "-l" || arg == "--load-order" -> {
                if (index < args.size && !args[index].startsWith("-")) {
                    val v = args[index++]
                    when {
                        v.equals("true", true) -> showLoadOrder = true
                        v.equals("false", true) -> showLoadOrder = false
                        else -> {
                            errors.add("Invalid value for --load-order: '$v'. Expected true|false or flag without value")
                        }
                    }
                } else {
                    showLoadOrder = true
                }
            }
            arg.startsWith("--load-order=") -> {
                val v = arg.substringAfter("=")
                when {
                    v.equals("true", true) -> showLoadOrder = true
                    v.equals("false", true) -> showLoadOrder = false
                    else -> errors.add("Invalid value for --load-order: '$v'. Expected true|false")
                }
            }

            arg == "-g" || arg == "--graphviz" -> {
                if (index < args.size && !args[index].startsWith("-")) {
                    val v = args[index++]
                    when {
                        v.equals("true", true) -> generateGraphviz = true
                        v.equals("false", true) -> generateGraphviz = false
                        else -> {
                            errors.add("Invalid value for --graphviz: '$v'. Expected true|false or flag without value")
                        }
                    }
                } else {
                    generateGraphviz = true
                }
            }
            arg.startsWith("--graphviz=") -> {
                val v = arg.substringAfter("=")
                when {
                    v.equals("true", true) -> generateGraphviz = true
                    v.equals("false", true) -> generateGraphviz = false
                    else -> errors.add("Invalid value for --graphviz: '$v'. Expected true|false")
                }
            }

            arg == "-o" || arg == "--open-image" -> {
                if (index < args.size && !args[index].startsWith("-")) {
                    val v = args[index++]
                    when {
                        v.equals("true", true) -> openImage = true
                        v.equals("false", true) -> openImage = false
                        else -> {
                            errors.add("Invalid value for --open-image: '$v'. Expected true|false or flag without value")
                        }
                    }
                } else {
                    openImage = true
                }
            }
            arg.startsWith("--open-image=") -> {
                val v = arg.substringAfter("=")
                when {
                    v.equals("true", true) -> openImage = true
                    v.equals("false", true) -> openImage = false
                    else -> errors.add("Invalid value for --open-image: '$v'. Expected true|false")
                }
            }

            else -> errors.add("Unknown argument: $arg")
        }
    }

    // Валидация обязательных параметров
    if (packageName.isNullOrBlank()) {
        errors.add("Package name is required (use --package or -p)")
    }

    if (mode == Mode.REAL && urlAddress.isBlank()) {
        errors.add("Repository URL is required for REAL mode (use --url or -u)")
    }

    if (mode == Mode.TEST && path.isNullOrBlank()) {
        errors.add("Test repository path is required for TEST mode (use --path)")
    }

    return if (errors.isNotEmpty()) {
        ParseResult.Error(message = "Error(s):\n" + errors.joinToString("\n  - ", prefix = "  - "))
    } else {
        ParseResult.Success(
            Config(
                packageName = packageName!!,
                urlAddress = urlAddress,
                path = path,
                mode = mode,
                isASCII = isASCII,
                substring = substring,
                showLoadOrder = showLoadOrder,
                generateGraphviz = generateGraphviz,
                openImage = openImage
            )
        )
    }
}