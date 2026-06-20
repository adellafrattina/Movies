rootProject.name = "frontend"

include(
	"web-application-service"
)

project(":web-application-service").projectDir = file("services/web-application-service")
