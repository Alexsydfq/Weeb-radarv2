plugins {
    id("com.android.application")
    // The Flutter Gradle Plugin must be applied after the Android and Kotlin Gradle plugins.
    id("dev.flutter.flutter-gradle-plugin")
}

android {
    namespace = "pl.awex.weeb_radar"
    compileSdk = flutter.compileSdkVersion
    ndkVersion = flutter.ndkVersion

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        // Wymagane przez flutter_local_notifications (powiadomienia o nowych eventach).
        isCoreLibraryDesugaringEnabled = true
    }

    defaultConfig {
        // TODO: Specify your own unique Application ID (https://developer.android.com/studio/build/application-id.html).
        applicationId = "pl.awex.weeb_radar"
        // You can update the following values to match your application needs.
        // For more information, see: https://flutter.dev/to/review-gradle-config.
        minSdk = flutter.minSdkVersion
        targetSdk = flutter.targetSdkVersion
        // Uses the version code from pubspec.yaml. When using split APKs, 1000 * ABI_VERSION
        // is added automatically by Flutter. (https://developer.android.com/studio/build/configure-apk-splits#configure-APK-versions)
        // You can force using the value of versionCode by specifying the `-P force-version-code-ignoring-abi=true`
        // flag during build.
        versionCode = flutter.versionCode
        versionName = flutter.versionName
    }

    // Dwa wydania z jednego kodu: „full” (Weeb Radar Awexa) i „friends”
    // (neutralne, tylko do czytania; buduj z --dart-define=EDITION=friends).
    // Inne applicationId, więc oba można mieć naraz na jednym telefonie.
    flavorDimensions += "edition"
    productFlavors {
        create("full") {
            dimension = "edition"
            manifestPlaceholders["appName"] = "Weeb Radar"
        }
        create("friends") {
            dimension = "edition"
            applicationIdSuffix = ".friends"
            manifestPlaceholders["appName"] = "Radar koncertów"
        }
    }

    // Stały klucz wydania z sekretów repo (CI zapisuje go do android/app/release.jks).
    // Bez niego APK dostawał przy każdym buildzie inny klucz debug i Android nie
    // pozwalał zaktualizować apki bez odinstalowania. Lokalnie bez pliku: klucz debug.
    val releaseKey = file("release.jks")
    signingConfigs {
        if (releaseKey.exists()) {
            create("release") {
                storeFile = releaseKey
                // trim(): wklejony sekret często ma na końcu spację albo nową linię
                val pw = System.getenv("WR_KEY_PASSWORD")?.trim()
                storePassword = pw
                keyAlias = "weebradar"
                keyPassword = pw
            }
        }
    }

    buildTypes {
        release {
            signingConfig = if (releaseKey.exists()) signingConfigs.getByName("release") else signingConfigs.getByName("debug")
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

flutter {
    source = "../.."
}

dependencies {
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.4")
}
