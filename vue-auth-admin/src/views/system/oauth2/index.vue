<template>
  <div>
    <el-card>
      <div style="margin-bottom: 10px">
        <el-button type="primary" size="small" @click="openCreate">新增客户端</el-button>
      </div>
      <el-table :data="clients" v-loading="loading" border stripe size="small">
        <el-table-column prop="clientId" label="客户端ID" width="140" />
        <el-table-column prop="clientName" label="名称" width="160" />
        <el-table-column prop="grantTypes" label="授权类型" width="200" />
        <el-table-column prop="redirectUris" label="回调地址" width="200" show-overflow-tooltip />
        <el-table-column prop="accessTokenValidity" label="Token有效期(秒)" width="140" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="160">
          <template #default="{ row }">
            <el-link type="primary" :underline="false" @click="openEdit(row)">编辑</el-link>
            <el-divider direction="vertical" />
            <el-link type="danger" :underline="false" @click="handleDelete(row)">删除</el-link>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <ClientDialog ref="dialogRef" @saved="fetchClients" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { listClients, deleteClient } from '@/api/oauth2'
import { ElMessage, ElMessageBox } from 'element-plus'
import ClientDialog from './ClientDialog.vue'

const clients = ref([])
const loading = ref(false)
const dialogRef = ref(null)

async function fetchClients() {
  loading.value = true
  try {
    const res = await listClients()
    clients.value = res.data || []
  } finally { loading.value = false }
}

function openCreate() { dialogRef.value?.open() }
function openEdit(row) { dialogRef.value?.open(row) }

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除客户端「${row.clientName}」吗？`, '提示', { type: 'warning' })
  await deleteClient(row.id)
  ElMessage.success('删除成功')
  fetchClients()
}

onMounted(fetchClients)
</script>
