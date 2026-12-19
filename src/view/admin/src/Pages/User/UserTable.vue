<script lang='ts' setup>
import {computed, onBeforeMount, onBeforeUnmount, onMounted, ref} from 'vue'
import {useStore} from '@/stores/user'
import * as blogApi from "@/api/BlogApi"
import {formatCellValue, getStatusMeta} from '@/utils/format'

const store = useStore()
const userList = ref<any[]>([])
const pageInfo = ref<any>(null)
const userTableHeader = ref<Record<string, string>>({})
const loading = ref(false)
const keyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)

const emit = defineEmits(['check'])

const filteredList = computed(() => {
  const q = keyword.value.trim().toLowerCase()
  if (!q) return userList.value
  return userList.value.filter((row) =>
    String(row.userName || '').toLowerCase().includes(q) ||
    String(row.nickName || '').toLowerCase().includes(q) ||
    String(row.email || '').toLowerCase().includes(q)
  )
})

async function loadData(page = currentPage.value, size = pageSize.value) {
  loading.value = true
  try {
    const res = await store.queryManyUser(page, size)
    pageInfo.value = res
    userList.value = Array.isArray(res?.result?.list) ? res.result.list : []
    if (Object.keys(userTableHeader.value).length === 0) {
      userTableHeader.value = (await blogApi.queryUserTableHeader()) || {}
    }
  } finally {
    loading.value = false
  }
}

function handleRefreshEvent() {
  loadData(1, pageSize.value)
}

onBeforeMount(() => {
  loadData(1, pageSize.value)
})

onMounted(() => {
  window.addEventListener('user-refresh', handleRefreshEvent)
})

onBeforeUnmount(() => {
  window.removeEventListener('user-refresh', handleRefreshEvent)
})

function handleSelectionChange(selection: any) {
  emit('check', selection)
}

async function handlePageChange(page: number) {
  currentPage.value = page
  await loadData(page, pageSize.value)
}

async function handleSizeChange(size: number) {
  pageSize.value = size
  currentPage.value = 1
  await loadData(1, size)
}
</script>

<template>
  <div class="table-card">
    <div class="table-toolbar">
      <el-input
        v-model="keyword"
        placeholder="搜索账号、昵称或邮箱..."
        clearable
        style="max-width: 280px"
        prefix-icon="Search"
      />
      <el-button icon="Refresh" @click="loadData()">刷新</el-button>
    </div>

    <el-table
      v-loading="loading"
      :data="filteredList"
      class="modern-table"
      stripe
      empty-text="暂无用户数据"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="48" align="center" />
      <el-table-column
        v-for="(value, key) in userTableHeader"
        :key="key"
        :label="value"
        :prop="String(key)"
        :min-width="String(key) === 'email' || String(key) === 'createTime' ? 160 : 110"
        show-overflow-tooltip
        align="center"
      >
        <template #default="{ row }">
          <el-tag
            v-if="String(key) === 'status'"
            :type="getStatusMeta(row.status).type"
            size="small"
            effect="light"
          >
            {{ getStatusMeta(row.status).text }}
          </el-tag>
          <span v-else>{{ formatCellValue(row, String(key)) }}</span>
        </template>
      </el-table-column>
    </el-table>

    <div v-if="pageInfo?.result" class="table-pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="Number(pageInfo.result.total || 0)"
        layout="total, sizes, prev, pager, next, jumper"
        @current-change="handlePageChange"
        @size-change="handleSizeChange"
      />
    </div>
  </div>
</template>

<style lang="scss" scoped>
.table-card {
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 14px;
  padding: 18px 20px;
  box-shadow: 0 1px 3px rgba(15, 23, 42, 0.04);
  margin-top: 14px;
}

.table-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
  flex-wrap: wrap;
}

.modern-table {
  width: 100%;

  :deep(th.el-table__cell) {
    background-color: #f8fafc;
    color: #475569;
    font-weight: 600;
  }
}

.table-pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
