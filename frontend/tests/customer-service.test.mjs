import assert from "node:assert/strict";
import test from "node:test";

import { fetchCustomerDetail, fetchCustomerPage, validateCustomerDetail, validateCustomerNavigation, validateCustomerPage } from "../src/services/customers.js";
import { customerDetailFixture, customerNavigationFixture, customerPageFixture } from "./fixtures.mjs";

test("accepts the paginated customer response contract", () => {
  assert.equal(validateCustomerPage(customerPageFixture), customerPageFixture);
});

test("rejects malformed customer rows", () => {
  const response = structuredClone(customerPageFixture);
  response.customers[0].age = null;
  assert.throws(() => validateCustomerPage(response), /invalid rows/);
});

test("requests server-side probability sorting and pagination", async () => {
  let requestedUrl;
  globalThis.window = { localStorage: { getItem: () => "token", removeItem: () => {} } };
  globalThis.fetch = async (url) => {
    requestedUrl = url;
    return { ok: true, json: async () => customerPageFixture };
  };

  await fetchCustomerPage({ page: 2, size: 10, sortDirection: "asc" });
  assert.match(requestedUrl, /page=2/);
  assert.match(requestedUrl, /size=10/);
  assert.match(requestedUrl, /sortBy=probability/);
  assert.match(requestedUrl, /sortDirection=asc/);

  delete globalThis.fetch;
  delete globalThis.window;
});

test("never substitutes customer rows when no backend session exists", async () => {
  let fetched = false;
  globalThis.window = { localStorage: { getItem: () => null } };
  globalThis.fetch = async () => { fetched = true; };

  await assert.rejects(fetchCustomerPage(), /Sign in to load customer data/);
  assert.equal(fetched, false);

  delete globalThis.fetch;
  delete globalThis.window;
});

test("accepts the complete customer detail and navigation contracts", () => {
  assert.equal(validateCustomerDetail(customerDetailFixture), customerDetailFixture);
  assert.equal(validateCustomerNavigation(customerNavigationFixture), customerNavigationFixture);
});

test("rejects missing customer detail fields and incomplete scenarios", () => {
  const missingPrediction = structuredClone(customerDetailFixture);
  missingPrediction.predictedDefault = null;
  assert.throws(() => validateCustomerDetail(missingPrediction), /missing required fields/);

  const incompleteScenarios = structuredClone(customerDetailFixture);
  incompleteScenarios.scenarios.pop();
  assert.throws(() => validateCustomerDetail(incompleteScenarios), /invalid scenario set/);
});

test("requests customer detail and actual adjacent IDs from the backend", async () => {
  const requestedUrls = [];
  globalThis.window = { localStorage: { getItem: () => "token", removeItem: () => {} } };
  globalThis.fetch = async (url) => {
    requestedUrls.push(url);
    return { ok: true, json: async () => url.endsWith("/navigation") ? customerNavigationFixture : customerDetailFixture };
  };

  const result = await fetchCustomerDetail(25054);
  assert.deepEqual(requestedUrls, ["/api/risk/customers/25054", "/api/risk/customers/25054/navigation"]);
  assert.equal(result.navigation.previousCustomerId, 25053);
  assert.equal(result.navigation.nextCustomerId, 25055);

  delete globalThis.fetch;
  delete globalThis.window;
});
