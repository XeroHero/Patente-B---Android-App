import java.util.Properties

plugins {
    id("com.android.application")
}

// Applied only once the Firebase config is in place, so the app still builds without it.
if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}

// Release signing details, kept out of Git. Without them the release APK is left unsigned.
val keystore = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

android {
    namespace = "dev.xerohero.patente2026"
    compileSdk = 37

    defaultConfig {
        applicationId = "dev.xerohero.patente2026"
        minSdk = 24
        targetSdk = 37
        versionCode = 8
        versionName = "1.7"
    }

    signingConfigs {
        if (!keystore.getProperty("password").isNullOrEmpty()) {
            create("release") {
                storeFile = file(keystore.getProperty("file"))
                storePassword = keystore.getProperty("password")
                keyAlias = keystore.getProperty("alias")
                keyPassword = keystore.getProperty("password")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.findByName("release")
        }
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
    implementation(platform("com.google.firebase:firebase-bom:35.3.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    implementation("androidx.credentials:credentials:1.6.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.6.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.2.1")
    testImplementation("junit:junit:4.13.2")
}
