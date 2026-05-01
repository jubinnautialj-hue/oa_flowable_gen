<template>
  <div class="definition-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>流程定义</span>
          <el-button type="primary" size="small">
            <el-icon><Plus /></el-icon>
            新增流程
          </el-button>
        </div>
      </template>
      <el-table :data="tableData" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="100" />
        <el-table-column prop="name" label="流程名称" />
        <el-table-column prop="key" label="流程标识" />
        <el-table-column prop="version" label="版本" width="80" />
        <el-table-column prop="deploymentId" label="部署ID" />
        <el-table-column prop="suspended" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.suspended ? 'danger' : 'success'">
              {{ row.suspended ? '挂起' : '激活' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button type="primary" link size="small">启动</el-button>
            <el-button type="warning" link size="small" v-if="!row.suspended">挂起</el-button>
            <el-button type="success" link size="small" v-else>激活</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

interface ProcessDefinition {
  id: string
  name: string
  key: string
  version: number
  deploymentId: string
  suspended: boolean
}

const tableData = ref<ProcessDefinition[]>([
  { id: 'leave:1:12345', name: '请假流程', key: 'leave', version: 1, deploymentId: '12345', suspended: false },
  { id: 'approval:2:12346', name: '审批流程', key: 'approval', version: 2, deploymentId: '12346', suspended: false },
  { id: 'expense:1:12347', name: '报销流程', key: 'expense', version: 1, deploymentId: '12347', suspended: true }
])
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
