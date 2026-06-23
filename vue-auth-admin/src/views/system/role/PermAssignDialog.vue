<template>
  <el-dialog v-model="visible" title="权限分配" width="500px">
    <div v-if="role">
      <p style="margin-bottom: 10px; color: #666">角色：<strong>{{ role.roleName }}</strong></p>
      <el-tree
        ref="treeRef"
        :data="permTree"
        :props="{ label: 'permName', children: 'children' }"
        show-checkbox
        node-key="id"
        default-expand-all
        :check-strictly="false"
      />
    </div>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="loading" @click="submit">确认</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref } from 'vue'
import { getRolePermissions, assignPermissions } from '@/api/role'
import { getPermissionTree } from '@/api/permission'
import { ElMessage } from 'element-plus'

const visible = ref(false)
const loading = ref(false)
const role = ref(null)
const permTree = ref([])
const treeRef = ref(null)

async function open(row) {
  role.value = row
  visible.value = true
  const [treeRes, permRes] = await Promise.all([
    getPermissionTree(),
    getRolePermissions(row.id),
  ])
  permTree.value = treeRes.data || []
  const permIds = permRes.data || []
  setTimeout(() => {
    treeRef.value?.setCheckedKeys([])
    permIds.forEach((id) => treeRef.value?.setChecked(id, true, false))
  }, 100)
}

async function submit() {
  loading.value = true
  try {
    const checkedIds = treeRef.value?.getCheckedKeys(false) || []
    const halfCheckedIds = treeRef.value?.getHalfCheckedKeys() || []
    const permIds = [...new Set([...checkedIds, ...halfCheckedIds])]
    await assignPermissions({ roleId: role.value.id, permissionIds: permIds })
    ElMessage.success('权限分配成功')
    visible.value = false
  } finally { loading.value = false }
}

defineExpose({ open })
</script>
