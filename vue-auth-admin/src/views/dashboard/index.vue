<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="never" class="stat-card">
          <div class="stat-item">
            <div class="stat-icon" style="background: #eef2ff; color: #6366f1">
              <el-icon :size="24"><UserFilled /></el-icon>
            </div>
            <div>
              <div class="stat-value">{{ stats.userCount }}</div>
              <div class="stat-label">用户总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never" class="stat-card">
          <div class="stat-item">
            <div class="stat-icon" style="background: #f0fdf4; color: #22c55e">
              <el-icon :size="24"><Avatar /></el-icon>
            </div>
            <div>
              <div class="stat-value">{{ stats.roleCount }}</div>
              <div class="stat-label">角色总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never" class="stat-card">
          <div class="stat-item">
            <div class="stat-icon" style="background: #fef2f2; color: #ef4444">
              <el-icon :size="24"><Lock /></el-icon>
            </div>
            <div>
              <div class="stat-value">{{ stats.permCount }}</div>
              <div class="stat-label">权限总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never" class="stat-card">
          <div class="stat-item">
            <div class="stat-icon" style="background: #fefce8; color: #f59e0b">
              <el-icon :size="24"><Monitor /></el-icon>
            </div>
            <div>
              <div class="stat-value">{{ stats.onlineCount }}</div>
              <div class="stat-label">在线用户</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" style="margin-top: 20px; border: 1px solid #e8e8ef; border-radius: 10px">
      <template #header>
        <span style="color: #1a1a1a; font-weight: 600; font-size: 15px;">欢迎使用</span>
      </template>
      <div style="padding: 8px 0; line-height: 2">
        <p>当前用户：<strong style="color: #4f46e5">{{ userStore.userInfo?.realName || userStore.userInfo?.username }}</strong></p>
        <p>角色：
          <el-tag size="small" v-for="r in (userStore.userInfo?.roles || [])" :key="r" style="margin-right: 6px; background: #eef2ff; border-color: #c7d2fe; color: #4f46e5; border-radius: 4px;">
            {{ r }}
          </el-tag>
          <span v-if="!userStore.userInfo?.roles?.length" style="color: #999">-</span>
        </p>
        <p style="color: #666">权限数：<strong>{{ userStore.permissions.length }}</strong> 项</p>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getStats } from '@/api/dashboard'

const userStore = useUserStore()
const stats = reactive({
  userCount: '-',
  roleCount: '-',
  permCount: '-',
  onlineCount: '-',
})

onMounted(async () => {
  try {
    const res = await getStats()
    Object.assign(stats, res.data)
  } catch {}
})
</script>

<style scoped>
.stat-card {
  border: 1px solid #e8e8ef; border-radius: 10px;
}
.stat-item { display: flex; align-items: center; gap: 16px; padding: 8px 0; }
.stat-icon { width: 48px; height: 48px; border-radius: 12px; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.stat-value { font-size: 28px; font-weight: 700; color: #1a1a1a; }
.stat-label { font-size: 13px; color: #888; margin-top: 2px; }
</style>
