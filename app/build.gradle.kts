plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.alisson.jarvis"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.alisson.jarvis"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    // On-device generative inference; the model itself is selected by the user at runtime.
    implementation("com.google.ai.edge.litertlm:litertlm-android:latest.release")
}
