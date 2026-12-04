import type { Coupon } from '@/types/domain';
export type CouponResult = { valid:true; discount:number } | { valid:false; reason:string };
export function validateCoupon(coupon:Coupon, subtotal:number, now=new Date()):CouponResult {
 if (!coupon.active) return {valid:false,reason:'This coupon is inactive.'};
 if (new Date(coupon.expiresAt).getTime() < now.getTime()) return {valid:false,reason:'This coupon has expired.'};
 if (coupon.used >= coupon.usageLimit) return {valid:false,reason:'This coupon usage limit has been reached.'};
 if (subtotal < coupon.minimumOrder) return {valid:false,reason:`Minimum order is ৳${coupon.minimumOrder.toLocaleString('en-BD')}.`};
 const raw=coupon.type==='percentage' ? subtotal*coupon.value/100 : coupon.value;
 return {valid:true,discount:Math.max(0,Math.min(subtotal,coupon.maximumDiscount == null ? raw : Math.min(raw,coupon.maximumDiscount)))};
}
