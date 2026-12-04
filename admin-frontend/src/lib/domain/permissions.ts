import type { Permission, StaffRole } from '@/types/domain';
const rolePermissions:Record<StaffRole,Permission[]> = {
 SUPER_ADMIN:['dashboard.read','products.read','products.write','orders.read','orders.write','inventory.read','inventory.write','customers.read','content.write','staff.write','settings.write'],
 ADMIN:['dashboard.read','products.read','products.write','orders.read','orders.write','inventory.read','inventory.write','customers.read','content.write','staff.write'],
 MANAGER:['dashboard.read','products.read','orders.read','orders.write','inventory.read','customers.read'],
 INVENTORY_MANAGER:['dashboard.read','products.read','inventory.read','inventory.write'],
 ORDER_MANAGER:['dashboard.read','orders.read','orders.write','customers.read'],
 CONTENT_MANAGER:['dashboard.read','products.read','content.write']
};
export const hasPermission=(role:StaffRole,permission:Permission)=>rolePermissions[role]?.includes(permission) ?? false;
export const permissionsFor=(role:StaffRole)=>[...rolePermissions[role]];
