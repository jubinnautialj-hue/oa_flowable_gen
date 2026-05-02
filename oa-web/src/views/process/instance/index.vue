<template>
  <div class="instance-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>流程实例</span>
        </div>
      </template>

      <el-table :data="tableData" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="实例ID" width="200" />
        <el-table-column prop="processDefinitionName" label="流程名称" />
        <el-table-column prop="processDefinitionKey" label="流程标识" />
        <el-table-column prop="businessKey" label="业务标识" />
        <el-table-column prop="startTime" label="开始时间" width="180" />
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
            <el-button type="danger" link size="small" v-if="!row.ended" @click="handleDelete(row)">终止</el-button>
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

    <el-dialog v-model="viewDialogVisible" title="流程实例详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="实例ID">{{ currentInstance?.id }}</el-descriptions-item>
        <el-descriptions-item label="流程名称">{{ currentInstance?.processDefinitionName }}</el-descriptions-item>
        <el-descriptions-item label="流程标识">{{ currentInstance?.processDefinitionKey }}</el-descriptions-item>
        <el-descriptions-item label="业务标识">{{ currentInstance?.businessKey || '-' }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ currentInstance?.startTime }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentInstance?.ended ? 'info' : 'success'">
            {{ currentInstance?.ended ? '已结束' : '进行中' }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getProcessInstanceList, getProcessInstanceById, deleteProcessInstance } from '@/api/processInstance'

interface ProcessInstance {
  id: string
  processDefinitionName: string
  processDefinitionKey: string
  businessKey: string
  startTime: string
  endTime?: string
  ended: boolean
}

const loading = ref(false)
const viewDialogVisible = ref(false)

const tableData = ref<ProcessInstance[]>([])

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const currentInstance = ref<ProcessInstance | null>(null)

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getProcessInstanceList({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    })
    tableData.value = res.data?.list || []
    pagination.total = res.data?.total || 0
  } catch (error) {
    console.error('获取流程实例列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleView = async (row: ProcessInstance) => {
  try {
    const res = await getProcessInstanceById(row.id)
    currentInstance.value = res.data || row
    viewDialogVisible.value = true
  } catch (error) {
    console.error('获取流程实例详情失败:', error)
    currentInstance.value = row
    viewDialogVisible.value = true
  }
}

const handleDelete = (row: ProcessInstance) => {
  ElMessageBox.confirm('确定要终止该流程实例吗？此操作不可恢复。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteProcessInstance(row.id, '手动终止')
      ElMessage.success('已终止')
      fetchData()
    } catch (error) {
      console.error('终止失败:', error)
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.instance-page {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
