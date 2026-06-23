<template>
  <div>
    <el-card>
      <div style="margin-bottom: 10px">
        <el-button type="primary" size="small" @click="openCreate(null)">新增目录</el-button>
      </div>
      <el-table :data="permTree" v-loading="loading" border stripe size="small" row-key="id" default-expand-all :tree-props="{ children: 'children' }">
        <el-table-column prop="permName" label="名称" min-width="160" />
        <el-table-column prop="permCode" label="权限标识" width="140" />
        <el-table-column label="类型" width="80">
          <template #default="{ row }">
            <el-tag :type="typeTag(row.permType)" size="small">
              {{ { 1: '目录', 2: '菜单', 3: '按钮', 4: '接口' }[row.permType] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路径" width="160" />
        <el-table-column prop="component" label="组件" width="180" />
        <el-table-column prop="icon" label="图标" width="80" />
        <el-table-column prop="sort" label="排序" width="60" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '显示' : '隐藏' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="160">
          <template #default="{ row }">
            <el-link type="primary" :underline="false" @click="openCreate(row)">新增</el-link>
            <el-divider direction="vertical" />
            <el-link type="primary" :underline="false" @click="openEdit(row)">编辑</el-link>
            <el-divider direction="vertical" />
            <el-link type="danger" :underline="false" @click="handleDelete(row)">删除</el-link>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <MenuDialog ref="dialogRef" @saved="fetchTree" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getPermissionTree, deletePermission } from '@/api/permission'
import { ElMessage, ElMessageBox } from 'element-plus'
import MenuDialog from './MenuDialog.vue'

const permTree = ref([])
const loading = ref(false)
const dialogRef = ref(null)

function typeTag(t) {
  return { 1: '', 2: 'primary', 3: 'warning', 4: 'info' }[t] || ''
}

async function fetchTree() {
  loading.value = true
  try {
    const res = await getPermissionTree()
    permTree.value = res.data || []
  } finally { loading.value = false }
}

function openCreate(parent) { dialogRef.value?.open(null, parent) }
function openEdit(row) { dialogRef.value?.open(row) }

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除「${row.permName}」吗？`, '提示', { type: 'warning' })
  await deletePermission(row.id)
  ElMessage.success('删除成功')
  fetchTree()
}

onMounted(fetchTree)
</script>
