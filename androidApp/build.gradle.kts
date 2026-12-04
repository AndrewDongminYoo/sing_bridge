plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

val postHogAndroidProjectToken = providers.gradleProperty("SINGBRIDGE_POSTHOG_ANDROID_PROJECT_TOKEN")
    .orElse(providers.environmentVariable("SINGBRIDGE_POSTHOG_ANDROID_PROJECT_TOKEN"))
    .getOrElse("")
val postHogHost = providers.gradleProperty("SINGBRIDGE_POSTHOG_HOST")
    .orElse(providers.environmentVariable("SINGBRIDGE_POSTHOG_HOST"))
    .getOrElse("https://us.i.posthog.com")

val verifyReleaseAnalytics = tasks.register("verifyReleaseAnalytics") {
    group = "verification"
    description = "Rejects release builds when production PostHog configuration is missing"
    outputs.upToDateWhen { false }
    doLast {
        if (postHogAndroidProjectToken.isBlank()) {
            error("Production PostHog configuration is missing; release builds require display count analytics")
        }
    }
}

tasks.configureEach {
    if (name in
        setOf(
            "assembleRelease",
            "bundleRelease",
            "packageRelease",
            "packageReleaseBundle",
            "preReleaseBuild",
            "signReleaseBundle",
        )
    ) {
        dependsOn(":shared:verifyReleaseCatalog")
        outputs.upToDateWhen { false }
        doFirst {
            error("Production catalog source is not configured; sample catalog cannot be released")
            if (postHogAndroidProjectToken.isBlank()) {
                error("Production PostHog configuration is missing; release builds require display count analytics")
            }
        }
    }
}

android {
    namespace = "io.github.andrewdongminyoo.singbridge"
    compileSdk = 36
    defaultConfig {
        applicationId = "io.github.andrewdongminyoo.singbridge"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        manifestPlaceholders["revenueCatPublicKey"] =
            providers.gradleProperty("SINGBRIDGE_REVENUECAT_ANDROID_PUBLIC_KEY")
                .orElse(providers.environmentVariable("SINGBRIDGE_REVENUECAT_ANDROID_PUBLIC_KEY"))
                .getOrElse("")
        manifestPlaceholders["postHogProjectToken"] = postHogAndroidProjectToken
        manifestPlaceholders["postHogHost"] = postHogHost
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures.compose = true
    testOptions.emulatorControl.enable = true
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.webkit)
    implementation(libs.posthog.android)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.junit)
}

// AGP 9.1.1 creates these internal configurations lazily. Recheck this exact
// allowlist and tools/verify_utp_security.py when upgrading AGP; names are not public API.
val utpPrefix = "_internal-unified-test-platform-"
val utpGuavaConfigurations = setOf(
    "android-device-provider-ddmlib",
    "android-driver-instrumentation",
    "android-test-plugin",
    "android-test-plugin-host-additional-test-output",
    "android-test-plugin-host-apk-installer",
    "android-test-plugin-host-coverage",
    "android-test-plugin-host-device-info",
    "android-test-plugin-host-emulator-control",
    "android-test-plugin-host-logcat",
    "android-test-plugin-result-listener-gradle",
    "core",
    "gradle-work-action",
    "launcher",
).map { utpPrefix + it }.toSet()
val utpNettyConfigurations = setOf(
    utpPrefix + "android-test-plugin-host-emulator-control",
    utpPrefix + "core",
)
val utpNettyModules = listOf(
    "buffer",
    "codec",
    "codec-http",
    "codec-http2",
    "codec-socks",
    "common",
    "handler",
    "handler-proxy",
    "resolver",
    "transport",
    "transport-native-unix-common",
)
configurations.configureEach {
    if (name in utpGuavaConfigurations) {
        project.dependencies.constraints.add(name, "com.google.guava:guava:33.8.0-jre")
    }
    if (name in utpNettyConfigurations) {
        utpNettyModules.forEach { module ->
            project.dependencies.constraints.add(name, "io.netty:netty-$module:4.1.137.Final")
        }
    }
    if (name == utpPrefix + "android-test-plugin-result-listener-gradle") {
        listOf("bcpkix-jdk18on", "bcprov-jdk18on", "bcutil-jdk18on").forEach { module ->
            project.dependencies.constraints.add(name, "org.bouncycastle:$module:1.85")
        }
        project.dependencies.constraints.add(name, "org.apache.httpcomponents:httpclient:4.5.14")
        project.dependencies.constraints.add(name, "org.apache.commons:commons-lang3:3.22.0")
    }
}
