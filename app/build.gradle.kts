plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.laptopblog"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.laptopblog"
        minSdk = 23
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation("androidx.constraintlayout:constraintlayout:2.2.1")
}
