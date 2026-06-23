<template>
  <el-dialog v-model="visible" :title="isEdit ? '编辑菜单' : '新增菜单/权限'" width="550px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-form-item label="上级菜单">
        <el-tree-select
          v-model="form.parentId"
          :data="treeData"
          :props="{ label: 'permName', value: 'id' }"
          placeholder="顶级目录"
          clearable
          style="width: 100%"
          check-strictly
        />
      </el-form-item>
      <el-form-item label="名称" prop="permName">
        <el-input v-model="form.permName" />
      </el-form-item>
      <el-form-item label="权限标识">
        <el-input v-model="form.permCode" placeholder="如 sys:user:list" />
      </el-form-item>
      <el-form-item label="类型" prop="permType">
        <el-radio-group v-model="form.permType">
          <el-radio :value="1">目录</el-radio>
          <el-radio :value="2">菜单</el-radio>
          <el-radio :value="3">按钮</el-radio>
          <el-radio :value="4">接口</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="路由路径" v-if="form.permType <= 2">
        <el-input v-model="form.path" placeholder="如 /system/user" />
      </el-form-item>
      <el-form-item label="组件路径" v-if="form.permType === 2">
        <el-input v-model="form.component" placeholder="如 /system/user/index.vue" />
      </el-form-item>
      <el-form-item label="图标" v-if="form.permType <= 2">
        <el-input v-model="form.icon" />
      </el-form-item>
      <el-form-item label="排序">
        <el-input-number v-model="form.sort" :min="0" />
      </el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="form.status">
          <el-radio :value="1">显示</el-radio>
          <el-radio :value="0">隐藏</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="form.remark" type="textarea" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="loading" @click="submit">确认</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { getPermissionTree, createPermission, updatePermission } from '@/api/permission'
import { ElMessage } from 'element-plus'

const emit = defineEmits(['saved'])
const visible = ref(false)
const loading = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const treeData = ref([])

const form = reactive({
  id: null, parentId: 0, permName: '', permCode: '', permType: 2,
  path: '', component: '', icon: '', sort: 0, status: 1, remark: '',
})

const rules = { permName: [{ required: true, message: '请输入名称', trigger: 'blur' }] }

async function open(row, parent) {
  const res = await getPermissionTree()
  treeData.value = [{ id: 0, permName: '顶级目录', children: res.data || [] }]

  if (row) {
    isEdit.value = true
    Object.assign(form, row)
  } else {
    isEdit.value = false
    Object.assign(form, { id: null, parentId: parent?.id || 0, permName: '', permCode: '', permType: 2, path: '', component: '', icon: '', sort: 0, status: 1, remark: '' })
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
      await updatePermission(form)
      ElMessage.success('更新成功')
    } else {
      await createPermission(form)
      ElMessage.success('创建成功')
    }
    visible.value = false
    emit('saved')
  } finally { loading.value = false }
}

defineExpose({ open })
</script>
