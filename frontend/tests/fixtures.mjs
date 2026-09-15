const customer = (customerId) => ({ customerId, limitBal: 100000, age: 40, macroAdjustedDefaultProbability: 0.25, macroAdjustedRiskBand: "Review", macroAdjustedRecommendation: "Review" });

export const dashboardFixture = {
  overview: { totalCustomers: 5, avgMacroAdjustedDefaultProbability: 0.25, criticalCustomers: 0, approveCount: 0, reviewCount: 5, rejectCount: 0 },
  recommendationDistribution: [
    { recommendation: "Approve", customerCount: 0 },
    { recommendation: "Review", customerCount: 5 },
    { recommendation: "Reject", customerCount: 0 },
  ],
  macroSnapshot: { snapshotDate: "2026-01-01", unemploymentRate: 4, gdpGrowthYoy: 2, inflationYoy: 3, fedFundsRate: 3.5, yieldCurve10y2y: 0.5, macroScore: 0.5, macroRegime: "Favorable", macroMultiplier: 0.95 },
  macroScenarios: ["current_macro", "baseline", "recovery", "mild_stress", "severe_stress"].map((scenario) => ({ scenario, avgDefaultProbability: 0.25, criticalCount: 0, approveCount: 0, reviewCount: 5, rejectCount: 0 })),
  topRiskCustomers: [1, 2, 3, 4, 5].map(customer),
  filterContext: { active: false, recommendation: null, selectedCustomers: 5, totalCustomers: 5 },
};

export const customerPageFixture = { customers: [customer(1)], page: 0, size: 10, totalCustomers: 1, totalPages: 1 };

export const customerDetailFixture = {
  customerId: 25054,
  limitBalance: 500000,
  sex: 1,
  education: 1,
  marriage: 1,
  age: 55,
  actualDefaultNextMonth: 1,
  predictedDefault: 1,
  baseDefaultProbability: 0.8686,
  baseRiskBand: "Critical",
  baseRecommendation: "Reject",
  macroSnapshotDate: "2026-09-04",
  macroRegime: "Favorable",
  macroScore: 0.6,
  macroMultiplier: 0.95,
  macroAdjustedDefaultProbability: 0.8252,
  macroPdChange: -0.0434,
  macroAdjustedRiskBand: "Critical",
  macroAdjustedRecommendation: "Reject",
  scenarios: [
    ["baseline", 0.8686, 0],
    ["recovery", 0.7817, -0.0869],
    ["mild_stress", 0.95, 0.0814],
    ["severe_stress", 0.95, 0.0814],
  ].map(([scenario, defaultProbability, pdChange]) => ({ scenario, defaultProbability, pdChange, riskBand: "Critical", recommendation: "Reject" })),
};

export const customerNavigationFixture = { previousCustomerId: 25053, nextCustomerId: 25055 };
