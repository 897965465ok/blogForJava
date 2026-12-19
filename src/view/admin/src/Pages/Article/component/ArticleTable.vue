<script lang='ts' setup>
import {computed, onBeforeMount, onBeforeUnmount, onMounted, ref} from 'vue'
import {useStore} from '@/stores/article'
import * as blogApi from '@/api/BlogApi'
import {formatCellValue} from '@/utils/format'

const store = useStore()
const articleList = ref<any[]>([])
const columns = ref<Array<{ prop: string; label: string }>>([])
const pageInfo = ref<any>(null)
const loading = ref(false)
const keyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)

const emit = defineEmits(['check'])

const filteredList = computed(() => {
  const q = keyword.value.trim().toLowerCase()
  if (!q) return articleList.value
  return articleList.value.filter((row) =>
    String(row.name || '').toLowerCase().includes(q) ||
    String(row.tag || '').toLowerCase().includes(q)
  )
})

async function loadData(page = currentPage.value, size = pageSize.value) {
  loading.value = true
  try {
    const res = await store.articles(page, size)
    pageInfo.value = res
    articleList.value = Array.isArray(res?.list) ? res.list : []
    if (columns.value.length === 0) {
      columns.value = await blogApi.queryArticleTableHeader()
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
  window.addEventListener('article-refresh', handleRefreshEvent)
})

onBeforeUnmount(() => {
  window.removeEventListener('article-refresh', handleRefreshEvent)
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
        placeholder="搜索文章标题或标签..."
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
      empty-text="暂无文章数据"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="48" align="center" />
      <el-table-column
        v-for="col in columns"
        :key="col.prop"
        :label="col.label"
        :prop="col.prop"
        :min-width="col.prop === 'name' || col.prop === 'articlePath' ? 180 : 110"
        show-overflow-tooltip
        align="center"
      >
        <template #default="{ row }">
          <el-tag v-if="col.prop === 'tag' && row.tag" size="small" effect="light">{{ row.tag }}</el-tag>
          <span v-else>{{ formatCellValue(row, col.prop) }}</span>
        </template>
      </el-table-column>
    </el-table>

    <div v-if="pageInfo" class="table-pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="Number(pageInfo.total || 0)"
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
