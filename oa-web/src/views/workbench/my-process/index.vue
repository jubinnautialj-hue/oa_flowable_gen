<template>
  <div class="my-process-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的流程</span>
          <el-button type="primary" size="small" @click="handleStartProcess">
            <el-icon><Plus /></el-icon>
            发起流程
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="实例ID" width="200" />
        <el-table-column prop="processDefinitionName" label="流程名称" />
        <el-table-column prop="businessKey" label="业务标识" />
        <el-table-column prop="startTime" label="发起时间" width="180" />
        <el-table-column prop="currentTask" label="当前节点" />
        <el-table-column prop="ended" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.ended ? 'info' : 'success'">
              {{ row.ended ? '已结束' : '进行中' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">查看</el-button>
            <el-button type="info" link size="small" v-if="!row.ended" @click="handleViewDiagram(row)">流程图</el-button>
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

    <el-dialog v-model="startDialogVisible" title="发起流程" width="600px">
      <el-form ref="startFormRef" :model="startForm" :rules="startRules" label-width="100px">
        <el-form-item label="选择流程" prop="processDefinitionKey">
          <el-select v-model="startForm.processDefinitionKey" placeholder="请选择流程" style="width: 100%">
            <el-option
              v-for="item in processDefinitionList"
              :key="item.key"
              :label="item.name"
              :value="item.key"
            />
          </el-select>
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

    <el-dialog v-model="viewDialogVisible" title="流程详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="实例ID">{{ currentInstance?.id }}</el-descriptions-item>
        <el-descriptions-item label="流程名称">{{ currentInstance?.processDefinitionName }}</el-descriptions-item>
        <el-descriptions-item label="流程标识">{{ currentInstance?.processDefinitionKey }}</el-descriptions-item>
        <el-descriptions-item label="业务标识">{{ currentInstance?.businessKey || '-' }}</el-descriptions-item>
        <el-descriptions-item label="发起时间">{{ currentInstance?.startTime }}</el-descriptions-item>
        <el-descriptions-item label="当前节点">{{ currentInstance?.currentTask || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态" :span="2">
          <el-tag :type="currentInstance?.ended ? 'info' : 'success'">
            {{ currentInstance?.ended ? '已结束' : '进行中' }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <el-dialog v-model="diagramDialogVisible" title="流程图" width="800px">
      <div class="diagram-container">
        <el-empty description="流程图功能需要后端集成Flowable流程图生成器" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, FormInstance, FormRules } from 'element-plus'
import { getProcessInstanceList, startProcessInstance } from '@/api/processInstance'
import { getProcessDefinitionList } from '@/api/processDefinition'

interface MyProcess {
  id: string
  processDefinitionName: string
  processDefinitionKey: string
  businessKey: string
  startTime: string
  currentTask: string
  ended: boolean
}

interface ProcessDefinition {
  id: string
  name: string
  key: string
  version: number
}

const loading = ref(false)
const submitLoading = ref(false)
const startDialogVisible = ref(false)
const viewDialogVisible = ref(false)
const diagramDialogVisible = ref(false)
const startFormRef = ref<FormInstance>()

const tableData = ref<MyProcess[]>([])
const processDefinitionList = ref<ProcessDefinition[]>([])

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const currentInstance = ref<MyProcess | null>(null)

const startForm = reactive({
  processDefinitionKey: '',
  businessKey: ''
})

const startRules: FormRules = {
  processDefinitionKey: [{ required: true, message: '请选择流程', trigger: 'change' }]
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getProcessInstanceList({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    })
    const list = res.data?.list || []
    tableData.value = list.map((item: any) => ({
      id: item.id,
      processDefinitionName: item.processDefinitionName || item.name,
      processDefinitionKey: item.processDefinitionKey || item.key,
      businessKey: item.businessKey || '-',
      startTime: item.startTime,
      currentTask: item.currentTask || '-',
      ended: item.ended || item.ended !== false
    }))
    pagination.total = res.data?.total || 0
  } catch (error) {
    console.error('获取我的流程列表失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchProcessDefinitionList = async () => {
  try {
    const res = await getProcessDefinitionList({ pageNum: 1, pageSize: 100 })
    processDefinitionList.value = res.data?.list || []
  } catch (error) {
    console.error('获取流程定义列表失败:', error)
  }
}

const handleStartProcess = () => {
  startForm.processDefinitionKey = ''
  startForm.businessKey = ''
  fetchProcessDefinitionList()
  startDialogVisible.value = true
}

const handleStartSubmit = async () => {
  if (!startFormRef.value) return
  
  await startFormRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        await startProcessInstance({
          processDefinitionKey: startForm.processDefinitionKey,
          businessKey: startForm.businessKey || undefined
        })
        ElMessage.success('流程发起成功')
        startDialogVisible.value = false
        fetchData()
      } catch (error) {
        console.error('发起流程失败:', error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const handleView = (row: MyProcess) => {
  currentInstance.value = row
  viewDialogVisible.value = true
}

const handleViewDiagram = (row: MyProcess) => {
  currentInstance.value = row
  diagramDialogVisible.value = true
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.my-process-page {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .diagram-container {
    min-height: 400px;
    display: flex;
    align-items: center;
    justify-content: center;
  }
}
</style>
