plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
    alias(libs.plugins.dagger.hilt.android)
    id(libs.plugins.jetbrains.kotlin.kapt.get().pluginId)
}

val configValue: (String) -> String by rootProject.extra
val buildConfigString: (String) -> String by rootProject.extra

android {
    namespace = "com.project.ibu"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.project.ibu"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        buildConfigField("String", "NAVER_CLIENT_API_KEY_ID", buildConfigString(configValue("NAVER_CLIENT_API_KEY_ID")))
        buildConfigField("String", "NAVER_CLIENT_API_KEY", buildConfigString(configValue("NAVER_CLIENT_API_KEY")))
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        // Timber 4.x에 포함된 검사기는 현재 AGP와 호환되지 않아 검사 도중 오류(LintError)를 낸다.
        disable += listOf(
            "LogNotTimber", "StringFormatInTimber", "ThrowableNotAtBeginning",
            "BinaryOperationInTimber", "TimberArgCount", "TimberArgTypes",
            "TimberTagLength", "TimberExceptionLogging"
        )
    }

    kotlinOptions {
        jvmTarget = JavaVersion.VERSION_17.toString()
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = libs.versions.composeCompiler.get()
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    hilt{
        enableAggregatingTask = false
    }
}

dependencies {
    implementation(project(":data"))
    implementation(project(":domain"))
    implementation(project(":presentation"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    implementation(libs.hilt.android)
    kapt(libs.hilt.android.compiler)

    // naver map
    implementation(libs.naver.map.sdk)
    implementation(libs.naver.map.compose)
    implementation(libs.naver.map.location)
}
