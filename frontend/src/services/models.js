const statuses = new Set(["Active", "Shadow", "Retired"]);

export function validateModelSummary(model) {
  if (typeof model?.modelId !== "string" || !model.modelId
      || typeof model.modelName !== "string" || !model.modelName
      || typeof model.version !== "string" || !model.version
      || !statuses.has(model.status)
      || !Number.isFinite(model.auc)
      || (model.ksStatistic != null && !Number.isFinite(model.ksStatistic))
      || typeof model.lastValidatedAt !== "string" || !model.lastValidatedAt
      || (model.populationStabilityIndex != null && !Number.isFinite(model.populationStabilityIndex))) {
    throw new Error("The backend returned an invalid model summary.");
  }
  return model;
}

export function validateModelSummaries(payload) {
  if (!Array.isArray(payload)) throw new Error("The backend returned an invalid model list.");
  payload.forEach(validateModelSummary);
  return payload;
}

export async function fetchModelSummaries({ signal } = {}) {
  const token = window.localStorage.getItem("caliper_access_token");
  if (!token) {
    const error = new Error("Sign in to load model governance data from the backend.");
    error.status = 401;
    throw error;
  }
  const response = await fetch("/api/models", { signal, headers: { Authorization: `Bearer ${token}` } });
  if (!response.ok) {
    if (response.status === 401) {
      window.localStorage.removeItem("caliper_access_token");
      window.localStorage.removeItem("caliper_auth_user");
      window.dispatchEvent(new Event("caliper:auth-expired"));
    }
    const error = new Error(`Models request failed with status ${response.status}`);
    error.status = response.status;
    throw error;
  }
  return validateModelSummaries(await response.json());
}

export function validateModelDetail(payload) {
  validateModelSummary(payload?.summary);
  const performanceFields = ["rocAuc", "averagePrecision", "accuracy", "precision", "recall", "f1", "decisionThreshold", "crossValidatedRocAuc", "crossValidatedRocAucStd", "brierScore", "expectedCalibrationError"];
  if (!payload.performance || performanceFields.some((field) => !Number.isFinite(payload.performance[field]))
      || !Array.isArray(payload.calibration) || payload.calibration.some((point) => !Number.isInteger(point?.binIndex) || !Number.isInteger(point.sampleCount) || !Number.isFinite(point.meanPredictedProbability) || !Number.isFinite(point.actualDefaultRate))
      || !Array.isArray(payload.featureImportance) || payload.featureImportance.some((feature) => typeof feature?.feature !== "string" || !feature.feature || !Number.isFinite(feature.importance))
      || !Array.isArray(payload.versions) || payload.versions.some((version) => typeof version?.version !== "string" || !version.version || typeof version.pipelineModelName !== "string" || typeof version.pipelineStatus !== "string" || typeof version.completedAt !== "string")) {
    throw new Error("The backend returned an invalid model detail.");
  }
  return payload;
}

export async function fetchModelDetail(modelId, { signal } = {}) {
  if (typeof modelId !== "string" || !modelId) throw new Error("Invalid model identifier");
  const token = window.localStorage.getItem("caliper_access_token");
  if (!token) throw new Error("Sign in to load model details from the backend.");
  const response = await fetch(`/api/models/${encodeURIComponent(modelId)}`, { signal, headers: { Authorization: `Bearer ${token}` } });
  if (!response.ok) {
    if (response.status === 401) {
      window.localStorage.removeItem("caliper_access_token");
      window.localStorage.removeItem("caliper_auth_user");
      window.dispatchEvent(new Event("caliper:auth-expired"));
    }
    const error = new Error(response.status === 404 ? "Model not found." : `Model detail request failed with status ${response.status}`);
    error.status = response.status;
    throw error;
  }
  return validateModelDetail(await response.json());
}
