export interface ApiErrorPayload {
  timestamp?: string;
  status: number;
  error: string;
  message: string;
  details?: Record<string, string>;
}

export class ApiError extends Error {
  public readonly status: number;
  public readonly error: string;
  public readonly details: Record<string, string>;

  constructor(payload: ApiErrorPayload) {
    super(payload.message || `Erreur HTTP ${payload.status}`);
    this.name = "ApiError";
    this.status = payload.status;
    this.error = payload.error;
    this.details = payload.details ?? {};
  }
}

const API_BASE_URL = (import.meta.env.VITE_API_URL ?? "http://localhost:8080").replace(/\/$/, "");

export async function apiFetch<T>(path: string, options?: RequestInit): Promise<T> {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...options?.headers,
    },
  });

  if (!response.ok) {
    let payload: ApiErrorPayload = {
      status: response.status,
      error: response.statusText || "Erreur API",
      message: `Erreur HTTP ${response.status}`,
      details: {},
    };
    try {
      const json = (await response.json()) as Partial<ApiErrorPayload>;
      payload = {
        ...payload,
        ...json,
        status: json.status ?? response.status,
      };
    } catch {
      // Réponse non-JSON
    }
    throw new ApiError(payload);
  }

  if (response.status === 204) {
    return undefined as T;
  }

  return (await response.json()) as T;
}
