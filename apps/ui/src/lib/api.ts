import type {
  Product,
  SummarizeRequest,
  SummarizeResponse,
  Vendor,
  Version,
} from "./types";

const API_BASE_URL =
  process.env.NEXT_PUBLIC_API_URL?.replace(/\/+$/, "") ||
  "http://localhost:8080";

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...init,
    headers: {
      "Content-Type": "application/json",
      ...init?.headers,
    },
  });

  if (!response.ok) {
    let message = `Request failed (${response.status})`;
    try {
      const data = (await response.json()) as {
        message?: string;
        error?: string;
      };
      if (data.message) message = data.message;
      else if (data.error) message = data.error;
    } catch {
      // Ignore non-JSON error bodies
    }
    throw new Error(message);
  }

  return (await response.json()) as T;
}

export function getVendors(signal?: AbortSignal): Promise<Vendor[]> {
  return request<Vendor[]>("/api/vendors", { signal });
}

export function getProducts(
  vendorId?: string,
  signal?: AbortSignal,
): Promise<Product[]> {
  const query = vendorId ? `?vendorId=${encodeURIComponent(vendorId)}` : "";
  return request<Product[]>(`/api/products${query}`, { signal });
}

export function getProductVersions(
  productId: string,
  signal?: AbortSignal,
): Promise<Version[]> {
  return request<Version[]>(
    `/api/products/${encodeURIComponent(productId)}/versions`,
    { signal },
  );
}

export function summarizeProduct(
  productId: string,
  body: SummarizeRequest,
  signal?: AbortSignal,
): Promise<SummarizeResponse> {
  return request<SummarizeResponse>(
    `/api/products/${encodeURIComponent(productId)}/summarize`,
    {
      method: "POST",
      body: JSON.stringify(body),
      signal,
    },
  );
}
