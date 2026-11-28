plugins {
    alias(libs.plugins.notemark.android.library)
}

android {
    namespace = "com.example.note.data"
}

dependencies {
    implementation(projects.note.domain)
}