<template>
  <el-dialog v-model="visible" title="分配角色" width="500px">
    <div v-if="user">
      <p style="margin-bottom: 10px; color: #666">用户：<strong>{{ user.username }}</strong></p>
      <el-checkbox-group v-model="selectedRoles">
        <el-checkbox v-for="r in allRoles" :key="r.id" :label="r.id" :value="r.id">
          {{ r.roleName }} ({{ r.roleCode }})
        </el-checkbox>
      </el-checkbox-group>
    </div>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="loading" @click="submit">确认</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref } from 'vue'
import { getUserRoles, assignRoles } from '@/api/user'
import { listRoles } from '@/api/role'
import { ElMessage } from 'element-plus'

const emit = defineEmits(['saved'])
const visible = ref(false)
const loading = ref(false)
const user = ref(null)
const allRoles = ref([])
const selectedRoles = ref([])

async function open(row) {
  user.value = row
  selectedRoles.value = []
  visible.value = true
  const [roleRes, userRoleRes] = await Promise.all([
    listRoles(),
    getUserRoles(row.id),
  ])
  allRoles.value = roleRes.data || []
  selectedRoles.value = userRoleRes.data || []
}

async function submit() {
  loading.value = true
  try {
    await assignRoles({ userId: user.value.id, roleIds: selectedRoles.value })
    ElMessage.success('角色分配成功')
    visible.value = false
    emit('saved')
  } finally { loading.value = false }
}

defineExpose({ open })
</script>
