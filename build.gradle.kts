import java.util.Properties

// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.jetbrains.kotlin.android) apply false
    alias(libs.plugins.android.library) apply false
}

/**
 * 커밋되지 않는 설정값을 읽는다. 우선순위: 환경변수 > local.properties > .env
 * 파일이나 값이 없으면 빈 문자열을 돌려주므로 키가 없어도 빌드할 수 있다.
 * 기존 local.properties처럼 값이 큰따옴표로 감싸여 있으면 따옴표를 벗긴다.
 */
val configFiles = listOf("local.properties", ".env").map { name ->
    Properties().apply {
        providers.fileContents(layout.projectDirectory.file(name)).asText.orNull
            ?.let { load(it.reader()) }
    }
}

val configValue: (String) -> String = { key ->
    val candidates = sequenceOf(providers.environmentVariable(key).orNull) +
        configFiles.asSequence().map { it.getProperty(key) }
    candidates
        .map { it.orEmpty().trim().removeSurrounding("\"").trim() }
        .firstOrNull { it.isNotEmpty() }
        .orEmpty()
}

/** BuildConfig에 넣을 수 있는 Java 문자열 리터럴로 바꾼다. */
val buildConfigString: (String) -> String = { value ->
    "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
}

extra["configValue"] = configValue
extra["buildConfigString"] = buildConfigString
