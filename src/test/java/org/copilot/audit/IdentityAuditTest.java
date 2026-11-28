package org.copilot.audit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.copilot.identity.AppUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "copilot.demo.seed-users=true")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class IdentityAuditTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppUserRepository users;

    @Autowired
    private AuditEventRepository events;

    @Test
    void loginPersistsTheActorAndRequestId() throws Exception {
        String runId = UUID.randomUUID().toString();
        mockMvc.perform(post("/api/auth/login")
                        .header(CorrelationIdFilter.HEADER, runId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"employee1","password":"Employee@123"}
                                """))
                .andExpect(status().isOk());

        assertAuditEvent(runId, "LOGIN", "employee1", "employee1");
    }

    @Test
    void provisioningPersistsTheSupervisorAndNewAccount() throws Exception {
        String runId = UUID.randomUUID().toString();
        String username = "audit_" + runId.substring(0, 8);
        String supervisorId = users.findByUsername("supervisor1").orElseThrow().getId().toString();

        mockMvc.perform(post("/api/users")
                        .with(jwt().jwt(token -> token.claim("uid", supervisorId))
                                .authorities(new SimpleGrantedAuthority("ROLE_SUPERVISOR")))
                        .header(CorrelationIdFilter.HEADER, runId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","fullName":"Audit Employee","branchCode":"CAI-012","password":"NewEmployee@123"}
                                """.formatted(username)))
                .andExpect(status().isOk());

        assertAuditEvent(runId, "USER_PROVISIONED", "supervisor1", username);
    }

    private void assertAuditEvent(String runId, String action, String actor, String resourceId) {
        assertThat(events.findByRunIdOrderByAt(runId)).singleElement().satisfies(event -> {
            assertThat(event.getAction()).isEqualTo(action);
            assertThat(event.getActor().getUsername()).isEqualTo(actor);
            assertThat(event.getResourceType()).isEqualTo("User");
            assertThat(event.getResourceId()).isEqualTo(resourceId);
            assertThat(event.getRunId()).isEqualTo(runId);
            assertThat(event.getAt()).isNotNull();
        });
    }
}
