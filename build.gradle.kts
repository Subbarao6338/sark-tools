plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}

val githubRunNumber = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 14
val calculatedVersionCode by extra(githubRunNumber)
val calculatedVersionName by extra("0.${githubRunNumber / 10}.${githubRunNumber % 10}")

