<template>
  <div class="menu-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>菜单管理</span>
          <el-button type="primary" size="small">
            <el-icon><Plus /></el-icon>
            新增菜单
          </el-button>
        </div>
      </template>
      <el-table :data="tableData" stripe style="width: 100%" row-key="id" default-expand-all>
        <el-table-column prop="menuName" label="菜单名称" />
        <el-table-column prop="path" label="路由路径" />
        <el-table-column prop="component" label="组件路径" />
        <el-table-column prop="icon" label="图标" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="menuType" label="类型">
          <template #default="{ row }">
            <el-tag :type="row.menuType === 'catalog' ? 'primary' : row.menuType === 'menu' ? 'success' : 'warning'">
              {{ row.menuType === 'catalog' ? '目录' : row.menuType === 'menu' ? '菜单' : '按钮' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="visible" label="显示">
          <template #default="{ row }">
            <el-tag :type="row.visible === 1 ? 'success' : 'info'">
              {{ row.visible === 1 ? '显示' : '隐藏' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default>
            <el-button type="primary" link size="small">编辑</el-button>
            <el-button type="danger" link size="small">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

interface Menu {
  id: number
  parentId: number
  menuName: string
  menuType: string
  path: string
  component: string
  icon: string
  sort: number
  visible: number
  children?: Menu[]
}

const tableData = ref<Menu[]>([
  {
    id: 1,
    parentId: 0,
    menuName: '系统管理',
    menuType: 'catalog',
    path: '/system',
    component: '',
    icon: 'Setting',
    sort: 1,
    visible: 1,
    children: [
      {
        id: 101,
        parentId: 1,
        menuName: '用户管理',
        menuType: 'menu',
        path: '/system/user',
        component: 'system/user/index',
        icon: 'User',
        sort: 1,
        visible: 1
      },
      {
        id: 102,
        parentId: 1,
        menuName: '角色管理',
        menuType: 'menu',
        path: '/system/role',
        component: 'system/role/index',
        icon: 'Peoples',
        sort: 2,
        visible: 1
      }
    ]
  }
])
</script>

<style lang="scss" scoped>
.menu-page {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
