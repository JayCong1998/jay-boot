import { get, post } from './index'
import type { ProductStatus } from '../enums/business'

export interface AdminProduct {
  id: string
  name: string
  description: string | null
  coverUrl: string | null
  price: string
  status: ProductStatus
  lockVersion: number
  updatedTime: string
}

interface AdminProductPage {
  records: AdminProduct[]
  total: string
}

interface ProductDetails extends Record<string, unknown> {
  name: string
  description: string
  coverUrl: string
  price: string
}

const productsUrl = '/api/admin/products'

export const getAdminProductPageApi = (params: {
  page: number
  pageSize: number
  keyword: string
  status?: ProductStatus
}) => get<AdminProductPage>(`${productsUrl}/page`, params)

export const getAdminProductApi = (id: string) => get<AdminProduct>(`${productsUrl}/${id}`)

export const createAdminProductApi = (details: ProductDetails) => post<null>(productsUrl, details)

export const updateAdminProductApi = (id: string, details: ProductDetails, lockVersion: number) =>
  post<null>(`${productsUrl}/${id}`, { ...details, lockVersion })

export const updateAdminProductStatusApi = (id: string, status: ProductStatus, lockVersion: number) =>
  post<null>(`${productsUrl}/${id}/status`, { status, lockVersion })
