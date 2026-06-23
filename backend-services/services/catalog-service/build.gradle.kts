tasks.named<org.springframework.boot.gradle.tasks.bundling.BootBuildImage>("bootBuildImage") {
	dependsOn("bootJar")
	imageName.set("movies-backend-catalog-service:latest")
}
