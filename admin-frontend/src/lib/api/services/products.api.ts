import { apiRequest } from '../client';
export type ApiVariant = { id:number; sku:string; sizeMl:number; price:number; stock:number; active:boolean };
export type ApiProduct = { id:number; slug:string; name:string; brand:string; gender:string; collection:string; category:string; price:number; oldPrice:number|null; description:string; image:string|null; images:string[]; badge:string|null; rating:number; reviewCount:number; topNotes:string[]; heartNotes:string[]; baseNotes:string[]; fragranceFamily:string; longevity:string; sillage:string; stock:number; variants:ApiVariant[]; active:boolean; featured:boolean };
export type ProductWrite = { name:string; slug:string; description:string; price:number; oldPrice:number|null; brand:string; category:string; collection:string; gender:string; fragranceFamily:string; badge:string|null; longevity:string; sillage:string; topNotes:string[]; heartNotes:string[]; baseNotes:string[]; images:string[]; variants:Array<{sku:string;sizeMl:number;price:number;stock:number;active:boolean}>; active:boolean; featured:boolean };
export const productsApi = {
  list: () => apiRequest<ApiProduct[]>('/products?size=100'),
  get: (id:string) => apiRequest<ApiProduct>(`/products/${encodeURIComponent(id)}`),
  create: (data:ProductWrite) => apiRequest<ApiProduct>('/products',{method:'POST',body:JSON.stringify(data)}),
  update: (id:string,data:ProductWrite) => apiRequest<ApiProduct>(`/products/${encodeURIComponent(id)}`,{method:'PUT',body:JSON.stringify(data)}),
  remove: (id:string) => apiRequest<void>(`/products/${encodeURIComponent(id)}`,{method:'DELETE'})
};
