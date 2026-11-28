package org.copilot.identity;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CopilotRouteSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void unauthenticatedCopilotRequestReceivesUnauthorized() throws Exception {
        mockMvc.perform(post("/api/copilot/ask"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void copilotRequestWithInvalidTokenReceivesUnauthorized() throws Exception {
        mockMvc.perform(post("/api/copilot/ask")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer invalid-token"))
                .andExpect(status().isUnauthorized());
    }
}
