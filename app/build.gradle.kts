plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "org.yae.drugtaking"
    compileSdk = 35

    data class SignConfig(val storeFile:String, val storePassword:String, val keyAlias:String,
                          val keyPassword:String)

    fun getSigningConfig(key:String):SignConfig {
        return SignConfig(
            storeFile = project.property("signing.${key}.storeFile") as String,
            storePassword = project.property("signing.${key}.storePassword") as String,
            keyAlias = project.property("signing.${key}.keyAlias") as String,
            keyPassword = project.property("signing.${key}.keyPassword") as String
        )
    }
    signingConfigs {
        if (project.hasProperty("signing.debug.storeFile")) {
            getByName("debug") {
                val config = getSigningConfig("debug")
                storeFile = file(config.storeFile)
                storePassword = config.storePassword
                keyAlias = config.keyAlias
                keyPassword = config.keyPassword
            }
        }

        if (project.hasProperty("signing.release.storeFile")) {
            create("release") {
                val config = getSigningConfig("release")
                storeFile = file(config.storeFile)
                storePassword = config.storePassword
                keyAlias = config.keyAlias
                keyPassword = config.keyPassword
            }
        }
    }


    defaultConfig {
        applicationId = "org.yae.drugtaking"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            this.
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(project(":db"))
    // hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    // lifecycle
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.rutime.compose)
    // pretty time
    implementation(libs.pretty.time)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}