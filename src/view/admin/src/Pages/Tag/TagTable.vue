<script lang='ts' setup>
import {computed, onBeforeMount, onBeforeUnmount, onMounted, ref} from 'vue'
import {tagStore} from '@/stores/tag'
import * as blogApi from "@/api/BlogApi"
import {formatCellValue} from '@/utils/format'

const store = tagStore()
const tagList = ref<any[]>([])
const tagTableHeader = ref<Record<string, string>>({})
const loading = ref(false)
const keyword = ref('')

const emit = defineEmits(['check'])

const filteredList = computed(() => {
  const q = keyword.value.trim().toLowerCase()
  if (!q) return tagList.value
  return tagList.value.filter((row) =>
    String(row.articleTag || '').toLowerCase().includes(q)
  )
})

async function loadData() {
  loading.value = true
  try {
    const res = await store.queryManyTag(1, 999)
    tagList.value = Array.isArray(res?.result) ? res.result : (Array.isArray(res?.result?.list) ? res.result.list : [])
    if (Object.keys(tagTableHeader.value).length === 0) {
      tagTableHeader.value = (await blogApi.queryTagsTableHeader()) || {}
    }
  } finally {
    loading.value = false
  }
}

onBeforeMount(loadData)

onMounted(() => {
  window.addEventListener('tag-refresh', loadData)
})

onBeforeUnmount(() => {
  window.removeEventListener('tag-refresh', loadData)
})

function handleSelectionChange(selection: any) {
  emit('check', selection)
}
</script>

<template>
  <div class="table-card">
    <div class="table-toolbar">
      <el-input
        v-model="keyword"
        placeholder="搜索标签名称..."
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
      empty-text="暂无标签数据"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="48" align="center" />
      <el-table-column
        v-for="(value, key) in tagTableHeader"
        :key="key"
        :label="value"
        :prop="String(key)"
        :min-width="String(key) === 'articleTag' ? 160 : 140"
        show-overflow-tooltip
        align="center"
      >
        <template #default="{ row }">
          <el-tag v-if="String(key) === 'articleTag' && row.articleTag" size="small" effect="light">
            {{ row.articleTag }}
          </el-tag>
          <span v-else>{{ formatCellValue(row, String(key)) }}</span>
        </template>
      </el-table-column>
    </el-table>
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
</style>
