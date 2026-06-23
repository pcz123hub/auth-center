<template>
  <el-dialog v-model="visible" title="角色互斥设置" width="500px">
    <div v-if="role">
      <p style="margin-bottom: 10px; color: #666">
        当前角色：<strong>{{ role.roleName }}</strong>
      </p>
      <p style="margin-bottom: 10px; font-size: 13px; color: #999">
        选择与当前角色互斥的角色（不能同时赋予同一用户）
      </p>
      <el-checkbox-group v-model="selectedExclusions">
        <el-checkbox
          v-for="r in otherRoles"
          :key="r.id"
          :label="r.id"
          :value="r.id"
          :disabled="r.id === role.id"
        >
          {{ r.roleName }} ({{ r.roleCode }})
        </el-checkbox>
      </el-checkbox-group>
    </div>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="loading" @click="submit">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed } from 'vue'
import { listRoles, getRoleExclusions, setRoleExclusion, removeRoleExclusion } from '@/api/role'
import { ElMessage } from 'element-plus'

const visible = ref(false)
const loading = ref(false)
const role = ref(null)
const allRoles = ref([])
const exclusionIds = ref([])
const selectedExclusions = ref([])

const otherRoles = computed(() => allRoles.value.filter((r) => r.id !== role.value?.id))

async function open(row) {
  role.value = row
  selectedExclusions.value = []
  visible.value = true
  const [roleRes, exclRes] = await Promise.all([
    listRoles(),
    getRoleExclusions(row.id),
  ])
  allRoles.value = roleRes.data || []
  exclusionIds.value = exclRes.data || []
  selectedExclusions.value = [...exclusionIds.value]
}

async function submit() {
  loading.value = true
  try {
    const toAdd = selectedExclusions.value.filter((id) => !exclusionIds.value.includes(id))
    const toRemove = exclusionIds.value.filter((id) => !selectedExclusions.value.includes(id))
    for (const id of toAdd) await setRoleExclusion(role.value.id, id)
    for (const id of toRemove) await removeRoleExclusion(role.value.id, id)
    ElMessage.success('互斥设置已更新')
    visible.value = false
  } finally { loading.value = false }
}

defineExpose({ open })
</script>
