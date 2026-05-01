<template>
  <div class="done-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>已办任务</span>
        </div>
      </template>
      <el-table :data="tableData" stripe style="width: 100%">
        <el-table-column prop="id" label="任务ID" width="100" />
        <el-table-column prop="name" label="任务名称" />
        <el-table-column prop="processDefinitionName" label="流程名称" />
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column prop="completeTime" label="完成时间" />
        <el-table-column label="操作" width="100">
          <template #default>
            <el-button type="primary" link size="small">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

interface DoneTask {
  id: string
  name: string
  processDefinitionName: string
  createTime: string
  completeTime: string
}

const tableData = ref<DoneTask[]>([
  { id: 'task-004', name: '发起申请', processDefinitionName: '请假流程', createTime: '2024-01-15 09:00:00', completeTime: '2024-01-15 09:00:00' },
  { id: 'task-005', name: '发起申请', processDefinitionName: '报销流程', createTime: '2024-01-14 14:30:00', completeTime: '2024-01-14 14:30:00' },
  { id: 'task-006', name: '部门经理审批', processDefinitionName: '审批流程', createTime: '2024-01-13 10:15:00', completeTime: '2024-01-13 15:00:00' }
])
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
