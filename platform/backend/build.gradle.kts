plugins {
    java
    id("org.springframework.boot") version "3.5.7"
    id("io.spring.dependency-management") version "1.1.7"
    id("org.sonarqube") version "7.2.0.6526"
}

sonar {
    properties {
        property("sonar.projectKey", "stoom_backend")
        property("sonar.organization", "stoom")
    }
}

group = "be.kdg.ipj3.platform"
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
extra["springModulithVersion"] = "1.4.4"
val springCloudGcpVersion by extra("7.4.1")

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

    implementation("org.springframework:spring-test")


    implementation("org.springframework.modulith:spring-modulith-events-api")
    implementation("org.springframework.modulith:spring-modulith-starter-core")
    implementation("org.springframework.modulith:spring-modulith-starter-jpa")
    implementation("org.springframework.modulith:spring-modulith-actuator")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")
    implementation("org.jmolecules.integrations:jmolecules-starter-ddd:0.29.0")
    implementation("org.springframework.boot:spring-boot-starter-data-redis")
    implementation("com.google.cloud:spring-cloud-gcp-starter")
    implementation("com.google.cloud:spring-cloud-gcp-starter-pubsub")
    implementation("com.google.cloud:spring-cloud-gcp-starter-storage")
    implementation("org.springframework.boot:spring-boot-starter-websocket")
    developmentOnly("org.springframework.boot:spring-boot-devtools")
    runtimeOnly("org.postgresql:postgresql")
    runtimeOnly("org.springframework.modulith:spring-modulith-actuator")
    runtimeOnly("org.springframework.modulith:spring-modulith-events-amqp")
    runtimeOnly("org.springframework.modulith:spring-modulith-observability")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.amqp:spring-rabbit-test")
    testImplementation("org.springframework.modulith:spring-modulith-starter-test")
    testImplementation("org.springframework.security:spring-security-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    implementation("org.jmolecules.integrations:jmolecules-starter-ddd:0.29.0")
    testImplementation("org.jmolecules.integrations:jmolecules-starter-test:0.29.0")
    testImplementation("org.wiremock.integrations:wiremock-spring-boot:3.10.0")
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation("org.testcontainers:postgresql")
    testImplementation("com.redis:testcontainers-redis")
    testImplementation("org.testcontainers:rabbitmq")



    implementation("org.keycloak:keycloak-admin-client:26.0.7")

    implementation("com.sendgrid:sendgrid-java:4.4.1")

    implementation ("com.stripe:stripe-java:30.0.0")

    // Custom integration events library
    implementation("be.kdg.ipj3:integration-events:1.0-SNAPSHOT") {
        isChanging = true
    }

    implementation("net.javacrumbs.shedlock:shedlock-spring:6.3.0")
    implementation("net.javacrumbs.shedlock:shedlock-provider-jdbc-template:6.3.0")
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.modulith:spring-modulith-bom:${property("springModulithVersion")}")
        mavenBom("org.springframework.cloud:spring-cloud-dependencies:${property("springCloudVersion")}")
        mavenBom("com.google.cloud:spring-cloud-gcp-dependencies:$springCloudGcpVersion")
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}
