package com.caliper.risk;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.http.HttpHeaders;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ReportApiIntegrationTest {
    @Autowired private MockMvc mockMvc;

    @Test
    @WithMockUser(username = "analyst@caliper.local", roles = "ANALYST")
    void createsListsAndDownloadsRealPdfReport() throws Exception {
        String today = LocalDate.now().toString();
        String from = LocalDate.now().minusDays(30).toString();
        String body = "{\"reportType\":\"portfolio_summary\",\"dateFrom\":\"" + from + "\",\"dateTo\":\"" + today + "\"}";
        String response = mockMvc.perform(post("/api/reports").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.reportType").value("portfolio_summary"))
                .andExpect(jsonPath("$.schedule").value("on_demand")).andReturn().getResponse().getContentAsString();
        long reportId = new com.fasterxml.jackson.databind.ObjectMapper().readTree(response).get("reportId").asLong();
        mockMvc.perform(get("/api/reports")).andExpect(status().isOk()).andExpect(jsonPath("$[0].reportId").isNumber());
        mockMvc.perform(get("/api/reports/{reportId}/download", reportId))
                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, org.hamcrest.Matchers.containsString("attachment")))
                .andExpect(result -> org.junit.jupiter.api.Assertions.assertTrue(result.getResponse().getContentAsByteArray().length > 1000));
    }
}
