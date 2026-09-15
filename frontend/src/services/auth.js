export function readStoredUser() {
  const value = window.localStorage.getItem("caliper_auth_user");
  if (!value) return null;
  try {
    const user = JSON.parse(value);
    return typeof user.email === "string" && typeof user.role === "string" ? user : null;
  } catch {
    return null;
  }
}

export async function login(email, password) {
  const response = await fetch("/api/auth/login", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ email, password }),
  });
  if (!response.ok) {
    const error = new Error(response.status === 401 ? "Email or password is incorrect." : `Sign-in failed with status ${response.status}`);
    error.status = response.status;
    throw error;
  }
  const payload = await response.json();
  if (typeof payload.accessToken !== "string" || typeof payload.email !== "string" || typeof payload.role !== "string") throw new Error("The backend returned an invalid sign-in response.");
  const user = { email: payload.email, role: payload.role, expiresAt: payload.expiresAt };
  window.localStorage.setItem("caliper_access_token", payload.accessToken);
  window.localStorage.setItem("caliper_auth_user", JSON.stringify(user));
  return user;
}

export function logout() {
  window.localStorage.removeItem("caliper_access_token");
  window.localStorage.removeItem("caliper_auth_user");
}

export function validateProfile(payload) {
  if (typeof payload?.email !== "string" || !payload.email || typeof payload.role !== "string" || !payload.role || typeof payload.active !== "boolean") {
    throw new Error("The backend returned an invalid account profile.");
  }
  return payload;
}

export async function fetchProfile({ signal } = {}) {
  const token = window.localStorage.getItem("caliper_access_token");
  if (!token) throw new Error("Sign in to load your account profile.");
  const response = await fetch("/api/auth/me", { signal, headers: { Authorization: `Bearer ${token}` } });
  if (!response.ok) {
    if (response.status === 401) {
      logout();
      window.dispatchEvent(new Event("caliper:auth-expired"));
    }
    throw new Error(`Profile request failed with status ${response.status}`);
  }
  return validateProfile(await response.json());
}
