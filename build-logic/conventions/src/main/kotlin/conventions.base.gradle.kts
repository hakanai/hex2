/**
 * The base convention plugin which all others should extend.
 *
 * It applies only the Gradle base plugin, which is the one which
 * defines the build directory.
 */

apply(plugin = "base")

if (project != rootProject) {
    group = rootProject.group
    version = rootProject.version
} else {
    // group and version will be defined
}
