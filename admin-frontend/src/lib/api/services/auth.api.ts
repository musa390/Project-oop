import { apiRequest } from '../client';
export const authApi = {
  login: (email:string,password:string) => apiRequest<{email:string;role:string}>('/auth/login',{method:'POST',body:JSON.stringify({email,password})}),
  logout: () => apiRequest<void>('/auth/logout',{method:'POST'}),
  me: () => apiRequest<{email:string;role:string}>('/auth/me'),
  forgotPassword: async (_email:string) => { throw new Error('Password recovery has not been configured by the store administrator.'); }
};
