import java.util.Properties
import kotlin.apply

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.template2025"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.android_login_auth2"//"com.example.template2025" //"com.example.android_login_auth2"
        minSdk = 30
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Load local.properties and expose variables to BuildConfig
    val localProps = Properties().apply {
        val f = rootProject.file("local.properties")
        if (f.exists()) {
            f.inputStream().use { load(it) }
        }
    }

    buildTypes {
        debug {
            buildConfigField(
                "String",
                "WEB_CLIENT_ID",
                "\"${localProps.getProperty("WEB_CLIENT_ID", "")}\""
            )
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
        buildFeatures {
            compose = true
            buildConfig = true
        }
    }

    dependencies {

        implementation(libs.androidx.core.ktx)
        implementation(libs.androidx.lifecycle.runtime.ktx)
        implementation(libs.androidx.activity.compose)
        implementation(platform(libs.androidx.compose.bom))
        implementation(libs.androidx.compose.ui)
        implementation(libs.androidx.compose.ui.graphics)
        implementation(libs.androidx.compose.ui.tooling.preview)
        implementation(libs.androidx.compose.material3)
        testImplementation(libs.junit)
        androidTestImplementation(libs.androidx.junit)
        androidTestImplementation(libs.androidx.espresso.core)
        androidTestImplementation(platform(libs.androidx.compose.bom))
        androidTestImplementation(libs.androidx.compose.ui.test.junit4)
        debugImplementation(libs.androidx.compose.ui.tooling)
        debugImplementation(libs.androidx.compose.ui.test.manifest)

        implementation("androidx.compose.material:material-icons-extended-android:1.6.7")


        //DataStore
        implementation("androidx.datastore:datastore-preferences:1.1.7")

        // Navigation
        implementation("androidx.navigation:navigation-compose:2.9.4")


        // ViewModel
        implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
        implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")

        implementation(platform("com.google.firebase:firebase-bom:34.4.0"))

        // Firebase Auth
        implementation("com.google.firebase:firebase-auth")

        // Google Identity, new Credential Manager path
        implementation("androidx.credentials:credentials:1.5.0")
        implementation("androidx.credentials:credentials-play-services-auth:1.5.0")
        implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")

        // Coroutines for await() on Tasks
        implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
        implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.10.2")

        // Networking to call your Node API
        implementation("com.squareup.retrofit2:retrofit:3.0.0")
        implementation("com.squareup.retrofit2:converter-gson:3.0.0")
        implementation("com.squareup.okhttp3:okhttp:5.2.1")
        implementation("com.squareup.okhttp3:logging-interceptor:5.2.1")


        // DataStore Preferences
        implementation("androidx.datastore:datastore-preferences:1.1.7")

    }
}