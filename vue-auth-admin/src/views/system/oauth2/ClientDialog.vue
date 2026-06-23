<template>
  <el-dialog v-model="visible" :title="isEdit ? '编辑客户端' : '新增客户端'" width="550px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
      <el-form-item label="客户端ID" prop="clientId">
        <el-input v-model="form.clientId" :disabled="isEdit" />
      </el-form-item>
      <el-form-item label="客户端密钥" prop="clientSecret" v-if="!isEdit">
        <el-input v-model="form.clientSecret" />
      </el-form-item>
      <el-form-item label="名称" prop="clientName">
        <el-input v-model="form.clientName" />
      </el-form-item>
      <el-form-item label="授权类型" prop="grantTypes">
        <el-checkbox-group v-model="grantTypeList">
          <el-checkbox label="authorization_code" value="authorization_code">授权码</el-checkbox>
          <el-checkbox label="password" value="password">密码</el-checkbox>
          <el-checkbox label="client_credentials" value="client_credentials">客户端凭证</el-checkbox>
          <el-checkbox label="refresh_token" value="refresh_token">刷新Token</el-checkbox>
        </el-checkbox-group>
      </el-form-item>
      <el-form-item label="回调地址">
        <el-input v-model="form.redirectUris" placeholder="多个地址用逗号分隔" />
      </el-form-item>
      <el-form-item label="授权范围">
        <el-input v-model="form.scopes" placeholder="如 read,write" />
      </el-form-item>
      <el-form-item label="Token有效期(秒)">
        <el-input-number v-model="form.accessTokenValidity" :min="300" />
      </el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="form.status">
          <el-radio :value="1">启用</el-radio>
          <el-radio :value="0">禁用</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="loading" @click="submit">确认</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive, ref, watch } from 'vue'
import { createClient, updateClient } from '@/api/oauth2'
import { ElMessage } from 'element-plus'

const emit = defineEmits(['saved'])
const visible = ref(false)
const loading = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const grantTypeList = ref([])

const form = reactive({
  id: null, clientId: '', clientSecret: '', clientName: '', grantTypes: '',
  redirectUris: '', scopes: '', accessTokenValidity: 3600, refreshTokenValidity: 2592000, status: 1,
})

const rules = {
  clientId: [{ required: true, message: '请输入客户端ID', trigger: 'blur' }],
  clientName: [{ required: true, message: '请输入客户端名称', trigger: 'blur' }],
  clientSecret: [{ required: true, message: '请输入客户端密钥', trigger: 'blur' }],
}

watch(grantTypeList, (val) => { form.grantTypes = val.join(',') })

function open(row) {
  if (row) {
    isEdit.value = true
    Object.assign(form, row)
    grantTypeList.value = row.grantTypes ? row.grantTypes.split(',') : []
  } else {
    isEdit.value = false
    Object.assign(form, { id: null, clientId: '', clientSecret: '', clientName: '', grantTypes: '', redirectUris: '', scopes: '', accessTokenValidity: 3600, refreshTokenValidity: 2592000, status: 1 })
    grantTypeList.value = []
  }
  visible.value = true
  formRef.value?.clearValidate()
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => {})
  if (!valid) return
  loading.value = true
  try {
    if (isEdit.value) {
      await updateClient(form)
      ElMessage.success('更新成功')
    } else {
      await createClient(form)
      ElMessage.success('创建成功')
    }
    visible.value = false
    emit('saved')
  } finally { loading.value = false }
}

defineExpose({ open })
</script>
