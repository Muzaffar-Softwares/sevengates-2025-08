import org.gradle.api.tasks.testing.Test
import org.gradle.testing.jacoco.plugins.JacocoTaskExtension
import java.math.BigDecimal

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.parcelize")
    id("de.mannodermaus.android-junit5")
    id("jacoco")
    id("org.jlleitschuh.gradle.ktlint")
    id("io.gitlab.arturbosch.detekt")
    id("com.google.devtools.ksp")
    id("app.cash.paparazzi")
}

android {
    namespace = "com.sevengates"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.sevengates"
        minSdk = 24
        targetSdk = 34
        versionCode = 2
        versionName = "0.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables.useSupportLibrary = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
        debug {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        // Enable java.time and other newer APIs on older Android via desugaring
        isCoreLibraryDesugaringEnabled = true
    }
    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.7.1"
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
        unitTests.all {
            it.useJUnitPlatform()
            // Fail fast on runaway tests
            it.systemProperty("junit.jupiter.execution.timeout.default", "30s")
            if (System.getenv("CI") == "true") {
                // Work around intermittent Temurin 17 C2 SIGSEGV in GitHub Actions test JVMs.
                it.jvmArgs("-XX:TieredStopAtLevel=1")
                it.maxParallelForks = 1
            }
        }
    }

    sourceSets {
        getByName("test") {
            assets.srcDir(file("schemas"))
            resources.srcDir(file("schemas"))
            manifest.srcFile("src/test/AndroidManifest.xml")
        }
        getByName("testRelease") {
            manifest.srcFile("src/testRelease/AndroidManifest.xml")
        }
    }
}

// Configure KSP to export Room schema JSON for migration tests
ksp {
    arg("room.schemaLocation", file("schemas").path)
    arg("room.incremental", "true")
}

jacoco {
    toolVersion = "0.8.11"
}

// Jacoco report for unit tests (debug)
tasks.register<org.gradle.testing.jacoco.tasks.JacocoReport>("jacocoTestReport") {
    dependsOn("testDebugUnitTest")

    reports {
        xml.required.set(true)
        html.required.set(true)
        csv.required.set(false)
    }

    val kotlinDebugTree =
        fileTree("$buildDir/tmp/kotlin-classes/debug") {
            include("com/sevengates/domain/**")
            exclude("**/R.class", "**/R$*.class", "**/BuildConfig.*", "**/Manifest*.*")
        }
    val javaDebugTree =
        fileTree("$buildDir/intermediates/javac/debug/classes") {
            include("com/sevengates/domain/**")
            exclude("**/R.class", "**/R$*.class", "**/BuildConfig.*", "**/Manifest*.*")
        }

    classDirectories.setFrom(files(kotlinDebugTree, javaDebugTree))
    sourceDirectories.setFrom(files("src/main/java", "src/main/kotlin"))
    // Limit to the specific unit test execution data to avoid implicit dependencies
    executionData.setFrom(files("$buildDir/jacoco/testDebugUnitTest.exec"))
}

// Enforce minimum coverage for domain classes
tasks.register<org.gradle.testing.jacoco.tasks.JacocoCoverageVerification>("jacocoTestCoverageVerification") {
    dependsOn("testDebugUnitTest")

    val kotlinDebugTree =
        fileTree("$buildDir/tmp/kotlin-classes/debug") {
            include("com/sevengates/domain/**")
            exclude("**/R.class", "**/R$*.class", "**/BuildConfig.*", "**/Manifest*.*")
        }
    val javaDebugTree =
        fileTree("$buildDir/intermediates/javac/debug/classes") {
            include("com/sevengates/domain/**")
            exclude("**/R.class", "**/R$*.class", "**/BuildConfig.*", "**/Manifest*.*")
        }
    classDirectories.setFrom(files(kotlinDebugTree, javaDebugTree))
    sourceDirectories.setFrom(files("src/main/java", "src/main/kotlin"))
    // Limit to the specific unit test execution data to avoid implicit dependencies
    executionData.setFrom(files("$buildDir/jacoco/testDebugUnitTest.exec"))

    violationRules {
        rule {
            element = "BUNDLE"
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = BigDecimal("0.70")
            }
        }
    }
}

tasks.named("check") {
    dependsOn("jacocoTestCoverageVerification", "ktlintCheck", "detekt", "verifyPaparazziDebug")
}

// Exclude framework libraries from Jacoco and carve out Paparazzi tests to run without coverage conflicts
tasks.withType<Test>().configureEach {
    extensions.configure(JacocoTaskExtension::class.java) {
        val composeExcludes =
            listOf(
                "android.**",
                "androidx.**",
                "kotlin.**",
                "kotlinx.**",
            )
        excludes = ((excludes ?: emptyList()) + composeExcludes).distinct()
    }
    if (name.endsWith("UnitTest")) {
        filter {
            excludeTestsMatching("com.sevengates.ui.*PaparazziTest")
            excludeTestsMatching("**/*PaparazziTest")
        }
    }
}

ktlint {
    version.set("1.2.1")
    android.set(true)
    outputColorName.set("RED")
}

detekt {
    buildUponDefaultConfig = true
    allRules = false
    config.setFrom(files(rootProject.file("detekt.yml")))
}
dependencies {
    // Core library desugaring for java.time on API < 26
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.2")
    val composeBom = platform("androidx.compose:compose-bom:2024.09.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3:1.3.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.4")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("androidx.media3:media3-exoplayer:1.4.1")
    implementation("androidx.media3:media3-ui:1.4.1")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    testImplementation("org.junit.jupiter:junit-jupiter-api:5.10.3")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:5.10.3")
    testRuntimeOnly("org.junit.vintage:junit-vintage-engine:5.10.3")
    testImplementation("org.robolectric:robolectric:4.13")
    testImplementation("org.robolectric:junit:4.13")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.hamcrest:hamcrest-all:1.3")
    testImplementation("app.cash.turbine:turbine:1.0.0")
    testImplementation("androidx.test:core:1.6.1")

    // Room (database)
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
    testImplementation("androidx.room:room-testing:2.6.1")

    // WorkManager for background scheduling
    implementation("androidx.work:work-runtime-ktx:2.9.1")
    testImplementation("androidx.work:work-testing:2.9.1")

    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    // Compose UI tests in local unit tests (Robolectric)
    testImplementation("androidx.compose.ui:ui-test-junit4")
    // JSON testing utilities
    testImplementation("org.skyscreamer:jsonassert:1.5.1")

    // Coroutines for unit tests (runBlocking, etc.)
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test-jvm:1.8.1")
    testImplementation("io.mockk:mockk:1.13.12")
    testImplementation("app.cash.paparazzi:paparazzi:1.3.1")
    // Property-based testing
    testImplementation("io.kotest:kotest-property:5.8.0")
    testImplementation("io.kotest:kotest-runner-junit5:5.8.0")
}

configurations.all {
    resolutionStrategy.eachDependency {
        if (requested.group == "org.hamcrest") {
            useTarget("org.hamcrest:hamcrest-all:1.3")
        }
    }
}
