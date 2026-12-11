"use client";

export interface RegisteredWebAccount {
  id: number;
  fullName: string;
  email: string;
  phone: string;
  saltBase64: string;
  passwordHashBase64: string;
  createdAtEpochMs: number;
}

export type WebAuthResult =
  | { ok: true; account: RegisteredWebAccount }
  | {
      ok: false;
      error: string;
      suggestSignIn?: boolean;
      suggestCreateAccount?: boolean;
    };

const VAULT_KEY = "slicko_web_account_vault_v1";
const SESSION_KEY = "slicko_web_active_session_v1";
const ONBOARDING_KEY = "slicko_web_onboarding_done_v1";
const PBKDF2_ITERATIONS = 120_000;

export function getFirstName(fullName?: string | null): string {
  const clean = (fullName ?? "").trim();
  if (!clean) return "Shopper";
  return clean.split(/\s+/)[0] || "Shopper";
}

export function getInitials(fullName?: string | null): string {
  const parts = (fullName ?? "")
    .trim()
    .split(/\s+/)
    .filter(Boolean);
  if (parts.length === 0) return "SL";
  return parts
    .slice(0, 2)
    .map((p) => p[0]?.toUpperCase() ?? "")
    .join("");
}

export function getDefaultUpiHandle(fullName?: string | null): string {
  const base = getFirstName(fullName)
    .toLowerCase()
    .replace(/[^a-z0-9]/g, "");
  return `${base || "shopper"}@okhdfcbank`;
}

export function getReferralCode(fullName?: string | null): string {
  const base = getFirstName(fullName)
    .toUpperCase()
    .replace(/[^A-Z0-9]/g, "");
  return `SLICKO-${base || "PRIME"}250`;
}

export function normalizeIndianPhone(raw: string): string | null {
  const digitsOnly = raw.replace(/\D/g, "");
  const tenDigits =
    digitsOnly.length === 12 && digitsOnly.startsWith("91")
      ? digitsOnly.slice(2)
      : digitsOnly.length === 11 && digitsOnly.startsWith("0")
        ? digitsOnly.slice(1)
        : digitsOnly;
  if (!/^[6-9]\d{9}$/.test(tenDigits)) return null;
  return `+91 ${tenDigits.slice(0, 5)} ${tenDigits.slice(5)}`;
}

function bytesToBase64(bytes: Uint8Array): string {
  let binary = "";
  for (let i = 0; i < bytes.length; i++) {
    binary += String.fromCharCode(bytes[i]);
  }
  return btoa(binary);
}

function base64ToBytes(b64: string): Uint8Array {
  const binary = atob(b64);
  const out = new Uint8Array(binary.length);
  for (let i = 0; i < binary.length; i++) {
    out[i] = binary.charCodeAt(i);
  }
  return out;
}

function constantTimeEquals(a: Uint8Array, b: Uint8Array): boolean {
  if (a.length !== b.length) return false;
  let diff = 0;
  for (let i = 0; i < a.length; i++) {
    diff |= a[i] ^ b[i];
  }
  return diff === 0;
}

async function derivePasswordHash(
  password: string,
  salt: Uint8Array
): Promise<Uint8Array> {
  if (typeof window !== "undefined" && window.crypto?.subtle) {
    const encoder = new TextEncoder();
    const keyMaterial = await window.crypto.subtle.importKey(
      "raw",
      encoder.encode(password),
      "PBKDF2",
      false,
      ["deriveBits"]
    );
    const derived = await window.crypto.subtle.deriveBits(
      {
        name: "PBKDF2",
        salt: salt as unknown as BufferSource,
        iterations: PBKDF2_ITERATIONS,
        hash: "SHA-256",
      },
      keyMaterial,
      256
    );
    return new Uint8Array(derived);
  }

  // Fallback deterministic mixing only if Web Crypto is unavailable in non-secure test host
  const encoder = new TextEncoder();
  const pwBytes = encoder.encode(password);
  const out = new Uint8Array(32);
  for (let i = 0; i < 32; i++) {
    out[i] =
      (pwBytes[i % Math.max(1, pwBytes.length)] ^
        salt[i % Math.max(1, salt.length)] ^
        ((i * 31 + 17) & 0xff)) &
      0xff;
  }
  return out;
}

function readVault(): RegisteredWebAccount[] {
  if (typeof window === "undefined") return [];
  try {
    const raw = window.localStorage.getItem(VAULT_KEY);
    if (!raw) return [];
    const parsed = JSON.parse(raw);
    if (!Array.isArray(parsed)) return [];
    return parsed.filter(
      (item): item is RegisteredWebAccount =>
        item &&
        typeof item.email === "string" &&
        typeof item.fullName === "string" &&
        typeof item.passwordHashBase64 === "string" &&
        typeof item.saltBase64 === "string"
    );
  } catch {
    return [];
  }
}

function writeVault(accounts: RegisteredWebAccount[]): void {
  if (typeof window === "undefined") return;
  try {
    window.localStorage.setItem(VAULT_KEY, JSON.stringify(accounts));
  } catch {
    // Ignore storage quota restrictions
  }
}

export function hasRegisteredWebAccounts(): boolean {
  return readVault().length > 0;
}

export function hasCompletedWebOnboarding(): boolean {
  if (typeof window === "undefined") return false;
  try {
    return window.localStorage.getItem(ONBOARDING_KEY) === "true";
  } catch {
    return false;
  }
}

export function setWebOnboardingCompleted(completed: boolean): void {
  if (typeof window === "undefined") return;
  try {
    window.localStorage.setItem(ONBOARDING_KEY, completed ? "true" : "false");
  } catch {
    // Ignore
  }
}

export function getActiveWebSessionAccount(): RegisteredWebAccount | null {
  if (typeof window === "undefined") return null;
  try {
    // Clean any legacy demo token from previous builds
    const legacyToken = window.localStorage.getItem("slicko_access_token") ?? "";
    if (legacyToken.startsWith("demo_")) {
      window.localStorage.removeItem("slicko_access_token");
      window.localStorage.removeItem("slicko_refresh_token");
      window.localStorage.removeItem(SESSION_KEY);
      return null;
    }
    const activeEmail = window.localStorage.getItem(SESSION_KEY);
    if (!activeEmail) return null;
    const accounts = readVault();
    return (
      accounts.find(
        (acc) => acc.email.toLowerCase() === activeEmail.trim().toLowerCase()
      ) ?? null
    );
  } catch {
    return null;
  }
}

export function setActiveWebSessionEmail(email: string | null): void {
  if (typeof window === "undefined") return;
  try {
    if (email) {
      window.localStorage.setItem(SESSION_KEY, email.trim().toLowerCase());
    } else {
      window.localStorage.removeItem(SESSION_KEY);
    }
  } catch {
    // Ignore
  }
}

export async function registerWebAccount(input: {
  fullName: string;
  email: string;
  phone: string;
  password: string;
  confirmPassword: string;
}): Promise<WebAuthResult> {
  const cleanName = input.fullName.trim().replace(/\s+/g, " ");
  if (cleanName.length < 2) {
    return { ok: false, error: "Please enter your full name (at least 2 characters)." };
  }

  const cleanEmail = input.email.trim().toLowerCase();
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(cleanEmail)) {
    return { ok: false, error: "Please enter a valid email address." };
  }

  const formattedPhone = normalizeIndianPhone(input.phone);
  if (!formattedPhone) {
    return {
      ok: false,
      error: "Please enter a valid 10-digit Indian mobile number.",
    };
  }

  if (input.password.length < 6) {
    return {
      ok: false,
      error: "Password must be at least 6 characters long.",
    };
  }

  if (input.password !== input.confirmPassword) {
    return {
      ok: false,
      error: "Passwords do not match. Please re-enter to confirm.",
    };
  }

  const existing = readVault();
  if (existing.some((acc) => acc.email.toLowerCase() === cleanEmail)) {
    return {
      ok: false,
      error: "An account with this email already exists. Please sign in instead.",
      suggestSignIn: true,
    };
  }

  const salt = new Uint8Array(16);
  if (typeof window !== "undefined" && window.crypto?.getRandomValues) {
    window.crypto.getRandomValues(salt);
  } else {
    for (let i = 0; i < salt.length; i++) {
      salt[i] = Math.floor(Math.random() * 256);
    }
  }

  const hash = await derivePasswordHash(input.password, salt);
  const newAccount: RegisteredWebAccount = {
    id: Math.floor(1000 + Math.random() * 900_000),
    fullName: cleanName,
    email: cleanEmail,
    phone: formattedPhone,
    saltBase64: bytesToBase64(salt),
    passwordHashBase64: bytesToBase64(hash),
    createdAtEpochMs: Date.now(),
  };

  writeVault([...existing, newAccount]);
  setActiveWebSessionEmail(newAccount.email);
  setWebOnboardingCompleted(true);
  return { ok: true, account: newAccount };
}

export async function authenticateWebAccount(
  email: string,
  password: string
): Promise<WebAuthResult> {
  const cleanEmail = email.trim().toLowerCase();
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(cleanEmail)) {
    return { ok: false, error: "Please enter a valid email address." };
  }
  if (!password) {
    return { ok: false, error: "Please enter your password." };
  }

  const accounts = readVault();
  const match = accounts.find((acc) => acc.email.toLowerCase() === cleanEmail);
  if (!match) {
    return {
      ok: false,
      error: "No Slicko account found for this email. Create an account to get started.",
      suggestCreateAccount: true,
    };
  }

  const salt = base64ToBytes(match.saltBase64);
  const expected = base64ToBytes(match.passwordHashBase64);
  const actual = await derivePasswordHash(password, salt);
  if (!constantTimeEquals(expected, actual)) {
    return {
      ok: false,
      error: "Incorrect password. Please check your password and try again.",
    };
  }

  setActiveWebSessionEmail(match.email);
  setWebOnboardingCompleted(true);
  return { ok: true, account: match };
}
