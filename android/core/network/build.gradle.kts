plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.universaldownloader.core.network"
    compileSdk = 35

    defaultConfig { minSdk = 26 }
    buildFeatures { buildConfig = true }
    buildTypes {
        debug {
            buildConfigField("Boolean", "ENABLE_HTTP_LOGGING", "true")
            buildConfigField("String", "API_BASE_URL", "\"http://10.0.2.2:3000/api/v1/\"")
        }
        release {
            buildConfigField("Boolean", "ENABLE_HTTP_LOGGING", "false")
            val apiUrl = providers.gradleProperty("productionApiBaseUrl")
                .orElse(providers.environmentVariable("PRODUCTION_API_BASE_URL"))
                .orElse("https://api.example.invalid/api/v1/").get()
            require(apiUrl.startsWith("https://")) { "Production API URL must use HTTPS" }
            if (apiUrl.contains("example.invalid") && providers.environmentVariable("CI").orNull == "true") {
                throw GradleException("Production API URL must be configured in CI")
            }
            buildConfigField("String", "API_BASE_URL", "\"$apiUrl\"")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
}
