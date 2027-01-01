plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Local builds (build.ps1): build output outside OneDrive, otherwise syncing locks files.
System.getenv("JELLYDROID_BUILD_DIR")?.let { layout.buildDirectory.set(file("$it/airplay")) }

val nativeDeps: Configuration by configurations.creating { isTransitive = false }
val nativeDepsDir = layout.buildDirectory.dir("nativeDeps")

android {
    namespace = "de.jellydroid.launcher.airplay"
    compileSdk = 34
    ndkVersion = "27.0.12077973"

    defaultConfig {
        minSdk = 28
        // Philips TVs are ARM; x86 is for the emulator only.
        ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a") }
        externalNativeBuild {
            cmake {
                arguments += listOf("-DANDROID_STL=c++_shared", "-DNATIVE_DEPS=" + nativeDepsDir.get().asFile.absolutePath)
            }
        }
        consumerProguardFiles("consumer-rules.pro")
    }
    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
            // Intermediate files of the C build outside OneDrive as well
            System.getenv("JELLYDROID_BUILD_DIR")?.let { buildStagingDirectory = file("$it/airplay-cxx") }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures {
        compose = true
    }
    sourceSets["main"].jniLibs.srcDir(nativeDepsDir.map { it.dir("jniLibs") })
}

// Oboe and OpenSSL come as prebuilt libraries from Maven (Prefab AARs). Instead of the Prefab tool,
// which fails on JAVA_TOOL_OPTIONS (set by build.ps1), the .so files and headers are unpacked here.
tasks.register<Sync>("extractNativeDeps") {
    from({ nativeDeps.files.map { zipTree(it) } })
    for (m in listOf("crypto", "oboe")) {
        include("prefab/modules/$m/include/**")
        include("prefab/modules/$m/libs/android.arm64-v8a/*.so", "prefab/modules/$m/libs/android.armeabi-v7a/*.so")
    }
    eachFile {
        val seg = relativePath.segments // prefab, modules, <modul>, include|libs, ...
        relativePath = if (seg[3] == "include") RelativePath(true, "include", seg[2], *seg.drop(4).toTypedArray())
        else RelativePath(true, "jniLibs", seg[4].removePrefix("android."), seg.last())
    }
    includeEmptyDirs = false
    into(nativeDepsDir)
}
tasks.configureEach {
    if (name.startsWith("configureCMake") || name.startsWith("buildCMake") || name.contains("JniLib")) dependsOn("extractNativeDeps")
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.09.00")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.tv:tv-material:1.0.0")
    // AirPlay video: same version as the built-in player in the app module
    val media3 = "1.4.1"
    implementation("androidx.media3:media3-exoplayer:$media3")
    implementation("androidx.media3:media3-exoplayer-hls:$media3")
    implementation("androidx.media3:media3-datasource-okhttp:$media3")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    nativeDeps("com.google.oboe:oboe:1.9.3@aar")
    nativeDeps("com.android.ndk.thirdparty:openssl:1.1.1q-beta-1@aar")
}
