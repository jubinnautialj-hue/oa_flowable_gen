<template>
  <div class="todo-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>待办任务</span>
        </div>
      </template>
      <el-table :data="tableData" stripe style="width: 100%">
        <el-table-column prop="id" label="任务ID" width="100" />
        <el-table-column prop="name" label="任务名称" />
        <el-table-column prop="processDefinitionName" label="流程名称" />
        <el-table-column prop="assignee" label="处理人" />
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button type="primary" link size="small">办理</el-button>
            <el-button type="warning" link size="small">委派</el-button>
            <el-button type="info" link size="small">转办</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

interface TodoTask {
  id: string
  name: string
  processDefinitionName: string
  assignee: string
  createTime: string
}

const tableData = ref<TodoTask[]>([
  { id: 'task-001', name: '部门经理审批', processDefinitionName: '请假流程', assignee: 'manager', createTime: '2024-01-15 09:00:00' },
  { id: 'task-002', name: '财务审核', processDefinitionName: '报销流程', assignee: 'manager', createTime: '2024-01-14 14:30:00' },
  { id: 'task-003', name: '总经理审批', processDefinitionName: '审批流程', assignee: 'admin', createTime: '2024-01-13 10:15:00' }
])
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
