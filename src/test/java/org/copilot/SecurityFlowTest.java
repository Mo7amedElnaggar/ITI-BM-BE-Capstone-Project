package org.copilot;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void missingApiRouteReturnsNotFoundProblem() throws Exception {
        mockMvc.perform(get("/api/users/nonexistent-route")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_SUPERVISOR"))))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.instance").value("/api/users/nonexistent-route"));
    }

    @Test
    void unauthenticatedUserIsRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void signInPageIsPubliclyAvailable() throws Exception {
        mockMvc.perform(get("/sign-in"))
                .andExpect(status().isOk());
    }

    @Test
    void employeeCannotAccessSupervisorOnlyApprovalQueue() throws Exception {
        mockMvc.perform(get("/approvals").with(user("employee").roles("EMPLOYEE")))
                .andExpect(status().isForbidden());
    }

    @Test
    void supervisorCanAccessApprovalQueue() throws Exception {
        mockMvc.perform(get("/approvals").with(user("supervisor").roles("SUPERVISOR")))
                .andExpect(status().isOk());
    }

    @Test
    void authenticatedUserCanReadTheirProfile() throws Exception {
        mockMvc.perform(get("/api/session/me").with(user("employee").roles("EMPLOYEE")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("employee"))
                .andExpect(jsonPath("$.roles[0]").value("ROLE_EMPLOYEE"));
    }

    @Test
    void employeeCanSignInWithCsrfProtection() throws Exception {
        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "employee")
                        .param("password", "Employee@123"))
                .andExpect(authenticated().withUsername("employee"));
    }
}
