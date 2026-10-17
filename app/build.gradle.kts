plugins {
    alias(libs.plugins.android.application)
    // Applied Kotlin plugin for standard Kotlin support in Android
    alias(libs.plugins.kotlin.android)
    // KSP (Kotlin Symbol Processing) for modern, fast Room code generation
    alias(libs.plugins.ksp)
}

android {
    // Aligned package namespace with NavEase project conventions
    namespace = "com.example.navease"
    
    // Configured stable Android SDK 34 for maximum library compatibility
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.navease"
        minSdk = 26 // Android 8.0 required for Foreground Services notification channels
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        
        vectorDrawables {
            useSupportLibrary = true
        }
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
    }

    // Enabled Jetpack Compose for map overlays and accessible UI development
    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.8"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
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
    // -------------------------------------------------------------------------
    // Core Android & Jetpack Compose UI
    // -------------------------------------------------------------------------
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)

    // -------------------------------------------------------------------------
    // Local Room Database (Obstacle Storage & Local Caching)
    // -------------------------------------------------------------------------
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx) // Enables Kotlin Coroutines/Flow for DB operations
    ksp(libs.androidx.room.compiler) // Generates DAO concrete implementations via KSP

    // -------------------------------------------------------------------------
    // Networking & APIs (Directions API / Route Fetching)
    // -------------------------------------------------------------------------
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)

    // -------------------------------------------------------------------------
    // WEEK 3-4 DELIVERABLES: Google Maps SDK & Location Services
    // -------------------------------------------------------------------------
    // Jetpack Compose wrapper for Google Maps rendering (Target: Map FPS >= 55)
    implementation("com.google.maps.android:maps-compose:4.3.3")
    
    // Core Google Maps SDK for Android
    implementation("com.google.android.gms:play-services-maps:18.2.0")
    
    // Fused Location Provider Client for location updates & dynamic rerouting
    implementation("com.google.android.gms:play-services-location:21.2.0")

    // Android Maps Utils (Polyline decoding for step-free route rendering)
    implementation("com.google.maps.android:android-maps-utils:3.8.0")

    // -------------------------------------------------------------------------
    // Testing Frameworks (Target: Route Accuracy & Performance Verification)
    // -------------------------------------------------------------------------
    testImplementation(libs.junit)
    testImplementation("org.robolectric:robolectric:4.11.1") // Fast JVM unit testing without emulator
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
