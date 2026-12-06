import com.android.build.api.dsl.ApplicationExtension
import java.util.Properties

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}

val localProps = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.isFile) {
        file.inputStream().use(::load)
    }
}

fun resolveSetting(gradleProp: String, envVar: String, localProp: String? = null): String? =
    providers.gradleProperty(gradleProp).orNull?.takeIf { it.isNotBlank() }
        ?: providers.environmentVariable(envVar).orNull?.takeIf { it.isNotBlank() }
        ?: localProp?.let { localProps.getProperty(it)?.takeIf(String::isNotBlank) }

val resolvedVersionName = resolveSetting("versionName", "VERSION_NAME")
    ?: providers.gradleProperty("APP_VERSION_NAME").get()
val resolvedVersionCode = (resolveSetting("versionCode", "VERSION_CODE")
    ?: providers.gradleProperty("APP_VERSION_CODE").get()).toInt()

val keystorePath = resolveSetting("signing.storeFile", "ANDROID_KEYSTORE_PATH", "signing.storeFile")
val keystorePassword = resolveSetting("signing.storePassword", "ANDROID_KEYSTORE_PASSWORD", "signing.storePassword")
val keystoreAlias = resolveSetting("signing.keyAlias", "ANDROID_KEY_ALIAS", "signing.keyAlias")
val keystoreKeyPassword = resolveSetting("signing.keyPassword", "ANDROID_KEY_PASSWORD", "signing.keyPassword")

val keystoreFile = keystorePath?.let { path ->
    val candidate = file(path)
    if (candidate.isAbsolute) candidate else rootProject.file(path)
}
val hasReleaseSigning = keystoreFile != null &&
    keystoreFile.isFile &&
    !keystorePassword.isNullOrBlank() &&
    !keystoreAlias.isNullOrBlank() &&
    !keystoreKeyPassword.isNullOrBlank()

subprojects {
    plugins.withId("com.android.application") {
        extensions.configure<ApplicationExtension> {
            defaultConfig {
                versionCode = resolvedVersionCode
                versionName = resolvedVersionName
            }

            if (hasReleaseSigning) {
                signingConfigs {
                    create("release") {
                        storeFile = keystoreFile
                        storePassword = keystorePassword
                        keyAlias = keystoreAlias
                        keyPassword = keystoreKeyPassword
                    }
                }
                buildTypes {
                    getByName("release") {
                        signingConfig = signingConfigs.getByName("release")
                    }
                }
            }
        }
    }
}

gradle.taskGraph.whenReady {
    val releaseSigningTasks = setOf(
        "assembleRelease",
        "bundleRelease",
        "packageRelease",
        "signReleaseBundle",
        "validateSigningRelease",
    )
    val requiresReleaseSigning = allTasks.any { task -> task.name in releaseSigningTasks }
    if (requiresReleaseSigning && !hasReleaseSigning) {
        throw GradleException(
            "Release signing is not configured. Set ANDROID_KEYSTORE_PATH, " +
                "ANDROID_KEYSTORE_PASSWORD, ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD " +
                "or configure signing.* in local.properties."
        )
    }
}
