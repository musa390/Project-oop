const PREFIX = 'luxe-admin-v2:';
export function readMock<T>(key: string, fallback: T): T { if (typeof window === 'undefined') return fallback; try { const raw=localStorage.getItem(PREFIX+key); return raw ? JSON.parse(raw) as T : fallback; } catch { return fallback; } }
export function writeMock<T>(key: string, value: T): void { if (typeof window !== 'undefined') { try { localStorage.setItem(PREFIX+key, JSON.stringify(value)); } catch { throw new Error('Browser storage is unavailable or full.'); } } }
