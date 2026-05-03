import request from '@/utils/request'

export function getTodoTasks(params?: { pageNum?: number; pageSize?: number }) {
  return request({
    url: '/api/process/task/todo',
    method: 'get',
    params
  })
}

export function getCandidateTasks(params?: { pageNum?: number; pageSize?: number }) {
  return request({
    url: '/api/process/task/candidate',
    method: 'get',
    params
  })
}

export function getTaskById(id: string) {
  return request({
    url: `/api/process/task/${id}`,
    method: 'get'
  })
}

export function claimTask(id: string) {
  return request({
    url: `/api/process/task/claim/${id}`,
    method: 'post'
  })
}

export function completeTask(id: string, variables?: Record<string, any>) {
  return request({
    url: `/api/process/task/complete/${id}`,
    method: 'post',
    data: variables
  })
}

export function delegateTask(id: string, assignee: string) {
  return request({
    url: `/api/process/task/delegate/${id}`,
    method: 'post',
    params: { assignee }
  })
}

export function transferTask(id: string, assignee: string) {
  return request({
    url: `/api/process/task/transfer/${id}`,
    method: 'post',
    params: { assignee }
  })
}

export function getDoneTasks(params?: { pageNum?: number; pageSize?: number }) {
  return request({
    url: '/api/process/task/done',
    method: 'get',
    params
  })
}
