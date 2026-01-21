# Integration Events

This library provides a set of integration events that are to be used to facilitate communication between different parts of the Stoom application. Integration events are typically used in event-driven architectures to enable decoupled components to interact with each other, like in our project with RabbitMQ.

## Implement library

### Add extra repository

Since we're using gitlab as a private maven repository, you need to add the following repository to your `build.gradle.kts` file:

```kotlin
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
```

### Configure gitlab token

Create a gradle.properties file in your project's root directory (if it doesn't already exist) and add the following line, replacing `YOUR TOKEN` with your actual GitLab Maven read token:

```properties
GITLAB_MAVEN_READ_TOKEN=YOUR TOKEN
```

If you do not have access to the token, please contact Tim.

### Add dependency

Finally, add the dependency to your `build.gradle.kts` file:

```kotlin
dependencies {
    implementation("be.kdg.ipj3:integration-events:1.0-SNAPSHOT")
}
```

## Usage

Most likely you will be both working in this package and in your own service. Version `1.0-SNAPSHOT` is the main version of this library and only contains the events present in the main branch.

For working in both repositories simultaneously, you can change the version.

Every time you push to a branch in this repository, a new version is published with the following format: `branch-name-SNAPSHOT`. For example, if you are working in a branch called `feature-xyz`, you can use the following dependency:

```kotlin
dependencies {
    implementation("be.kdg.ipj3:integration-events:feature-xyz-SNAPSHOT")
}
```

Make sure to change it back to `1.0-SNAPSHOT` before merging your changes to the main branch and creating a merge request.