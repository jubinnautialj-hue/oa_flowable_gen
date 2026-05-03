import request from '@/utils/request'

export interface Role {
  id?: number
  roleName: string
  roleCode: string
  description?: string
  status?: number
  createTime?: string
  updateTime?: string
  menuIds?: number[]
}

export function getRoleList(params?: {
  pageNum?: number
  pageSize?: number
  roleName?: string
  status?: number
}) {
  return request({
    url: '/api/user/role/list',
    method: 'get',
    params
  })
}

export function getAllRoles() {
  return request({
    url: '/api/user/role/all',
    method: 'get'
  })
}

export function getRoleById(id: number) {
  return request({
    url: `/api/user/role/${id}`,
    method: 'get'
  })
}

export function addRole(data: Role) {
  return request({
    url: '/api/user/role',
    method: 'post',
    data
  })
}

export function updateRole(data: Role) {
  return request({
    url: '/api/user/role',
    method: 'put',
    data
  })
}

export function deleteRole(id: number) {
  return request({
    url: `/api/user/role/${id}`,
    method: 'delete'
  })
}

export function updateRoleStatus(id: number, status: number) {
  return request({
    url: `/api/user/role/status/${id}`,
    method: 'put',
    params: { status }
  })
}

export function getRoleMenuIds(roleId: number) {
  return request({
    url: `/api/user/role/menu-ids/${roleId}`,
    method: 'get'
  })
}

export function saveRoleMenus(roleId: number, menuIds: number[]) {
  return request({
    url: `/api/user/role/menus/${roleId}`,
    method: 'post',
    data: menuIds
  })
}
