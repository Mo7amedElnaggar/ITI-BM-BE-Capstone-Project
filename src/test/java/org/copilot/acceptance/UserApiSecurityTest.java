package org.copilot.acceptance;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.copilot.common.CopilotProperties;
import org.copilot.identity.AppUser;
import org.copilot.identity.CurrentUser;
import org.copilot.identity.Role;
import org.copilot.identity.SecurityConfig;
import org.copilot.identity.SecurityProblemHandler;
import org.copilot.identity.UserController;
import org.copilot.identity.UserService;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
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
 * Verifies the supervisor-only user provisioning rules and that a role sent by the client is
 * ignored, without touching the database.
 */
@WebMvcTest(controllers = UserController.class)
@Import({SecurityConfig.class, SecurityProblemHandler.class, SecuritySliceConfiguration.class})
@EnableConfigurationProperties(CopilotProperties.class)
class UserApiSecurityTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private CurrentUser currentUser;

    @Test
    void employeeCannotListOrCreateUsers() throws Exception {
        mvc.perform(get("/api/users")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_EMPLOYEE"))))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/users")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_EMPLOYEE")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest("SUPERVISOR")))
                .andExpect(status().isForbidden());
    }

    @Test
    void supervisorCreatesAnEmployeeEvenWhenARoleIsSent() throws Exception {
        when(currentUser.from(any())).thenReturn(mock(AppUser.class));
        AppUser created = mock(AppUser.class);
        when(created.getId()).thenReturn(UUID.randomUUID());
        when(created.getUsername()).thenReturn("it.user");
        when(created.getFullName()).thenReturn("Integration User");
        when(created.getRole()).thenReturn(Role.EMPLOYEE);
        when(created.getBranchCode()).thenReturn("CAI-012");
        when(created.isEnabled()).thenReturn(true);
        when(created.getCreatedAt()).thenReturn(Instant.now());
        when(userService.createEmployee(any(), any())).thenReturn(created);
        when(userService.list()).thenReturn(List.of());

        mvc.perform(post("/api/users")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_SUPERVISOR")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest("SUPERVISOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("EMPLOYEE"));

        mvc.perform(get("/api/users")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_SUPERVISOR"))))
                .andExpect(status().isOk());
    }

    @Test
    void invalidProvisioningBodyIsRejected() throws Exception {
        mvc.perform(post("/api/users")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_SUPERVISOR")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"it.user\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray());
    }

    private static String validRequest(String role) {
        return """
                {
                  "username": "it.user",
                  "fullName": "Integration User",
                  "branchCode": "CAI-012",
                  "password": "Integration1Pass",
                  "role": "%s"
                }
                """.formatted(role);
    }
}
