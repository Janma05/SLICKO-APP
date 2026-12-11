import type { Middleware } from "openapi-fetch";

export interface SlickoAuthStorage {
  getAccessToken: () => Promise<string | null> | string | null;
  getRefreshToken?: () => Promise<string | null> | string | null;
  setTokens?: (tokens: { access: string; refresh?: string }) => Promise<void> | void;
  onUnauthorized?: () => Promise<void> | void;
  getDeliveryPin?: () => Promise<string | null> | string | null;
}

/**
 * Injects JWT Bearer Authorization, X-Slicko-PinCode header, and automatically
 * refreshes expired access tokens once on HTTP 401.
 */
export function createSlickoAuthMiddleware(
  baseUrl: string,
  storage: SlickoAuthStorage
): Middleware {
  const retriedRequests = new WeakSet<Request>();

  return {
    async onRequest({ request }) {
      const accessToken = await storage.getAccessToken();
      if (accessToken) {
        request.headers.set("Authorization", `Bearer ${accessToken}`);
      }

      const pinCode = await storage.getDeliveryPin?.();
      if (pinCode) {
        request.headers.set("X-Slicko-PinCode", pinCode);
      }

      request.headers.set("Accept", "application/json");
      return request;
    },

    async onResponse({ request, response }) {
      if (response.status !== 401 || retriedRequests.has(request)) {
        return response;
      }

      const refreshToken = await storage.getRefreshToken?.();
      if (!refreshToken) {
        await storage.onUnauthorized?.();
        return response;
      }

      try {
        const refreshRes = await fetch(`${baseUrl.replace(/\/$/, "")}/api/v1/auth/token/refresh/`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ refresh: refreshToken }),
        });

        if (!refreshRes.ok) {
          await storage.onUnauthorized?.();
          return response;
        }

        const data = (await refreshRes.json()) as { access: string; refresh?: string };
        await storage.setTokens?.(data);

        const retryRequest = request.clone();
        retryRequest.headers.set("Authorization", `Bearer ${data.access}`);
        retriedRequests.add(retryRequest);
        return fetch(retryRequest);
      } catch {
        await storage.onUnauthorized?.();
        return response;
      }
    },
  };
}
