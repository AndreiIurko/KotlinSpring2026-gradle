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

    dependsOn(tasks.named("collectDependencies"))
    val inputFile = dependencyReportFile

    doLast {
        print(inputFile.get().asFile.readText())
    }
}
