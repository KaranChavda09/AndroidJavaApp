plugins {
    alias(libs.plugins.android.application)

    id("com.google.gms.google-services")

}

android {
    namespace = "com.example.myapplication"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.myapplication"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        lint {
            abortOnError = true
            checkReleaseBuilds = true
        }
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)

    implementation ("com.github.bumptech.glide:glide:5.0.9")

    // Firebase version management
    implementation(platform("com.google.firebase:firebase-bom:35.3.0"))

    // Firebase Authentication
    implementation("com.google.firebase:firebase-auth")

    // Firebase Cloud Firestore
    implementation("com.google.firebase:firebase-firestore")


// Retrofit
    implementation("com.squareup.retrofit2:retrofit:3.0.0")

// Gson converter
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")

// OkHttp
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

// OkHttp logging
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")


// JUnit
    testImplementation("junit:junit:4.13.2")

// Mockito
    testImplementation("org.mockito:mockito-core:5.18.0")

}