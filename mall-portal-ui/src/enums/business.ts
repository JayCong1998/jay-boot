/** 固定业务枚举；编码需与后端 common/constant/enums 保持一致。 */
export const PlanBillingCycle = { MONTHLY: 'MONTHLY', YEARLY: 'YEARLY' } as const
export type PlanBillingCycle = typeof PlanBillingCycle[keyof typeof PlanBillingCycle]
export const PlanStatus = { ACTIVE: 'ACTIVE', INACTIVE: 'INACTIVE' } as const
export type PlanStatus = typeof PlanStatus[keyof typeof PlanStatus]
export const HttpMethod = { GET: 'GET', POST: 'POST' } as const
export type HttpMethod = typeof HttpMethod[keyof typeof HttpMethod]

export interface EnumMeta { label: string; color: string }
export const PLAN_BILLING_CYCLE_META: Record<PlanBillingCycle, EnumMeta> = {
  [PlanBillingCycle.MONTHLY]: { label: '月付', color: 'processing' },
  [PlanBillingCycle.YEARLY]: { label: '年付', color: 'success' },
}
export const PLAN_STATUS_META: Record<PlanStatus, EnumMeta> = {
  [PlanStatus.ACTIVE]: { label: '启用', color: 'success' },
  [PlanStatus.INACTIVE]: { label: '停用', color: 'default' },
}
export const HTTP_METHOD_META: Record<HttpMethod, EnumMeta> = {
  [HttpMethod.GET]: { label: 'GET', color: 'green' },
  [HttpMethod.POST]: { label: 'POST', color: 'blue' },
}

export const enumOptions = <T extends string>(metadata: Record<T, EnumMeta>) =>
  (Object.keys(metadata) as T[]).map((value) => ({ value, label: metadata[value].label }))
