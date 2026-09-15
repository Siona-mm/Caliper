package com.caliper.risk;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MonitoringAlertApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @WithMockUser(username = "analyst@caliper.local", roles = "ANALYST")
    void returnsPersistedBackendGeneratedAlerts() throws Exception {
        mockMvc.perform(get("/api/monitoring/alerts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.critical").isNumber())
                .andExpect(jsonPath("$.summary.warning").isNumber())
                .andExpect(jsonPath("$.summary.info").isNumber())
                .andExpect(jsonPath("$.alerts").isArray())
                .andExpect(jsonPath("$.alerts[0].alertId").isNumber())
                .andExpect(jsonPath("$.alerts[0].severity").isString())
                .andExpect(jsonPath("$.alerts[0].sourceType").isString());
    }

    @Test
    @WithMockUser(username = "analyst@caliper.local", roles = "ANALYST")
    void rejectsUnknownSeverityFilter() throws Exception {
        mockMvc.perform(get("/api/monitoring/alerts").param("severity", "urgent"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Transactional
    @WithMockUser(username = "analyst@caliper.local", roles = "ANALYST")
    void acknowledgesAnOpenAlertAsTheAuthenticatedUser() throws Exception {
        Long alertId = jdbcTemplate.queryForObject("""
                insert into analytics.monitoring_alert (
                    alert_key, severity, title, description, source_type, source_id
                ) values ('test-alert', 'info', 'Test alert', 'Integration test alert', 'test', 'test')
                returning alert_id
                """, Long.class);

        mockMvc.perform(post("/api/monitoring/alerts/{alertId}/acknowledge", alertId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("acknowledged"))
                .andExpect(jsonPath("$.acknowledgedBy").value("analyst@caliper.local"))
                .andExpect(jsonPath("$.acknowledgedAt").isNotEmpty());
    }
}
