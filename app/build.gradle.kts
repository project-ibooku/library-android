plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
    alias(libs.plugins.dagger.hilt.android)
    id(libs.plugins.jetbrains.kotlin.kapt.get().pluginId)
}

val configValue: (String) -> String by rootProject.extra
val buildConfigString: (String) -> String by rootProject.extra

// 자동 릴리스에서만 VERSION_CODE를 넘긴다. 없으면 기존 버전(1, 1.0)을 쓴다.
val releaseVersionCode = providers.environmentVariable("VERSION_CODE").orNull
    ?.let { requireNotNull(it.toIntOrNull()?.takeIf { code -> code > 0 }) { "VERSION_CODE가 올바르지 않습니다: $it" } }

// 서명 정보가 모두 있으면 release APK에 서명하고, 하나도 없으면 서명하지 않은 APK를 만든다.
val signingKeys = listOf(
    "RELEASE_KEYSTORE_FILE", "RELEASE_KEYSTORE_PASSWORD", "RELEASE_KEY_ALIAS", "RELEASE_KEY_PASSWORD"
)
val missingSigningKeys = signingKeys.filter { configValue(it).isEmpty() }
val hasReleaseSigning = missingSigningKeys.isEmpty()
require(hasReleaseSigning || missingSigningKeys.size == signingKeys.size) {
    "release 서명 설정이 일부만 있습니다. 빠진 항목: ${missingSigningKeys.joinToString()}"
}

android {
    namespace = "com.project.ibu"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.project.ibu"
        minSdk = 26
        targetSdk = 34
        versionCode = releaseVersionCode ?: 1
        versionName = releaseVersionCode?.let { "1.0.$it" } ?: "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        buildConfigField("String", "NAVER_CLIENT_API_KEY_ID", buildConfigString(configValue("NAVER_CLIENT_API_KEY_ID")))
    }

    buildFeatures {
        buildConfig = true
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = rootProject.file(configValue("RELEASE_KEYSTORE_FILE"))
                storePassword = configValue("RELEASE_KEYSTORE_PASSWORD")
                keyAlias = configValue("RELEASE_KEY_ALIAS")
                keyPassword = configValue("RELEASE_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("release")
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
