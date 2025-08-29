import java.util.Properties

// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.kapt) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.vk.manifest.placeholder) apply true
}

vkidManifestPlaceholders {
    fun error() = logger.error(
        "Warning! Build will not work!\nCreate the 'secrets.properties' file in the 'VKNewsClient/app' folder and add your 'VKIDClientID' and 'VKIDClientSecret' to it."
    )

    val properties = Properties()
    properties.load(file("app/secrets.properties").inputStream())
    val clientId = properties["VKIDClientID"] ?: error()
    val clientSecret = properties["VKIDClientSecret"] ?: error()
    init(
        clientId = clientId.toString(),
        clientSecret = clientSecret.toString(),
    )
}

subprojects {
    configurations.all {
        resolutionStrategy.dependencySubstitution {
            substitute(module("com.vk.id:tracking-tracer:2.5.0")).using(module("com.vk.id:tracking-noop:2.5.0"))
        }
    }
}