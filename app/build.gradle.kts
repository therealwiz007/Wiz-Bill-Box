plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.wizlabs.billbox"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.wizlabs.billbox"
        minSdk = 26
        targetSdk = 36
        versionCode = 9
        versionName = "2.4.0"
        // Ship only these 12 locales' resources (drops dozens of unused library translations).
        resourceConfigurations += listOf("en", "hi", "es", "pt-rBR", "in", "ar", "ru", "tr", "vi", "fr", "de", "bn")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Play vitals: readable native crash traces for the bundled ML Kit libraries.
            ndk { debugSymbolLevel = "FULL" }
            val ks = System.getenv("KEYSTORE_FILE")
            if (project.hasProperty("debugSignRelease")) {
                // Local timing builds only (-PdebugSignRelease): release code, debug key. Never uploaded.
                signingConfig = signingConfigs.getByName("debug")
            } else if (!ks.isNullOrBlank()) {
                signingConfig = signingConfigs.create("release") {
                    storeFile = file(ks)
                    storePassword = System.getenv("KEYSTORE_PASSWORD")
                    keyAlias = System.getenv("KEY_ALIAS")
                    keyPassword = System.getenv("KEY_PASSWORD")
                }
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true; buildConfig = true }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.06.01")
    implementation(composeBom)
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.core:core-splashscreen:1.2.0")
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.exifinterface:exifinterface:1.4.0")
    implementation("androidx.tracing:tracing:1.2.0")
    // Installs the bundled baseline profiles (Compose + app) on sideloaded installs too: faster start, smoother first scrolls.
    implementation("androidx.profileinstaller:profileinstaller:1.4.0")

    // Google sign-in + Drive authorization (drive.file scope). Drive itself is called over plain REST.
    implementation("com.google.android.gms:play-services-auth:21.4.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0")

    // Play In-App Updates and In-App Review (Java artifacts, used by com.wizlabs.update).
    implementation("com.google.android.play:app-update:2.1.0")
    implementation("com.google.android.play:review:2.0.2")

    // On-device receipt text reader. Bundled model (works offline and on the very first scan; nothing is downloaded or uploaded).
    implementation("com.google.mlkit:text-recognition:16.0.1")
    implementation("com.google.android.gms:play-services-mlkit-text-recognition-common:19.1.1")
    // ML Kit pulls older appcompat/fragment whose archives are not in the offline cache; the newer ones are.
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("androidx.fragment:fragment:1.8.9")

    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
