<template>
  <div class="my-process-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的流程</span>
          <el-button type="primary" size="small">
            <el-icon><Plus /></el-icon>
            发起流程
          </el-button>
        </div>
      </template>
      <el-table :data="tableData" stripe style="width: 100%">
        <el-table-column prop="id" label="实例ID" width="200" />
        <el-table-column prop="processDefinitionName" label="流程名称" />
        <el-table-column prop="businessKey" label="业务标识" />
        <el-table-column prop="startTime" label="发起时间" />
        <el-table-column prop="currentTask" label="当前节点" />
        <el-table-column prop="ended" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.ended ? 'info' : 'success'">
              {{ row.ended ? '已结束' : '进行中' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" link size="small">查看</el-button>
            <el-button type="info" link size="small" v-if="!row.ended">流程图</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

interface MyProcess {
  id: string
  processDefinitionName: string
  businessKey: string
  startTime: string
  currentTask: string
  ended: boolean
}

const tableData = ref<MyProcess[]>([
  { id: 'instance-001', processDefinitionName: '请假流程', businessKey: 'LEAVE-2024001', startTime: '2024-01-15 09:00:00', currentTask: '部门经理审批', ended: false },
  { id: 'instance-002', processDefinitionName: '报销流程', businessKey: 'EXP-2024001', startTime: '2024-01-14 14:30:00', currentTask: '-', ended: true },
  { id: 'instance-003', processDefinitionName: '审批流程', businessKey: 'APP-2024001', startTime: '2024-01-13 10:15:00', currentTask: '总经理审批', ended: false }
])
</script>

<style lang="scss" scoped>
.my-process-page {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
