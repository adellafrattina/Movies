@file:Suppress("UnstableApiUsage")

plugins {
	java
	`jvm-test-suite`

	id("org.springframework.boot") version "4.1.0"
	id("io.spring.dependency-management") version "1.1.7"
}

subprojects {
	if (name == "shared" || name == "test-utils") return@subprojects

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
		implementation("org.springframework.boot:spring-boot-starter-web")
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
					implementation(rootProject.libs.assertj)
					implementation(rootProject.libs.junit.jupiter)
					implementation(rootProject.libs.bundles.mockito)
				}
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

// Remove useless tasks from root

tasks.named<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") { enabled = false }
tasks.named<Jar>("jar") { enabled = false }

