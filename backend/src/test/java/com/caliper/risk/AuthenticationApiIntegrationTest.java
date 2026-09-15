package com.caliper.risk;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthenticationApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void logsInWithValidCredentials() throws Exception {
        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                          "email": "analyst@caliper.local",
                                          "password": "CaliperLocal123!"
                                        }
                                        """)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.expiresAt").isNotEmpty())
                .andExpect(jsonPath("$.email")
                        .value("analyst@caliper.local"))
                .andExpect(jsonPath("$.role")
                        .value("ANALYST"));
    }

    @Test
    void rejectsIncorrectPassword() throws Exception {
        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                          "email": "analyst@caliper.local",
                                          "password": "wrong-password"
                                        }
                                        """)
                )
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsProtectedEndpointWithoutToken() throws Exception {
        mockMvc.perform(get("/api/risk/macro/scenarios"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void acceptsProtectedEndpointWithValidToken() throws Exception {
        MvcResult loginResult = mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                          "email": "analyst@caliper.local",
                                          "password": "CaliperLocal123!"
                                        }
                                        """)
                )
                .andExpect(status().isOk())
                .andReturn();

        String responseBody = loginResult
                .getResponse()
                .getContentAsString();

        String accessToken = JsonPath.read(
                responseBody,
                "$.accessToken"
        );

        mockMvc.perform(
                        get("/api/risk/macro/scenarios")
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer " + accessToken
                                )
                )
                .andExpect(status().isOk());
    }

    @Test
    void returnsAuthenticatedProfileFromDatabase() throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"analyst@caliper.local","password":"CaliperLocal123!"}
                                """))
                .andExpect(status().isOk())
                .andReturn();
        String accessToken = JsonPath.read(loginResult.getResponse().getContentAsString(), "$.accessToken");

        mockMvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("analyst@caliper.local"))
                .andExpect(jsonPath("$.role").value("ANALYST"))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void rejectsInvalidToken() throws Exception {
        mockMvc.perform(
                        get("/api/risk/macro/scenarios")
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer invalid-token"
                                )
                )
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsUnknownEmail() throws Exception {
        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                        "email": "unknown@caliper.local",
                                        "password": "CaliperLocal123!"
                                        }
                                        """)
                )
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsBlankPassword() throws Exception {
        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                        "email": "analyst@caliper.local",
                                        "password": ""
                                        }
                                        """)
                )
                .andExpect(status().isUnauthorized());
    }

    @Test
    void normalizesEmailBeforeLogin() throws Exception {
        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                        "email": "  ANALYST@CALIPER.LOCAL  ",
                                        "password": "CaliperLocal123!"
                                        }
                                        """)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email")
                        .value("analyst@caliper.local"));
    }
}
