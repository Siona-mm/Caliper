import { isValidCustomerRow } from "./dashboard.js";

const expectedCustomerScenarios = new Set(["baseline", "recovery", "mild_stress", "severe_stress"]);

function authenticatedHeaders() {
  const token = window.localStorage.getItem("caliper_access_token");
  if (!token) {
    const error = new Error("Sign in to load customer data from the backend.");
    error.status = 401;
    throw error;
  }
  return { Authorization: `Bearer ${token}` };
}

async function readAuthenticatedJson(url, signal) {
  const response = await fetch(url, { signal, headers: authenticatedHeaders() });
  if (!response.ok) {
    if (response.status === 401) {
      window.localStorage.removeItem("caliper_access_token");
      window.localStorage.removeItem("caliper_auth_user");
      window.dispatchEvent(new Event("caliper:auth-expired"));
    }
    const error = new Error(`Customer request failed with status ${response.status}`);
    error.status = response.status;
    throw error;
  }
  return response.json();
}

export function validateCustomerPage(payload) {
  if (!payload || !Array.isArray(payload.customers) || !payload.customers.every(isValidCustomerRow)) throw new Error("Customer response has invalid rows");
  for (const field of ["page", "size", "totalCustomers", "totalPages"]) {
    if (!Number.isInteger(payload[field]) || payload[field] < 0) throw new Error(`Customer response has an invalid ${field}`);
  }
  return payload;
}

export function validateCustomerDetail(payload) {
  const numericFields = ["customerId", "limitBalance", "sex", "education", "marriage", "age", "actualDefaultNextMonth", "predictedDefault", "baseDefaultProbability", "macroScore", "macroMultiplier", "macroAdjustedDefaultProbability", "macroPdChange"];
  const stringFields = ["baseRiskBand", "baseRecommendation", "macroSnapshotDate", "macroRegime", "macroAdjustedRiskBand", "macroAdjustedRecommendation"];
  if (!payload || numericFields.some((field) => !Number.isFinite(payload[field])) || stringFields.some((field) => typeof payload[field] !== "string" || !payload[field])) throw new Error("Customer detail response is missing required fields");
  if (!Array.isArray(payload.scenarios) || payload.scenarios.length !== expectedCustomerScenarios.size || new Set(payload.scenarios.map((scenario) => scenario?.scenario)).size !== expectedCustomerScenarios.size || payload.scenarios.some((scenario) => !expectedCustomerScenarios.has(scenario?.scenario) || !Number.isFinite(scenario.defaultProbability) || !Number.isFinite(scenario.pdChange) || typeof scenario.riskBand !== "string" || typeof scenario.recommendation !== "string")) throw new Error("Customer detail response has an invalid scenario set");
  return payload;
}

export function validateCustomerNavigation(payload) {
  const validId = (value) => value === null || (Number.isInteger(value) && value > 0);
  if (!payload || !validId(payload.previousCustomerId) || !validId(payload.nextCustomerId)) throw new Error("Customer navigation response is invalid");
  return payload;
}

export async function fetchCustomerPage({ page = 0, size = 10, sortDirection = "desc", signal } = {}) {
  const parameters = new URLSearchParams({ page: String(page), size: String(size), sortBy: "probability", sortDirection });
  return validateCustomerPage(await readAuthenticatedJson(`/api/risk/customers?${parameters}`, signal));
}

export async function fetchCustomerDetail(customerId, { signal } = {}) {
  if (!Number.isInteger(customerId) || customerId <= 0) throw new Error("Customer ID must be a positive integer");
  const [detail, navigation] = await Promise.all([
    readAuthenticatedJson(`/api/risk/customers/${customerId}`, signal),
    readAuthenticatedJson(`/api/risk/customers/${customerId}/navigation`, signal),
  ]);
  return { detail: validateCustomerDetail(detail), navigation: validateCustomerNavigation(navigation) };
}
