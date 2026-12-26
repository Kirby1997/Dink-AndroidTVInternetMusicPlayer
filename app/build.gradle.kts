import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

// Release signing secrets live in keystore.properties (gitignored), NEVER in source.
// Copy keystore.properties.template → keystore.properties and fill it after running the
// keytool command in RELEASE.md. If the file is absent the release variant falls back to
// the debug key so local `assembleRelease` still works — but a debug-signed build CANNOT
// be uploaded to Play.
val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystorePropsFile.exists()) keystorePropsFile.inputStream().use { load(it) }
}
val hasUploadKey = keystorePropsFile.exists()

android {
    namespace = "com.example.dink_smb_player"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        // Store-facing identity. applicationId is permanent once published — it differs
        // from the code `namespace` above (com.example.*) on purpose; Play only governs
        // applicationId, and renaming 100 source packages buys nothing.
        applicationId = "com.dink.player"
        minSdk = 31
        targetSdk = 36
        versionCode = 12
        versionName = "1.6.0"
    }

    // "github" = sideload build with the in-app updater (check + download + install).
    // "play" = Play Store build: no REQUEST_INSTALL_PACKAGES, no self-update (Play policy).
    // Same applicationId; the updater verifies the downloaded APK's signer before installing.
    flavorDimensions += "distribution"
    productFlavors {
        create("github") {
            dimension = "distribution"
            buildConfigField("boolean", "SELF_UPDATE", "true")
        }
        create("play") {
            dimension = "distribution"
            buildConfigField("boolean", "SELF_UPDATE", "false")
        }
    }

    signingConfigs {
        if (hasUploadKey) {
            create("upload") {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            // R8 shrink + resource shrink (NO obfuscation — see proguard-rules.pro
            // -dontobfuscate). Cuts dead code + unused resources for a smaller APK while
            // keeping the build reversible.
            isMinifyEnabled = true
            isShrinkResources = true
            // Real upload key when keystore.properties exists, else debug key so local
            // verification builds still succeed (debug-signed = NOT uploadable to Play).
            signingConfig = if (hasUploadKey) signingConfigs.getByName("upload")
                            else signingConfigs.getByName("debug")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    testOptions {
        // JVM unit tests touch media3 classes whose constructors call android.os
        // statics (e.g. PlaybackException → SystemClock); return defaults instead
        // of throwing "not mocked".
        unitTests.isReturnDefaultValues = true
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging {
        resources {
            // Bouncy Castle ships data files for code smbj never touches: post-quantum
            // (picnic tables alone were ~1.2 MB in older bcprov) and the X.509
            // CertPathReviewer message bundles. R8 strips the classes, not these.
            excludes += "org/bouncycastle/pqc/**"
            excludes += "org/bouncycastle/x509/CertPathReviewerMessages*.properties"
            // smbj's java.nio FileSystem adapter (com.hierynomus.smbfs), which Dink doesn't
            // use; proguard-rules.pro drops the classes this file names.
            excludes += "META-INF/services/java.nio.file.spi.FileSystemProvider"
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.tv.material)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.androidx.activity.compose)

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.security.crypto)
    implementation(libs.androidx.work.runtime.ktx)

    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)

    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.session)
    implementation(libs.androidx.media3.inspector)

    implementation(libs.jaudiotagger)

    implementation(libs.okhttp)

    implementation(libs.smbj)
    constraints {
        // smbj 0.15.0 asks for bcprov 1.85.2; we choose the newer 1.86.
        implementation(libs.bouncycastle.bcprov) {
            because("newer than the 1.85.2 smbj asks for; never below 1.78.1 (CVE-2024-29857/30171/30172/34447)")
        }
        implementation(libs.guava) {
            because("guava < 33.7.2 has CVE-2026-102554 (via media3)")
        }
    }
    // smbj pulls slf4j-api 2.x transitively. Without a provider it logs
    // "No SLF4J providers were found" once at startup; slf4j-nop is the
    // no-op provider that silences it — we don't want library logs in logcat.
    runtimeOnly(libs.slf4j.nop)

    testImplementation(libs.junit)
    testImplementation(libs.mockito.kotlin)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
