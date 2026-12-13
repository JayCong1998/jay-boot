<template>
  <section class="products-page">
    <header class="products-header">
      <h2>商品管理</h2>
      <a-button type="primary" :disabled="loadingDetail" @click="openCreate">新建商品</a-button>
    </header>

    <a-alert v-if="listError" type="error" show-icon :message="listError">
      <template #action><a-button size="small" @click="loadProducts">重试</a-button></template>
    </a-alert>

    <a-card :bordered="false">
      <a-form :model="filters" layout="inline" class="product-filters" @finish="search">
        <a-form-item label="商品名称" name="keyword">
          <a-input v-model:value="filters.keyword" allow-clear :maxlength="128" />
        </a-form-item>
        <a-form-item label="状态" name="status">
          <a-select v-model:value="filters.status" :options="statusOptions" style="min-width: 112px" />
        </a-form-item>
        <a-form-item>
          <a-space>
            <a-button type="primary" html-type="submit" :loading="loading">查询</a-button>
            <a-button @click="resetFilters">重置</a-button>
          </a-space>
        </a-form-item>
      </a-form>

      <a-table
        :columns="columns"
        :data-source="products"
        :loading="loading"
        :pagination="false"
        :scroll="{ x: 680 }"
        row-key="id"
        size="small"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'price'">¥{{ formatPrice(record.price) }}</template>
          <a-tag v-else-if="column.key === 'status'" :color="PRODUCT_STATUS_META[record.status as ProductStatus].color">
            {{ PRODUCT_STATUS_META[record.status as ProductStatus].label }}
          </a-tag>
          <template v-else-if="column.key === 'updatedTime'">
            {{ new Date(record.updatedTime).toLocaleString('zh-CN', { hour12: false }) }}
          </template>
          <a-space v-else-if="column.key === 'actions'">
            <a-button type="link" size="small" :disabled="loadingDetail" @click="openEdit(record as AdminProduct)">
              编辑
            </a-button>
            <a-button type="link" size="small" @click="confirmStatus(record as AdminProduct)">
              {{ record.status === 'ON_SALE' ? '下架' : '上架' }}
            </a-button>
          </a-space>
        </template>
      </a-table>

      <a-pagination
        class="products-pagination"
        :current="page"
        :page-size="pageSize"
        :total="total"
        :show-total="(count: number) => `共 ${count} 条`"
        show-size-changer
        :page-size-options="['10', '20', '50']"
        @change="changePage"
      />
    </a-card>

    <a-modal
      v-model:open="editorOpen"
      :title="editing ? '编辑商品' : '新建商品'"
      :ok-text="editing ? '保存' : '保存草稿'"
      :confirm-loading="saving"
      :closable="!saving"
      :mask-closable="false"
      :keyboard="!saving"
      :cancel-button-props="{ disabled: saving }"
      @ok="saveProduct"
    >
      <a-form :model="form" layout="vertical" @finish="saveProduct">
        <a-form-item label="商品名称" name="name" required>
          <a-input v-model:value="form.name" :maxlength="128" />
        </a-form-item>
        <a-form-item label="售价（元）" name="price" required>
          <a-input v-model:value="form.price" inputmode="decimal" :maxlength="21" placeholder="例如 1.00" />
        </a-form-item>
        <a-form-item label="封面地址" name="coverUrl">
          <a-input v-model:value="form.coverUrl" :maxlength="512" placeholder="http:// 或 https://" />
        </a-form-item>
        <a-form-item label="商品详情" name="description">
          <a-textarea v-model:value="form.description" :maxlength="4000" :rows="5" />
        </a-form-item>
      </a-form>
    </a-modal>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { message, Modal } from 'ant-design-vue'
import {
  createAdminProductApi,
  getAdminProductApi,
  getAdminProductPageApi,
  updateAdminProductApi,
  updateAdminProductStatusApi,
  type AdminProduct,
} from '../api/ProductsApi'
import { enumOptions, PRODUCT_STATUS_META, type ProductStatus } from '../enums/business'

const columns = [
  { title: '商品名称', dataIndex: 'name', ellipsis: true },
  { title: '售价', key: 'price', width: 140 },
  { title: '状态', key: 'status', width: 100 },
  { title: '更新时间', key: 'updatedTime', width: 175 },
  { title: '操作', key: 'actions', width: 125 },
]

const filters = reactive({ keyword: '', status: '' as ProductStatus | '' })
const statusOptions = [{ label: '全部状态', value: '' }, ...enumOptions(PRODUCT_STATUS_META)]
const products = ref<AdminProduct[]>([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)
const listError = ref('')
let appliedFilters: { keyword: string; status?: ProductStatus } = { keyword: '' }
let listRequest = 0

const editorOpen = ref(false)
const editing = ref<AdminProduct | null>(null)
const loadingDetail = ref(false)
const saving = ref(false)
const form = reactive({ name: '', price: '', coverUrl: '', description: '' })

const formatPrice = (cents: string) => {
  const digits = cents.padStart(3, '0')
  return `${digits.slice(0, -2)}.${digits.slice(-2)}`
}

const loadProducts = async () => {
  const request = ++listRequest
  loading.value = true
  listError.value = ''
  try {
    const data = await getAdminProductPageApi({ page: page.value, pageSize: pageSize.value, ...appliedFilters })
    if (request !== listRequest) return

    total.value = Number(data.total)
    const lastPage = Math.max(1, Math.ceil(total.value / pageSize.value))
    if (page.value > lastPage) {
      page.value = lastPage
      await loadProducts()
      return
    }
    products.value = data.records
  } catch (error) {
    if (request === listRequest) {
      listError.value = error instanceof Error ? error.message : '商品列表加载失败'
    }
  } finally {
    if (request === listRequest) loading.value = false
  }
}

const search = () => {
  appliedFilters = { keyword: filters.keyword.trim(), status: filters.status || undefined }
  page.value = 1
  return loadProducts()
}

const resetFilters = () => {
  filters.keyword = ''
  filters.status = ''
  return search()
}

const changePage = (nextPage: number, nextSize: number) => {
  page.value = nextPage
  pageSize.value = nextSize
  return loadProducts()
}

const openCreate = () => {
  editing.value = null
  Object.assign(form, { name: '', price: '', coverUrl: '', description: '' })
  editorOpen.value = true
}

const openEdit = async (product: AdminProduct) => {
  loadingDetail.value = true
  try {
    const detail = await getAdminProductApi(product.id)
    editing.value = detail
    Object.assign(form, {
      name: detail.name,
      price: formatPrice(detail.price),
      coverUrl: detail.coverUrl ?? '',
      description: detail.description ?? '',
    })
    editorOpen.value = true
  } catch (error) {
    message.error(error instanceof Error ? error.message : '商品详情加载失败')
  } finally {
    loadingDetail.value = false
  }
}

const saveProduct = async () => {
  if (saving.value) return

  const name = form.name.trim()
  if (!name) {
    message.warning('请输入商品名称')
    return
  }
  const yuan = form.price.trim()
  if (!/^\d+(\.\d{1,2})?$/.test(yuan)) {
    message.warning('请输入有效售价，最多两位小数')
    return
  }
  const [whole = '', fraction = ''] = yuan.split('.')
  const cents = BigInt(whole + fraction.padEnd(2, '0'))
  if (cents <= 0n) {
    message.warning('售价必须大于 0')
    return
  }
  const details = {
    name,
    price: cents.toString(),
    coverUrl: form.coverUrl.trim(),
    description: form.description.trim(),
  }

  saving.value = true
  try {
    if (editing.value) {
      await updateAdminProductApi(editing.value.id, details, editing.value.lockVersion)
      message.success('商品已保存')
    } else {
      await createAdminProductApi(details)
      message.success('商品已保存为草稿')
    }
    editorOpen.value = false
    await loadProducts()
  } catch (error) {
    message.error(error instanceof Error ? error.message : '商品保存失败')
  } finally {
    saving.value = false
  }
}

const confirmStatus = (product: AdminProduct) => {
  const status = product.status === 'ON_SALE' ? 'OFF_SALE' : 'ON_SALE'
  const action = status === 'ON_SALE' ? '上架' : '下架'
  Modal.confirm({
    title: `确认${action}商品？`,
    content: product.name,
    okText: action,
    cancelText: '取消',
    async onOk() {
      try {
        await updateAdminProductStatusApi(product.id, status, product.lockVersion)
        message.success(`商品已${action}`)
      } catch (error) {
        message.error(error instanceof Error ? error.message : '商品状态更新失败')
      }
      await loadProducts()
    },
  })
}

onMounted(loadProducts)
</script>

<style scoped>
.products-page {
  display: grid;
  gap: 16px;
}

.products-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.products-header h2 {
  margin: 0;
}

.product-filters {
  row-gap: 12px;
  margin-bottom: 16px;
}

.products-pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
