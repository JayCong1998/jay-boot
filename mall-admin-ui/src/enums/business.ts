/** 固定业务枚举；编码需与后端 common/constant/enums 保持一致。 */
export const AdminUserRole = { SUPER_ADMIN: 'super_admin', ADMIN: 'admin', USER: 'user' } as const
export type AdminUserRole = typeof AdminUserRole[keyof typeof AdminUserRole]
export const AdminUserStatus = { ACTIVE: 'ACTIVE', INACTIVE: 'INACTIVE' } as const
export type AdminUserStatus = typeof AdminUserStatus[keyof typeof AdminUserStatus]
export const PlanBillingCycle = { MONTHLY: 'MONTHLY', YEARLY: 'YEARLY' } as const
export type PlanBillingCycle = typeof PlanBillingCycle[keyof typeof PlanBillingCycle]
export const PlanStatus = { ACTIVE: 'ACTIVE', INACTIVE: 'INACTIVE' } as const
export type PlanStatus = typeof PlanStatus[keyof typeof PlanStatus]
export const ProductStatus = { DRAFT: 'DRAFT', ON_SALE: 'ON_SALE', OFF_SALE: 'OFF_SALE' } as const
export type ProductStatus = typeof ProductStatus[keyof typeof ProductStatus]
export const HttpMethod = { GET: 'GET', POST: 'POST' } as const
export type HttpMethod = typeof HttpMethod[keyof typeof HttpMethod]

export interface EnumMeta { label: string; color: string }
export const ADMIN_USER_ROLE_META: Record<AdminUserRole, EnumMeta> = {
  [AdminUserRole.SUPER_ADMIN]: { label: '超级管理员', color: 'red' },
  [AdminUserRole.ADMIN]: { label: '管理员', color: 'processing' },
  [AdminUserRole.USER]: { label: '普通用户', color: 'default' },
}
export const ADMIN_USER_STATUS_META: Record<AdminUserStatus, EnumMeta> = {
  [AdminUserStatus.ACTIVE]: { label: '启用', color: 'success' },
  [AdminUserStatus.INACTIVE]: { label: '禁用', color: 'default' },
}
export const PLAN_BILLING_CYCLE_META: Record<PlanBillingCycle, EnumMeta> = {
  [PlanBillingCycle.MONTHLY]: { label: '月付', color: 'processing' },
  [PlanBillingCycle.YEARLY]: { label: '年付', color: 'success' },
}
export const PLAN_STATUS_META: Record<PlanStatus, EnumMeta> = {
  [PlanStatus.ACTIVE]: { label: '启用', color: 'success' },
  [PlanStatus.INACTIVE]: { label: '停用', color: 'default' },
}
export const PRODUCT_STATUS_META: Record<ProductStatus, EnumMeta> = {
  [ProductStatus.DRAFT]: { label: '草稿', color: 'default' },
  [ProductStatus.ON_SALE]: { label: '已上架', color: 'success' },
  [ProductStatus.OFF_SALE]: { label: '已下架', color: 'warning' },
}
export const HTTP_METHOD_META: Record<HttpMethod, EnumMeta> = {
  [HttpMethod.GET]: { label: 'GET', color: 'green' },
  [HttpMethod.POST]: { label: 'POST', color: 'blue' },
}

export const enumOptions = <T extends string>(metadata: Record<T, EnumMeta>) =>
  (Object.keys(metadata) as T[]).map((value) => ({ value, label: metadata[value].label }))
