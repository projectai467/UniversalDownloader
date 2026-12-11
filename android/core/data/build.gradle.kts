plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.universaldownloader.core.data"
    compileSdk = 35

    defaultConfig {
        minSdk = 26
        val hosts = providers.gradleProperty("downloadAllowedHosts").orElse("").get()
        require(hosts.matches(Regex("[A-Za-z0-9.,-]*"))) { "downloadAllowedHosts must be comma-separated DNS names" }
        buildConfigField("String", "DOWNLOAD_ALLOWED_HOSTS", "\"$hosts\"")
    }
    buildFeatures { buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    api(project(":core:domain"))
    implementation(project(":core:common"))
    implementation(project(":core:network"))
    implementation(project(":core:database"))
    implementation(libs.hilt.android)
    implementation(libs.kotlinx.coroutines)
    implementation(libs.androidx.work)
    implementation(libs.androidx.core.ktx)
    implementation(libs.okhttp)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    implementation(libs.hilt.work)
    testImplementation(libs.junit)
    testImplementation(libs.okhttp.mockwebserver)
    ksp(libs.hilt.compiler)
}
