plugins {
    alias(libs.plugins.notemark.android.library)
}

android {
    namespace = "com.example.core.data"
}

dependencies {
    implementation(projects.core.domain)
}
