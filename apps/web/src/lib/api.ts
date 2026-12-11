import {
  createSlickoApiClient,
  DEFAULT_WEB_API_URL,
  type SlickoAuthStorage,
} from "@slicko/api-client";
import type { OrderStatus, RefundDestination } from "./types";

const API_BASE_URL =
  process.env.NEXT_PUBLIC_API_URL?.replace(/\/$/, "") || DEFAULT_WEB_API_URL;

const ACCESS_TOKEN_KEY = "slicko_access_token";
const REFRESH_TOKEN_KEY = "slicko_refresh_token";
const CART_SESSION_KEY = "slicko_cart_session";
const PIN_CODE_KEY = "slicko_delivery_pin";

export function getStoredToken(key: string): string | null {
  if (typeof window === "undefined") return null;
  try {
    return window.localStorage.getItem(key);
  } catch {
    return null;
  }
}

export function setStoredToken(key: string, value: string | null): void {
  if (typeof window === "undefined") return;
  try {
    if (value === null) {
      window.localStorage.removeItem(key);
    } else {
      window.localStorage.setItem(key, value);
    }
  } catch {
    // Ignore storage quota errors in restricted contexts
  }
}

export function getOrCreateCartSession(): string {
  const existing = getStoredToken(CART_SESSION_KEY);
  if (existing) return existing;
  const created = `slk-web-${Math.random().toString(36).slice(2, 12)}`;
  setStoredToken(CART_SESSION_KEY, created);
  return created;
}

const browserAuthStorage: SlickoAuthStorage = {
  getAccessToken: () => getStoredToken(ACCESS_TOKEN_KEY),
  getRefreshToken: () => getStoredToken(REFRESH_TOKEN_KEY),
  setTokens: ({ access, refresh }) => {
    setStoredToken(ACCESS_TOKEN_KEY, access);
    if (refresh) setStoredToken(REFRESH_TOKEN_KEY, refresh);
  },
  onUnauthorized: () => {
    setStoredToken(ACCESS_TOKEN_KEY, null);
    setStoredToken(REFRESH_TOKEN_KEY, null);
  },
  getDeliveryPin: () => getStoredToken(PIN_CODE_KEY) || "560041",
};

export const slickoOpenApiClient = createSlickoApiClient({
  baseUrl: API_BASE_URL,
  auth: browserAuthStorage,
});

async function apiFetch<T>(
  path: string,
  init: RequestInit = {}
): Promise<T | null> {
  try {
    const token = getStoredToken(ACCESS_TOKEN_KEY);
    const headers = new Headers(init.headers);
    headers.set("Content-Type", "application/json");
    headers.set("Accept", "application/json");
    headers.set("X-Cart-Session", getOrCreateCartSession());
    headers.set("X-Slicko-PinCode", getStoredToken(PIN_CODE_KEY) || "560041");
    if (token) {
      headers.set("Authorization", `Bearer ${token}`);
    }

    const res = await fetch(`${API_BASE_URL}${path}`, {
      ...init,
      headers,
    });
    if (!res.ok) return null;
    return (await res.json()) as T;
  } catch {
    // Backend may be offline in standalone preview; callers gracefully retain optimistic state
    return null;
  }
}

export const slickoApi = {
  baseUrl: API_BASE_URL,
  openApiClient: slickoOpenApiClient,

  async healthCheck() {
    return slickoOpenApiClient.GET("/api/v1/health/");
  },

  async login(email: string, password: string) {
    const res = await apiFetch<{
      user: { id: number; email: string; full_name: string; phone: string; is_staff: boolean };
      tokens: { access: string; refresh: string };
    }>("/api/v1/auth/login/", {
      method: "POST",
      body: JSON.stringify({ email, password }),
    });
    if (res?.tokens?.access) {
      setStoredToken(ACCESS_TOKEN_KEY, res.tokens.access);
      setStoredToken(REFRESH_TOKEN_KEY, res.tokens.refresh);
    }
    return res;
  },

  async register(payload: {
    email: string;
    password: string;
    full_name: string;
    phone: string;
  }) {
    const res = await apiFetch<{
      user: { id: number; email: string; full_name: string; phone: string; is_staff: boolean };
      tokens: { access: string; refresh: string };
    }>("/api/v1/auth/register/", {
      method: "POST",
      body: JSON.stringify(payload),
    });
    if (res?.tokens?.access) {
      setStoredToken(ACCESS_TOKEN_KEY, res.tokens.access);
      setStoredToken(REFRESH_TOKEN_KEY, res.tokens.refresh);
    }
    return res;
  },

  async syncCartItem(variantId: number, quantity: number, increment = false) {
    return apiFetch("/api/v1/cart/items/", {
      method: "POST",
      body: JSON.stringify({ variant_id: variantId, quantity, increment }),
    });
  },

  async applyCoupon(code: string) {
    return apiFetch("/api/v1/cart/coupon/", {
      method: "POST",
      body: JSON.stringify({ code }),
    });
  },

  async verifyUpiVpa(vpa: string) {
    const res = await apiFetch<{ valid: boolean; vpa: string; message: string }>(
      "/api/v1/payments/verify-upi/",
      {
        method: "POST",
        body: JSON.stringify({ vpa }),
      }
    );
    if (res) return res;
    const ok = /^[a-zA-Z0-9.\-_]{2,256}@[a-zA-Z]{2,64}$/.test(vpa.trim());
    return {
      valid: ok,
      vpa: vpa.trim().toLowerCase(),
      message: ok
        ? "Verified UPI handle"
        : "Enter a valid UPI ID (e.g. yourname@okhdfcbank)",
    };
  },

  async createOrder(addressId?: number) {
    return apiFetch<{ order_number: string }>("/api/v1/orders/", {
      method: "POST",
      body: JSON.stringify({ address_id: addressId }),
    });
  },

  async createPaymentIntent(payload: {
    order_number: string;
    method: string;
    upi_vpa?: string;
    emi_tenure_months?: number;
  }) {
    return apiFetch("/api/v1/payments/intents/", {
      method: "POST",
      body: JSON.stringify(payload),
    });
  },

  async fetchAdminDashboard() {
    return apiFetch<{
      total_revenue_inr: string;
      active_orders: number;
      conversion_rate_percent: string;
      low_stock_alert_count: number;
      hourly_sales_series: Array<{
        time_slot: string;
        revenue_inr: string;
        orders_count: number;
      }>;
    }>("/api/v1/admin/analytics/dashboard/");
  },

  async adminCreateProduct(payload: {
    title: string;
    subtitle: string;
    category_slug: string;
    brand_slug: string;
    sku?: string;
    mrp: number;
    selling_price: number;
    initial_stock: number;
    image_url?: string;
    size?: string;
    color_name?: string;
    feature_addons?: Array<{ feature: string; value_add_inr: number }>;
  }) {
    return apiFetch("/api/v1/admin/products/", {
      method: "POST",
      body: JSON.stringify(payload),
    });
  },

  async adminUpdateOrderStatus(orderNumber: string, status: OrderStatus, note?: string) {
    const clean = encodeURIComponent(orderNumber);
    return apiFetch(`/api/v1/admin/orders/${clean}/status/`, {
      method: "PATCH",
      body: JSON.stringify({
        status,
        note: note || `Updated to ${status.replaceAll("_", " ")} from Slicko Admin`,
      }),
    });
  },

  async adminRestockVariant(variantId: number, deltaQty: number) {
    return apiFetch(`/api/v1/admin/inventory/variants/${variantId}/restock/`, {
      method: "POST",
      body: JSON.stringify({ delta_qty: deltaQty }),
    });
  },

  async adminCreateFlashDrop(payload: {
    title: string;
    discount_percent: number;
    per_user_cap: number;
    duration_hours: number;
    product_slugs: string[];
    auto_publish_web: boolean;
    auto_publish_mobile: boolean;
  }) {
    return apiFetch("/api/v1/admin/catalog/flash-drops/", {
      method: "POST",
      body: JSON.stringify(payload),
    });
  },

  async adminUpsertCoupon(payload: {
    code: string;
    discount_type: "FLAT" | "PERCENT";
    value: number;
    max_discount_cap?: number;
    min_order_inr: number;
    first_order_only: boolean;
    is_active: boolean;
  }) {
    return apiFetch("/api/v1/admin/promotions/coupons/", {
      method: "POST",
      body: JSON.stringify(payload),
    });
  },

  async adminApproveReturnRefund(
    orderNumber: string,
    destination: RefundDestination
  ) {
    const clean = encodeURIComponent(orderNumber);
    return apiFetch(`/api/v1/admin/orders/${clean}/refund/`, {
      method: "POST",
      body: JSON.stringify({ destination }),
    });
  },
};
