import java.util.Properties

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.kotlinAndroid)
    alias(libs.plugins.jetbrainsCompose)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.googleServices) apply false
}

// Apply Google Services plugin when androidApp/google-services.json is present (kept outside git).
if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}

// Release signing: locally reads ~/.school-management-system/keystore.properties;
// CI writes the same file from repository secrets and sets SCHOOL_KEYSTORE_PROPERTIES.
val signing = Properties().apply {
    val f = file(
        System.getenv("SCHOOL_KEYSTORE_PROPERTIES")
            ?: "${System.getProperty("user.home")}/.school-management-system/keystore.properties"
    )
    if (f.exists()) f.inputStream().use { load(it) }
}

android {
    namespace = "com.schoolestate.android"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.schoolestate.android"
        minSdk = 24
        targetSdk = 36
        versionCode = (project.findProperty("schoolVersionCode") as String?)?.toInt() ?: 1
        versionName = "1.0.0"

        val apiUrl = (project.findProperty("schoolApiUrl") as String?)
            ?: "https://school-api.eleliafrika.com/api/v1"
        resValue("string", "api_url", apiUrl)
    }
    signingConfigs {
        if (signing.getProperty("storeFile") != null) {
            create("release") {
                storeFile = file(signing.getProperty("storeFile"))
                storePassword = signing.getProperty("storePassword")
                keyAlias = signing.getProperty("keyAlias")
                keyPassword = signing.getProperty("keyPassword")
            }
        }
    }
    buildTypes {
        getByName("debug") {
            manifestPlaceholders["usesCleartextTraffic"] = "true"
        }
        getByName("release") {
            manifestPlaceholders["usesCleartextTraffic"] = "false"
            isMinifyEnabled = false
            signingConfig = signingConfigs.findByName("release")
        }
    }
    buildFeatures {
        compose = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation(projects.shared)
    implementation(libs.androidx.activity.compose)
}
