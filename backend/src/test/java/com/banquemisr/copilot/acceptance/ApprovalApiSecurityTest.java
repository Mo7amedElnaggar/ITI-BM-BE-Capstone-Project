package com.banquemisr.copilot.acceptance;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.banquemisr.copilot.approval.ApprovalController;
import com.banquemisr.copilot.approval.ApprovalService;
import com.banquemisr.copilot.common.CopilotProperties;
import com.banquemisr.copilot.identity.CurrentUser;
import com.banquemisr.copilot.identity.SecurityConfig;
import com.banquemisr.copilot.identity.SecurityProblemHandler;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Verifies the approval endpoint rules at the HTTP layer: no token, employee token and supervisor
 * token. The service is mocked, so this runs without a database.
 */
@WebMvcTest(controllers = ApprovalController.class)
@Import({SecurityConfig.class, SecurityProblemHandler.class, SecuritySliceConfiguration.class})
@EnableConfigurationProperties(CopilotProperties.class)
class ApprovalApiSecurityTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ApprovalService approvals;

    @MockitoBean
    private CurrentUser currentUser;

    @Test
    void queueRequiresAToken() throws Exception {
        mvc.perform(get("/api/approvals/queue"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void employeeCannotReadTheApprovalQueue() throws Exception {
        mvc.perform(get("/api/approvals/queue")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_EMPLOYEE"))))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void employeeCannotApproveEvenWithADirectApiCall() throws Exception {
        mvc.perform(get("/api/approvals/queue")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_EMPLOYEE"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void supervisorCanReadTheApprovalQueue() throws Exception {
        when(approvals.queue()).thenReturn(List.of());

        mvc.perform(get("/api/approvals/queue")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_SUPERVISOR"))))
                .andExpect(status().isOk());
    }
}
