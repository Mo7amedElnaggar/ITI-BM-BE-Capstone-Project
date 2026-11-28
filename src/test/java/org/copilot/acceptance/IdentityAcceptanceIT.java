package org.copilot.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Covers the identity rules against a real HTTP server and database: login, token validation,
 * supervisor-only provisioning, the role forced on created users, and duplicate usernames.
 */
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("it")
@Import(TestEmbeddingConfiguration.class)
class IdentityAcceptanceIT {

    @Container
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("pgvector/pgvector:pg16");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @LocalServerPort
    private int port;

    @Autowired
    private JsonMapper json;

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    @Test
    void loginReturnsATokenAndTheEmployeeRole() {
        HttpResponse<String> response = post("/api/auth/login", null,
                Map.of("username", "employee1", "password", "Employee@123"));

        assertThat(response.statusCode()).isEqualTo(200);
        JsonNode body = json.readTree(response.body());
        assertThat(body.path("accessToken").asString()).isNotBlank();
        assertThat(body.path("tokenType").asString()).isEqualTo("Bearer");
        assertThat(body.path("user").path("role").asString()).isEqualTo("EMPLOYEE");
    }

    @Test
    void wrongPasswordIsRejectedWithoutRevealingTheReason() {
        HttpResponse<String> wrongPassword = post("/api/auth/login", null,
                Map.of("username", "employee1", "password", "NotThePassword1"));
        HttpResponse<String> unknownUser = post("/api/auth/login", null,
                Map.of("username", "nobody", "password", "NotThePassword1"));

        assertThat(wrongPassword.statusCode()).isEqualTo(401);
        assertThat(unknownUser.statusCode()).isEqualTo(401);
        assertThat(json.readTree(wrongPassword.body()).path("detail").asString())
                .isEqualTo("Invalid username or password.");
        assertThat(json.readTree(unknownUser.body()).path("detail").asString())
                .isEqualTo("Invalid username or password.");
    }

    @Test
    void currentUserRequiresAValidToken() {
        String token = login("employee1", "Employee@123");

        HttpResponse<String> anonymous = get("/api/auth/me", null);
        HttpResponse<String> authenticated = get("/api/auth/me", token);

        assertThat(anonymous.statusCode()).isEqualTo(401);
        assertThat(authenticated.statusCode()).isEqualTo(200);
        assertThat(json.readTree(authenticated.body()).path("username").asString()).isEqualTo("employee1");
    }

    @Test
    void onlySupervisorsCanProvisionUsers() {
        String employee = login("employee1", "Employee@123");
        String supervisor = login("supervisor1", "Supervisor@123");

        assertThat(get("/api/users", employee).statusCode()).isEqualTo(403);
        assertThat(post("/api/users", employee, newUser("it.employee")).statusCode()).isEqualTo(403);
        assertThat(get("/api/users", supervisor).statusCode()).isEqualTo(200);
    }

    @Test
    void createdUsersAlwaysGetTheEmployeeRole() {
        String supervisor = login("supervisor1", "Supervisor@123");
        Map<String, Object> request = Map.of(
                "username", "it.provisioned",
                "fullName", "Provisioned Employee",
                "branchCode", "CAI-012",
                "password", "Provisioned1Pass",
                "role", "SUPERVISOR");

        HttpResponse<String> created = post("/api/users", supervisor, request);

        assertThat(created.statusCode()).isEqualTo(200);
        assertThat(json.readTree(created.body()).path("role").asString()).isEqualTo("EMPLOYEE");
        assertThat(post("/api/users", supervisor, request).statusCode()).isEqualTo(409);
    }

    @Test
    void provisioningValidatesItsInput() {
        String supervisor = login("supervisor1", "Supervisor@123");

        HttpResponse<String> weakPassword = post("/api/users", supervisor, Map.of(
                "username", "it.weak",
                "fullName", "Weak Password",
                "branchCode", "CAI-012",
                "password", "short"));

        assertThat(weakPassword.statusCode()).isEqualTo(400);
        assertThat(json.readTree(weakPassword.body()).path("errors").isArray()).isTrue();
    }

    private Map<String, Object> newUser(String username) {
        return Map.of(
                "username", username,
                "fullName", "Provisioned Employee",
                "branchCode", "CAI-012",
                "password", "Provisioned1Pass");
    }

    private String login(String username, String password) {
        HttpResponse<String> response = post("/api/auth/login", null, Map.of("username", username, "password", password));
        assertThat(response.statusCode()).isEqualTo(200);
        return json.readTree(response.body()).path("accessToken").asString();
    }

    private HttpResponse<String> get(String path, String token) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(uri(path)).GET();
        authorize(builder, token);
        return send(builder.build());
    }

    private HttpResponse<String> post(String path, String token, Object body) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(uri(path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body)));
        authorize(builder, token);
        return send(builder.build());
    }

    private static void authorize(HttpRequest.Builder builder, String token) {
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
    }

    private URI uri(String path) {
        return URI.create("http://localhost:" + port + path);
    }

    private HttpResponse<String> send(HttpRequest request) {
        try {
            return http.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception ex) {
            throw new IllegalStateException("HTTP call failed: " + request.uri(), ex);
        }
    }
}
