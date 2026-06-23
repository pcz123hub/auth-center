<template>
  <div>
    <el-card>
      <el-form :inline="true" size="small">
        <el-form-item label="角色编码">
          <el-input v-model="query.roleCode" clearable placeholder="请输入" @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="角色名称">
          <el-input v-model="query.roleName" clearable placeholder="请输入" @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="请选择" style="width: 120px">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card style="margin-top: 10px">
      <div style="margin-bottom: 10px">
        <el-button type="primary" size="small" @click="openCreate">新增角色</el-button>
      </div>
      <el-table :data="roles" v-loading="loading" border stripe size="small" row-key="id">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="roleCode" label="角色编码" width="140" />
        <el-table-column prop="roleName" label="角色名称" width="160" />
        <el-table-column prop="remark" label="备注" min-width="200" />
        <el-table-column prop="roleSort" label="排序" width="60" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="280">
          <template #default="{ row }">
            <el-link type="primary" :underline="false" @click="openEdit(row)">编辑</el-link>
            <el-divider direction="vertical" />
            <el-link type="primary" :underline="false" @click="openPerms(row)">权限分配</el-link>
            <el-divider direction="vertical" />
            <el-link type="primary" :underline="false" @click="openExclusions(row)">互斥设置</el-link>
            <el-divider direction="vertical" />
            <el-link type="danger" :underline="false" @click="handleDelete(row)">删除</el-link>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        layout="total, prev, pager, next, sizes"
        style="margin-top: 10px; justify-content: flex-end"
        @current-change="fetchRoles"
        @size-change="fetchRoles"
      />
    </el-card>

    <RoleDialog ref="dialogRef" @saved="fetchRoles" />
    <PermAssignDialog ref="permAssignRef" />
    <RoleExclusionDialog ref="exclusionRef" />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { pageRoles, deleteRole } from '@/api/role'
import { ElMessage, ElMessageBox } from 'element-plus'
import RoleDialog from './RoleDialog.vue'
import PermAssignDialog from './PermAssignDialog.vue'
import RoleExclusionDialog from './RoleExclusionDialog.vue'

const roles = ref([])
const total = ref(0)
const loading = ref(false)
const dialogRef = ref(null)
const permAssignRef = ref(null)
const exclusionRef = ref(null)

const query = reactive({ page: 1, size: 10, roleCode: '', roleName: '', status: null })

function search() { query.page = 1; fetchRoles() }
function resetQuery() { query.roleCode = ''; query.roleName = ''; query.status = null; search() }

async function fetchRoles() {
  loading.value = true
  try {
    const params = {}
    Object.entries(query).forEach(([k, v]) => { if (v !== '' && v !== null && v !== undefined) params[k] = v })
    const res = await pageRoles(params)
    roles.value = res.data.records || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}

function openCreate() { dialogRef.value?.open() }
function openEdit(row) { dialogRef.value?.open(row) }
function openPerms(row) { permAssignRef.value?.open(row) }
function openExclusions(row) { exclusionRef.value?.open(row) }

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除角色「${row.roleName}」吗？`, '提示', { type: 'warning' })
  await deleteRole(row.id)
  ElMessage.success('删除成功')
  fetchRoles()
}

onMounted(fetchRoles)
</script>
