plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "id.asep.fmtransmitter"
    compileSdk = 35
    defaultConfig {
        applicationId = "id.asep.fmtransmitter"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "1.1.0"
    }
}
