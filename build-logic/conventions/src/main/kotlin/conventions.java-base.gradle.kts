import org.gradle.api.plugins.ExtensionAware
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.provider.ListProperty
import org.gradle.api.tasks.JavaExec
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.create
import org.gradle.kotlin.dsl.withType
import org.gradle.process.CommandLineArgumentProvider
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

/**
 * Convention plugin that applies common config for projects importing java-base.
 * Extends: `conventions.base`
 */
plugins {
    id("conventions.base")
    `java-base`
}

abstract class MoreJavaExtension {

    /**
     * A list of additional Java modules to add via `--add-modules`.
     * Causes autoconfiguration of various tasks which want this flag provided.
     */
    abstract val addModules: ListProperty<String>
}

// Specifically targeting the plugin which adds the Java extension, since it will be applied in cases
// where the java plugin is not, especially for Kotlin projects.
configure<JavaPluginExtension> {
    val more = (this as ExtensionAware).extensions.create<MoreJavaExtension>("more")

    val addModulesArgProvider = CommandLineArgumentProvider {
        val modules = more.addModules.get()
        if (modules.isEmpty()) {
            return@CommandLineArgumentProvider emptyList()
        }
        val commaSeparated = modules.joinToString(separator = ",")
        listOf("--add-modules=$commaSeparated")
    }

    tasks.withType<JavaCompile>().configureEach {
        options.compilerArgumentProviders.add(addModulesArgProvider)
    }
    tasks.withType<JavaExec>().configureEach {
        jvmArgumentProviders.add(addModulesArgProvider)
    }
    tasks.withType<Test>().configureEach {
        jvmArgumentProviders.add(addModulesArgProvider)
    }

    tasks.withType<KotlinJvmCompile>().configureEach {
        compilerOptions {
            // Kotlin compiler just has to be different from everyone else
            freeCompilerArgs.addAll(provider {
                addModulesArgProvider.asArguments().map { arg ->
                    arg.replaceFirst("--", "-X")
                }
            })
        }
    }
}
