plugins { alias(libs.plugins.android.library); alias(libs.plugins.kotlin.android); alias(libs.plugins.ksp) }
android { namespace = "com.mohityadav.mohitmusic.data"; compileSdk = 35; defaultConfig { minSdk = 26 } }
dependencies { implementation(project(":core")); implementation(libs.room.runtime); implementation(libs.room.ktx); ksp(libs.room.compiler) }
