/**
 * Convention plugin that applies common config for Compose modules.
 * Extends: `conventions.kotlin.common`
 */

apply(plugin = "conventions.kotlin.common")

apply(plugin = "org.jetbrains.compose")
apply(plugin = "org.jetbrains.kotlin.plugin.compose")

// TODO: Could check things like,
//        - desktop is not added as a dependency
//        - if resources is added as a dependency, you have configured
//          it to use a non-default package.
