plugins {
    id("com.android.application")
}

android {
    namespace = "com.commit451.bitmapji.sample"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.commit451.bitmapji.sample"
        // Current AppCompat and Core require API 23; the library still supports API 16.
        minSdk = 23
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        viewBinding = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.8.0")
    implementation("androidx.core:core-ktx:1.19.1")
    implementation("com.github.jinatonic.confetti:confetti:1.1.2")
    implementation(project(":bitmapji"))
}
