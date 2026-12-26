// The step tracking engine's Android half: StepTrackingService (foreground service of type
// health), the sensor source, the boot/shutdown/screen receivers and the ongoing notification
// (PLANNING.md §4). The accounting itself is pure Kotlin, in core:domain.
plugins {
    alias(libs.plugins.passo.android.library)
    alias(libs.plugins.passo.android.hilt)
}

android {
    namespace = "com.callbackdev.passo.core.tracking"
}

dependencies {
    implementation(project(":core:data"))
    // The formatter and the unit strings the notification shares with the screens.
    implementation(project(":core:designsystem"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.service)
    // The automatic copy's daily job (docs/adr/0017-automatic-copy.md): the library Glance brings.
    implementation(libs.androidx.work.runtime)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.junit)
    // GoalNotifierTest runs on a real in-memory database and settings file, as the data tests do.
    testImplementation(libs.androidx.room.runtime)
    testImplementation(libs.androidx.datastore.preferences)
}
