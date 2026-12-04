import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.multiplatform.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

val verifyReleaseCatalog by tasks.registering {
    group = "verification"
    description = "Rejects release artifacts until a production catalog source is implemented"
    doLast {
        error("Production catalog source is not configured; sample catalog cannot be released")
    }
}

tasks.configureEach {
    if (name in setOf("linkReleaseFrameworkIosArm64", "linkReleaseFrameworkIosSimulatorArm64")) {
        dependsOn(verifyReleaseCatalog)
        outputs.upToDateWhen { false }
        doFirst {
            error("Production catalog source is not configured; sample catalog cannot be released")
        }
    }
}

kotlin {
    android {
        namespace = "io.github.andrewdongminyoo.singbridge.shared"
        compileSdk = 36
        minSdk = 26
        androidResources.enable = true
        compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
    }
    jvm {
        compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
    }
    listOf(iosArm64(), iosSimulatorArm64()).forEach {
        it.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }
    applyDefaultHierarchyTemplate()
    sourceSets {
        val mobileMain = create("mobileMain") {
            dependsOn(commonMain.get())
            dependencies {
                implementation(libs.revenuecat.kmp.core)
            }
        }
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.resources)
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
        androidMain {
            dependsOn(mobileMain)
            dependencies {
                implementation(libs.androidx.media3.exoplayer)
            }
        }
        iosMain {
            dependsOn(mobileMain)
        }
        named { it.startsWith("ios") }.configureEach {
            languageSettings.optIn("kotlinx.cinterop.ExperimentalForeignApi")
        }
    }
}

dependencies {
    constraints {
        add("androidMainImplementation", libs.guava) {
            because("GHSA-xxph-c9ww-hj94 affects Media3's transitive Guava dependency")
        }
    }
}

compose.resources {
    packageOfResClass = "io.github.andrewdongminyoo.singbridge.resources"
}
