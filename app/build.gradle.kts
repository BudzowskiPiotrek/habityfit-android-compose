import java.util.Properties
import java.io.FileInputStream

val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localProperties.load(FileInputStream(localPropertiesFile))
}
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.google.devtools.ksp)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.piodev.habityfit"
    compileSdk {
        version = release(35)
    }

    defaultConfig {
        applicationId = "com.example.setpoint"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField(
            "String",
            "LINK_APK",
            "\"${localProperties.getProperty("LINK_APK", "")}\""
        )
        buildConfigField(
            "String",
            "EMAIL_APP",
            "\"${localProperties.getProperty("EMAIL_APP", "")}\""
        )
    }

    buildFeatures {
        compose = true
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
    // --- ICONOS DE MATERIAL DESIGN (Para usar Icons.Default.XXX) ---
    implementation(libs.androidx.compose.material.icons.extended)
    // --- COIL: La librería para cargar imágenes ---
    implementation(libs.coil.compose)
    implementation(libs.coil.gif)

    // --- INTEGRACIÓN HILT Y COMPOSE (Indispensable para hiltViewModel()) ---
    implementation(libs.androidx.hilt.navigation.compose)

    // --- COMPOSE MATERIAL3 Y UI (Para que reconozca Column, Button, Text, etc.) ---
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.navigation.compose)

    // --- LA CONEXIÓN CLAVE ---
    implementation(project(":core:database"))
    implementation(project(":core:network"))
    implementation(project(":core:data"))

    // --- HILT (Para que la App pueda usar la DB) ---
    implementation(libs.hilt.android)
    implementation(libs.androidx.lifecycle.runtime.compose)
    ksp(libs.hilt.compiler)
    implementation(libs.retrofit.core)

    // --- ViewModel KTX (Para usar viewModels en las actividades) ---
    implementation(libs.androidx.lifecycle.viewmodel.ktx)

    // --- RESTO DE TUS LIBRERÍAS ---
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}