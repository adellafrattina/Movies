package io.adellafrattina.testutils;

import org.testcontainers.containers.Network;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.Duration;

public class Containers {

	public static final Network network = Network.newNetwork();
	public static final int apiGatewayPort = 8081;
	public static final int authServicePort = 8082;
	public static final int catalogServicePort = 8083;

	public final static PostgreSQLContainer authPostgres = new PostgreSQLContainer("postgres:16")
			.withNetwork(network)
			.withDatabaseName("auth_db")
			.withUsername("postgres")
			.withPassword("postgres")
			.withNetworkAliases("auth-postgres");

	public final static PostgreSQLContainer catalogPostgres = new PostgreSQLContainer("postgres:16")
			.withNetwork(network)
			.withDatabaseName("catalog_db")
			.withUsername("postgres")
			.withPassword("postgres")
			.withNetworkAliases("catalog-postgres");

	public final static GenericContainer<?> authService = new GenericContainer<>("movies-backend-auth-service:latest")
			.dependsOn(authPostgres)
			.withNetwork(network)
			.withExposedPorts(authServicePort)
			.withEnv("SERVER_PORT", "" + authServicePort)
			.withEnv("SPRING_DATASOURCE_URL", "jdbc:postgresql://auth-postgres:5432/auth_db")
			.withEnv("SPRING_DATASOURCE_USERNAME", "postgres")
			.withEnv("SPRING_DATASOURCE_PASSWORD", "postgres")
			.withNetworkAliases("auth-service")
			.waitingFor(
					Wait.forHttp("/auth/health")
							.forPort(authServicePort)
							.forStatusCode(200)
							.withStartupTimeout(Duration.ofMinutes(1))
			);

	public final static GenericContainer<?> catalogService = new GenericContainer<>("movies-backend-catalog-service:latest")
			.dependsOn(catalogPostgres)
			.withNetwork(network)
			.withExposedPorts(catalogServicePort)
			.withEnv("SERVER_PORT", "" + catalogServicePort)
			.withEnv("SPRING_DATASOURCE_URL", "jdbc:postgresql://catalog-postgres:5432/catalog_db")
			.withEnv("SPRING_DATASOURCE_USERNAME", "postgres")
			.withEnv("SPRING_DATASOURCE_PASSWORD", "postgres")
			.withNetworkAliases("catalog-service")
			.waitingFor(
					Wait.forHttp("/catalog/health")
							.forPort(catalogServicePort)
							.forStatusCode(200)
							.withStartupTimeout(Duration.ofMinutes(1))
			);

	public final static GenericContainer<?> apiGateway = new GenericContainer<>("movies-backend-api-gateway:latest")
			.withNetwork(network)
			.withExposedPorts(apiGatewayPort)
			.withEnv("FRONTEND_URL", "http://localhost:8080")
			.withEnv("SERVER_PORT", "" + apiGatewayPort);
}
