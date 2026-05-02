import request from '@/utils/request'

export function startProcessInstance(data: {
  processDefinitionKey: string
  businessKey?: string
  variables?: Record<string, any>
}) {
  return request({
    url: '/api/process/instance/start',
    method: 'post',
    params: {
      processDefinitionKey: data.processDefinitionKey,
      businessKey: data.businessKey
    },
    data: data.variables
  })
}

export function getProcessInstanceList(params?: { pageNum?: number; pageSize?: number }) {
  return request({
    url: '/api/process/instance/list',
    method: 'get',
    params
  })
}

export function getProcessInstanceById(id: string) {
  return request({
    url: `/api/process/instance/${id}`,
    method: 'get'
  })
}

export function deleteProcessInstance(id: string, reason?: string) {
  return request({
    url: `/api/process/instance/${id}`,
    method: 'delete',
    params: { reason }
  })
}
