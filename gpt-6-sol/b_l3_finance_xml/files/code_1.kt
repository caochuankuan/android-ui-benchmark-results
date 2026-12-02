// app/build.gradle.kts 中需要的配置
android {
    namespace = "com.example.wealthdashboard"

    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation("androidx.constraintlayout:constraintlayout:2.2.1")
}
