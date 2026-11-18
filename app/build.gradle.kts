plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.google.services)


}

android {
    namespace = "com.example.myapplication"
    
    // Configured stable Android SDK 34 for maximum library compatibility
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.myapplication"
        minSdk = 26 // Android 8.0 required for Foreground Services notification channels
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        
        vectorDrawables {
            useSupportLibrary = true
        }

        //buildConfigField(
          //  "String",
          //  "MAPTILER_KEY",
           // "\"${project.findProperty("MAPTILER_KEY") ?: ""}\""
        //)     https://api.maptiler.com/maps/openstreetmap/?key=QvbeYuacyyl60eApVlBe#0.7/22.80535/2.86559
        buildConfigField("String", "MAPTILER_KEY", "\"QvbeYuacyyl60eApVlBe\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    // Java 17 compatibility required for modern Android Gradle plugin toolchains
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs += listOf("-Xskip-metadata-version-check")
    }

    // Enabled Jetpack Compose for map overlays and accessible UI development
    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
        jniLibs {
            useLegacyPackaging = false
        }
    }

    // Includes resources in local JVM unit tests for Robolectric execution
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
}

dependencies {
    // Import the Firebase BoM
    implementation(platform("com.google.firebase:firebase-bom:35.1.0"))
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-auth")

    // WorkManager
    implementation("androidx.work:work-runtime-ktx:2.9.0")

    // Core Android & Jetpack Compose UI

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)

    // Local Room Database (Obstacle Storage & Local Caching)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx) // Enables Kotlin Coroutines/Flow for DB operations
    ksp(libs.androidx.room.compiler) // Generates DAO concrete implementations via KSP


    // Networking & APIs (Directions API / Route Fetching)

    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)

    // OSMdroid (OpenStreetMap for Android)
    implementation("org.osmdroid:osmdroid-android:6.1.18")
    implementation("androidx.preference:preference-ktx:1.2.1")

    // Google Maps SDK & Location Services

    // Jetpack Compose wrapper for Google Maps rendering (Target: Map FPS >= 55)
    implementation("com.google.maps.android:maps-compose:4.3.3")
    
    // Core Google Maps SDK for Android
    implementation("com.google.android.gms:play-services-maps:18.2.0")
    
    // Fused Location Provider Client for location updates & dynamic rerouting
    implementation("com.google.android.gms:play-services-location:21.2.0")

    // Android Maps Utils (Polyline decoding for step-free route rendering)
    implementation("com.google.maps.android:android-maps-utils:3.8.0")

    // CameraX
    implementation("androidx.camera:camera-camera2:1.4.1")
    implementation("androidx.camera:camera-lifecycle:1.4.1")
    implementation("androidx.camera:camera-view:1.4.1")

    // ML Kit
    implementation("com.google.mlkit:text-recognition:16.0.1")
    implementation("com.google.mlkit:text-recognition-chinese:16.0.1")
    implementation("com.google.mlkit:object-detection:17.0.2")


    // Coroutines + Play Services bridge
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.8.1")

    // Hilt
    implementation("com.google.dagger:hilt-android:2.51.1")
    ksp("com.google.dagger:hilt-android-compiler:2.51.1")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")
    // Testing Frameworks (Target: Route Accuracy & Performance Verification)

    testImplementation(libs.junit)
    testImplementation("org.robolectric:robolectric:4.11.1") // Fast JVM unit testing without emulator
    testImplementation("androidx.test:core-ktx:1.6.1")
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
