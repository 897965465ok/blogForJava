<script lang='ts' setup>
import {computed, onBeforeMount, onBeforeUnmount, onMounted, ref} from 'vue'
import * as blogApi from '@/api/BlogApi'
import {formatDateTime, getStatusMeta} from '@/utils/format'

const menuList = ref<any[]>([])
const loading = ref(false)
const keyword = ref('')

const emit = defineEmits(['check'])

const generate = (result: any): any[] => {
  if (Array.isArray(result)) {
    return result.map((item: any) => ({
      ...item,
      children: generate(item.children),
    }))
  }
  return []
}

const filterTree = (nodes: any[], q: string): any[] => {
  if (!q) return nodes
  const res: any[] = []
  for (const node of nodes) {
    const matched =
      String(node.menuName || '').toLowerCase().includes(q) ||
      String(node.perms || '').toLowerCase().includes(q)
    const filteredChildren = filterTree(node.children || [], q)
    if (matched || filteredChildren.length > 0) {
      res.push({ ...node, children: filteredChildren })
    }
  }
  return res
}

const filteredMenu = computed(() => filterTree(menuList.value, keyword.value.trim().toLowerCase()))

async function loadData() {
  loading.value = true
  try {
    const {result} = await blogApi.getRouter()
    menuList.value = generate(result)
  } finally {
    loading.value = false
  }
}

onBeforeMount(loadData)

onMounted(() => {
  window.addEventListener('menu-refresh', loadData)
})

onBeforeUnmount(() => {
  window.removeEventListener('menu-refresh', loadData)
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
        placeholder="搜索菜单名称或权限标识..."
        clearable
        style="max-width: 280px"
        prefix-icon="Search"
      />
      <el-button icon="Refresh" @click="loadData()">刷新</el-button>
    </div>

    <el-table
      v-loading="loading"
      row-key="menuId"
      :data="filteredMenu"
      class="modern-table"
      default-expand-all
      empty-text="暂无菜单数据"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="48" align="center" />
      <el-table-column prop="menuName" label="菜单名称" min-width="180" show-overflow-tooltip />
      <el-table-column prop="menuId" label="菜单编号" min-width="120" show-overflow-tooltip align="center" />
      <el-table-column prop="orderNum" label="排序" width="80" align="center" />
      <el-table-column prop="perms" label="权限标识" min-width="150" show-overflow-tooltip align="center">
        <template #default="{ row }">
          <el-tag v-if="row.perms" size="small" type="info" effect="plain">{{ row.perms }}</el-tag>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="getStatusMeta(row.status).type" size="small" effect="light">
            {{ getStatusMeta(row.status).text }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" min-width="160" align="center">
        <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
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
