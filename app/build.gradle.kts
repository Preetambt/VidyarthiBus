plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    // Enable after adding a real app/google-services.json from Firebase Console.
    // id("com.google.gms.google-services")
}

android {
    namespace = "com.vidyarthi.bus"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.vidyarthi.bus"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        val geminiKey = providers.gradleProperty("GEMINI_API_KEY").orNull ?: ""
        buildConfigField("String", "GEMINI_API_KEY", "\"$geminiKey\"")
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
        }
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-database-ktx")
    implementation("com.google.android.gms:play-services-location:21.3.0")
    implementation("androidx.activity:activity-ktx:1.9.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0")
    testImplementation("junit:junit:4.13.2")
}
