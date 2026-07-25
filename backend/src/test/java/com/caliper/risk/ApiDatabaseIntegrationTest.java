package com.caliper.risk;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiDatabaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsFiveMacroScenarios() throws Exception {
        mockMvc.perform(get("/api/risk/macro/scenarios"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[*].scenario").value(
                        containsInAnyOrder(
                                "current_macro",
                                "baseline",
                                "recovery",
                                "mild_stress",
                                "severe_stress"
                        )
                ));
    }

    @Test
    void returnsLatestMacroSnapshot() throws Exception {
        mockMvc.perform(get("/api/risk/macro/snapshot"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.snapshotDate").isNotEmpty())
                .andExpect(jsonPath("$.macroRegime").isNotEmpty())
                .andExpect(jsonPath("$.macroScore").isNumber())
                .andExpect(jsonPath("$.macroMultiplier").isNumber());
    }

    @Test
    void returnsPortfolioOverviewForAllCustomers() throws Exception {
        mockMvc.perform(get("/api/risk/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCustomers").value(30000))
                .andExpect(jsonPath("$.criticalCustomers").value(3981))
                .andExpect(jsonPath("$.approveCount").value(10004))
                .andExpect(jsonPath("$.reviewCount").value(16015))
                .andExpect(jsonPath("$.rejectCount").value(3981));
    }

    @Test
    void limitsHighRiskCustomerResults() throws Exception {
        mockMvc.perform(
                        get("/api/risk/customers/high-risk")
                                .param("limit", "5")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[*].customerId").isNotEmpty())
                .andExpect(jsonPath("$[*].macroAdjustedDefaultProbability")
                        .isNotEmpty());
    }
}