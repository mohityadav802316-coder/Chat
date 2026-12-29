plugins { alias(libs.plugins.android.library); alias(libs.plugins.kotlin.android) }
android { namespace = "com.mohityadav.mohitmusic.engine"; compileSdk = 35; defaultConfig { minSdk = 26 } }
dependencies { implementation(project(":core")); implementation(libs.media3.exoplayer); implementation(libs.media3.session); implementation(libs.kotlinx.coroutines.android) }
