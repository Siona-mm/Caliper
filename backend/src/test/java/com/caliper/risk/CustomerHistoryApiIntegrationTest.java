package com.caliper.risk;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(
        username = "analyst@caliper.local",
        roles = "ANALYST"
)
class CustomerHistoryApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsHistoryForExistingCustomer() throws Exception {
        mockMvc.perform(get("/api/risk/customers/1/history"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.length()").value(
                        greaterThanOrEqualTo(1)
                ))
                .andExpect(jsonPath("$[*].pipelineRunId").isNotEmpty())
                .andExpect(jsonPath("$[*].completedAt").isNotEmpty())
                .andExpect(jsonPath("$[*].macroSnapshotDate").isNotEmpty())
                .andExpect(jsonPath(
                        "$[*].macroAdjustedDefaultProbability"
                ).isNotEmpty())
                .andExpect(jsonPath("$[*].macroPdChange").isNotEmpty())
                .andExpect(jsonPath(
                        "$[*].macroAdjustedRiskBand"
                ).isNotEmpty())
                .andExpect(jsonPath(
                        "$[*].macroAdjustedRecommendation"
                ).isNotEmpty());
    }

    @Test
    void returnsNotFoundForUnknownCustomerHistory() throws Exception {
        mockMvc.perform(get("/api/risk/customers/999999/history"))
                .andExpect(status().isNotFound());
    }
}
