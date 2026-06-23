<template>
  <div>
    <el-card>
      <el-form :inline="true" size="small">
        <el-form-item label="用户名">
          <el-input v-model="query.username" clearable placeholder="请输入" @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="query.realName" clearable placeholder="请输入" @keyup.enter="search" />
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
        <el-button type="primary" size="small" @click="openCreate">新增用户</el-button>
      </div>
      <el-table :data="users" v-loading="loading" border stripe size="small">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="真实姓名" width="120" />
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="userType" label="类型" width="80">
          <template #default="{ row }">{{ row.userType === 0 ? '系统' : '普通' }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-switch :model-value="row.status === 1" @change="(v) => toggleStatus(row, v)" />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" fixed="right" min-width="220">
          <template #default="{ row }">
            <el-link type="primary" :underline="false" @click="openEdit(row)">编辑</el-link>
            <el-divider direction="vertical" />
            <el-link type="primary" :underline="false" @click="openRoles(row)">角色</el-link>
            <el-divider direction="vertical" />
            <el-link type="primary" :underline="false" @click="openResetPwd(row)">重置密码</el-link>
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
        @current-change="fetchUsers"
        @size-change="fetchUsers"
      />
    </el-card>

    <UserDialog ref="dialogRef" @saved="fetchUsers" />
    <RoleAssignDialog ref="roleAssignRef" @saved="fetchUsers" />
    <ResetPwdDialog ref="resetPwdRef" />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { pageUsers, deleteUser, updateUserStatus } from '@/api/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import UserDialog from './UserDialog.vue'
import RoleAssignDialog from './RoleAssignDialog.vue'
import ResetPwdDialog from './ResetPwdDialog.vue'

const users = ref([])
const total = ref(0)
const loading = ref(false)

const query = reactive({ page: 1, size: 10, username: '', realName: '', status: null })

const dialogRef = ref(null)
const roleAssignRef = ref(null)
const resetPwdRef = ref(null)

function search() { query.page = 1; fetchUsers() }
function resetQuery() { query.username = ''; query.realName = ''; query.status = null; search() }

async function fetchUsers() {
  loading.value = true
  try {
    const res = await pageUsers({ ...query })
    users.value = res.data.records || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}

function openCreate() { dialogRef.value?.open() }
function openEdit(row) { dialogRef.value?.open(row) }
function openRoles(row) { roleAssignRef.value?.open(row) }
function openResetPwd(row) { resetPwdRef.value?.open(row) }

async function toggleStatus(row, val) {
  try {
    await updateUserStatus(row.id, val ? 1 : 0)
    ElMessage.success(val ? '已启用' : '已禁用')
    fetchUsers()
  } catch {}
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除用户「${row.username}」吗？`, '提示', { type: 'warning' })
  await deleteUser(row.id)
  ElMessage.success('删除成功')
  fetchUsers()
}

onMounted(fetchUsers)
</script>
