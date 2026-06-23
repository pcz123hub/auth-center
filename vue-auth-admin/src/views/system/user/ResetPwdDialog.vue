<template>
  <el-dialog v-model="visible" title="重置密码" width="420px">
    <div v-if="user">
      <p style="margin-bottom: 10px">用户：<strong>{{ user.username }}</strong></p>
      <el-form ref="formRef" :model="form" :rules="rules">
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="form.newPassword" type="password" show-password />
        </el-form-item>
      </el-form>
    </div>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="loading" @click="submit">确认</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { resetPassword } from '@/api/user'
import { ElMessage } from 'element-plus'

const visible = ref(false)
const loading = ref(false)
const user = ref(null)
const formRef = ref(null)
const form = reactive({ newPassword: '' })
const rules = { newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }] }

function open(row) {
  user.value = row
  form.newPassword = ''
  visible.value = true
  formRef.value?.clearValidate()
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => {})
  if (!valid) return
  loading.value = true
  try {
    await resetPassword(user.value.id, form.newPassword)
    ElMessage.success('密码已重置')
    visible.value = false
  } finally { loading.value = false }
}

defineExpose({ open })
</script>
