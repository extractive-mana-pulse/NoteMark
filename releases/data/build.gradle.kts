plugins {
    alias(libs.plugins.notemark.android.library)
}

android {
    namespace = "com.example.releases.data"
}

dependencies {
    implementation(projects.releases.domain)
}