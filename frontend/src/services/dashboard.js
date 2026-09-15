const requiredOverviewFields = ["totalCustomers", "avgMacroAdjustedDefaultProbability", "criticalCustomers", "approveCount", "reviewCount", "rejectCount"];
const expectedRecommendations = new Set(["Approve", "Review", "Reject"]);
const expectedScenarios = new Set(["current_macro", "baseline", "recovery", "mild_stress", "severe_stress"]);
const requiredMacroFields = ["unemploymentRate", "gdpGrowthYoy", "inflationYoy", "fedFundsRate", "yieldCurve10y2y", "macroScore", "macroMultiplier"];
const cohortFilters = new Set(["approve", "review", "reject"]);

export function nextCohortFilter(activeFilter, selectedFilter) {
  if (!cohortFilters.has(selectedFilter)) throw new Error("Unknown recommendation cohort filter");
  return activeFilter === selectedFilter ? null : selectedFilter;
}

export function deriveFilteredOverview(dashboard) {
  if (!dashboard?.filterContext?.active) return dashboard.overview;

  const currentMacro = dashboard.macroScenarios.find((scenario) => scenario.scenario === "current_macro");
  if (!currentMacro) throw new Error("Dashboard response is missing the current macro cohort summary");

  return {
    totalCustomers: dashboard.filterContext.selectedCustomers,
    avgMacroAdjustedDefaultProbability: currentMacro.avgDefaultProbability,
    criticalCustomers: currentMacro.criticalCount,
    approveCount: currentMacro.approveCount,
    reviewCount: currentMacro.reviewCount,
    rejectCount: currentMacro.rejectCount,
  };
}

export function recommendationDeltaTone(recommendation, delta) {
  const roundedDelta = Number(Number(delta).toFixed(1));
  if (recommendation === "Review" || roundedDelta === 0) return "neutral";
  if (recommendation === "Approve") return roundedDelta > 0 ? "safe" : "risk";
  if (recommendation === "Reject") return roundedDelta < 0 ? "safe" : "risk";
  return "neutral";
}

export function isValidCustomerRow(customer) {
  return customer
    && Number.isInteger(customer.customerId)
    && Number.isFinite(customer.limitBal)
    && Number.isInteger(customer.age)
    && Number.isFinite(customer.macroAdjustedDefaultProbability)
    && typeof customer.macroAdjustedRiskBand === "string"
    && typeof customer.macroAdjustedRecommendation === "string";
}

export function validateDashboardOverview(dashboard) {
  if (!dashboard?.overview || !Array.isArray(dashboard.recommendationDistribution) || !dashboard.macroSnapshot || !Array.isArray(dashboard.macroScenarios) || !Array.isArray(dashboard.topRiskCustomers)) {
    throw new Error("Dashboard response is missing required fields");
  }

  const invalidOverviewField = requiredOverviewFields.find((field) => typeof dashboard.overview[field] !== "number" || !Number.isFinite(dashboard.overview[field]));
  if (invalidOverviewField) throw new Error(`Dashboard response has an invalid ${invalidOverviewField} value`);

  const distribution = dashboard.recommendationDistribution;
  const malformedDistribution = distribution.length !== expectedRecommendations.size
    || distribution.some((item) => !expectedRecommendations.has(item?.recommendation) || !Number.isFinite(item.customerCount) || item.customerCount < 0 || (item.percentagePointDelta != null && !Number.isFinite(item.percentagePointDelta)))
    || new Set(distribution.map((item) => item.recommendation)).size !== expectedRecommendations.size;
  if (malformedDistribution) throw new Error("Dashboard response has an invalid recommendation distribution");

  const macro = dashboard.macroSnapshot;
  const invalidMacroField = requiredMacroFields.find((field) => !Number.isFinite(macro[field]));
  if (invalidMacroField || typeof macro.snapshotDate !== "string" || typeof macro.macroRegime !== "string") throw new Error(`Dashboard response has an invalid macro snapshot${invalidMacroField ? ` field: ${invalidMacroField}` : ""}`);

  const scenarios = dashboard.macroScenarios;
  const malformedScenarios = scenarios.length !== expectedScenarios.size
    || new Set(scenarios.map((item) => item?.scenario)).size !== expectedScenarios.size
    || scenarios.some((item) => !expectedScenarios.has(item?.scenario) || ["avgDefaultProbability", "criticalCount", "approveCount", "reviewCount", "rejectCount"].some((field) => !Number.isFinite(item[field]) || item[field] < 0));
  if (malformedScenarios) throw new Error("Dashboard response has an invalid macro scenario set");

  const filter = dashboard.filterContext;
  if (!filter || typeof filter.active !== "boolean" || !Number.isInteger(filter.selectedCustomers) || filter.selectedCustomers < 0 || !Number.isInteger(filter.totalCustomers) || filter.totalCustomers < filter.selectedCustomers || (filter.active && !expectedRecommendations.has(filter.recommendation))) {
    throw new Error("Dashboard response has an invalid filter context");
  }

  if (dashboard.topRiskCustomers.length < 5 || dashboard.topRiskCustomers.some((customer) => !isValidCustomerRow(customer))) throw new Error("Dashboard response has an invalid high-risk customer set");
  return dashboard;
}

export async function fetchDashboardOverview({ recommendation, signal } = {}) {
  const token = window.localStorage.getItem("caliper_access_token");
  if (!token) {
    const error = new Error("Sign in to load dashboard data from the backend.");
    error.status = 401;
    throw error;
  }

  if (recommendation != null && !cohortFilters.has(recommendation)) throw new Error("Unknown recommendation cohort filter");
  const query = recommendation ? `?recommendation=${encodeURIComponent(recommendation)}` : "";
  const response = await fetch(`/api/dashboard/overview${query}`, { signal, headers: { Authorization: `Bearer ${token}` } });
  if (!response.ok) {
    if (response.status === 401) {
      window.localStorage.removeItem("caliper_access_token");
      window.localStorage.removeItem("caliper_auth_user");
      window.dispatchEvent(new Event("caliper:auth-expired"));
    }
    const error = new Error(`Dashboard request failed with status ${response.status}`);
    error.status = response.status;
    throw error;
  }
  return validateDashboardOverview(await response.json());
}
