plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.example.cinegame"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.example.cinegame"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    // Keep your default Android stuff (usually these are already there):
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation(libs.material.v1110)
    implementation(libs.androidx.constraintlayout.v214)

    // --- PASTE THESE EXACT LINES ---

    // 1. Retrofit (Networking)
    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")

    // 2. Gson (JSON Translator)
    implementation("com.google.code.gson:gson:2.13.2")

    // 3. Glide (Images)
    implementation("com.github.bumptech.glide:glide:5.0.5")

    // 4. Navigation (For switching screens)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation("androidx.navigation:navigation-ui-ktx:2.9.6")
    implementation(libs.androidx.contentpager)
    implementation(libs.androidx.junit.ktx)
    testImplementation(kotlin("test"))
}