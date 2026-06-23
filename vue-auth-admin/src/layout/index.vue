<template>
  <el-container style="height: 100vh">
    <el-aside :width="isCollapse ? '64px' : '220px'" class="aside">
      <div class="logo">{{ isCollapse ? '认证' : '统一认证与权限管理中心' }}</div>
      <Sidebar :menus="menus" :isCollapse="isCollapse" />
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon :size="20" style="cursor: pointer; color: #6366f1" @click="toggleCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/" style="margin-left: 16px">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="route.meta.title">{{ route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              {{ userStore.userInfo?.realName || userStore.userInfo?.username }}
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="changePwd">修改密码</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>

  <ChangePasswordDialog ref="changePwdRef" />
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import Sidebar from './components/Sidebar.vue'
import ChangePasswordDialog from './components/ChangePasswordDialog.vue'
import { logout as logoutApi } from '@/api/auth'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const changePwdRef = ref(null)

const menus = computed(() => userStore.menus)
const isCollapse = ref(false)

function toggleCollapse() { isCollapse.value = !isCollapse.value }

function handleCommand(cmd) {
  if (cmd === 'changePwd') changePwdRef.value?.open()
  if (cmd === 'logout') handleLogout()
}

async function handleLogout() {
  try { await logoutApi() } catch {}
  await userStore.logout()
  router.push('/login')
}

onMounted(async () => {
  if (localStorage.getItem('token')) {
    try { await userStore.fetchUserInfo() } catch {}
  }
})
</script>

<style scoped>
.aside {
  background: linear-gradient(180deg, #4f46e5 0%, #4338ca 40%, #3730a3 100%);
  overflow-y: auto; overflow-x: hidden;
  transition: width 0.3s;
}
.aside::-webkit-scrollbar { width: 4px; }
.aside::-webkit-scrollbar-thumb { background: rgba(255,255,255,0.25); border-radius: 2px; }
.logo {
  height: 56px; display: flex; align-items: center; justify-content: center;
  color: #fff; font-size: 16px; font-weight: 700;
  border-bottom: 1px solid rgba(255,255,255,0.12);
  white-space: nowrap; overflow: hidden;
  letter-spacing: 1px;
}
.header {
  display: flex; align-items: center; justify-content: space-between;
  background: #fff; border-bottom: 1px solid #e8e8ef; padding: 0 20px;
  box-shadow: 0 1px 3px rgba(99,102,241,0.06);
}
.header-left { display: flex; align-items: center; }
.header-right { display: flex; align-items: center; }
.user-info { cursor: pointer; display: flex; align-items: center; gap: 4px; color: #4f46e5; font-weight: 500; }
.main { background: #f5f5fa; min-height: 0; }
</style>
