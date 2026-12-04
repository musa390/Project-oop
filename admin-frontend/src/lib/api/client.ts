export type ApiError = { status: number; code: string; message: string; fieldErrors?: Record<string,string> };
const base = process.env.NEXT_PUBLIC_API_BASE_URL || 'http://localhost:8080/api/v1';
export const appMode = process.env.NEXT_PUBLIC_APP_MODE === 'live' ? 'live' : 'mock';

async function csrfToken(): Promise<string> {
  const response = await fetch(`${base}/auth/csrf`, { credentials: 'include', cache: 'no-store' });
  if (!response.ok) throw { status: response.status, code: 'CSRF_INIT_FAILED', message: 'Could not initialize secure API session.' } satisfies ApiError;
  const body = await response.json();
  return body.token as string;
}

export async function apiRequest<T>(path: string, init: RequestInit = {}): Promise<T> {
  if (appMode !== 'live') throw { status: 0, code: 'LIVE_API_DISABLED', message: 'Live API mode is disabled. No local mock data was written.' } satisfies ApiError;
  const method = (init.method || 'GET').toUpperCase();
  const headers = new Headers(init.headers);
  const isForm = typeof FormData !== 'undefined' && init.body instanceof FormData;
  if (!isForm && init.body !== undefined && !headers.has('Content-Type')) headers.set('Content-Type', 'application/json');
  if (!['GET', 'HEAD', 'OPTIONS'].includes(method)) headers.set('X-XSRF-TOKEN', await csrfToken());
  let response: Response;
  try {
    response = await fetch(`${base}${path.startsWith('/') ? path : `/${path}`}`, { ...init, method, headers, credentials: 'include', cache: 'no-store' });
  } catch {
    throw { status: 0, code: 'NETWORK_ERROR', message: 'Unable to reach the API. Live mode does not fall back to mock data.' } satisfies ApiError;
  }
  if (response.status === 401 && !["/auth/login", "/auth/register", "/auth/refresh", "/auth/logout", "/auth/csrf"].includes(path)) {
    try {
      const token = await csrfToken();
      const refreshed = await fetch(`${base}/auth/refresh`, { method: "POST", headers: { "X-XSRF-TOKEN": token }, credentials: "include", cache: "no-store" });
      if (refreshed.ok) response = await fetch(`${base}${path.startsWith("/") ? path : `/${path}`}`, { ...init, method, headers, credentials: "include", cache: "no-store" });
    } catch { /* preserve original 401 response */ }
  }
  if (response.status === 204) return undefined as T;
  const body = await response.json().catch(() => ({}));
  if (!response.ok) {
    const error: ApiError = { status: response.status, code: body.code || `HTTP_${response.status}`, message: body.message || body.error || 'Request failed', fieldErrors: body.errors };
    if (response.status === 401 && typeof window !== 'undefined') window.dispatchEvent(new CustomEvent('luxe:session-expired'));
    if (response.status === 403 && typeof window !== 'undefined') window.dispatchEvent(new CustomEvent('luxe:access-denied'));
    throw error;
  }
  return (body.data ?? body) as T;
}

export async function uploadProductImage(file: File): Promise<string> {
  const form = new FormData(); form.append('file', file);
  const result = await apiRequest<{url:string}>('/admin/uploads', { method: 'POST', body: form });
  return result.url;
}
