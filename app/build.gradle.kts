plugins {
    alias(libs.plugins.notemark.android.application)
    id("dagger.hilt.android.plugin")
}

android {
    namespace = "com.example.notemark"

    defaultConfig {
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            buildConfigField("String", "BASE_URL", "\"https://notemark-api-iy55.onrender.com/\"")
        }
        release {
            buildConfigField("String", "BASE_URL", "\"https://notemark-api-iy55.onrender.com/\"")
        }
    }
}

dependencies {
    with(projects) {
        with(auth) {
            implementation(data)
            implementation(domain)
            implementation(presentation)
        }
        with(core) {
            implementation(data)
            implementation(domain)
            implementation(presentation)
        }
        with(note) {
            implementation(data)
            implementation(domain)
            implementation(presentation)
        }
        with(releases) {
            implementation(data)
            implementation(domain)
            implementation(presentation)
        }
    }

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // splash screen
    implementation(libs.androidx.core.splashscreen)

    // icons extension
    implementation(libs.androidx.material.icons.extended)

    // type-safe navigation
    implementation(libs.navigation.compose)
    implementation(libs.kotlinx.serialization.json)

    // ktor
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.android)
    implementation(libs.ktor.serialization)
    implementation(libs.ktor.client.auth)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.client.cio)
    implementation(libs.ktor.client.logging)

    // hilt
    implementation(libs.bundles.hilt)
    ksp(libs.hilt.android.compiler)
    ksp(libs.hilt.compiler)

    // paging
    implementation(libs.androidx.paging.runtime.ktx)
    implementation(libs.androidx.paging.compose)

    // room
    implementation(libs.bundles.room)
    implementation(libs.androidx.room.paging)
    ksp(libs.room.compiler)

    // lottie files
    implementation(libs.lottie.compose)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.ui.test.junit4)
}
