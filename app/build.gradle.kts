plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.universalkeyboard"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.universalkeyboard"
        minSdk = 28 // BluetoothHidDevice (phone-as-keyboard) API arrived in Android 9
        targetSdk = 34
        // CI passes these in; local builds fall back to dev values.
        versionCode = (System.getenv("VERSION_CODE") ?: "1").toInt()
        versionName = System.getenv("VERSION_NAME") ?: "0.1.0-dev"
    }

    // CI signs every build with the same permanent key (from repo secrets), so
    // each new APK installs as an update over the previous one. Local builds
    // without the key fall back to the machine's own debug key.
    val stableKeystore = System.getenv("SIGNING_KEYSTORE")
    signingConfigs {
        if (stableKeystore != null) {
            create("stable") {
                storeFile = file(stableKeystore)
                storeType = "pkcs12"
                storePassword = System.getenv("SIGNING_STORE_PASSWORD")
                keyAlias = System.getenv("SIGNING_KEY_ALIAS")
                keyPassword = System.getenv("SIGNING_STORE_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            if (stableKeystore != null) signingConfig = signingConfigs.getByName("stable")
        }
        release {
            isMinifyEnabled = false
            // Same permanent key as debug, so installed copies update in place. Without
            // the key (pull requests), fall back to the local debug key.
            signingConfig = signingConfigs.getByName(if (stableKeystore != null) "stable" else "debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}
