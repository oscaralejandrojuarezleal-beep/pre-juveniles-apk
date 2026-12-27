import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

// Firma: en GitHub llega por secretos; en la PC, opcional, desde keystore.properties (no se sube nunca).
val firmaLocal = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
val firmaArchivo: String? = System.getenv("PRE_KEYSTORE_PATH") ?: firmaLocal.getProperty("archivo")
val firmaClave: String? = System.getenv("PRE_KEYSTORE_PASSWORD") ?: firmaLocal.getProperty("clave")

// Número de versión: lo pone GitHub en cada compilación (1, 2, 3...). En la PC queda en 1.
val numeroCompilacion = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 0

android {
    namespace = "com.example.apkpre"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        // Identidad de la app en Android. NO cambiarla después de repartir la APK,
        // porque Android la tomaría como otra app distinta.
        applicationId = "ar.casadeluz.prejuveniles"
        minSdk = 24
        targetSdk = 37
        // Los cambios de pantallas/código de Apps Script llegan solos, sin reinstalar.
        // Los cambios de esta parte Android los compila GitHub y la app ofrece instalarlos.
        versionCode = numeroCompilacion + 1
        versionName = "1.$numeroCompilacion"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("pre") {
            if (firmaArchivo != null && firmaClave != null) {
                storeFile = file(firmaArchivo)
                storePassword = firmaClave
                keyAlias = "pre"
                keyPassword = firmaClave
            }
        }
    }

    buildTypes {
        release {
            if (firmaArchivo != null && firmaClave != null) {
                signingConfig = signingConfigs.getByName("pre")
            }
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.webkit)
    implementation(libs.androidx.work.runtime.ktx)
    // Firebase trae una versión vieja de fragment, incompatible con los permisos de la actividad.
    implementation(libs.androidx.fragment)
    implementation(libs.firebase.messaging)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
