// apply false — declares the plugin version for the whole build,
// but does NOT apply it to the root project.
// Subprojects can then apply it without specifying a version.
plugins {
    alias(libs.plugins.kotlin.jvm) apply false
    // Compare with: alias(libs.plugins.kotlin.jvm) — this would apply Kotlin
    // to the root project too, which makes no sense here since root has no source code.
}

abstract class ListDependenciesTask : DefaultTask() {

    @get:Input
    abstract val subprojectNames: ListProperty<String>

    @get:Input
    abstract val resolutionResults: MapProperty<String, ResolvedComponentResult>

    private fun formatDependency(dep: ResolvedDependencyResult): String {
        val requested = dep.requested
        val resolved = dep.selected.moduleVersion
        if (requested is ModuleComponentSelector) {
            val requestedVersion = requested.version
            val resolvedVersion = resolved?.version
            if (requestedVersion != resolvedVersion) {
                return "${requested.group}:${requested.module}:$requestedVersion -> $resolvedVersion"
            }
        }
        return resolved.toString()
    }

    @TaskAction
    fun printDependencies() {
        val names = subprojectNames.get()
        val results = resolutionResults.get()

        names.forEach { name ->
            val root = results[name] ?: return@forEach
            println(name)

            root.dependencies
                .filterIsInstance<ResolvedDependencyResult>()
                .forEach { directDep ->
                    println("    ${formatDependency(directDep)}")

                    directDep.selected.dependencies
                        .filterIsInstance<ResolvedDependencyResult>()
                        .forEach { transitiveDep ->
                            println("        ${formatDependency(transitiveDep)}")
                        }
                }

            println()
        }
    }
}

tasks.register<ListDependenciesTask>("listDependencies") {
    description = "Lists all dependencies grouped by subproject (3 levels: subproject -> dependency -> transitive)"
    group = "help"
    println("Configuration of listDependencies")

    val names = mutableListOf<String>()
    val results = mutableMapOf<String, Provider<ResolvedComponentResult>>()

    subprojects.forEach { subproject ->
        subproject.plugins.withType<JavaPlugin> {
            val runtimeClasspath = subproject.configurations.named("runtimeClasspath")
            names.add(subproject.name)
            results[subproject.name] = runtimeClasspath.flatMap {
                it.incoming.resolutionResult.rootComponent
            }
        }
    }

    subprojectNames.set(names)
    results.forEach { (name, provider) ->
        resolutionResults.put(name, provider)
    }
}

tasks.register("listDependenciesSimple") {
    description = "Lists all dependencies grouped by subproject (simple version, not configuration-cache compatible)"
    group = "help"
    println("Configuration of listDependenciesSimple")

    doLast {
        fun formatDependency(dep: ResolvedDependencyResult): String {
            val requested = dep.requested
            val resolved = dep.selected.moduleVersion
            if (requested is ModuleComponentSelector) {
                val requestedVersion = requested.version
                val resolvedVersion = resolved?.version
                if (requestedVersion != resolvedVersion) {
                    return "${requested.group}:${requested.module}:$requestedVersion -> $resolvedVersion"
                }
            }
            return resolved.toString()
        }

        subprojects.forEach { subproject ->
            val runtimeClasspath = subproject.configurations.findByName("runtimeClasspath")
                ?: return@forEach

            println(subproject.name)

            val root = runtimeClasspath.incoming.resolutionResult.root

            root.dependencies
                .filterIsInstance<ResolvedDependencyResult>()
                .forEach { directDep ->
                    println("    ${formatDependency(directDep)}")

                    directDep.selected.dependencies
                        .filterIsInstance<ResolvedDependencyResult>()
                        .forEach { transitiveDep ->
                            println("        ${formatDependency(transitiveDep)}")
                        }
                }

            println()
        }
    }
}

// Version 3: Two dependent tasks — collectDependencies writes to a file, printDependencies reads and prints it
val dependencyReportFile = layout.buildDirectory.file("reports/dependencies.txt")

tasks.register("collectDependencies") {
    description = "Collects dependency information into a file"
    group = "help"
    println("Configuration of collectDependencies")

    val outputFile = dependencyReportFile
    outputs.file(outputFile)

    doLast {
        fun formatDependency(dep: ResolvedDependencyResult): String {
            val requested = dep.requested
            val resolved = dep.selected.moduleVersion
            if (requested is ModuleComponentSelector) {
                val requestedVersion = requested.version
                val resolvedVersion = resolved?.version
                if (requestedVersion != resolvedVersion) {
                    return "${requested.group}:${requested.module}:$requestedVersion -> $resolvedVersion"
                }
            }
            return resolved.toString()
        }

        val report = buildString {
            subprojects.forEach { subproject ->
                val runtimeClasspath = subproject.configurations.findByName("runtimeClasspath")
                    ?: return@forEach

                appendLine(subproject.name)

                val root = runtimeClasspath.incoming.resolutionResult.root

                root.dependencies
                    .filterIsInstance<ResolvedDependencyResult>()
                    .forEach { directDep ->
                        appendLine("    ${formatDependency(directDep)}")

                        directDep.selected.dependencies
                            .filterIsInstance<ResolvedDependencyResult>()
                            .forEach { transitiveDep ->
                                appendLine("        ${formatDependency(transitiveDep)}")
                            }
                    }

                appendLine()
            }
        }

        outputFile.get().asFile.apply {
            parentFile.mkdirs()
            writeText(report)
        }
    }
}

tasks.register("printDependencies") {
    description = "Prints the dependency report collected by collectDependencies"
    group = "help"
    println("Configuration of printDependencies")

    dependsOn(tasks.named("collectDependencies"))
    val inputFile = dependencyReportFile

    doLast {
        print(inputFile.get().asFile.readText())
    }
}

tasks.findByName("help")?.apply {
    println("Add dependency on listDependencies")
    dependsOn("listDependencies")
}

// TODO Task 3: Create a "countLinesOfCode" task that counts lines of .kt and .java files
//  (count any non-empty line as code) per subproject and writes the result to build/reports/loc.txt.
//  Requirements:
//  - After implementing, run the task twice — the second run should say "UP-TO-DATE"
//  - Modify a source file and run again — it should re-execute
//  This demonstrates Gradle's incremental build: tasks with proper inputs/outputs are skipped
//  when nothing changed.

// TODO Task 5: Make listDependenciesSimple configuration-cache compatible WITHOUT using an abstract class

// Demo: execution order of configuration, doFirst, doLast, and task dependencies
val taskA = tasks.register("taskA") {
    println("[taskA] configuration")

    doFirst {
        println("[taskA] doFirst")
    }

    doLast {
        println("[taskA] doLast")
    }
}

tasks.register("taskB") {
    println("[taskB] configuration")

    dependsOn(taskA)

    doFirst {
        println("[taskB] doFirst")
    }

    doLast {
        println("[taskB] doLast")
    }
}