plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.gms.google-services")
}

android {
    namespace = "com.cockroach.tailoringmeasurements"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.cockroach.tailoringmeasurements"
        minSdk = 26
        targetSdk = 34
        versionCode = 3
        versionName = "1.0.18"

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    // Sign every build with the BUNDLED debug keystore (app/src/main/assets/debug.keystore)
    // so the APK signature is the same on every machine. The SHA-1 of this key
    // (83:7D:31:1E:B3:D1:8D:0A:A3:80:3D:51:9F:8B:BB:78:EC:0F:00:6C) is the one
    // registered in the Firebase console — Google Sign-In only works when the
    // APK signature matches the registered SHA-1. This is a DEBUG key only;
    // a Play Store release would need a separate release key.
    signingConfigs {
        create("cockroachDebug") {
            storeFile = file("src/main/assets/debug.keystore")
            storePassword = "cockroach"
            keyAlias = "cockroach-debug"
            keyPassword = "cockroach"
            isV1SigningEnabled = true
            isV2SigningEnabled = true
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("cockroachDebug")
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.06.00")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.2")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3:1.3.0")
    implementation("androidx.compose.material:material-icons-extended:1.7.0")

    // Firebase — Auth (Google sign-in) + Firestore (cloud book)
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-firestore-ktx")
    // Classic Google Sign-In client (stable, no Credential Manager setup needed)
    implementation("com.google.android.gms:play-services-auth:21.2.0")
    // Coil — loads the freshly picked gallery photo preview
    implementation("io.coil-kt:coil-compose:2.7.0")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
