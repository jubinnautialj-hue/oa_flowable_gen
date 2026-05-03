import request from '@/utils/request'

export interface Menu {
  id?: number
  parentId?: number
  menuName: string
  menuType: string
  path?: string
  component?: string
  icon?: string
  sort?: number
  perms?: string
  status?: number
  visible?: number
  children?: Menu[]
}

export function getMenuTree() {
  return request({
    url: '/api/user/menu/all',
    method: 'get'
  })
}

export function getMenuById(id: number) {
  return request({
    url: `/api/user/menu/${id}`,
    method: 'get'
  })
}

export function addMenu(data: Menu) {
  return request({
    url: '/api/user/menu',
    method: 'post',
    data
  })
}

export function updateMenu(data: Menu) {
  return request({
    url: '/api/user/menu',
    method: 'put',
    data
  })
}

export function deleteMenu(id: number) {
  return request({
    url: `/api/user/menu/${id}`,
    method: 'delete'
  })
}
