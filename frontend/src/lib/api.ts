const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

/** Calls the backend and returns the parsed JSON body. */
export async function api<T>(path: string, init: RequestInit = {}): Promise<T> {
  const headers = new Headers(init.headers);
  if (init.body) {
    headers.set("Content-Type", "application/json");
  }

  const response = await fetch(`${API_URL}${path}`, { ...init, headers });
  if (!response.ok) {
    const error = await response.json().catch(() => null);
    throw new Error(error?.message ?? `Request failed (${response.status})`);
  }

  const text = await response.text();
  return (text ? JSON.parse(text) : undefined) as T;
}
