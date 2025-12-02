plugins {
    java
    id("org.springframework.boot") version "3.5.7"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "be.kdg.ipj3.tictactoe"
version = "0.0.1-SNAPSHOT"
description = "backend"

configurations.all {
    resolutionStrategy.cacheChangingModulesFor(0, "seconds")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    maven {
        url = uri("https://gitlab.com/api/v4/projects/76105594/packages/maven")

        val token = System.getenv("GITLAB_MAVEN_READ_TOKEN")
            ?: (project.findProperty("GITLAB_MAVEN_READ_TOKEN") as? String)
            ?: throw GradleException("Environment variable GITLAB_MAVEN_READ_TOKEN is not set.")

        credentials(HttpHeaderCredentials::class) {
            name = "Deploy-Token"
            value = token
        }
        authentication {
            create("header", HttpHeaderAuthentication::class)
        }
    }
    mavenCentral()
}

extra["springCloudVersion"] = "2025.0.0"

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-amqp")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-oauth2-client")
    implementation("org.springframework.boot:spring-boot-starter-oauth2-resource-server")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.cloud:spring-cloud-starter-circuitbreaker-resilience4j")
    implementation("org.springframework.cloud:spring-cloud-starter-openfeign")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")
    implementation("org.jmolecules.integrations:jmolecules-starter-ddd:0.29.0")
//    implementation("org.springframework.boot:spring-boot-starter-data-redis"
    developmentOnly("org.springframework.boot:spring-boot-devtools")
    runtimeOnly("org.postgresql:postgresql")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.amqp:spring-rabbit-test")
    testImplementation("org.springframework.security:spring-security-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.jmolecules.integrations:jmolecules-starter-test:0.29.0")
    testImplementation("org.wiremock.integrations:wiremock-spring-boot:3.10.0")
    testImplementation("org.assertj:assertj-core:3.25.3")
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation("org.testcontainers:postgresql")

    // Custom integration events library
    implementation("be.kdg.ipj3:integration-events:play-game-SNAPSHOT") {
        isChanging = true
    }
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.cloud:spring-cloud-dependencies:${property("springCloudVersion")}")
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}
