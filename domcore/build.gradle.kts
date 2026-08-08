plugins {
    java
}

group = "net.domcore"
version = "1.2"

// 本番の plugins/ に並ぶ名前を DomCore に揃える（plugin.yml の name と一致させる）
base {
    archivesName.set("DomCore")
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.8-R0.1-SNAPSHOT")
    // VaultAPI は Maven の座標が不安定なので jar を直接置いている。
    // plugin.yml では softdepend なので、実行時に Vault が無くても起動はする。
    compileOnly(files("libs/Vault.jar"))
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}
