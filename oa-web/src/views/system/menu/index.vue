<template>
  <div class="menu-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>菜单管理</span>
          <el-button type="primary" size="small" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增菜单
          </el-button>
        </div>
      </template>
      <el-table
        :data="tableData"
        stripe
        style="width: 100%"
        row-key="id"
        default-expand-all
        v-loading="loading"
      >
        <el-table-column prop="menuName" label="菜单名称" />
        <el-table-column prop="path" label="路由路径" />
        <el-table-column prop="component" label="组件路径" />
        <el-table-column prop="icon" label="图标" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="menuType" label="类型">
          <template #default="{ row }">
            <el-tag :type="getMenuTypeTag(row.menuType)">
              {{ getMenuTypeName(row.menuType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="visible" label="显示">
          <template #default="{ row }">
            <el-tag :type="row.visible === 1 ? 'success' : 'info'">
              {{ row.visible === 1 ? '显示' : '隐藏' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleAddChild(row)">新增下级</el-button>
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        @keyup.enter.prevent="handleSubmit"
      >
        <el-form-item label="上级菜单" prop="parentId">
          <el-tree-select
            v-model="form.parentId"
            :data="menuOptions"
            :props="{ label: 'menuName', value: 'id', children: 'children' }"
            check-strictly
            placeholder="请选择上级菜单"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="form.menuName" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="菜单类型" prop="menuType">
          <el-select v-model="form.menuType" placeholder="请选择菜单类型" style="width: 100%">
            <el-option label="目录" value="catalog" />
            <el-option label="菜单" value="menu" />
            <el-option label="按钮" value="button" />
          </el-select>
        </el-form-item>
        <el-form-item label="路由路径" prop="path" v-if="form.menuType !== 'button'">
          <el-input v-model="form.path" placeholder="请输入路由路径，如：/system/user" />
        </el-form-item>
        <el-form-item label="组件路径" prop="component" v-if="form.menuType === 'menu'">
          <el-input v-model="form.component" placeholder="请输入组件路径，如：system/user/index" />
        </el-form-item>
        <el-form-item label="图标" prop="icon" v-if="form.menuType !== 'button'">
          <el-input v-model="form.icon" placeholder="请输入图标名称，如：User、Setting" />
        </el-form-item>
        <el-form-item label="权限标识" prop="perms" v-if="form.menuType === 'button'">
          <el-input v-model="form.perms" placeholder="请输入权限标识，如：system:user:add" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="是否显示" prop="visible">
          <el-radio-group v-model="form.visible">
            <el-radio :value="1">显示</el-radio>
            <el-radio :value="0">隐藏</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox, FormInstance, FormRules } from 'element-plus'
import { getMenuTree, addMenu, updateMenu, deleteMenu, Menu } from '@/api/menu'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const formRef = ref<FormInstance>()

const tableData = ref<Menu[]>([])
const menuOptions = ref<Menu[]>([])

const isEdit = ref(false)

const defaultForm = {
  parentId: 0,
  menuName: '',
  menuType: 'menu',
  path: '',
  component: '',
  icon: '',
  perms: '',
  sort: 0,
  visible: 1,
  status: 1
}

const form = reactive<Menu>({ ...defaultForm })

const dialogTitle = computed(() => (isEdit.value ? '编辑菜单' : '新增菜单'))

const rules: FormRules = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  menuType: [{ required: true, message: '请选择菜单类型', trigger: 'change' }]
}

const getMenuTypeTag = (type: string) => {
  switch (type) {
    case 'catalog':
      return 'primary'
    case 'menu':
      return 'success'
    default:
      return 'warning'
  }
}

const getMenuTypeName = (type: string) => {
  switch (type) {
    case 'catalog':
      return '目录'
    case 'menu':
      return '菜单'
    default:
      return '按钮'
  }
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getMenuTree()
    tableData.value = res.data || []
    menuOptions.value = [
      { id: 0, menuName: '顶级菜单', menuType: 'catalog', children: res.data || [] } as any
    ]
  } catch (error) {
    console.error('获取菜单列表失败:', error)
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  Object.assign(form, defaultForm)
}

const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

const handleAddChild = (row: Menu) => {
  resetForm()
  isEdit.value = false
  form.parentId = row.id
  dialogVisible.value = true
}

const handleEdit = (row: Menu) => {
  resetForm()
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = (row: Menu) => {
  ElMessageBox.confirm('确定要删除该菜单吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        await deleteMenu(row.id!)
        ElMessage.success('删除成功')
        fetchData()
      } catch (error) {
        console.error('删除失败:', error)
      }
    })
    .catch(() => {})
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (isEdit.value) {
          await updateMenu(form)
          ElMessage.success('更新成功')
        } else {
          await addMenu(form)
          ElMessage.success('新增成功')
        }
        dialogVisible.value = false
        fetchData()
      } catch (error) {
        console.error('提交失败:', error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.menu-page {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
