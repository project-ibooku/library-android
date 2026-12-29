plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.jetbrains.kotlin.android)
    alias(libs.plugins.dagger.hilt.android)
    // tikxml 라이브러리에서 ksp 지원 안함
    // 현재 gradle 버전 기준으로 alias를 사용하여 kapt를 가져오면 버전을 인식하지 못하는 문제가 있음.
    // 그래서 alias가 아닌 id 형태로 가져옴
    id(libs.plugins.jetbrains.kotlin.kapt.get().pluginId)
}

val configValue: (String) -> String by rootProject.extra
val buildConfigString: (String) -> String by rootProject.extra

// 서버 주소가 없어도 빌드는 되도록, 실제로 존재할 수 없는 주소(.invalid)를 대신 넣는다.
val baseUrl = configValue("IBOOKU_BASE_URL").ifEmpty {
    logger.warn("IBOOKU_BASE_URL이 없어 서버에 연결할 수 없는 앱이 만들어집니다. .env.example을 참고하세요.")
    "https://ibooku-base-url-not-set.invalid/"
}.let { if (it.endsWith("/")) it else "$it/" }
require(baseUrl.startsWith("https://") || baseUrl.startsWith("http://")) {
    "IBOOKU_BASE_URL은 https:// 로 시작하는 주소여야 합니다."
}

android {
    namespace = "com.project.ibooku.data"
    compileSdk = 36

    defaultConfig {
        minSdk = 26

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")

        buildConfigField("String", "IBOOKU_BASE_URL", buildConfigString(baseUrl))
        buildConfigField("String", "NARU_API_KEY", buildConfigString(configValue("NARU_API_KEY")))
        buildConfigField("String", "CENTRAL_API_KEY", buildConfigString(configValue("CENTRAL_API_KEY")))
        buildConfigField("String", "TMAP_CLIENT_API_KEY", buildConfigString(configValue("TMAP_CLIENT_API_KEY")))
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

    kapt {
        correctErrorTypes = true
    }

    hilt{
        enableAggregatingTask = false
    }
}

dependencies {
    implementation(project(":core"))
    implementation(project(":domain"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // retrofit2
    implementation(libs.retrofit2)
    implementation(libs.retrofit2.converter.gson)
    implementation(libs.okhttp3.logging.interceptor)

    // hilt
    implementation(libs.hilt.android)
    kapt(libs.hilt.android.compiler)

    // timber
    implementation(libs.timber)

    // sandwich
    implementation(libs.sandwich)
    implementation(libs.sandwich.retrofit)
}
