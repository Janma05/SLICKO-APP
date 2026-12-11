/**
 * Initial OpenAPI 3.1 typed contract for Slicko Commerce API.
 * Regenerate against a running Django instance via:
 *   pnpm --filter @slicko/api-client generate
 */

export interface paths {
  "/api/v1/health/": {
    get: {
      responses: {
        200: {
          content: {
            "application/json": components["schemas"]["HealthResponse"];
          };
        };
      };
    };
  };
  "/api/v1/auth/token/": {
    post: {
      requestBody: {
        content: {
          "application/json": components["schemas"]["TokenObtainPairRequest"];
        };
      };
      responses: {
        200: {
          content: {
            "application/json": components["schemas"]["TokenObtainPairResponse"];
          };
        };
      };
    };
  };
  "/api/v1/auth/token/refresh/": {
    post: {
      requestBody: {
        content: {
          "application/json": { refresh: string };
        };
      };
      responses: {
        200: {
          content: {
            "application/json": { access: string; refresh?: string };
          };
        };
      };
    };
  };
  "/api/v1/catalog/products/": {
    get: {
      parameters?: {
        query?: {
          search?: string;
          category?: string;
          brand?: string;
          min_price?: number;
          max_price?: number;
          ordering?: string;
          page?: number;
        };
      };
      responses: {
        200: {
          content: {
            "application/json": components["schemas"]["PaginatedProductList"];
          };
        };
      };
    };
  };
  "/api/v1/catalog/products/{slug}/": {
    get: {
      parameters: {
        path: {
          slug: string;
        };
      };
      responses: {
        200: {
          content: {
            "application/json": components["schemas"]["ProductDetail"];
          };
        };
      };
    };
  };
  "/api/v1/orders/": {
    get: {
      responses: {
        200: {
          content: {
            "application/json": components["schemas"]["Order"][];
          };
        };
      };
    };
    post: {
      requestBody: {
        content: {
          "application/json": components["schemas"]["CreateOrderRequest"];
        };
      };
      responses: {
        201: {
          content: {
            "application/json": components["schemas"]["Order"];
          };
        };
      };
    };
  };
  "/api/v1/orders/{order_number}/track/": {
    get: {
      parameters: {
        path: {
          order_number: string;
        };
      };
      responses: {
        200: {
          content: {
            "application/json": components["schemas"]["OrderTracking"];
          };
        };
      };
    };
  };
}

export interface components {
  schemas: {
    HealthResponse: {
      status: string;
      service: string;
      version: string;
      region: string;
    };
    TokenObtainPairRequest: {
      username: string;
      password: string;
    };
    TokenObtainPairResponse: {
      access: string;
      refresh: string;
    };
    ProductSummary: {
      slug: string;
      title: string;
      brand: string;
      category: string;
      price_inr: number;
      mrp_inr: number;
      rating: number;
      review_count: number;
      stock_status: "IN_STOCK" | "ONLY_1_LEFT" | "OUT_OF_STOCK";
      thumbnail_url: string;
    };
    ProductDetail: components["schemas"]["ProductSummary"] & {
      description: string;
      sizes: string[];
      colors: { name: string; hex: string }[];
      specifications: Record<string, string>;
      gallery_urls: string[];
    };
    PaginatedProductList: {
      count: number;
      next: string | null;
      previous: string | null;
      results: components["schemas"]["ProductSummary"][];
    };
    CreateOrderRequest: {
      address_id: string;
      payment_method: "UPI" | "CARD" | "NET_BANKING" | "WALLETS" | "COD" | "EMI";
      delivery_speed: "STANDARD" | "EXPRESS";
      coupon_code?: string | null;
      upi_id?: string | null;
    };
    Order: {
      order_number: string;
      status: "PROCESSING" | "SHIPPED" | "OUT_FOR_DELIVERY" | "DELIVERED" | "CANCELLED";
      subtotal_inr: number;
      gst_inr: number;
      delivery_fee_inr: number;
      coupon_discount_inr: number;
      total_inr: number;
      estimated_delivery: string;
      created_at: string;
    };
    OrderTracking: {
      order_number: string;
      status: components["schemas"]["Order"]["status"];
      courier_partner: string;
      tracking_number: string;
      delivery_otp: string;
      updated_at: string;
      steps: {
        stage: string;
        subtitle: string;
        timestamp: string;
        completed: boolean;
        current: boolean;
      }[];
    };
  };
}
