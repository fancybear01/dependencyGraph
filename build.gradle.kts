plugins {
    kotlin("jvm") version "2.0.21"
    application
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
    implementation("info.picocli:picocli:4.7.6")
    implementation("org.apache.commons:commons-compress:1.26.2")
}

tasks.test {
    useJUnitPlatform()
}

kotlin {
    jvmToolchain(21)
}

application {
    mainClass.set("main.kotlin.cli.AppKt")
    applicationDefaultJvmArgs = listOf(
        "-Dfile.encoding=UTF-8",
        "-Dsun.stdout.encoding=UTF-8",
        "-Dsun.stderr.encoding=UTF-8"
    )
}

tasks.named<JavaExec>("run") {
    args(
        "--package", "A",
        "--repo", "C:\\data\\graph.txt",
        "--mode", "test",
        "--ascii"
    )
}