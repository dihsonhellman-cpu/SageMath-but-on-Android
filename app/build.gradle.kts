plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.chaquopy.chaquopy")
}

android {
    namespace = "com.sagecalc.app"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.sagecalc.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "1.11"
    }
    // Custom task to rename debug APK
    tasks.register("renameDebugApk") {
        doLast {
            // Find debug APK in build outputs
            val debugApk = project.files("app/build/outputs/debug/app-debug.apk")
            if (debugApk.exists()) {
                debugApk.renameTo file("YourCalc.apk")
                println("Renamed to YourCalc.apk")
            }
        }
    }
    tasks.named("assembleDebug") {
        dependsOn("renameDebugApk")
    }
    sourceSets.main {
        python {
            installDir = "${rootProject.findProperty('CHAQUOPY_INSTALL_DIR') ?: 'python3'}"
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.11.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")
    implementation("androidx.activity:activity-ktx:1.7.2")
    implementation("androidx.fragment:fragment-ktx:1.6.1")
    implementation("com.chaquopy:chaquopy:${rootProject.findProperty('chaquopy_version')}")
    testImplementation("junit:junit:${rootProject.findProperty('junit_version')}")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}