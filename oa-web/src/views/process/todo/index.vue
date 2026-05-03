<template>
  <div class="todo-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>待办任务</span>
          <el-tabs v-model="activeTab" type="card" style="margin-bottom: 0">
            <el-tab-pane label="我的待办" name="todo" />
            <el-tab-pane label="候选任务" name="candidate" />
          </el-tabs>
        </div>
      </template>

      <el-table :data="tableData" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="任务ID" width="100" />
        <el-table-column prop="name" label="任务名称" />
        <el-table-column prop="processDefinitionName" label="流程名称" />
        <el-table-column prop="assignee" label="处理人" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="300">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleClaim(row)" v-if="activeTab === 'candidate' && !row.assignee">认领</el-button>
            <el-button type="primary" link size="small" @click="handleComplete(row)" v-else>办理</el-button>
            <el-button type="warning" link size="small" @click="handleDelegate(row)">委派</el-button>
            <el-button type="info" link size="small" @click="handleTransfer(row)">转办</el-button>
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

    <el-dialog v-model="completeDialogVisible" title="办理任务" width="500px">
      <el-form ref="completeFormRef" :model="completeForm" :rules="completeRules" label-width="100px">
        <el-form-item label="任务名称">
          <el-input :value="currentTask?.name" disabled />
        </el-form-item>
        <el-form-item label="流程名称">
          <el-input :value="currentTask?.processDefinitionName" disabled />
        </el-form-item>
        <el-form-item label="审批意见" prop="comment">
          <el-input v-model="completeForm.comment" type="textarea" placeholder="请输入审批意见" :rows="3" />
        </el-form-item>
        <el-form-item label="审批结果" prop="result">
          <el-radio-group v-model="completeForm.result">
            <el-radio :value="true">通过</el-radio>
            <el-radio :value="false">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="completeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCompleteSubmit" :loading="submitLoading">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="delegateDialogVisible" title="委派任务" width="400px">
      <el-form ref="delegateFormRef" :model="delegateForm" :rules="delegateRules" label-width="100px">
        <el-form-item label="被委派人" prop="assignee">
          <el-input v-model="delegateForm.assignee" placeholder="请输入被委派人用户名" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="delegateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleDelegateSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="transferDialogVisible" title="转办任务" width="400px">
      <el-form ref="transferFormRef" :model="transferForm" :rules="transferRules" label-width="100px">
        <el-form-item label="转办人" prop="assignee">
          <el-input v-model="transferForm.assignee" placeholder="请输入转办人用户名" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="transferDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleTransferSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, watch, onMounted } from 'vue'
import { ElMessage, ElMessageBox, FormInstance, FormRules } from 'element-plus'
import { getTodoTasks, getCandidateTasks, claimTask, completeTask, delegateTask, transferTask } from '@/api/task'

interface TodoTask {
  id: string
  name: string
  processDefinitionName: string
  assignee: string
  createTime: string
}

const loading = ref(false)
const submitLoading = ref(false)
const completeDialogVisible = ref(false)
const delegateDialogVisible = ref(false)
const transferDialogVisible = ref(false)
const completeFormRef = ref<FormInstance>()
const delegateFormRef = ref<FormInstance>()
const transferFormRef = ref<FormInstance>()

const activeTab = ref('todo')
const tableData = ref<TodoTask[]>([])

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const currentTask = ref<TodoTask | null>(null)

const completeForm = reactive({
  comment: '',
  result: true
})

const delegateForm = reactive({
  assignee: ''
})

const transferForm = reactive({
  assignee: ''
})

const completeRules: FormRules = {}
const delegateRules: FormRules = {
  assignee: [{ required: true, message: '请输入被委派人', trigger: 'blur' }]
}
const transferRules: FormRules = {
  assignee: [{ required: true, message: '请输入转办人', trigger: 'blur' }]
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = activeTab.value === 'todo' 
      ? await getTodoTasks({ pageNum: pagination.pageNum, pageSize: pagination.pageSize })
      : await getCandidateTasks({ pageNum: pagination.pageNum, pageSize: pagination.pageSize })
    tableData.value = res.data?.list || []
    pagination.total = res.data?.total || 0
  } catch (error) {
    console.error('获取任务列表失败:', error)
  } finally {
    loading.value = false
  }
}

watch(activeTab, () => {
  pagination.pageNum = 1
  fetchData()
})

const handleClaim = (row: TodoTask) => {
  ElMessageBox.confirm('确定要认领该任务吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await claimTask(row.id)
      ElMessage.success('认领成功')
      fetchData()
    } catch (error) {
      console.error('认领失败:', error)
    }
  }).catch(() => {})
}

const handleComplete = (row: TodoTask) => {
  currentTask.value = row
  completeForm.comment = ''
  completeForm.result = true
  completeDialogVisible.value = true
}

const handleCompleteSubmit = async () => {
  if (!currentTask.value) return
  
  submitLoading.value = true
  try {
    await completeTask(currentTask.value.id, {
      comment: completeForm.comment,
      result: completeForm.result
    })
    ElMessage.success('办理成功')
    completeDialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error('办理失败:', error)
  } finally {
    submitLoading.value = false
  }
}

const handleDelegate = (row: TodoTask) => {
  currentTask.value = row
  delegateForm.assignee = ''
  delegateDialogVisible.value = true
}

const handleDelegateSubmit = async () => {
  if (!delegateFormRef.value || !currentTask.value) return
  
  await delegateFormRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        await delegateTask(currentTask.value!.id, delegateForm.assignee)
        ElMessage.success('委派成功')
        delegateDialogVisible.value = false
        fetchData()
      } catch (error) {
        console.error('委派失败:', error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const handleTransfer = (row: TodoTask) => {
  currentTask.value = row
  transferForm.assignee = ''
  transferDialogVisible.value = true
}

const handleTransferSubmit = async () => {
  if (!transferFormRef.value || !currentTask.value) return
  
  await transferFormRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        await transferTask(currentTask.value!.id, transferForm.assignee)
        ElMessage.success('转办成功')
        transferDialogVisible.value = false
        fetchData()
      } catch (error) {
        console.error('转办失败:', error)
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
.todo-page {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
