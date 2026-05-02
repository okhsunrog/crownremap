import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties

plugins {
    id("com.android.application")
    id("kotlin-android")
}

val properties = gradleLocalProperties(rootDir)

android {
    compileSdk = 33

    defaultConfig {
        applicationId = "dev.okhsunrog.crownremap"
        minSdk = 30
        targetSdk = 33
        versionCode = 1
        versionName = "1.0.0"
    }

    signingConfigs {
        create("release") {
            storeType = properties.getProperty("signing.release.storeType", "PKCS12")
            storeFile = rootDir.resolve(properties.getProperty("signing.release.storeFile", "keystore.p12"))
            storePassword = properties.getProperty("signing.release.storePassword", "")
            keyAlias = properties.getProperty("signing.release.keyAlias", "")
            keyPassword = properties.getProperty("signing.release.keyPassword", "")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs["release"]
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.8.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.6.4")
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")
}
