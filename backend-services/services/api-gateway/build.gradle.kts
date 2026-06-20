repositories {
	mavenCentral()
}

dependencyManagement {
	imports {
		mavenBom("org.springframework.cloud:spring-cloud-dependencies:2025.1.2")
	}
}

dependencies {
	implementation("org.springframework.cloud:spring-cloud-starter-gateway-server-webflux")
}

tasks.named<org.springframework.boot.gradle.tasks.bundling.BootBuildImage>("bootBuildImage") {
	dependsOn("bootJar")
	imageName.set("movies-backend-api-gateway:latest")
}
