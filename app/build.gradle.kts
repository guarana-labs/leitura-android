plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

room {
    // Exported schemas are committed, so future migrations can be written and tested against them.
    schemaDirectory("$projectDir/schemas")
}

android {
    namespace = "br.guaranalabs.leitura_android"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "br.guaranalabs.leitura_android"
        minSdk = 30
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {

    with(libs) {
        implementation(platform(androidx.compose.bom))
        implementation(bundles.compose)

        implementation(platform(koin.bom))
        implementation(bundles.koin)

        implementation(bundles.room)
        ksp(androidx.room.compiler)

        implementation(jsoup)
        implementation(androidx.datastore.preferences)

        implementation(androidx.core.ktx)
        implementation(androidx.lifecycle.runtime.ktx)

        testImplementation(junit)
        androidTestImplementation(platform(androidx.compose.bom))
        androidTestImplementation(androidx.compose.ui.test.junit4)
        androidTestImplementation(androidx.espresso.core)
        androidTestImplementation(androidx.junit)
        debugImplementation(androidx.compose.ui.test.manifest)
        debugImplementation(androidx.compose.ui.tooling)
    }
}
