import java.util.Properties
import org.gradle.api.tasks.Sync

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Signing credentials are read only from an ignored local properties file.
// CI creates this file from GitHub Actions secrets for the duration of the job.
val signingProperties = Properties()
val signingPropertiesFile = rootProject.file("keystore.properties")
if (signingPropertiesFile.isFile) {
    signingPropertiesFile.inputStream().use { signingProperties.load(it) }
}

val releaseStoreFile = signingProperties.getProperty("storeFile")?.let { rootProject.file(it) }
val releaseStorePassword = signingProperties.getProperty("storePassword")
val releaseKeyAlias = signingProperties.getProperty("keyAlias")
val releaseKeyPassword = signingProperties.getProperty("keyPassword")
val releaseSigningConfigured = releaseStoreFile?.isFile == true &&
    !releaseStorePassword.isNullOrBlank() &&
    !releaseKeyAlias.isNullOrBlank() &&
    !releaseKeyPassword.isNullOrBlank()

val generatedSimulatorAssets = layout.buildDirectory.dir("generated/simulator-assets")
val syncSimulatorAssets by tasks.registering(Sync::class) {
    from(rootProject.file("simulator")) {
        include("index.html", "app.js", "style.css")
    }
    into(generatedSimulatorAssets.map { it.dir("simulator") })
}

android {
    namespace = "com.weldguide.pro"
    compileSdk = 34

    sourceSets {
        getByName("main") {
            assets.srcDir(generatedSimulatorAssets)
        }
    }

    defaultConfig {
        applicationId = "com.weldguide.pro"
        minSdk = 26
        targetSdk = 34
        versionCode = 13
        versionName = "1.8.2"
    }

    signingConfigs {
        if (releaseSigningConfigured) {
            create("release") {
                storeFile = requireNotNull(releaseStoreFile)
                storePassword = requireNotNull(releaseStorePassword)
                keyAlias = requireNotNull(releaseKeyAlias)
                keyPassword = requireNotNull(releaseKeyPassword)
            }
        }
    }

    buildTypes {
        release {
            if (releaseSigningConfigured) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        debug {
            isMinifyEnabled = false
            // Install the simulator preview beside the stable application.
            applicationIdSuffix = ".kcp2"
            versionNameSuffix = "-simulator"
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
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.8"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

tasks.named("preBuild").configure {
    dependsOn(syncSimulatorAssets)
}

// Never silently produce an unsigned artifact when a release task is requested.
val validateReleaseSigning by tasks.registering {
    group = "verification"
    description = "Checks that release signing credentials and keystore are configured."
    doLast {
        check(releaseStoreFile?.isFile == true) {
            "Release signing keystore is missing. Configure keystore.properties or GitHub Actions secrets."
        }
        check(!releaseStorePassword.isNullOrBlank()) { "Release storePassword is missing." }
        check(!releaseKeyAlias.isNullOrBlank()) { "Release keyAlias is missing." }
        check(!releaseKeyPassword.isNullOrBlank()) { "Release keyPassword is missing." }
    }
}

tasks.configureEach {
    if (name == "assembleRelease" || name == "bundleRelease" || name == "packageRelease") {
        dependsOn(validateReleaseSigning)
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.02.00")
    implementation(composeBom)

    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.7.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.datastore:datastore-preferences:1.0.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
}
