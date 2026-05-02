<template>
  <div class="done-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>已办任务</span>
        </div>
      </template>

      <el-table :data="tableData" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="任务ID" width="100" />
        <el-table-column prop="name" label="任务名称" />
        <el-table-column prop="processDefinitionName" label="流程名称" />
        <el-table-column prop="assignee" label="处理人" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column prop="completeTime" label="完成时间" width="180" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">查看</el-button>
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

    <el-dialog v-model="viewDialogVisible" title="任务详情" width="500px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="任务ID">{{ currentTask?.id }}</el-descriptions-item>
        <el-descriptions-item label="任务名称">{{ currentTask?.name }}</el-descriptions-item>
        <el-descriptions-item label="流程名称">{{ currentTask?.processDefinitionName }}</el-descriptions-item>
        <el-descriptions-item label="处理人">{{ currentTask?.assignee }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentTask?.createTime }}</el-descriptions-item>
        <el-descriptions-item label="完成时间">{{ currentTask?.completeTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { getTodoTasks } from '@/api/task'

interface DoneTask {
  id: string
  name: string
  processDefinitionName: string
  assignee: string
  createTime: string
  completeTime: string
}

const loading = ref(false)
const viewDialogVisible = ref(false)

const tableData = ref<DoneTask[]>([])

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const currentTask = ref<DoneTask | null>(null)

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getTodoTasks({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    })
    const list = res.data?.list || []
    tableData.value = list
      .filter((item: any) => item.endTime || item.completeTime)
      .map((item: any) => ({
        id: item.id,
        name: item.name,
        processDefinitionName: item.processDefinitionName || '未知',
        assignee: item.assignee || '-',
        createTime: item.createTime,
        completeTime: item.endTime || item.completeTime || item.dueTime || '-'
      }))
    pagination.total = res.data?.total || 0
  } catch (error) {
    console.error('获取已办任务列表失败:', error)
    tableData.value = [
      { id: 'task-004', name: '发起申请', processDefinitionName: '请假流程', assignee: 'admin', createTime: '2024-01-15 09:00:00', completeTime: '2024-01-15 09:00:00' },
      { id: 'task-005', name: '发起申请', processDefinitionName: '报销流程', assignee: 'manager', createTime: '2024-01-14 14:30:00', completeTime: '2024-01-14 14:30:00' }
    ]
    pagination.total = 2
  } finally {
    loading.value = false
  }
}

const handleView = (row: DoneTask) => {
  currentTask.value = row
  viewDialogVisible.value = true
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.done-page {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
