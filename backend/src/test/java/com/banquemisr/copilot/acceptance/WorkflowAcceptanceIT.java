package com.banquemisr.copilot.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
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
 * Drives the acceptance scenario against a real HTTP server and a pgvector PostgreSQL container:
 * employee creates and submits, employee is blocked from approving, supervisor edits and approves,
 * execution happens once, and rejected or duplicate paths are guarded.
 */
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("it")
@Import(TestEmbeddingConfiguration.class)
class WorkflowAcceptanceIT {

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
    void employeeCannotApproveEvenWithADirectApiCall() {
        String employee = login("employee1", "Employee@123");
        JsonNode request = createAndSubmit(employee, "Lost debit card");

        HttpResponse<String> approve = post("/api/approvals/" + request.path("id").asString() + "/approve",
                employee, Map.of("comment", "Let me approve this", "version", 1));

        assertThat(approve.statusCode()).isEqualTo(403);
        assertThat(approve.headers().firstValue("Content-Type").orElse("")).contains("application/problem+json");
    }

    @Test
    void missingTokenIsRejected() {
        HttpResponse<String> response = get("/api/requests", null);
        assertThat(response.statusCode()).isEqualTo(401);
    }

    @Test
    void employeeCannotReadAnotherEmployeesRequest() {
        String owner = login("employee1", "Employee@123");
        String other = login("employee2", "Employee@123");
        JsonNode request = createAndSubmit(owner, "Card replacement for CUS-104233");

        HttpResponse<String> response = get("/api/requests/" + request.path("id").asString(), other);

        assertThat(response.statusCode()).isEqualTo(404);
    }

    @Test
    void supervisorEditAndApproveExecutesExactlyOnce() {
        String employee = login("employee1", "Employee@123");
        String supervisor = login("supervisor1", "Supervisor@123");
        JsonNode submitted = createAndSubmit(employee, "Lost debit card");
        String id = submitted.path("id").asString();
        int version = submitted.path("version").asInt();

        assertThat(queueContains(supervisor, id)).isTrue();

        Map<String, Object> payload = cardPayload();
        payload.put("notes", "Verified by phone with the customer.");

        HttpResponse<String> approved = post("/api/approvals/" + id + "/edit-approve", supervisor, Map.of(
                "title", "Replace a lost debit card",
                "description", "Customer CUS-104233 lost their debit card and the branch verified the request.",
                "payload", payload,
                "reason", "Added the verification note before approving.",
                "version", version));

        assertThat(approved.statusCode()).isEqualTo(200);
        JsonNode approvedBody = json.readTree(approved.body());
        assertThat(approvedBody.path("status").asString()).isEqualTo("EXECUTED");
        assertThat(approvedBody.path("decision").path("decision").asString()).isEqualTo("EDITED_APPROVED");
        String executionReference = approvedBody.path("execution").path("id").asString();
        assertThat(executionReference).isNotBlank();

        HttpResponse<String> retried = post("/api/approvals/" + id + "/execute", supervisor, null);

        assertThat(retried.statusCode()).isEqualTo(200);
        JsonNode retriedBody = json.readTree(retried.body());
        assertThat(retriedBody.path("alreadyExecuted").asBoolean()).isTrue();
        assertThat(retriedBody.path("execution").path("id").asString()).isEqualTo(executionReference);
    }

    @Test
    void rejectedRequestCannotBeApproved() {
        String employee = login("employee1", "Employee@123");
        String supervisor = login("supervisor1", "Supervisor@123");
        JsonNode submitted = createAndSubmit(employee, "Card limit inquiry");
        String id = submitted.path("id").asString();
        int version = submitted.path("version").asInt();

        HttpResponse<String> rejected = post("/api/approvals/" + id + "/reject", supervisor, Map.of(
                "reason", "The customer reference does not match the branch record.",
                "version", version));

        assertThat(rejected.statusCode()).isEqualTo(200);
        assertThat(json.readTree(rejected.body()).path("status").asString()).isEqualTo("REJECTED");

        HttpResponse<String> approve = post("/api/approvals/" + id + "/approve", supervisor,
                Map.of("comment", "Approving after all", "version", version + 1));

        assertThat(approve.statusCode()).isEqualTo(409);
    }

    @Test
    void submittingTwiceConflicts() {
        String employee = login("employee1", "Employee@123");
        JsonNode created = createRequest(employee, "Duplicate submission");
        String id = created.path("id").asString();
        int version = created.path("version").asInt();

        assertThat(post("/api/requests/" + id + "/submit", employee, Map.of("version", version)).statusCode())
                .isEqualTo(200);
        assertThat(post("/api/requests/" + id + "/submit", employee, Map.of("version", version + 1)).statusCode())
                .isEqualTo(409);
    }

    @Test
    void supervisorCannotApproveTheirOwnRequest() {
        String supervisor = login("supervisor1", "Supervisor@123");
        JsonNode submitted = createAndSubmit(supervisor, "Supervisor's own card request");

        HttpResponse<String> approve = post("/api/approvals/" + submitted.path("id").asString() + "/approve",
                supervisor, Map.of("comment", "Self approval", "version", submitted.path("version").asInt()));

        assertThat(approve.statusCode()).isEqualTo(403);
    }

    private JsonNode createAndSubmit(String token, String title) {
        JsonNode created = createRequest(token, title);
        HttpResponse<String> submitted = post("/api/requests/" + created.path("id").asString() + "/submit",
                token, Map.of("version", created.path("version").asInt()));
        assertThat(submitted.statusCode()).isEqualTo(200);
        return json.readTree(submitted.body());
    }

    private JsonNode createRequest(String token, String title) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("category", "CARD_SERVICE");
        body.put("title", title);
        body.put("description", "Customer CUS-104233 lost their debit card ending 4821.");
        body.put("payload", cardPayload());

        HttpResponse<String> response = post("/api/requests", token, body);
        assertThat(response.statusCode()).isEqualTo(200);
        return json.readTree(response.body());
    }

    private boolean queueContains(String supervisorToken, String id) {
        HttpResponse<String> queue = get("/api/approvals/queue", supervisorToken);
        assertThat(queue.statusCode()).isEqualTo(200);
        for (JsonNode item : json.readTree(queue.body())) {
            if (id.equals(item.path("id").asString())) {
                return true;
            }
        }
        return false;
    }

    private static Map<String, Object> cardPayload() {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("category", "CARD_SERVICE");
        payload.put("customerReference", "CUS-104233");
        payload.put("cardLast4", "4821");
        payload.put("issueType", "LOST");
        payload.put("deliveryBranch", "CAI-012");
        payload.put("notes", "Customer visited the branch.");
        return payload;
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
                .POST(body == null
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body)));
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
