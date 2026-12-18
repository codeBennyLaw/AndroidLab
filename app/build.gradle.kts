plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlin.serialization)
}

androidComponents {
    onVariants { variant ->
        variant.outputs.forEach { output ->
            output.outputFileName.set(
                output.versionName.map { versionName ->
                    val normalizedVersion = versionName.removeSuffix("-profile").removeSuffix("-uitest").replace('.', '-')
                    "${rootProject.name}-${variant.name}-v-$normalizedVersion.apk"
                }
            )
        }
    }
}

android {
    namespace = "com.example.androidlab"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "com.example.androidlab"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables.useSupportLibrary = true
    }

    buildTypes {
        debug {
            optimization {
                enable = true
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-debug.pro",
            )
            applicationIdSuffix = ".debug"
            buildConfigField("String", "BUILD_VARIANT_LABEL", "\"调试版\"")
        }
        release {
            optimization {
                enable = true
            }
            buildConfigField("String", "BUILD_VARIANT_LABEL", "\"正式版\"")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
        create("profile") {
            initWith(getByName("release"))
            isDebuggable = false
            signingConfig = signingConfigs.getByName("debug")
            applicationIdSuffix = ".profile"
            versionNameSuffix = "-profile"
            matchingFallbacks += "release"
            buildConfigField("String", "BUILD_VARIANT_LABEL", "\"性能分析版\"")
        }
        // Instrumentation shares app dependencies. Run its reflective Kotlin/Compose APIs
        // without shrinking; profile the optimized, non-debuggable profile variant separately.
        create("uiTest") {
            initWith(getByName("debug"))
            optimization { enable = false }
            applicationIdSuffix = ".uitest"
            versionNameSuffix = "-uitest"
            matchingFallbacks += "debug"
        }
    }
    testBuildType = "uiTest"

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        screenshotTests.create("screenshotTest") {
            engineVersion = libs.versions.screenshot.get()
            targetVariants.add("debug")
            dependencies {
                implementation(libs.androidx.compose.ui.tooling)
                implementation(libs.android.screenshot.validation)
            }
        }
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.adaptive.navigation3)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.navigation.suite)
    implementation(libs.androidx.compose.material.icons.extended)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.bundles.room)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.appcompat)
    implementation(libs.google.material)

    testImplementation(libs.junit)
    testImplementation(libs.sqlite.jdbc)
    testImplementation(libs.coroutines.test)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    add("uiTestImplementation", libs.androidx.compose.ui.test.manifest)
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
    }
}


abstract class BundleLearningSourcesTask : DefaultTask() {
    @get:InputDirectory
    abstract val sourceRoot: org.gradle.api.file.DirectoryProperty
    @get:Input
    abstract val sourcePaths: org.gradle.api.provider.ListProperty<String>
    @get:OutputDirectory
    abstract val outputDirectory: org.gradle.api.file.DirectoryProperty
    @get:javax.inject.Inject
    abstract val fileOperations: org.gradle.api.file.FileSystemOperations

    @TaskAction
    fun bundle() {
        fileOperations.sync {
            from(sourceRoot) { include(sourcePaths.get()) }
            into(outputDirectory)
        }
    }
}
val bundleLearningSources = tasks.register<BundleLearningSourcesTask>("bundleLearningSources") {
    sourceRoot.set(layout.projectDirectory.dir("src/main/java"))
    sourcePaths.set(listOf("com/example/androidlab/home/HomeViewModel.kt", "com/example/androidlab/home/HomeScreen.kt",
        "com/example/androidlab/home/NavigationIconFeedback.kt", "com/example/androidlab/home/RetainedTabContent.kt",
        "com/example/androidlab/home/LessonLibrary.kt", "com/example/androidlab/navigation/AppNavGraph.kt",
        "com/example/androidlab/lesson/ProjectLabPanels.kt", "com/example/androidlab/lesson/SqlWorkspace.kt",
        "com/example/androidlab/lesson/OfflineCache.kt", "com/example/androidlab/data/LearningRepository.kt",
        "com/example/androidlab/data/local/AndroidLabDatabase.kt", "com/example/androidlab/data/local/TrainingDao.kt",
        "com/example/androidlab/data/StartupAppearanceCache.kt", "com/example/androidlab/MainActivity.kt"))
    sourcePaths.addAll(listOf("com/example/androidlab/curriculum/LogicSandbox.kt",
        "com/example/androidlab/curriculum/KotlinWorkshop.kt",
        "com/example/androidlab/lesson/LessonDemoPanels.kt", "com/example/androidlab/curriculum/RoomLearningPanels.kt",
        "com/example/androidlab/curriculum/SemanticsLab.kt",
        "com/example/androidlab/curriculum/LearningEngines.kt", "com/example/androidlab/curriculum/DeviceEngine.kt",
        "com/example/androidlab/curriculum/FaultEngine.kt", "com/example/androidlab/curriculum/RelationalWorkspace.kt",
        "com/example/androidlab/core/ui/AppMotion.kt", "com/example/androidlab/core/ui/theme/Theme.kt",
        "com/example/androidlab/demo/compose/FlowCombineViewModel.kt", "com/example/androidlab/data/local/LabNoteDao.kt"))
    outputDirectory.set(layout.buildDirectory.dir("generated/learningSources"))
}
androidComponents.onVariants { variant ->
    variant.sources.assets?.addGeneratedSourceDirectory(bundleLearningSources) { it.outputDirectory }
}
