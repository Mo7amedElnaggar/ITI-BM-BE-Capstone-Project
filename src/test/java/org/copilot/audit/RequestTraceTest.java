package org.copilot.audit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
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
class RequestTraceTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppUserRepository users;

    @Autowired
    private AuditEventRepository events;

    @Test
    void creationAndSubmissionLinkRequestHistoryToAuditEvents() throws Exception {
        String employeeId = users.findByUsername("employee1").orElseThrow().getId().toString();
        var employee = jwt().jwt(token -> token.claim("uid", employeeId))
                .authorities(new SimpleGrantedAuthority("ROLE_EMPLOYEE"));
        String createRunId = UUID.randomUUID().toString();
        String submitRunId = UUID.randomUUID().toString();

        String response = mockMvc.perform(post("/api/requests").with(employee)
                        .header(CorrelationIdFilter.HEADER, createRunId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"category":"CARD_SERVICE","title":"Replace damaged card",
                                 "description":"The customer reported a damaged card.",
                                 "payload":{"category":"CARD_SERVICE","customerReference":"CUS-104233",
                                            "cardLast4":"4821","issueType":"REPLACEMENT","deliveryBranch":"CAI-012"}}
                                """))
                .andExpect(status().isOk())
                .andExpect(header().string(CorrelationIdFilter.HEADER, createRunId))
                .andReturn().getResponse().getContentAsString();

        String requestId = JsonPath.read(response, "$.id");
        String reference = JsonPath.read(response, "$.reference");
        int version = JsonPath.read(response, "$.version");

        mockMvc.perform(post("/api/requests/{id}/submit", requestId).with(employee)
                        .header(CorrelationIdFilter.HEADER, submitRunId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"version\":" + version + "}"))
                .andExpect(status().isOk())
                .andExpect(header().string(CorrelationIdFilter.HEADER, submitRunId))
                .andExpect(jsonPath("$.status").value("PENDING_APPROVAL"));

        mockMvc.perform(get("/api/requests/{id}/history", requestId).with(employee))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.action == 'CREATED')].runId").value(createRunId))
                .andExpect(jsonPath("$[?(@.action == 'SUBMITTED')].runId").value(submitRunId));

        assertThat(events.findByResourceTypeAndResourceIdOrderByAt("ServiceRequest", reference))
                .anySatisfy(event -> {
                    assertThat(event.getAction()).isEqualTo("REQUEST_CREATED");
                    assertThat(event.getRunId()).isEqualTo(createRunId);
                })
                .anySatisfy(event -> {
                    assertThat(event.getAction()).isEqualTo("REQUEST_SUBMITTED");
                    assertThat(event.getRunId()).isEqualTo(submitRunId);
                });
    }
}
