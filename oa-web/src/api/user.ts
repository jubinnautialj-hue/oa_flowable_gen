import request from '@/utils/request'

interface LoginData {
  username: string
  password: string
}

export function login(data: LoginData) {
  return request({
    url: '/user/auth/login',
    method: 'post',
    data
  })
}

export function register(data: { username: string; password: string; nickname?: string }) {
  return request({
    url: '/user/auth/register',
    method: 'post',
    data
  })
}

export function logout() {
  return request({
    url: '/user/auth/logout',
    method: 'post'
  })
}

export function getUserMenu() {
  return request({
    url: '/user/menu/user',
    method: 'get'
  })
}

export function getUserInfo() {
  return request({
    url: '/user/info',
    method: 'get'
  })
}
