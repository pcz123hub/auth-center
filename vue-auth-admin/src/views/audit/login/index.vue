<template>
  <div>
    <el-card>
      <el-form :inline="true" size="small">
        <el-form-item label="用户名">
          <el-input v-model="query.username" clearable placeholder="请输入" @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="登录类型">
          <el-select v-model="query.loginType" clearable placeholder="请选择" style="width: 120px">
            <el-option label="登录" value="LOGIN" />
            <el-option label="登出" value="LOGOUT" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker v-model="query.startTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" placeholder="选择日期" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker v-model="query.endTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" placeholder="选择日期" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card style="margin-top: 10px">
      <el-table :data="records" v-loading="loading" border stripe size="small">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="loginType" label="类型" width="80">
          <template #default="{ row }">
            <el-tag :type="row.loginType === 'LOGIN' ? 'success' : 'info'" size="small">
              {{ row.loginType === 'LOGIN' ? '登录' : '登出' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="clientType" label="客户端" width="80">
          <template #default="{ row }">{{ row.clientType }}</template>
        </el-table-column>
        <el-table-column prop="ipAddress" label="IP" width="140" />
        <el-table-column prop="userAgent" label="User-Agent" min-width="200" show-overflow-tooltip />
        <el-table-column prop="success" label="成功" width="70">
          <template #default="{ row }">
            <el-tag :type="row.success === 1 ? 'success' : 'danger'" size="small">
              {{ row.success === 1 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="failReason" label="失败原因" width="160" show-overflow-tooltip />
        <el-table-column prop="createTime" label="时间" width="170" />
      </el-table>
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        layout="total, prev, pager, next, sizes"
        style="margin-top: 10px; justify-content: flex-end"
        @current-change="fetchRecords"
        @size-change="fetchRecords"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { pageLoginRecords } from '@/api/audit'

const records = ref([])
const total = ref(0)
const loading = ref(false)

const query = reactive({ page: 1, size: 10, username: '', loginType: '', startTime: '', endTime: '' })

function search() { query.page = 1; fetchRecords() }
function resetQuery() { query.username = ''; query.loginType = ''; query.startTime = ''; query.endTime = ''; search() }

async function fetchRecords() {
  loading.value = true
  try {
    const params = {}
    Object.entries(query).forEach(([k, v]) => { if (v !== '' && v !== null) params[k] = v })
    const res = await pageLoginRecords(params)
    records.value = res.data.records || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}

onMounted(fetchRecords)
</script>
