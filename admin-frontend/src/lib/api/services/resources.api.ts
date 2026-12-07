import { apiRequest } from "../client";

export type CustomerSummary = {
  id: number;
  email: string;
  firstName: string;
  lastName: string | null;
  phone: string | null;
  orderCount: number;
  lastOrderAt: string | null;
};

export type CustomerOrder = {
  orderNumber: string;
  createdAt: string;
  status: string;
  paymentMethod: string;
  subtotal: number;
  discount: number;
  shipping: number;
  tax: number;
  total: number;
};

export type StaffMember = {
  id: number;
  name: string;
  email: string;
  phone: string | null;
  active: boolean;
  role: "STAFF";
};

export type Banner = {
  id: number;
  title: string;
  imageUrl: string;
  targetUrl: string | null;
  active: boolean;
  sortOrder: number;
  startsAt: string | null;
  endsAt: string | null;
};

export type StoreSettings = {
  storeName: string;
  contactEmail: string;
  contactPhone: string;
  contactAddress: string;
  logoUrl: string;
  currencyCode: string;
  currencySymbol: string;
  shippingFee: number;
  freeShippingThreshold: number;
  taxRate: number;
};

export type ContactMessage = {
  id: number;
  name: string;
  email: string;
  subject: string;
  phone: string | null;
  message: string;
  status: string;
  createdAt: string;
  read: boolean;
};

export const resourcesApi = {
  categories: {
    list: () => apiRequest<unknown[]>("/categories"),
    create: (value: unknown) => apiRequest("/categories", { method: "POST", body: JSON.stringify(value) }),
    update: (id: string, value: unknown) => apiRequest(`/categories/${encodeURIComponent(id)}`, { method: "PATCH", body: JSON.stringify(value) }),
    remove: (id: string) => apiRequest<void>(`/categories/${encodeURIComponent(id)}`, { method: "DELETE" }),
  },
  brands: {
    list: () => apiRequest<unknown[]>("/brands"),
    create: (value: unknown) => apiRequest("/brands", { method: "POST", body: JSON.stringify(value) }),
    update: (id: string, value: unknown) => apiRequest(`/brands/${encodeURIComponent(id)}`, { method: "PATCH", body: JSON.stringify(value) }),
    remove: (id: string) => apiRequest<void>(`/brands/${encodeURIComponent(id)}`, { method: "DELETE" }),
  },
  customers: {
    list: (page = 1, limit = 20, search = "") => {
      const params = new URLSearchParams({ page: String(page), limit: String(limit), search });
      return apiRequest<{ items: CustomerSummary[]; total: number; page: number; limit: number }>(`/admin/customers?${params}`);
    },
    get: (id: number) => apiRequest<{ customer: CustomerSummary; orders: CustomerOrder[] }>(`/admin/customers/${id}`),
  },
  inventory: {
    movements: () => apiRequest<unknown[]>("/inventory/movements"),
    adjust: (variantId: string, delta: number, reason: string) => apiRequest("/inventory/adjustments", { method: "POST", body: JSON.stringify({ variantId, delta, reason }) }),
  },
  banners: {
    list: () => apiRequest<Banner[]>("/admin/banners"),
    create: (value: Omit<Banner, "id">) => apiRequest<Banner>("/admin/banners", { method: "POST", body: JSON.stringify(value) }),
    update: (id: number, value: Omit<Banner, "id">) => apiRequest<Banner>(`/admin/banners/${id}`, { method: "PATCH", body: JSON.stringify(value) }),
    remove: (id: number) => apiRequest<void>(`/admin/banners/${id}`, { method: "DELETE" }),
  },
  newsletter: {
    list: () => apiRequest<unknown[]>("/newsletter/subscribers"),
    export: () => apiRequest<unknown>("/newsletter/subscribers/export"),
  },
  messages: {
    list: () => apiRequest<ContactMessage[]>("/admin/contact-messages"),
    markRead: (id: number, read: boolean) => apiRequest<ContactMessage>(`/admin/contact-messages/${id}`, { method: "PATCH", body: JSON.stringify({ read }) }),
  },
  staff: {
    list: () => apiRequest<StaffMember[]>("/admin/staff"),
    create: (value: { name: string; email: string; password: string; phone: string }) => apiRequest<StaffMember>("/admin/staff", { method: "POST", body: JSON.stringify(value) }),
    update: (id: number, value: { name: string; phone: string; active: boolean }) => apiRequest<StaffMember>(`/admin/staff/${id}`, { method: "PATCH", body: JSON.stringify(value) }),
  },
  settings: {
    get: () => apiRequest<StoreSettings>("/admin/settings"),
    update: (value: StoreSettings) => apiRequest<StoreSettings>("/admin/settings", { method: "PATCH", body: JSON.stringify(value) }),
  },
};
