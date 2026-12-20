plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android { namespace="com.benchremote"; compileSdk=34
 defaultConfig { applicationId="com.benchremote"; minSdk=26; targetSdk=34; versionCode=1; versionName="1.0" }
 buildTypes { release { isMinifyEnabled=false } }
 compileOptions { sourceCompatibility=JavaVersion.VERSION_17; targetCompatibility=JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget="17" } }
dependencies {
 implementation(platform("io.insert-koin:koin-bom:3.5.6"))
 implementation("org.webrtc:google-webrtc:1.0.32006")
 implementation("com.google.code.gson:gson:2.10.1")
 implementation("org.java-websocket:Java-WebSocket:1.5.6")
 implementation("androidx.core:core-ktx:1.12.0")
 implementation("androidx.appcompat:appcompat:1.6.1")
}
