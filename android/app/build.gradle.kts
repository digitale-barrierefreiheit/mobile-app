import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("jacoco")
}

/**
 * Location of the Play upload keystore, passed by the release pipeline
 * (release-distribution.yml) as `-PuploadKeystoreFile=...` when the main
 * environment carries the upload keystore secrets. Null in every other
 * build, which then produces an unsigned release bundle that Play App
 * Signing rejects until an upload key is supplied at build time.
 */
val uploadKeystoreFile: String? = project.findProperty("uploadKeystoreFile") as String?

/**
 * Version code of the release build. Google Play rejects every upload
 * whose version code is not greater than the previous one, so the
 * release pipeline (release-distribution.yml) passes
 * `-PciVersionCode=<run number>` to keep the sequence strictly
 * increasing. Builds without the property (local builds, CI checks, the
 * dev snapshot) keep the initial version code.
 */
val ciVersionCode: Int = (project.findProperty("ciVersionCode") as String? ?: "1").toInt()

android {
    namespace = "org.digitale_barrierefreiheit.mobile.app"
    compileSdk = 37
    compileSdkMinor = 2

    defaultConfig {
        applicationId = "org.digitale_barrierefreiheit.mobile.app"
        minSdk = 24
        targetSdk = 37
        versionCode = ciVersionCode
        versionName = "1.0.0"
    }

    signingConfigs {
        if (uploadKeystoreFile != null) {
            create("upload") {
                storeFile = file(uploadKeystoreFile)
                storePassword = project.findProperty("uploadKeystorePassword") as String?
                keyAlias = project.findProperty("uploadKeyAlias") as String?
                keyPassword = project.findProperty("uploadKeyPassword") as String?
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = uploadKeystoreFile?.let {
                signingConfigs.getByName("upload")
            }
        }
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    /**
     * Puts the German texts of the libraries into every download. Google
     * Play would otherwise only deliver the languages of the device, but
     * the app is German on every device (D-52).
     */
    bundle {
        language {
            enableSplit = false
        }
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all {
                it.useJUnitPlatform()
            }
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    val composeBillOfMaterials = platform("androidx.compose:compose-bom:2026.12.00")
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")
    implementation(composeBillOfMaterials)
    implementation("androidx.core:core-ktx:1.19.1")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.core:core-splashscreen:1.2.0")
    implementation("androidx.datastore:datastore-preferences:1.3.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    testImplementation(composeBillOfMaterials)
    testImplementation("org.junit.jupiter:junit-jupiter:6.1.3")
    testImplementation("org.junit.vintage:junit-vintage-engine:6.1.3")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5:2.5.0")
    testImplementation("app.cash.turbine:turbine:1.2.1")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
    testImplementation("org.robolectric:robolectric:4.18.1")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation("androidx.compose.ui:ui-test-manifest")
}

/**
 * Enforced line-coverage floors for the layers that are measurable in
 * the unit-test regime (decision D-25). The data and presentation
 * layers are dominated by Robolectric tests, which the JaCoCo agent
 * does not capture (decision D-20); their §9.2 targets are therefore
 * reported as warnings until the measurement is fixed, so the gate
 * enforces what CI can actually measure without going red.
 */
val coverageGateThresholds = mapOf(
    "domain" to 0.90,
    "core" to 0.70,
)
val coverageGateOverallFloor = 0.20

tasks.register("jacocoCoverageGate") {
    group = "verification"
    description = "Enforces the per-layer coverage floors from jacocoTestReport (D-25)."
    dependsOn("jacocoTestReport")

    doLast {
        val reportFile =
            layout.buildDirectory.get().asFile
                .resolve("reports/jacoco/jacocoTestReport/jacocoTestReport.xml")
        require(reportFile.exists()) { "JaCoCo XML report not found at $reportFile" }

        val documentBuilder =
            javax.xml.parsers.DocumentBuilderFactory.newInstance().apply {
                setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false)
            }.newDocumentBuilder()
        val document = documentBuilder.parse(reportFile)
        val packages = document.documentElement.getElementsByTagName("package")

        val layerLines = mutableMapOf<String, IntArray>()
        var totalLines = IntArray(2)
        for (i in 0 until packages.length) {
            val packageElement = packages.item(i) as org.w3c.dom.Element
            val packageName = packageElement.getAttribute("name")
            val counterNodes = packageElement.getElementsByTagName("counter")
            var missed = 0
            var covered = 0
            for (j in 0 until counterNodes.length) {
                val counterElement = counterNodes.item(j) as org.w3c.dom.Element
                if (counterElement.getAttribute("type") == "LINE") {
                    missed = counterElement.getAttribute("missed").toInt()
                    covered = counterElement.getAttribute("covered").toInt()
                }
            }
            val layer = when {
                packageName.contains("/domain/") -> "domain"
                packageName.contains("/data/") -> "data"
                packageName.contains("/core/") -> "core"
                packageName.contains("/presentation/") ||
                    packageName == "org/digitale_barrierefreiheit/mobile/app" -> "presentation"
                else -> continue
            }
            val entry = layerLines.getOrPut(layer) { IntArray(2) }
            entry[0] += covered
            entry[1] += missed
            totalLines[0] += covered
            totalLines[1] += missed
        }

        val failures = mutableListOf<String>()
        for ((layer, threshold) in coverageGateThresholds) {
            val lines = layerLines[layer] ?: continue
            val total = lines[0] + lines[1]
            if (total == 0) continue
            val ratio = lines[0].toDouble() / total
            val status = if (ratio >= threshold) "ok" else "BELOW FLOOR"
            logger.lifecycle(
                "  [gate] $layer: ${"%.1f".format(ratio * 100)}% line coverage (floor ${"%.0f".format(threshold * 100)}%) — $status"
            )
            if (ratio < threshold) {
                failures += "$layer coverage ${"%.1f".format(ratio * 100)}% is below the ${"%.0f".format(threshold * 100)}% floor"
            }
        }
        val overallTotal = totalLines[0] + totalLines[1]
        val overallRatio = totalLines[0].toDouble() / overallTotal
        logger.lifecycle(
            "  [gate] overall: ${"%.1f".format(overallRatio * 100)}% line coverage (regression floor ${"%.0f".format(coverageGateOverallFloor * 100)}%)"
        )
        if (overallRatio < coverageGateOverallFloor) {
            failures += "overall coverage ${"%.1f".format(overallRatio * 100)}% is below the ${"%.0f".format(coverageGateOverallFloor * 100)}% regression floor"
        }
        for (layer in listOf("data", "presentation")) {
            val lines = layerLines[layer] ?: continue
            val total = lines[0] + lines[1]
            if (total == 0) continue
            val ratio = lines[0].toDouble() / total
            logger.lifecycle(
                "  [gate] $layer: ${"%.1f".format(ratio * 100)}% line coverage — warning only, §9.2 target not yet measurable (D-20, D-25)"
            )
        }
        if (failures.isNotEmpty()) {
            throw GradleException(
                "Coverage gate failed:\n" + failures.joinToString("\n") { "  - $it" }
            )
        }
        logger.lifecycle("Coverage gate passed.")
    }
}

tasks.register<JavaExec>("jacocoTestReport") {
    group = "verification"
    description = "Generates the JaCoCo coverage report for the unit tests."
    dependsOn("testDebugUnitTest")

    val jacocoCliVersion = "0.8.16"
    classpath = configurations.detachedConfiguration(
        dependencies.create("org.jacoco:org.jacoco.cli:$jacocoCliVersion"),
    )
    mainClass.set("org.jacoco.cli.internal.Main")

    val buildDirectory = layout.buildDirectory.get().asFile
    val reportDirectory = buildDirectory.resolve("reports/jacoco/jacocoTestReport")
    doFirst {
        reportDirectory.resolve("html").mkdirs()
    }
    args = listOf(
        "report",
        buildDirectory.resolve("jacoco/testDebugUnitTest.exec").absolutePath,
        "--classfiles", buildDirectory.resolve("intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes").absolutePath,
        "--classfiles", buildDirectory.resolve("intermediates/javac").absolutePath,
        "--sourcefiles", file("src/main/java").absolutePath,
        "--sourcefiles", file("src/main/kotlin").absolutePath,
        "--name", "DigitaleBarrierefreiheit",
        "--html", reportDirectory.resolve("html").absolutePath,
        "--xml", reportDirectory.resolve("jacocoTestReport.xml").absolutePath,
    )
}
