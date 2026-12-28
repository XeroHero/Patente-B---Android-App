plugins {
    id("com.android.application")
}

android {
    namespace = "dev.xerohero.patente2026"
    compileSdk = 37

    defaultConfig {
        applicationId = "dev.xerohero.patente2026"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.10.1")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.10.0")
}
