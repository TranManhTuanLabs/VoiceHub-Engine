plugins {
    id("com.android.library")
}

android {
    namespace = "com.nekospeak.tts.runtime"
    compileSdk { version = release(37) { minorApiLevel = 2 } }
    defaultConfig { minSdk = 26 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    testOptions.unitTests.isReturnDefaultValues = true
}

kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }

dependencies {
    // Java sources here call Kotlin Intrinsics, so stdlib must be explicit.
    implementation(libs.kotlin.stdlib)
    api(libs.onnxruntime)
    testImplementation(libs.junit)
}