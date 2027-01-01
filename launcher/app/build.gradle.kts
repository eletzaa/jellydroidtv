import java.util.Base64

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Local builds (build.ps1): build output outside OneDrive, otherwise syncing locks files.
System.getenv("JELLYDROID_BUILD_DIR")?.let { layout.buildDirectory.set(file("$it/app")) }

android {
    namespace = "de.jellydroid.launcher"
    compileSdk = 34

    defaultConfig {
        applicationId = "de.jellydroid.launcher"
        minSdk = 28
        targetSdk = 34
        versionCode = 132
        versionName = "1.32"
    }

    // The signing key is NOT in the (public) repo. Order:
    // 1. Environment variable JELLYDROID_KEYSTORE_B64 (keystore as Base64, e.g. cloud environment or GitHub secret)
    // 2. Environment variable JELLYDROID_KEYSTORE (path to the file)
    // 3. launcher/signing/debug.keystore (local, excluded via .gitignore)
    // Without a key the local debug key is used; the APK then cannot be installed over
    // the installed version with "adb install -r".
    val tvKey: File? = run {
        val b64 = System.getenv("JELLYDROID_KEYSTORE_B64")?.trim()
        val path = System.getenv("JELLYDROID_KEYSTORE")?.trim()
        when {
            !b64.isNullOrEmpty() -> layout.buildDirectory.file("signing/tv.keystore").get().asFile.also {
                it.parentFile.mkdirs()
                it.writeBytes(Base64.getMimeDecoder().decode(b64))
            }
            !path.isNullOrEmpty() -> file(path)
            else -> rootProject.file("signing/debug.keystore")
        }.takeIf { it.exists() }
    }
    signingConfigs {
        if (tvKey != null) create("tv") {
            storeFile = tvKey
            storePassword = System.getenv("JELLYDROID_KEYSTORE_PASSWORD") ?: "android"
            keyAlias = System.getenv("JELLYDROID_KEY_ALIAS") ?: "androiddebugkey"
            keyPassword = System.getenv("JELLYDROID_KEY_PASSWORD") ?: "android"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.findByName("tv") ?: signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.09.00")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.5")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.tv:tv-material:1.0.0")
    implementation(project(":airplay"))
    // Home Assistant: WebSocket + login, QR code for logging in from the phone
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.google.zxing:core:3.5.3")
    // Built-in player (V1.18): playback directly from Jellyfin
    val media3 = "1.4.1"
    implementation("androidx.media3:media3-exoplayer:$media3")
    implementation("androidx.media3:media3-exoplayer-hls:$media3")
    implementation("androidx.media3:media3-ui:$media3")
    // Check the phone interface on the computer (./gradlew testReleaseUnitTest)
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
