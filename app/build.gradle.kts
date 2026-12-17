import java.security.MessageDigest

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.protobuf")
}

// Identify the loaded code independently of versionName, including local rebuilds.
val moduleSourceDigest = MessageDigest.getInstance("SHA-256")
val moduleInputs = fileTree("src/main").files + listOf(
    buildFile, rootProject.file("build.gradle.kts"), rootProject.file("settings.gradle.kts"),
    rootProject.file("gradle.properties"), rootProject.file("gradle/libs.versions.toml"),
    rootProject.file("gradle/wrapper/gradle-wrapper.properties"),
).filter { it.isFile }
moduleInputs.sortedBy { it.relativeTo(rootDir).invariantSeparatorsPath }.forEach { input ->
    moduleSourceDigest.update(input.relativeTo(rootDir).invariantSeparatorsPath.toByteArray(Charsets.UTF_8))
    moduleSourceDigest.update(0.toByte())
    moduleSourceDigest.update(input.readBytes())
    moduleSourceDigest.update(0.toByte())
}
val moduleBuildId = moduleSourceDigest.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }

android {
    namespace = "uk.noammm.aamods"
    compileSdk = 36

    defaultConfig {
        applicationId = "uk.noammm.aamods"
        minSdk = 26
        targetSdk = 35
        versionCode = 14
        versionName = "0.3.0-dev3"
        // This local compatibility branch has no published update channel.
        buildConfigField("String", "UPDATE_REPOSITORY", "\"\"")
        buildConfigField("String", "MODULE_BUILD_ID", "\"$moduleBuildId\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    compileOnly("de.robv.android.xposed:api:82")
    implementation("com.google.android.material:material:1.14.0")
    implementation("com.google.protobuf:protobuf-javalite:3.25.5")
    testImplementation("junit:junit:4.13.2")
}

// The Android Auto protocol messages of the phone screen head unit, from Headunit Revived's .proto files
protobuf {
    protoc { artifact = "com.google.protobuf:protoc:3.25.5" }
    generateProtoTasks {
        all().forEach { task ->
            task.builtins { create("java") { option("lite") } }
        }
    }
}
