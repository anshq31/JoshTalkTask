import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinx.serialization)
    alias(libs.plugins.sqldelight)
}

kotlin {

    androidTarget{
        compilerOptions{
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }


    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }
    
    sourceSets {
        androidMain.dependencies {
            implementation(compose.preview)
            implementation(libs.androidx.activity.compose)

            // --- KTOR Android Engine ---
            implementation("io.ktor:ktor-client-okhttp:2.3.9")

            // --- SQLDelight Android Driver ---
            implementation("app.cash.sqldelight:android-driver:2.0.2")

        }
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(compose.materialIconsExtended)
            // --- VOYAGER (Navigation) ---
            val voyagerVersion = "1.0.0"
            implementation("cafe.adriel.voyager:voyager-navigator:$voyagerVersion")
            implementation("cafe.adriel.voyager:voyager-screenmodel:$voyagerVersion")

            // --- KTOR (Networking) ---
            val ktorVersion = "3.0.1"
            implementation("io.ktor:ktor-client-core:$ktorVersion")
            implementation("io.ktor:ktor-client-content-negotiation:$ktorVersion")
            implementation("io.ktor:ktor-serialization-kotlinx-json:$ktorVersion")
//            implementation(libs.ktor.client.core)
//            implementation(libs.ktor.client.content.negotiation)
//            implementation(libs.ktor.serialization.kotlinx.json)
//            implementation(libs.ktor.client.logging)

            // --- SQLDELIGHT (Database) ---
            val sqlDelightVersion = "2.0.2"
            implementation("app.cash.sqldelight:runtime:$sqlDelightVersion")
            implementation("app.cash.sqldelight:coroutines-extensions:$sqlDelightVersion")

            // --- COROUTINES ---
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")

            implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.6.1")
            implementation(libs.kotlinx.datetime)

            //---Coil----
//            implementation(libs.coil.compose)
//            implementation(libs.coil.network.ktor)
            implementation(libs.coil.compose)
            implementation(libs.landscapist.coil3)


        }
        iosMain.dependencies {
            // --- KTOR iOS Engine ---
            implementation("io.ktor:ktor-client-darwin:2.3.9")

            // --- SQLDelight iOS Driver ---
            implementation("app.cash.sqldelight:native-driver:2.0.2")
        }
        commonTest.dependencies {

        }
    }

}

android {
    namespace = "com.ansh.joshtask"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.ansh.joshtask"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

sqldelight{
    databases{
        create("TaskDataBase"){
            packageName.set("com.ansh.joshtask")
        }
    }
}

dependencies {
    debugImplementation(compose.uiTooling)
}

