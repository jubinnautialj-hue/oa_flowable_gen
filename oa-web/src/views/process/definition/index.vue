<template>
  <div class="definition-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>流程定义</span>
          <el-button type="primary" size="small" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            部署流程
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
        <el-table-column label="操作" width="300">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleStart(row)">启动</el-button>
            <el-button type="warning" link size="small" v-if="!row.suspended" @click="handleSuspend(row)">挂起</el-button>
            <el-button type="success" link size="small" v-else @click="handleActivate(row)">激活</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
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

    <el-dialog v-model="deployDialogVisible" title="部署流程定义" width="800px">
      <el-form ref="deployFormRef" :model="deployForm" :rules="deployRules" label-width="100px">
        <el-form-item label="流程名称" prop="name">
          <el-input v-model="deployForm.name" placeholder="请输入流程名称" />
        </el-form-item>
        <el-form-item label="示例模板">
          <el-select v-model="deployForm.template" placeholder="选择示例模板" @change="handleTemplateChange" style="width: 100%">
            <el-option label="请假申请流程" value="leave" />
            <el-option label="采购申请流程" value="purchase" />
          </el-select>
        </el-form-item>
        <el-form-item label="BPMN XML" prop="bpmnXml">
          <el-input
            v-model="deployForm.bpmnXml"
            type="textarea"
            :rows="15"
            placeholder="请输入BPMN 2.0 XML内容，或选择上方示例模板"
            style="font-family: monospace; font-size: 12px"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="deployDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleDeploySubmit" :loading="deployLoading">部署</el-button>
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
  activateProcessDefinition,
  deployProcessDefinition,
  deleteDeployment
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

const LEAVE_TEMPLATE = `<?xml version="1.0" encoding="UTF-8"?>
<definitions xmlns="http://www.omg.org/spec/BPMN/20100524/MODEL"
  xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
  xmlns:xsd="http://www.w3.org/2001/XMLSchema"
  xmlns:activiti="http://activiti.org/bpmn"
  xmlns:bpmndi="http://www.omg.org/spec/BPMN/20100524/DI"
  xmlns:omgdc="http://www.omg.org/spec/DD/20100524/DC"
  xmlns:omgdi="http://www.omg.org/spec/DD/20100524/DI"
  typeLanguage="http://www.w3.org/2001/XMLSchema"
  expressionLanguage="http://www.w3.org/1999/XPath"
  targetNamespace="http://www.flowable.org/test">

  <process id="leaveProcess" name="请假申请流程" isExecutable="true">
    <startEvent id="startEvent1" name="开始" />
    <sequenceFlow id="flow1" sourceRef="startEvent1" targetRef="applyTask" />
    
    <userTask id="applyTask" name="提交申请" activiti:assignee="${starterId}">
      <documentation>员工提交请假申请</documentation>
    </userTask>
    <sequenceFlow id="flow2" sourceRef="applyTask" targetRef="deptGateway" />
    
    <exclusiveGateway id="deptGateway" name="部门经理审批" />
    <sequenceFlow id="flow3" sourceRef="deptGateway" targetRef="deptApproveTask" />
    
    <userTask id="deptApproveTask" name="部门经理审批" activiti:assignee="manager">
      <documentation>部门经理审批请假申请</documentation>
    </userTask>
    <sequenceFlow id="flow4" sourceRef="deptApproveTask" targetRef="hrGateway" />
    
    <exclusiveGateway id="hrGateway" name="HR审批" />
    <sequenceFlow id="flow5" sourceRef="hrGateway" targetRef="hrApproveTask">
      <conditionExpression xsi:type="tFormalExpression">${days > 3}</conditionExpression>
    </sequenceFlow>
    <sequenceFlow id="flow6" sourceRef="hrGateway" targetRef="endEvent1">
      <conditionExpression xsi:type="tFormalExpression">${days <= 3}</conditionExpression>
    </sequenceFlow>
    
    <userTask id="hrApproveTask" name="HR审批" activiti:assignee="hr">
      <documentation>HR审批超过3天的请假</documentation>
    </userTask>
    <sequenceFlow id="flow7" sourceRef="hrApproveTask" targetRef="endEvent1" />
    
    <endEvent id="endEvent1" name="结束" />
  </process>
</definitions>`

const PURCHASE_TEMPLATE = `<?xml version="1.0" encoding="UTF-8"?>
<definitions xmlns="http://www.omg.org/spec/BPMN/20100524/MODEL"
  xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
  xmlns:xsd="http://www.w3.org/2001/XMLSchema"
  xmlns:activiti="http://activiti.org/bpmn"
  xmlns:bpmndi="http://www.omg.org/spec/BPMN/20100524/DI"
  xmlns:omgdc="http://www.omg.org/spec/DD/20100524/DC"
  xmlns:omgdi="http://www.omg.org/spec/DD/20100524/DI"
  typeLanguage="http://www.w3.org/2001/XMLSchema"
  expressionLanguage="http://www.w3.org/1999/XPath"
  targetNamespace="http://www.flowable.org/test">

  <process id="purchaseProcess" name="采购申请流程" isExecutable="true">
    <startEvent id="startEvent1" name="开始" />
    <sequenceFlow id="flow1" sourceRef="startEvent1" targetRef="applyTask" />
    
    <userTask id="applyTask" name="提交采购申请" activiti:assignee="${starterId}">
      <documentation>员工提交采购申请</documentation>
    </userTask>
    <sequenceFlow id="flow2" sourceRef="applyTask" targetRef="managerApproveTask" />
    
    <userTask id="managerApproveTask" name="部门经理审批" activiti:assignee="manager">
      <documentation>部门经理审批采购申请</documentation>
    </userTask>
    <sequenceFlow id="flow3" sourceRef="managerApproveTask" targetRef="financialApproveTask" />
    
    <userTask id="financialApproveTask" name="财务审批" activiti:assignee="finance">
      <documentation>财务审批采购申请</documentation>
    </userTask>
    <sequenceFlow id="flow4" sourceRef="financialApproveTask" targetRef="endEvent1" />
    
    <endEvent id="endEvent1" name="结束" />
  </process>
</definitions>`

const loading = ref(false)
const submitLoading = ref(false)
const deployLoading = ref(false)
const startDialogVisible = ref(false)
const deployDialogVisible = ref(false)
const startFormRef = ref<FormInstance>()
const deployFormRef = ref<FormInstance>()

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

const deployForm = reactive({
  name: '',
  template: '',
  bpmnXml: ''
})

const startRules: FormRules = {}
const deployRules: FormRules = {
  name: [{ required: true, message: '请输入流程名称', trigger: 'blur' }],
  bpmnXml: [{ required: true, message: '请输入BPMN XML内容', trigger: 'blur' }]
}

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

const handleTemplateChange = (value: string) => {
  if (value === 'leave') {
    deployForm.name = '请假申请流程'
    deployForm.bpmnXml = LEAVE_TEMPLATE
  } else if (value === 'purchase') {
    deployForm.name = '采购申请流程'
    deployForm.bpmnXml = PURCHASE_TEMPLATE
  }
}

const handleAdd = () => {
  deployForm.name = ''
  deployForm.template = ''
  deployForm.bpmnXml = ''
  deployDialogVisible.value = true
}

const handleDeploySubmit = async () => {
  if (!deployFormRef.value) return
  
  await deployFormRef.value.validate(async (valid) => {
    if (valid) {
      deployLoading.value = true
      try {
        await deployProcessDefinition({
          name: deployForm.name,
          bpmnXml: deployForm.bpmnXml
        })
        ElMessage.success('部署成功')
        deployDialogVisible.value = false
        fetchData()
      } catch (error) {
        console.error('部署失败:', error)
      } finally {
        deployLoading.value = false
      }
    }
  })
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

const handleDelete = (row: ProcessDefinition) => {
  ElMessageBox.confirm('确定要删除该流程定义吗？删除后无法恢复。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteDeployment(row.deploymentId)
      ElMessage.success('删除成功')
      fetchData()
    } catch (error) {
      console.error('删除失败:', error)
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
