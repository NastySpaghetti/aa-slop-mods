plugins { id("com.android.application") version "8.7.3" }

dependencies { implementation("androidx.core:core:1.16.0") }

android {
    namespace = "uk.noammm.aamods.fixture"
    compileSdk = 36
    defaultConfig {
        applicationId = "uk.noammm.aamods.fixture"
        minSdk = 31
        targetSdk = 35
        versionCode = 1
        versionName = "test-only-1"
    }
    flavorDimensions += "declaration"
    productFlavors {
        create("declared") { dimension = "declaration"; applicationIdSuffix = ".declared" }
        create("undeclared") { dimension = "declaration"; applicationIdSuffix = ".undeclared" }
    }
}
