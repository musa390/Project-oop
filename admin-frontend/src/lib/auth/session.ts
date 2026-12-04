/** Live sessions must be issued and verified by the backend using HttpOnly cookies. */
export const SESSION_EXPIRED_EVENT='luxe:session-expired';
export const ACCESS_DENIED_EVENT='luxe:access-denied';
export function subscribeToAuthEvents(onExpired:()=>void,onDenied:()=>void){ if(typeof window==='undefined') return ()=>{}; window.addEventListener(SESSION_EXPIRED_EVENT,onExpired); window.addEventListener(ACCESS_DENIED_EVENT,onDenied); return ()=>{window.removeEventListener(SESSION_EXPIRED_EVENT,onExpired);window.removeEventListener(ACCESS_DENIED_EVENT,onDenied)}; }
