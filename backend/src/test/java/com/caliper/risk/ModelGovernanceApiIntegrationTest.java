package com.caliper.risk;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ModelGovernanceApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(username = "analyst@caliper.local", roles = "ANALYST")
    void returnsTrainingMetricsWithLatestCompletedPipelineMetadata() throws Exception {
        mockMvc.perform(get("/api/models"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].modelId").value("gradient_boosting_tuned"))
                .andExpect(jsonPath("$[0].modelName").value("gradient_boosting_tuned"))
                .andExpect(jsonPath("$[0].version").isNotEmpty())
                .andExpect(jsonPath("$[0].status").value("Active"))
                .andExpect(jsonPath("$[0].auc").isNumber())
                .andExpect(jsonPath("$[0].ksStatistic").doesNotExist())
                .andExpect(jsonPath("$[0].populationStabilityIndex").doesNotExist())
                .andExpect(jsonPath("$[0].lastValidatedAt").isNotEmpty());
    }

    @Test
    @WithMockUser(username = "analyst@caliper.local", roles = "ANALYST")
    void returnsCalibrationFeatureImportanceAndVersionHistoryForModelDetail() throws Exception {
        mockMvc.perform(get("/api/models/gradient_boosting_tuned"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.modelId").value("gradient_boosting_tuned"))
                .andExpect(jsonPath("$.performance.rocAuc").isNumber())
                .andExpect(jsonPath("$.performance.brierScore").isNumber())
                .andExpect(jsonPath("$.calibration").isNotEmpty())
                .andExpect(jsonPath("$.calibration[0].sampleCount").isNumber())
                .andExpect(jsonPath("$.featureImportance").isNotEmpty())
                .andExpect(jsonPath("$.featureImportance[0].feature").isString())
                .andExpect(jsonPath("$.versions").isNotEmpty())
                .andExpect(jsonPath("$.versions[0].version").isNotEmpty());
    }

    @Test
    @WithMockUser(username = "analyst@caliper.local", roles = "ANALYST")
    void returnsNotFoundForUnknownModel() throws Exception {
        mockMvc.perform(get("/api/models/unknown-model"))
                .andExpect(status().isNotFound());
    }
}
