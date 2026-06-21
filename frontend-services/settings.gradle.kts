rootProject.name = "frontend"

include(
	"web-application-service",
	"test-utils"
)

project(":web-application-service").projectDir = file("services/web-application-service")
project(":test-utils").projectDir = file("services/test-utils")
