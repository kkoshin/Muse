import com.mikepenz.aboutlibraries.plugin.DuplicateMode
import com.mikepenz.aboutlibraries.plugin.DuplicateRule
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.jetbrainsCompose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlinx.serialization)
    alias(libs.plugins.sqldelight)
    alias(libs.plugins.about)
    alias(libs.plugins.kotlin.cocoapods)
}

kotlin {
    androidTarget()
    jvm()

    cocoapods {
        name = "muse"
        version = "0.2.2"
        summary = "muse feature"
        homepage = "https://github.com/kkoshin"
        ios.deploymentTarget = "16.0"

        pod("lame")
    }

    // iosX64 已移除：Compose Multiplatform 1.11 起，CMP / navigation3 / lifecycle
    // 都不再发布 ios_x64 变体，Intel 模拟器目标无法解析依赖。
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "muse"
            isStatic = true
        }
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.logcat)
            implementation(libs.sugar)
            implementation(libs.bundles.jetpack)
            implementation(libs.documentfile)
            // 之前靠 aboutlibraries 传递进来，显式声明避免上游改动后断链
            implementation(libs.kotlinx.collections.immutable)
            implementation(libs.koin.android)
            implementation(dependencies.create(libs.lame.get()).toString()) {
                exclude(group = "com.android.support")
            }
            implementation(libs.sql.android)
            implementation(libs.bundles.media3)
            implementation(libs.browser)
        }
        commonMain.dependencies {
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material)
            implementation(libs.compose.ui)
            implementation(libs.compose.material.icons.extended)
            implementation(libs.compose.resources)
            implementation(libs.kotlinx.json)
            implementation(project(":elevenlabs"))
            implementation(libs.bundles.about)
            implementation(libs.bytesize)
            implementation(libs.okio)
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.kotlinx.datetime)
            implementation(libs.navigation3.ui)
            implementation(libs.navigation3.lifecycle)
            implementation(libs.androidx.datastore)
            implementation(libs.androidx.datastore.preferences)
            implementation(libs.lifecycle.viewmodel)
            implementation(libs.lifecycle.runtime.compose)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.koin.test)
        }
        androidUnitTest.dependencies {
            implementation(libs.junit)
            implementation(libs.compose.ui.test.junit4)
            implementation(libs.robolectric)
        }
        iosMain.dependencies {
            implementation(libs.sql.ios)
        }
        jvmMain.dependencies {
            implementation(libs.sql.jvm)
        }
    }

    targets.configureEach {
        compilations.configureEach {
            compileTaskProvider.get().compilerOptions {
                freeCompilerArgs.add("-Xexpect-actual-classes")
            }
        }
    }
}

// Auto-generate aboutlibraries.json before resource copying
tasks.configureEach {
    if (name == "copyNonXmlValueResourcesForCommonMain") {
        dependsOn("exportLibraryDefinitions")
    }
}

android {
    namespace = "io.github.kkoshin.muse"
    compileSdk = libs.versions.android.compileSdk
        .get()
        .toInt()

    sourceSets["main"].manifest.srcFile("src/androidMain/AndroidManifest.xml")
    sourceSets["main"].res.srcDirs("src/androidMain/res")

    defaultConfig {
        minSdk = libs.versions.android.minSdk
            .get()
            .toInt()
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        release {
            consumerProguardFiles(
                "proguard-rules.pro",
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
    }
    dependencies {
        debugImplementation(libs.compose.ui.tooling.preview)
        debugImplementation(libs.compose.ui.tooling)
        // Declares the host activity used by createAndroidComposeRule in JVM tests.
        debugImplementation(libs.compose.ui.test.manifest)
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            // SettingScreenScreenshotTest launches a ComponentActivity declared by
            // compose.ui.test.manifest, which is only merged into the debug variant.
            // Keep screenshot tests on testDebugUnitTest; release unit tests skip them.
            all { test ->
                if (test.name.contains("Release")) {
                    test.filter.excludeTestsMatching(
                        "io.github.kkoshin.muse.feature.setting.SettingScreenScreenshotTest"
                    )
                }
            }
        }
    }

    lint {
        targetSdk = libs.versions.android.targetSdk.get().toInt()
    }
}

sqldelight {
    databases {
        create("AppDatabase") {
            packageName.set("io.github.kkoshin.muse.database")
        }
    }
}

// To enable the prior behavior, you can simply configure this in your build script
aboutLibraries {
    library {
        duplicationMode = DuplicateMode.KEEP
        duplicationRule = DuplicateRule.SIMPLE
    }
    export {
        outputFile.set(project.file("src/commonMain/composeResources/files/aboutlibraries.json"))
    }
}
