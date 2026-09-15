import assert from "node:assert/strict";
import test from "node:test";

import { fetchModelDetail, fetchModelSummaries, validateModelDetail, validateModelSummaries } from "../src/services/models.js";

const model = {
  modelId: "gradient_boosting_tuned",
  modelName: "gradient_boosting_tuned",
  version: "pipeline-37",
  status: "Active",
  auc: 0.7835805298794354,
  ksStatistic: null,
  lastValidatedAt: "2026-09-07T17:47:29.106889",
  populationStabilityIndex: null,
};

test("accepts real model summaries while allowing unavailable KS and PSI", () => {
  assert.deepEqual(validateModelSummaries([model]), [model]);
  assert.throws(() => validateModelSummaries([{ ...model, auc: "0.78" }]), /invalid model summary/);
});

test("loads model governance data only through the authenticated backend", async () => {
  let request;
  globalThis.window = { localStorage: { getItem: () => "token", removeItem: () => {} }, dispatchEvent: () => {} };
  globalThis.fetch = async (url, options) => { request = { url, options }; return { ok: true, json: async () => [model] }; };
  const result = await fetchModelSummaries();
  assert.equal(request.url, "/api/models");
  assert.equal(request.options.headers.Authorization, "Bearer token");
  assert.equal(result[0].version, "pipeline-37");
  delete globalThis.fetch;
  delete globalThis.window;
});

test("validates and loads model detail outputs from the backend", async () => {
  const detail = {
    summary: model,
    performance: { rocAuc: .78, averagePrecision: .56, accuracy: .77, precision: .49, recall: .60, f1: .54, decisionThreshold: .25, crossValidatedRocAuc: .79, crossValidatedRocAucStd: .004, brierScore: .13, expectedCalibrationError: .005 },
    calibration: [{ binIndex: 0, sampleCount: 100, meanPredictedProbability: .05, actualDefaultRate: .04 }],
    featureImportance: [{ feature: "recent_repayment_status", importance: .47 }],
    versions: [{ version: "pipeline-37", pipelineModelName: "credit-risk-model", pipelineStatus: "completed", completedAt: "2026-09-07T17:47:29" }],
  };
  assert.equal(validateModelDetail(detail), detail);
  globalThis.window = { localStorage: { getItem: () => "token", removeItem: () => {} }, dispatchEvent: () => {} };
  globalThis.fetch = async () => ({ ok: true, json: async () => detail });
  assert.equal((await fetchModelDetail(model.modelId)).performance.rocAuc, .78);
  delete globalThis.fetch;
  delete globalThis.window;
});
