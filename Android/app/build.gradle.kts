import java.util.Properties

plugins{
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("org.jetbrains.kotlinx.kover") version "0.9.11"
}

val localSettings = Properties()
val localSettingsFile = rootProject.file("local.properties")
if (localSettingsFile.exists()){
    localSettingsFile.inputStream().use(localSettings::load)
}
val microsoftClientId = localSettings.getProperty("microsoft.clientId", "47cebf24-424a-46f9-bae1-9b255445301c")
val microsoftSignatureHash = localSettings.getProperty("microsoft.signatureHash", "KpluYIORoRG4pAGCO+Yk90FHhAM=")

val signing = Properties().apply{ rootProject.file("signing.properties").inputStream().use(::load) }

android{
    namespace = "cl.saba.operaciones"
    compileSdk = 36

    defaultConfig{
        applicationId = "cl.saba.operaciones"
        minSdk = 24
        targetSdk = 36
        buildConfigField("String", "SAU_URL", "\"https://sau.dogao.org/\"")
        versionCode = 1
        versionName = "0.1"
        buildConfigField("String", "MICROSOFT_CLIENT_ID", "\"$microsoftClientId\"")
        buildConfigField("String", "MICROSOFT_SIGNATURE_HASH", "\"$microsoftSignatureHash\"")
        manifestPlaceholders["microsoftSignatureHash"] = microsoftSignatureHash.ifBlank{ "unconfigured" }
    }

    signingConfigs{
        create("saba"){
            storeFile = rootProject.file(signing.getProperty("storeFile"))
            storePassword = signing.getProperty("storePassword")
            keyAlias = signing.getProperty("keyAlias")
            keyPassword = signing.getProperty("keyPassword")
        }
    }

    buildTypes{
        getByName("debug"){ signingConfig = signingConfigs.getByName("saba") }
        getByName("release"){ signingConfig = signingConfigs.getByName("saba") }
    }

    compileOptions{
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    testOptions{ unitTests.isIncludeAndroidResources = true }

    buildFeatures{
        buildConfig = true
        compose = true
    }
}

kotlin{
    compilerOptions{
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies{
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.icons)
    implementation(libs.androidx.core)
    implementation(libs.androidx.lifecycle.compose)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.kotlinx.coroutines)
    implementation(libs.microsoft.msal)
    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")
    implementation("io.coil-kt:coil-compose:2.7.0")
    testImplementation("junit:junit:4.13.2")
    testImplementation("io.mockk:mockk:1.14.6")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
    testImplementation("org.robolectric:robolectric:4.16")
}

kover{
    reports{
        filters{
            includes{ classes("cl.saba.operaciones.presentation.*ViewModel", "cl.saba.operaciones.data.*Repository", "cl.saba.operaciones.data.IncidentDraftStore", "cl.saba.operaciones.data.IncidentNotifications", "cl.saba.operaciones.data.IncidentResponse") }
        }
        verify{ rule{ minBound(80) } }
    }
}
