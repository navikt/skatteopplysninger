plugins {
    alias(libs.plugins.kotlin.jvm)
    application
}

repositories {
    mavenCentral()
}

val ktorVersion = "3.6.2"
val prometheusVersion = "1.18.0"


dependencies {
    testImplementation("org.jetbrains.kotlin:kotlin-test")
    testImplementation(libs.junit.jupiter.engine)

    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    implementation("io.ktor:ktor-server-core:${ktorVersion}")
    implementation("io.ktor:ktor-server-netty:${ktorVersion}")

    implementation("io.micrometer:micrometer-registry-prometheus:${prometheusVersion}")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

application {
    mainClass = "no.nav.skatteopplysninger.ApplikasjonKt"
}

tasks.named<Test>("test") {
    useJUnitPlatform()
}
