plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    //alias(libs.plugins.realm.plugin)
    alias(libs.plugins.kotlinxSerialization)
    alias(libs.plugins.google.services)
}

kotlin {
    @Suppress("DEPRECATION")
    androidTarget {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }


    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            export("io.github.mirzemehdi:kmpnotifier:1.6.1")
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    sourceSets {

        androidMain.dependencies {
            implementation(libs.compose.ui.tooling.preview)
            implementation(libs.androidx.activity.compose)
            implementation(libs.ktor.client.okhttp) // OkHttp engine for Android
            implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.aar"))))
            implementation(libs.material)
            implementation(libs.gson)
            implementation(libs.androidx.browser)
            implementation(libs.androidx.biometric)

            implementation(libs.play.services.auth.api.phone)
        }

        iosMain.dependencies {
            //Dawin ktor engine for iOS
            implementation(libs.ktor.client.darwin) // Native iOS engine
        }

        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(libs.skiko)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(compose.preview)
            implementation(libs.navigation.compose)
            implementation(libs.kotlinx.datetime) // Check for the latest version

            //ktor
            implementation(libs.ktor.client.core) // Core Ktor client
            implementation(libs.ktor.client.serialization) // Serialization support
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json) // JSON support with kotlinx.serialization
            implementation(libs.ktor.client.logging) // Logging dependency

            //MoKo(mobile kotlin)
            implementation(libs.mvvm.core) // only ViewModel, EventsDispatcher, Dispatchers.UI
            implementation(libs.mvvm.compose) // api mvvm-core, getViewModel for Compose Multiplatform
            implementation(libs.permissions.compose) // permissions api + compose extensions
            implementation(libs.permissions.camera)
            implementation(libs.permissions.location)

            implementation(libs.navigator)
            implementation(libs.navigator.screen.model)
            implementation(libs.navigator.transitions)
            implementation(libs.navigator.koin)
            implementation(libs.koin.core)
            implementation(libs.koin.compose)

            //implementation(libs.mongodb.realm)
            implementation(libs.kotlin.coroutines)
            implementation(libs.stately.common)

            // Enables FileKit without Compose dependencies
            implementation(libs.filekit.core)
            implementation(compose.materialIconsExtended)

            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor3)

            api(libs.kevinnzou.webview.multiplatform)
            api(libs.mirzemehdi.kmpnotifier)

        }
    }
}

android {
    signingConfigs {
        create("release") {
            storeFile =
                file("C:\\Users\\pc\\AndroidStudioProjects\\offer_mobile_app\\storeFile\\offerSa")
            storePassword = "123456"
            keyAlias = "Key0"
            keyPassword = "123456"
        }
    }
    namespace = "com.offer.sa"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    sourceSets["main"].manifest.srcFile("src/androidMain/AndroidManifest.xml")
    sourceSets["main"].res.srcDirs("src/androidMain/res")



    defaultConfig {
        applicationId = "com.offer.Ksa"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 5
        versionName = "5.0"
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86", "x86_64")
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
        }
    }

    buildFeatures {
        dataBinding = true
    }

    @Suppress("UnstableApiUsage")
    androidResources {
        generateLocaleConfig = true
        localeFilters.addAll(listOf("en", "ar"))
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    dependencies {
        debugImplementation(libs.compose.ui.tooling)
        implementation(libs.androidx.appcompat)
        implementation(libs.androidx.camera.lifecycle)
    }
}
