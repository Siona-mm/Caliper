package com.caliper.risk;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.List;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.lessThanOrEqualTo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
class ApiDatabaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsFiveSystemDefaultMacroScenarios() throws Exception {
        mockMvc.perform(get("/api/risk/macro/scenarios"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.length()").value(greaterThanOrEqualTo(5)))
                .andExpect(jsonPath("$[*].scenario").value(
                        hasItems(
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
        MvcResult result = mockMvc.perform(get("/api/risk/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCustomers").value(30000))
                .andExpect(jsonPath("$.criticalCustomers").isNumber())
                .andExpect(jsonPath("$.approveCount").isNumber())
                .andExpect(jsonPath("$.reviewCount").isNumber())
                .andExpect(jsonPath("$.rejectCount").isNumber())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        int totalCustomers = JsonPath.read(response, "$.totalCustomers");
        int criticalCustomers = JsonPath.read(response, "$.criticalCustomers");
        int approveCount = JsonPath.read(response, "$.approveCount");
        int reviewCount = JsonPath.read(response, "$.reviewCount");
        int rejectCount = JsonPath.read(response, "$.rejectCount");

        assertEquals(
                totalCustomers,
                approveCount + reviewCount + rejectCount
        );
        assertEquals(criticalCustomers, rejectCount);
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

    @Test
    void returnsPaginatedCustomers() throws Exception {
        mockMvc.perform(
                        get("/api/risk/customers")
                                .param("page", "0")
                                .param("size", "5")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customers.length()").value(5))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.totalCustomers").value(30000))
                .andExpect(jsonPath("$.totalPages").value(6000))
                .andExpect(jsonPath("$.customers[*].customerId").isNotEmpty());
    }

    @Test
    void filtersPaginatedCustomersByRiskBand() throws Exception {
        MvcResult result = mockMvc.perform(
                                get("/api/risk/customers")
                                        .param("page", "0")
                                        .param("size", "5")
                                .param("riskBand", "critical")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customers.length()").value(5))
                .andExpect(jsonPath("$.customers[*].macroAdjustedRiskBand").value(
                        everyItem(is("Critical"))
                ))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.totalCustomers").isNumber())
                .andExpect(jsonPath("$.totalPages").isNumber())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        int totalCustomers = JsonPath.read(response, "$.totalCustomers");
        int totalPages = JsonPath.read(response, "$.totalPages");

        assertTrue(totalCustomers >= 5);
        assertEquals((totalCustomers + 4) / 5, totalPages);
    }

    @Test
    void filtersPaginatedCustomersByRecommendation() throws Exception {
        mockMvc.perform(
                        get("/api/risk/customers")
                                .param("size", "5")
                                .param("recommendation", "Review")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customers.length()").value(5))
                .andExpect(jsonPath(
                        "$.customers[*].macroAdjustedRecommendation"
                ).value(everyItem(is("Review"))));
    }

    @Test
    void filtersPaginatedCustomersByProbabilityRange() throws Exception {
        mockMvc.perform(
                        get("/api/risk/customers")
                                .param("size", "5")
                                .param("minProbability", "0.5")
                                .param("maxProbability", "0.7")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customers.length()").value(5))
                .andExpect(jsonPath(
                        "$.customers[*].macroAdjustedDefaultProbability"
                ).value(everyItem(allOf(
                        greaterThanOrEqualTo(0.5),
                        lessThanOrEqualTo(0.7)
                ))));
    }

    @Test
    void filtersPaginatedCustomersByAgeRange() throws Exception {
        mockMvc.perform(
                        get("/api/risk/customers")
                                .param("size", "5")
                                .param("minAge", "30")
                                .param("maxAge", "40")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customers.length()").value(5))
                .andExpect(jsonPath("$.customers[*].age").value(
                        everyItem(allOf(
                                greaterThanOrEqualTo(30),
                                lessThanOrEqualTo(40)
                        ))
                ));
    }

    @Test
    void filtersPaginatedCustomersByLimitBalanceRange() throws Exception {
        mockMvc.perform(
                        get("/api/risk/customers")
                                .param("size", "5")
                                .param("minLimitBalance", "100000")
                                .param("maxLimitBalance", "200000")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customers.length()").value(5))
                .andExpect(jsonPath("$.customers[*].limitBal").value(
                        everyItem(allOf(
                                greaterThanOrEqualTo(100000.0),
                                lessThanOrEqualTo(200000.0)
                        ))
                ));
    }

    @Test
    void combinesCustomerRiskFilters() throws Exception {
        mockMvc.perform(
                        get("/api/risk/customers")
                                .param("size", "5")
                                .param("riskBand", "Critical")
                                .param("recommendation", "Reject")
                                .param("minProbability", "0.5")
                                .param("maxProbability", "0.9")
                                .param("minAge", "30")
                                .param("maxAge", "60")
                                .param("minLimitBalance", "100000")
                                .param("maxLimitBalance", "500000")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customers.length()").value(5))
                .andExpect(jsonPath(
                        "$.customers[*].macroAdjustedRiskBand"
                ).value(everyItem(is("Critical"))))
                .andExpect(jsonPath(
                        "$.customers[*].macroAdjustedRecommendation"
                ).value(everyItem(is("Reject"))))
                .andExpect(jsonPath(
                        "$.customers[*].macroAdjustedDefaultProbability"
                ).value(everyItem(allOf(
                        greaterThanOrEqualTo(0.5),
                        lessThanOrEqualTo(0.9)
                ))))
                .andExpect(jsonPath("$.customers[*].age").value(
                        everyItem(allOf(
                                greaterThanOrEqualTo(30),
                                lessThanOrEqualTo(60)
                        ))
                ))
                .andExpect(jsonPath("$.customers[*].limitBal").value(
                        everyItem(allOf(
                                greaterThanOrEqualTo(100000.0),
                                lessThanOrEqualTo(500000.0)
                        ))
                ));
    }

    @Test
    void sortsCustomersByProbabilityDescendingByDefault() throws Exception {
        MvcResult result = mockMvc.perform(
                        get("/api/risk/customers")
                                .param("size", "5")
                )
                .andExpect(status().isOk())
                .andReturn();

        List<Number> probabilities = JsonPath.read(
                result.getResponse().getContentAsString(),
                "$.customers[*].macroAdjustedDefaultProbability"
        );

        assertNonIncreasing(probabilities);
    }

    @Test
    void sortsCustomersByCustomerIdAscending() throws Exception {
        MvcResult result = mockMvc.perform(
                        get("/api/risk/customers")
                                .param("size", "5")
                                .param("sortBy", "customerId")
                                .param("sortDirection", "asc")
                )
                .andExpect(status().isOk())
                .andReturn();

        List<Integer> customerIds = JsonPath.read(
                result.getResponse().getContentAsString(),
                "$.customers[*].customerId"
        );

        assertEquals(List.of(1, 2, 3, 4, 5), customerIds);
    }

    @Test
    void sortsFilteredCustomersByAgeAscending() throws Exception {
        MvcResult result = mockMvc.perform(
                        get("/api/risk/customers")
                                .param("size", "25")
                                .param("riskBand", "Critical")
                                .param("sortBy", "age")
                                .param("sortDirection", "asc")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath(
                        "$.customers[*].macroAdjustedRiskBand"
                ).value(everyItem(is("Critical"))))
                .andReturn();

        List<Number> ages = JsonPath.read(
                result.getResponse().getContentAsString(),
                "$.customers[*].age"
        );

        assertNonDecreasing(ages);
    }

    @Test
    void sortsCustomersByLimitBalanceDescending() throws Exception {
        MvcResult result = mockMvc.perform(
                        get("/api/risk/customers")
                                .param("size", "25")
                                .param("sortBy", "limitBalance")
                                .param("sortDirection", "desc")
                )
                .andExpect(status().isOk())
                .andReturn();

        List<Number> limitBalances = JsonPath.read(
                result.getResponse().getContentAsString(),
                "$.customers[*].limitBal"
        );

        assertNonIncreasing(limitBalances);
    }

    @Test
    void rejectsUnknownCustomerSortField() throws Exception {
        mockMvc.perform(
                        get("/api/risk/customers")
                                .param("sortBy", "unknown")
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsUnknownCustomerSortDirection() throws Exception {
        mockMvc.perform(
                        get("/api/risk/customers")
                                .param("sortDirection", "sideways")
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsUnknownCustomerRiskBand() throws Exception {
        mockMvc.perform(
                        get("/api/risk/customers")
                                .param("riskBand", "Unknown")
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsUnknownCustomerRecommendation() throws Exception {
        mockMvc.perform(
                        get("/api/risk/customers")
                                .param("recommendation", "Unknown")
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsReversedCustomerProbabilityRange() throws Exception {
        mockMvc.perform(
                        get("/api/risk/customers")
                                .param("minProbability", "0.8")
                                .param("maxProbability", "0.2")
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsInvalidCustomerAge() throws Exception {
        mockMvc.perform(
                        get("/api/risk/customers")
                                .param("minAge", "-1")
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsNegativeCustomerLimitBalance() throws Exception {
        mockMvc.perform(
                        get("/api/risk/customers")
                                .param("minLimitBalance", "-1")
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void usesDefaultCustomerPagination() throws Exception {
        mockMvc.perform(get("/api/risk/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customers.length()").value(25))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(25))
                .andExpect(jsonPath("$.totalCustomers").value(30000))
                .andExpect(jsonPath("$.totalPages").value(1200));
    }

    @Test
    void normalizesNegativeCustomerPageToZero() throws Exception {
        mockMvc.perform(
                        get("/api/risk/customers")
                                .param("page", "-1")
                                .param("size", "5")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customers.length()").value(5))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(5));
    }

    @Test
    void normalizesZeroCustomerPageSizeToOne() throws Exception {
        mockMvc.perform(
                        get("/api/risk/customers")
                                .param("page", "0")
                                .param("size", "0")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customers.length()").value(1))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.totalPages").value(30000));
    }

    @Test
    void capsCustomerPageSizeAtOneHundred() throws Exception {
        mockMvc.perform(
                        get("/api/risk/customers")
                                .param("page", "0")
                                .param("size", "101")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customers.length()").value(100))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(100))
                .andExpect(jsonPath("$.totalPages").value(300));
    }

    @Test
    void rejectsNonNumericCustomerPage() throws Exception {
        mockMvc.perform(
                        get("/api/risk/customers")
                                .param("page", "hello")
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsNotFoundForUnknownCustomer() throws Exception {
        mockMvc.perform(get("/api/risk/customers/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void returnsExistingCustomer() throws Exception {
        mockMvc.perform(get("/api/risk/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(1))
                .andExpect(jsonPath("$.limitBalance").isNumber())
                .andExpect(jsonPath("$.age").isNumber())
                .andExpect(jsonPath("$.actualDefaultNextMonth").isNumber())
                .andExpect(jsonPath("$.predictedDefault").isNumber())
                .andExpect(jsonPath("$.baseDefaultProbability").isNumber())
                .andExpect(jsonPath("$.macroAdjustedDefaultProbability").isNumber())
                .andExpect(jsonPath("$.macroAdjustedRiskBand").isNotEmpty())
                .andExpect(jsonPath("$.macroSnapshotDate").isNotEmpty())
                .andExpect(jsonPath("$.macroRegime").isNotEmpty())
                .andExpect(jsonPath("$.macroScore").isNumber())
                .andExpect(jsonPath("$.macroMultiplier").isNumber())
                .andExpect(jsonPath("$.scenarios.length()").value(4))
                .andExpect(jsonPath("$.scenarios[*].scenario").value(
                        containsInAnyOrder(
                                "baseline",
                                "recovery",
                                "mild_stress",
                                "severe_stress"
                        )
                ))
                .andExpect(jsonPath(
                        "$.scenarios[*].defaultProbability"
                ).value(everyItem(allOf(
                        greaterThanOrEqualTo(0.0),
                        lessThanOrEqualTo(1.0)
                ))))
                .andExpect(jsonPath(
                        "$.scenarios[*].pdChange"
                ).isNotEmpty())
                .andExpect(jsonPath(
                        "$.scenarios[*].riskBand"
                ).isNotEmpty())
                .andExpect(jsonPath(
                        "$.scenarios[*].recommendation"
                ).isNotEmpty());
    }

    @Test
    void returnsActualAdjacentCustomerIds() throws Exception {
        mockMvc.perform(get("/api/risk/customers/25054/navigation"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.previousCustomerId").value(25053))
                .andExpect(jsonPath("$.nextCustomerId").value(25055));
    }

    @Test
    void returnsUnfilteredDashboardOverview() throws Exception {
        mockMvc.perform(get("/api/dashboard/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overview.totalCustomers").value(30000))
                .andExpect(jsonPath("$.macroScenarios.length()").value(5))
                .andExpect(jsonPath("$.topRiskCustomers.length()").value(10))
                .andExpect(jsonPath(
                        "$.filterContext.active"
                ).value(false))
                .andExpect(jsonPath(
                        "$.filterContext.selectedCustomers"
                ).value(30000))
                .andExpect(jsonPath(
                        "$.filterContext.totalCustomers"
                ).value(30000))
                .andExpect(jsonPath(
                        "$.recommendationDistribution.length()"
                ).value(3))
                .andExpect(jsonPath(
                        "$.recommendationDistribution[*].percentagePointDelta"
                ).doesNotExist());
    }

    @Test
    void filtersDashboardScenariosAndWatchlistByRecommendation()
            throws Exception {
        MvcResult result = mockMvc.perform(
                        get("/api/dashboard/overview")
                                .param("recommendation", "approve")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.macroScenarios.length()").value(5))
                .andExpect(jsonPath("$.topRiskCustomers.length()").value(10))
                .andExpect(jsonPath(
                        "$.topRiskCustomers[*].macroAdjustedRecommendation"
                ).value(everyItem(is("Approve"))))
                .andReturn();

        String response = result.getResponse().getContentAsString();
        List<Integer> approveCounts = JsonPath.read(
                response,
                "$.macroScenarios[*].approveCount"
        );
        List<Integer> reviewCounts = JsonPath.read(
                response,
                "$.macroScenarios[*].reviewCount"
        );
        List<Integer> rejectCounts = JsonPath.read(
                response,
                "$.macroScenarios[*].rejectCount"
        );
        int cohortSize = approveCounts.get(0)
                + reviewCounts.get(0)
                + rejectCounts.get(0);

        for (int index = 0; index < approveCounts.size(); index++) {
            assertEquals(
                    cohortSize,
                    approveCounts.get(index)
                            + reviewCounts.get(index)
                            + rejectCounts.get(index)
            );
        }
    }

    @Test
    void rejectsUnknownDashboardRecommendation() throws Exception {
        mockMvc.perform(
                        get("/api/dashboard/overview")
                                .param("recommendation", "Unknown")
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void normalizesZeroLimitToOne() throws Exception {
        mockMvc.perform(
                        get("/api/risk/customers/high-risk")
                                .param("limit", "0")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void capsLimitAtOneHundred() throws Exception {
        mockMvc.perform(
                        get("/api/risk/customers/high-risk")
                                .param("limit", "101")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(100));
    }

    @Test
    void returnsOnlyCustomersFromRequestedRiskBand() throws Exception {
        mockMvc.perform(
                        get("/api/risk/customers/by-risk-band")
                                .param("riskBand", "Critical")
                                .param("limit", "5")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[*].macroAdjustedRiskBand").value(
                        everyItem(is("Critical"))
                ));
    }

    @Test
    void returnsActiveFilterContextForDashboardRecommendation()
            throws Exception {
        MvcResult result = mockMvc.perform(
                        get("/api/dashboard/overview")
                                .param("recommendation", "approve")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath(
                        "$.filterContext.active"
                ).value(true))
                .andExpect(jsonPath(
                        "$.filterContext.recommendation"
                ).value("Approve"))
                .andExpect(jsonPath(
                        "$.filterContext.selectedCustomers"
                ).isNumber())
                .andExpect(jsonPath(
                        "$.filterContext.totalCustomers"
                ).value(30000))
                .andReturn();

        String response = result.getResponse().getContentAsString();

        int selectedCustomers = JsonPath.read(
                response,
                "$.filterContext.selectedCustomers"
        );

        int approveCount = JsonPath.read(
                response,
                "$.overview.approveCount"
        );

        assertEquals(approveCount, selectedCustomers);
    }

    private void assertNonDecreasing(List<Number> values) {
        for (int index = 1; index < values.size(); index++) {
            assertTrue(
                    values.get(index - 1).doubleValue()
                    <= values.get(index).doubleValue()
            );
        }
    }

    private void assertNonIncreasing(List<Number> values) {
        for (int index = 1; index < values.size(); index++) {
            assertTrue(
                    values.get(index - 1).doubleValue()
                    >= values.get(index).doubleValue()
            );
        }
    }
}
