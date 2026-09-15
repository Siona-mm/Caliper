const severities = new Set(["critical", "warning", "info"]);
const statuses = new Set(["open", "acknowledged", "resolved"]);

function authenticatedHeaders() {
  const token = window.localStorage.getItem("caliper_access_token");
  if (!token) {
    const error = new Error("Sign in to load monitoring alerts from the backend.");
    error.status = 401;
    throw error;
  }
  return { Authorization: `Bearer ${token}` };
}

async function readResponse(response, label) {
  if (!response.ok) {
    if (response.status === 401) {
      window.localStorage.removeItem("caliper_access_token");
      window.localStorage.removeItem("caliper_auth_user");
      window.dispatchEvent(new Event("caliper:auth-expired"));
    }
    const error = new Error(`${label} failed with status ${response.status}`);
    error.status = response.status;
    throw error;
  }
  return response.json();
}

export function validateAlert(alert) {
  if (!Number.isInteger(alert?.alertId)
      || !severities.has(alert.severity)
      || typeof alert.title !== "string" || !alert.title
      || typeof alert.description !== "string" || !alert.description
      || !statuses.has(alert.status)
      || typeof alert.sourceType !== "string" || !alert.sourceType
      || typeof alert.detectedAt !== "string" || !alert.detectedAt) {
    throw new Error("The backend returned an invalid monitoring alert.");
  }
  return alert;
}

export function validateMonitoringOverview(payload) {
  const summary = payload?.summary;
  if (!summary || !["critical", "warning", "info"].every((key) => Number.isInteger(summary[key]) && summary[key] >= 0) || !Array.isArray(payload.alerts)) {
    throw new Error("The backend returned an invalid monitoring overview.");
  }
  payload.alerts.forEach(validateAlert);
  return payload;
}

export async function fetchMonitoringOverview({ severity, signal } = {}) {
  if (severity != null && severity !== "all" && !severities.has(severity)) throw new Error("Unknown alert severity filter");
  const query = severity && severity !== "all" ? `?severity=${encodeURIComponent(severity)}` : "";
  const response = await fetch(`/api/monitoring/alerts${query}`, { signal, headers: authenticatedHeaders() });
  return validateMonitoringOverview(await readResponse(response, "Monitoring request"));
}

export async function acknowledgeMonitoringAlert(alertId) {
  if (!Number.isInteger(alertId)) throw new Error("Invalid alert identifier");
  const response = await fetch(`/api/monitoring/alerts/${alertId}/acknowledge`, { method: "POST", headers: authenticatedHeaders() });
  return validateAlert(await readResponse(response, "Acknowledge request"));
}
