@file:Suppress("UnstableApiUsage")

plugins {
	java
	`jvm-test-suite`

	checkstyle
	pmd
	id("com.github.spotbugs") version "6.5.8"

	id("org.springframework.boot") version "4.1.0"
	id("io.spring.dependency-management") version "1.1.7"
}

repositories {
	mavenCentral()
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
	if (name == "shared" || name == "test-utils") return@subprojects

	apply {
		plugin("java")
		plugin("jvm-test-suite")
		plugin("checkstyle")
		plugin("pmd")
		plugin("com.github.spotbugs")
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
