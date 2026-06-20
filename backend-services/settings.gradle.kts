rootProject.name = "backend"

include(
	"api-gateway",
	"auth-service",
	"catalog-service",
	"review-service",
	"rating-service",
	"shared",
	"test-utils"
)

project(":api-gateway").projectDir = file("services/api-gateway")
project(":auth-service").projectDir = file("services/auth-service")
project(":catalog-service").projectDir = file("services/catalog-service")
project(":review-service").projectDir = file("services/review-service")
project(":rating-service").projectDir = file("services/rating-service")
project(":shared").projectDir = file("services/shared")
project(":test-utils").projectDir = file("services/test-utils")
