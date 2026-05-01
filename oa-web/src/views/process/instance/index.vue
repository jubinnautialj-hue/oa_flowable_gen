<template>
  <div class="instance-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>流程实例</span>
        </div>
      </template>
      <el-table :data="tableData" stripe style="width: 100%">
        <el-table-column prop="id" label="实例ID" width="200" />
        <el-table-column prop="processDefinitionName" label="流程名称" />
        <el-table-column prop="businessKey" label="业务标识" />
        <el-table-column prop="startTime" label="开始时间" />
        <el-table-column prop="ended" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.ended ? 'info' : 'success'">
              {{ row.ended ? '已结束' : '进行中' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" link size="small" v-if="!row.ended">查看</el-button>
            <el-button type="danger" link size="small" v-if="!row.ended">终止</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

interface ProcessInstance {
  id: string
  processDefinitionName: string
  businessKey: string
  startTime: string
  ended: boolean
}

const tableData = ref<ProcessInstance[]>([
  { id: 'instance-001', processDefinitionName: '请假流程', businessKey: 'LEAVE-2024001', startTime: '2024-01-15 09:00:00', ended: false },
  { id: 'instance-002', processDefinitionName: '报销流程', businessKey: 'EXP-2024001', startTime: '2024-01-14 14:30:00', ended: true },
  { id: 'instance-003', processDefinitionName: '审批流程', businessKey: 'APP-2024001', startTime: '2024-01-13 10:15:00', ended: false }
])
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
