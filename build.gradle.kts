plugins {
    id("java")
    id("maven-publish")
}

group = "be.kdg.ipj3"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

java {
    withSourcesJar()
    withJavadocJar()
}

publishing {
    publications {
        create<MavenPublication>("library") {
            from(components["java"])
        }
    }

    repositories {
        maven {
            url = uri("https://gitlab.com/api/v4/groups/118881597/packages/maven")
            credentials(BasicAuthentication::class) {
                username = "Private-Token"
                password = System.getenv("GITLAB_TOKEN")
            }
            authentication {
                create("basic", BasicAuthentication::class)
            }
        }
    }
}