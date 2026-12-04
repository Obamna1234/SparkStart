plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.sparkstart.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.sparkstart.app"
        minSdk = 26
        targetSdk = 35
        // Single source of truth: the VERSION file at the repo root (e.g. 1.1.0).
        // versionCode = major*10000 + minor*100 + patch, so it always goes up with the version.
        val appVersion = rootProject.file("VERSION").readText().trim()
        require(Regex("""(0|[1-9]\d*)\.(0|[1-9]\d?)\.(0|[1-9]\d?)""").matches(appVersion)) { "VERSION must look like 1.2.3, got '$appVersion'" }
        val (vMaj, vMin, vPat) = appVersion.split(".").map { it.toInt() }
        require(vMin < 100 && vPat < 100) { "minor/patch must be < 100" }
        versionCode = vMaj * 10000 + vMin * 100 + vPat
        versionName = appVersion
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Release signing comes ONLY from CI secrets in the protected "release" environment.
    // No keystore or password is stored in this repo. Without the secrets, only
    // debug (test) builds are possible, and those are never published.
    val ksPath = System.getenv("SPARKSTART_KEYSTORE_FILE")
    val haveReleaseKey = ksPath != null && file(ksPath).exists()
    signingConfigs {
        if (haveReleaseKey) {
            create("release") {
                storeFile = file(ksPath!!)
                storeType = "pkcs12"
                storePassword = System.getenv("SPARKSTART_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("SPARKSTART_KEY_ALIAS")
                keyPassword = System.getenv("SPARKSTART_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (haveReleaseKey) signingConfig = signingConfigs.getByName("release")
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
    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

dependencies {
    val bom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(bom)
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation(bom)
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
