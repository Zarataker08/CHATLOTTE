plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.chatlotte.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.chatlotte.app"
        minSdk = 24
        targetSdk = 28
        versionCode = 1
        versionName = "0.1.0"
    }

    buildFeatures { buildConfig = true }
}
