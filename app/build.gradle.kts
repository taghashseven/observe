plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)   // ✅ use the alias
    kotlin("plugin.serialization") version "1.9.0" // match your Kotlin version
}

android {
    namespace = "co.zw.floki.observe"
    compileSdk = 36

    defaultConfig {
        applicationId = "co.zw.floki.observe"
        minSdk = 33
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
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

configurations.all {
    resolutionStrategy {
        force("org.tensorflow:tensorflow-lite:2.17.0")
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.compose.foundation)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // icons
    implementation(libs.androidx.compose.material3)


    // room
    val roomVersion = "2.6.1"

    // Room runtime
    implementation("androidx.room:room-runtime:$roomVersion")

    // Kotlin extensions (coroutines, Flow support)
    implementation("androidx.room:room-ktx:$roomVersion")

    // Room compiler with KSP (instead of kapt)
    ksp("androidx.room:room-compiler:$roomVersion")


    // serialization
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0")

    implementation("org.jetbrains.compose.material:material-icons-extended:1.7.3")

    // navigation component
    implementation("androidx.navigation:navigation-compose:2.9.4")

    // coil
    implementation("io.coil-kt:coil-compose:2.7.0")


    // data store
    implementation("androidx.datastore:datastore-preferences:1.1.7")

}

