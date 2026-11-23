package com.banquemisr.copilot.acceptance;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.banquemisr.copilot.common.CopilotProperties;
import com.banquemisr.copilot.identity.CurrentUser;
import com.banquemisr.copilot.identity.SecurityConfig;
import com.banquemisr.copilot.identity.SecurityProblemHandler;
import com.banquemisr.copilot.servicerequest.ServiceRequestController;
import com.banquemisr.copilot.servicerequest.ServiceRequestService;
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
 * Verifies request validation and authentication at the HTTP layer without touching the database.
 */
@WebMvcTest(controllers = ServiceRequestController.class)
@Import({SecurityConfig.class, SecurityProblemHandler.class, SecuritySliceConfiguration.class})
@EnableConfigurationProperties(CopilotProperties.class)
class RequestApiValidationTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ServiceRequestService requests;

    @MockitoBean
    private CurrentUser currentUser;

    private SimpleGrantedAuthority employee() {
        return new SimpleGrantedAuthority("ROLE_EMPLOYEE");
    }

    @Test
    void listingRequestsRequiresAToken() throws Exception {
        mvc.perform(get("/api/requests"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void emptyBodyIsRejectedWithFieldErrors() throws Exception {
        mvc.perform(post("/api/requests")
                        .with(jwt().authorities(employee()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void unknownScopeIsRejected() throws Exception {
        mvc.perform(get("/api/requests?scope=everyone")
                        .with(jwt().authorities(employee())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("scope"));
    }
}
