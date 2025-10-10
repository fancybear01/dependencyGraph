package main.kotlin

fun parseArguments(args: Array<String>): ParseResult {
    if (args.isEmpty()) {
        return ParseResult.ShowHelp
    }

    var index = 0
    val errors = mutableListOf<Error>()

    var packageName: String? = null
    var repo: String? = null
    var mode: Mode = Mode.REAL
    var isASCII = false
    var substring: String? = null

    while (index < args.size) {
        when (val arg = args[index++]) {
            "-h", "--help" -> {
                return ParseResult.ShowHelp
            }
            "-p", "--package" -> {
                if (index >= args.size) {
                    errors.add(Error("Missing value for $arg"))
                } else {
                    packageName = args[index++]
                }
            }
            "-r", "--repo" -> {
                if (index >= args.size) {
                    errors.add(Error("Missing value for $arg"))
                } else {
                    repo = args[index++]
                }
            }
            "-m", "--mode" -> {
                if (index >= args.size) {
                    errors.add(Error("Missing value for $arg"))
                } else {
                    val modeValue = args[index++].lowercase()
                    mode = when (modeValue) {
                        "real" -> Mode.REAL
                        "test" -> Mode.TEST
                        else -> {
                            errors.add(Error("Invalid mode: $modeValue"))
                            Mode.REAL
                        }
                    }
                }
            }
            "-a", "--ascii" -> {
                val explicit = if (arg == "-a") null else arg.substringAfter('=', missingDelimiterValue = "")
                isASCII = when {
                    arg == "-a" || explicit == "" -> true
                    explicit.equals("true", true) -> true
                    explicit.equals("false", true) -> false
                    else -> {
                        errors.add(Error("Некорректное значение для --ascii: '${explicit}'. Ожидается true|false или флаг без значения"))
                        isASCII
                    }
                }
                index++
            }
            "-f", "--filter" -> {
                if (index >= args.size) {
                    errors.add(Error("Missing value for $arg"))
                } else {
                    substring = args[index++]
                }
            }
            else -> {
                errors.add(Error("Unknown argument: $arg"))
            }
        }
    }
    when {
        packageName.isNullOrBlank() -> {
            errors.add(Error("Package name must not be null"))
        }
        repo.isNullOrBlank() -> {
            errors.add(Error("Repo must not be null"))
        }
    }
    return if (errors.isNotEmpty()) {
        ParseResult.Errors(errors)
    } else {
        ParseResult.Success(
            Config(
                packageName = packageName!!,
                urlAddress = repo!!,
                mode = mode,
                isASCII = isASCII,
                substring = substring
            )
        )
    }
}