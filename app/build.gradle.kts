import java.util.Base64
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("jacoco")
}

android {
    namespace = "com.nekospeak.tts"
    compileSdk { version = release(37) { minorApiLevel = 2 } }

    defaultConfig {
        applicationId = "com.tranmanhtuanlabs.voicehub"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

    }

    splits {
        abi {
            isEnable = true
            reset()
            include("armeabi-v7a", "arm64-v8a")
            isUniversalApk = true // Also generate a universal APK
        }
    }

    // :native builds the JNI bridges and packages the existing prebuilt binaries.
    sourceSets["main"].jniLibs.setSrcDirs(emptyList<String>())

    signingConfigs {
        create("release") {
            val privateProperties = Properties().apply {
                rootProject.file(".gradle/nekospeak-signing.properties").takeIf { it.isFile }
                    ?.inputStream()?.use { load(it) }
            }
            fun credential(key: String, env: String) = providers.environmentVariable(env).orNull ?: privateProperties.getProperty(key)
            val keystoreFile = file(providers.environmentVariable("NEKOSPEAK_KEYSTORE").orElse("release.keystore").get())
            if (keystoreFile.isFile) {
                storeFile = keystoreFile
                storePassword = credential("storePassword", "NEKOSPEAK_STORE_PASSWORD")
                keyAlias = credential("keyAlias", "NEKOSPEAK_KEY_ALIAS")
                keyPassword = credential("keyPassword", "NEKOSPEAK_KEY_PASSWORD")
            }
        }
    }

    // VoiceHub distribution flavors: website may offer direct engine APK install, PlayStore links only.
    flavorDimensions += "distribution"
    productFlavors {
        create("website") { dimension = "distribution"; buildConfigField("boolean", "INSTALL_EXTERNAL_ENGINES", "true") }
        create("playstore") { dimension = "distribution"; buildConfigField("boolean", "INSTALL_EXTERNAL_ENGINES", "false") }
    }

    buildTypes {
        debug {
            // Opt-in USB verification never overwrites the user’s active development TTS engine.
            applicationIdSuffix = if (providers.gradleProperty("handsetQa").orNull == "true") ".handsetqa" else ".dev"
            enableUnitTestCoverage = true
            enableAndroidTestCoverage = true
        }

        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            if (signingConfigs.getByName("release").storeFile?.isFile == true) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        unitTests {
            isReturnDefaultValues = true
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    // eSpeak-NG (GPL) data is excluded from VoiceHub release packaging.
    androidResources { ignoreAssetsPattern = "espeak-ng-data" }

    packaging {
        // The signed Reverb PIE is launched from the read-only native library directory.
        jniLibs.useLegacyPackaging = true
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":core"))
    implementation(project(":g2p"))
    implementation(project(":audio"))
    implementation(project(":data"))
    implementation(project(":native"))

    // ONNX Runtime Android
    implementation(project(":runtime-onnx"))
    implementation(project(":engines"))
    implementation(project(":service"))

    // ADR-006: additive graph backend; existing ONNX engines remain unchanged.
    implementation(libs.litert)

    // AndroidX Core
    implementation(libs.androidx.core)
    implementation(libs.androidx.lifecycle.runtime)
    implementation(libs.appcompat)

    // Keep Compose UI, Material and test artifacts on the same BOM.
    implementation(platform(libs.compose.bom))
    androidTestImplementation(platform(libs.compose.bom))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")

    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.compose)
    implementation(libs.navigation.compose)

    // Material Design
    implementation(libs.material)

    // Coroutines
    implementation(libs.coroutines.android)

    // JSON
    implementation(libs.gson)

    // JTransforms FFT library for GTCRN denoising STFT/iSTFT
    implementation(libs.jtransforms)

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.espresso)
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

// Open JTalk dictionary pre-compilation task
tasks.register("compileOpenJtalkDict") {
    group = "assets"
    description = "Pre-compile MeCab dictionary to binary format for faster loading on Android"

    doLast {
        val dictDir = file("src/main/assets/open_jtalk_dic")

        // Check if already compiled
        if (dictDir.exists() && File(dictDir, "sys.dic").exists() && File(dictDir, "matrix.bin").exists()) {
            println("Dictionary already compiled at: ${dictDir.absolutePath}")
            return@doLast
        }

        // Create output directory
        dictDir.mkdirs()

        // For now, document that precompiled files should be provided
        // The actual compilation requires mecab-dict-index on build server
        println("═══════════════════════════════════════════════════════════")
        println("NOTE: Open JTalk dictionary needs to be pre-compiled")
        println("═══════════════════════════════════════════════════════════")
        println("")
        println("Required files in: ${dictDir.absolutePath}")
        println("  - sys.dic (system dictionary)")
        println("  - matrix.bin (connection cost matrix)")
        println("  - char.bin (character categories)")
        println("  - unk.dic (unknown word dictionary)")
        println("")
        println("OPTIONS:")
        println("")
        println("1. Run on build server with MeCab installed:")
        println("   scripts/compile_openjtalk_dict.sh")
        println("")
        println("2. Copy precompiled files:")
        println("   cp precompiled/open_jtalk_dic/* ${dictDir.absolutePath}/")
        println("")
        println("3. Manual compilation:")
        println("   mecab-dict-index -d src/main/assets/open_jtalk-1.11/mecab-naist-jdic \\")
        println("                    -o ${dictDir.absolutePath} \\")
        println("                    -f utf-8 -t utf-8")
        println("")
        println("FALLBACK: App will extract CSV dictionary at runtime (slower)")
        println("═══════════════════════════════════════════════════════════")
    }
}

// JaCoCo test coverage report task
// TEST-04: Coverage metrics for G2P and TTS engine validation
tasks.register("testCoverageReport", JacocoReport::class) {
    group = "verification"
    description = "Generates code coverage report for unit and instrumented tests"

    dependsOn("testDebugUnitTest", "connectedDebugAndroidTest")

    reports {
        xml.required.set(true)
        html.required.set(true)
        html.outputLocation.set(file("$buildDir/reports/coverage"))
    }

    sourceDirectories.setFrom(files("src/main/java"))
    classDirectories.setFrom(
        fileTree("$buildDir/intermediates/classes/debug") {
            exclude(
                "**/R.class",
                "**/R\$*.class",
                "**/BuildConfig.*",
                "**/BuildConfig\$*.*",
            )
        },
    )
    executionData.setFrom(
        fileTree(buildDir) {
            include("**/*.exec", "**/*.ec")
        },
    )

    doLast {
        println("═══════════════════════════════════════════════════════════")
        println("JaCoCo Coverage Report Generated")
        println("═══════════════════════════════════════════════════════════")
        println("")
        println("Open in browser: file://${file("$buildDir/reports/coverage/index.html")}")
        println("")
        println("XML report (CI integration): $buildDir/reports/jacoco/testCoverageReport/testCoverageReport.xml")
        println("═══════════════════════════════════════════════════════════")
    }
}

// Ensure coverage generates after connected tests complete
tasks.configureEach {
    if (name == "connectedDebugAndroidTest") {
        finalizedBy("testCoverageReport")
    }
}

// Alternative task name matching the RESEARCH.md pattern
tasks.register("testCoverage", JacocoReport::class) {
    group = "verification"
    description = "Alias for testCoverageReport - generates coverage metrics"

    dependsOn("testDebugUnitTest")
    dependsOn("connectedDebugAndroidTest")

    reports {
        xml.required.set(true)
        html.required.set(true)
        html.outputLocation.set(file("$buildDir/reports/coverage"))
    }

    sourceDirectories.setFrom(files("src/main/java"))
    classDirectories.setFrom(
        fileTree("$buildDir/intermediates/classes/debug") {
            exclude(
                "**/R.class",
                "**/R\$*.class",
                "**/BuildConfig.*",
            )
        },
    )
    executionData.setFrom(
        fileTree(buildDir) {
            include("**/*.exec", "**/*.ec")
        },
    )

    doLast {
        println("Coverage report: file://${file("$buildDir/reports/coverage/index.html")}")
    }
}

// Temporary VoiceHub launcher icon: decode the base64 artwork into a generated
// drawable so the approved v2 art ships until the proper iconset replaces it
// (see docs/TASK_QUEUE.md). Text encoding is used because this installation's
// GitHub connector only pushes UTF-8 files.
val voiceHubIconSource = file("src/main/icon/voicehub-launcher-icon.png.b64")
val voiceHubIconResDir = layout.buildDirectory.dir("generated/voicehub-icon/res").get().asFile
val decodeVoiceHubLauncherIcon by tasks.registering {
    inputs.file(voiceHubIconSource)
    outputs.dir(voiceHubIconResDir)
    doLast {
        val outDir = File(voiceHubIconResDir, "drawable-nodpi")
        outDir.mkdirs()
        val pngBytes = Base64.getMimeDecoder()
            .decode(voiceHubIconSource.readText())
        File(outDir, "ic_launcher_art.png").writeBytes(pngBytes)
    }
}
android {
    // Generated icon drawable joins the normal resource merge.
    sourceSets["main"].res.srcDir(voiceHubIconResDir)
}
tasks.configureEach {
    // Resource merging and source-set mapping must wait for the decoded icon.
    if (name.contains("Resources") || name.contains("SourceSetPaths") || name.contains("DeepLinks")) {
        dependsOn(decodeVoiceHubLauncherIcon)
    }
    // AGP implicit-dependency guard: manifest packaging reads deep-link output.
    val manifestVariant = Regex("^process(.+)ManifestForPackage$").find(name)?.groupValues?.get(1)
    if (manifestVariant != null) {
        dependsOn("extractDeepLinks$manifestVariant")
    }
}
