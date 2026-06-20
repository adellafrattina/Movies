plugins {
	`java-library`
}

repositories {
	mavenCentral()
}

dependencies {
	implementation(platform(rootProject.libs.testcontainers.bom))
	implementation(rootProject.libs.bundles.testcontainers)
	implementation(rootProject.libs.restassured)
	implementation("org.springframework.boot:spring-boot-starter-test")
	implementation("org.springframework:spring-tx")
	implementation("org.springframework.boot:spring-boot-testcontainers")
}
