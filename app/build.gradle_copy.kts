plugins {
	alias(libs.plugins.android.application)
	alias(libs.plugins.kotlin.android)
	alias(libs.plugins.kotlin.compose)
	kotlin("plugin.serialization") version "2.0.20"
	id("com.google.dagger.hilt.android")
	
}

android {
	namespace = "com.example.madeinburundi"
	compileSdk = 35
	
	defaultConfig {
		applicationId = "com.example.madeinburundi"
		minSdk = 21
		targetSdk = 35
		versionCode = 1
		versionName = "1.0"
		
		testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
	}
	
	buildTypes {
		release {
			isMinifyEnabled = false
			proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
		}
	}
	compileOptions {
		sourceCompatibility = JavaVersion.VERSION_11
		targetCompatibility = JavaVersion.VERSION_11
	}
	kotlinOptions {
		jvmTarget = "11"
	}
	buildFeatures {
		compose = true
	}
}

dependencies {
	implementation(libs.androidx.core.ktx)
	implementation(libs.androidx.lifecycle.runtime.ktx)
	implementation(libs.androidx.activity.compose)
	implementation(platform(libs.androidx.compose.bom))
	implementation(libs.androidx.ui)
	implementation(libs.androidx.ui.graphics)
	implementation(libs.androidx.ui.tooling.preview)
	implementation(libs.androidx.material3)
	//viewModel
//	implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.6.1")
//	implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.1")
//	implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.1")
	//DataStore
	implementation("androidx.datastore:datastore-preferences:1.0.0")
	//coroutines
	implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
	//kotlinx serialization & ktor
	implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.5.1")
	implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
	implementation("io.ktor:ktor-client-core:2.3.5")
	implementation("io.ktor:ktor-client-cio:2.3.5")
	implementation("io.ktor:ktor-client-content-negotiation:2.3.5")
	implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.5")
	implementation("io.ktor:ktor-client-auth:2.3.5")
	//navigation
	implementation("androidx.navigation:navigation-compose:2.6.0")
	//-------HILT for DI-----
	implementation("com.google.dagger:hilt-android:2.48")
	implementation("com.google.dagger:hilt-compiler:2.48")
	implementation("androidx.hilt:hilt-navigation-compose:1.2.0")
	//room db with KSP
//	implementation("androidx.room:room-runtime:2.6.1")
//	implementation("androidx.room:room-ktx:2.6.1")
//	ksp("androidx.room:room-compiler:2.6.1")
	
	testImplementation(libs.junit)
	testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
	
	androidTestImplementation(libs.androidx.junit)
	androidTestImplementation(libs.androidx.espresso.core)
	androidTestImplementation(platform(libs.androidx.compose.bom))
	androidTestImplementation(libs.androidx.ui.test.junit4)
	debugImplementation(libs.androidx.ui.tooling)
	debugImplementation(libs.androidx.ui.test.manifest)
}