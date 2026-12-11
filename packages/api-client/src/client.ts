import createClient, { type Client } from "openapi-fetch";
import type { paths } from "./generated/schema";
import { createSlickoAuthMiddleware, type SlickoAuthStorage } from "./middleware";

export type SlickoOpenApiClient = Client<paths>;

export interface SlickoClientConfig {
  baseUrl?: string;
  auth?: SlickoAuthStorage;
  headers?: Record<string, string>;
}

export const DEFAULT_WEB_API_URL = "http://localhost:8000";
export const DEFAULT_ANDROID_EMULATOR_API_URL = "http://10.0.2.2:8000";

export function createSlickoApiClient(config: SlickoClientConfig = {}): SlickoOpenApiClient {
  const baseUrl = (config.baseUrl ?? DEFAULT_WEB_API_URL).replace(/\/$/, "");

  const client = createClient<paths>({
    baseUrl,
    headers: {
      "Content-Type": "application/json",
      ...config.headers,
    },
  });

  if (config.auth) {
    client.use(createSlickoAuthMiddleware(baseUrl, config.auth));
  }

  return client;
}
