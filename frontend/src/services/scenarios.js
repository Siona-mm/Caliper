const expectedScenarioIds = new Set(["current_macro", "baseline", "recovery", "mild_stress", "severe_stress"]);

function clearExpiredSession() {
  window.localStorage.removeItem("caliper_access_token");
  window.localStorage.removeItem("caliper_auth_user");
  window.dispatchEvent(new Event("caliper:auth-expired"));
}

export function validateScenarioList(payload) {
  const valid = Array.isArray(payload)
    && expectedScenarioIds.size === payload.filter((scenario) => expectedScenarioIds.has(scenario?.scenario)).length
    && expectedScenarioIds.size === new Set(payload.filter((scenario) => expectedScenarioIds.has(scenario?.scenario)).map((scenario) => scenario.scenario)).size
    && payload.every((scenario) => typeof scenario?.scenario === "string"
      && typeof scenario.scenarioName === "string"
      && scenario.scenarioName.trim().length > 0
      && ["system_default", "custom"].includes(scenario.scenarioType)
      && Number.isFinite(scenario.macroMultiplier)
      && Number.isFinite(scenario.avgDefaultProbability)
      && ["approveCount", "reviewCount", "rejectCount"].every((field) => Number.isInteger(scenario[field]) && scenario[field] >= 0)
      && typeof scenario.calculationPending === "boolean"
      && (scenario.lastModifiedAt == null || typeof scenario.lastModifiedAt === "string"));

  if (!valid) throw new Error("Scenario response is missing the five required System Defaults or contains invalid values");
  return payload;
}

async function authenticatedRequest(path, options = {}) {
  const token = window.localStorage.getItem("caliper_access_token");
  if (!token) {
    const error = new Error("Sign in to load macro scenarios from the backend.");
    error.status = 401;
    throw error;
  }
  const response = await fetch(path, { ...options, headers: { ...options.headers, Authorization: `Bearer ${token}` } });
  if (!response.ok) {
    if (response.status === 401) clearExpiredSession();
    const error = new Error(`Macro scenario request failed with status ${response.status}`);
    error.status = response.status;
    throw error;
  }
  if (response.status === 204) return null;
  return response.json();
}

export async function fetchScenarioList({ signal } = {}) {
  return validateScenarioList(await authenticatedRequest("/api/risk/macro/scenarios", { signal }));
}

export async function fetchScenarioEditor(id, { signal } = {}) {
  const payload = await authenticatedRequest(`/api/risk/macro/scenarios/custom/${encodeURIComponent(id)}`, { signal });
  if (!Number.isInteger(payload.scenarioId) || payload.scenarioType !== "custom") throw new Error("The backend returned an invalid custom scenario");
  return payload;
}

export async function fetchScenarioEditorOptions({ signal } = {}) {
  const snapshot = await authenticatedRequest("/api/risk/macro/snapshot", { signal });
  if (typeof snapshot.macroRegime !== "string" || !snapshot.macroRegime) throw new Error("The backend returned no macro regime options");
  return [snapshot.macroRegime];
}

export async function saveScenario(id, values) {
  const path = id == null ? "/api/risk/macro/scenarios/custom" : `/api/risk/macro/scenarios/custom/${encodeURIComponent(id)}`;
  return authenticatedRequest(path, { method: id == null ? "POST" : "PUT", headers: { "Content-Type": "application/json" }, body: JSON.stringify(values) });
}

export async function duplicateScenario(id) {
  const payload = await authenticatedRequest(`/api/risk/macro/scenarios/custom/${encodeURIComponent(id)}/duplicate`, { method: "POST" });
  if (!Number.isInteger(payload?.scenarioId) || payload.scenarioType !== "custom") throw new Error("The backend returned an invalid duplicated scenario");
  return payload;
}

export async function archiveScenario(id) {
  return authenticatedRequest(`/api/risk/macro/scenarios/custom/${encodeURIComponent(id)}`, { method: "DELETE" });
}

export async function previewScenario(values, { signal } = {}) {
  const payload = await authenticatedRequest("/api/risk/macro/scenarios/custom/preview", {
    method: "POST",
    signal,
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(values),
  });
  const numericFields = ["macroScore", "macroMultiplier", "avgDefaultProbability", "totalCustomers", "approveCount", "reviewCount", "rejectCount", "approveDeltaPp", "reviewDeltaPp", "rejectDeltaPp"];
  if (!numericFields.every((field) => Number.isFinite(payload[field]))) throw new Error("The backend returned an invalid scenario preview");
  return payload;
}
