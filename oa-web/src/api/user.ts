import request from '@/utils/request'

export interface LoginData {
  username: string
  password: string
}

export interface User {
  id?: number
  username: string
  password?: string
  nickname: string
  avatar?: string
  email?: string
  phone?: string
  status: number
  roleIds?: number[]
  createTime?: string
  updateTime?: string
}

export function login(data: LoginData) {
  return request({
    url: '/api/user/auth/login',
    method: 'post',
    data
  })
}

export function register(data: { username: string; password: string; nickname?: string }) {
  return request({
    url: '/api/user/auth/register',
    method: 'post',
    data
  })
}

export function logout() {
  return Promise.resolve({ code: 200, message: 'success', data: null })
}

export function getUserMenu() {
  return request({
    url: '/api/user/menu/user',
    method: 'get'
  })
}

export function getCurrentUserInfo() {
  return request({
    url: '/api/user/user/info/detail',
    method: 'get'
  })
}

export function updateCurrentUserInfo(data: any) {
  return request({
    url: '/api/user/user/info',
    method: 'put',
    data
  })
}

export function updateCurrentUserPassword(oldPassword: string, newPassword: string) {
  return request({
    url: '/api/user/user/password',
    method: 'put',
    params: { oldPassword, newPassword }
  })
}

export function getUserList(params?: {
  pageNum?: number
  pageSize?: number
  username?: string
  nickname?: string
  status?: number
}) {
  return request({
    url: '/api/user/user/list',
    method: 'get',
    params
  })
}

export function getUserById(id: number) {
  return request({
    url: `/api/user/user/${id}`,
    method: 'get'
  })
}

export function addUser(data: User) {
  return request({
    url: '/api/user/user',
    method: 'post',
    data
  })
}

export function updateUser(data: User) {
  return request({
    url: '/api/user/user',
    method: 'put',
    data
  })
}

export function deleteUser(id: number) {
  return request({
    url: `/api/user/user/${id}`,
    method: 'delete'
  })
}

export function updateUserStatus(id: number, status: number) {
  return request({
    url: `/api/user/user/status/${id}`,
    method: 'put',
    params: { status }
  })
}

export function resetUserPassword(id: number) {
  return request({
    url: `/api/user/user/reset-password/${id}`,
    method: 'put'
  })
}

export function getUserRoles(userId: number) {
  return request({
    url: `/api/user/user/roles/${userId}`,
    method: 'get'
  })
}
