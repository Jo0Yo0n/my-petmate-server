plugins {
    java
    id("org.springframework.boot") version "3.5.16"
    id("io.spring.dependency-management") version "1.1.7"
    id("com.diffplug.spotless") version "7.2.1"
}

group = "io.github.jo0yo0n"
version = "0.0.1-SNAPSHOT"
description = "My Petmate backend API"

val mockitoAgent by configurations.creating

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

spotless {
    java {
        googleJavaFormat("1.24.0")
    }
    kotlinGradle {
        ktlint()
    }
}

dependencies {
    implementation("com.github.f4b6a3:ulid-creator:5.2.4")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-oauth2-resource-server")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-websocket")
    implementation("org.flywaydb:flyway-core")
    implementation("org.flywaydb:flyway-database-postgresql")
    runtimeOnly("org.postgresql:postgresql")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation("org.springframework.security:spring-security-test")
    testImplementation("org.testcontainers:junit-jupiter")
    testImplementation("org.testcontainers:postgresql")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    add(mockitoAgent.name, "org.mockito:mockito-core") {
        isTransitive = false
    }
}
tasks.withType<Test>().configureEach {
    environment("JWT_SECRET", "test-jwt-secret-that-is-at-least-32-bytes")
    jvmArgs("-javaagent:${mockitoAgent.asPath}")
}

tasks.named<Test>("test") {
    useJUnitPlatform {
        excludeTags("manual")
    }
}

tasks.named<org.springframework.boot.gradle.tasks.run.BootRun>("bootRun") {
    systemProperty("spring.profiles.default", "local")
}

val bcryptBenchmark by tasks.registering(Test::class) {
    description = "Measures BCrypt password verification time."
    group = "verification"
    testClassesDirs =
        sourceSets.test
            .get()
            .output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform {
        includeTags("manual")
    }
}

val openApiContractUrl =
    providers
        .gradleProperty("openApiContractUrl")
        .orElse(providers.environmentVariable("OPENAPI_CONTRACT_URL"))
        .orElse("http://localhost:8080")

tasks.register<Exec>("openApiContractTest") {
    group = "verification"
    description = "Validates the API implementation against docs/openapi.yaml with Schemathesis."
    workingDir = rootDir
    environment("UV_CACHE_DIR", rootProject.file(".gradle/uv-cache").absolutePath)
    environment("UV_PYTHON_INSTALL_DIR", rootProject.file(".gradle/uv-python").absolutePath)
    environment("UV_TOOL_DIR", rootProject.file(".gradle/uv-tools").absolutePath)
    commandLine(
        "uvx",
        "--python",
        "3.12",
        "schemathesis==4.32.1",
        "run",
        "docs/openapi.yaml",
        "--url",
        openApiContractUrl.get(),
        "--include-tag",
        "Auth",
        "--include-tag",
        "Guardians",
        "--exclude-path",
        "/api/guardians/me/photos",
    )
}
