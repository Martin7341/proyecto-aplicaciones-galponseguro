import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    jacoco
}

// Datos de firma del APK (ver docs/APK_FIRMADO.md). Si no existe el archivo, el release queda sin firmar.
val keystoreProps = Properties().apply {
    val archivo = rootProject.file("keystore.properties")
    if (archivo.exists()) archivo.inputStream().use { load(it) }
}

android {
    namespace = "com.example.galponseguro"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.galponseguro"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            if (keystoreProps.isNotEmpty()) {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            enableUnitTestCoverage = true
        }
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
            if (keystoreProps.isNotEmpty()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
    testOptions {
        unitTests {
            // Evita "Method not mocked" al probar clases que tocan android.jar (Bitmap, Uri)
            isReturnDefaultValues = true
        }
    }
}

// Las pruebas unitarias se ejecutan con JUnit 5 (Guía 16)
tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}

dependencies {

    // Room (Guía 14)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation("androidx.datastore:datastore-preferences:1.2.1")
    implementation("io.coil-kt:coil-compose:2.7.0")

    // Retrofit + Gson (Guía 15)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)

    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
    implementation("androidx.navigation:navigation-compose:2.10.2")

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // Pruebas unitarias (Guía 16): JUnit 5 + Kotest + MockK + coroutines-test
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter.api)
    testRuntimeOnly(libs.junit.jupiter.engine)
    testRuntimeOnly(libs.junit.platform.launcher) // obligatorio desde Gradle 9
    testImplementation(libs.kotest.assertions.core)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)

    // Pruebas instrumentadas (Compose UI Test usa JUnit 4)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

// ---------------------------------------------------------------------------
// Cobertura (IE 3.2.1): se mide la lógica (ViewModel, Repository, validaciones, mappers).
// Se excluye UI Compose, navegación, tema, Room/Retrofit generados y clases de datos puras.
//   ./gradlew jacocoUnitTestReport              -> app/build/reports/jacoco/jacocoUnitTestReport/html/index.html
//   ./gradlew jacocoCoverageVerification80      -> falla si la cobertura es < 80 %
// ---------------------------------------------------------------------------
val exclusionesCobertura = listOf(
    "**/R.class", "**/R\$*.class", "**/BuildConfig.*", "**/*_Impl*",
    "**/ui/screen/**", "**/ui/navigation/**", "**/ui/theme/**",
    "**/MainActivity*", "**/AppViewModelFactory*", "**/AppContainer*",
    "**/data/local/AppDatabase*", "**/data/remote/RetrofitClient*", "**/data/remote/*Api.class",
    "**/*ComposableSingletons*",
    "**/data/model/*Dto.class", "**/data/model/*Request.class", "**/data/model/*Response.class",
    "**/data/model/Clima*.class",
    // Envoltorios de hardware (GPS y vibrador): dependen del dispositivo y no se pueden probar con JUnit puro
    "**/util/UbicacionKt*", "**/util/VibradorAlerta*", "**/ui/components/**",
    "**/*UiState.class", "**/*FormState.class", "**/*Errores.class"
)

val clasesCobertura = files(
    fileTree(layout.buildDirectory.dir("intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes")) {
        exclude(exclusionesCobertura)
    },
    fileTree(layout.buildDirectory.dir("tmp/kotlin-classes/debug")) {
        exclude(exclusionesCobertura)
    }
)

val datosEjecucion = fileTree(layout.buildDirectory) {
    include("outputs/unit_test_code_coverage/**/*.exec", "jacoco/*.exec")
}

tasks.register<JacocoReport>("jacocoUnitTestReport") {
    group = "verification"
    description = "Genera el reporte de cobertura de las pruebas unitarias"
    dependsOn("testDebugUnitTest")
    classDirectories.setFrom(clasesCobertura)
    sourceDirectories.setFrom(files("src/main/java"))
    executionData.setFrom(datosEjecucion)
    reports {
        html.required.set(true)
        xml.required.set(true)
    }
}

tasks.register<JacocoCoverageVerification>("jacocoCoverageVerification80") {
    group = "verification"
    description = "Verifica que la cobertura de la lógica sea de al menos 80 %"
    dependsOn("testDebugUnitTest")
    classDirectories.setFrom(clasesCobertura)
    sourceDirectories.setFrom(files("src/main/java"))
    executionData.setFrom(datosEjecucion)
    violationRules {
        rule {
            limit {
                counter = "LINE"
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}
