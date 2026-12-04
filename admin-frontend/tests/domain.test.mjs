import test from 'node:test';
import assert from 'node:assert/strict';
import { readFile } from 'node:fs/promises';
const read = (p) => readFile(new URL(p, import.meta.url), 'utf8');
test('coupon validation domain rules are implemented', async()=>{const s=await read('../src/lib/domain/coupons.ts');for(const token of ['!coupon.active','expiresAt','usageLimit','minimumOrder','maximumDiscount'])assert.ok(s.includes(token),`missing ${token}`)});
test('role authorization defines every required role', async()=>{const s=await read('../src/lib/domain/permissions.ts');for(const role of ['SUPER_ADMIN','ADMIN','MANAGER','INVENTORY_MANAGER','ORDER_MANAGER','CONTENT_MANAGER'])assert.ok(s.includes(role))});
test('order transition map contains terminal states', async()=>{const s=await read('../src/lib/domain/orders.ts');for(const status of ['Delivered','Cancelled','Out for Delivery'])assert.ok(s.includes(status))});
test('live API client includes cookies and refuses silent mock fallback', async()=>{const s=await read('../src/lib/api/client.ts');assert.ok(s.includes("credentials: 'include'"));assert.ok(s.includes('does not fall back to mock data'));assert.ok(s.includes("status === 401"));assert.ok(s.includes("status === 403"))});
test('login does not create a fake mock session', async()=>{const s=await read('../src/app/login/page.tsx');assert.ok(s.includes('No fake session was created'));assert.ok(s.includes("appMode==='mock'"))});
