<template>
  <div>
    <el-card>
      <el-form :inline="true" size="small">
        <el-form-item label="日志类型">
          <el-select v-model="query.logType" clearable placeholder="请选择" style="width: 120px">
            <el-option label="登录" value="LOGIN" />
            <el-option label="权限" value="PERMISSION" />
            <el-option label="操作" value="OPERATION" />
          </el-select>
        </el-form-item>
        <el-form-item label="用户名">
          <el-input v-model="query.username" clearable placeholder="请输入" @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="IP地址">
          <el-input v-model="query.ipAddress" clearable placeholder="请输入" @keyup.enter="search" />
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
      <el-table :data="logs" v-loading="loading" border stripe size="small">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="logType" label="类型" width="80">
          <template #default="{ row }">
            <el-tag :type="row.logType === 'LOGIN' ? '' : row.logType === 'PERMISSION' ? 'warning' : 'primary'" size="small">
              {{ { LOGIN: '登录', PERMISSION: '权限', OPERATION: '操作' }[row.logType] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="action" label="操作" min-width="160" />
        <el-table-column prop="resourceType" label="资源类型" width="100" />
        <el-table-column prop="requestMethod" label="方法" width="80" />
        <el-table-column prop="requestUrl" label="URL" width="200" show-overflow-tooltip />
        <el-table-column prop="ipAddress" label="IP" width="140" />
        <el-table-column prop="resultCode" label="结果码" width="80" />
        <el-table-column prop="duration" label="耗时(ms)" width="80" />
        <el-table-column prop="createTime" label="操作时间" width="170" />
      </el-table>
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        layout="total, prev, pager, next, sizes"
        style="margin-top: 10px; justify-content: flex-end"
        @current-change="fetchLogs"
        @size-change="fetchLogs"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { pageAuditLogs } from '@/api/audit'

const logs = ref([])
const total = ref(0)
const loading = ref(false)

const query = reactive({ page: 1, size: 10, logType: '', username: '', ipAddress: '', startTime: '', endTime: '' })

function search() { query.page = 1; fetchLogs() }
function resetQuery() {
  query.logType = ''; query.username = ''; query.ipAddress = ''; query.startTime = ''; query.endTime = ''
  search()
}

async function fetchLogs() {
  loading.value = true
  try {
    const params = {}
    Object.entries(query).forEach(([k, v]) => { if (v !== '' && v !== null) params[k] = v })
    const res = await pageAuditLogs(params)
    logs.value = res.data.records || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}

onMounted(fetchLogs)
</script>
