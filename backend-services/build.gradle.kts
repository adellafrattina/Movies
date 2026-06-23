@file:Suppress("UnstableApiUsage")

import org.gradle.kotlin.dsl.invoke

plugins {
	java
	`jvm-test-suite`

	jacoco
	checkstyle
	pmd
	id("com.github.spotbugs") version "6.5.8"
	id("info.solidsoft.pitest") version "1.19.0"

	id("org.springframework.boot") version "4.1.0"
	id("io.spring.dependency-management") version "1.1.7"
}

repositories {
	mavenCentral()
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

data class TagConfig(
	val included: List<String>,
	val excluded: List<String>
)

fun resolveTags(defaultTags: List<String>): TagConfig {
	fun propList(name: String): List<String>? =
		if (project.hasProperty(name)) {
			project.property(name)
				.toString()
				.split(",")
				.map { it.trim() }
		} else null

	val included = propList("itags") ?: defaultTags
	val excluded = propList("etags") ?: emptyList()

	return TagConfig(included, excluded)
}

subprojects {
	if (name == "api-gateway" || name == "shared" || name == "test-utils") return@subprojects

	apply {
		plugin("java")
		plugin("jvm-test-suite")
		plugin("jacoco")
		plugin("checkstyle")
		plugin("pmd")
		plugin("com.github.spotbugs")
		plugin("info.solidsoft.pitest")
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
			withType<JvmTestSuite>().configureEach {
				dependencies {
					implementation(project(":test-utils"))
					implementation(rootProject.libs.assertj)
					implementation(rootProject.libs.junit.jupiter)
					implementation.bundle(rootProject.libs.bundles.mockito)
				}
			}
			named<JvmTestSuite>("test") {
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

	// Apply tags
	val defaultTags = listOf("quick", "slow", "exception")
	fun Test.applyTags(config: TagConfig) {
		useJUnitPlatform {
			includeTags(*config.included.toTypedArray())
			excludeTags(*config.excluded.toTypedArray())
		}
	}

	tasks.test {
		applyTags(resolveTags(defaultTags))
		finalizedBy(tasks.jacocoTestReport)
	}
	tasks.named<Test>("smokeTest") {
		applyTags(resolveTags(defaultTags))
	}
	tasks.named<Test>("integrationTest") {
		applyTags(resolveTags(defaultTags))
	}
	tasks.named<Test>("e2eTest") {
		applyTags(resolveTags(defaultTags))
	}

	// Code analysis

	jacoco {
		toolVersion = "0.8.14"
	}

	tasks.jacocoTestReport {
		dependsOn(tasks.test)
		reports {
			xml.required.set(true)
			html.required.set(true)
			csv.required.set(false)
		}
	}

	tasks.jacocoTestCoverageVerification {
		violationRules {
			rule {
				limit {
					minimum = "0.80".toBigDecimal()
				}
			}
		}
	}

	checkstyle {
		toolVersion = "10.26.1"
		configFile = rootProject.file("config/checkstyle/checkstyle.xml")
		isIgnoreFailures = true
	}

	pmd {
		toolVersion = "7.25.0"
		ruleSets = emptyList()
		rulesMinimumPriority = 3
		ruleSetFiles = rootProject.files(
			"config/pmd/ruleset.xml"
		)
	}

	spotbugs {
		toolVersion = "4.10.2"
		ignoreFailures = false
		showStackTraces = true
		showProgress = true
	}

	tasks.withType<com.github.spotbugs.snom.SpotBugsTask>().configureEach {
		excludeFilter.set(rootProject.file("config/spotbugs/exclude.xml"))
		reports {
			create("html") {
				required = true
			}
			create("xml") {
				required = true
			}
		}
	}

	pitest {
		verbosity = "QUIET"
		targetClasses = listOf("io.adellafrattina.*")
		targetTests = listOf("io.adellafrattina.*Test")
		excludedClasses = listOf("io.adellafrattina.*Application")
		junit5PluginVersion = "1.2.3"
		outputFormats = listOf("HTML", "XML")
		threads = 4
		timestampedReports = false
		exportLineCoverage = true
		mutationThreshold = 80
		mutators = setOf(
			"ALL"
		)
	}

	tasks.check {
		dependsOn(
			tasks.jacocoTestReport,
			tasks.jacocoTestCoverageVerification,
			tasks.pitest
		)
	}
}

// Api-gateway project plugins
project(":api-gateway") {
	apply {
		plugin("java")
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
tasks.withType<info.solidsoft.gradle.pitest.PitestTask>().configureEach {
	if (project == rootProject) {
		enabled = false
	}
}
