import type { OrderEvent, OrderStatus } from '@/types/domain';
const allowed:Record<OrderStatus,OrderStatus[]>={Pending:['Confirmed','Cancelled'],Confirmed:['Processing','Cancelled'],Processing:['Shipped','Cancelled'],Shipped:['Out for Delivery','Delivered'], 'Out for Delivery':['Delivered','Cancelled'],Delivered:[],Cancelled:[]};
export function canTransitionOrder(from:OrderStatus,to:OrderStatus){return allowed[from].includes(to)}
export function appendOrderEvent(timeline:OrderEvent[],status:OrderStatus,note:string,by='Store Admin',at=new Date().toISOString()):OrderEvent[]{return [...timeline,{status,note,by,at}]}
