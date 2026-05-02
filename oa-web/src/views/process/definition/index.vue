<template>
  <div class="definition-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>流程定义</span>
          <el-button type="primary" size="small" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增流程
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="200" />
        <el-table-column prop="name" label="流程名称" />
        <el-table-column prop="key" label="流程标识" />
        <el-table-column prop="version" label="版本" width="80" />
        <el-table-column prop="deploymentId" label="部署ID" width="180" />
        <el-table-column prop="suspended" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.suspended ? 'danger' : 'success'">
              {{ row.suspended ? '挂起' : '激活' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleStart(row)">启动</el-button>
            <el-button type="warning" link size="small" v-if="!row.suspended" @click="handleSuspend(row)">挂起</el-button>
            <el-button type="success" link size="small" v-else @click="handleActivate(row)">激活</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchData"
        @current-change="fetchData"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <el-dialog v-model="startDialogVisible" title="启动流程实例" width="500px">
      <el-form ref="startFormRef" :model="startForm" :rules="startRules" label-width="100px">
        <el-form-item label="流程名称">
          <el-input :value="currentDefinition?.name" disabled />
        </el-form-item>
        <el-form-item label="流程标识">
          <el-input :value="currentDefinition?.key" disabled />
        </el-form-item>
        <el-form-item label="业务标识" prop="businessKey">
          <el-input v-model="startForm.businessKey" placeholder="请输入业务标识（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="startDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleStartSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, FormInstance, FormRules } from 'element-plus'
import { 
  getProcessDefinitionList, 
  suspendProcessDefinition, 
  activateProcessDefinition 
} from '@/api/processDefinition'
import { startProcessInstance } from '@/api/processInstance'

interface ProcessDefinition {
  id: string
  name: string
  key: string
  version: number
  deploymentId: string
  suspended: boolean
}

const loading = ref(false)
const submitLoading = ref(false)
const startDialogVisible = ref(false)
const startFormRef = ref<FormInstance>()

const tableData = ref<ProcessDefinition[]>([])

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const currentDefinition = ref<ProcessDefinition | null>(null)

const startForm = reactive({
  businessKey: ''
})

const startRules: FormRules = {}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getProcessDefinitionList({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    })
    tableData.value = res.data?.list || []
    pagination.total = res.data?.total || 0
  } catch (error) {
    console.error('获取流程定义列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  ElMessage.info('请通过Flowable Modeler设计并部署流程')
}

const handleStart = (row: ProcessDefinition) => {
  currentDefinition.value = row
  startForm.businessKey = ''
  startDialogVisible.value = true
}

const handleStartSubmit = async () => {
  if (!currentDefinition.value) return
  
  submitLoading.value = true
  try {
    await startProcessInstance({
      processDefinitionKey: currentDefinition.value.key,
      businessKey: startForm.businessKey || undefined
    })
    ElMessage.success('流程启动成功')
    startDialogVisible.value = false
  } catch (error) {
    console.error('启动流程失败:', error)
  } finally {
    submitLoading.value = false
  }
}

const handleSuspend = (row: ProcessDefinition) => {
  ElMessageBox.confirm('确定要挂起该流程定义吗？挂起后将无法启动新的流程实例。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await suspendProcessDefinition(row.id)
      ElMessage.success('已挂起')
      fetchData()
    } catch (error) {
      console.error('挂起失败:', error)
    }
  }).catch(() => {})
}

const handleActivate = (row: ProcessDefinition) => {
  ElMessageBox.confirm('确定要激活该流程定义吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await activateProcessDefinition(row.id)
      ElMessage.success('已激活')
      fetchData()
    } catch (error) {
      console.error('激活失败:', error)
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.definition-page {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
