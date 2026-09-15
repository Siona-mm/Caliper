const reportTypes = new Set(["portfolio_summary", "model_performance"]);

function token() {
  const value = window.localStorage.getItem("caliper_access_token");
  if (!value) throw new Error("Sign in to load reports from the backend.");
  return value;
}

function handleUnauthorized(response) {
  if (response.status !== 401) return;
  window.localStorage.removeItem("caliper_access_token");
  window.localStorage.removeItem("caliper_auth_user");
  window.dispatchEvent(new Event("caliper:auth-expired"));
}

export function validateReport(report) {
  if (!Number.isInteger(report?.reportId) || report.reportId < 1
      || typeof report.reportName !== "string" || !report.reportName
      || !reportTypes.has(report.reportType)
      || report.schedule !== "on_demand"
      || typeof report.dateFrom !== "string" || typeof report.dateTo !== "string"
      || typeof report.lastGeneratedAt !== "string" || typeof report.generatedBy !== "string"
      || typeof report.fileName !== "string" || !report.fileName.endsWith(".pdf")) {
    throw new Error("The backend returned an invalid report record.");
  }
  return report;
}

export async function fetchReports({ signal } = {}) {
  const response = await fetch("/api/reports", { signal, headers: { Authorization: `Bearer ${token()}` } });
  handleUnauthorized(response);
  if (!response.ok) throw new Error(`Reports request failed with status ${response.status}`);
  const payload = await response.json();
  if (!Array.isArray(payload)) throw new Error("The backend returned an invalid report list.");
  payload.forEach(validateReport);
  return payload;
}

export async function createReport(values) {
  const response = await fetch("/api/reports", {
    method: "POST",
    headers: { Authorization: `Bearer ${token()}`, "Content-Type": "application/json" },
    body: JSON.stringify(values),
  });
  handleUnauthorized(response);
  if (!response.ok) throw new Error(`Report generation failed with status ${response.status}`);
  return validateReport(await response.json());
}

export async function rerunReport(reportId) {
  const response = await fetch(`/api/reports/${reportId}/rerun`, { method: "POST", headers: { Authorization: `Bearer ${token()}` } });
  handleUnauthorized(response);
  if (!response.ok) throw new Error(`Report re-run failed with status ${response.status}`);
  return validateReport(await response.json());
}

export async function downloadReport(report) {
  const response = await fetch(`/api/reports/${report.reportId}/download`, { headers: { Authorization: `Bearer ${token()}` } });
  handleUnauthorized(response);
  if (!response.ok) throw new Error(`Report download failed with status ${response.status}`);
  const pdf = await response.blob();
  if (pdf.type !== "application/pdf") throw new Error("The backend did not return a PDF report.");
  const url = URL.createObjectURL(pdf);
  const link = document.createElement("a");
  link.href = url; link.download = report.fileName; link.click(); URL.revokeObjectURL(url);
}
