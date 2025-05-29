import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

val appSigningPropertiesFile = rootProject.file("app-signing.properties")
val appSigningProperties = Properties()
if (appSigningPropertiesFile.exists() && appSigningPropertiesFile.isFile) {
    appSigningPropertiesFile.inputStream().use { appSigningProperties.load(it) }
} else {
    throw GradleException("Missing app-signing.properties file in the project root.")
}

android {
    namespace = "com.shivambeohar.diceroller"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.shivambeohar.diceroller"
        minSdk = 28
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            storeFile = File(rootDir, appSigningProperties.getProperty("storeFile") as String)
            storePassword = appSigningProperties.getProperty("storePassword") as String
            keyAlias = appSigningProperties.getProperty("keyAlias") as String
            keyPassword = appSigningProperties.getProperty("keyPassword") as String
        }
    }

    buildTypes {
        getByName("debug") {
            applicationIdSuffix = ".debug"
            isDebuggable = true
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = true
            isDebuggable = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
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
    }
}

// Need to add this because  project is including two different versions of the same annotations library
// (annotations-12.0 and annotations-23.0.0) from different groups (com.intellij and org.jetbrains)

// com.intellij:annotations:12.0 → older, usually brought by IntelliJ/IDE libraries (coming from com.android.tools:common:31.9.1)
// org.jetbrains:annotations:23.0.0 → newer, used by Kotlin and coroutines
//
//These two contain duplicate classes, so the compiler throws an error.
configurations.all {
    exclude(group = "com.intellij", module = "annotations")
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.room.compiler)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}