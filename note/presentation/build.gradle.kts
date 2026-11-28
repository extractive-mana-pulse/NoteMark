plugins {
    alias(libs.plugins.notemark.android.library.compose)
}

android {
    namespace = "com.example.note.presentation"
}

dependencies {
    with(projects) {
        implementation(core.domain)
        implementation(note.domain)
        implementation(core.presentation)
    }
}