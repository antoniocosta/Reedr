import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

// Reedr's own release key lives outside the repo: ~/.config/signing/reedr/release.jks, with its alias and passwords in
// signing.properties next to it. Without that folder (a clean clone elsewhere) builds fall back to Gradle's debug key.
val reedrSigningDir = File(System.getProperty("user.home"), ".config/signing/reedr")
val reedrSigning = File(reedrSigningDir, "signing.properties").takeIf { it.isFile }?.let { f -> Properties().apply { f.inputStream().use(::load) } }

android {
    namespace = "net.uncorp.reedr"
    compileSdk = libs.versions.compileSdk.get().toInt()
    defaultConfig {
        applicationId = "net.uncorp.reedr"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 100
        versionName = "0.1.0"
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    androidResources { localeFilters += listOf("en") }
    signingConfigs {
        if (reedrSigning != null) create("reedr") {
            storeFile = File(reedrSigningDir, "release.jks")
            storePassword = reedrSigning.getProperty("storePassword")
            keyAlias = reedrSigning.getProperty("keyAlias")
            keyPassword = reedrSigning.getProperty("keyPassword")
            enableV2Signing = true
            enableV3Signing = true
        }
    }
    // Debug and release share the app ID, so both sign with the release key: Either one installs over the other
    val reedrKey = signingConfigs.findByName("reedr") ?: signingConfigs.getByName("debug")
    buildTypes {
        debug {
            signingConfig = reedrKey
        }
        release {
            signingConfig = reedrKey
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    packaging { resources { excludes += listOf("META-INF/version-control-info.textproto", "META-INF/*.version") } }
    dependenciesInfo { includeInApk = false; includeInBundle = false }
}

ksp { arg("room.schemaLocation", "$projectDir/schemas") }

dependencies {
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.okhttp)
    implementation(libs.jsoup)
    implementation(libs.androidx.core)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.webkit)
    implementation(libs.androidx.datastore.preferences)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.material.icons.extended)
    testImplementation(libs.junit)
}
