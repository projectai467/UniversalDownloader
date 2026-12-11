plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.universaldownloader.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.universaldownloader.app"
        minSdk = 26
        targetSdk = 35
        versionCode = providers.gradleProperty("versionCode").orElse("1").get().toInt()
        versionName = providers.gradleProperty("versionName").orElse("1.0.0").get()
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            val signingStore = providers.gradleProperty("releaseStoreFile").orElse(providers.environmentVariable("RELEASE_STORE_FILE")).orNull
            val signingPassword = providers.gradleProperty("releaseStorePassword").orElse(providers.environmentVariable("RELEASE_STORE_PASSWORD")).orNull
            val signingAlias = providers.gradleProperty("releaseKeyAlias").orElse(providers.environmentVariable("RELEASE_KEY_ALIAS")).orNull
            val signingKeyPassword = providers.gradleProperty("releaseKeyPassword").orElse(providers.environmentVariable("RELEASE_KEY_PASSWORD")).orNull
            if (signingStore != null && signingPassword != null && signingAlias != null && signingKeyPassword != null) {
                signingConfig = signingConfigs.create("release")
                signingConfig?.storeFile = file(signingStore)
                signingConfig?.storePassword = signingPassword
                signingConfig?.keyAlias = signingAlias
                signingConfig?.keyPassword = signingKeyPassword
            } else if (providers.environmentVariable("CI").orNull == "true") {
                throw GradleException("Release signing secrets are required in CI")
            }
        }
    }

    flavorDimensions += "environment"
    productFlavors {
        create("development") {
            dimension = "environment"
            buildConfigField("String", "API_BASE_URL", "\"http://10.0.2.2:3000/api/v1/\"")
        }
        create("production") {
            dimension = "environment"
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

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:data"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:domain"))
    implementation(project(":core:network"))
    implementation(project(":feature:downloads"))
    implementation(project(":feature:home"))
    implementation(project(":feature:library"))
    implementation(project(":feature:settings"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.icons)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.hilt.work)
    ksp(libs.hilt.compiler)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
