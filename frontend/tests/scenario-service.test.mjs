import assert from "node:assert/strict";
import test from "node:test";
import { validateScenarioList } from "../src/services/scenarios.js";

const scenarios = [
  ["current_macro", "Current Macro", 0.95],
  ["baseline", "Baseline", 1.00],
  ["recovery", "Recovery", 0.90],
  ["mild_stress", "Mild Stress", 1.20],
  ["severe_stress", "Severe Stress", 1.50],
].map(([scenario, scenarioName, macroMultiplier]) => ({
  scenario,
  scenarioName,
  scenarioType: "system_default",
  macroMultiplier,
  avgDefaultProbability: 0.2,
  approveCount: 10,
  reviewCount: 15,
  rejectCount: 5,
  lastModifiedAt: null,
  calculationPending: false,
}));

test("accepts the five backend System Default scenarios", () => {
  assert.equal(validateScenarioList(scenarios), scenarios);
});

test("rejects an incomplete scenario list instead of supplying frontend fallback rows", () => {
  assert.throws(() => validateScenarioList(scenarios.slice(0, 4)), /five required System Defaults/);
});

test("rejects scenario metadata or numeric values missing from the backend", () => {
  const invalid = structuredClone(scenarios);
  invalid[0].macroMultiplier = undefined;
  assert.throws(() => validateScenarioList(invalid), /invalid values/);
});

test("accepts private custom scenarios awaiting live-preview calculation", () => {
  const custom = { ...scenarios[0], scenario: "custom-12", scenarioName: "My Downturn", scenarioType: "custom", macroMultiplier: 0, avgDefaultProbability: 0, approveCount: 0, reviewCount: 0, rejectCount: 0, lastModifiedAt: "2026-09-12T02:00:00", calculationPending: true };
  assert.equal(validateScenarioList([...scenarios, custom]).length, 6);
});
