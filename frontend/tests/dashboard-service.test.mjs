import assert from "node:assert/strict";
import test from "node:test";

import {
  deriveFilteredOverview,
  fetchDashboardOverview,
  nextCohortFilter,
  recommendationDeltaTone,
  validateDashboardOverview,
} from "../src/services/dashboard.js";
import { dashboardFixture } from "./fixtures.mjs";

test("accepts the complete Phase 3 dashboard contract", () => {
  assert.equal(validateDashboardOverview(dashboardFixture), dashboardFixture);
});

test("rejects incomplete macro snapshot data", () => {
  const response = structuredClone(dashboardFixture);
  response.macroSnapshot.macroScore = null;

  assert.throws(
    () => validateDashboardOverview(response),
    /invalid macro snapshot/,
  );
});

test("rejects incomplete scenario sets", () => {
  const response = structuredClone(dashboardFixture);
  response.macroScenarios.pop();

  assert.throws(
    () => validateDashboardOverview(response),
    /invalid macro scenario set/,
  );
});

test("rejects malformed high-risk customer rows", () => {
  const response = structuredClone(dashboardFixture);
  response.topRiskCustomers[0].macroAdjustedDefaultProbability = null;

  assert.throws(
    () => validateDashboardOverview(response),
    /invalid high-risk customer set/,
  );
});

test("rejects null or mismatched overview fields", () => {
  const response = structuredClone(dashboardFixture);
  response.overview.avgMacroAdjustedDefaultProbability = null;

  assert.throws(
    () => validateDashboardOverview(response),
    /invalid avgMacroAdjustedDefaultProbability/,
  );
});

test("rejects incomplete recommendation distributions", () => {
  const response = structuredClone(dashboardFixture);
  response.recommendationDistribution.pop();

  assert.throws(
    () => validateDashboardOverview(response),
    /invalid recommendation distribution/,
  );
});

test("rejects negative recommendation counts", () => {
  const response = structuredClone(dashboardFixture);
  response.recommendationDistribution[0].customerCount = -1;

  assert.throws(
    () => validateDashboardOverview(response),
    /invalid recommendation distribution/,
  );
});

test("accepts optional finite percentage-point deltas", () => {
  const response = structuredClone(dashboardFixture);
  response.recommendationDistribution[0].percentagePointDelta = 0.4;
  response.recommendationDistribution[1].percentagePointDelta = -0.1;
  response.recommendationDistribution[2].percentagePointDelta = -0.3;

  assert.equal(validateDashboardOverview(response), response);
});

test("rejects non-numeric percentage-point deltas", () => {
  const response = structuredClone(dashboardFixture);
  response.recommendationDistribution[0].percentagePointDelta = "+0.4pp";

  assert.throws(
    () => validateDashboardOverview(response),
    /invalid recommendation distribution/,
  );
});

test("colors recommendation deltas by movement toward safety or risk", () => {
  assert.equal(recommendationDeltaTone("Approve", 0.4), "safe");
  assert.equal(recommendationDeltaTone("Approve", -0.4), "risk");
  assert.equal(recommendationDeltaTone("Reject", -0.4), "safe");
  assert.equal(recommendationDeltaTone("Reject", 0.4), "risk");
  assert.equal(recommendationDeltaTone("Review", 0.4), "neutral");
  assert.equal(recommendationDeltaTone("Approve", 0.04), "neutral");
});

test("toggles a recommendation cohort on and off", () => {
  assert.equal(nextCohortFilter(null, "approve"), "approve");
  assert.equal(nextCohortFilter("approve", "approve"), null);
  assert.equal(nextCohortFilter("approve", "reject"), "reject");
  assert.throws(() => nextCohortFilter(null, "unknown"), /Unknown recommendation cohort/);
});

test("derives KPI values from the server-filtered current macro cohort", () => {
  const response = structuredClone(dashboardFixture);
  response.filterContext = { active: true, recommendation: "Review", selectedCustomers: 5, totalCustomers: 30 };
  response.macroScenarios[0] = { scenario: "current_macro", avgDefaultProbability: 0.42, criticalCount: 2, approveCount: 0, reviewCount: 5, rejectCount: 0 };

  assert.deepEqual(deriveFilteredOverview(response), {
    totalCustomers: 5,
    avgMacroAdjustedDefaultProbability: 0.42,
    criticalCustomers: 2,
    approveCount: 0,
    reviewCount: 5,
    rejectCount: 0,
  });
});

test("sends the selected recommendation to the dashboard API", async () => {
  let requestedUrl;
  globalThis.window = { localStorage: { getItem: () => "live-token" } };
  globalThis.fetch = async (url) => {
    requestedUrl = url;
    return { ok: true, json: async () => dashboardFixture };
  };

  await fetchDashboardOverview({ recommendation: "approve" });
  assert.equal(requestedUrl, "/api/dashboard/overview?recommendation=approve");

  delete globalThis.fetch;
  delete globalThis.window;
});

test("clears an expired token when the API returns 401", async () => {
  const removedKeys = [];
  globalThis.window = {
    dispatchEvent: () => {},
    localStorage: {
      getItem: () => "expired-token",
      removeItem: (key) => removedKeys.push(key),
    },
  };
  globalThis.fetch = async () => ({ ok: false, status: 401 });

  await assert.rejects(fetchDashboardOverview(), /status 401/);
  assert.deepEqual(removedKeys, ["caliper_access_token", "caliper_auth_user"]);

  delete globalThis.fetch;
  delete globalThis.window;
});

test("never substitutes frontend data when no backend session exists", async () => {
  let fetched = false;
  globalThis.window = { localStorage: { getItem: () => null } };
  globalThis.fetch = async () => { fetched = true; };

  await assert.rejects(fetchDashboardOverview(), /Sign in to load dashboard data/);
  assert.equal(fetched, false);

  delete globalThis.fetch;
  delete globalThis.window;
});
