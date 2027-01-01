plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val calculatedVersionCode: Int by rootProject.extra
val calculatedVersionName: String by rootProject.extra

android {
    namespace = "sark.tools.sys"
    compileSdk = 36

    defaultConfig {
        applicationId = "sark.tools.sys"
        minSdk = 29
        targetSdk = 36
        versionCode = calculatedVersionCode
        versionName = calculatedVersionName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        androidResources.localeFilters += listOf("en", "te")

        ndk {
            abiFilters.clear()
            abiFilters.add("arm64-v8a")
        }
    }

    signingConfigs {
        val releaseKeystore = run {
            val rootRelease = rootProject.file("release.jks")
            val homeRelease = file("${System.getProperty("user.home")}/.android/release.jks")
            if (rootRelease.exists()) rootRelease else homeRelease
        }
        val envPassword = System.getenv("KEYSTORE_PASSWORD") ?: System.getenv("KEY_PASSWORD") ?: ""
        val fallbackPass = if (releaseKeystore.name == "release.jks") "sarktools" else "android"
        val resolvedPassword = envPassword.ifEmpty { fallbackPass }
        val resolvedAlias = System.getenv("KEY_ALIAS") ?: "sarktools"

        create("shared") {
            if (releaseKeystore.exists()) {
                storeFile = releaseKeystore
                storePassword = resolvedPassword
                keyAlias = resolvedAlias
                keyPassword = resolvedPassword
            }
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("shared")
        }
        release {
            signingConfig = signingConfigs.getByName("shared")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    base {
        archivesName.set("sark-system-tools-$calculatedVersionName")
    }

    buildFeatures {
        compose = true
    }

    kotlin {
        jvmToolchain(21)
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    val composeBom = platform(libs.compose.bom)
    implementation(composeBom)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons)
    implementation(libs.compose.foundation)

    implementation(libs.activity.compose)
    implementation(libs.core.ktx)
    implementation(libs.lifecycle.runtime.compose)

    testImplementation(libs.junit)
}
