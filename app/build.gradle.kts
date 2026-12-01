import java.util.Properties

plugins {
    id("com.android.application")
}

android {
    namespace = "com.alexandre.filosofos"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.alexandre.filosofos"
        minSdk = 26
        targetSdk = 35
        versionCode = 32
        versionName = "1.6.10"
    }

    signingConfigs {
        // Chave própria em keystore/ (fora do git). Sem ela o release sai sem assinatura.
        // Perder a chave impede atualizar o app instalado nos aparelhos: guarde uma cópia.
        val ks = rootProject.file("keystore/filosofos.jks")
        val props = rootProject.file("keystore/keystore.properties")
        if (ks.exists() && props.exists()) {
            val p = Properties().apply { props.inputStream().use { load(it) } }
            create("release") {
                storeFile = ks
                storePassword = p.getProperty("storePassword")
                keyAlias = p.getProperty("keyAlias")
                keyPassword = p.getProperty("storePassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfigs.findByName("release")?.let { signingConfig = it }
        }
        debug {
            // mesma chave do release, para que um possa ser instalado por cima do outro
            signingConfigs.findByName("release")?.let { signingConfig = it }
        }
    }

    lint {
        // o lint-gradle não está no cache do build offline
        checkReleaseBuilds = false
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    // o org.json do Android é só um stub nos testes de unidade
    testImplementation("org.json:json:20240303")
}
