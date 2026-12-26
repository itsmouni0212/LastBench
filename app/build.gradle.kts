plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.lastbench.app"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.lastbench.app"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            storeFile = file(providers.gradleProperty("LASTBENCH_STORE_FILE").get())
            storePassword = providers.gradleProperty("LASTBENCH_STORE_PASSWORD").get()
            keyAlias = providers.gradleProperty("LASTBENCH_KEY_ALIAS").get()
            keyPassword = providers.gradleProperty("LASTBENCH_KEY_PASSWORD").get()
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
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
    implementation(libs.opencv)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}


