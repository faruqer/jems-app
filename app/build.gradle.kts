plugins {
    id("com.android.application")
}

android {
    namespace = "com.example.lostitemreport"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.lostitemreport"
        minSdk = 28
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    // Creates ActivityMainBinding, ActivitySummaryBinding, ... from the layouts
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("androidx.activity:activity-ktx:1.10.1")
    implementation("com.google.android.material:material:1.12.0")
}
