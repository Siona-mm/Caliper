package com.caliper.risk;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(
        username = "analyst@caliper.local",
        roles = "ANALYST"
)
class PipelineRunApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsCompletedPipelineRuns() throws Exception {
        mockMvc.perform(get("/api/pipeline/runs"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.length()").value(
                        greaterThanOrEqualTo(1)
                ))
                .andExpect(jsonPath("$[*].status").value(
                        everyItem(is("completed"))
                ))
                .andExpect(jsonPath("$[*].pipelineRunId").isNotEmpty())
                .andExpect(jsonPath("$[*].startedAt").isNotEmpty())
                .andExpect(jsonPath("$[*].completedAt").isNotEmpty())
                .andExpect(jsonPath("$[*].macroSnapshotDate").isNotEmpty())
                .andExpect(jsonPath("$[*].scenarioRowsLoaded").value(
                        everyItem(is(5))
                ))
                .andExpect(jsonPath("$[*].macroSnapshotRowsLoaded").value(
                        everyItem(is(1))
                ))
                .andExpect(jsonPath("$[*].predictionRowsLoaded").value(
                        everyItem(is(30000))
                ));
    }
}