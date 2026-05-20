plugins {
    id("java")
    id("org.jetbrains.intellij.platform") version "2.2.1"
}

group = "com.magilyasdoma"
version = "1.0.0"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        // Базовый модуль платформы - это обеспечивает совместимость со всеми IDE [citation:6]
        intellijIdeaCommunity("2024.3.3")

        // Плагин-заглушка для совместимости с платформой
        bundledPlugin("com.intellij.java")

        // Инструменты для разработки плагинов
        pluginVerifier()
        zipSigner()
    }
}

intellijPlatform {
    pluginConfiguration {
        name = "Keyboard Layout Switcher"
        version = "1.0.0"
        description = "Switches keyboard layout for selected text between QWERTY and ЙЦУКЕН"
        vendor {
            name = "MagIlyasDOMA"
            url = "https://github.com/MagIlyasDOMA/KeyboardLayoutSwitcher"
        }
    }

    pluginVerification {
        ides {
            recommended()
        }
    }
}

tasks {
    patchPluginXml {
        sinceBuild.set("231")
        untilBuild.set("")
    }

    signPlugin {
        certificateChain.set(System.getenv("CERTIFICATE_CHAIN"))
        privateKey.set(System.getenv("PRIVATE_KEY"))
        password.set(System.getenv("PRIVATE_KEY_PASSWORD"))
    }

    publishPlugin {
        token.set(System.getenv("PUBLISH_TOKEN"))
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}