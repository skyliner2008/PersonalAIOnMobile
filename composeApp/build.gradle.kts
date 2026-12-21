import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.sqlDelight)
    alias(libs.plugins.kotlinx.serialization)
}

// iOS target is temporarily disabled — re-enable with: ./gradlew build -PenableIos=true
val enableIos = project.findProperty("enableIos") == "true"

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
            freeCompilerArgs.add("-Xexpect-actual-classes")
        }
    }
    
    if (enableIos) {
        listOf(
            iosArm64(),
            iosSimulatorArm64()
        ).forEach { iosTarget ->
            iosTarget.binaries.framework {
                baseName = "ComposeApp"
                isStatic = true
                freeCompilerArgs += "-Xexpect-actual-classes"
            }
        }
    }
    
    sourceSets {
        all {
            languageSettings.optIn("kotlin.experimental.ExperimentalObjCName")
        }

        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.activity.compose)
            implementation(libs.sqldelight.android.driver)
            implementation(libs.ktor.client.okhttp)

            // CameraX
            implementation(libs.camerax.core)
            implementation(libs.camerax.camera2)
            implementation(libs.camerax.lifecycle)
            implementation(libs.camerax.view)

            // ML Kit Face Detection (Gaze tracking, Desk Sentry, Copycat, face profiles)
            implementation("com.google.android.gms:play-services-mlkit-face-detection:17.1.0")
            // MediaPipe: hands and gestures (assets/models/gesture_recognizer.task) and things in view
            // (assets/models/efficientdet_lite0.tflite) — the latter replaced ML Kit object detection's five classes
            implementation("com.google.mediapipe:tasks-vision:0.10.35")

            // ONNX Runtime for Local Embeddings (Android only)
            // Upgraded from 1.19.2 → 1.23.0 for 16 KB page size alignment (Google Play requirement Nov 2025)
            implementation("com.microsoft.onnxruntime:onnxruntime-android:1.23.0")

            // Avatar mode: the Godot engine (see the `dependencies` block below for the engine itself)
            implementation(libs.androidx.fragment)
            implementation(libs.androidx.documentfile)
        }
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.icons.core)
            implementation(libs.compose.icons.extended)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            
            implementation(libs.kotlinx.datetime)
            implementation(libs.kotlinx.serialization.json)
            
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.contentNegotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.ktor.client.websockets)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.multiplatform.webview)
        }
        if (enableIos) {
            iosMain.dependencies {
                implementation(libs.sqldelight.native.driver)
                implementation(libs.ktor.client.darwin)
            }
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

android {
    namespace = "com.skyliner2008.jarvis"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.skyliner2008.jarvis"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 3
        versionName = "1.2.0"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
        jniLibs {
            // Phones are arm64-v8a; excluding non-arm64 native libs across Godot, MediaPipe, ONNX Runtime & ML Kit
            // saves ~60+ MB per APK (x86/x86_64/armeabi-v7a libonnxruntime.so alone is ~60 MB)
            excludes += listOf(
                "lib/armeabi-v7a/libgodot_android.so",
                "lib/x86/libgodot_android.so",
                "lib/x86_64/libgodot_android.so",
                "lib/armeabi-v7a/libmediapipe_tasks_jni.so",
                "lib/x86/libmediapipe_tasks_jni.so",
                "lib/x86_64/libmediapipe_tasks_jni.so",
                "lib/armeabi-v7a/libonnxruntime.so",
                "lib/x86/libonnxruntime.so",
                "lib/x86_64/libonnxruntime.so",
                "lib/armeabi-v7a/libonnxruntime4j_jni.so",
                "lib/x86/libonnxruntime4j_jni.so",
                "lib/x86_64/libonnxruntime4j_jni.so",
                "lib/armeabi-v7a/libmlkitcommonpipeline.so",
                "lib/x86/libmlkitcommonpipeline.so",
                "lib/x86_64/libmlkitcommonpipeline.so"
            )
        }
    }
    sourceSets {
        // the robot exported from pet_godot/ (pet_godot/tools/export_to_app.ps1), at the assets root where
        // the engine looks for its project
        getByName("main").assets.srcDir("src/androidMain/godot-assets")
    }
    androidResources {
        // the export keeps its imported resources in a ".godot" folder, which aapt's default pattern drops
        ignoreAssetsPattern = "!.svn:!.git:!.gitignore:!.ds_store:!*.scc:!CVS:!thumbs.db:!picasa.ini:!*~"
    }
    // ติดตั้งเฉพาะผู้ใช้หลัก — `adb install` ปกติติดตั้งให้ทุก user profile
    // เครื่องที่เปิด Dual Messenger ของซัมซุง (user 95 = DUAL_APP) จึงได้ไอคอนแอปโคลนเพิ่มมาทุกครั้งที่ installDebug
    installation {
        installOptions("--user", "0")
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
    applicationVariants.all {
        val variantName = name
        outputs.all {
            val outputImpl = this as? com.android.build.gradle.internal.api.BaseVariantOutputImpl
            outputImpl?.outputFileName = "PersonalAIBot-${variantName}.apk"
        }
    }
}

// Avatar mode's engine: Godot's Android library, the same version the robot is exported with (4.7.2).
// The local copy comes from the Godot export templates already on this PC (pet_godot/tools/export_to_app.ps1
// puts it here; it is too big for git); without it Gradle takes the same library from Maven Central.
val godotAar = file("libs/godot-lib.template_release.aar")
dependencies {
    if (godotAar.exists()) {
        implementation(files(godotAar))
    } else {
        implementation("org.godotengine:godot:4.7.2.stable")
    }
}

configurations.all {
    resolutionStrategy {
        force("androidx.core:core:1.15.0")
        force("androidx.core:core-ktx:1.15.0")
    }
}

sqldelight {
    databases {
        create("JarvisDatabase") {
            packageName.set("com.skyliner2008.jarvis.db")
        }
    }
}
