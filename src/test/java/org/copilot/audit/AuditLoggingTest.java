package org.copilot.audit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "copilot.demo.seed-users=true")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ExtendWith(OutputCaptureExtension.class)
class AuditLoggingTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuditEventRepository events;

    @Test
    void structuredAuditLogUsesTheResponseAndPersistedRequestId(CapturedOutput output) throws Exception {
        String runId = UUID.randomUUID().toString();
        mockMvc.perform(post("/api/auth/login")
                        .header(CorrelationIdFilter.HEADER, runId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"employee1","password":"Employee@123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(header().string(CorrelationIdFilter.HEADER, runId));

        assertThat(events.findByRunIdOrderByAt(runId)).singleElement()
                .extracting(AuditEvent::getRunId).isEqualTo(runId);
        assertThat(output.getAll().lines()).anySatisfy(line ->
                assertThat(line).contains("Audit event LOGIN for User", "\"runId\":\"" + runId + "\""));
    }
}
