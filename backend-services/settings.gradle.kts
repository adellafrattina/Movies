rootProject.name = "backend"

include(
	"api-gateway",
	"auth-service",
	"catalog-service",
	"shared",
	"test-utils"
)

project(":api-gateway").projectDir = file("services/api-gateway")
project(":auth-service").projectDir = file("services/auth-service")
project(":catalog-service").projectDir = file("services/catalog-service")
project(":shared").projectDir = file("services/shared")
project(":test-utils").projectDir = file("services/test-utils")
