plugins {
    alias(libs.plugins.notemark.android.library.compose)
}

android {
    namespace = "com.example.core.presentation"
}

dependencies {
    implementation(projects.core.domain)
}