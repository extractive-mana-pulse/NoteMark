plugins {
    alias(libs.plugins.notemark.android.library.compose)
}

android {
    namespace = "com.example.auth.presentation"
}

dependencies {
    with(projects) {
        implementation(core.domain)
        implementation(auth.domain)
        implementation(core.presentation)
    }
}
