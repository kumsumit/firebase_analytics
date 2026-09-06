group = "io.flutter.plugins.firebase.analytics"
version = "1.0-SNAPSHOT"

plugins {
    id("com.android.library")
}

apply(from = "local-config.gradle.kts")

val compileSdkValue = extra["compileSdk"] as Int
val minSdkValue = extra["minSdk"] as Int
val javaVersion = extra["javaVersion"] as JavaVersion

rootProject.allprojects {
    repositories {
        google()
        mavenCentral()
    }
}

val firebaseCoreProject = findProject(":firebase_core")
    ?: throw GradleException(
        "Could not find the firebase_core FlutterFire plugin. " +
            "Have you added it as a dependency in your pubspec?"
    )

val firebaseSdkVersion =
    firebaseCoreProject.findProperty("FirebaseSDKVersion")?.toString()
        ?.takeIf { it.isNotBlank() }
        ?: throw GradleException(
            "FirebaseSDKVersion was not found. " +
                "Please update your firebase_core dependency."
        )

android {
    namespace = "io.flutter.plugins.firebase.analytics"
    compileSdk = compileSdkValue

    defaultConfig {
        minSdk = minSdkValue
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = javaVersion
        targetCompatibility = javaVersion
    }

    sourceSets {
        named("main") {
            kotlin.directories += "src/main/kotlin"
        }

        named("test") {
            kotlin.directories += "src/test/kotlin"
        }
    }

    buildFeatures {
        buildConfig = true
    }

    lint {
        disable += "InvalidPackage"
    }
}

dependencies {
    api(firebaseCoreProject)

    implementation(
        platform("com.google.firebase:firebase-bom:$firebaseSdkVersion")
    )

    implementation("com.google.firebase:firebase-analytics")
    implementation("androidx.annotation:annotation:1.10.0")
}

apply(from = "user-agent.gradle.kts")