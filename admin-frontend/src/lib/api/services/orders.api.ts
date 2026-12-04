import { apiRequest } from '../client';
import type { OrderDetail, OrderStatus } from '@/types/domain';
export const ordersApi = { list:()=>apiRequest<OrderDetail[]>('/orders'), get:(id:string)=>apiRequest<OrderDetail>(`/orders/${encodeURIComponent(id)}`), setStatus:(id:string,status:OrderStatus,note?:string)=>apiRequest<OrderDetail>(`/orders/${encodeURIComponent(id)}/status`,{method:'PATCH',body:JSON.stringify({status,note})}) };
