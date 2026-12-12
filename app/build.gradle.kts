plugins {
    alias(libs.plugins.android)
    alias(libs.plugins.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "app.findback"
    compileSdk = 37
    defaultConfig {
        applicationId = "app.findback"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    sourceSets["test"].kotlin.directories.add("src/androidTest/kotlin")
    testOptions.unitTests.isIncludeAndroidResources = true
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
ksp { arg("room.schemaLocation", "$projectDir/schemas") }

dependencies {
    implementation(platform(libs.bom))
    implementation(libs.activity)
    implementation(libs.ui)
    implementation(libs.material)
    implementation(libs.viewmodel)
    implementation(libs.lifecycle)
    implementation(libs.room)
    ksp(libs.compiler)
    implementation(libs.camera2)
    implementation(libs.camera.view)
    implementation(libs.camera.lifecycle)
    implementation(libs.exif)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(platform(libs.bom))
    testImplementation(libs.compose.test)
    androidTestImplementation(platform(libs.bom))
    androidTestImplementation(libs.compose.test)
    androidTestImplementation(libs.runner)
}
