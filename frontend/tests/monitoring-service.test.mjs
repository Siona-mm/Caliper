import assert from "node:assert/strict";
import test from "node:test";

import { acknowledgeMonitoringAlert, fetchMonitoringOverview, validateMonitoringOverview } from "../src/services/monitoring.js";

const alert = {
  alertId: 7,
  severity: "critical",
  title: "Macro snapshot is stale",
  description: "The latest macro snapshot needs attention.",
  status: "open",
  sourceType: "macro_snapshot",
  sourceId: "2026-07-31",
  detectedAt: "2026-09-13T20:00:00",
  acknowledgedAt: null,
  acknowledgedBy: null,
};

test("accepts a complete backend monitoring overview", () => {
  const overview = { summary: { critical: 1, warning: 0, info: 0 }, alerts: [alert] };
  assert.equal(validateMonitoringOverview(overview), overview);
  assert.throws(() => validateMonitoringOverview({ summary: overview.summary, alerts: [{ ...alert, sourceType: null }] }), /invalid monitoring alert/);
});

test("requests filtered alerts and acknowledges through the backend", async () => {
  const requests = [];
  globalThis.window = { localStorage: { getItem: () => "token", removeItem: () => {} }, dispatchEvent: () => {} };
  globalThis.fetch = async (url, options) => {
    requests.push({ url, options });
    if (options?.method === "POST") return { ok: true, json: async () => ({ ...alert, status: "acknowledged", acknowledgedAt: "2026-09-13T20:05:00", acknowledgedBy: "analyst@caliper.local" }) };
    return { ok: true, json: async () => ({ summary: { critical: 1, warning: 0, info: 0 }, alerts: [alert] }) };
  };
  await fetchMonitoringOverview({ severity: "critical" });
  await acknowledgeMonitoringAlert(7);
  assert.equal(requests[0].url, "/api/monitoring/alerts?severity=critical");
  assert.equal(requests[1].url, "/api/monitoring/alerts/7/acknowledge");
  assert.equal(requests[1].options.method, "POST");
  delete globalThis.fetch;
  delete globalThis.window;
});
