@file:Suppress("UnstableApiUsage")

import org.gradle.kotlin.dsl.invoke

plugins {
	java
	`jvm-test-suite`

	id("org.springframework.boot") version "4.1.0"
	id("io.spring.dependency-management") version "1.1.7"
}

tasks.register("buildAllImages") {
	group = "docker"
	description = "Build all Docker images for microservices."

	dependsOn(
		":api-gateway:bootBuildImage",
		":auth-service:bootBuildImage",
		":catalog-service:bootBuildImage",
		":rating-service:bootBuildImage"
	)
}

subprojects {
	if (name == "api-gateway" || name == "shared" || name == "test-utils") return@subprojects

	apply {
		plugin("java")
		plugin("jvm-test-suite")
		plugin("org.springframework.boot")
		plugin("io.spring.dependency-management")
	}

	group = "io.adellafrattina"
	version = "1.0.0"

	repositories {
		mavenCentral()
	}

	dependencies {
		implementation(project(":shared"))
		implementation("org.springframework.boot:spring-boot-starter-web")
		implementation("org.springframework.security:spring-security-crypto")
		implementation("org.springframework.boot:spring-boot-starter-validation")
		implementation("org.springframework.boot:spring-boot-starter-data-jpa")
		runtimeOnly("org.postgresql:postgresql")
	}

	// Testing

	tasks.withType<Test>().configureEach {
		testLogging {
			events("passed", "failed", "skipped")
			exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
		}
		systemProperty("file.encoding", "UTF-8")
	}

	fun JvmTestSuite.commonConfig() {
		dependencies {
			implementation(project())
			implementation(platform(rootProject.libs.testcontainers.bom))
			implementation.bundle(rootProject.libs.bundles.testcontainers)
			implementation(rootProject.libs.restassured)
			implementation("org.springframework.boot:spring-boot-starter-test")
			implementation("org.springframework:spring-tx")
			implementation("org.springframework.boot:spring-boot-testcontainers")
		}
	}

	testing {
		suites {
			configureEach {
				dependencies {
					implementation(project(":test-utils"))
					implementation(rootProject.libs.assertj)
					implementation(rootProject.libs.junit.jupiter)
					implementation(rootProject.libs.bundles.mockito)
				}
			}
			val test = named<JvmTestSuite>("test") {
				useJUnitJupiter()
			}
			register<JvmTestSuite>("smokeTest") {
				commonConfig()
				dependencies {
					implementation(rootProject.libs.playwright)
				}
			}
			register<JvmTestSuite>("integrationTest") {
				commonConfig()
			}
			register<JvmTestSuite>("e2eTest") {
				commonConfig()
				dependencies { implementation(rootProject.libs.playwright) }
			}
			register<JvmTestSuite>("acceptanceTest") {
				commonConfig()
				dependencies { implementation.bundle(rootProject.libs.bundles.cucumber) }
			}
		}
	}
}

// Api-gateway project plugins
project(":api-gateway") {
	apply {
		plugin("java")
		plugin("jvm-test-suite")
		plugin("org.springframework.boot")
		plugin("io.spring.dependency-management")
	}
}

// Shared project plugins
project(":shared") {
	apply {
		plugin("jvm-test-suite")
		plugin("org.springframework.boot")
		plugin("io.spring.dependency-management")
	}
}

// Test-utils project plugins
project(":test-utils") {
	apply {
		plugin("jvm-test-suite")
		plugin("org.springframework.boot")
		plugin("io.spring.dependency-management")
	}
}

// Remove useless tasks from root

tasks.named<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") { enabled = false }
tasks.named<Jar>("jar") { enabled = false }
tasks.named<org.springframework.boot.gradle.tasks.bundling.BootBuildImage>("bootBuildImage") { enabled = false }
