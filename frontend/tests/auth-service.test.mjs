import assert from "node:assert/strict";
import test from "node:test";

import { login, validateProfile } from "../src/services/auth.js";

test("signs in through the backend and stores only the returned session", async () => {
  const stored = new Map();
  let request;
  globalThis.window = { localStorage: { getItem: (key) => stored.get(key) ?? null, setItem: (key, value) => stored.set(key, value), removeItem: (key) => stored.delete(key) } };
  globalThis.fetch = async (url, options) => {
    request = { url, options };
    return { ok: true, json: async () => ({ accessToken: "backend-token", expiresAt: "2026-01-01T01:00:00Z", email: "user@example.com", role: "Analyst" }) };
  };

  const user = await login("user@example.com", "secret");
  assert.equal(request.url, "/api/auth/login");
  assert.deepEqual(JSON.parse(request.options.body), { email: "user@example.com", password: "secret" });
  assert.equal(stored.get("caliper_access_token"), "backend-token");
  assert.equal(user.email, "user@example.com");

  delete globalThis.fetch;
  delete globalThis.window;
});

test("accepts only a complete backend account profile", () => {
  const profile = { email: "analyst@caliper.local", role: "ANALYST", active: true };
  assert.equal(validateProfile(profile), profile);
  assert.throws(() => validateProfile({ email: profile.email, role: profile.role }), /invalid account profile/);
});
