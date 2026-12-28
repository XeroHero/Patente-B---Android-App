// AGP ships its own Kotlin; this raises it, which the newest Firebase and sign-in libraries need.
buildscript {
    dependencies {
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.5.0")
    }
}

plugins {
    id("com.android.application") version "9.5.3" apply false
    id("com.google.gms.google-services") version "4.6.0" apply false
}
