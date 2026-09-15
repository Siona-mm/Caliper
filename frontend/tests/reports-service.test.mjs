import test from "node:test";
import assert from "node:assert/strict";
import { readFile } from "node:fs/promises";

const source = await readFile(new URL("../src/services/reports.js", import.meta.url), "utf8");

test("reports service is authenticated and never falls back to bundled report data", () => {
  assert.match(source, /Authorization: `Bearer \$\{token\(\)\}`/);
  assert.match(source, /\/api\/reports/);
  assert.doesNotMatch(source, /fallback|mockReports|sampleReports/i);
});

test("reports service enforces PDF-only on-demand records", () => {
  assert.match(source, /report\.schedule !== "on_demand"/);
  assert.match(source, /endsWith\("\.pdf"\)/);
  assert.match(source, /pdf\.type !== "application\/pdf"/);
});
