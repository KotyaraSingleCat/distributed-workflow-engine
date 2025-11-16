plugins {
    id("org.springframework.boot") version "3.5.+"
    id("io.spring.dependency-management") version "1.1.6"
    kotlin("jvm") version "2.0.+"
    kotlin("plugin.spring") version "2.0.+"
}

group = "com.yourorg.wf"
version = "0.1.0"

java {
    toolchain { languageVersion.set(JavaLanguageVersion.of(25)) }
}

repositories { mavenCentral() }

dependencies {
    // ==== Core API ====
    implementation("org.springframework.boot:spring-boot-starter-web")        // MVC + Jackson
    implementation("org.springframework.boot:spring-boot-starter-validation") // Bean Validation
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")      // Jackson + Kotlin
    implementation("org.jetbrains.kotlin:kotlin-reflect")                     // Нужен Spring’у в Kotlin

    // ==== Observability (по-хорошему иметь с Day-1) ====
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    runtimeOnly("io.micrometer:micrometer-registry-prometheus")
    implementation("io.micrometer:micrometer-tracing-bridge-otel")
    runtimeOnly("io.opentelemetry:opentelemetry-exporter-otlp")

    // JPA + драйвер БД
    implementation("org.springframework.boot:spring-boot-starter-data-jdbc")
    runtimeOnly("org.postgresql:postgresql")

    // ==== Документация (OpenAPI/Swagger UI) ====
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.+")

    // ==== Dev ====
    developmentOnly("org.springframework.boot:spring-boot-devtools")

    // ==== Тесты ====
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("io.mockk:mockk:1.13.+")           // мокинг для Kotlin
    testImplementation("org.jetbrains.kotlin:kotlin-test") // привычные asserts
    // testImplementation("io.kotest:kotest-runner-junit5:5.+") // если любишь Kotest
}

tasks.test { useJUnitPlatform() }

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict")
    }
}
