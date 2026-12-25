plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21"
}

val productionSigningEnvironment = mapOf(
    "keystore" to System.getenv("AGENTCALL_ANDROID_KEYSTORE_FILE"),
    "keystorePassword" to System.getenv("AGENTCALL_ANDROID_KEYSTORE_PASSWORD"),
    "keyAlias" to System.getenv("AGENTCALL_ANDROID_KEY_ALIAS"),
    "keyPassword" to System.getenv("AGENTCALL_ANDROID_KEY_PASSWORD"),
)
val configuredProductionSigningValues =
    productionSigningEnvironment.filterValues { !it.isNullOrBlank() }
if (configuredProductionSigningValues.isNotEmpty() &&
    configuredProductionSigningValues.size != productionSigningEnvironment.size
) {
    throw GradleException(
        "Production Android signing is partially configured; set all required AGENTCALL_ANDROID_* variables.",
    )
}
val productionSigningConfigured =
    configuredProductionSigningValues.size == productionSigningEnvironment.size
val productionKeystore =
    productionSigningEnvironment.getValue("keystore")?.let(::file)
if (productionSigningConfigured &&
    (productionKeystore == null || !productionKeystore.isAbsolute || !productionKeystore.isFile)
) {
    throw GradleException(
        "AGENTCALL_ANDROID_KEYSTORE_FILE must identify an existing absolute regular file outside the repository.",
    )
}

android {
    namespace = "com.callagent.gateway"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.callagent.gateway"
        minSdk = 26
        targetSdk = 35
        versionCode = 334
        versionName = "1.1.0"
    }

    signingConfigs {
        if (productionSigningConfigured) {
            create("production") {
                storeFile = productionKeystore
                storePassword = productionSigningEnvironment.getValue("keystorePassword")
                keyAlias = productionSigningEnvironment.getValue("keyAlias")
                keyPassword = productionSigningEnvironment.getValue("keyPassword")
                enableV1Signing = false
                enableV2Signing = true
                enableV3Signing = true
                enableV4Signing = false
            }
        }
    }

    buildTypes {
        debug {
            // Keep the cloud/CLI debug APK installable beside the production
            // release APK. The CLI transport is tested independently and
            // must not require uninstalling the stable USB dialer.
            applicationIdSuffix = ".cli"
            versionNameSuffix = "-cli"
        }
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (productionSigningConfigured) {
                signingConfig = signingConfigs.getByName("production")
            }
        }
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    sourceSets {
        getByName("test").resources.srcDir(rootProject.file("protocol"))
    }
}

tasks.register("verifyProductionSigningConfigured") {
    group = "verification"
    description = "Fails unless all protected production Android signing inputs are configured."
    doLast {
        if (!productionSigningConfigured) {
            throw GradleException(
                "Production Android signing is not configured. " +
                    "Set the documented AGENTCALL_ANDROID_* environment variables.",
            )
        }
    }
}

dependencies {
    // Core Android
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")

    // Jetpack Compose BOM
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.navigation:navigation-compose:2.8.5")

    // Shizuku for root-free privileged operations
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")
    implementation("dev.rikka.shizuku:shared:13.1.5")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

    // Networking
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // JSON
    implementation("com.google.code.gson:gson:2.11.0")

    // Debug
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    // Pure JVM unit tests for device-selection and profile safety logic.
    testImplementation("junit:junit:4.13.2")
}
