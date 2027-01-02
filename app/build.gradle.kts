import java.net.URI
import java.util.Properties
import java.io.FileInputStream

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.lormusic.app"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.klopy.app"
        minSdk = 26
        targetSdk = 35
        val lorraineEndpoint = providers.gradleProperty("lorraineEndpoint").orNull.orEmpty()
        require(lorraineEndpoint.isEmpty() || URI(lorraineEndpoint).let {
            it.scheme == "https" && it.host != null && it.userInfo == null && it.query == null && it.fragment == null
        }) { "lorraineEndpoint must be an HTTPS URL without credentials or query parameters" }
        buildConfigField("String", "LORRAINE_ENDPOINT", "\"$lorraineEndpoint\"")
        // fork key for the official llib library; never commit it
        val llibProps = Properties().apply {
            val file = rootProject.file("keystore.properties")
            if (file.exists()) FileInputStream(file).use { load(it) }
        }
        val llibForkKey = (llibProps.getProperty("LLIB_FORK_KEY") ?: System.getenv("LLIB_FORK_KEY") ?: "")
            .filter { it.isLetterOrDigit() || it == '_' || it == '-' }
        buildConfigField("String", "LLIB_FORK_KEY", "\"$llibForkKey\"")
        versionCode = 11
        versionName = "1.5.0"
    }

    val keystorePropsFile = rootProject.file("keystore.properties")
    val keystoreProps = Properties().apply {
        if (keystorePropsFile.exists()) {
            load(FileInputStream(keystorePropsFile))
        }
    }
    // Without app/klopy.keystore the build falls back to the standard debug key, so it never fails on a missing file.
    val ownKeystore = file("klopy.keystore")
    val hasOwnKeystore = ownKeystore.exists()

    signingConfigs {
        create("release") {
            if (hasOwnKeystore) {
                storeFile = ownKeystore
                storePassword = keystoreProps.getProperty("STORE_PASSWORD", System.getenv("STORE_PASSWORD") ?: "")
                keyAlias = keystoreProps.getProperty("KEY_ALIAS", System.getenv("KEY_ALIAS") ?: "")
                keyPassword = keystoreProps.getProperty("KEY_PASSWORD", System.getenv("KEY_PASSWORD") ?: "")
            }
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName(if (hasOwnKeystore) "release" else "debug")
        }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName(if (hasOwnKeystore) "release" else "debug")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        freeCompilerArgs.add("-Xcontext-parameters")
    }
}

dependencies {
    implementation(files("libs/llib-1.10.3.1.aar"))
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
    implementation("androidx.core:core-ktx:1.19.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")
    implementation("androidx.activity:activity-compose:1.13.0")

    implementation(platform("androidx.compose:compose-bom:2026.09.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")

    implementation("androidx.compose.material3:material3:1.4.0-alpha10")
    implementation("androidx.compose.material:material-icons-extended:1.7.1")

    implementation("dev.chrisbanes.haze:haze:1.7.2")

    implementation("androidx.navigation:navigation-compose:2.10.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.4")

    implementation("androidx.media3:media3-exoplayer:1.4.1")
    implementation("androidx.media3:media3-exoplayer-hls:1.4.1")
    implementation("androidx.media3:media3-session:1.4.1")
    implementation("androidx.media3:media3-common:1.4.1")
    implementation("com.google.zxing:core:3.5.3")
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")

    debugImplementation("androidx.compose.ui:ui-tooling")
}

